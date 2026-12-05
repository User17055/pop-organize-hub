@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package br.com.poporganize.shared

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.AudioToolbox.AudioServicesPlaySystemSound
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationAppleIDCredential
import platform.AuthenticationServices.ASAuthorizationAppleIDProvider
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationScopeEmail
import platform.AuthenticationServices.ASAuthorizationScopeFullName
import platform.AuthenticationServices.ASPresentationAnchor
// Membros de categoria do Objective-C viram extensoes em Kotlin/Native e so entram no escopo
// com import explicito. HTTPMethod, HTTPBody, setValue:forHTTPHeaderField: e
// dataTaskWithRequest:completionHandler: sao todos de categoria; importar Foundation inteiro
// evita ter que acertar cada nome um a um.
import platform.Foundation.*
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.darwin.NSObject
import platform.posix.memcpy
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

fun MainViewController(): UIViewController = ComposeUIViewController {
    PopOrganizeApp(IosPlatformServices)
}

private object IosPlatformServices : PopPlatformServices {
    private const val STATE_KEY = "pop_organize_kmp_state_v1"

    // O iOS mantem no maximo 64 notificacoes locais pendentes por aplicativo.
    private const val MAX_SCHEDULED_REMINDERS = 60

    // Toque curto do sistema ao concluir uma atividade (equivalente ao som padrao do Android).
    private const val ACTION_SOUND_ID = 1007u

    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var appleDelegate: AppleAuthorizationDelegate? = null
    private var foregroundObserver: Any? = null
    private var documentDelegate: DocumentPickerDelegate? = null
    private var photoDelegate: PhotoPickerDelegate? = null
    // Sem `encodeDefaults = true` de proposito: era ele que quebrava o login com Apple.
    //
    // A Apple so entrega nome e e-mail no objeto de credencial na PRIMEIRA autorizacao. Da segunda
    // em diante os dois vem vazios, viram `null` em AppleAuthPayload -- e com encodeDefaults o
    // kotlinx escrevia as chaves assim mesmo:
    //
    //     {"identityToken":"...","name":null,"email":null}
    //
    // O zod do lado do servidor (routes/api/mobile/auth/apple.ts) declara os dois como
    // `.optional()`, que aceita a chave AUSENTE mas recusa `null` explicito. O safeParse falhava,
    // e a rota devolvia 400 "Credencial Apple inválida." -- depois do Face ID ter dado certo, que
    // e o que tornava o sintoma tao confuso: a Apple autenticava, o servidor recusava.
    //
    // Sem encodeDefaults, valor igual ao padrao nao e escrito, as chaves somem e o schema passa.
    // Conferido rodando os dois Json contra a mesma classe (kotlinx-serialization-json 1.8.1) e o
    // schema real contra os tres corpos possiveis.
    //
    // Aqui nao ha perda: neste arquivo o json so codifica AppleAuthPayload e uma String solta na
    // linha da mensagem de erro -- o resto e decodificacao, onde encodeDefaults nao tem efeito.
    // O json do PopStore.kt e outro objeto e continua como estava.
    private val json = Json { ignoreUnknownKeys = true }

    override val platformName = "iPhone"
    override val supportsAppleSignIn = true
    override val supportsGoogleSignIn = false

    override fun loadState(): String? = NSUserDefaults.standardUserDefaults.stringForKey(STATE_KEY)

    override fun saveState(value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = STATE_KEY)
    }

    private suspend fun pickDocumentUrl(imageOnly: Boolean): NSURL? =
        suspendCancellableCoroutine { continuation ->
            val delegate = DocumentPickerDelegate { selected ->
                documentDelegate = null
                if (continuation.isActive) continuation.resume(selected)
            }
            documentDelegate = delegate
            val picker = UIDocumentPickerViewController(
                forOpeningContentTypes = listOf(if (imageOnly) UTTypeImage else UTTypeItem))
            picker.delegate = delegate
            picker.allowsMultipleSelection = false
            val presenter = keyWindow()?.rootViewController
            if (presenter == null) {
                documentDelegate = null
                continuation.resumeWithException(IllegalStateException("Não foi possível abrir os arquivos."))
            } else {
                presenter.presentViewController(picker, animated = true, completion = null)
            }
        }

    override suspend fun pickAttachment(): PickedAttachment? {
        val url = pickDocumentUrl(imageOnly = false) ?: return null
        return withContext(Dispatchers.Default) {
            val access = url.startAccessingSecurityScopedResource()
            try {
                val data = NSData.dataWithContentsOfURL(url)
                    ?: throw IllegalArgumentException("Não foi possível ler o arquivo selecionado.")
                if (data.length > 20uL * 1024uL * 1024uL) {
                    throw IllegalArgumentException("O anexo deve ter no máximo 20 MB.")
                }
                val extension = url.pathExtension?.lowercase().orEmpty()
                val mime = when (extension) {
                    "pdf" -> "application/pdf"
                    "jpg", "jpeg" -> "image/jpeg"
                    "png" -> "image/png"
                    "txt" -> "text/plain"
                    else -> "application/octet-stream"
                }
                PickedAttachment(url.lastPathComponent ?: "Anexo selecionado", mime,
                    data.base64EncodedStringWithOptions(0uL))
            } finally {
                if (access) url.stopAccessingSecurityScopedResource()
            }
        }
    }

    override suspend fun pickProfilePhoto(): String? {
        val data = suspendCancellableCoroutine<NSData?> { continuation ->
            val delegate = PhotoPickerDelegate { result ->
                if (result == null) {
                    photoDelegate = null
                    if (continuation.isActive) continuation.resume(null)
                } else {
                    result.itemProvider.loadDataRepresentationForTypeIdentifier(UTTypeImage.identifier) { selected, error ->
                        mainScope.launch {
                            photoDelegate = null
                            if (continuation.isActive) {
                                if (selected != null) continuation.resume(selected)
                                else continuation.resumeWithException(IllegalArgumentException(
                                    error?.localizedDescription ?: "Não foi possível ler a foto selecionada."))
                            }
                        }
                    }
                }
            }
            photoDelegate = delegate
            val configuration = PHPickerConfiguration().apply {
                selectionLimit = 1
                filter = PHPickerFilter.imagesFilter
            }
            val picker = PHPickerViewController(configuration = configuration).apply { this.delegate = delegate }
            val presenter = keyWindow()?.rootViewController
            if (presenter == null) {
                photoDelegate = null
                continuation.resumeWithException(IllegalStateException("Não foi possível abrir as fotos."))
            } else presenter.presentViewController(picker, animated = true, completion = null)
        } ?: return null
        return withContext(Dispatchers.Main) {
            val image = UIImage.imageWithData(data)
                ?: throw IllegalArgumentException("Selecione uma imagem válida.")
            val (width, height) = image.size.useContents { width to height }
            val scale = minOf(1.0, 512.0 / maxOf(width, height))
            val jpegImage = if (scale < 1.0) {
                val targetWidth = width * scale
                val targetHeight = height * scale
                UIGraphicsBeginImageContextWithOptions(CGSizeMake(targetWidth, targetHeight), false, 1.0)
                try {
                    image.drawInRect(CGRectMake(0.0, 0.0, targetWidth, targetHeight))
                    UIGraphicsGetImageFromCurrentImageContext() ?: image
                } finally { UIGraphicsEndImageContext() }
            } else image
            val jpeg = UIImageJPEGRepresentation(jpegImage, 0.82)
                ?: throw IllegalArgumentException("Não foi possível preparar a foto.")
            val encoded = "data:image/jpeg;base64," + jpeg.base64EncodedStringWithOptions(0uL)
            if (encoded.length > 200_000) throw IllegalArgumentException("A foto é muito grande.")
            encoded
        }
    }

    override suspend fun loadProfileImage(photoUrl: String): ByteArray? = withContext(Dispatchers.Default) {
        val data = if (photoUrl.startsWith("data:") && photoUrl.contains(",")) {
            NSData.create(base64EncodedString = photoUrl.substringAfter(','), options = 0uL)
        } else {
            NSURL.URLWithString(photoUrl)?.let { NSData.dataWithContentsOfURL(it) }
        } ?: return@withContext null
        if (data.length > 5uL * 1024uL * 1024uL) return@withContext null
        ByteArray(data.length.toInt()).apply {
            if (isNotEmpty()) usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
        }
    }

    override fun openAttachment(name: String, encodedData: String, mimeType: String): Boolean {
        if (encodedData.isBlank()) return false
        val data = NSData.create(base64EncodedString = encodedData, options = 0uL) ?: return false
        val safeName = name.ifBlank { "anexo" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val path = NSTemporaryDirectory() + "pop-attachment-" + safeName
        if (!data.writeToFile(path, atomically = true)) return false
        val url = NSURL.fileURLWithPath(path)
        val presenter = keyWindow()?.rootViewController ?: return false
        presenter.presentViewController(
            UIActivityViewController(activityItems = listOf(url), applicationActivities = null),
            animated = true, completion = null)
        return true
    }

    override suspend fun signInWithGoogle(): AuthResult =
        AuthResult.Failure("Use o acesso por e-mail ou sua conta Apple neste iPhone.")

    override suspend fun signInWithApple(): AuthResult = suspendCancellableCoroutine { continuation ->
        val delegate = AppleAuthorizationDelegate { credential, error ->
            if (credential == null) {
                appleDelegate = null
                if (continuation.isActive) continuation.resume(AuthResult.Failure(error ?: "Login Apple cancelado."))
                return@AppleAuthorizationDelegate
            }
            val identityToken = credential.identityToken?.let {
                NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString()
            }
            if (identityToken.isNullOrBlank()) {
                appleDelegate = null
                if (continuation.isActive) continuation.resume(AuthResult.Failure("A Apple não retornou uma credencial válida."))
                return@AppleAuthorizationDelegate
            }
            val email = credential.email.orEmpty()
            val name = listOfNotNull(credential.fullName?.givenName, credential.fullName?.familyName)
                .joinToString(" ").trim()
            mainScope.launch {
                val response = apiRequest(
                    path = "auth/apple",
                    method = "POST",
                    body = json.encodeToString(
                        AppleAuthPayload(identityToken = identityToken, name = name.ifBlank { null }, email = email.ifBlank { null }),
                    ),
                )
                val result = if (response.successful) {
                    runCatching { json.decodeFromString<ApiSession>(response.body) }
                        .fold(
                            onSuccess = { session ->
                                AuthResult.Success(
                                    UserProfile(session.user.id, session.user.name, session.user.email, session.user.photoUrl),
                                    session.token,
                                )
                            },
                            onFailure = { AuthResult.Failure("O servidor retornou uma sessão inválida.") },
                        )
                } else {
                    AuthResult.Failure(
                        runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                            ?: "Não foi possível entrar com a Apple.",
                    )
                }
                appleDelegate = null
                if (continuation.isActive) continuation.resume(result)
            }
        }
        appleDelegate = delegate
        val request = ASAuthorizationAppleIDProvider().createRequest().apply {
            requestedScopes = listOf(ASAuthorizationScopeFullName, ASAuthorizationScopeEmail)
        }
        ASAuthorizationController(listOf(request)).apply {
            this.delegate = delegate
            presentationContextProvider = delegate
            performRequests()
        }
    }

    override suspend fun apiRequest(
        path: String,
        method: String,
        body: String?,
        token: String?,
        workspaceId: String?,
    ): ApiResponse = suspendCancellableCoroutine { continuation ->
        val configuredBase = NSBundle.mainBundle.objectForInfoDictionaryKey("POP_API_BASE_URL") as? String
        val base = configuredBase?.trim()?.trimEnd('/').orEmpty()
        val url = NSURL.URLWithString("$base/${path.trimStart('/')}")
        if (base.isBlank() || url == null) {
            continuation.resume(ApiResponse(0, "{\"error\":\"URL da API não configurada.\"}"))
            return@suspendCancellableCoroutine
        }
        // requestWithURL: e declarado em NSURLRequest, entao o binding devolve o tipo imutavel;
        // sem o cast os setters de NSMutableURLRequest nao existem para o compilador.
        val request = (NSMutableURLRequest.requestWithURL(url) as NSMutableURLRequest).apply {
            setHTTPMethod(method)
            setValue("application/json", forHTTPHeaderField = "Accept")
            if (!token.isNullOrBlank()) setValue("Bearer $token", forHTTPHeaderField = "Authorization")
            if (!workspaceId.isNullOrBlank()) setValue(workspaceId, forHTTPHeaderField = "X-Workspace-Id")
            if (body != null) {
                setValue("application/json; charset=utf-8", forHTTPHeaderField = "Content-Type")
                setHTTPBody((body as NSString).dataUsingEncoding(NSUTF8StringEncoding))
            }
        }
        // Os tipos dos parametros sao explicitos porque dataTaskWithRequest tem sobrecarga com e
        // sem completion handler; sem eles a resolucao falha e a lambda inteira fica sem tipo.
        val task = NSURLSession.sharedSession.dataTaskWithRequest(
            request,
        ) { data: NSData?, response: NSURLResponse?, error: NSError? ->
            if (continuation.isActive) {
                val status = (response as? NSHTTPURLResponse)?.statusCode?.toInt() ?: 0
                val responseBody = data
                    ?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString() }
                    .orEmpty()
                val fallback = error?.localizedDescription
                    ?.let { message -> "{\"error\":${json.encodeToString(message)}}" }
                    .orEmpty()
                continuation.resume(ApiResponse(status, responseBody.ifBlank { fallback }))
            }
        }
        continuation.invokeOnCancellation { task.cancel() }
        task.resume()
    }

    /**
     * Espelha os lembretes locais do Android: distintivo com o total pendente e uma notificacao
     * local para cada atividade com data e hora ainda no futuro.
     */
    override fun updateNotifications(tasks: List<PopTask>, firstName: String) {
        val pending = tasks.count { !it.completed }
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val reminders = tasks
            .asSequence()
            .filter { !it.completed }
            .flatMap { task -> scheduledAt(task).map { moment -> task to moment }.asSequence() }
            .filter { pair -> pair.second > now }
            .sortedBy { pair -> pair.second }
            .take(MAX_SCHEDULED_REMINDERS)
            .toList()

        mainScope.launch {
            UIApplication.sharedApplication.applicationIconBadgeNumber = pending.toLong()
            UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
                UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
            ) { granted, _ ->
                if (granted) mainScope.launch { scheduleReminders(reminders, firstName) }
            }
        }
    }

    override suspend fun availableUpdate(): AppUpdate? = suspendCancellableCoroutine { continuation ->
        val bundleId = NSBundle.mainBundle.bundleIdentifier.orEmpty()
        val currentVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
        val lookupUrl = NSURL.URLWithString(
            "https://itunes.apple.com/lookup?bundleId=$bundleId&country=br",
        )
        if (bundleId.isBlank() || currentVersion.isNullOrBlank() || lookupUrl == null) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        val task = NSURLSession.sharedSession.dataTaskWithURL(
            lookupUrl,
        ) { data: NSData?, _: NSURLResponse?, _: NSError? ->
            val update = data
                ?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString() }
                ?.let { body -> runCatching { json.decodeFromString<AppStoreLookupResponse>(body) }.getOrNull() }
                ?.results
                ?.firstOrNull()
                ?.takeIf { result -> isNewerVersion(result.version, currentVersion) && result.trackViewUrl.isNotBlank() }
                ?.let { result -> AppUpdate(result.version, result.trackViewUrl) }
            if (continuation.isActive) continuation.resume(update)
        }
        continuation.invokeOnCancellation { task.cancel() }
        task.resume()
    }

    private fun scheduleReminders(reminders: List<Pair<PopTask, LocalDateTime>>, firstName: String) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        // O aplicativo nao cria outras notificacoes locais, entao recriar a lista mantem tudo em dia.
        center.removeAllPendingNotificationRequests()
        val owner = firstName.trim()
        reminders.forEach { pair ->
            val task = pair.first
            val moment = pair.second
            val content = UNMutableNotificationContent().apply {
                setTitle(tituloDoAviso(owner, antecedenciaDoLembrete(task.reminder) ?: 0))
                setBody(task.title.ifBlank { "Você tem uma atividade agendada." })
                // O som personalizado exige CAF/AIFF/WAV; pop_notification.mp3 nao serve aqui.
                setSound(UNNotificationSound.defaultSound)
            }
            val components = NSDateComponents().apply {
                year = moment.year.toLong()
                month = moment.monthNumber.toLong()
                day = moment.dayOfMonth.toLong()
                hour = moment.hour.toLong()
                minute = moment.minute.toLong()
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
            center.addNotificationRequest(
                // A hora entra no identificador: com o id sozinho, cada horario da serie substituiria
                // o anterior e so o ultimo tocaria.
                UNNotificationRequest.requestWithIdentifier(
                    "pop-task-" + task.id + "-" + moment.hour + "-" + moment.minute,
                    content,
                    trigger,
                ),
                null,
            )
        }
    }

    /**
     * A conta mora no commonMain (`momentosDoAviso`), onde a previa a exercita. Ate o A1 isto tocava
     * TODA tarefa com horario, na hora exata, e nem lia o lembrete; o Android so toca com lembrete,
     * na hora menos a antecedencia. Regra do Android, adotada em 27/11.
     */
    private fun scheduledAt(task: PopTask): List<LocalDateTime> = momentosDoAviso(task)

    override fun observeForeground(onForeground: () -> Unit) {
        // Registrado uma unica vez: o observador vive tanto quanto o processo, como o proprio
        // MainViewController, entao nao ha o que remover.
        if (foregroundObserver != null) return
        foregroundObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            UIApplicationWillEnterForegroundNotification,
            null,
            NSOperationQueue.mainQueue,
        ) { _ -> onForeground() }
    }

    override fun applyTheme(light: Boolean) {
        mainScope.launch {
            keyWindow()?.overrideUserInterfaceStyle =
                if (light) UIUserInterfaceStyle.UIUserInterfaceStyleLight
                else UIUserInterfaceStyle.UIUserInterfaceStyleDark
        }
    }

    override fun playActionSound() {
        AudioServicesPlaySystemSound(ACTION_SOUND_ID)
    }

    override fun openSupportEmail() {
        NSURL.URLWithString("mailto:contato@poporganize.com.br")?.let { UIApplication.sharedApplication.openURL(it) }
    }

    override fun openExternalUrl(url: String) {
        NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it) }
    }

    internal fun keyWindow(): UIWindow? {
        val application = UIApplication.sharedApplication
        return application.keyWindow
            ?: application.windows.filterIsInstance<UIWindow>().firstOrNull()
    }
}

private class DocumentPickerDelegate(private val complete: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        complete(didPickDocumentsAtURLs.firstOrNull() as? NSURL)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        complete(null)
    }
}

private class PhotoPickerDelegate(private val complete: (PHPickerResult?) -> Unit) :
    NSObject(), PHPickerViewControllerDelegateProtocol {
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        complete(didFinishPicking.firstOrNull() as? PHPickerResult)
    }
}

private fun isNewerVersion(candidate: String, current: String): Boolean {
    val candidateParts = candidate.split('.').map { it.toIntOrNull() ?: 0 }
    val currentParts = current.split('.').map { it.toIntOrNull() ?: 0 }
    val size = maxOf(candidateParts.size, currentParts.size)
    for (index in 0 until size) {
        val candidatePart = candidateParts.getOrElse(index) { 0 }
        val currentPart = currentParts.getOrElse(index) { 0 }
        if (candidatePart != currentPart) return candidatePart > currentPart
    }
    return false
}

@kotlinx.serialization.Serializable
private data class AppStoreLookupResponse(val results: List<AppStoreLookupResult> = emptyList())

@kotlinx.serialization.Serializable
private data class AppStoreLookupResult(
    val version: String = "",
    val trackViewUrl: String = "",
)

@kotlinx.serialization.Serializable
private data class AppleAuthPayload(
    val identityToken: String,
    val name: String? = null,
    val email: String? = null,
)

private class AppleAuthorizationDelegate(
    private val complete: (ASAuthorizationAppleIDCredential?, String?) -> Unit,
) : NSObject(), ASAuthorizationControllerDelegateProtocol, ASAuthorizationControllerPresentationContextProvidingProtocol {
    override fun authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithAuthorization: ASAuthorization,
    ) {
        val credential = didCompleteWithAuthorization.credential as? ASAuthorizationAppleIDCredential
        complete(credential, if (credential == null) "Não foi possível ler a conta Apple." else null)
    }

    override fun authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithError: NSError,
    ) {
        complete(null, didCompleteWithError.localizedDescription)
    }

    override fun presentationAnchorForAuthorizationController(controller: ASAuthorizationController): ASPresentationAnchor =
        IosPlatformServices.keyWindow() ?: error("Janela principal indisponível")
}
