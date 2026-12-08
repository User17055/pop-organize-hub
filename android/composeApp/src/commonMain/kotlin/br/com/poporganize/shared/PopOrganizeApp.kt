package br.com.poporganize.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.decodeToImageBitmap
import br.com.poporganize.shared.resources.Res
import br.com.poporganize.shared.resources.email_code_message
import br.com.poporganize.shared.resources.onboarding_organize
import br.com.poporganize.shared.resources.onboarding_team
import br.com.poporganize.shared.resources.onboarding_track

@Composable
fun PopOrganizeApp(platform: PopPlatformServices) {
    val store = remember(platform) { PopStore(platform) }
    val state = store.state
    val scope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var dismissedUpdateVersion by remember { mutableStateOf<String?>(null) }

    suspend fun checkForUpdate() {
        val update = runCatching { platform.availableUpdate() }.getOrNull()
        availableUpdate = update?.takeUnless { it.version == dismissedUpdateVersion }
    }

    SideEffect { platform.applyTheme(state.theme == PopThemeMode.Light) }

    LaunchedEffect(platform) {
        checkForUpdate()
        platform.observeForeground {
            store.refreshNow()
            scope.launch { checkForUpdate() }
        }
    }

    PopTheme(light = state.theme == PopThemeMode.Light) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            when {
                !state.onboardingComplete -> OnboardingScreen(store::finishOnboarding)
                state.currentUser == null && !state.guestMode -> LoginScreen(store, platform)
                else -> MainScreen(store, platform)
            }
        }
        availableUpdate?.let { update ->
            // LocalUriHandler, e nao o openExternalUrl: ver a nota em SettingsScreen.
            val abridor = LocalUriHandler.current
            AlertDialog(
                onDismissRequest = {
                    dismissedUpdateVersion = update.version
                    availableUpdate = null
                },
                title = { Text("Nova versão disponível", fontWeight = FontWeight.Bold) },
                text = { Text("A versão ${update.version} do Pop Organize está disponível. Atualize para receber as melhorias mais recentes.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            dismissedUpdateVersion = update.version
                            availableUpdate = null
                            runCatching { abridor.openUri(update.storeUrl) }
                        },
                    ) { Text("Atualizar") }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedUpdateVersion = update.version
                            availableUpdate = null
                        },
                    ) { Text("Depois") }
                },
            )
        }
    }
}

@Composable
private fun PopLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    // O ponto azul acompanha o tamanho da letra em vez de ser fixo em 17dp: em escala reduzida, um
    // ponto que nao encolhe junto deixa de ser a letra "o" e vira uma bolinha ao lado do texto.
    val dot = with(LocalDensity.current) { (fontSize.toPx() * 0.72f).toDp() }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "P",
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
        )
        Box(Modifier.padding(horizontal = 1.dp).size(dot).background(PopBlue, CircleShape))
        Text(
            text = "p Organize",
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        Triple("Organize tudo em um só lugar", "Crie tarefas, defina prazos e acompanhe suas atividades.", Icons.Rounded.TaskAlt),
        Triple("Trabalhe junto com sua equipe", "Distribua atividades para pessoas, setores e grupos.", Icons.Rounded.Groups),
        Triple("Acompanhe cada etapa", "Receba lembretes e não deixe um prazo passar.", Icons.Rounded.NotificationsActive),
    )
    var page by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1E1E))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 28.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PopLogo(fontSize = 29.sp, color = Color.White)
        AnimatedContent(targetState = page, modifier = Modifier.weight(1f)) { index ->
            val item = pages[index]
            val illustration = when (index) {
                0 -> Res.drawable.onboarding_organize
                1 -> Res.drawable.onboarding_team
                else -> Res.drawable.onboarding_track
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(320.dp),
                )
                Spacer(Modifier.height(38.dp))
                Text(
                    buildAnnotatedString {
                        when (index) {
                            0 -> {
                                append("Organize ")
                                withStyle(SpanStyle(color = PopBlue)) { append("tudo") }
                                append(" em um só lugar")
                            }
                            1 -> {
                                append("Trabalhe junto com sua ")
                                withStyle(SpanStyle(color = PopBlue)) { append("equipe") }
                            }
                            else -> {
                                append("Acompanhe ")
                                withStyle(SpanStyle(color = PopBlue)) { append("cada") }
                                append(" etapa")
                            }
                        }
                    },
                    color = Color.White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    item.second,
                    color = Color.White.copy(alpha = .58f),
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            pages.indices.forEach { index ->
                Box(
                    Modifier.size(if (index == page) 32.dp else 10.dp, 10.dp)
                        .background(if (index == page) PopBlue else Color.White, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(30.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OnboardingButton(
                text = if (page == 0) "Pular" else "Voltar",
                background = Color.White.copy(alpha = .1f),
                foreground = Color.White,
                modifier = Modifier.weight(1f),
                onClick = { if (page == 0) onFinish() else page-- },
            )
            OnboardingButton(
                text = if (page == pages.lastIndex) "Começar" else "Próximo",
                background = if (page == pages.lastIndex) Color.White else PopBlue,
                foreground = if (page == pages.lastIndex) PopBlue else Color.White,
                modifier = Modifier.weight(1f),
                onClick = { if (page == pages.lastIndex) onFinish() else page++ },
            )
        }
    }
}

@Composable
private fun OnboardingButton(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = background,
        contentColor = foreground,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.height(56.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LoginScreen(store: PopStore, platform: PopPlatformServices) {
    var stage by remember { mutableStateOf(LoginStage.Choose) }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    // Erro e aviso eram a mesma variavel, sempre pintada com a cor de erro: "Código enviado para
    // seu e-mail" aparecia em vermelho e era lida como falha.
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var feedbackInfo by remember { mutableStateOf<String?>(null) }
    var resendIn by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(resendIn) {
        if (resendIn > 0) {
            delay(1000)
            resendIn -= 1
        }
    }

    fun requestCode(resending: Boolean) {
        busy = true
        feedbackError = null
        feedbackInfo = null
        scope.launch {
            val error = store.requestEmailCode(email)
            if (error != null) {
                feedbackError = error
            } else {
                stage = LoginStage.Code
                code = ""
                resendIn = 30
                feedbackInfo = if (resending) "Novo código enviado." else "Enviamos um código para ${email.trim()}."
            }
            busy = false
        }
    }

    fun confirmCode() {
        if (busy || code.length != 6) return
        busy = true
        feedbackError = null
        feedbackInfo = null
        scope.launch {
            val error = store.verifyEmailCode(email, code)
            if (error != null) {
                feedbackError = error
                code = ""
            }
            busy = false
        }
    }

    // O Android esconde o teclado ao completar os 6 digitos mas nao envia, o que deixa um toque
    // sobrando no fim de todo login. Aqui o codigo completo ja confirma sozinho.
    LaunchedEffect(code) {
        if (code.length == 6) confirmCode()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PopLogo()

        // O vazio fica todo AQUI, num lugar so. Antes esta Column tinha weight(1f): ela absorvia
        // o espaco livre inteiro e centralizava o titulo dentro dele, o que abria DOIS vazios --
        // um entre o logo e o titulo, outro entre o titulo e os botoes. No iPhone o resultado
        // eram tres blocos boiando, com o conteudo espremido nas pontas da tela.
        Spacer(Modifier.weight(1f))

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(targetState = stage, label = "loginTitle") { current ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (current == LoginStage.Code) {
                        Image(
                            painter = painterResource(Res.drawable.email_code_message),
                            contentDescription = "Mensagem com código de confirmação",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(132.dp).padding(bottom = 8.dp),
                        )
                    }
                    Text(
                        when (current) {
                            LoginStage.Choose -> "Comece por aqui"
                            LoginStage.Email -> "Entre com seu e-mail"
                            LoginStage.Code -> "Verifique seu e-mail"
                        },
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        when (current) {
                            LoginStage.Choose -> "Escolha como você quer continuar."
                            LoginStage.Email -> "Use a mesma conta no Android, iPhone e painel web."
                            LoginStage.Code -> "Digite o código de 6 números que enviamos para você."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        AnimatedContent(targetState = stage, label = "loginActions") { current ->
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (current) {
                    LoginStage.Choose -> {
                        if (platform.supportsAppleSignIn) {
                            AppleSignInButton(
                                enabled = !busy,
                                lightBackground = store.state.theme == PopThemeMode.Light,
                                onClick = {
                                    busy = true
                                    feedbackError = null
                                    scope.launch {
                                        feedbackError = store.completeSignIn(platform.signInWithApple())
                                        busy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                            )
                        }
                        if (platform.supportsGoogleSignIn) {
                            OutlinedButton(
                                enabled = !busy,
                                onClick = {
                                    busy = true
                                    feedbackError = null
                                    scope.launch {
                                        feedbackError = store.completeSignIn(platform.signInWithGoogle())
                                        busy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                            ) { Text(if (busy) "Conectando..." else "Continuar com Google") }
                        }
                        Button(
                            enabled = !busy,
                            onClick = { stage = LoginStage.Email; feedbackError = null; feedbackInfo = null },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Icon(Icons.Rounded.Email, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Entrar com e-mail", fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            HorizontalDivider(Modifier.weight(1f))
                            Text(
                                "ou",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                            HorizontalDivider(Modifier.weight(1f))
                        }
                        OutlinedButton(
                            onClick = store::continueAsGuest,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) { Text("Continuar sem uma conta") }
                    }

                    LoginStage.Email -> {
                        OutlinedTextField(
                            email,
                            { email = it; feedbackError = null },
                            enabled = !busy,
                            label = { Text("E-mail") },
                            singleLine = true,
                            // Sem isto o iPhone abre o teclado alfabetico padrao, sem @ nem ponto.
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            // contains("@") aceitava o proprio "@" sozinho; a expressao e a mesma
                            // do servidor, entao a recusa vem antes de gastar uma ida a rede.
                            enabled = !busy && isValidEmail(email),
                            onClick = { requestCode(resending = false) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text("Enviar código", fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(
                            enabled = !busy,
                            onClick = { stage = LoginStage.Choose; feedbackError = null; feedbackInfo = null },
                        ) { Text("Voltar para outras opções") }
                    }

                    LoginStage.Code -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Email, null, tint = PopBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(9.dp))
                                Text(
                                    email.trim(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        EmailOtpField(
                            value = code,
                            onValueChange = { code = it; feedbackError = null },
                            enabled = !busy,
                        )
                        if (busy) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        }
                        TextButton(
                            enabled = !busy && resendIn == 0,
                            onClick = { requestCode(resending = true) },
                        ) { Text(if (resendIn > 0) "Reenviar em ${resendIn}s" else "Reenviar código") }
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                stage = LoginStage.Email
                                code = ""
                                resendIn = 0
                                feedbackError = null
                                feedbackInfo = null
                            },
                        ) { Text("Usar outro e-mail") }
                    }
                }
            }
        }

        // O aviso ficava no fim de uma lista rolavel: com o teclado aberto num iPhone pequeno ele
        // nascia fora da tela e o toque parecia nao ter feito nada.
        //
        // E depois disso ele ainda era 12sp cinza-avermelhado, centralizado, abaixo de tudo. Quando
        // o login com Apple falhou no primeiro iPhone que rodou o app, o motivo EXATO da falha
        // estava escrito ali -- e passou despercebido, porque o texto mais importante da tela era o
        // desenhado como menos importante. Custou uma ida e volta inteira de diagnostico.
        Spacer(Modifier.height(14.dp))
        val feedbackTexto = feedbackError ?: feedbackInfo.orEmpty()
        if (feedbackTexto.isNotBlank()) {
            val ehErro = feedbackError != null
            val tinta = if (ehErro) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (ehErro) {
                            MaterialTheme.colorScheme.error.copy(alpha = .12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        MaterialTheme.shapes.medium,
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (ehErro) Icons.Rounded.ErrorOutline else Icons.Rounded.Email,
                    null,
                    tint = tinta,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    feedbackTexto,
                    color = tinta,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
    }
}

private enum class LoginStage { Choose, Email, Code }

/**
 * Seis caixas desenhadas sobre um campo invisivel. Um OutlinedTextField comum nao mostra quantos
 * digitos faltam, e e o ponto de maior desistencia de qualquer login por codigo.
 */
@Composable
private fun EmailOtpField(value: String, onValueChange: (String) -> Unit, enabled: Boolean) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(6)) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
        ),
        // O texto real fica invisivel: quem aparece sao as caixas do decorationBox.
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(6) { index ->
                    val filled = index < value.length
                    val isNext = index == value.length
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .border(
                                width = if (isNext) 2.dp else 1.dp,
                                color = when {
                                    isNext -> PopBlue
                                    filled -> MaterialTheme.colorScheme.outline
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = .5f)
                                },
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (filled) value[index].toString() else "",
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        },
    )
}


private enum class MainTab(val label: String, val icon: ImageVector) {
    Dashboard("Início", Icons.Rounded.Home),
    Tasks("Tarefas", Icons.Rounded.TaskAlt),
    Calendar("Calendário", Icons.Rounded.CalendarMonth),
    More("Mais", Icons.Rounded.MoreHoriz),
}

private enum class MorePage { Menu, Team, Sectors, Groups, Reports, Permissions, Settings }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(store: PopStore, platform: PopPlatformServices) {
    var tab by remember { mutableStateOf(MainTab.Dashboard) }
    var morePage by remember { mutableStateOf(MorePage.Menu) }
    var showMoreSheet by remember { mutableStateOf(false) }
    // Numero do Inicio tocado. Vale ate tocar no X do filtro ou na propria aba Tarefas, que volta a
    // mostrar tudo: quem toca na aba espera a lista inteira, nao a ultima filtragem.
    var filtroTarefas by remember { mutableStateOf<FiltroRapido?>(null) }
    var selectedListId by remember { mutableStateOf<String?>(null) }
    var showOrganizer by remember { mutableStateOf(false) }
    var showTaskEditor by remember { mutableStateOf(false) }
    val canViewCalendar =
        store.state.workspace != WorkspaceKind.Company || store.permissions.canViewCalendar

    LaunchedEffect(canViewCalendar, tab) {
        if (!canViewCalendar && tab == MainTab.Calendar) tab = MainTab.Dashboard
    }
    LaunchedEffect(store.state.workspace, store.state.selectedCompanyId) { selectedListId = null }

    // store.message carrega o retorno das acoes de servidor (criar empresa, criar setor,
    // convidar pessoa, sincronizar). Ate agora ela so aparecia dentro de Configuracoes, entao
    // uma falha na tela de Equipe nao dava sinal nenhum ao usuario.
    val snackbarHostState = remember { SnackbarHostState() }
    var lastMessage by remember { mutableStateOf(store.message) }
    LaunchedEffect(store.message) {
        if (store.message != lastMessage) {
            lastMessage = store.message
            snackbarHostState.showSnackbar(store.message)
        }
    }

    // A area segura de BAIXO nao entra aqui de proposito -- quem cuida dela e a barra de abas.
    //
    // Com `safeDrawing` inteiro, o Scaffold empurrava tambem a barra de abas para dentro da area
    // segura: a barra terminava ACIMA do indicador de home, e a faixa que sobrava embaixo mostrava
    // a cor de fundo do Scaffold (`background`) enquanto a barra usa `surface`. Como as duas cores
    // diferem nos dois temas, sobrava uma tira morta visivel -- escura no tema escuro, cinza-azulada
    // no claro. Apontado em aparelho em 27/08.
    //
    // `safeDrawing` inclui o teclado (ime), entao NAO somar `imePadding()` junto: a barra de abas
    // ja sobe sozinha quando o teclado abre, e as duas coisas juntas dobrariam o deslocamento.
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { WorkspaceHeader(store,
            onAccount = { morePage = MorePage.Menu; showMoreSheet = true },
            onOrganizer = { showOrganizer = true }) },
        bottomBar = {
            val insetsInferior = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(insetsInferior)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(29.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = .98f),
                    tonalElevation = 3.dp,
                    shadowElevation = 18.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MainTab.entries.filter { item ->
                            item != MainTab.Calendar || canViewCalendar
                        }.forEach { item ->
                            val selected = tab == item
                            val fundo by animateColorAsState(
                                targetValue = if (selected) PopBlue else Color.Transparent,
                                animationSpec = tween(180),
                                label = "nav-background",
                            )
                            val cor by animateColorAsState(
                                targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(160),
                                label = "nav-content",
                            )
                            val escala by animateFloatAsState(
                                targetValue = if (selected) 1.045f else 1f,
                                animationSpec = spring(dampingRatio = .72f, stiffness = 420f),
                                label = "nav-scale",
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(57.dp)
                                    .scale(escala)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(fundo)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        if (item == MainTab.More) {
                                            morePage = MorePage.Menu
                                            showMoreSheet = true
                                        } else {
                                            tab = item
                                        }
                                        if (item == MainTab.Tasks) filtroTarefas = null
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(item.icon, item.label, tint = cor, modifier = Modifier.size(if (selected) 23.dp else 22.dp))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    item.label,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    maxLines = 1,
                                    color = cor,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (tab == MainTab.Tasks && store.permissions.canCreateTasks) {
                FloatingActionButton(onClick = { showTaskEditor = true },
                    containerColor = PopBlue, contentColor = Color.White, shape = CircleShape,
                    modifier = Modifier.padding(20.dp)) {
                    Icon(Icons.Rounded.Add, "Nova tarefa")
                }
            }
        },
    ) { padding ->
        Crossfade(targetState = tab, animationSpec = tween(170), label = "page-crossfade", modifier = Modifier.padding(padding)) { selected ->
            when (selected) {
                MainTab.Dashboard -> Refreshable(store) {
                    DashboardScreen(
                        store,
                        onSeeAllTasks = {
                            filtroTarefas = null
                            tab = MainTab.Tasks
                        },
                        onAbrirFiltro = {
                            filtroTarefas = it
                            tab = MainTab.Tasks
                        },
                    )
                }
                MainTab.Tasks -> Refreshable(store) {
                    TasksScreenAndroidParity(
                        store,
                        filtro = filtroTarefas,
                        onLimparFiltro = { filtroTarefas = null },
                        selectedListId = selectedListId,
                        onSelectList = { selectedListId = it },
                    )
                }
                MainTab.Calendar -> Refreshable(store) { CalendarScreen(store) }
                MainTab.More -> DashboardScreen(store, onSeeAllTasks = { tab = MainTab.Tasks }, onAbrirFiltro = {
                    filtroTarefas = it
                    tab = MainTab.Tasks
                })
            }
        }
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false; morePage = MorePage.Menu },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            dragHandle = null,
        ) {
            Column(Modifier.fillMaxWidth().fillMaxHeight(.9f)) {
                if (morePage != MorePage.Menu) {
                    PageHeader(
                        title = when (morePage) {
                            MorePage.Team -> "Equipe"
                            MorePage.Sectors -> "Setores"
                            MorePage.Groups -> "Grupos"
                            MorePage.Reports -> "Relatórios"
                            MorePage.Permissions -> "Permissões"
                            MorePage.Settings -> "Configurações"
                            MorePage.Menu -> "Mais"
                        },
                        onBack = { morePage = MorePage.Menu },
                    )
                }
                AnimatedContent(targetState = morePage, label = "more-page", modifier = Modifier.weight(1f)) { page ->
                    when (page) {
                        MorePage.Menu -> MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Team -> if (store.permissions.canViewEmployees) TeamScreen(store)
                            else MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Sectors -> if (store.permissions.canViewDepartments) SectorsScreen(store)
                            else MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Groups -> if (store.permissions.canViewGroups) GroupsScreen(store)
                            else MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Reports -> if (store.permissions.canViewReports) ReportsScreen(store)
                            else MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Permissions -> if (store.permissions.canManagePermissions) PermissionsScreen(store)
                            else MoreScreen(store = store, onPage = { morePage = it })
                        MorePage.Settings -> SettingsScreen(store, platform)
                    }
                }
            }
        }
    }

    if (showOrganizer) {
        TaskOrganizerDrawer(store, store.visibleTasks, onDismiss = { showOrganizer = false },
            onOpenList = { list ->
                selectedListId = list.id
                tab = MainTab.Tasks
                showOrganizer = false
            })
    }

    if (showTaskEditor) TaskEditorDialog(store = store, onDismiss = { showTaskEditor = false })
}

/**
 * Puxar-para-atualizar. So faz sentido com sessao: no modo convidado nao ha servidor de onde
 * buscar, entao o gesto e desligado em vez de girar sem efeito.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Refreshable(store: PopStore, content: @Composable () -> Unit) {
    if (store.state.apiToken.isNullOrBlank()) {
        content()
        return
    }
    PullToRefreshBox(
        isRefreshing = store.syncing,
        onRefresh = store::refreshNow,
        modifier = Modifier.fillMaxSize(),
    ) { content() }
}

@Composable
private fun WorkspaceHeader(store: PopStore, onAccount: () -> Unit, onOrganizer: () -> Unit) {
    val photoUrl = store.state.currentUser?.avatarUrl.orEmpty()
    val profileImage by produceState<ImageBitmap?>(null, photoUrl) {
        value = if (photoUrl.isBlank()) null else
            runCatching { store.loadProfileImage(photoUrl)?.decodeToImageBitmap() }.getOrNull()
    }
    var showMenu by remember { mutableStateOf(false) }
    var showCompanyEditor by remember { mutableStateOf(false) }

    val company = store.selectedCompany
    val inCompany = store.state.workspace == WorkspaceKind.Company && company != null
    // createCompany() ignora a chamada sem sessão ou a partir da terceira empresa; não oferecer
    // a opção nesses casos evita um item de menu que não faz nada.
    val canCreateCompany = !store.state.apiToken.isNullOrBlank() && store.state.companies.size < 3
    val canSwitch = store.state.companies.isNotEmpty() || canCreateCompany

    Surface(color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(onClick = onOrganizer, modifier = Modifier.align(Alignment.CenterStart).size(40.dp)) {
                Icon(Icons.Rounded.Menu, "Abrir organização", modifier = Modifier.size(24.dp))
            }
            Box(Modifier.width(220.dp), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier.clickable(enabled = canSwitch) { showMenu = true },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        Text(
                            if (inCompany) company!!.name else "Meu espaço",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (canSwitch) {
                        Icon(
                            Icons.Rounded.ExpandMore,
                            "Trocar de espaço",
                            tint = PopBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Meu espaço") },
                        leadingIcon = { Icon(Icons.Rounded.Person, null) },
                        trailingIcon = {
                            if (!inCompany) Icon(Icons.Rounded.Check, null, tint = PopBlue)
                        },
                        onClick = {
                            showMenu = false
                            store.selectPersonal()
                        },
                    )
                    store.state.companies.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.name) },
                            leadingIcon = { Icon(Icons.Rounded.Business, null) },
                            trailingIcon = {
                                if (inCompany && company!!.id == item.id) {
                                    Icon(Icons.Rounded.Check, null, tint = PopBlue)
                                }
                            },
                            onClick = {
                                showMenu = false
                                store.selectCompany(item.id)
                            },
                        )
                    }
                    if (canCreateCompany) {
                        DropdownMenuItem(
                            text = { Text("Criar empresa") },
                            leadingIcon = { Icon(Icons.Rounded.Add, null, tint = PopBlue) },
                            onClick = {
                                showMenu = false
                                showCompanyEditor = true
                            },
                        )
                    }
                }
            }
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable(onClick = onAccount),
                contentAlignment = Alignment.Center,
            ) {
                if (profileImage != null) Image(profileImage!!, "Conta", Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop)
                else Icon(Icons.Rounded.Person, "Conta", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }

    if (showCompanyEditor) CompanyEditorDialog(store) { showCompanyEditor = false }
}

@Composable
private fun PageHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Voltar") }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PreviousDashboardScreen(
    store: PopStore,
    onSeeAllTasks: () -> Unit,
    onAbrirFiltro: (FiltroRapido) -> Unit,
) {
    val tasks = store.visibleTasks
    // Sem `remember`: com chave nenhuma, este valor viveria enquanto a composicao vivesse, e as
    // linhas de tarefa logo abaixo chamam todayDate() fresco. Com o app aberto atravessando a
    // meia-noite, o cartao de cima ainda contava a tarefa de ontem como "para hoje" enquanto a
    // linha de baixo ja escrevia "Ontem" -- duas afirmacoes contrarias sobre a mesma tarefa, uma
    // acima da outra. Recalcular e barato, e os `remember(tasks, today)` seguintes continuam
    // estaveis porque LocalDate tem igualdade estrutural: so invalidam quando o dia vira mesmo.
    val today = todayDate()
    val userName = store.state.currentUser?.firstName ?: "você"
    val shown = 4

    // "Hoje" e "atrasada" sao contas SEPARADAS, e a separacao custou caro para ser aprendida.
    //
    // Primeiro erro (corrigido em 26/08): o filtro era `offset <= 0`, sem piso, e pegava TODA
    // tarefa de hoje ou de qualquer dia passado, concluida ou nao. `completed` e `total` viravam o
    // acumulado de vida inteira e o anel so subia -- em dois meses ele travaria perto de 97% e
    // deixaria de significar coisa alguma.
    //
    // Segundo erro (este, corrigido em 27/08): o conserto anterior juntou hoje + atrasadas em
    // aberto numa lista so, com o argumento de que "atrasada tambem e para hoje". Defensavel no
    // papel, desmentido pelo primeiro contato com dado real. No iPhone, num espaco real, o cartao
    // anunciou **"349 tarefas para hoje"** com o anel em **0%**: eram 348 atrasadas de uma
    // importacao de planilha e UMA tarefa vencendo no dia. O maior texto da tela virou um numero
    // sem uso, e o anel, um enfeite travado em zero.
    //
    // Agora o titulo e o anel medem o DIA; atrasada tem linha propria e fica fora do denominador.
    // Concluida de hoje continua entrando -- ela e o numerador do anel.
    val todayTasks = remember(tasks, today) {
        // Cancelada ("nao sera feita", F11) nao e trabalho do dia: sai do anel e do titulo.
        tasks.filter { task ->
            !task.canceled && parseIsoDate(task.dueDate)?.let { daysBetween(today, it) } == 0L
        }
    }
    val pendingToday = todayTasks.count { !it.completed }
    val doneToday = todayTasks.size - pendingToday
    // Atrasada ja concluida nao conta: e trabalho de outro dia, resolvido.
    val overdue = remember(tasks, today) {
        tasks.count { task ->
            val offset = parseIsoDate(task.dueDate)?.let { daysBetween(today, it) }
            task.aberta && offset != null && offset < 0L
        }
    }
    // Das atrasadas, as que ja tem "vou fazer depois" (F11): o painel mostra "X atrasadas (Y justificadas)".
    val justificadas = remember(tasks, today) {
        tasks.count { task ->
            val offset = parseIsoDate(task.dueDate)?.let { daysBetween(today, it) }
            task.aberta && task.justification != null && offset != null && offset < 0L
        }
    }
    // A lista saia na ordem de armazenamento: as quatro primeiras eram as quatro primeiras a
    // existir, nao as quatro mais proximas. Uma tarefa atrasada de alta prioridade podia ficar
    // atras de tres de semana que vem, dentro do bloco chamado "Proximas tarefas".
    val upcoming = remember(tasks) { tasks.filter { it.aberta }.sortedWith(taskListOrder) }
    // Os quatro numeros contam com a MESMA funcao que filtra a lista quando sao tocados.
    val contagens = remember(tasks, today) {
        FiltroRapido.entries.associateWith { filtro -> tasks.count { filtro.aceita(it, today) } }
    }
    // "Por setor" so para quem responde por setor: admin ve todos; gestor, os que gerencia. Para o
    // colaborador o bloco seria a empresa inteira medida por quem nao a administra.
    val company = store.selectedCompany
    val setoresDoBloco = when {
        store.state.workspace != WorkspaceKind.Company || company == null -> emptyList()
        store.isCurrentUserAdmin -> company.sectors
        else -> company.sectors.filter { it.managedByCurrentUser }
    }
    val porSetor = remember(tasks, today, setoresDoBloco, company) {
        resumoPorSetor(tasks, setoresDoBloco, company, today)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TodayHeroCard(
                greeting = greetingForCurrentTime(),
                userName = userName,
                pending = pendingToday,
                completed = doneToday,
                total = todayTasks.size,
                overdue = overdue,
                justificadas = justificadas,
                hasFuture = upcoming.isNotEmpty(),
            )
        }
        item { NumerosDoInicio(contagens = contagens, onAbrir = onAbrirFiltro) }
        if (porSetor.isNotEmpty()) {
            item { SectionTitle("Por setor · esta semana") }
            item { BlocoPorSetor(porSetor) }
        }
        item { SectionTitle("Próximas tarefas") }
        if (upcoming.isEmpty()) {
            item { EmptyState("Nenhuma tarefa pendente", "Crie uma atividade para organizar seu dia.") }
        } else {
            items(upcoming.take(shown), key = { it.id }) { task ->
                CompactTaskRow(task)
            }
            // A lista parava em tres e nao havia saida: o resto das tarefas simplesmente nao era
            // alcancavel a partir da home, e o que sobrava da tela era vazio. Agora ela diz quantas
            // ficaram de fora e leva para a aba onde estao.
            if (upcoming.size > shown) {
                item {
                    TextButton(onClick = onSeeAllTasks, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Ver as outras ${upcoming.size - shown}",
                            color = PopBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    store: PopStore,
    onSeeAllTasks: () -> Unit,
    onAbrirFiltro: (FiltroRapido) -> Unit,
) {
    val today = todayDate()
    val tasks = store.visibleTasks.filterNot { it.canceled }
    val overdue = tasks.count { it.aberta && parseIsoDate(it.dueDate)?.let { date -> daysBetween(date, today) > 0 } == true }
    var selectedTask by remember { mutableStateOf<PopTask?>(null) }
    val displayName = store.state.currentUser?.firstName ?: "Visitante"
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                AndroidHeroCard(
                    tasks = tasks,
                    today = today,
                    displayName = displayName,
                    canCreateTask = store.permissions.canCreateTasks,
                    onStartNow = onSeeAllTasks,
                )
                Spacer(Modifier.height(18.dp))
                Text("Visão geral", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { AndroidMetricCard("Concluídas", tasks.count { it.completed }, tasks.size, Color(0xFF18A66A), true) }
                    item { AndroidMetricCard("Pendentes", tasks.count { it.aberta }, tasks.size, Color(0xFFFF9F1C), false) }
                    item { AndroidMetricCard("Atrasadas", overdue, tasks.size, Color(0xFFE5484D), false) }
                }
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tarefas recentes", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onSeeAllTasks) { Text("Ver todas", color = PopBlue) }
                }
                tasks.take(3).forEachIndexed { index, task ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedTask = task }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(9.dp).background(priorityColor(task.priority), CircleShape))
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(rotuloDePrazo(task), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (index < 2) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .65f))
                }
            }
        }
    }
    selectedTask?.let { task ->
        TaskDetailsDialog(task, store, onTaskChanged = { selectedTask = it }, onDismiss = { selectedTask = null })
    }
}

@Composable
private fun AndroidHeroCard(
    tasks: List<PopTask>,
    today: LocalDate,
    displayName: String,
    canCreateTask: Boolean,
    onStartNow: () -> Unit,
) {
    val pendingToday = tasks.count { it.aberta && it.dueDate == today.toString() }
    val summary = when (pendingToday) {
        0 -> "Nenhuma tarefa\npara hoje"
        1 -> "1 tarefa para\nhoje"
        else -> "$pendingToday tarefas para\nhoje"
    }
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth().background(PopBrandGradient).padding(22.dp)) {
            Text("${greetingForCurrentTime()}, $displayName", color = Color.White.copy(alpha = .9f), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(10.dp))
            Text(summary, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp)
            if (canCreateTask) {
                Spacer(Modifier.height(16.dp))
                Surface(onClick = onStartNow, color = Color.White.copy(alpha = .18f), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Começar agora", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AndroidMetricCard(label: String, value: Int, total: Int, tint: Color, showProgress: Boolean) {
    val percentage = if (total == 0) 0 else (value * 100 / total)
    Surface(
        modifier = Modifier.width(158.dp).height(125.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.fillMaxSize().padding(15.dp)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(value.toString(), color = tint, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text("$percentage%", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(if (showProgress) 11.dp else 6.dp))
            if (showProgress) {
                Box(Modifier.fillMaxWidth().height(6.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = .5f), CircleShape)) {
                    Box(Modifier.fillMaxWidth(if (total == 0) 0f else value.toFloat() / total).height(6.dp).background(tint, CircleShape))
                }
            }
        }
    }
}

/**
 * Os quatro numeros tocaveis do Inicio (F10). Cada um conta E filtra pela mesma `aceita`.
 *
 * "Esta semana" vai de hoje ate domingo e so pendentes: as de dias passados ja tem numero proprio
 * em "Atrasadas", e somar as duas contaria a mesma tarefa duas vezes. "Concluidas na semana" e o
 * que vence de segunda a domingo e ja foi concluido -- o aparelho nao recebe a data da conclusao,
 * entao e a semana do PRAZO, nao a do clique.
 */
internal enum class FiltroRapido(val rotulo: String) {
    Hoje("Hoje"),
    Atrasadas("Atrasadas"),
    Semana("Esta semana"),
    ConcluidasSemana("Concluídas na semana"),
}

/** O prazo cai de segunda a domingo da semana de `today`. */
internal fun prazoNaSemana(task: PopTask, today: LocalDate): Boolean {
    val offset = parseIsoDate(task.dueDate)?.let { daysBetween(today, it) } ?: return false
    val diaDaSemana = isoDayNumber(today).toLong()
    return offset in (1L - diaDaSemana)..(7L - diaDaSemana)
}

internal fun FiltroRapido.aceita(task: PopTask, today: LocalDate): Boolean {
    val offset = parseIsoDate(task.dueDate)?.let { daysBetween(today, it) } ?: return false
    val nestaSemana = prazoNaSemana(task, today)
    return when (this) {
        FiltroRapido.Hoje -> task.aberta && offset == 0L
        FiltroRapido.Atrasadas -> task.aberta && offset < 0L
        FiltroRapido.Semana -> task.aberta && offset >= 0L && nestaSemana
        FiltroRapido.ConcluidasSemana -> task.completed && nestaSemana
    }
}

@Composable
private fun NumerosDoInicio(contagens: Map<FiltroRapido, Int>, onAbrir: (FiltroRapido) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FiltroRapido.entries.chunked(2).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                linha.forEach { filtro ->
                    NumeroTocavel(
                        filtro = filtro,
                        valor = contagens[filtro] ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onAbrir(filtro) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NumeroTocavel(filtro: FiltroRapido, valor: Int, modifier: Modifier, onClick: () -> Unit) {
    val (icone, cor) = when (filtro) {
        FiltroRapido.Hoje -> Icons.Rounded.Today to PopBlue
        FiltroRapido.Atrasadas -> Icons.Rounded.ErrorOutline to PopRed
        FiltroRapido.Semana -> Icons.Rounded.CalendarMonth to PopPurple
        FiltroRapido.ConcluidasSemana -> Icons.Rounded.CheckCircle to PopGreen
    }
    // Atrasada so pinta de vermelho quando ha alguma: zero atrasadas e boa noticia, e um cartao
    // vermelho com "0" dentro diria o contrario.
    val alerta = filtro == FiltroRapido.Atrasadas && valor > 0
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (alerta) PopRed.copy(alpha = .1f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (alerta) PopRed.copy(alpha = .35f) else MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    valor.toString(),
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (alerta) PopRed else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    filtro.rotulo,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                Modifier.size(34.dp).background(cor.copy(alpha = .14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icone, null, tint = cor, modifier = Modifier.size(19.dp))
            }
        }
    }
}

/** O filtro do Inicio em uso na aba Tarefas, com o X que o desfaz. */
@Composable
private fun FiltroAtivo(rotulo: String, quantidade: Int, onLimpar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onLimpar),
            shape = RoundedCornerShape(50),
            color = PopBlue.copy(alpha = .12f),
            border = BorderStroke(1.dp, PopBlue.copy(alpha = .3f)),
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Filtro: $rotulo",
                    color = PopBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.Close, "Limpar filtro", tint = PopBlue, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            plural(quantidade, "tarefa", "tarefas"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
        )
    }
}

private data class ResumoSetor(
    val nome: String,
    val feitas: Int,
    val total: Int,
    val atrasadas: Int,
)

/**
 * Por setor, a semana (segunda a domingo, pelo prazo) e o que ficou atrasado. Mede a SEMANA, e nao
 * o total de sempre, pelo mesmo motivo do anel do cartao de cima: o acumulado so cresce e a barra
 * travaria perto do fim sem dizer nada. Setor entra pela mesma regra do filtro do calendario
 * (`setoresDaTarefa`): alvo, pessoa, responsavel ou membro do grupo. Setor sem nada na semana e sem
 * atraso fica de fora, e o bloco mostra no maximo seis, os atrasados primeiro.
 */
private fun resumoPorSetor(
    tasks: List<PopTask>,
    setores: List<CompanySector>,
    company: CompanyWorkspace?,
    today: LocalDate,
): List<ResumoSetor> {
    if (setores.isEmpty() || company == null) return emptyList()
    val setoresPorTarefa = tasks.associate { it.id to setoresDaTarefa(it, company) }
    return setores.map { setor ->
        val doSetor = tasks.filter { setor.id in setoresPorTarefa[it.id].orEmpty() }
        // Tudo o que vence na semana, feito ou nao -- inclusive o de segunda que ficou para tras.
        // Cancelada nao entra no total: nao e trabalho da semana (F11).
        val daSemana = doSetor.filter { !it.canceled && prazoNaSemana(it, today) }
        ResumoSetor(
            nome = setor.name,
            feitas = daSemana.count { it.completed },
            total = daSemana.size,
            atrasadas = doSetor.count { FiltroRapido.Atrasadas.aceita(it, today) },
        )
    }
        .filter { it.total > 0 || it.atrasadas > 0 }
        .sortedWith(compareByDescending<ResumoSetor> { it.atrasadas }.thenBy { it.nome.lowercase() })
        .take(6)
}

@Composable
private fun BlocoPorSetor(resumos: List<ResumoSetor>) {
    PopCard {
        resumos.forEachIndexed { indice, resumo ->
            if (indice > 0) Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    resumo.nome,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                if (resumo.atrasadas > 0) {
                    Text(
                        plural(resumo.atrasadas, "atrasada", "atrasadas"),
                        color = PopRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    "${resumo.feitas}/${resumo.total}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.height(6.dp))
            val fracao = if (resumo.total == 0) 0f else resumo.feitas.toFloat() / resumo.total
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50)),
            ) {
                if (fracao > 0f) {
                    Box(
                        Modifier
                            .fillMaxWidth(fracao)
                            .height(6.dp)
                            .background(PopBrandGradient, RoundedCornerShape(50)),
                    )
                }
            }
        }
    }
}

/**
 * O unico elemento ousado da tela, e de proposito: tudo em volta fica quieto.
 *
 * Substitui tres cartoes de metrica ("Pendentes 2 / Concluidas 0 / Total 2") mais um cartao de
 * progresso. Aqueles quatro blocos diziam a mesma coisa quatro vezes -- e o terceiro numero era a
 * soma dos outros dois -- gastando metade da tela para nao responder a pergunta que alguem abre o
 * app para responder, que e "o que eu tenho para fazer agora".
 *
 * O gradiente e o --gradient-primary do painel web, e este e o unico lugar do app onde ele aparece:
 * um gradiente que se repete vira papel de parede e para de significar destaque.
 *
 * `total` e `pending` sao da AGENDA DE HOJE (vencidas incluidas), nao do espaco inteiro. O anel
 * mede o progresso do dia; medir o do espaco fazia a fracao andar para tras a cada tarefa futura
 * criada.
 */
@Composable
private fun TodayHeroCard(
    greeting: String,
    userName: String,
    pending: Int,
    completed: Int,
    total: Int,
    overdue: Int,
    justificadas: Int = 0,
    hasFuture: Boolean,
) {
    val progress = if (total == 0) 0f else completed.toFloat() / total
    // `total` conta so o que vence hoje. Como atrasada saiu dessa conta, os dois casos de "nao ha
    // nada" precisam olhar tambem para `overdue`: dizer "Nada para hoje" ou "Tudo em dia" com a
    // linha logo abaixo anunciando 348 fora do prazo seria o cartao se contradizendo em duas
    // linhas seguidas -- que e exatamente o defeito que este conserto veio corrigir.
    val headline = when {
        total == 0 && overdue == 0 && !hasFuture -> "Nada na agenda"
        total == 0 && overdue == 0 -> "Nada para hoje"
        total == 0 -> "Nada vence hoje"
        pending == 0 && overdue == 0 -> "Tudo em dia"
        pending == 0 -> "Hoje está em dia"
        pending == 1 -> "1 tarefa para hoje"
        else -> "$pending tarefas para hoje"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(PopBrandGradient).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    // Sem o nome, "Boa tarde, você" tratava a pessoa por um pronome. Cumprimento
                    // seco le melhor do que cumprimento com um substituto no lugar do nome.
                    if (userName.isBlank() || userName == "você") greeting else "$greeting, $userName",
                    color = Color.White.copy(alpha = .82f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    headline,
                    color = Color.White,
                    // 25sp quebrava "2 tarefas para hoje" em duas linhas e empurrava o anel; 21
                    // cabe em uma linha ate em "12 tarefas para hoje", que e o pior caso realista.
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp,
                )
                if (overdue > 0) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.ErrorOutline,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            (if (overdue == 1) "1 já passou do prazo" else "$overdue já passaram do prazo") +
                                if (justificadas > 0) " ($justificadas " + (if (justificadas == 1) "justificada)" else "justificadas)") else "",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 5.dp),
                        )
                    }
                }
            }
            if (total > 0) {
                Spacer(Modifier.size(16.dp))
                ProgressRing(progress)
            }
        }
    }
}

/**
 * Anel em vez de barra. A barra linear que existia aqui ficava vazia em 0% -- um trilho cinza que
 * ocupava largura inteira para comunicar nada. O anel ocupa um canto, guarda o numero no meio e le
 * como indicador mesmo estando zerado.
 */
@Composable
private fun ProgressRing(progress: Float) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(58.dp)) {
            val stroke = 6.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = Color.White.copy(alpha = .3f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (progress > 0f) {
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            "${(progress * 100).toInt()}%",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private data class GrupoDeTarefas(
    val titulo: String,
    val tarefas: List<PopTask>,
    val abreFechado: Boolean,
)

/**
 * Agrupa a lista de Tarefas por ONDE a tarefa mora, nao por quem responde.
 *
 * O agrupamento antigo perguntava so `kind == Sector` e jogava TODO o resto num balde chamado
 * "Sem setor". Isso produziu o mesmo defeito duas vezes:
 *
 *  - em 27/08, no Meu espaco, onde nao existe setor: tudo caia no balde unico, que aparecia
 *    fechado e escondia a lista inteira, com "8 pendentes" escrito logo acima;
 *  - em 01/09, numa empresa que tem setores: a tarefa atribuida a uma PESSOA caia no mesmo balde,
 *    que entao virava cabecalho fechado no fim da ordem alfabetica. Nao dava para editar nem
 *    excluir, porque a aba Tarefas e onde essas operacoes acontecem.
 *
 * O conserto de 27/08 (`flatList`) tratou so o caso em que TUDO cai no balde. Este trata a classe:
 * **nao existe mais balde.** Todo alvo vira um grupo com nome verdadeiro, e nenhum nome mente
 * sobre o que ha dentro.
 *
 * A ordem coloca setores e grupos primeiro, e o que e de pessoa por ultimo -- pedido do Guilherme,
 * que preferiu o fim ao topo. O que conserta o defeito nao e a posicao e sim `abreFechado`: os
 * grupos de pessoa e de empresa nascem **abertos**. Setor continua nascendo fechado, que era uma
 * decisao anterior e boa quando ha varios.
 *
 * No Meu espaco nao ha alvo nenhum para agrupar, entao volta uma lista so, sem cabecalho.
 */
private fun agruparTarefas(
    tasks: List<PopTask>,
    espaco: WorkspaceKind,
    meuNome: String,
): List<GrupoDeTarefas> {
    if (espaco == WorkspaceKind.Personal) {
        return listOf(GrupoDeTarefas("", tasks.sortedWith(taskListOrder), abreFechado = false))
    }
    fun souEu(task: PopTask) =
        meuNome.isNotBlank() && task.assignment.label.equals(meuNome, ignoreCase = true)
    fun titulo(task: PopTask) = when (task.assignment.kind) {
        AssignmentKind.Sector, AssignmentKind.Group -> task.assignment.label
        AssignmentKind.None -> "Toda a empresa"
        AssignmentKind.Person -> if (souEu(task)) "Minhas tarefas" else task.assignment.label
    }
    // Setores e grupos (0) antes da empresa (1), das outras pessoas (2) e das minhas (3).
    fun ordem(task: PopTask) = when (task.assignment.kind) {
        AssignmentKind.Sector, AssignmentKind.Group -> 0
        AssignmentKind.None -> 1
        AssignmentKind.Person -> if (souEu(task)) 3 else 2
    }
    // Fechar setor e grupo por padrao foi decidido contra uma empresa de 16 setores e 361 tarefas,
    // onde abrir tudo daria uma rolagem infinita. Numa empresa pequena a mesma regra produz o
    // defeito oposto, e ele foi medido em aparelho: um espaco com 13 tarefas abria a aba Tarefas
    // como SETE cabecalhos fechados e nenhuma tarefa a vista -- um indice, nao uma lista.
    //
    // O que decide nao e quantos cabecalhos ha, e sim se a lista inteira cabe numa olhada. Contar
    // cabecalhos erraria nos dois sentidos: 3 setores com 200 tarefas rolaria sem fim, e 10 setores
    // com uma tarefa cada cabem folgados.
    val listaCurta = tasks.size <= LIMITE_PARA_ABRIR_TUDO
    return tasks.groupBy { ordem(it) to titulo(it) }
        .toList()
        // toSortedMap() vem de java.util e nao existe no commonMain; ordenar a lista de pares
        // pela ordem e depois pelo nome da o mesmo resultado.
        .sortedWith(compareBy({ it.first.first }, { it.first.second }))
        .map { (chave, doGrupo) ->
            GrupoDeTarefas(
                titulo = chave.second,
                tarefas = doGrupo.sortedWith(taskListOrder),
                abreFechado = chave.first == 0 && !listaCurta,
            )
        }
}

/**
 * Ate quantas tarefas a aba Tarefas nasce com tudo aberto.
 *
 * Nao e numero magico: 20 e mais ou menos o que uma empresa pequena tem em aberto num dia, e e o
 * ponto em que a rolagem deixa de ser leitura e vira procura. `alternados` guarda o DESVIO em
 * relacao a este padrao, entao quem fechar um cabecalho continua com ele fechado mesmo que a lista
 * encolha depois.
 */
private const val LIMITE_PARA_ABRIR_TUDO = 20

@Composable
private fun TasksScreen(
    store: PopStore,
    filtro: FiltroRapido? = null,
    onLimparFiltro: () -> Unit = {},
) {
    val tasks = store.visibleTasks
    // Com um numero do Inicio tocado, a aba mostra so o que aquele numero contou, numa lista
    // plana na ordem da lista de tarefas. A conta e a mesma funcao (`aceita`) que fez o numero:
    // duas regras escritas em dois lugares acabariam mostrando "3 atrasadas" e listando 4.
    val hojeDoFiltro = todayDate()
    val filtradas = remember(tasks, filtro, hojeDoFiltro) {
        filtro?.let { f -> tasks.filter { f.aceita(it, hojeDoFiltro) }.sortedWith(taskListOrder) }
    }
    var removingId by remember { mutableStateOf<String?>(null) }
    var selectedTask by remember { mutableStateOf<PopTask?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<PopTask?>(null) }
    // Guarda quem o usuario ALTERNOU, nao quem esta aberto.
    //
    // Antes guardava os expandidos, o que so funcionava porque todo grupo nascia fechado. Agora
    // nem todo grupo nasce fechado -- os de pessoa e de empresa nascem abertos --, e um conjunto
    // de "abertos" nao consegue representar "este, que nasce aberto, o usuario fechou".
    // Guardando o desvio em relacao ao padrao, um conjunto so cobre os dois casos, e um grupo
    // criado depois continua entrando com o padrao dele sem precisar ser descoberto.
    var alternados by remember { mutableStateOf(emptySet<String>()) }
    val scope = rememberCoroutineScope()
    // Pessoas entram junto de setores e grupos: AssignmentKind.Person ja existia e ja e convertido
    // nos dois sentidos (toApiTask/toPopTask), mas nunca tinha sido oferecido na interface.
    val moveTargets = rememberMoveTargets(store)
    val meuNome = store.state.currentUser?.name.orEmpty()
    val espaco = store.state.workspace
    val groupedTasks = remember(tasks, espaco, meuNome) { agruparTarefas(tasks, espaco, meuNome) }
    // Grupo unico e sem titulo e o Meu espaco: nao ha alvo nenhum para agrupar, entao a lista sai
    // plana, sem cabecalho.
    val flatList = groupedTasks.size == 1 && groupedTasks[0].titulo.isEmpty()

    fun deleteWithAnimation(task: PopTask, action: () -> Unit) {
        pendingDeleteTask = null
        removingId = task.id
        scope.launch {
            delay(230)
            action()
            removingId = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    "Tarefas",
                    fontSize = 27.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                // A contagem sai da linha de baixo e vira companhia do titulo: eram duas linhas
                // para um dado de duas palavras, e a segunda empurrava a lista para baixo sem
                // acrescentar nada.
                Text(
                    plural(tasks.count { it.aberta }, "pendente", "pendentes"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
        if (filtro != null && filtradas != null) {
            item(key = "filtro-rapido") {
                FiltroAtivo(rotulo = filtro.rotulo, quantidade = filtradas.size, onLimpar = onLimparFiltro)
            }
            if (filtradas.isEmpty()) {
                item { EmptyState("Nada aqui", "Nenhuma tarefa em \"${filtro.rotulo}\" agora.") }
            }
            items(filtradas, key = { it.id }) { task ->
                AnimatedVisibility(
                    visible = removingId != task.id,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
                ) {
                    SwipeableTaskRow(
                        task = task,
                        moveTargets = moveTargets,
                        onOpen = { selectedTask = task },
                        onToggle = { store.toggleTask(task.id) },
                        onMove = { store.moveTask(task.id, it) },
                        onDelete = { pendingDeleteTask = task },
                    )
                }
            }
        }
        if (filtro == null && tasks.isEmpty()) {
            item { EmptyState("Seu espaço está livre", "Toque em + para criar a primeira tarefa.") }
        }
        if (filtro == null) groupedTasks.forEach { grupo ->
            val sector = grupo.titulo
            val sectorTasks = grupo.tarefas
            // Sem agrupamento real, nao ha cabecalho de grupo.
            if (flatList) {
                items(sectorTasks, key = { it.id }) { task ->
                    AnimatedVisibility(
                        visible = removingId != task.id,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
                    ) {
                        SwipeableTaskRow(
                            task = task,
                            moveTargets = moveTargets,
                            onOpen = { selectedTask = task },
                            onToggle = { store.toggleTask(task.id) },
                            onMove = { store.moveTask(task.id, it) },
                            onDelete = { pendingDeleteTask = task },
                        )
                    }
                }
                return@forEach
            }
            // Aberto = o padrao do grupo, invertido se o usuario tiver alternado este.
            val expanded = if (grupo.abreFechado) sector in alternados else sector !in alternados
            item(key = "sector-$sector") {
                val pending = sectorTasks.count { it.aberta }
                // Quantas deste grupo sao PARA HOJE.
                //
                // A contagem de pendentes responde "quanto falta neste grupo"; esta responde
                // "quanto falta AGORA", que e a pergunta de quem abre o aplicativo em pe, no
                // corredor. Quando ha alguma para hoje, ela substitui a de pendentes em vez de se
                // somar a ela: as duas juntas ("2 hoje · 5 pendentes") sao a string mais longa que
                // este cabecalho jamais teria, e ele divide a linha com um nome de setor que pode
                // ser comprido. Assim a string fica MENOR que a de hoje, sem risco de quebrar
                // linha, e o total continua a um toque de distancia.
                //
                // ATRASO vem antes de HOJE, e isso foi conserto: a primeira versao contava so
                // `dueDate == hoje` e deixava o ramo de pendentes de fora quando havia alguma de
                // hoje. Um grupo com 1 de hoje e 12 atrasadas anunciava "1 hoje" -- o numero MENOS
                // urgente dos dois -- enquanto o calendario mostrava as 12 em vermelho. Duas telas,
                // dois recados.
                //
                // `todayIso()` icado para fora do `count`: la dentro ele le o relogio e converte
                // fuso uma vez POR TAREFA, a cada recomposicao do cabecalho.
                val hojeIso = todayIso()
                val atrasadas = sectorTasks.count { it.aberta && it.dueDate < hojeIso }
                val hoje = sectorTasks.count { it.aberta && it.dueDate == hojeIso }
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        alternados = if (sector in alternados) {
                            alternados - sector
                        } else {
                            alternados + sector
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 11.dp, end = 8.dp, bottom = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(sector, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(
                            // Com o grupo fechado o que importa e quanto falta, nao o total.
                            when {
                                pending == 0 -> "tudo concluído"
                                atrasadas > 0 -> "$atrasadas em atraso"
                                hoje > 0 -> "$hoje hoje"
                                else -> plural(pending, "pendente", "pendentes")
                            },
                            color = when {
                                pending == 0 -> PopGreen
                                atrasadas > 0 -> PopRed
                                hoje > 0 -> PopBlue
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontSize = 12.sp,
                            fontWeight = if (atrasadas > 0 || hoje > 0) FontWeight.Bold else FontWeight.Normal,
                        )
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            if (expanded) "Recolher $sector" else "Expandir $sector",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (expanded) {
                items(sectorTasks, key = { it.id }) { task ->
                    AnimatedVisibility(
                        visible = removingId != task.id,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
                    ) {
                        SwipeableTaskRow(
                            task = task,
                            moveTargets = moveTargets,
                            onOpen = { selectedTask = task },
                            onToggle = { store.toggleTask(task.id) },
                            onMove = { store.moveTask(task.id, it) },
                            onDelete = { pendingDeleteTask = task },
                        )
                    }
                }
            }
        }
    }

    selectedTask?.let { task ->
        TaskDetailsDialog(
            task = task,
            store = store,
            onTaskChanged = { selectedTask = it },
            onDismiss = { selectedTask = null },
        )
    }

    pendingDeleteTask?.let { task ->
        TaskDeleteDialog(
            task = task,
            onDismiss = { pendingDeleteTask = null },
            onDelete = { deleteWithAnimation(task) { store.deleteTask(task.id) } },
            onDeleteSeries = { deleteWithAnimation(task) { store.deleteTaskSeries(task.id) } },
        )
    }
}

/** Lista de tarefas com a mesma busca, filtros e secao de concluidas da tela Android. */
@Composable
private fun TaskFilterTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val textColor by animateColorAsState(
        if (selected) PopBlue else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(200), label = "task-filter-color")
    Box(Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() }, indication = null,
        onClick = onClick).padding(horizontal = 7.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center) {
        Text(label, color = textColor, fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold)
    }
}

@Composable
private fun TasksScreenAndroidParity(
    store: PopStore,
    filtro: FiltroRapido? = null,
    onLimparFiltro: () -> Unit = {},
    selectedListId: String? = null,
    onSelectList: (String?) -> Unit = {},
) {
    val tasks = store.visibleTasks
    val company = store.selectedCompany
    val inCompany = store.state.workspace == WorkspaceKind.Company
    val user = store.state.currentUser
    val today = todayDate()
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todas") }
    val selectedList = store.taskOrganization.lists.firstOrNull { it.id == selectedListId }
    val selectedListTasks = if (selectedList == null) emptyList() else
        tasks.filter { it.serverId in selectedList.taskIds }
    var showCompleted by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<PopTask?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<PopTask?>(null) }
    var removingId by remember { mutableStateOf<String?>(null) }
    var completingId by remember { mutableStateOf<String?>(null) }
    var collapsingId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val moveTargets = rememberMoveTargets(store)
    val filters = if (inCompany) {
        listOf("Hoje", "Atrasadas", "Próximas", "Para mim", "Empresa", "Setor", "Grupo", "Todas")
    } else {
        listOf("Hoje", "Atrasadas", "Próximas", "Todas")
    }
    LaunchedEffect(store.state.workspace, store.state.selectedCompanyId) {
        selectedFilter = "Todas"
        query = ""
    }
    val member = company?.activeMembers?.firstOrNull { it.id == user?.id || it.email.equals(user?.email, ignoreCase = true) }
    val sectorIds = company?.sectors.orEmpty().filter { it.managedByCurrentUser }.mapTo(mutableSetOf()) { it.id }
    member?.sectorId?.let(sectorIds::add)
    val groupIds = member?.groupIds.orEmpty().toMutableSet()
    company?.groups.orEmpty().filter { group -> member?.id in group.memberIds }.mapTo(groupIds) { it.id }
    val matching = tasks.filter { task ->
        val searchMatches = query.isBlank() || listOf(task.title, task.description, task.assignee)
            .any { it.contains(query.trim(), ignoreCase = true) }
        if (!searchMatches) return@filter false
        if (selectedList != null) return@filter task.serverId in selectedList.taskIds
        if (filtro != null) return@filter filtro.aceita(task, today)
        val due = parseIsoDate(task.dueDate)
        when (selectedFilter) {
            "Hoje" -> due == today
            "Atrasadas" -> task.aberta && due != null && daysBetween(due, today) > 0
            "Próximas" -> task.aberta && due != null && daysBetween(today, due) > 0
            "Para mim" ->
                (task.assignment.kind == AssignmentKind.Person && task.assignment.id == user?.id) ||
                    task.assignees.orEmpty().any { it.equals(user?.name, ignoreCase = true) } ||
                    task.assignee.split(',').any { it.trim().equals(user?.name, ignoreCase = true) }
            "Empresa" -> task.assignment.kind == AssignmentKind.None && task.assignedById == user?.id
            "Setor" -> task.assignment.kind == AssignmentKind.Sector && task.assignment.id in sectorIds
            "Grupo" -> task.assignment.kind == AssignmentKind.Group && task.assignment.id in groupIds
            else -> true
        }
    }
    val pending = matching.filter { !it.completed || it.id == completingId }
    val completed = matching.filter { it.completed && it.id != completingId }

    fun toggleWithAnimation(task: PopTask) {
        store.toggleTask(task.id)
        if (!task.completed && store.state.tasks.firstOrNull { it.id == task.id }?.completed == true) {
            completingId = task.id
            scope.launch {
                delay(320)
                collapsingId = task.id
                delay(300)
                completingId = null
                collapsingId = null
            }
        }
    }

    fun deleteWithAnimation(task: PopTask, action: () -> Unit) {
        pendingDeleteTask = null
        removingId = task.id
        scope.launch {
            delay(230)
            action()
            removingId = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 92.dp),
    ) {
        item {
            Column {
                if (selectedList != null) {
                    val active = selectedListTasks.filter { it.aberta }
                    Surface(color = PopBlue.copy(alpha = .12f), shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("LISTA", color = PopBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(selectedList.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onSelectList(null) }) {
                                    Icon(Icons.Rounded.Close, "Fechar lista")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "Todas" to active.size,
                                    "Atrasadas" to active.count { parseIsoDate(it.dueDate)?.let { due -> daysBetween(due, today) > 0 } == true },
                                    "Hoje" to active.count { parseIsoDate(it.dueDate) == today },
                                    "Próximas" to active.count { parseIsoDate(it.dueDate)?.let { due -> daysBetween(today, due) > 0 } == true },
                                ).forEach { (label, count) ->
                                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)) {
                                        Column(Modifier.padding(horizontal = 8.dp, vertical = 9.dp)) {
                                            Text(count.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            Text(label, fontSize = 9.sp, maxLines = 1,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar tarefa...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = PopBlue) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                )
                if (selectedList == null && filtro != null) {
                    Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        FiltroAtivo(filtro.rotulo, matching.size, onLimparFiltro)
                    }
                } else if (selectedList == null) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filters, key = { it }) { filter ->
                            TaskFilterTab(filter, selectedFilter == filter) { selectedFilter = filter }
                        }
                    }
                }
                Text(
                    "${pending.size} atividades pendentes",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }
        if (matching.isEmpty()) {
            item { Box(Modifier.padding(horizontal = 20.dp)) { EmptyState("Nada aqui", "Nenhuma tarefa corresponde à busca ou ao filtro.") } }
        }
        items(pending, key = { it.id }) { task ->
            AnimatedVisibility(
                visible = removingId != task.id && collapsingId != task.id,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
            ) {
                Box(Modifier.padding(horizontal = 26.dp, vertical = 6.dp)) {
                    TaskRow(
                        task = task,
                        isCompleting = completingId == task.id,
                        moveTargets = moveTargets,
                        onOpen = { selectedTask = task },
                        onToggle = { toggleWithAnimation(task) },
                        onMove = { store.moveTask(task.id, it) },
                        onDelete = { pendingDeleteTask = task },
                        onReorderStep = if (completingId == task.id) null else { direction ->
                            val index = pending.indexOfFirst { it.id == task.id }
                            pending.getOrNull(index + direction)?.let { target ->
                                store.reorderTask(task.id, target.id, direction > 0)
                            }
                        },
                    )
                }
            }
        }
        if (completed.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showCompleted = !showCompleted }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Concluídas", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("${completed.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        Icon(
                            if (showCompleted) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            if (showCompleted) "Ocultar concluídas" else "Mostrar concluídas",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AnimatedVisibility(
                        visible = showCompleted,
                        enter = expandVertically(tween(320)) + fadeIn(tween(220)),
                        exit = shrinkVertically(tween(280)) + fadeOut(tween(180)),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            completed.forEach { task ->
                                Box(Modifier.padding(horizontal = 26.dp)) {
                                    TaskRow(
                                        task = task,
                                        moveTargets = moveTargets,
                                        onOpen = { selectedTask = task },
                                        onToggle = { store.toggleTask(task.id) },
                                        onMove = { store.moveTask(task.id, it) },
                                        onDelete = { pendingDeleteTask = task },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    selectedTask?.let { task ->
        TaskDetailsDialog(task, store, onTaskChanged = { selectedTask = it }, onDismiss = { selectedTask = null })
    }
    pendingDeleteTask?.let { task ->
        TaskDeleteDialog(
            task = task,
            onDismiss = { pendingDeleteTask = null },
            onDelete = { deleteWithAnimation(task) { store.deleteTask(task.id) } },
            onDeleteSeries = { deleteWithAnimation(task) { store.deleteTaskSeries(task.id) } },
        )
    }
}

/**
 * Para quem a tarefa pode ser reatribuida.
 *
 * Vive aqui, e nao dentro do TasksScreen, porque o calendario passou a oferecer a mesma acao e
 * duas copias desta lista sairiam de sincronia na primeira vez que a regra mudasse.
 *
 * A lista e passada para cada TaskRow, entao reconstrui-la a cada recomposicao custa caro com
 * equipe e lista grandes. So muda quando a empresa ou a permissao mudam.
 */
@Composable
private fun rememberMoveTargets(store: PopStore): List<AssignmentTarget> {
    // `selectedCompany` significa "a ULTIMA empresa escolhida", nao "estamos numa empresa": ele
    // continua apontando para ela dentro do Meu Espaco. Sem esta guarda, arrastar uma tarefa
    // pessoal oferecia os funcionarios e os setores da empresa, e reatribuir gravava o id de uma
    // pessoa de OUTRO espaco dentro da carga do espaco pessoal. Visto em aparelho em 27/08.
    val company = store.selectedCompany.takeIf { store.state.workspace == WorkspaceKind.Company }
    // Reatribuir exige a permissao tasks.assign, resolvida pelo servidor.
    val canAssign = store.permissions.canAssignTasks
    return remember(company, canAssign) {
        // Sem empresa nao ha para quem reatribuir, e lista com so "Sem responsavel" seria um gesto
        // que nao leva a lugar nenhum. Lista vazia desliga o arraste inteiro (ver `podeReatribuir`).
        if (!canAssign || company == null) {
            emptyList()
        } else {
            buildList {
                // `activeMembers`, e nao `members`: o app nao oferece convite pendente como
                // responsavel. CORRECAO de 16/09 -- a justificativa que estava aqui era FALSA.
                // Ela dizia que o servidor "nao resolve" o convite; ele resolve:
                // `mobileTaskTarget` procura o alvo `user` em `employees` e, se nao achar, em
                // `invitations` (mobile-api.server.ts:1587), e o aceite remapeia a atribuicao
                // inteira via `transferInvitationAssignments`. O painel atribui antes do aceite
                // DE PROPOSITO, desde o commit "permitir atribuicao antes do aceite".
                // O motivo real e outro, e e decisao de produto do Guilherme (16/09): atribuir
                // trabalho a quem ainda nao entrou na empresa nao e o que os APLICATIVOS oferecem.
                // Nao e divergencia entre iPhone e Android -- o app do Andre faz o mesmo calculo,
                // com `companyMembers.filterNot { it.pending }`, ao montar quem pode ser
                // responsavel (android/app/.../ui/PopOrganizeApp.kt, `eligibleResponsibleMembers`).
                // Quem diverge e o painel, que atribui antes do aceite de proposito.
                // Mudar de ideia aqui e trocar `activeMembers` por `members`; nada no servidor
                // impede, e o aceite remapeia sozinho.
                //
                // Eu escrevi a frase falsa sem abrir o arquivo do servidor, que e a mesma
                // armadilha do `role.includes("admin")`: comentario que afirma o que o OUTRO lado
                // faz vira trava para o proximo conserto. Conferir na fonte antes de repetir.
                company?.activeMembers.orEmpty().forEach {
                    add(AssignmentTarget(AssignmentKind.Person, it.id, it.name))
                }
                company?.sectors.orEmpty().sortedBy { it.name.lowercase() }.forEach {
                    add(AssignmentTarget(AssignmentKind.Sector, it.id, it.name))
                }
                company?.groups.orEmpty().sortedBy { it.name.lowercase() }.forEach {
                    add(AssignmentTarget(AssignmentKind.Group, it.id, it.name))
                }
                add(AssignmentTarget(AssignmentKind.None, null, "Sem responsável"))
            }
        }
    }
}

/**
 * Detalhes da tarefa. Estava embutido no TasksScreen; virou composable proprio para o calendario
 * poder abrir a mesma tarefa em vez de mostrar uma linha inerte.
 *
 * `onTaskChanged` existe porque marcar um item do checklist grava no store e devolve uma copia
 * nova de PopTask: sem reapontar o dialogo para ela, a marca so apareceria ao fechar e reabrir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDetailsDialog(
    task: PopTask,
    store: PopStore,
    onTaskChanged: (PopTask?) -> Unit,
    onDismiss: () -> Unit,
) {
    var editando by remember(task.id) { mutableStateOf(false) }
    var confirmandoExclusao by remember(task.id) { mutableStateOf(false) }
    // O id do anexo cujo link esta sendo pedido, para mostrar o progresso e nao pedir dois de uma vez.
    var abrindoAnexo by remember(task.id) { mutableStateOf<String?>(null) }
    var erroAnexo by remember(task.id) { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()
    // O LocalUriHandler, e nao o openExternalUrl da plataforma: a abertura no iOS fica com a
    // implementacao do proprio Compose, e a chamada compila e roda na previa desktop.
    val abridor = LocalUriHandler.current
    if (!editando) ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.9f).padding(horizontal = 20.dp)) {
            Text(task.title, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 14.dp))
            // Rolagem porque checklist e anexos juntos passam da altura do dialogo num iPhone pequeno.
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (task.description.isNotBlank()) Text(task.description)
                // taskDateLabel, e nao a data crua: este era o unico ponto do app que mostrava
                // "2026-08-24" em vez de "seg, 24 de agosto". Ficava atras do dialogo a mesma
                // tarefa na lista, escrita do jeito certo, uma ao lado da outra.
                //
                // A funcao ja faz o mesmo filter/joinToString que estava aqui e devolve dueDate
                // como veio quando ela e vazia ou nao e ISO, entao nao ha caso perdido na troca.
                Text(
                    rotuloDePrazo(task),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SecaoDeJustificativa(task, store, onTaskChanged)
                // A prioridade era o unico campo de PopTask que este dialogo nao mostrava, embora
                // a lista de onde ele e aberto estampe "Alta" e "Urgente" em cor. Quem abria para
                // ver a tarefa inteira perdia justamente o campo mais visivel da linha.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(priorityColor(task.priority)),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Prioridade ${task.priority.label.lowercase()}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Isto dizia "Responsável" e mostrava o ALVO: numa tarefa de setor saia
                // "Responsável: Comercial", que e um setor e nao uma pessoa. Sao dois campos
                // distintos no servidor (`target` e `responsibleIds`), e a partir do build 12 os
                // dois chegam ate aqui.
                if (task.assignment.label != "Sem responsável") {
                    Text(
                        if (task.assignment.kind == AssignmentKind.Person) {
                            "Responsável: ${task.assignment.label}"
                        } else {
                            "Em: ${task.assignment.label}"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (task.assignment.kind != AssignmentKind.Person) {
                    val daLista = task.assignees.orEmpty().filter { it.isNotBlank() }
                    val responsaveis = if (daLista.isNotEmpty()) {
                        daLista
                    } else if (task.assignee.isNotBlank()) {
                        listOf(task.assignee)
                    } else {
                        emptyList()
                    }
                    if (responsaveis.isNotEmpty()) {
                        Text(
                            "Responsável: ${responsaveis.joinToString(", ")}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                // So lembrete que toca: "Sem notificacao" (o desligado do Android) aparecia aqui como
                // se fosse um lembrete.
                if (lembreteLigado(task.reminder)) {
                    Text(
                        "Lembrete: ${task.reminder.trim()}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (task.duration.isNotBlank() && task.duration != SEM_DURACAO) {
                    val horarios = horariosDaTarefa(task)
                    val termino = horarios.singleOrNull()?.let { terminoDaTarefa(it, task.duration) }
                    Text(
                        "Duração: ${task.duration}" + (termino?.let { " · termina às $it" } ?: ""),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (task.createdBy.isNotBlank()) {
                    Text(
                        "Criada por: ${task.createdBy}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (task.recurrence != RecurrenceKind.None) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Repeat,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            task.resumoDaRecorrencia(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (task.checklist.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Checklist", fontWeight = FontWeight.Bold)
                    task.checklist.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(
                                enabled = store.isCurrentUserAdmin,
                            ) {
                                store.toggleChecklistItem(task.id, item.id)
                                onTaskChanged(store.state.tasks.firstOrNull { it.id == task.id })
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = item.done,
                                onCheckedChange = if (store.isCurrentUserAdmin) {
                                    {
                                        store.toggleChecklistItem(task.id, item.id)
                                        onTaskChanged(store.state.tasks.firstOrNull { it.id == task.id })
                                    }
                                } else {
                                    null
                                },
                            )
                            Text(item.title, modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (task.attachmentName.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Anexo", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                        // O arquivo so existe na memoria (`semAnexoEmDisco`): ao abrir o app ele
                        // chega com a primeira sincronizacao, por isso le a tarefa atual da loja.
                        val atual = store.state.tasks.firstOrNull { it.id == task.id } ?: task
                        erroAnexo = when {
                            atual.attachmentData.isEmpty() ->
                                "O anexo ainda está sendo baixado. Tente de novo em instantes."
                            !store.openAttachment(atual.attachmentName, atual.attachmentData, atual.attachmentMimeType) ->
                                "Não foi possível abrir este anexo no iPhone."
                            else -> null
                        }
                    }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AttachFile, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(task.attachmentName, modifier = Modifier.weight(1f).padding(start = 8.dp),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Rounded.Download, "Abrir anexo", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                // Os anexos enviados pelo painel (F9). Tocar pede um link curto ao servidor e o abre
                // no Safari, que baixa o arquivo; anexo antigo, sem arquivo guardado, so mostra o nome.
                if (task.panelAttachments.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Anexos", fontWeight = FontWeight.Bold)
                    task.panelAttachments.forEach { anexo ->
                        val temArquivo = anexo.fileId.isNotBlank()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = temArquivo && abrindoAnexo == null) {
                                    abrindoAnexo = anexo.id
                                    erroAnexo = null
                                    escopo.launch {
                                        val link = store.linkDoAnexoDoPainel(anexo)
                                        val url = link.url
                                        if (url != null) {
                                            runCatching { abridor.openUri(url) }
                                                .onFailure { erroAnexo = "Não foi possível abrir o anexo." }
                                        } else {
                                            erroAnexo = link.erro
                                        }
                                        abrindoAnexo = null
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.AttachFile,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(anexo.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOf(anexo.sizeLabel, if (temArquivo) "" else "só o nome foi guardado")
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (abrindoAnexo == anexo.id) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else if (temArquivo) {
                                Icon(
                                    Icons.Rounded.Download,
                                    "Baixar ${anexo.name}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
                erroAnexo?.let { mensagem ->
                    Text(mensagem, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.End) {
                if (task.canDelete && !ehProjecao(task)) {
                    TextButton(onClick = { confirmandoExclusao = true }) {
                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                    }
                }
                if (task.canEdit && !ehProjecao(task)) {
                    TextButton(onClick = { editando = true }) { Text("Editar") }
                }
                TextButton(onClick = onDismiss) { Text("Fechar") }
            }
        }
    }

    if (confirmandoExclusao) {
        TaskDeleteDialog(
            task = task,
            onDismiss = { confirmandoExclusao = false },
            onDelete = {
                store.deleteTask(task.id)
                confirmandoExclusao = false
                onTaskChanged(null)
                onDismiss()
            },
            onDeleteSeries = {
                store.deleteTaskSeries(task.id)
                confirmandoExclusao = false
                onTaskChanged(null)
                onDismiss()
            },
        )
    }

    if (editando) {
        TaskEditorDialog(
            store = store,
            existing = task,
            onDismiss = {
                editando = false
                onTaskChanged(store.state.tasks.firstOrNull { it.id == task.id })
            },
        )
    }
}

/**
 * Confirmacao de exclusao. Numa tarefa comum, confirma e exclui. Numa tarefa RECORRENTE oferece as
 * duas saidas: somente esta data, ou a serie inteira. As duas ficaram desligadas do build 9 ate
 * 04/09 porque o contrato movel nao tinha como sustenta-las; o historico esta no `confirmButton`.
 *
 * Recebe a acao pronta em vez do store porque quem chama e que sabe animar a saida da linha antes
 * de a tarefa sumir de fato.
 */
@Composable
private fun TaskDeleteDialog(
    task: PopTask,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onDeleteSeries: () -> Unit,
) {
    val isRecurring = task.recurrence != RecurrenceKind.None
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isRecurring) "Atividade recorrente" else "Excluir atividade",
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Text(
                if (isRecurring) {
                    "“${task.title}” se repete. Excluir somente esta data mantém as outras; " +
                        "excluir a recorrência apaga a série inteira."
                } else {
                    "Confirma a exclusão de “${task.title}”?"
                },
            )
        },
        // As acoes vao juntas no confirmButton, e o dismissButton fica de fora.
        //
        // O AlertDialog do Material 3 dispoe dismissButton e confirmButton lado a lado, na mesma
        // linha. Com o confirmButton sendo uma Column de dois botoes, a linha alinhava o "Cancelar"
        // pelo centro vertical da coluna -- e ele aterrissava POR CIMA do botao vermelho. Nao era
        // margem apertada: era sobreposicao, com o texto de um lendo em cima do outro. Visto em
        // aparelho em 27/08, no build 7.
        //
        // POR QUE ESTES DOIS BOTOES FICARAM DESLIGADOS DO BUILD 9 ATE 04/09/2026, e o que mudou.
        // Vale ler antes de mexer, porque cada um dos tres motivos abaixo estragava dado de um
        // jeito diferente, e o terceiro estragava para o Android e para o painel tambem.
        //
        // 1. O servidor RECRIAVA a ocorrencia apagada. `materializeRecurringTasks`
        //    (src/lib/recurrence.server.ts) caminha da data do modelo ate hoje e cria toda data que
        //    nao esteja entre as existentes nem em `recurrenceExcludedDates`, e nao havia como
        //    dizer "pule esta data". RESOLVIDO no servidor, e nao aqui: ao apagar uma ocorrencia
        //    pelo endpoint movel ele registra a data nas linhas que sobram da serie, que e o mesmo
        //    que o painel ja fazia. O app so precisa apagar; nao monta nem devolve exclusao.
        // 2. Nao havia id de serie deste lado -- `recurrenceSeriesId` era null em toda tarefa
        //    vinda do servidor, e "toda a recorrencia" casava exatamente UMA linha. RESOLVIDO: o
        //    servidor manda `recurrenceParentId ?: id` e o `toPopTask` o carrega.
        // 3. "Somente esta data" avancava a `dueDate` localmente, e como todo `update` reenvia a
        //    lista visivel inteira, o servidor gravava essa data -- o PUT faz
        //    `existing.dueDate = item.dueDate`, ADOTA o que o aparelho manda. A serie saia de fase
        //    de forma PERMANENTE. NAO VOLTOU, e nao pode voltar: hoje "somente esta data" e uma
        //    exclusao comum, e nenhum caminho daqui mexe em `dueDate`.
        confirmButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = if (isRecurring) onDeleteSeries else onDelete,
                ) {
                    Text(if (isRecurring) "Toda a recorrência" else "Excluir")
                }
                if (isRecurring) {
                    TextButton(onClick = onDelete) { Text("Somente esta data") }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        },
    )
}

@Composable
private fun AndroidStyleTaskCard(
    task: PopTask,
    isCompleting: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onReorderStep: ((Int) -> Unit)? = null,
) {
    var dragging by remember(task.id) { mutableStateOf(false) }
    var dragOffset by remember(task.id) { mutableStateOf(0f) }
    val latestReorderStep = rememberUpdatedState(onReorderStep)
    val urgent = task.priority == Priority.Urgent && task.aberta
    val light = MaterialTheme.colorScheme.background.luminance() > .5f
    val cardColor by animateColorAsState(
        targetValue = when {
            task.completed -> MaterialTheme.colorScheme.surfaceVariant
            urgent -> if (light) Color(0xFFD63843) else Color(0xFFB52D3A)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(260),
        label = "task-card-color",
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isCompleting) .94f else if (dragging) 1.03f else 1f,
        animationSpec = spring(dampingRatio = .65f, stiffness = 360f),
        label = "task-card-scale",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (task.completed) 1f else .55f,
        animationSpec = spring(dampingRatio = .65f, stiffness = 250f),
        label = "task-check-scale",
    )
    val mainText = if (urgent) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (urgent) Color.White.copy(alpha = .84f) else MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        modifier = Modifier.fillMaxWidth().height(82.dp).scale(cardScale)
            .graphicsLayer {
                translationY = dragOffset
                shadowElevation = if (dragging) 18f else 0f
            }
            .then(if (onReorderStep != null) Modifier.pointerInput(task.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { dragging = true; dragOffset = 0f },
                    onDragEnd = { dragging = false; dragOffset = 0f },
                    onDragCancel = { dragging = false; dragOffset = 0f },
                    onDrag = { change, amount ->
                        change.consume()
                        dragOffset += amount.y
                        val threshold = size.height * .52f
                        if (dragOffset <= -threshold) {
                            latestReorderStep.value?.invoke(-1)
                            dragOffset = 0f
                        } else if (dragOffset >= threshold) {
                            latestReorderStep.value?.invoke(1)
                            dragOffset = 0f
                        }
                    },
                )
            } else Modifier)
            .clickable(onClick = onOpen),
    ) {
        Box(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxSize().padding(start = 14.dp, end = 60.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).clickable(
                        enabled = task.canComplete && !task.canceled && (!task.awaitingReview || task.isReviewer),
                        onClick = onToggle,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(22.dp)
                            .background(if (task.completed) PopBlue else Color.Transparent, CircleShape)
                            .border(
                                2.dp,
                                if (task.completed) PopBlue else if (urgent) Color.White.copy(alpha = .72f) else secondaryText.copy(alpha = .6f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (task.awaitingReview && !task.isReviewer) Icons.Rounded.HourglassEmpty else Icons.Rounded.Check,
                            if (task.completed) "Reabrir" else "Concluir",
                            tint = if (task.completed) Color.White else if (task.awaitingReview) secondaryText else Color.Transparent,
                            modifier = Modifier.size(15.dp).scale(checkScale),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(task.title, color = mainText, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (task.recurrence != RecurrenceKind.None) {
                            Icon(Icons.Rounded.Repeat, "Tarefa recorrente", tint = secondaryText, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        if (task.description.isNotBlank()) {
                            Icon(Icons.Rounded.Description, "Possui anotação", tint = secondaryText, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        if (task.attachmentName.isNotBlank() || task.panelAttachments.isNotEmpty()) {
                            Icon(Icons.Rounded.AttachFile, "Possui anexo", tint = secondaryText, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (task.awaitingReview) "Aguardando revisão" else
                                listOf(rotuloDePrazo(task), task.dueTime).filter(String::isNotBlank).joinToString(", "),
                            color = if (task.aberta && task.dueDate < todayIso() && !urgent) PopRed else secondaryText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Text(
                task.priority.label,
                color = if (urgent) Color.White else priorityColor(task.priority),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 9.dp),
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: PopTask,
    /**
     * A hora desta linha na agenda do calendario, ou `null` fora dela.
     *
     * Nao e `task.dueTime`: uma serie que repete varias vezes ao dia rende varias linhas da mesma
     * tarefa, cada uma com o seu horario. String vazia significa "nesta agenda, sem hora marcada".
     *
     * `null` desliga a calha E devolve o rotulo de data, porque fora de um cabecalho de dia a data
     * e a unica pista de prazo que a linha tem.
     */
    horario: String? = null,
    /**
     * Falso nas linhas repetidas da mesma tarefa dentro de um dia. Ver `CalendarRow.Entry.comAcoes`.
     *
     * O circulo aparece apenas na primeira linha porque o estado e um so.
     */
    mostrarAcoes: Boolean = true,
    moveTargets: List<AssignmentTarget>,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onMove: (AssignmentTarget) -> Unit,
    onDelete: () -> Unit,
    isCompleting: Boolean = false,
    onReorderStep: ((Int) -> Unit)? = null,
) {
    if (horario == null) {
        AndroidStyleTaskCard(task, isCompleting, onOpen, onToggle, onReorderStep)
        return
    }
    val isUrgent = task.priority == Priority.Urgent && task.aberta
    val isOverdue = task.aberta && task.dueDate < todayIso()
    // Mesma correcao aplicada ao CompactTaskRow da tela inicial: urgencia marcada por contorno, e
    // nao pintando o cartao inteiro de vermelho. Numa lista com varias tarefas o efeito era pior
    // que na home -- um bloco vermelho solido no meio da rolagem apaga tudo em volta.
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize().clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(
            1.dp,
            if (isUrgent) PopRed.copy(alpha = .55f) else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Largura de um IconButton, para a calha e os titulos seguirem alinhados na coluna
            // mesmo nas linhas que nao mostram o circulo.
            if (!mostrarAcoes) Spacer(Modifier.width(48.dp))
            // Tarefa que EXIGE revisao e ja foi enviada para ela nao aceita toque de quem nao e o
            // revisor, e o motivo esta no servidor: o `replaceMobileTasks` so mexe no status
            // quando o `completed` que chega difere do que ele tem, e para ele "waiting_review"
            // ja nao e concluida. O toque nao fazia nada, sem aviso nenhum.
            //
            // Antes de o servidor mandar estes campos era pior: a tarefa em revisao chegava como
            // um circulo vazio comum, a pessoa marcava, o servidor a devolvia para revisao e a
            // leitura seguinte trazia `completed = false` -- do lado de quem usa, o aplicativo
            // "desmarcou sozinho". Era o mesmo sintoma que ja custou uma investigacao inteira.
            //
            // Para o REVISOR nada muda: ele cai no outro ramo do servidor e conclui normalmente.
            val aguardaRevisao = task.awaitingReview && !task.isReviewer
            // `canComplete` vem do servidor e cobre os dois sentidos (la ele e
            // `permissions.canComplete || permissions.canReopen`). Sem isto o circulo era clicavel
            // para quem o servidor ia recusar, e a tarefa marcava e desmarcava sozinha na
            // sincronizacao seguinte -- o mesmo sintoma da tarefa em revisao, por outra causa.
            if (mostrarAcoes) IconButton(
                onClick = onToggle,
                // Cancelada se reabre pelo detalhe (F11), que grava o comentario automatico.
                enabled = task.canComplete && !aguardaRevisao && !task.canceled,
            ) {
                Icon(
                    when {
                        task.canceled -> Icons.Rounded.Block
                        aguardaRevisao -> Icons.Rounded.HourglassEmpty
                        task.completed -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.RadioButtonUnchecked
                    },
                    when {
                        task.canceled -> "Cancelada"
                        aguardaRevisao -> "Aguarda revisão"
                        task.completed -> "Reabrir"
                        else -> "Concluir"
                    },
                    // Era um "check" colorido pela prioridade em toda tarefa PENDENTE, o que lia
                    // como se ja estivesse concluida -- e a cor da prioridade ja aparece no rotulo
                    // ao lado, entao o icone repetia a informacao e mentia sobre o estado. Circulo
                    // vazio para pendente, circulo marcado para concluida: o icone passa a dizer o
                    // estado, e a cor passa a dizer a acao.
                    tint = when {
                        task.canceled -> MaterialTheme.colorScheme.outline
                        aguardaRevisao -> PopOrange
                        task.completed -> PopGreen
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            // A calha. Largura FIXA de proposito: e o que faz os horarios se alinharem coluna
            // abaixo, e alinhados eles podem ser lidos de relance como um dia. Deixando a largura
            // ao texto, "9:00" e "14:30" sairiam desencontrados e a coluna deixaria de ser regua.
            if (horario != null) {
                // A calha guarda a hora E o selo de recorrencia, um sob o outro.
                //
                // O selo ficava numa linha propria abaixo do titulo, e na agenda aquela linha nao
                // tinha mais nada: o rotulo de data e omitido porque o cabecalho do dia e a calha
                // ja dizem quando e. Medido na previa, a 393dp: o cartao tinha ~101dp de altura e
                // ~25dp iam para uma linha que mostrava um glifo de 9dp. A calha, ao lado, tinha
                // folga vertical sobrando.
                //
                // **Por que nao foi por largura.** A tentativa obvia era caber o titulo em uma
                // linha so. Medido: "Assar a fornada da manhã" pede ~206dp e ha 174dp. Recuperar
                // 32dp exigiria encolher os dois alvos de toque abaixo dos 44dp que a Apple pede
                // E o corpo do texto. Altura sai de graca; largura sairia caro.
                Column(
                    modifier = Modifier.width(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        // Sem hora marcada mostra um travessao, nao vazio: o vazio leria como falha
                        // de desenho, o travessao diz que a tarefa e do dia mas nao tem hora.
                        horario.ifBlank { "—" },
                        color = if (!task.aberta) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        // Sem isto, escala de fonte grande (Dynamic Type) quebraria "14:30" em duas
                        // linhas dentro dos 40dp, esticando o cartao e destruindo justamente o
                        // alinhamento de coluna que a calha existe para criar. A previa nao pega
                        // isso: no desktop a escala e sempre 1.0.
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (task.recurrence != RecurrenceKind.None) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Repeat,
                                task.recurrence.label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(11.dp),
                            )
                            // Qual ocorrencia da serie. Ver a nota longa no rodape sobre por que
                            // este numero existe: sem ele duas linhas com o MESMO titulo leem como
                            // tarefa duplicada.
                            if (task.recurrenceOccurrence > 1) {
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    "${task.recurrenceOccurrence}ª",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        task.title,
                        fontWeight = FontWeight.SemiBold,
                        color = if (!task.aberta) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f),
                    )
                    // Na agenda o rotulo escrito sai, e a borda vermelha do cartao fica sozinha
                    // dizendo a urgencia.
                    //
                    // Nao e economia gratuita: medido na previa, a calha mais o circulo mais o
                    // `⋮` mais este rotulo deixavam o titulo com largura para TRES linhas --
                    // "Retorno da / Mel — pós- / cirúrgico". A calha existe para tornar o dia
                    // legivel de relance, e nao para picar o titulo. Fora da agenda nada muda:
                    // lá não há calha e o rotulo continua.
                    if (isUrgent && horario == null) {
                        Spacer(Modifier.width(8.dp))
                        Text("Urgente", color = PopRed, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    SeloDeJustificativa(task, isOverdue)
                }
                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 2,
                    )
                }
                // O rodape so existe FORA da agenda.
                //
                // Na agenda o cabecalho do dia ja diz a data, a calha diz a hora, e o selo de
                // recorrencia subiu para a calha -- entao nao sobrava nada para mostrar aqui. A
                // Row continuava sendo criada mesmo assim, e uma linha vazia mais o espacador
                // custavam ~25dp dos ~101dp do cartao. Com ela fora, cabe um cartao a mais na
                // mesma dobra.
                if (horario == null) {
                    Spacer(Modifier.height(5.dp))
                    val dateTint =
                        if (isOverdue) PopRed else MaterialTheme.colorScheme.onSurfaceVariant
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            // Era a data ISO crua: "2026-08-20 • 09:00". Ninguem le assim.
                            rotuloDePrazo(task),
                            color = dateTint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    // Antes so os detalhes contavam que a tarefa se repete, e era preciso abrir
                    // uma por uma para descobrir.
                    if (task.recurrence != RecurrenceKind.None) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Repeat,
                            task.recurrence.label,
                            tint = dateTint,
                            modifier = Modifier.size(13.dp),
                        )
                        // Qual ocorrencia da serie -- e o que faz duas linhas com o MESMO titulo
                        // pararem de parecer tarefa duplicada.
                        //
                        // No servidor cada ocorrencia e uma linha propria (cloneOccurrence, ligadas
                        // por recurrenceParentId), e o materializeRecurringTasks cria as que
                        // faltam caminhando ate hoje -- em toda leitura E em toda escrita. Entao a
                        // ocorrencia nova aparece de repente, colada a uma acao sem relacao
                        // nenhuma, e a lista mostrava dois cartoes iguais distinguidos so por
                        // "Ontem"/"Hoje" em corpo 11. Foi lido como "a tarefa que eu concluí
                        // voltou", em 01/09.
                        //
                        // O numero ja vinha no cofre da recorrencia desde o build 8; so nunca
                        // tinha sido mostrado.
                        if (task.recurrenceOccurrence > 1) {
                            Spacer(Modifier.width(3.dp))
                            Text(
                                "${task.recurrenceOccurrence}ª",
                                color = dateTint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

/**
 * Gestao rapida por gesto na lista de tarefas.
 *
 * Arrastar para a ESQUERDA pede exclusao; para a DIREITA, troca o responsavel. A escolha do lado
 * segue a convencao do iOS, onde o gesto destrutivo vem da direita para a esquerda -- e Mail,
 * Lembretes e Mensagens ensinam isso ao usuario antes de ele abrir este app.
 *
 * `onDelete` abre o dialogo de confirmacao e `onMove` usa a mesma regra de atribuicao da edicao.
 *
 * `confirmValueChange` devolve **false** de proposito nos dois lados. Devolver true faria o cartao
 * sair da tela: certo para um "arraste para arquivar", errado aqui, porque excluir ainda precisa de
 * confirmacao e trocar responsavel nao remove nada da lista. Com false, o cartao volta ao lugar e
 * quem decide o que acontece com ele e o dialogo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskRow(
    task: PopTask,
    isCompleting: Boolean = false,
    moveTargets: List<AssignmentTarget>,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onMove: (AssignmentTarget) -> Unit,
    onDelete: () -> Unit,
) {
    var showAssign by remember { mutableStateOf(false) }
    // Sem a permissao tasks.assign o servidor recusa a troca, e rememberMoveTargets devolve lista
    // vazia. Nesse caso o gesto para a direita fica desligado, em vez de abrir um dialogo sem
    // nenhuma opcao dentro.
    //
    // `task.canAssign` porque tasks.assign sozinho nao basta: sem hierarquia sobre esta tarefa o
    // servidor ignora a troca, e a linha voltaria sozinha ao lugar na sincronizacao seguinte.
    val podeReatribuir = moveTargets.isNotEmpty() && task.canAssign

    val estado = rememberSwipeToDismissBoxState(
        confirmValueChange = { valor ->
            when (valor) {
                SwipeToDismissBoxValue.EndToStart -> onDelete()
                SwipeToDismissBoxValue.StartToEnd -> if (podeReatribuir) showAssign = true
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
    )

    SwipeToDismissBox(
        state = estado,
        enableDismissFromStartToEnd = podeReatribuir,
        enableDismissFromEndToStart = true,
        backgroundContent = { TaskSwipeBackground(estado.dismissDirection) },
    ) {
        TaskRow(
            task = task,
            isCompleting = isCompleting,
            moveTargets = moveTargets,
            onOpen = onOpen,
            onToggle = onToggle,
            onMove = onMove,
            onDelete = onDelete,
        )
    }

    if (showAssign) {
        TaskAssignDialog(
            task = task,
            targets = moveTargets,
            onPick = onMove,
            onDismiss = { showAssign = false },
        )
    }
}

/** O que aparece atras do cartao enquanto ele desliza: cor, icone e a palavra do que vai acontecer. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskSwipeBackground(direcao: SwipeToDismissBoxValue) {
    if (direcao == SwipeToDismissBoxValue.Settled) return
    val excluir = direcao == SwipeToDismissBoxValue.EndToStart
    Box(
        Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.medium)
            .background(if (excluir) MaterialTheme.colorScheme.error else PopBlue)
            .padding(horizontal = 22.dp),
        // O rotulo nasce do lado de onde o dedo veio, e nao no centro: assim ele aparece ja no
        // primeiro centimetro do gesto, antes de o cartao ter saido do lugar.
        contentAlignment = if (excluir) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (excluir) Icons.Rounded.DeleteOutline else Icons.Rounded.Person,
                null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Text(
                if (excluir) "Excluir" else "Responsável",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

/** Lista de responsaveis possiveis, aberta pelo gesto. Mesma fonte de dados do menu de tres pontos. */
@Composable
private fun TaskAssignDialog(
    task: PopTask,
    targets: List<AssignmentTarget>,
    onPick: (AssignmentTarget) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Responsável") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                targets.forEach { target ->
                    val atual = target.kind == task.assignment.kind && target.id == task.assignment.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable {
                                if (!atual) onPick(target)
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            assignmentIcon(target.kind),
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            assignmentLabel(target),
                            modifier = Modifier.padding(start = 12.dp).weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (atual) Icon(Icons.Rounded.Check, null, tint = PopBlue)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}

/**
 * "1 pendentes" aparecia no cabecalho de todo setor com uma tarefa so, e o mesmo defeito estava em
 * "1 atrasadas" e "1 concluídas" no cartao de conta. Concordancia errada num numero pequeno nao
 * quebra nada, mas e o tipo de coisa que quem usa nota antes de notar qualquer acerto.
 */
private fun plural(quantidade: Int, singular: String, plural: String): String =
    "$quantidade ${if (quantidade == 1) singular else plural}"

/** Rotulo e icone de um destino de atribuicao, para o menu e para o dialogo dizerem a mesma coisa. */
private fun assignmentLabel(target: AssignmentTarget): String = when (target.kind) {
    AssignmentKind.Person -> target.label
    AssignmentKind.Group -> "Grupo: ${target.label}"
    AssignmentKind.Sector -> "Setor: ${target.label}"
    // A lista so existe dentro de empresa, onde None e o alvo `company`. O `target.label` continua
    // "Sem responsável" por causa do fio; so a tela diz o que ele e.
    AssignmentKind.None -> "Empresa"
}

private fun assignmentIcon(kind: AssignmentKind): ImageVector = when (kind) {
    AssignmentKind.Person -> Icons.Rounded.Person
    AssignmentKind.Group -> Icons.Rounded.Groups
    AssignmentKind.Sector -> Icons.Rounded.Apartment
    AssignmentKind.None -> Icons.Rounded.Business
}

/**
 * "Cancelada" ou "Justificada" ao lado do titulo (F11). Justificada so faz sentido em atrasada: e a
 * resposta ao "por que isto passou do prazo?".
 */
@Composable
private fun SeloDeJustificativa(task: PopTask, atrasada: Boolean) {
    val (texto, cor) = when {
        task.canceled -> "Cancelada" to MaterialTheme.colorScheme.onSurfaceVariant
        atrasada && task.justification != null -> "Justificada" to PopOrange
        else -> return
    }
    Spacer(Modifier.width(8.dp))
    Text(texto, color = cor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
}

/** "2026-11-11T22:09:27.494Z" -> "11/11/2026". O que nao for ISO volta como veio. */
private fun dataCurtaDeIso(valor: String): String {
    val partes = valor.take(10).split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else valor
}

/**
 * Justificar tarefa nao concluida (F11), no detalhe da tarefa. As mesmas duas saidas do painel:
 * "vou fazer depois" (so em atrasada; ela segue aberta, com o selo "Justificada") e "nao sera feita"
 * (em qualquer aberta; vira Cancelada). Quem pode (`canJustify`, a permissao de mudar o status)
 * edita ou desfaz. A regra e o comentario automatico estao no servidor: aqui so se oferece o que
 * ele aceita, e a recusa dele aparece embaixo do campo.
 */
@Composable
private fun SecaoDeJustificativa(task: PopTask, store: PopStore, onTaskChanged: (PopTask?) -> Unit) {
    // "later" ou "not_done" enquanto o campo esta aberto; nulo fora dele.
    var editando by remember(task.id) { mutableStateOf<String?>(null) }
    var texto by remember(task.id) { mutableStateOf("") }
    var salvando by remember(task.id) { mutableStateOf(false) }
    var erro by remember(task.id) { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()
    val atual = task.justification
    val atrasada = task.aberta && task.dueDate < todayIso()
    // Projecao nao tem linha no servidor; sem serverId a tarefa ainda nao subiu.
    val pode = task.canJustify && task.serverId != null && !ehProjecao(task) && !store.state.apiToken.isNullOrBlank()
    val oferecerAtraso = pode && atrasada && atual == null
    val oferecerNaoSeraFeita = pode && task.aberta
    val oferecerDesfazer = pode && (atual != null || task.canceled)
    if (atual == null && !task.canceled && !oferecerAtraso && !oferecerNaoSeraFeita) return

    fun enviar(kind: String?, valor: String) {
        salvando = true
        erro = null
        escopo.launch {
            val falha = store.justificarTarefa(task, kind, valor)
            salvando = false
            if (falha != null) {
                erro = falha
            } else {
                editando = null
                onTaskChanged(store.state.tasks.firstOrNull { it.serverId == task.serverId } ?: task)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (task.canceled || atual == null) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .5f)
        } else {
            PopOrange.copy(alpha = .12f)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                atual != null -> {
                    Text(
                        if (task.canceled) "Cancelada: não será feita" else "Justificada: vai fazer depois",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    Text(atual.text, fontSize = 13.sp)
                    Text(
                        listOf(atual.authorName, dataCurtaDeIso(atual.createdAt)).filter { it.isNotBlank() }.joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                }
                task.canceled -> Text("Tarefa cancelada", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                else -> Text(
                    if (oferecerAtraso) {
                        "Não deu para concluir no prazo? Justifique o atraso ou diga que ela não será feita."
                    } else {
                        "Se esta tarefa não vai mais ser feita, registre o motivo."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
            val tipo = editando
            if (tipo != null) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { if (it.length <= 500) texto = it },
                    // Rotulo curto: o longo quebrava em duas linhas por cima da borda do campo.
                    label = { Text(if (tipo == "later") "Por que atrasou?" else "Por que não será feita?") },
                    placeholder = if (tipo == "later") ({ Text("E quando vai fazer") }) else null,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { editando = null; erro = null }, enabled = !salvando) { Text("Voltar") }
                    TextButton(
                        onClick = { enviar(tipo, texto) },
                        enabled = !salvando && texto.trim().length >= 3,
                    ) {
                        Text(
                            when {
                                salvando -> "Salvando..."
                                tipo == "not_done" -> "Cancelar a tarefa"
                                else -> "Salvar justificativa"
                            },
                        )
                    }
                }
            } else if (pode) {
                FlowRowDeAcoes {
                    if (oferecerAtraso) {
                        OutlinedButton(onClick = { editando = "later"; texto = ""; erro = null }) { Text("Justificar atraso") }
                    }
                    if (atual != null) {
                        OutlinedButton(onClick = {
                            editando = if (task.canceled) "not_done" else "later"
                            texto = atual.text
                            erro = null
                        }) { Text("Editar") }
                    }
                    if (oferecerNaoSeraFeita) {
                        OutlinedButton(onClick = { editando = "not_done"; texto = ""; erro = null }) { Text("Não será feita") }
                    }
                    if (oferecerDesfazer) {
                        OutlinedButton(onClick = { enviar(null, "") }, enabled = !salvando) {
                            Text(if (task.canceled) "Reabrir tarefa" else "Remover justificativa")
                        }
                    }
                }
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowDeAcoes(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) { content() }
}

@Composable
private fun CompactTaskRow(task: PopTask) {
    val isUrgent = task.priority == Priority.Urgent && task.aberta
    val isOverdue = task.aberta && task.dueDate < todayIso()
    val accent = priorityColor(task.priority)

    // A tarefa urgente pintava o cartao INTEIRO de vermelho solido. Com o cartao azul do topo na
    // mesma tela, viravam dois blocos saturados disputando o olho -- e urgencia que aparece como
    // parede de cor deixa de ser aviso e vira ruido. Aqui o vermelho fica numa faixa lateral e no
    // rotulo: continua sendo a primeira coisa que se ve numa lista, sem gritar por cima do resto.
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, if (isUrgent) PopRed.copy(alpha = .55f) else MaterialTheme.colorScheme.outline),
    ) {
        // Uma faixa vertical vermelha na borda esquerda foi tentada aqui e removida: o raio de
        // canto do cartao a recorta e sobra um risco no meio da lateral. O contorno vermelho ja
        // marca o cartao inteiro, entao a faixa era acessorio sem funcao.
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(9.dp).background(accent, CircleShape))
            Spacer(Modifier.size(11.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(task.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
                    SeloDeJustificativa(task, isOverdue)
                }
                Text(
                    rotuloDePrazo(task),
                    color = if (isOverdue) PopRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                )
            }
            Spacer(Modifier.size(10.dp))
            Text(
                task.priority.label,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * Linha da agenda. Modelar as linhas como dados, em vez de despejar item/items soltos dentro da
 * LazyColumn, e o que torna possivel saber em que indice cada dia caiu -- sem isso o toque num dia
 * da grade nao teria como rolar a lista ate ele.
 */
private sealed interface CalendarRow {
    /** Tudo que e anterior a hoje, recolhido numa secao so. */
    data class PastHeader(val overdueCount: Int, val total: Int) : CalendarRow
    data class DayHeader(val date: LocalDate) : CalendarRow
    data class Section(val date: LocalDate, val label: String) : CalendarRow

    /**
     * Uma tarefa posicionada na agenda. O `horario` NAO e um campo da tarefa: e a posicao dela
     * dentro do dia, produzida por `expandirDia`. Uma serie que repete tres vezes ao dia gera
     * TRES Entry da mesma tarefa, com horarios diferentes -- e por isso que o horario entra na
     * chave da LazyColumn.
     *
     * `null` significa "fora de uma agenda de dia": e o caso das linhas de "Atrasadas", que nao
     * tem cabecalho de dia acima e por isso precisam mostrar a data.
     */
    data class Entry(
        val task: PopTask,
        val horario: String? = null,
        /**
         * Falso nas linhas REPETIDAS da mesma tarefa no mesmo dia.
         *
         * Uma serie de tres horarios rende tres linhas, mas o servidor guarda UMA linha por DATA --
         * nao existe conclusao por horario no contrato. Com o circulo em todas, concluir a das 8h
         * marcaria as tres, inclusive a das 20h que ninguem fez. Melhor nao oferecer a acao do que
         * oferece-la mentindo.
         */
        val comAcoes: Boolean = true,
    ) : CalendarRow

    /** A regua do "agora", so no dia de hoje e so entre tarefas com horario. */
    data class Now(val hora: String) : CalendarRow
}

private fun calendarRowKey(row: CalendarRow): String = when (row) {
    is CalendarRow.PastHeader -> "antes-de-hoje"
    is CalendarRow.DayHeader -> "dia-${row.date}"
    // A data entra na chave porque "Agenda do dia" se repete a cada dia, e chave repetida derruba
    // a LazyColumn em tempo de execucao, nao de compilacao.
    is CalendarRow.Section -> "secao-${row.date}-${row.label}"
    // O horario entra na chave porque a MESMA tarefa aparece mais de uma vez no mesmo dia quando
    // a serie repete varias vezes ao dia -- e chave repetida derruba a LazyColumn em tempo de
    // execucao, nao de compilacao.
    is CalendarRow.Entry -> "tarefa-${row.task.id}-${row.horario ?: "sem-hora"}"
    is CalendarRow.Now -> "agora"
}

/**
 * Ordem da lista de tarefas dentro de um setor: pendentes antes de concluidas, depois o prazo mais
 * proximo, e a prioridade desempata. A tela nao ordenava nada -- as tarefas sairam na ordem em que
 * chegaram, com urgente e concluida embaralhadas -- enquanto o Android ja poe pendente antes de
 * concluida e ordena por data.
 *
 * O `ifBlank` nao e detalhe: dueDate e String, e a string vazia ordena ANTES de "2026-...", entao
 * sem ele a tarefa sem data pularia para o topo em vez de ir para o fim.
 */
private val taskListOrder = compareBy<PopTask>(
    { !it.aberta },
    { it.dueDate.ifBlank { "9999-12-31" } },
    { -it.priority.ordinal },
)

/**
 * O codigo de dia da semana que atravessa o fio. Identico nos dois lados, conferido literalmente:
 * `dayTokens` em `mobile-api.server.ts` na escrita e o `dayMap` na leitura, e o mesmo mapa no app
 * Android. 1 = segunda ... 7 = domingo, que e o que `isoDayNumber` devolve.
 *
 * A semantica do `recurrenceDetail` MUDA conforme a regra, e trocar as duas inverte o resultado:
 * em "Diária" ele lista os dias a PULAR, em "Semanal" os dias a INCLUIR, e em "Mensal" e o dia do
 * mes escrito como numero.
 */
private val codigoDoDia = mapOf(
    "S" to 1, "T" to 2, "Q" to 3, "Q2" to 4, "S2" to 5, "Sá" to 6, "D" to 7,
)

/**
 * A proxima data de uma serie, a partir de uma data qualquer dela.
 *
 * Portado do app Android (`advanceRecurrenceDate`), que e codigo ja provado em producao, com uma
 * traducao obrigatoria: la e `java.time` (`plusDays`, `plusMonths`, `withDayOfMonth`,
 * `lengthOfMonth`), que nao existe no commonMain. Aqui tudo sai de `DatePeriod`, do construtor de
 * `LocalDate` e dos ajudantes do `PopDates.kt` -- as mesmas APIs que ja compilaram verdes, pela
 * regra de nao apostar em binding de Kotlin/Native sem gastar um build inteiro para descobrir.
 *
 * Devolve nulo para regra que nao se sabe avancar, inclusive "Personalizada": o dominio nao a
 * representa, e chutar uma data seria pior que nao desenhar ponto nenhum.
 */
private fun advanceRecurrenceDate(task: PopTask, from: LocalDate): LocalDate? {
    val intervalo = task.recurrenceInterval.coerceAtLeast(1)
    val dias = task.recurrenceDetail.split(",").mapNotNull { codigoDoDia[it.trim()] }
    return when (task.recurrenceRule) {
        "Diária" -> {
            val excluidos = dias.toSet()
            var proxima = from.plus(DatePeriod(days = intervalo))
            // Teto de 7: se a pessoa excluir os sete dias da semana, sem ele o laco nao termina.
            var tentativas = 0
            while (isoDayNumber(proxima) in excluidos && tentativas < 7) {
                proxima = proxima.plus(DatePeriod(days = 1))
                tentativas += 1
            }
            if (isoDayNumber(proxima) in excluidos) null else proxima
        }
        "Semanal" -> {
            val escolhidos = dias.sorted().ifEmpty { listOf(isoDayNumber(from)) }
            val diaAtual = isoDayNumber(from)
            val inicioDaSemana = from.plus(DatePeriod(days = -(diaAtual - 1)))
            val aindaNestaSemana = escolhidos.firstOrNull { it > diaAtual }
            if (aindaNestaSemana != null) {
                inicioDaSemana.plus(DatePeriod(days = aindaNestaSemana - 1))
            } else {
                inicioDaSemana
                    .plus(DatePeriod(days = 7 * intervalo))
                    .plus(DatePeriod(days = escolhidos.first() - 1))
            }
        }
        "Mensal" -> {
            val alvo = from.plus(DatePeriod(months = intervalo))
            // Dia 31 em fevereiro nao existe. O `plus` ja acomoda o mes, e o `coerceIn` acomoda o
            // dia pedido: uma serie do dia 31 cai no dia 28 ou 29 e volta ao 31 no mes seguinte.
            val ultimoDia = daysInMonth(alvo.year, alvo.monthNumber)
            val dia = task.recurrenceDetail.trim().toIntOrNull()?.coerceIn(1, ultimoDia)
                ?: from.dayOfMonth.coerceAtMost(ultimoDia)
            LocalDate(alvo.year, alvo.monthNumber, dia)
        }
        "Anual" -> from.plus(DatePeriod(years = intervalo))
        else -> null
    }
}

/** Prefixo do id de uma ocorrencia que so existe na tela. Ver `projetarOcorrencias`. */
private const val PREFIXO_PROJECAO = "proj:"

/** Teto de voltas por serie, para que dado estranho nao trave a interface. */
private const val LIMITE_DE_PROJECAO = 400

internal fun ehProjecao(task: PopTask): Boolean = task.id.startsWith(PREFIXO_PROJECAO)

/**
 * As ocorrencias futuras de cada serie, ate `ate`, que o servidor ainda nao materializou.
 *
 * **Por que isto existe.** O servidor cria a linha de uma ocorrencia recorrente dia a dia, quando
 * chega a data. Ate aqui o calendario so desenhava o que ja era registro, entao um mes inteiro de
 * tarefa diaria aparecia com um punhado de pontos: o dia de hoje aceso e os proximos vazios. Quem
 * tem tarefa todo dia via um calendario que dizia que nao tinha nada para fazer.
 *
 * **Por que a projecao entra ANTES do agrupamento por data, e nao so na grade.** A grade e a agenda
 * leem a mesma fonte de proposito -- ha um comentario na tela dizendo isso. Projetar so na grade
 * acenderia um ponto que o toque nao cumpre, que e exatamente o defeito que aquela decisao evita.
 *
 * **O que NAO se projeta:**
 * - data que a pessoa apagou (`recurrenceExcludedDates`), senao a tela ressuscitaria justamente o
 *   que ela mandou sumir;
 * - data que ja existe como registro, para a ocorrencia real nao aparecer em dobro;
 * - alem do fim da serie, nos dois modos que o contrato tem ("Após" N vezes e "Em uma data");
 * - **nada ANTES de `de`**, que a tela passa como hoje. O passado e o que o servidor registrou, e
 *   so ele sabe o que de fato aconteceu. Projetar para tras inventaria tarefas atrasadas que
 *   ninguem pode concluir, porque nao existe linha do outro lado para marcar -- engordaria o
 *   contador de "Atrasadas" com fantasmas.
 *
 * A copia sai com `serverId` nulo, sem checklist marcada e com `completed = false`: ela nao e uma
 * linha do servidor, e mostrar o progresso da ocorrencia de hoje numa data futura seria mentira.
 */
private fun projetarOcorrencias(
    tasks: List<PopTask>,
    de: LocalDate,
    ate: LocalDate,
): List<PopTask> {
    // A chave da serie. `recurrenceSeriesId` e o caminho certo -- e o `recurrenceParentId ?: id` do
    // servidor --, mas ele pode vir nulo contra servidor anterior ao build 14.
    //
    // **Cair para o `id` da tarefa seria pior que nao projetar.** Duas ocorrencias reais da mesma
    // serie viram DUAS series, cada uma com seu proprio conjunto de "datas que ja existem": a
    // projecao da primeira nao enxerga a data real da segunda e desenha uma ocorrencia fantasma
    // por cima de uma tarefa que existe de verdade. O usuario ve a mesma tarefa duas vezes no
    // mesmo dia -- exatamente o sintoma "a tarefa que eu concluí voltou" que ja custou uma
    // investigacao inteira neste projeto.
    //
    // O recuo e por titulo e alvo, que sao identicos entre ocorrencias da mesma serie.
    fun serieDe(task: PopTask) = task.recurrenceSeriesId?.takeIf { it.isNotBlank() }
        ?: "${task.title}|${task.assignment.kind}|${task.assignment.id.orEmpty()}"
    val jaExistem = tasks.mapTo(mutableSetOf()) { "${serieDe(it)}:${it.dueDate}" }
    val projetadas = mutableListOf<PopTask>()

    tasks.filter { it.recurrenceRule.isNotBlank() && it.recurrenceRule != "Não repetir" }
        .groupBy { serieDe(it) }
        .forEach { (serie, daSerie) ->
            // O modelo e a ocorrencia MAIS RECENTE da serie: e dela que o servidor partiria, e e
            // ela que carrega a contagem de ocorrencias em dia.
            // A conta parte da posicao na serie: uma ocorrencia movida "so esta" nao muda o ritmo.
            val modelo = daSerie.maxByOrNull { it.posicaoNaSerie() } ?: return@forEach
            var data = parseIsoDate(modelo.posicaoNaSerie()) ?: return@forEach
            var ocorrencia = modelo.recurrenceOccurrence
            var voltas = 0

            while (voltas < LIMITE_DE_PROJECAO) {
                data = advanceRecurrenceDate(modelo, data) ?: break
                ocorrencia += 1
                voltas += 1
                if (data > ate) break

                val dentroDoFim = when (modelo.recurrenceEndMode) {
                    "Após" -> ocorrencia <= (modelo.recurrenceEndValue.trim().toIntOrNull() ?: 1)
                    "Em uma data" ->
                        parseIsoDate(modelo.recurrenceEndValue)?.let { data <= it } ?: true
                    else -> true
                }
                if (!dentroDoFim) break

                if (data < de) continue
                val iso = data.toString()
                if (iso in modelo.recurrenceExcludedDates) continue
                if (!jaExistem.add("$serie:$iso")) continue

                projetadas += modelo.copy(
                    id = "$PREFIXO_PROJECAO$serie:$iso",
                    serverId = null,
                    dueDate = iso,
                    recurrenceSlotDate = "",
                    dateMoveFrom = null,
                    dateMoveScope = null,
                    completed = false,
                    recurrenceOccurrence = ocorrencia,
                    checklist = modelo.checklist.map { it.copy(done = false) },
                )
            }
        }
    return projetadas
}

/** Uma tarefa posicionada num horario do dia. Ver `expandirDia`. */
private data class NaAgenda(val task: PopTask, val horario: String?)

/**
 * Dentro de um dia a cascata e outra, de proposito: a data ja e a mesma para todos, entao quem
 * manda e o HORARIO.
 *
 * O horario vem antes de `completed`, ao contrario da `taskListOrder` da aba Tarefas. Nao e
 * descuido: numa lista de afazeres o que importa e o que falta fazer, e pendente sobe; numa agenda
 * o que importa e a ordem do dia, e uma tarefa das 9h concluida vem antes de uma das 10h pendente
 * porque foi isso que aconteceu. E a mesma ordem que o painel web adotou.
 */
private val agendaOrder = compareBy<NaAgenda>(
    // Sem horario vai para o fim. "99:99" nao e hora valida e nunca colide com uma de verdade.
    { it.horario ?: "99:99" },
    { !it.task.aberta },
    { -it.task.priority.ordinal },
    { it.task.title },
)

/**
 * Os horarios de uma tarefa dentro de um dia.
 *
 * `recurrenceTimes` manda quando existe: e o campo que guarda os horarios de uma serie que repete
 * varias vezes ao dia, e o `dueTime` de uma tarefa assim e so o primeiro deles. Mesma precedencia
 * que o painel web usa.
 *
 * Lista vazia significa "sem hora marcada", que e diferente de "nao aparece": a tarefa entra na
 * agenda, no fim do dia, sob "Sem horário definido".
 */
private fun rotuloDePrazo(task: PopTask): String =
    // Tarefa do painel chega com `dueTime` vazio e o horario em `recurrenceTimes`. A agenda ja sabia
    // disso; as listas diziam so "Hoje".
    taskDateLabel(task.dueDate, horariosDaTarefa(task).joinToString(", "), todayDate())

private fun horariosDaTarefa(task: PopTask): List<String> {
    // `horaComparavel` porque o `dueTime` e texto livre dos dois lados do fio e pode chegar "9:00".
    // O `recurrenceTimes` ja vem validado por regex e nao precisaria, mas passar os dois pelo mesmo
    // caminho evita que a lista saia com formatos misturados na mesma coluna.
    val doCofre = task.recurrenceTimes.filter { it.isNotBlank() }.map { horaComparavel(it) }
    if (doCofre.isNotEmpty()) return doCofre.distinct().sorted()
    return if (task.dueTime.isNotBlank()) listOf(horaComparavel(task.dueTime)) else emptyList()
}

/**
 * Abre as tarefas de um dia em uma linha POR HORARIO, e ordena.
 *
 * Uma serie que repete as 8h, 14h e 20h ocupa tres lugares na agenda do dia, e nao um -- e o que
 * torna a lista uma agenda em vez de um resumo. O servidor guarda uma linha por DATA
 * (materializeRecurringTasks), nunca uma por horario, entao esta expansao e local e nao vai para o
 * fio: `toApiTask` continua enviando uma tarefa so.
 */
private fun expandirDia(tasks: List<PopTask>): List<NaAgenda> =
    tasks.flatMap { task ->
        val horarios = horariosDaTarefa(task)
        if (horarios.isEmpty()) listOf(NaAgenda(task, null)) else horarios.map { NaAgenda(task, it) }
    }.sortedWith(agendaOrder)

/**
 * Os nomes de quem esta encarregado de uma tarefa.
 *
 * O `assignee` do servidor e `assignees.join(", ")` -- numa tarefa com dois responsaveis ele
 * chega como "Ana, Bruno" numa string so. Sem separar, o nome composto nao casa com funcionario
 * nenhum, e o filtro por setor perderia a tarefa.
 */
private fun responsaveisDaTarefa(task: PopTask): List<String> {
    val daLista = task.assignees.orEmpty().filter { it.isNotBlank() }
    if (daLista.isNotEmpty()) return daLista
    // "Sem responsável" e a string LITERAL que o servidor manda quando nao ha ninguem
    // (`assignees.join(", ") || "Sem responsável"`), e nao um nome. Sem esta guarda a funcao
    // devolveria uma pessoa inexistente e o proximo a usa-la herdaria a mentira.
    return task.assignee.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.equals("Sem responsável", ignoreCase = true) }
}

/**
 * A que setores uma tarefa pertence, para o filtro do calendario.
 *
 * Nao e "o alvo da tarefa": regra portada do `getCalendarTaskDepartmentIds` do painel web, que
 * vive em `src/components/calendar/calendar-task.ts` -- **na `main`, ainda nao mesclada aqui**;
 * procurar por ele nesta branch nao acha nada. Uma tarefa entra num setor se
 *
 *   - o ALVO dela e aquele setor; ou
 *   - alguem ligado a ela pertence ao setor -- o alvo quando e pessoa, cada responsavel, e os
 *     membros do grupo quando o alvo e um grupo.
 *
 * Sem a segunda regra, filtrar "Comercial" esconderia a tarefa que o gerente do Comercial atribuiu
 * a uma pessoa da equipe dele, que e justamente o que ele quer ver.
 *
 * Responsavel casa por NOME, nao por id, porque nome e a unica coisa que o fio carrega. E o mesmo
 * critério que o servidor usa em `mobileResponsibleId`.
 */
private fun setoresDaTarefa(task: PopTask, company: CompanyWorkspace?): Set<String> {
    if (company == null) return emptySet()
    val setores = mutableSetOf<String>()
    if (task.assignment.kind == AssignmentKind.Sector) task.assignment.id?.let { setores += it }

    // `activeMembers` e propriedade CALCULADA: cada acesso filtra a lista inteira de novo. Esta
    // funcao roda uma vez por tarefa do espaco, entao ler tres vezes aqui dentro multiplicava o
    // filtro por 3x o numero de tarefas -- num espaco de centenas de tarefas isso pesa. Uma vez so.
    val pessoasReais = company.activeMembers
    val pessoas = mutableSetOf<CompanyMember>()
    when (task.assignment.kind) {
        AssignmentKind.Person ->
            pessoasReais.firstOrNull { it.id == task.assignment.id }?.let { pessoas += it }
        AssignmentKind.Group ->
            company.groups.firstOrNull { it.id == task.assignment.id }
                ?.memberIds.orEmpty()
                .forEach { id ->
                    pessoasReais.firstOrNull { it.id == id }?.let { pessoas += it }
                }
        AssignmentKind.Sector, AssignmentKind.None -> Unit
    }
    responsaveisDaTarefa(task).forEach { nome ->
        // Aqui o casamento e por NOME, e e justamente onde o convite pendente mais engana: ele tem
        // o mesmo nome da pessoa de verdade e um `sectorId` proprio, entao entraria arrastando um
        // setor para o filtro do calendario.
        pessoasReais.firstOrNull { it.name.equals(nome, ignoreCase = true) }?.let { pessoas += it }
    }
    pessoas.forEach { pessoa -> pessoa.sectorId?.takeIf { it.isNotBlank() }?.let { setores += it } }

    // Setor que nao existe mais na empresa nao pode aparecer no filtro nem casar com ele.
    return setores.filter { id -> company.sectors.any { it.id == id } }.toSet()
}

/**
 * Calendario: grade mensal no topo, agenda continua embaixo.
 *
 * A tela anterior tinha 18 linhas e imprimia a data ISO crua ("2026-08-20") como cabecalho de
 * grupo, com as tarefas numa linha compacta que nao respondia a toque nenhum -- nao dava para
 * abrir, concluir nem reatribuir nada a partir daqui.
 */
@Composable
private fun CalendarScreen(store: PopStore) {
    val tasks = store.visibleTasks
    // Lido a cada recomposicao em vez de guardado num remember: e uma leitura de relogio barata, e
    // um app deixado aberto durante a virada da meia-noite continua chamando de "Hoje" o dia certo.
    val today = todayDate()
    // Mesma razao do `today`: leitura de relogio barata, e a regua do "agora" acompanha.
    //
    // Ela se reposiciona a cada recomposicao, NAO num temporizador. Rolar, tocar ou atualizar a
    // recoloca; deixar a tela parada por uma hora a deixa uma hora atrasada. Um relogio proprio
    // gastaria bateria para mover um tracinho, e a decisao foi nao ter.
    val agora = horaAgora()
    // `selectedCompany` e "a ULTIMA empresa escolhida", nao "estamos numa empresa" -- sem esta
    // guarda o filtro por setor apareceria dentro do Meu Espaco, oferecendo os setores da empresa.
    val company = store.selectedCompany.takeIf { store.state.workspace == WorkspaceKind.Company }

    var setorFiltro by remember { mutableStateOf<String?>(null) }
    var grupoFiltro by remember { mutableStateOf<String?>(null) }
    var pessoaFiltro by remember { mutableStateOf<String?>(null) }
    var soPendentes by remember { mutableStateOf(false) }
    var soEmpresa by remember { mutableStateOf(false) }
    // Trocar de espaco troca a lista de setores. Um id que nao existe mais no espaco novo nao
    // casaria com tarefa nenhuma e a agenda apareceria vazia, sem nada na tela explicando por que.
    LaunchedEffect(company?.id) {
        setorFiltro = null
        grupoFiltro = null
        pessoaFiltro = null
        soPendentes = false
        soEmpresa = false
    }

    var selectedDate by remember { mutableStateOf(today) }
    var visibleYear by remember { mutableIntStateOf(today.year) }
    var visibleMonth by remember { mutableIntStateOf(today.monthNumber) }
    val hourlyView = store.calendarHourlyView
    val hourZoom = store.calendarZoom
    var pastExpanded by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<PopTask?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<PopTask?>(null) }
    var removingId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val moveTargets = rememberMoveTargets(store)

    // Uma tarefa com dueDate vazio ou fora do ISO nao tem lugar num calendario. A tela antiga a
    // agrupava sob um cabecalho em branco; aqui ela fica de fora da agenda, mas o rodape diz
    // quantas sao, para que nao sumam sem aviso.
    // O filtro entra ANTES do `dated`, e isso nao e detalhe de organizacao.
    //
    // A grade do mes acende um ponto nos dias que tem tarefa, e ela le o `tasksByDate`, que sai
    // daqui. Filtrando so a lista de baixo, a grade continuaria acendendo dias que a agenda
    // filtrada nao entrega -- prometendo um dia que o toque nao cumpre. Filtrando na origem, a
    // grade e a agenda contam a mesma historia de graca.
    val meuId = store.state.currentUser?.id.orEmpty()
    val filtradas = remember(tasks, setorFiltro, grupoFiltro, pessoaFiltro, soPendentes, soEmpresa, company, meuId) {
        val grupo = company?.groups?.firstOrNull { it.id == grupoFiltro }
        val pessoa = company?.activeMembers?.firstOrNull { it.id == pessoaFiltro }
        val membrosDoGrupo = company?.activeMembers.orEmpty().filter { membro ->
            grupo != null && membro.id in grupo.memberIds
        }
        tasks.filter { task ->
            val responsaveis = responsaveisDaTarefa(task)
            (!soPendentes || task.aberta) &&
                // Mesma regra do botao "Empresa" do painel (`taskMatchesCompany`): destino empresa
                // E criada por quem esta usando. Dentro de empresa, `None` e o alvo `company`.
                (!soEmpresa ||
                    (task.assignment.kind == AssignmentKind.None &&
                        meuId.isNotBlank() &&
                        task.assignedById == meuId)) &&
                (setorFiltro == null || setorFiltro in setoresDaTarefa(task, company)) &&
                (grupoFiltro == null ||
                    (task.assignment.kind == AssignmentKind.Group &&
                        (task.assignment.id == grupoFiltro || task.assignment.label == grupo?.name)) ||
                    membrosDoGrupo.any { membro ->
                        responsaveis.any { it.equals(membro.name, ignoreCase = true) }
                    }) &&
                (pessoaFiltro == null ||
                    (task.assignment.kind == AssignmentKind.Person &&
                        (task.assignment.id == pessoaFiltro || task.assignment.label == pessoa?.name)) ||
                    responsaveis.any { it.equals(pessoa?.name, ignoreCase = true) })
        }
    }
    // As ocorrencias que o servidor ainda nao materializou, ate o fim do mes que esta na tela.
    //
    // Entram AQUI, junto das reais, e nao so na grade: a grade e a agenda leem a mesma fonte de
    // proposito (ver o comentario acima), e acender um ponto que a agenda nao entrega e justamente
    // o defeito que aquela decisao evita.
    //
    // A chave inclui o mes visivel, entao navegar para frente recalcula e a serie continua
    // aparecendo em vez de acabar na virada do mes.
    val fimDoMesVisivel = remember(visibleYear, visibleMonth) {
        LocalDate(visibleYear, visibleMonth, daysInMonth(visibleYear, visibleMonth))
    }
    val comProjecao = remember(filtradas, today, fimDoMesVisivel) {
        filtradas + projetarOcorrencias(filtradas, today, fimDoMesVisivel)
    }
    val dated = remember(comProjecao) {
        comProjecao.mapNotNull { task -> parseIsoDate(task.dueDate)?.let { date -> date to task } }
    }
    // Conta sobre `filtradas`, e nao `dated.size`. Desde que a projecao entrou, `dated` tem MAIS
    // linhas que `filtradas`, e a subtracao antiga devolvia numero negativo -- o rodape passaria a
    // anunciar "-8 tarefas sem data".
    val undatedCount = filtradas.count { parseIsoDate(it.dueDate) == null }
    val tasksByDate = remember(dated) { dated.groupBy({ it.first }, { it.second }) }

    // Tudo que ficou para tras entra aqui, concluido ou nao. Filtrar so as pendentes deixaria a
    // tarefa atrasada que acabou de ser concluida num vao: fora de "Atrasadas" por estar
    // concluida, e fora da agenda por ser anterior a hoje. Ela sumiria da lista enquanto o ponto
    // dela seguiria aceso na grade, prometendo um dia que a agenda nao entregava.
    val past = remember(dated, today) {
        dated.filter { it.first < today }
            .sortedWith(compareBy({ !it.second.aberta }, { it.first }))
            .map { it.second }
    }
    val overdueCount = past.count { it.aberta }
    val upcoming = remember(tasksByDate, today) {
        tasksByDate.filterKeys { it >= today }.toList().sortedBy { it.first }
    }

    val selectedDayTasks = tasksByDate[selectedDate].orEmpty()
    val rows = remember(selectedDate, selectedDayTasks, today, agora) {
        buildList<CalendarRow> {
            fun addDia(date: LocalDate, dayTasks: List<PopTask>) {
                add(CalendarRow.DayHeader(date))
                val naAgenda = expandirDia(dayTasks)
                val comHora = naAgenda.filter { it.horario != null }
                val semHora = naAgenda.filter { it.horario == null }
                // Os dois rotulos so aparecem quando existem os dois grupos: num dia em que tudo
                // tem horario, "Agenda do dia" sozinho nao separa coisa nenhuma.
                val separar = comHora.isNotEmpty() && semHora.isNotEmpty()
                if (comHora.isNotEmpty()) add(CalendarRow.Section(date, "Agenda do dia"))
                // A regua do agora entra so HOJE, e so onde ha horario para dividir: num dia
                // futuro ela nao significa nada, e num dia sem hora marcada nao ha regua nenhuma.
                var faltaOAgora = date == today && comHora.isNotEmpty()
                // `add` devolve true so na PRIMEIRA vez que ve o id -- e exatamente "esta e a
                // primeira linha desta tarefa neste dia".
                val jaVista = mutableSetOf<String>()
                comHora.forEach { item ->
                    val hora = item.horario ?: ""
                    if (faltaOAgora && hora >= agora) faltaOAgora = false
                    // Ocorrencia projetada nao tem linha no servidor: concluir ou excluir nao teria
                    // onde pegar, e o `toggleTask` sairia calado sem fazer nada. Mesma regra da
                    // linha repetida -- melhor nao oferecer a acao do que oferece-la mentindo.
                    val comAcoes = jaVista.add(item.task.id) && !ehProjecao(item.task)
                    add(CalendarRow.Entry(item.task, item.horario, comAcoes))
                }
                // Tudo de hoje ja passou: a regua vai para o fim, em vez de nao aparecer.
                if (semHora.isNotEmpty()) add(CalendarRow.Section(date,
                    if (separar) "Sem horário definido" else "Tarefas do dia"))
                // String VAZIA, e nao `null`: vazia diz "nesta agenda, sem hora marcada" -- mantem a
                // calha (com um travessao) e portanto o alinhamento com as linhas de cima, e continua
                // suprimindo o rotulo de data, que aqui repetiria o cabecalho do dia. `null` e
                // reservado para linha FORA de agenda, como as de "Atrasadas".
                semHora.forEach { add(CalendarRow.Entry(it.task, "")) }
            }

            // Dia passado tocado na grade: a agenda daquele dia, com tudo o que era dele,
            // concluido ou nao, ANTES de "Atrasadas". Pedido do Enzo (10/11): tocar em ontem so
            // abria "Atrasadas", que mistura todos os dias e esconde o que ja foi feito, e nao
            // dava para ver o que ficou por fazer naquele dia. As chaves nao colidem com as de
            // "Atrasadas": la a linha vai com horario `null` ("sem-hora"), aqui com "" ou a hora.
            addDia(selectedDate, selectedDayTasks)
        }
    }

    fun goToDate(date: LocalDate) {
        selectedDate = date
    }

    fun shiftMonth(step: Int) {
        val moved = LocalDate(visibleYear, visibleMonth, 1).plus(DatePeriod(months = step))
        visibleYear = moved.year
        visibleMonth = moved.monthNumber
        selectedDate = LocalDate(moved.year, moved.monthNumber,
            minOf(selectedDate.dayOfMonth, daysInMonth(moved.year, moved.monthNumber)))
    }

    fun deleteWithAnimation(task: PopTask, action: () -> Unit) {
        pendingDeleteTask = null
        removingId = task.id
        scope.launch {
            delay(230)
            action()
            removingId = null
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "cabecalho") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { shiftMonth(-1) }) {
                        Icon(Icons.Rounded.ChevronLeft, "Mês anterior")
                    }
                    Text(monthTitle(visibleYear, visibleMonth), fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    IconButton(onClick = { shiftMonth(1) }) {
                        Icon(Icons.Rounded.ChevronRight, "Próximo mês")
                    }
                }
                if (company != null) CalendarAdvancedFilterBar(
                    company = company,
                    setorFiltro = setorFiltro, onSetor = { setorFiltro = it },
                    grupoFiltro = grupoFiltro, onGrupo = { grupoFiltro = it },
                    pessoaFiltro = pessoaFiltro, onPessoa = { pessoaFiltro = it },
                    soPendentes = soPendentes, onSoPendentes = { soPendentes = it },
                    soEmpresa = soEmpresa, onSoEmpresa = { soEmpresa = it },
                )
                CalendarMonthGrid(
                    year = visibleYear,
                    month = visibleMonth,
                    today = today,
                    selectedDate = selectedDate,
                    tasksByDate = tasksByDate,
                    // Lambda, e nao ::goToDate: referencia a funcao local nao e garantida em
                    // Kotlin, e aqui so se descobre no CI.
                    onSelect = { goToDate(it) },
                )
                Row(Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to "Padrão", true to "Agenda de horas").forEach { (hours, label) ->
                        val color by animateColorAsState(
                            if (hourlyView == hours) PopBlue.copy(alpha = .14f) else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(180), label = "calendar-mode",
                        )
                        Surface(onClick = { store.setCalendarHourlyView(hours) }, color = color,
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center) {
                                val tint = if (hourlyView == hours) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                Icon(if (hours) Icons.Rounded.AccessTime else Icons.Rounded.CalendarMonth,
                                    null, tint = tint, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint)
                            }
                        }
                    }
                }
            }
        }

        if (hourlyView) {
            item(key = "agenda-de-horas") {
                val entries = expandirDia(tasksByDate[selectedDate].orEmpty()).map { row ->
                    HourlyAppointment(row.task, row.horario, ehProjecao(row.task))
                }
                CalendarSelectedDayTitle(selectedDate, today, selectedDayTasks.size)
                CalendarHourlyAgenda(selectedDate, entries, hourZoom, onZoom = { store.setCalendarZoom(it) },
                    onOpen = { selectedTask = it })
            }
        } else {
        if (rows.isEmpty()) {
            item(key = "vazio") {
                // Com filtro ligado, "Nenhum prazo" seria falso: as tarefas existem e estao
                // escondidas por uma escolha da propria pessoa. Dizer qual escolha e o que
                // devolve o caminho de volta.
                if (setorFiltro != null || grupoFiltro != null || pessoaFiltro != null || soPendentes || soEmpresa) {
                    EmptyState("Nada com este filtro", "Troque ou limpe os filtros do calendário.")
                } else {
                    EmptyState("Nenhum prazo", "As tarefas com data aparecerão aqui.")
                }
            }
        }

        items(rows, key = ::calendarRowKey) { row ->
            when (row) {
                is CalendarRow.PastHeader -> {
                    // So vira alarme quando ha o que cobrar. Um punhado de tarefas antigas ja
                    // concluidas nao merece a mesma tarja vermelha de um prazo estourado.
                    val hasOverdue = row.overdueCount > 0
                    val tint = if (hasOverdue) PopRed else MaterialTheme.colorScheme.onSurfaceVariant
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { pastExpanded = !pastExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = if (hasOverdue) {
                            PopRed.copy(alpha = .12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f)
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(start = 14.dp, top = 11.dp, end = 8.dp, bottom = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (hasOverdue) "Atrasadas" else "Antes de hoje",
                                fontWeight = FontWeight.Bold,
                                color = tint,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                // "3 de 8" quando parte ja foi concluida: o numero sozinho nao
                                // bateria com o tanto de linha que a secao abre.
                                when {
                                    !hasOverdue -> "${row.total}"
                                    row.total == row.overdueCount -> "${row.overdueCount}"
                                    else -> "${row.overdueCount} de ${row.total}"
                                },
                                color = tint,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Icon(
                                if (pastExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                if (pastExpanded) "Recolher" else "Expandir",
                                tint = tint,
                            )
                        }
                    }
                }

                is CalendarRow.DayHeader -> Column {
                    CalendarSelectedDayTitle(row.date, today, selectedDayTasks.size)
                    if (selectedDayTasks.isEmpty()) {
                        Text("Nenhuma tarefa para este dia.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp, modifier = Modifier.padding(vertical = 18.dp))
                    }
                }

                is CalendarRow.Section -> Text(
                    row.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                is CalendarRow.Now -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.hora,
                        color = PopRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(40.dp),
                    )
                    Box(Modifier.weight(1f).height(2.dp).background(PopRed.copy(alpha = .5f)))
                }

                is CalendarRow.Entry -> AnimatedVisibility(
                    visible = removingId != row.task.id,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
                ) {
                    CalendarAndroidTaskRow(
                        task = row.task, horario = row.horario.orEmpty(),
                        showToggle = row.comAcoes && !ehProjecao(row.task),
                        onOpen = { selectedTask = row.task },
                        onToggle = { store.toggleTask(row.task.id) },
                    )
                }
            }
        }

        if (undatedCount > 0) {
            item(key = "sem-data") {
                Text(
                    if (undatedCount == 1) {
                        "1 tarefa sem data não aparece aqui."
                    } else {
                        "$undatedCount tarefas sem data não aparecem aqui."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        }
    }

    selectedTask?.let { task ->
        TaskDetailsDialog(
            task = task,
            store = store,
            onTaskChanged = { selectedTask = it },
            onDismiss = { selectedTask = null },
        )
    }

    pendingDeleteTask?.let { task ->
        TaskDeleteDialog(
            task = task,
            onDismiss = { pendingDeleteTask = null },
            onDelete = { deleteWithAnimation(task) { store.deleteTask(task.id) } },
            onDeleteSeries = { deleteWithAnimation(task) { store.deleteTaskSeries(task.id) } },
        )
    }
}

/**
 * Filtros da agenda: por setor, e "só pendentes".
 *
 * NAO ha checagem de administrador aqui, e a ausencia e deliberada. Quem nao e administrador ja
 * recebe do servidor so o que pode ver, entao o filtro dele teria uma opcao so -- e a condicao de
 * exibicao de quem chama (ha empresa, e ha setor cadastrado) resolve esse caso sozinha, sem
 * inventar uma regra de permissao no aplicativo que possa divergir da do servidor. O painel web
 * chegou a mesma decisao.
 */
@Composable
private fun CalendarAndroidTaskRow(
    task: PopTask,
    horario: String,
    showToggle: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().clickable(enabled = !ehProjecao(task), onClick = onOpen)
        .padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        if (horario.isNotBlank()) {
            Text(horario, color = if (task.completed) muted else MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(52.dp))
            Box(Modifier.width(2.dp).height(38.dp).background(priorityColor(task.priority)))
            Spacer(Modifier.width(10.dp))
        }
        Box(Modifier.size(38.dp).clip(CircleShape).clickable(
            enabled = showToggle && task.canComplete && !task.canceled &&
                (!task.awaitingReview || task.isReviewer), onClick = onToggle),
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(22.dp)
                .border(2.dp, if (task.completed) PopBlue else muted, CircleShape)
                .background(if (task.completed) PopBlue else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center) {
                if (task.completed) Icon(Icons.Rounded.Check, "Reabrir", tint = Color.White,
                    modifier = Modifier.size(15.dp))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (task.recurrence != RecurrenceKind.None) {
                    Icon(Icons.Rounded.Repeat, "Recorrente", tint = muted, modifier = Modifier.size(13.dp))
                }
                if (task.description.isNotBlank()) {
                    Icon(Icons.Rounded.Description, "Possui anotação", tint = muted,
                        modifier = Modifier.size(13.dp))
                }
                if (task.attachmentName.isNotBlank() || task.panelAttachments.isNotEmpty()) {
                    Icon(Icons.Rounded.AttachFile, "Possui anexo", tint = muted,
                        modifier = Modifier.size(13.dp))
                }
                Text(rotuloDePrazo(task), color = muted, fontSize = 11.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (task.awaitingReview) Text(" · Aguardando revisão", color = PopPurple,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                else if (task.completed) Text(" · Concluída", color = PopBlue,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        if (task.priority == Priority.Urgent) {
            Surface(color = priorityColor(task.priority), contentColor = Color.White,
                shape = CircleShape) {
                Text("URGENTE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
        } else {
            Text(task.priority.label, color = priorityColor(task.priority), fontSize = 10.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp))
        }
    }
}

@Composable
private fun CalendarSelectedDayTitle(date: LocalDate, today: LocalDate, taskCount: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (date == today) "Tarefas de hoje" else dayHeaderLabel(date, today),
            fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Text(if (taskCount == 1) "1 tarefa" else "$taskCount tarefas",
            color = PopBlue, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun CalendarFilterBar(
    sectors: List<CompanySector>,
    setorFiltro: String?,
    onSetor: (String?) -> Unit,
    soPendentes: Boolean,
    onSoPendentes: (Boolean) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    val nomeAtual = sectors.firstOrNull { it.id == setorFiltro }?.name ?: "Todos os setores"
    val ativo = setorFiltro != null
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { aberto = true },
                shape = RoundedCornerShape(12.dp),
                color = if (ativo) {
                    PopBlue.copy(alpha = .14f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f)
                },
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, top = 9.dp, end = 6.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Apartment,
                        null,
                        tint = if (ativo) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        nomeAtual,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        color = if (ativo) PopBlue else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Rounded.ExpandMore,
                        "Escolher setor",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
                DropdownMenuItem(
                    text = { Text("Todos os setores") },
                    trailingIcon = {
                        if (setorFiltro == null) Icon(Icons.Rounded.Check, null, tint = PopBlue)
                    },
                    onClick = {
                        onSetor(null)
                        aberto = false
                    },
                )
                sectors.forEach { setor ->
                    DropdownMenuItem(
                        text = { Text(setor.name) },
                        leadingIcon = { Icon(Icons.Rounded.Apartment, null) },
                        trailingIcon = {
                            if (setor.id == setorFiltro) Icon(Icons.Rounded.Check, null, tint = PopBlue)
                        },
                        onClick = {
                            onSetor(setor.id)
                            aberto = false
                        },
                    )
                }
            }
        }
        Surface(
            modifier = Modifier.clickable { onSoPendentes(!soPendentes) },
            shape = RoundedCornerShape(12.dp),
            color = if (soPendentes) {
                PopBlue.copy(alpha = .14f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f)
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (soPendentes) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    null,
                    tint = if (soPendentes) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Só pendentes",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (soPendentes) PopBlue else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarAdvancedFilterBar(
    company: CompanyWorkspace,
    setorFiltro: String?,
    onSetor: (String?) -> Unit,
    grupoFiltro: String?,
    onGrupo: (String?) -> Unit,
    pessoaFiltro: String?,
    onPessoa: (String?) -> Unit,
    soPendentes: Boolean,
    onSoPendentes: (Boolean) -> Unit,
    soEmpresa: Boolean,
    onSoEmpresa: (Boolean) -> Unit,
) {
    var painelAberto by remember { mutableStateOf(false) }
    val setores = company.sectors.sortedBy { it.name.lowercase() }
    val grupos = company.groups.sortedBy { it.name.lowercase() }
    val pessoas = company.activeMembers.sortedBy { it.name.lowercase() }
    val quantidadeAtiva = listOfNotNull(setorFiltro, grupoFiltro, pessoaFiltro).size +
        (if (soPendentes) 1 else 0) +
        (if (soEmpresa) 1 else 0)

    Box(Modifier.size(40.dp)) {
        IconButton(onClick = { painelAberto = true }) {
            Icon(
                Icons.Rounded.FilterAlt,
                "Filtrar calendário",
                tint = if (quantidadeAtiva > 0) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        if (quantidadeAtiva > 0) {
            Box(Modifier.align(Alignment.TopEnd).size(8.dp).background(PopBlue, CircleShape))
        }
    }

    if (painelAberto) {
        AlertDialog(
            onDismissRequest = { painelAberto = false },
            title = { Text("Filtrar calendário", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "Combine as opções para encontrar as tarefas certas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onSoEmpresa(!soEmpresa) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (soEmpresa) PopBlue.copy(alpha = .14f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Business,
                                null,
                                tint = if (soEmpresa) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Text("Empresa", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Suas tarefas para toda a empresa",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    if (setores.isNotEmpty()) {
                        CalendarFilterChoice(
                            "Setor", Icons.Rounded.Apartment, "Todos os setores",
                            setores.map { it.id to it.name }, setorFiltro, onSetor,
                        )
                    }
                    if (grupos.isNotEmpty()) {
                        CalendarFilterChoice(
                            "Grupo", Icons.Rounded.Groups, "Todos os grupos",
                            grupos.map { it.id to it.name }, grupoFiltro, onGrupo,
                        )
                    }
                    if (pessoas.isNotEmpty()) {
                        CalendarFilterChoice(
                            "Pessoa responsável", Icons.Rounded.Person, "Todas as pessoas",
                            pessoas.map { it.id to it.name }, pessoaFiltro, onPessoa,
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onSoPendentes(!soPendentes) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (soPendentes) PopBlue.copy(alpha = .14f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (soPendentes) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                null,
                                tint = if (soPendentes) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Mostrar somente pendentes", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { painelAberto = false }) { Text("Ver tarefas") }
            },
            dismissButton = {
                TextButton(
                    enabled = quantidadeAtiva > 0,
                    onClick = {
                        onSetor(null)
                        onGrupo(null)
                        onPessoa(null)
                        onSoPendentes(false)
                        onSoEmpresa(false)
                    },
                ) { Text("Limpar") }
            },
        )
    }
}

@Composable
private fun CalendarFilterChoice(
    label: String,
    icon: ImageVector,
    allLabel: String,
    options: List<Pair<String, String>>,
    selected: String?,
    onSelected: (String?) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    val nomeAtual = options.firstOrNull { it.first == selected }?.second ?: allLabel
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Box {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { aberto = true },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, null, tint = PopBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    Text(nomeAtual, modifier = Modifier.weight(1f), maxLines = 1)
                    Icon(Icons.Rounded.ExpandMore, "Escolher $label")
                }
            }
            DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
                DropdownMenuItem(
                    text = { Text(allLabel) },
                    trailingIcon = { if (selected == null) Icon(Icons.Rounded.Check, null, tint = PopBlue) },
                    onClick = {
                        onSelected(null)
                        aberto = false
                    },
                )
                options.forEach { (id, nome) ->
                    DropdownMenuItem(
                        text = { Text(nome) },
                        trailingIcon = { if (selected == id) Icon(Icons.Rounded.Check, null, tint = PopBlue) },
                        onClick = {
                            onSelected(id)
                            aberto = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarMonthGrid(
    year: Int,
    month: Int,
    today: LocalDate,
    selectedDate: LocalDate,
    tasksByDate: Map<LocalDate, List<PopTask>>,
    onSelect: (LocalDate) -> Unit,
) {
    val cells = remember(year, month) {
        val offset = isoDayNumber(LocalDate(year, month, 1)) - 1
        val head = List<Int?>(offset) { null } + (1..daysInMonth(year, month)).toList()
        head + List<Int?>(42 - head.size) { null }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            .padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            weekdayLabels.forEach { label ->
                Text(
                    label.replaceFirstChar { it.uppercase() },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).height(ALTURA_CELULA_DIA), contentAlignment = Alignment.Center) {
                        if (day == null) {
                            Spacer(Modifier.height(ALTURA_CELULA_DIA))
                        } else {
                            val date = LocalDate(year, month, day)
                            CalendarDayCell(
                                day = day,
                                isToday = date == today,
                                isSelected = date == selectedDate,
                                dayTasks = tasksByDate[date].orEmpty(),
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            listOf(Priority.Urgent, Priority.High, Priority.Medium, Priority.Low).forEach { priority ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(priorityColor(priority)))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        priority.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isToday: Boolean,
    isSelected: Boolean,
    dayTasks: List<PopTask>,
    onClick: () -> Unit,
) {
    val markers = (dayTasks.filter { it.aberta }.take(20) +
        dayTasks.filterNot { it.aberta }.take(20)).take(20)
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (markers.isNotEmpty()) {
                val angleStep = 18f
                val startAngle = 90f - angleStep * markers.lastIndex / 2f
                val radius = size.minDimension / 2f - 2.4.dp.toPx()
                markers.forEachIndexed { index, task ->
                    val angle = (startAngle + angleStep * index) * kotlin.math.PI / 180.0
                    drawCircle(
                        color = when {
                            task.completed -> PopBlue
                            task.awaitingReview -> PopPurple
                            else -> priorityColor(task.priority)
                        },
                        radius = 2.dp.toPx(),
                        center = Offset(
                            center.x + cos(angle).toFloat() * radius,
                            center.y + sin(angle).toFloat() * radius,
                        ),
                    )
                }
            }
        }
        Box(Modifier.size(29.dp), contentAlignment = Alignment.Center) {
            Text(
                day.toString(),
                fontSize = 12.sp,
                color = if (isToday || isSelected) PopBlue else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

private val ALTURA_CELULA_DIA = 42.dp

@Composable
private fun MoreScreen(store: PopStore, onPage: (MorePage) -> Unit) {
    var showSyncReview by remember { mutableStateOf(false) }
    if (showSyncReview) {
        val entries = store.syncReviewTasks()
        AlertDialog(onDismissRequest = { showSyncReview = false }, title = { Text("Sincronização") },
            text = {
                Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(if (entries.isEmpty()) "Nenhuma alteração pendente neste espaço." else "Revise as diferenças antes de escolher uma versão.")
                    entries.forEach { local ->
                        val remote = store.remoteReviewTask(local)
                        Text("No aparelho: ${local.title}\n${local.description}\n${local.dueDate} ${local.dueTime}")
                        Text(remote?.let { "Servidor: ${it.title}\n${it.description}\n${it.dueDate} ${it.dueTime}" } ?: "Servidor: tarefa ausente ou rascunho local.")
                        Row {
                            TextButton(onClick = { store.resolveSyncTask(local, true) }) { Text("Usar do aparelho") }
                            TextButton(onClick = { store.resolveSyncTask(local, false) }) { Text(if (remote == null) "Descartar cópia" else "Usar do servidor") }
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { showSyncReview = false }) { Text("Fechar") } })
    }
    val company = store.selectedCompany
    val inCompany = store.state.workspace == WorkspaceKind.Company && company != null
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Nao ha titulo "Mais" aqui de proposito. Ele nomeava a ABA, nao o conteudo -- e a aba ja
        // se nomeia na barra de baixo, dois centimetros abaixo. Somado ao cabecalho de espaco que
        // fica logo acima, a tela abria com tres titulos empilhados, dois deles dizendo "Meu
        // espaco". O cartao de conta assume o topo: e identidade, e nao se repete em lugar nenhum.
        item { AccountCard(store) }
        // Empresa antes de Aplicativo: quem abre esta aba vem atras de equipe, setor ou grupo.
        // Configuracoes e o destino raro, e destino raro vai para o fim da lista.
        if (
            inCompany &&
            (store.permissions.canViewEmployees ||
                store.permissions.canViewDepartments ||
                store.permissions.canViewGroups ||
                store.permissions.canViewReports ||
                store.permissions.canManagePermissions)
        ) {
            item { SectionTitle("Empresa") }
            if (store.permissions.canViewEmployees) {
                item {
                    MoreItem(
                        Icons.Rounded.Person,
                        "Equipe",
                        "${company!!.activeMembers.size} pessoas cadastradas",
                    ) { onPage(MorePage.Team) }
                }
            }
            if (store.permissions.canViewDepartments) {
                item {
                    MoreItem(
                        Icons.Rounded.Apartment,
                        "Setores",
                        "${company!!.sectors.size} setores",
                    ) { onPage(MorePage.Sectors) }
                }
            }
            if (store.permissions.canViewGroups) {
                item {
                    MoreItem(
                        Icons.Rounded.Groups,
                        "Grupos",
                        "${company!!.groups.size} grupos",
                    ) { onPage(MorePage.Groups) }
                }
            }
            if (store.permissions.canViewReports) {
                item {
                    MoreItem(
                        Icons.Rounded.TaskAlt,
                        "Relatórios",
                        "Indicadores e situação das tarefas",
                    ) { onPage(MorePage.Reports) }
                }
            }
            if (store.permissions.canManagePermissions) {
                item {
                    MoreItem(Icons.Rounded.Settings, "Permissões", "Grupos e acesso da equipe") {
                        onPage(MorePage.Permissions)
                    }
                }
            }
        }
        item { SectionTitle("Aplicativo") }
        if (store.state.apiToken != null) item { MoreItem(Icons.Rounded.Sync, "Sincronização", "Revisar alterações pendentes") { showSyncReview = true } }
        item { MoreItem(Icons.Rounded.Settings, "Configurações", "Tema, conta e suporte") { onPage(MorePage.Settings) } }
    }
}

private enum class ReportTab { Sectors, Groups, People }

private data class ReportTarget(
    val id: String,
    val name: String,
    val tasks: List<PopTask>,
)

@Composable
private fun ReportsScreen(store: PopStore) {
    val company = store.selectedCompany ?: return
    val today = todayDate()
    val reportTasks = store.visibleTasks.filterNot { task ->
        !task.completed && task.recurrenceOccurrence > 1 &&
            parseIsoDate(task.dueDate)?.let { daysBetween(today, it) > 0 } == true
    }
    val sectorStats = company.sectors.map { sector ->
        ReportTarget(sector.id, sector.name, reportTasks.filter { sector.id in setoresDaTarefa(it, company) })
    }.sortedByDescending { it.tasks.size }
    val groupStats = company.groups.map { group ->
        ReportTarget(group.id, group.name, reportTasks.filter {
            it.assignment.kind == AssignmentKind.Group &&
                (it.assignment.id == group.id || it.assignment.label == group.name)
        })
    }.sortedByDescending { it.tasks.size }
    val peopleStats = company.activeMembers.map { member ->
        ReportTarget(member.id, member.name, reportTasks.filter { task ->
            responsaveisDaTarefa(task).any { it.equals(member.name, ignoreCase = true) }
        })
    }.sortedByDescending { it.tasks.size }
    var tab by remember { mutableStateOf(ReportTab.Sectors) }
    var selectedFilter by remember { mutableStateOf<String?>(null) }
    var selectedTargetKey by remember { mutableStateOf<Pair<ReportTab, String>?>(null) }
    var reportQuery by remember { mutableStateOf("") }
    var openedTask by remember { mutableStateOf<PopTask?>(null) }
    val selectedTarget = selectedTargetKey?.let { (kind, id) ->
        val targets = when (kind) {
            ReportTab.Sectors -> sectorStats
            ReportTab.Groups -> groupStats
            ReportTab.People -> peopleStats
        }
        targets.firstOrNull { it.id == id }
    }

    fun openList(filter: String, target: ReportTarget? = null) {
        selectedFilter = filter
        selectedTargetKey = target?.let { tab to it.id }
        reportQuery = ""
    }

    if (selectedFilter != null) {
        val source = selectedTarget?.tasks ?: reportTasks
        val filtered = source.filter { task ->
            when (selectedFilter) {
                "Concluídas" -> task.completed
                "Pendentes" -> task.aberta
                "Atrasadas" -> task.aberta && parseIsoDate(task.dueDate)?.let { daysBetween(it, today) > 0 } == true
                "Hoje" -> task.aberta && parseIsoDate(task.dueDate) == today
                else -> true
            }
        }.filter { task ->
            reportQuery.isBlank() || task.title.contains(reportQuery, ignoreCase = true) ||
                task.description.contains(reportQuery, ignoreCase = true)
        }.sortedWith(compareBy<PopTask> { it.completed }.thenBy { it.dueDate })
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedFilter = null; selectedTargetKey = null }) {
                        Icon(Icons.Rounded.ArrowBack, "Voltar")
                    }
                    Column {
                        Text(selectedTarget?.name ?: selectedFilter.orEmpty(), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("${filtered.size} tarefas", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
            item {
                OutlinedTextField(
                    reportQuery, { reportQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = if (reportQuery.isNotEmpty()) ({
                        IconButton(onClick = { reportQuery = "" }) { Icon(Icons.Rounded.Close, "Limpar busca") }
                    }) else null,
                    placeholder = { Text("Buscar tarefa...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Todas", "Concluídas", "Pendentes", "Atrasadas", "Hoje")) { filter ->
                        FilterChip(selected = selectedFilter == filter, onClick = { selectedFilter = filter },
                            label = { Text(filter) })
                    }
                }
            }
            if (filtered.isEmpty()) item { EmptyState("Nenhuma tarefa", "Não há tarefas neste recorte.") }
            items(filtered, key = { it.id }) { task ->
                AndroidStyleTaskCard(task, false, onOpen = { openedTask = task }, onToggle = { store.toggleTask(task.id) })
            }
        }
    } else {
        val completed = reportTasks.count { it.completed }
        val pending = reportTasks.count { it.aberta }
        val overdue = reportTasks.count { it.aberta && parseIsoDate(it.dueDate)?.let { due -> daysBetween(due, today) > 0 } == true }
        val todayCount = reportTasks.count { it.aberta && parseIsoDate(it.dueDate) == today }
        val withResponsible = reportTasks.count { responsaveisDaTarefa(it).isNotEmpty() }
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("${company.name} · visão da equipe", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            item { Text("Geral", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetric("Total", reportTasks.size, PopBlue, Modifier.weight(1f)) { openList("Todas") }
                    ReportMetric("Concluídas", completed, PopGreen, Modifier.weight(1f)) { openList("Concluídas") }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetric("Pendentes", pending, PopOrange, Modifier.weight(1f)) { openList("Pendentes") }
                    ReportMetric("Atrasadas", overdue, PopRed, Modifier.weight(1f)) { openList("Atrasadas") }
                }
            }
            item {
                Surface(onClick = { openList("Hoje") }, color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Para hoje", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Text("$todayCount tarefas", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Conclusão", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text("${if (reportTasks.isEmpty()) 0 else completed * 100 / reportTasks.size}%",
                                color = PopGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }
            }
            item { Text("Detalhamento", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tab == ReportTab.Sectors, onClick = { tab = ReportTab.Sectors },
                        label = { Text("Setores ${sectorStats.size}") })
                    FilterChip(selected = tab == ReportTab.Groups, onClick = { tab = ReportTab.Groups },
                        label = { Text("Grupos ${groupStats.size}") })
                    FilterChip(selected = tab == ReportTab.People, onClick = { tab = ReportTab.People },
                        label = { Text("Pessoas ${peopleStats.size}") })
                }
            }
            val targets = when (tab) {
                ReportTab.Sectors -> sectorStats
                ReportTab.Groups -> groupStats
                ReportTab.People -> peopleStats
            }
            if (targets.isEmpty()) item { EmptyState("Nenhum cadastro", "Cadastre pessoas, setores ou grupos para detalhar.") }
            items(targets, key = { it.id }) { target ->
                Surface(onClick = { openList("Todas", target) }, color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(target.name, fontWeight = FontWeight.Bold)
                        Text("${target.tasks.size} tarefas · ${target.tasks.count { it.completed }} concluídas · " +
                            "${target.tasks.count { it.aberta }} pendentes",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        if (tab == ReportTab.People) {
                            Row(Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                ReportPersonStat("Concluídas", target.tasks.count { it.completed }, PopGreen)
                                ReportPersonStat("Pendentes", target.tasks.count { it.aberta }, PopOrange)
                                ReportPersonStat("Atrasadas", target.tasks.count {
                                    it.aberta && parseIsoDate(it.dueDate)?.let { due -> daysBetween(due, today) > 0 } == true
                                }, PopRed)
                                ReportPersonStat("Hoje", target.tasks.count {
                                    it.aberta && parseIsoDate(it.dueDate) == today
                                }, PopBlue)
                            }
                        }
                    }
                }
            }
            item { Text("Responsabilidade", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetric("Com responsável", withResponsible, PopGreen, Modifier.weight(1f))
                    ReportMetric("Sem responsável", reportTasks.size - withResponsible, PopOrange, Modifier.weight(1f))
                }
            }
        }
    }
    openedTask?.let { task ->
        TaskDetailsDialog(task, store, onTaskChanged = { openedTask = it }, onDismiss = { openedTask = null })
    }
}

@Composable
private fun ReportPersonStat(label: String, value: Int, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
    }
}

@Composable
private fun ReportMetric(label: String, value: Int, tint: Color, modifier: Modifier, onClick: (() -> Unit)? = null) {
    Surface(onClick = onClick ?: {}, enabled = onClick != null, color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp), modifier = modifier.height(116.dp)) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            Text(value.toString(), color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 29.sp)
        }
    }
}

private val permissionCatalog = listOf(
    "Tarefas" to listOf(
        "tasks.create" to "Cadastrar atividades",
        "tasks.edit" to "Editar tarefas",
        "tasks.changeStatus" to "Alterar status",
        "tasks.complete" to "Concluir tarefas",
        "tasks.completeAnytime" to "Concluir antes da data (somente administrador)",
        "tasks.reopen" to "Reabrir tarefas",
        "tasks.delete" to "Excluir tarefas",
        "tasks.comment" to "Comentar",
        "tasks.attach" to "Anexar arquivos",
        "tasks.checklist" to "Gerenciar checklist",
        "tasks.move" to "Reorganizar tarefas",
        "tasks.assign" to "Alterar destino e responsável",
        "tasks.recurrence" to "Gerenciar recorrência",
        "tasks.viewAll" to "Ver todas as tarefas",
    ),
    "Visualização de páginas" to listOf(
        "pages.calendar" to "Ver Calendário",
        "pages.groups" to "Ver Grupos",
        "pages.departments" to "Ver Setores",
        "pages.reports" to "Ver Relatórios",
        "pages.employees" to "Ver Funcionários",
        "pages.company" to "Ver Empresas",
    ),
    "Gestão" to listOf(
        "manage.departments" to "Criar e editar setores",
        "manage.groups" to "Criar grupos",
        "manage.groups.edit" to "Editar grupos",
        "manage.groups.delete" to "Excluir grupos",
        "manage.employees" to "Cadastrar funcionários",
        "manage.employees.edit" to "Editar funcionários",
        "manage.employees.delete" to "Excluir funcionários",
        "manage.company" to "Editar empresa",
        "manage.permissions" to "Gerenciar permissões",
        "manage.invitations" to "Gerenciar convites",
    ),
)

@Composable
private fun PermissionsScreen(store: PopStore) {
    val company = store.selectedCompany ?: return
    var editing by remember { mutableStateOf<CompanyPermissionGroup?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CompanyPermissionGroup?>(null) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("${company.permissionGroups.size} grupos de permissão",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            if (company.permissionGroups.isEmpty()) item {
                EmptyState("Nenhum grupo", "Crie um grupo para organizar o acesso da equipe.")
            }
            items(company.permissionGroups, key = { it.id }) { group ->
                val members = company.activeMembers.filter { it.permissionGroupId == group.id }
                Surface(onClick = { editing = group; editorOpen = true }, color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(group.name, fontWeight = FontWeight.Bold)
                            Text("${members.size} pessoas · ${group.permissions.size} permissões",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            if (group.description.isNotBlank()) Text(group.description,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, "Editar grupo", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = null; editorOpen = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) { Icon(Icons.Rounded.Add, "Novo grupo de permissão") }
    }
    if (editorOpen) {
        PermissionGroupEditor(store, company, editing, onDismiss = { editorOpen = false },
            onDelete = { group -> editorOpen = false; pendingDelete = group })
    }
    pendingDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Excluir ${group.name}?") },
            text = { Text("As pessoas vinculadas a este grupo ficarão sem grupo de permissão.") },
            confirmButton = { TextButton(onClick = { store.deletePermissionGroup(group.id); pendingDelete = null }) {
                Text("Excluir", color = MaterialTheme.colorScheme.error)
            } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun PermissionGroupEditor(
    store: PopStore,
    company: CompanyWorkspace,
    group: CompanyPermissionGroup?,
    onDismiss: () -> Unit,
    onDelete: (CompanyPermissionGroup) -> Unit,
) {
    var name by remember(group?.id) { mutableStateOf(group?.name.orEmpty()) }
    var description by remember(group?.id) { mutableStateOf(group?.description.orEmpty()) }
    var selectedPermissions by remember(group?.id) { mutableStateOf(group?.permissions.orEmpty().toSet()) }
    var selectedMembers by remember(group?.id) {
        mutableStateOf(company.activeMembers.filter { it.permissionGroupId == group?.id && group != null }.map { it.id }.toSet())
    }
    val isSystem = group?.isSystem == true
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.ArrowBack, "Voltar") }
                    Text(if (group == null) "Criar grupo de permissão" else "Editar grupo de permissão",
                        fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    TextButton(enabled = name.trim().length >= 2, onClick = {
                        store.savePermissionGroup(group?.id, name, description,
                            selectedPermissions.toList(), selectedMembers.toList())
                        onDismiss()
                    }) { Text("Salvar") }
                }
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { OutlinedTextField(name, { name = it.take(80) }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(description, { description = it.take(200) },
                        label = { Text("Descrição") }, modifier = Modifier.fillMaxWidth()) }
                    if (isSystem) item { Text("Grupo do sistema · permissões fixas",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp) }
                    permissionCatalog.forEach { (category, items) ->
                        item { Text(category, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 12.dp)) }
                        items(items) { (key, label) ->
                            val enabled = !isSystem && key != "tasks.completeAnytime"
                            Row(Modifier.fillMaxWidth().clickable(enabled = enabled) {
                                selectedPermissions = if (key in selectedPermissions) selectedPermissions - key else selectedPermissions + key
                            }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = key in selectedPermissions, enabled = enabled,
                                    onCheckedChange = { checked ->
                                        selectedPermissions = if (checked) selectedPermissions + key else selectedPermissions - key
                                    })
                                Text(label, fontSize = 12.sp)
                            }
                        }
                    }
                    item { Text("Pessoas neste grupo (${selectedMembers.size})", fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 12.dp)) }
                    items(company.activeMembers, key = { it.id }) { member ->
                        Row(Modifier.fillMaxWidth().clickable {
                            selectedMembers = if (member.id in selectedMembers) selectedMembers - member.id else selectedMembers + member.id
                        }, verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = member.id in selectedMembers, onCheckedChange = { checked ->
                                selectedMembers = if (checked) selectedMembers + member.id else selectedMembers - member.id
                            })
                            Column {
                                Text(member.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(member.email, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (group != null && !isSystem) item {
                        TextButton(onClick = { onDelete(group) }) {
                            Text("Excluir grupo", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cartao de conta: quem esta logado, e quanto ha em aberto no espaco atual.
 *
 * Substitui um cartao que repetia o nome do espaco que ja estava no cabecalho da tela. Nao e
 * clicavel e nao leva chevron -- nao existe tela de perfil para abrir, e um chevron que nao abre
 * nada e uma promessa quebrada.
 */
@Composable
private fun AccountCard(store: PopStore) {
    val user = store.state.currentUser
    val photoUrl = user?.avatarUrl.orEmpty()
    val profileImage by produceState<ImageBitmap?>(null, photoUrl) {
        value = if (photoUrl.isBlank()) null else
            runCatching { store.loadProfileImage(photoUrl)?.decodeToImageBitmap() }.getOrNull()
    }
    val name = user?.name?.trim().orEmpty().ifBlank { "Visitante" }
    val tasks = store.visibleTasks
    // Sem `remember`, pelo mesmo motivo do DashboardScreen: congelado, o cartao de conta seguiria
    // contando pelo dia anterior depois da meia-noite.
    val today = todayDate()
    val pending = tasks.count { it.aberta }
    val done = tasks.count { it.completed }
    val late = remember(tasks, today) {
        tasks.count { task ->
            val offset = parseIsoDate(task.dueDate)?.let { daysBetween(today, it) } ?: 0L
            task.aberta && offset < 0L
        }
    }
    PopCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(PopBrandGradient),
                contentAlignment = Alignment.Center,
            ) {
                if (profileImage != null) Image(profileImage!!, "Foto de perfil",
                    Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Text(initialsOf(name), color = Color.White, fontSize = 18.sp,
                    fontWeight = FontWeight.Bold)
            }
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text(
                    name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    // Sem conta, o e-mail nao existe. Dizer o que a sessao E vale mais do que
                    // deixar a linha vazia ou inventar um espaco reservado.
                    user?.email ?: "Sessão local, sem conta",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(
            Modifier.padding(vertical = 14.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Row(Modifier.fillMaxWidth()) {
            // Nao repete o herói do Início: la o numero e de HOJE, aqui e o total em aberto no
            // espaco. Sao respostas diferentes para perguntas diferentes.
            AccountStat("$pending", "em aberto", Modifier.weight(1f))
            // O terceiro numero era o total, ou seja, a soma dos outros dois -- o mesmo defeito que
            // custou os tres cartoes de metrica do Inicio. "Atrasadas" nao sai de conta nenhuma.
            AccountStat("$late", if (late == 1) "atrasada" else "atrasadas", Modifier.weight(1f), if (late > 0) PopRed else null)
            AccountStat("$done", if (done == 1) "concluída" else "concluídas", Modifier.weight(1f))
        }
    }
}

@Composable
private fun AccountStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
) {
    Column(modifier) {
        Text(
            value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Iniciais do primeiro e do ultimo nome; um so nome devolve uma letra, e vazio devolve "?". */
private fun initialsOf(name: String): String {
    val parts = name.trim().split(' ').filter { it.isNotBlank() }
    return when (parts.size) {
        0 -> "?"
        1 -> parts[0].take(1).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

@Composable
private fun MoreItem(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    PopCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.padding(horizontal = 12.dp).weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TeamScreen(store: PopStore) {
    val company = store.selectedCompany
    var showEditor by remember { mutableStateOf(false) }
    // Convidar alguem exige um setor: addMember() usa o primeiro setor da empresa como destino.
    val hasSector = company?.sectors?.isNotEmpty() == true
    val canAdd = store.permissions.canManageEmployees && hasSector
    // So gente de verdade. Os convites pendentes chegam nesta mesma lista e tem o MESMO nome das
    // pessoas que ja aceitaram, entao sem o filtro a Equipe mostra cada pessoa duas vezes.
    val members = company?.activeMembers.orEmpty()
    // Convites pendentes, em secao propria e so para quem pode cancela-los: mostrar a quem nao pode
    // seria oferecer uma linha que nao leva a nada. Ficam fora do contador de pessoas.
    val convites = if (store.permissions.canManageEmployees) {
        company?.members.orEmpty().filter { it.pending }.sortedBy { it.name.lowercase() }
    } else {
        emptyList()
    }
    var conviteSelecionado by remember { mutableStateOf<CompanyMember?>(null) }
    var cancelando by remember { mutableStateOf<CompanyMember?>(null) }
    var editando by remember { mutableStateOf<CompanyMember?>(null) }
    // Quem pode ter setor e funcao trocados: o servidor recusa o dono e a propria conta, e sem a
    // lista de grupos a troca apagaria os grupos da pessoa (ver `updateMember`).
    val meuId = store.state.currentUser?.id
    fun editavel(member: CompanyMember) = store.permissions.canManageEmployees && hasSector &&
        !member.isOwner && member.id != meuId && member.groupIds != null
    EntityListScreen(
        header = if (members.size == 1) "1 pessoa cadastrada" else "${members.size} pessoas cadastradas",
        emptyTitle = "Nenhum colaborador",
        emptyDetail = when {
            !store.permissions.canManageEmployees -> "Somente quem administra a equipe pode convidar."
            !hasSector -> "Cadastre um setor antes de convidar alguém."
            else -> null
        },
        items = members.map { member ->
            EntityRow(
                title = member.name,
                // O setor sai da linha do e-mail e vira a legenda do nome: e a informacao que se
                // usa para decidir a quem atribuir tarefa, e o e-mail e a que se le por ultimo.
                subtitle = company?.sectors?.firstOrNull { it.id == member.sectorId }?.name.orEmpty(),
                // Linha propria e de largura cheia. Concatenado ao cargo com um ponto, o e-mail
                // quebrava em duas linhas no primeiro cartao e sobrava um "Administrador -" solto.
                detail = member.email,
                initials = initialsOf(member.name),
                badge = member.role.takeIf { it.isNotBlank() },
                onClick = if (editavel(member)) ({ editando = member }) else null,
                acao = "Editar setor e função de ${member.name}",
            )
        },
        pendentesTitulo = if (convites.size == 1) "1 convite pendente" else "${convites.size} convites pendentes",
        pendentes = convites.map { convite ->
            EntityRow(
                title = convite.name,
                subtitle = company?.sectors?.firstOrNull { it.id == convite.sectorId }?.name.orEmpty(),
                detail = convite.email,
                initials = initialsOf(convite.name),
                badge = "Pendente",
                onClick = { conviteSelecionado = convite },
                acao = "Gerenciar convite de ${convite.name}",
            )
        },
        onAdd = if (canAdd) ({ showEditor = true }) else null,
    )
    if (showEditor) MemberEditorDialog(store) { showEditor = false }
    editando?.let { pessoa -> MemberSectorDialog(store, pessoa) { editando = null } }
    conviteSelecionado?.let { convite ->
        AlertDialog(
            onDismissRequest = { conviteSelecionado = null },
            title = { Text("Convite para ${convite.name}") },
            text = {
                Column {
                    Text(convite.email)
                    if (editavel(convite)) {
                        TextButton(onClick = {
                            editando = convite
                            conviteSelecionado = null
                        }) { Text("Editar dados") }
                    }
                    TextButton(onClick = {
                        cancelando = convite
                        conviteSelecionado = null
                    }) { Text("Cancelar convite", color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    store.resendInvitation(convite.id)
                    conviteSelecionado = null
                }) { Text("Reenviar convite") }
            },
            dismissButton = { TextButton(onClick = { conviteSelecionado = null }) { Text("Voltar") } },
        )
    }
    cancelando?.let { convite ->
        ConfirmEntityDeleteDialog(
            titulo = "Cancelar o convite de ${convite.name}?",
            bloqueio = null,
            aviso = "O link enviado para ${convite.email} deixa de funcionar. Tarefas atribuídas a " +
                "${convite.name} voltam para a empresa. Para chamar de novo, envie outro convite.",
            confirmar = "Cancelar convite",
            voltar = "Voltar",
            onConfirm = {
                store.cancelInvitation(convite.id)
                cancelando = null
            },
            onDismiss = { cancelando = null },
        )
    }
}

@Composable
private fun SectorsScreen(store: PopStore) {
    val company = store.selectedCompany ?: store.state.companies.firstOrNull()
    var showEditor by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<CompanySector?>(null) }
    val canAdd = store.permissions.canManageDepartments
    // Ordem alfabetica, e nao a de criacao. O aplicativo ja se contradizia: a aba Tarefas agrupa
    // por nome e a barra de filtro do calendario ordena, mas esta tela saia "Administrativo, Salao,
    // Cozinha, Balcao, Estoque" -- a ordem em que foram cadastrados, que nao significa nada para
    // quem procura um setor.
    val sectors = company?.sectors.orEmpty().sortedBy { it.name.lowercase() }
    // O contador de cada setor sai daqui. Com `members` cru ele dobrava: convite pendente carrega
    // `sectorId` e tem o mesmo nome de quem ja aceitou.
    val members = company?.activeMembers.orEmpty()
    EntityListScreen(
        header = "Estrutura por setores",
        emptyTitle = "Nenhum setor",
        emptyDetail = if (canAdd) {
            "Cadastre o primeiro setor para poder convidar pessoas."
        } else {
            "Somente quem administra a empresa pode criar setores."
        },
        items = sectors.map { sector ->
            val people = members.count { it.sectorId == sector.id }
            EntityRow(
                title = sector.name,
                subtitle = sector.description,
                icon = Icons.Rounded.Apartment,
                badge = if (people == 1) "1 pessoa" else "$people pessoas",
                onClick = if (sector.canEdit) ({ editando = sector }) else null,
            )
        },
        onAdd = if (canAdd) ({ showEditor = true }) else null,
    )
    editando?.let { sector ->
        SectorEditorDialog(
            store = store,
            sector = sector,
            members = members,
            // `members` cru, com os convites: o servidor recusa excluir setor que ainda tem convite.
            pessoasNoSetor = company?.members.orEmpty().count { it.sectorId == sector.id },
            onDismiss = { editando = null },
        )
    }
    if (showEditor) {
        SimpleEntityEditorDialog(
            title = "Novo setor",
            onSave = { name, description -> store.addSector(name, description) },
            onDismiss = { showEditor = false },
        )
    }
}

@Composable
private fun GroupsScreen(store: PopStore) {
    val company = store.selectedCompany ?: store.state.companies.firstOrNull()
    var showEditor by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<CompanyGroup?>(null) }
    val canAdd = store.permissions.canManageGroups
    val podeAbrir = store.permissions.canEditGroups || store.permissions.canDeleteGroups
    // Ids de quem e pessoa de verdade, em conjunto, montado UMA vez.
    val idsReais = company?.activeMembers.orEmpty().mapTo(mutableSetOf()) { it.id }
    EntityListScreen(
        header = "Grupos de trabalho",
        emptyTitle = "Nenhum grupo",
        emptyDetail = if (canAdd) null else "Somente quem administra a empresa pode criar grupos.",
        items = company?.groups.orEmpty().sortedBy { it.name.lowercase() }.map { group ->
            // Contar `memberIds` cru repetiria aqui o erro que o `pending` acabou de resolver nos
            // setores: convite pendente pode estar na lista de membros do grupo e inflaria o
            // numero. Conta-se so quem casa com uma pessoa de verdade.
            // Fora do `count`: `activeMembers` filtra a lista toda a cada leitura, e ali dentro
            // seria uma vez por id de membro, de cada grupo.
            val pessoas = group.memberIds.count { id -> idsReais.contains(id) }
            EntityRow(
                title = group.name,
                subtitle = group.description,
                icon = Icons.Rounded.Groups,
                badge = if (pessoas == 1) "1 pessoa" else "$pessoas pessoas",
                onClick = if (podeAbrir) ({ editando = group }) else null,
            )
        },
        onAdd = if (canAdd) ({ showEditor = true }) else null,
    )
    editando?.let { group ->
        GroupEditorDialog(
            store = store,
            group = group,
            members = company?.activeMembers.orEmpty(),
            onDismiss = { editando = null },
        )
    }
    if (showEditor) {
        SimpleEntityEditorDialog(
            title = "Novo grupo",
            onSave = { name, description -> store.addGroup(name, description) },
            onDismiss = { showEditor = false },
        )
    }
}

/**
 * Uma linha das listas de Equipe, Setores e Grupos.
 *
 * As tres desenhavam `Pair<String, String>`: titulo em negrito e uma segunda linha com tudo o mais
 * concatenado. Tres telas iguais, sem hierarquia interna e sem nenhum sinal visual de que tipo de
 * coisa estava listada ali.
 */
private data class EntityRow(
    val title: String,
    /** Legenda curta, ao lado do avatar. */
    val subtitle: String = "",
    /** Linha de largura cheia, abaixo. Para texto que nao pode ser cortado, como e-mail. */
    val detail: String = "",
    /** Avatar circular com iniciais -- pessoas. */
    val initials: String? = null,
    /** Caixa com icone -- setores e grupos. */
    val icon: ImageVector? = null,
    /** Selo a direita: cargo, ou quantas pessoas. */
    val badge: String? = null,
    /** Nulo quando quem esta vendo nao pode alterar a linha: ela fica sem toque e sem seta. */
    val onClick: (() -> Unit)? = null,
    /** O que o toque faz, para o leitor de tela (descricao da seta). */
    val acao: String = "Editar",
)

@Composable
private fun EntityListScreen(
    header: String,
    emptyTitle: String,
    items: List<EntityRow>,
    onAdd: (() -> Unit)? = null,
    emptyDetail: String? = null,
    /** Segunda secao, abaixo da lista: hoje so os convites pendentes da Equipe. Vazia = some. */
    pendentes: List<EntityRow> = emptyList(),
    pendentesTitulo: String = "",
) {
    // Sem onAdd a tela e somente leitura e o vazio precisa mandar o usuario para o painel web.
    val detail = emptyDetail
        ?: if (onAdd != null) "Toque em + para cadastrar." else "Cadastre pela versão web."
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(18.dp, 6.dp, 18.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionTitle(header) }
            if (items.isEmpty()) item { EmptyState(emptyTitle, detail) }
            items(items) { row -> EntityCard(row) }
            if (pendentes.isNotEmpty()) {
                item { SectionTitle(pendentesTitulo) }
                items(pendentes) { row -> EntityCard(row) }
            }
        }
        if (onAdd != null) {
            FloatingActionButton(onClick = onAdd, modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)) {
                Icon(Icons.Rounded.Add, "Adicionar")
            }
        }
    }
}

@Composable
private fun EntityCard(row: EntityRow) {
    val toque = row.onClick
    PopCard(
        modifier = if (toque != null) {
            Modifier.clip(CardDefaults.shape).clickable(onClick = toque)
        } else {
            Modifier
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (row.initials != null) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(PopBrandGradient),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(row.initials, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            } else if (row.icon != null) {
                Box(
                    Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(row.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Column(
                Modifier
                    .padding(start = if (row.initials != null || row.icon != null) 12.dp else 0.dp)
                    .weight(1f),
            ) {
                Text(row.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (row.subtitle.isNotBlank()) {
                    Text(
                        row.subtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (row.badge != null) {
                Text(
                    row.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraSmall)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (toque != null) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = row.acao,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp).size(20.dp),
                )
            }
        }
        if (row.detail.isNotBlank()) {
            Text(
                row.detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}

@Composable
private fun SettingsScreen(store: PopStore, platform: PopPlatformServices) {
    val light = store.state.theme == PopThemeMode.Light
    val currentUser = store.state.currentUser
    val photoUrl = currentUser?.avatarUrl.orEmpty()
    val profileImage by produceState<ImageBitmap?>(null, photoUrl) {
        value = if (photoUrl.isBlank()) null else
            runCatching { platform.loadProfileImage(photoUrl)?.decodeToImageBitmap() }.getOrNull()
    }
    var uploadingPhoto by remember { mutableStateOf(false) }
    var photoMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var deletionError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    // Os links abrem pelo LocalUriHandler do Compose. O openExternalUrl/openSupportEmail do iosMain
    // usam UIApplication.openURL(url), a forma antiga, que no iOS 18 nao faz nada: tocar em "Termos
    // de Uso" no 1.0.15 nao abria coisa nenhuma (conferido no aparelho em 11/11).
    val abridor = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (currentUser != null) item {
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(PopBlue.copy(alpha = .15f))
                        .clickable(enabled = !uploadingPhoto) {
                            uploadingPhoto = true
                            photoMessage = null
                            scope.launch {
                                try {
                                    val dataUrl = platform.pickProfilePhoto()
                                    if (dataUrl != null) {
                                        photoMessage = store.updateProfilePhoto(dataUrl) ?: "Foto atualizada."
                                    }
                                } catch (error: Exception) {
                                    photoMessage = error.message ?: "Não foi possível atualizar a foto."
                                } finally { uploadingPhoto = false }
                            }
                        }, contentAlignment = Alignment.Center) {
                        if (profileImage != null) {
                            Image(profileImage!!, "Foto de perfil", Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop)
                        } else {
                            Text(currentUser.name.take(1).uppercase().ifBlank { "P" },
                                color = PopBlue, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                        Box(Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape)
                            .background(PopBlue), contentAlignment = Alignment.Center) {
                            if (uploadingPhoto) CircularProgressIndicator(Modifier.size(13.dp),
                                strokeWidth = 2.dp, color = Color.White)
                            else Icon(Icons.Rounded.PhotoCamera, "Alterar foto", Modifier.size(14.dp),
                                tint = Color.White)
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(currentUser.name.ifBlank { "Conta conectada" }, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(currentUser.email, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Toque na foto para alterar", fontSize = 11.sp, color = PopBlue)
                    }
                }
            }
            photoMessage?.let { Text(it, fontSize = 12.sp,
                color = if (it == "Foto atualizada.") PopBlue else MaterialTheme.colorScheme.error) }
        }
        item {
            Text("Aparência", color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        item {
            SettingThemeChoice("Tema claro", "Fundo branco e superfícies claras",
                Icons.Rounded.LightMode, light) { store.setTheme(PopThemeMode.Light) }
        }
        item {
            SettingThemeChoice("Tema escuro", "Visual com fundo escuro",
                Icons.Rounded.DarkMode, !light) { store.setTheme(PopThemeMode.Dark) }
        }
        item {
            MoreItem(Icons.Rounded.Email, "Falar com o suporte", "contato@poporganize.com.br") {
                runCatching { abridor.openUri("mailto:contato@poporganize.com.br") }
            }
        }
        item {
            MoreItem(Icons.Rounded.ListAlt, "Termos de Uso", "Leia os termos do serviço") {
                runCatching { abridor.openUri("https://app.poporganize.com.br/termos") }
            }
        }
        item {
            MoreItem(Icons.Rounded.Settings, "Política de Privacidade", "Como tratamos seus dados") {
                runCatching { abridor.openUri("https://app.poporganize.com.br/privacidade") }
            }
        }
        if (!store.state.apiToken.isNullOrBlank()) item {
            OutlinedButton(onClick = { showDeleteConfirmation = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.DeleteOutline, null)
                Text("Excluir minha conta", modifier = Modifier.padding(start = 8.dp))
            }
        }
        item {
            OutlinedButton(onClick = store::signOut, modifier = Modifier.fillMaxWidth()) { Text("Sair da conta") }
        }
        // Havia aqui uma linha permanente com `store.message` -- o ultimo retorno de servidor, cru.
        // Em 27/08 ela estava exibindo **"Lista de tarefas invalida."** logo abaixo de "Sair da
        // conta", parada, sem contexto: parecia defeito da tela de Configuracoes quando na verdade
        // era a sincronizacao de tarefas sendo recusada por um schema do servidor.
        //
        // Retirada, e nada se perde: o mesmo `store.message` ja aparece no snackbar do Scaffold
        // (ver o LaunchedEffect la em cima), que e passageiro e aparece na hora do evento -- que e
        // como recado de servidor deve se comportar. Mensagem de estado permanente pede um estado
        // permanente atras dela, e nao existe um.
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { if (!deleting) showDeleteConfirmation = false },
            title = { Text("Excluir conta permanentemente?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Seu espaço pessoal, sessões e dados associados serão removidos. Esta ação não pode ser desfeita.")
                    deletionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = {
                TextButton(enabled = !deleting, onClick = { showDeleteConfirmation = false }) { Text("Cancelar") }
            },
            confirmButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        deleting = true
                        deletionError = null
                        scope.launch {
                            deletionError = store.deleteAccount()
                            deleting = false
                            if (deletionError == null) showDeleteConfirmation = false
                        }
                    },
                ) { Text(if (deleting) "Excluindo..." else "Excluir conta") }
            },
        )
    }
}

@Composable
private fun SettingThemeChoice(title: String, subtitle: String, icon: ImageVector,
    selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick,
        color = if (selected) PopBlue.copy(alpha = .14f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (selected) PopBlue else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            if (selected) Icon(Icons.Rounded.Check, "Selecionado", tint = PopBlue)
        }
    }
}

/**
 * Os dias da semana de uma regra "Diária" (os que ela pula) ou "Semanal" (os que ela repete), como o
 * `WeekDayPicker` do Android. Chips com o nome do dia, iguais aos de Recorrencia logo acima.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SeletorDeDias(regra: RecurrenceKind, dias: Set<String>, onChange: (Set<String>) -> Unit) {
    val pular = regra == RecurrenceKind.Daily
    val rotulos = mapOf(
        "S" to "Seg", "T" to "Ter", "Q" to "Qua", "Q2" to "Qui", "S2" to "Sex", "Sá" to "Sáb", "D" to "Dom",
    )
    Spacer(Modifier.height(6.dp))
    Text(if (pular) "Não repetir nestes dias" else "Repetir nestes dias", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CODIGOS_DOS_DIAS.forEach { dia ->
            val marcado = dia in dias
            FilterChip(
                selected = marcado,
                onClick = {
                    val novos = if (marcado) dias - dia else dias + dia
                    // Diária sem nenhum dia nao e regra: o setimo toque fica sem efeito, como no Android.
                    if (!pular || novos.size < CODIGOS_DOS_DIAS.size) onChange(novos)
                },
                label = { Text(rotulos[dia].orEmpty(), fontSize = 10.sp) },
            )
        }
    }
    Text(
        when {
            pular && dias.isEmpty() -> "Repete todos os dias."
            pular -> "Repete todos os dias, exceto ${nomesDosDias(dias)}."
            dias.isEmpty() -> "Sem dia marcado, repete no dia da semana da data."
            else -> "Repete toda semana: ${nomesDosDias(dias)}."
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp,
    )
}

// FlowRow no lugar de Row nas fileiras de opcao. Nao e ajuste de estetica: Row simples nao quebra
// linha nem rola, entao o que nao coubesse na largura era CORTADO e ficava inalcancavel. Com cinco
// valores em RecurrenceKind, so tres apareciam -- nao havia como criar tarefa mensal nem anual pelo
// iPhone. O mesmo valia para "Grupo" em Atribuir para. Encontrado abrindo o dialogo na previa.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorDialog(store: PopStore, existing: PopTask? = null, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var pickedAttachment by remember(existing?.id) { mutableStateOf<PickedAttachment?>(null) }
    var removeAttachment by remember(existing?.id) { mutableStateOf(false) }
    var pickingAttachment by remember { mutableStateOf(false) }
    var attachmentError by remember { mutableStateOf<String?>(null) }
    val attachmentScope = rememberCoroutineScope()
    val shownAttachmentName = if (removeAttachment) "" else pickedAttachment?.name ?: existing?.attachmentName.orEmpty()
    var dueDate by remember { mutableStateOf(existing?.dueDate ?: todayIso()) }
    var dueTime by remember { mutableStateOf(existing?.dueTime.orEmpty()) }
    var mostrarSeletorDeHora by remember { mutableStateOf(false) }
    var mostrarSeletorDeData by remember { mutableStateOf(false) }
    var priority by remember { mutableStateOf(existing?.priority ?: Priority.Medium) }
    var assignmentKind by remember { mutableStateOf(existing?.assignment?.kind ?: AssignmentKind.None) }
    var assignment by remember { mutableStateOf(existing?.assignment ?: AssignmentTarget()) }
    var responsaveis by remember { mutableStateOf(existing?.responsaveisAtuais().orEmpty()) }
    var checklistText by remember {
        mutableStateOf(existing?.checklist.orEmpty().joinToString("\n") { it.title })
    }
    val ehRecorrente = existing?.fazParteDeSerie() == true
    val dataMudou = existing != null && dueDate != existing.dueDate
    var mostrarEscopoDaData by remember { mutableStateOf(false) }
    // Uma serie com varios horarios guarda tudo em `recurrenceTimes`, e e ele que a agenda usa. O
    // `dueTime` e so o primeiro: mudar aqui nao mudaria o que aparece na tela.
    val horariosDaSerie = existing?.recurrenceTimes.orEmpty().filter { it.isNotBlank() }
    // A1: lembrete e duracao (contas em `TaskSchedule.kt`). Os dois so vao na edicao se a pessoa
    // mexeu: um lembrete que o app nao entende abre como "Sem lembrete" no seletor, e reenviar isso
    // sem toque apagaria o valor que outro aparelho gravou.
    val lembreteInicial = lembreteNormalizado(existing?.reminder ?: SEM_LEMBRETE)
    var lembrete by remember { mutableStateOf(lembreteInicial) }
    // Tarefa nova com hora nasce com "No horario" (decisao de produto, 27/11), a nao ser que a
    // pessoa ja tenha escolhido outro lembrete antes de escolher a hora.
    var lembreteEscolhido by remember { mutableStateOf(false) }
    val duracaoInicial = duracaoEmMinutos(existing?.duration.orEmpty())
    var duracao by remember { mutableStateOf(duracaoInicial) }
    var mostrarSeletorDeLembrete by remember { mutableStateOf(false) }
    var mostrarSeletorDeTermino by remember { mutableStateOf(false) }
    // O termino conta a partir do unico horario da tarefa. Serie com varios horarios nao tem um
    // inicio so, entao ali a duracao fica como esta (o painel a edita).
    val inicio = if (horariosDaSerie.size == 1) horariosDaSerie.first() else dueTime
    val podeTermino = horariosDaSerie.size <= 1 && horaParaHoraMinuto(inicio) != null
    // O enum so desenha quatro cadencias simples. "A cada 2 semanas" ou "Personalizada" nao tem chip
    // que as represente, entao nenhum aparece marcado e a regra so muda se a pessoa escolher outra.
    val regraEspecial = existing != null && (
        existing.recurrenceInterval != 1 ||
            existing.recurrenceRule !in listOf("Não repetir", "Diária", "Semanal", "Mensal", "Anual")
        )
    val recorrenciaInicial = if (regraEspecial) null else existing?.recurrence ?: RecurrenceKind.None
    var recurrence by remember { mutableStateOf(recorrenciaInicial) }
    // Os dias da regra: em "Diária" os que ela PULA, em "Semanal" os que ela REPETE. Regra especial
    // abre sem dias, porque ali o seletor so aparece se a pessoa escolher outra regra.
    val diasIniciais = if (recorrenciaInicial == null) emptySet() else existing?.diasDaRegra().orEmpty()
    var diasDaRepeticao by remember { mutableStateOf(diasIniciais) }
    // Mudar so os dias tambem e regra nova: o servidor divide a serie a partir desta ocorrencia.
    val recorrenciaMudou = existing != null && recurrence != null &&
        (recurrence != recorrenciaInicial || diasDaRepeticao != diasIniciais)
    val podeRecorrencia = existing?.canManageRecurrence != false
    val podeMover = existing == null || existing.canMove || existing.canAssign
    val podeAtribuir = existing?.canAssign != false
    // Mesma armadilha do rememberMoveTargets: `selectedCompany` sobrevive a troca para o Meu
    // Espaco. O dialogo "Nova tarefa" abria no espaco pessoal com "Atribuir para" listando as
    // pessoas e os setores da empresa -- e criar assim mandaria o id de alguem de outro
    // espaco na carga. Encontrado em aparelho em 27/08.
    val company = store.selectedCompany.takeIf { store.state.workspace == WorkspaceKind.Company }
    val assignmentOptions = when (assignmentKind) {
        AssignmentKind.None -> emptyList()
        AssignmentKind.Person -> company?.activeMembers.orEmpty().map { AssignmentTarget(assignmentKind, it.id, it.name) }
        AssignmentKind.Sector -> company?.sectors.orEmpty().sortedBy { it.name.lowercase() }
            .map { AssignmentTarget(assignmentKind, it.id, it.name) }
        AssignmentKind.Group -> company?.groups.orEmpty().sortedBy { it.name.lowercase() }
            .map { AssignmentTarget(assignmentKind, it.id, it.name) }
    }
    // Quem pode responder, DENTRO do que ja foi escolhido.
    //
    // So faz sentido para setor e grupo: com alvo Pessoa a propria pessoa ja e a responsavel (o
    // `toApiTask` resolve isso), e "Sem responsável" -- que no espaco de empresa vira alvo
    // `company` -- nao delimita ninguem, entao a lista seria a empresa inteira e nao ajudaria a
    // escolher. Sem um alvo especifico escolhido, tambem nao ha de onde recortar.
    val candidatos = when {
        assignment.id == null -> emptyList()
        assignmentKind == AssignmentKind.Sector ->
            company?.activeMembers.orEmpty().filter { it.sectorId == assignment.id }
        assignmentKind == AssignmentKind.Group ->
            company?.groups.orEmpty().firstOrNull { it.id == assignment.id }
                ?.memberIds.orEmpty()
                .mapNotNull { id -> company?.activeMembers.orEmpty().firstOrNull { it.id == id } }
        else -> emptyList()
    }

    val dataOk = parseIsoDate(dueDate) != null || (existing == null && dueDate.isBlank())
    val alvoOk = company == null || !podeMover || assignmentKind == AssignmentKind.None || assignment.id != null

    val salvarEdicao: (String?) -> Unit = { escopoDaData ->
        if (existing != null) {
            store.editTask(
                taskId = existing.id,
                title = title,
                description = description,
                dueDate = dueDate,
                dueTime = dueTime,
                priority = priority,
                assignment = assignment,
                checklistLines = checklistText.lines(),
                novaRecorrencia = recurrence.takeIf { recorrenciaMudou },
                responsaveis = responsaveis,
                escopoDaData = escopoDaData,
                novosDias = diasDaRepeticao,
                reminder = lembrete.takeIf { it != lembreteInicial },
                duration = rotuloDaDuracao(duracao).takeIf { duracao != duracaoInicial },
                attachment = pickedAttachment,
                removeAttachment = removeAttachment,
            )
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.92f).padding(horizontal = 20.dp)) {
            Text(if (existing == null) "Nova tarefa" else "Editar tarefa",
                fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 12.dp))
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { OutlinedTextField(title, { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(description, { description = it }, label = { Text("Descrição") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(enabled = !pickingAttachment, onClick = {
                            pickingAttachment = true
                            attachmentError = null
                            attachmentScope.launch {
                                runCatching { store.pickAttachment() }
                                    .onSuccess { picked ->
                                        if (picked != null) {
                                            pickedAttachment = picked
                                            removeAttachment = false
                                        }
                                    }
                                    .onFailure { attachmentError = it.message ?: "Não foi possível ler o anexo." }
                                pickingAttachment = false
                            }
                        }) {
                            Icon(Icons.Rounded.AttachFile, null)
                            Text(if (shownAttachmentName.isBlank()) "Adicionar anexo" else "Trocar anexo",
                                modifier = Modifier.padding(start = 6.dp))
                        }
                        if (shownAttachmentName.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(shownAttachmentName, modifier = Modifier.weight(1f),
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                IconButton(onClick = { pickedAttachment = null; removeAttachment = true }) {
                                    Icon(Icons.Rounded.Close, "Remover anexo")
                                }
                            }
                        }
                        attachmentError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Mesmo padrao do campo de hora, logo abaixo: tocar abre o seletor, e a camada
                        // clicavel vai por cima porque `readOnly` ainda captura o toque.
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = dataParaExibir(dueDate),
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                label = { Text("Data") },
                                placeholder = { Text("Sem data") },
                                isError = !dataOk,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { mostrarSeletorDeData = true },
                            )
                        }
                        // CORRECAO de 18/09, achada em APARELHO pelo Guilherme. Aqui havia um
                        // OutlinedTextField comum com `KeyboardType.Number`, e o comentario que o
                        // acompanhava dizia que o teclado numerico "torna 9:00 menos provavel que
                        // 09:00". No iPhone, `KeyboardType.Number` vira `UIKeyboardTypeNumberPad`,
                        // que NAO TEM dois-pontos: era impossivel digitar "22:00". A tentativa de
                        // induzir o formato certo tornou o campo inutilizavel.
                        //
                        // Nada denunciava isso daqui: a previa desktop nao tem teclado de iOS, e a
                        // receita do teste 5 mandava digitar "08:00" -- passo impossivel, num teste
                        // que passou assim mesmo porque a hora nao era o que ele exercitava.
                        //
                        // Agora nao se digita: tocar abre um seletor, e hora invalida deixa de ser
                        // representavel. A camada clicavel vai POR CIMA do campo porque
                        // OutlinedTextField com `readOnly` ainda captura o toque e mostraria cursor
                        // sem abrir nada.
                        Box(modifier = Modifier.weight(.65f)) {
                            OutlinedTextField(
                                // O campo e estreito: a lista completa vai no aviso logo abaixo.
                                value = when (horariosDaSerie.size) {
                                    0 -> dueTime
                                    1 -> horariosDaSerie.first()
                                    else -> "${horariosDaSerie.size} horários"
                                },
                                onValueChange = {},
                                readOnly = true,
                                enabled = horariosDaSerie.isEmpty(),
                                singleLine = true,
                                label = { Text("Hora") },
                                placeholder = { Text("--:--") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (horariosDaSerie.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { mostrarSeletorDeHora = true },
                                )
                            }
                        }
                    }
                }
                if (horariosDaSerie.isNotEmpty()) {
                    item {
                        Text(
                            "Os horários (${horariosDaSerie.joinToString(", ")}) de uma tarefa recorrente são alterados pelo painel web.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                        )
                    }
                }
                // A1. Os dois campos seguem o padrao de Data e Hora: tocar abre um seletor, e a camada
                // clicavel vai por cima porque `readOnly` ainda captura o toque.
                if (horariosDaSerie.size <= 1) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = terminoDaTarefa(inicio, rotuloDaDuracao(duracao)).orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                enabled = podeTermino,
                                singleLine = true,
                                label = { Text("Término") },
                                placeholder = { Text("Sem término") },
                                supportingText = {
                                    Text(
                                        when {
                                            duracao != null -> "Duração: ${rotuloDaDuracao(duracao)}"
                                            !podeTermino -> "Escolha a hora para definir o término."
                                            else -> "Opcional."
                                        },
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (podeTermino) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { mostrarSeletorDeTermino = true },
                                )
                            }
                        }
                    }
                }
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = lembrete,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("Lembrete") },
                            leadingIcon = { Icon(Icons.Rounded.NotificationsActive, null) },
                            supportingText = {
                                Text(
                                    when {
                                        !lembreteLigado(lembrete) -> "O iPhone não avisa esta tarefa."
                                        inicio.isBlank() && horariosDaSerie.isEmpty() ->
                                            "Escolha a hora para o lembrete tocar."
                                        else -> "Vale só para você."
                                    },
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { mostrarSeletorDeLembrete = true },
                        )
                    }
                }
                // Sem poder mexer na regra nao ha o que perguntar ao salvar, mas a pessoa precisa saber.
                if (ehRecorrente && dataMudou && !podeRecorrencia) {
                    item {
                        Text(
                            "A nova data vale só para esta ocorrência.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                        )
                    }
                }
                item {
                    Text("Prioridade", fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Priority.entries.forEach {
                            FilterChip(selected = priority == it, onClick = { priority = it }, label = { Text(it.label, fontSize = 11.sp) })
                        }
                    }
                }
                if (podeRecorrencia) {
                    item {
                        Text("Recorrência", fontWeight = FontWeight.SemiBold)
                        if (regraEspecial && recurrence == null) {
                            Text(
                                "Esta tarefa repete de um jeito que o aplicativo não edita " +
                                    "(${existing?.recurrenceRule}). Escolha uma opção só se quiser trocar.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RecurrenceKind.entries.forEach {
                                FilterChip(
                                    selected = recurrence == it,
                                    onClick = {
                                        // Os dias de uma regra nao valem para a outra (pular x repetir).
                                        if (it != recurrence) {
                                            diasDaRepeticao = if (it == recorrenciaInicial) diasIniciais else emptySet()
                                        }
                                        recurrence = it
                                    },
                                    label = { Text(it.label, fontSize = 10.sp) },
                                )
                            }
                        }
                        val regraComDias = recurrence
                        if (regraComDias == RecurrenceKind.Daily || regraComDias == RecurrenceKind.Weekly) {
                            SeletorDeDias(
                                regra = regraComDias,
                                dias = diasDaRepeticao,
                                onChange = { diasDaRepeticao = it },
                            )
                        }
                        // O mesmo aviso do painel (`task-detail-drawer.tsx`): a regra nova nao apaga
                        // o que ja passou, e sem dizer isso a pessoa espera que apague.
                        if (recorrenciaMudou && (ehRecorrente || regraEspecial)) {
                            Text(
                                if (recurrence == RecurrenceKind.None) {
                                    "A tarefa deixa de repetir a partir desta data. As ocorrências anteriores ficam como estão."
                                } else {
                                    "A nova regra vale a partir desta data. As ocorrências anteriores ficam como estão."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                if (store.isCurrentUserAdmin) {
                    item {
                        OutlinedTextField(
                            value = checklistText,
                            onValueChange = { checklistText = it },
                            label = { Text("Checklist (um item por linha)") },
                            leadingIcon = { Icon(Icons.Rounded.ListAlt, null) },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (company != null && podeMover) {
                    item {
                        Text("Atribuir para", fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            // Destino pessoa muda quem responde, e isso exige tasks.assign mesmo para
                            // quem pode mover (`updateTaskDetails`).
                            AssignmentKind.entries.filter { it != AssignmentKind.Person || podeAtribuir }.forEach {
                                FilterChip(
                                    selected = assignmentKind == it,
                                    // Zerar o responsavel junto e obrigatorio: a lista de
                                    // candidatos e recortada pelo alvo, e um nome que sobrou do
                                    // alvo anterior seria enviado sem aparecer na tela.
                                    onClick = {
                                        assignmentKind = it
                                        assignment = AssignmentTarget()
                                        responsaveis = emptyList()
                                    },
                                    // So o texto muda. `AssignmentKind.None` segue sendo o alvo
                                    // `company` no fio (`toApiTask`), e o label do enum fica como
                                    // esta porque "Sem responsável" e literal que o servidor e o
                                    // app conferem por texto.
                                    label = {
                                        Text(
                                            if (it == AssignmentKind.None) "Empresa" else it.label,
                                            fontSize = 10.sp,
                                        )
                                    },
                                )
                            }
                        }
                    }
                    if (assignmentOptions.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                assignmentOptions.forEach { option ->
                                    FilterChip(
                                        selected = assignment.id == option.id,
                                        // Zerar o responsavel junto: a lista de candidatos e
                                        // recortada pelo alvo, e um nome que sobrou do setor
                                        // anterior seria enviado sem aparecer na tela.
                                        onClick = {
                                            assignment = option
                                            responsaveis = emptyList()
                                        },
                                        label = { Text(option.label) },
                                    )
                                }
                            }
                        }
                    }
                    // Vem DEPOIS da escolha do alvo, e nao antes, porque e recortado por ela: sem
                    // um setor escolhido nao ha de onde tirar candidato, e a lista nem aparece.
                    if (candidatos.isNotEmpty() && podeAtribuir) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Responsável (opcional)", fontWeight = FontWeight.SemiBold)
                                Text(
                                    // Dizer isto na tela evita a duvida que o proprio recurso
                                    // cria: escolher uma pessoa aqui NAO tira a tarefa de onde
                                    // ela esta.
                                    "A tarefa continua aparecendo em ${assignment.label}.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    candidatos.forEach { pessoa ->
                                        val escolhida = pessoa.name in responsaveis
                                        FilterChip(
                                            selected = escolhida,
                                            // O teto de tres e do SERVIDOR, nao gosto meu: com
                                            // quatro nomes o schema reprova a carga inteira.
                                            // Parar de aceitar no terceiro e melhor que deixar
                                            // escolher e perder na sincronizacao, calado.
                                            enabled = escolhida || responsaveis.size < 3,
                                            onClick = {
                                                responsaveis = if (escolhida) {
                                                    responsaveis - pessoa.name
                                                } else {
                                                    responsaveis + pessoa.name
                                                }
                                            },
                                            label = { Text(pessoa.name, fontSize = 10.sp) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("Cancelar") }
                Spacer(Modifier.weight(1f))
            Button(
                // O painel web exige 3 caracteres no titulo (pop-organize.functions.ts:88). O
                // endpoint movel nao valida, entao sem isto o iPhone criaria uma tarefa que o
                // site recusaria — e que quebraria ao ser editada por la.
                //
                // Data vazia so na criacao, que cai em hoje. Valor fora do formato reprovaria a carga
                // INTEIRA no schema movel, nao so esta tarefa. E um tipo de destino sem o destino
                // escolhido nao pode virar "Empresa" calado.
                enabled = title.hasAtLeast(3) && dataOk && alvoOk,
                onClick = {
                    if (existing == null) {
                        store.addTask(
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            dueTime = dueTime,
                            priority = priority,
                            assignment = assignment,
                            checklistTitles = checklistText.lines(),
                            recurrence = recurrence ?: RecurrenceKind.None,
                            diasDaRepeticao = diasDaRepeticao,
                            responsaveis = responsaveis,
                            reminder = lembrete,
                            duration = rotuloDaDuracao(duracao),
                            attachment = pickedAttachment,
                        )
                        onDismiss()
                    } else if (ehRecorrente && dataMudou && !recorrenciaMudou && podeRecorrencia) {
                        mostrarEscopoDaData = true
                    } else {
                        salvarEdicao(null)
                    }
                },
            ) { Text(if (existing == null) "Criar tarefa" else "Salvar") }
            }
        }
    }

    if (mostrarEscopoDaData) {
        AlertDialog(
            onDismissRequest = { mostrarEscopoDaData = false },
            title = { Text("Mudar a data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Esta tarefa se repete. A nova data vale para quais ocorrências?")
                    Button(
                        onClick = {
                            mostrarEscopoDaData = false
                            salvarEdicao(DATA_SO_ESTA)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Só esta") }
                    OutlinedButton(
                        onClick = {
                            mostrarEscopoDaData = false
                            salvarEdicao(DATA_E_SEGUINTES)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Esta e as seguintes") }
                    Text(
                        "Em \"Esta e as seguintes\", a repetição passa a seguir a nova data. As anteriores ficam como estão.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { mostrarEscopoDaData = false }) { Text("Voltar") } },
        )
    }

    if (mostrarSeletorDeData) {
        // O DatePicker conta em milissegundos UTC, meia-noite do dia escolhido. A conversao fica em
        // dias inteiros, sem fuso, para a data nao andar um dia conforme o horario do aparelho.
        val diaInicial = (parseIsoDate(dueDate) ?: parseIsoDate(todayIso()))?.toEpochDays()
        val estadoDaData = rememberDatePickerState(
            initialSelectedDateMillis = diaInicial?.let { it.toLong() * MILISSEGUNDOS_POR_DIA },
        )
        DatePickerDialog(
            onDismissRequest = { mostrarSeletorDeData = false },
            confirmButton = {
                Button(
                    enabled = estadoDaData.selectedDateMillis != null,
                    onClick = {
                        estadoDaData.selectedDateMillis?.let { milis ->
                            dueDate = LocalDate.fromEpochDays((milis / MILISSEGUNDOS_POR_DIA).toInt()).toString()
                        }
                        mostrarSeletorDeData = false
                    },
                ) { Text("Definir") }
            },
            dismissButton = {
                Row {
                    // So tarefa nova pode ficar sem data: e a mesma regra do `dataOk`.
                    if (existing == null) {
                        TextButton(onClick = {
                            dueDate = ""
                            mostrarSeletorDeData = false
                        }) { Text("Sem data") }
                    }
                    TextButton(onClick = { mostrarSeletorDeData = false }) { Text("Cancelar") }
                }
            },
        ) {
            // Sem o modo de digitar: ele traria de volta o teclado que este seletor existe para evitar.
            DatePicker(state = estadoDaData, title = null, headline = null, showModeToggle = false)
        }
    }

    if (mostrarSeletorDeHora) {
        // Parte do que ja estiver no campo; se estiver vazio ou ilegivel, abre na hora atual, que
        // e um palpite melhor que meia-noite para quem esta criando tarefa agora.
        val inicial = horaParaHoraMinuto(dueTime) ?: horaParaHoraMinuto(horaAgora()) ?: (8 to 0)
        val estadoDaHora = rememberTimePickerState(
            initialHour = inicial.first,
            initialMinute = inicial.second,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { mostrarSeletorDeHora = false },
            title = { Text("Hora") },
            // `TimeInput`, e nao `TimePicker`: o mostrador redondo e alto, e este dialogo abre
            // DENTRO de outro dialogo, que ja ocupa a tela. Duas caixas numeradas cabem em
            // qualquer altura e resolvem o mesmo problema -- hora e minuto separados, nenhum
            // dois-pontos para digitar.
            text = { TimeInput(state = estadoDaHora) },
            confirmButton = {
                Button(onClick = {
                    if (existing == null && dueTime.isBlank() && !lembreteEscolhido) {
                        lembrete = LEMBRETE_NO_HORARIO
                    }
                    dueTime = horaFormatada(estadoDaHora.hour, estadoDaHora.minute)
                    mostrarSeletorDeHora = false
                }) { Text("Definir") }
            },
            // Sem isto nao haveria como TIRAR uma hora ja escolhida: o campo deixou de ser
            // digitavel, entao apagar tem de ser uma acao propria. A duracao sai junto, como no
            // Android: sem inicio nao ha termino.
            dismissButton = {
                TextButton(onClick = {
                    dueTime = ""
                    duracao = null
                    mostrarSeletorDeHora = false
                }) { Text("Sem hora") }
            },
        )
    }

    if (mostrarSeletorDeTermino) {
        // Abre no termino atual; sem ele, uma hora depois do inicio, que e o palpite mais comum.
        val (hi, mi) = horaParaHoraMinuto(inicio) ?: (8 to 0)
        val fimAtual = hi * 60 + mi + (duracao ?: 60)
        val estadoDoTermino = rememberTimePickerState(
            initialHour = (fimAtual % 1440) / 60,
            initialMinute = fimAtual % 60,
            is24Hour = true,
        )
        val minutosEscolhidos = duracaoPeloTermino(inicio, horaFormatada(estadoDoTermino.hour, estadoDoTermino.minute))
        AlertDialog(
            onDismissRequest = { mostrarSeletorDeTermino = false },
            title = { Text("Término") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeInput(state = estadoDoTermino)
                    Text(
                        when {
                            minutosEscolhidos == null -> "O término precisa ser diferente do início."
                            hi * 60 + mi + minutosEscolhidos >= 1440 ->
                                "Termina no dia seguinte · ${rotuloDaDuracao(minutosEscolhidos)}"
                            else -> "Duração: ${rotuloDaDuracao(minutosEscolhidos)}"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = minutosEscolhidos != null,
                    onClick = {
                        duracao = minutosEscolhidos
                        mostrarSeletorDeTermino = false
                    },
                ) { Text("Definir") }
            },
            dismissButton = {
                TextButton(onClick = {
                    duracao = null
                    mostrarSeletorDeTermino = false
                }) { Text("Sem término") }
            },
        )
    }

    if (mostrarSeletorDeLembrete) {
        val ehPersonalizado = lembrete !in opcoesDeLembrete
        var personalizando by remember { mutableStateOf(ehPersonalizado) }
        // Quantidade so com digitos: aqui o teclado numerico do iPhone serve, porque nao ha
        // dois-pontos nem virgula para digitar (ao contrario do campo de hora antigo).
        var quantidade by remember { mutableStateOf("") }
        var unidade by remember { mutableStateOf("minuto") }
        val escolher: (String) -> Unit = { escolhido ->
            lembrete = escolhido
            lembreteEscolhido = true
            mostrarSeletorDeLembrete = false
        }
        AlertDialog(
            onDismissRequest = { mostrarSeletorDeLembrete = false },
            title = { Text("Lembrete") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(opcoesDeLembrete) { opcao ->
                        FilterChip(
                            selected = !personalizando && lembrete == opcao,
                            onClick = { escolher(opcao) },
                            label = { Text(opcao) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        FilterChip(
                            selected = personalizando,
                            onClick = { personalizando = true },
                            label = { Text(if (ehPersonalizado && !personalizando) lembrete else "Personalizado") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (personalizando) {
                        item {
                            OutlinedTextField(
                                value = quantidade,
                                onValueChange = { novo -> quantidade = novo.filter(Char::isDigit).take(3) },
                                singleLine = true,
                                label = { Text("Quanto antes") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("minuto" to "Minutos", "hora" to "Horas", "dia" to "Dias").forEach { (valor, rotulo) ->
                                    FilterChip(
                                        selected = unidade == valor,
                                        onClick = { unidade = valor },
                                        label = { Text(rotulo, fontSize = 11.sp) },
                                    )
                                }
                            }
                        }
                        item {
                            val n = quantidade.toIntOrNull()
                            Button(
                                enabled = n != null && n > 0 && lembreteLigado(lembretePersonalizado(n, unidade)),
                                onClick = { n?.let { escolher(lembretePersonalizado(it, unidade)) } },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(n?.takeIf { it > 0 }?.let { lembretePersonalizado(it, unidade) } ?: "Usar este") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { mostrarSeletorDeLembrete = false }) { Text("Fechar") } },
        )
    }
}

private const val MILISSEGUNDOS_POR_DIA = 86_400_000L

private fun dataParaExibir(iso: String): String {
    val data = parseIsoDate(iso) ?: return iso
    val dia = data.dayOfMonth.toString().padStart(2, '0')
    val mes = data.monthNumber.toString().padStart(2, '0')
    return "$dia/$mes/${data.year}"
}

@Composable
private fun CompanyEditorDialog(store: PopStore, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Criar minha empresa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Nome da empresa") },
                    singleLine = true,
                    // createCompany nao exige descricao, so o nome com 2 caracteres.
                    isError = name.isNotEmpty() && !name.hasAtLeast(2),
                    supportingText = if (name.isNotEmpty() && !name.hasAtLeast(2)) {
                        ({ Text("Pelo menos 2 caracteres.") })
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    description,
                    { description = it },
                    label = { Text("Pequena descrição (opcional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("${store.state.companies.size}/3 empresas criadas", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = name.hasAtLeast(2) && store.state.companies.size < 3,
                onClick = { store.createCompany(name, description); onDismiss() },
            ) { Text("Criar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Escolha de um setor em chips. Usada no convite e na edicao de pessoa. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectorChips(sectors: List<CompanySector>, selecionado: String?, onSelect: (String) -> Unit) {
    Text("Setor", fontWeight = FontWeight.SemiBold)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        sectors.sortedBy { it.name.lowercase() }.forEach { setor ->
            FilterChip(
                selected = selecionado == setor.id,
                onClick = { onSelect(setor.id) },
                label = { Text(setor.name, fontSize = 10.sp) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberEditorDialog(store: PopStore, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Colaborador") }
    var touched by remember { mutableStateOf(false) }
    val sectors = store.selectedCompany?.sectors.orEmpty()
    val groups = store.selectedCompany?.groups.orEmpty()
    val permissionGroups = store.selectedCompany?.permissionGroups.orEmpty()
    var groupIds by remember { mutableStateOf(emptySet<String>()) }
    var permissionGroupId by remember { mutableStateOf(permissionGroups.firstOrNull { it.name.equals("Colaborador", ignoreCase = true) }?.id.orEmpty()) }
    var canCreateTasks by remember { mutableStateOf(true) }
    // Comeca no primeiro setor, como o convite fazia sozinho ate o build 20; agora da para trocar.
    var sectorId by remember { mutableStateOf(sectors.firstOrNull()?.id) }
    val nameOk = name.hasAtLeast(2)
    val emailOk = isValidEmail(email)
    val roleOk = role.hasAtLeast(2)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar pessoa") },
        text = {
            // Rolagem: com os chips de setor o dialogo passa da altura de um iPhone pequeno.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    isError = touched && !nameOk,
                    supportingText = if (touched && !nameOk) ({ Text("Pelo menos 2 caracteres.") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    email,
                    { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    isError = touched && !emailOk,
                    supportingText = if (touched && !emailOk) ({ Text("Informe um e-mail válido.") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    role,
                    { role = it },
                    label = { Text("Função") },
                    singleLine = true,
                    isError = touched && !roleOk,
                    supportingText = if (touched && !roleOk) ({ Text("Pelo menos 2 caracteres.") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (sectors.size > 1) SectorChips(sectors, sectorId) { sectorId = it }
                if (groups.isNotEmpty()) {
                    Text("Grupos", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        groups.forEach { group ->
                            FilterChip(selected = group.id in groupIds,
                                onClick = { groupIds = if (group.id in groupIds) groupIds - group.id else groupIds + group.id },
                                label = { Text(group.name) })
                        }
                    }
                }
                if (permissionGroups.isNotEmpty()) {
                    Text("Grupo de permissão", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        permissionGroups.forEach { group ->
                            FilterChip(selected = permissionGroupId == group.id,
                                onClick = { permissionGroupId = group.id }, label = { Text(group.name) })
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pode cadastrar tarefas", modifier = Modifier.weight(1f))
                    Switch(checked = canCreateTasks, onCheckedChange = { canCreateTasks = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    touched = true
                    if (nameOk && emailOk && roleOk) {
                        store.addMember(name, email, role, sectorId, groupIds.toList(), permissionGroupId, canCreateTasks)
                        onDismiss()
                    }
                },
            ) { Text("Cadastrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Setor, grupos e permissoes de uma pessoa ja cadastrada. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberSectorDialog(store: PopStore, member: CompanyMember, onDismiss: () -> Unit) {
    val sectors = store.selectedCompany?.sectors.orEmpty()
    val groups = store.selectedCompany?.groups.orEmpty()
    val permissionGroups = store.selectedCompany?.permissionGroups.orEmpty()
    var sectorId by remember(member.id) { mutableStateOf(member.sectorId) }
    var role by remember(member.id) { mutableStateOf(member.role) }
    var groupIds by remember(member.id) { mutableStateOf(member.groupIds.orEmpty().toSet()) }
    var permissionGroupId by remember(member.id) { mutableStateOf(member.permissionGroupId) }
    var canCreateTasks by remember(member.id) { mutableStateOf(member.canCreateTasks) }
    var confirmRemove by remember(member.id) { mutableStateOf(false) }
    val roleOk = role.hasAtLeast(2)
    val mudou = sectorId != member.sectorId || role.trim() != member.role ||
        groupIds != member.groupIds.orEmpty().toSet() || permissionGroupId != member.permissionGroupId ||
        canCreateTasks != member.canCreateTasks
    if (!confirmRemove) AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(member.name) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(member.email, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                OutlinedTextField(
                    role,
                    { role = it },
                    label = { Text("Função") },
                    singleLine = true,
                    isError = !roleOk,
                    supportingText = if (roleOk) null else ({ Text("Pelo menos 2 caracteres.") }),
                    modifier = Modifier.fillMaxWidth(),
                )
                SectorChips(sectors, sectorId) { sectorId = it }
                if (groups.isNotEmpty()) {
                    Text("Grupos", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        groups.forEach { group ->
                            FilterChip(selected = group.id in groupIds,
                                onClick = { groupIds = if (group.id in groupIds) groupIds - group.id else groupIds + group.id },
                                label = { Text(group.name) })
                        }
                    }
                }
                if (permissionGroups.isNotEmpty()) {
                    Text("Grupo de permissão", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        permissionGroups.forEach { group ->
                            FilterChip(selected = permissionGroupId == group.id,
                                onClick = { permissionGroupId = group.id }, label = { Text(group.name) })
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pode cadastrar tarefas", modifier = Modifier.weight(1f))
                    Switch(checked = canCreateTasks, onCheckedChange = { canCreateTasks = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = roleOk && mudou && sectorId != null,
                onClick = {
                    sectorId?.let { store.updateMemberFull(member, it, role, groupIds.toList(), permissionGroupId, canCreateTasks) }
                    onDismiss()
                },
            ) { Text("Salvar") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { confirmRemove = true }) { Text("Remover", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        },
    )
    if (confirmRemove) {
        AlertDialog(onDismissRequest = { confirmRemove = false },
            title = { Text("Remover ${member.name}?") },
            text = { Text(if (member.pending) "O convite de ${member.name} será cancelado."
                else "Esta pessoa perderá o acesso à empresa.") },
            confirmButton = { TextButton(onClick = { store.removeMember(member.id); confirmRemove = false; onDismiss() }) {
                Text("Remover", color = MaterialTheme.colorScheme.error)
            } },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("Cancelar") } })
    }
}

@Composable
private fun SimpleEntityEditorDialog(
    title: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit,
    // Setor e grupo exigem descricao com 3 caracteres no servidor; deixar explicito evita que um
    // reuso futuro herde a regra sem perceber.
    descriptionMinLength: Int = 3,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }
    val nameOk = name.hasAtLeast(2)
    val descriptionOk = description.hasAtLeast(descriptionMinLength)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    isError = touched && !nameOk,
                    supportingText = if (touched && !nameOk) ({ Text("Pelo menos 2 caracteres.") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    description,
                    { description = it },
                    label = { Text("Descrição") },
                    isError = touched && !descriptionOk,
                    supportingText = {
                        Text(
                            if (touched && !descriptionOk) {
                                "Pelo menos $descriptionMinLength caracteres."
                            } else {
                                "Obrigatória, mínimo de $descriptionMinLength caracteres."
                            },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    touched = true
                    if (nameOk && descriptionOk) {
                        onSave(name, description)
                        onDismiss()
                    }
                },
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Nome, descricao, o que cada tela acrescenta e a saida de exclusao, com a mesma validacao de criar. */
@Composable
private fun EntityManageDialog(
    titulo: String,
    nomeInicial: String,
    descricaoInicial: String,
    podeEditar: Boolean,
    onSalvar: (String, String) -> Unit,
    onExcluir: (() -> Unit)?,
    onDismiss: () -> Unit,
    extras: LazyListScope.() -> Unit = {},
) {
    var name by remember { mutableStateOf(nomeInicial) }
    var description by remember { mutableStateOf(descricaoInicial) }
    val nameOk = name.hasAtLeast(2)
    val descriptionOk = description.hasAtLeast(3)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        name,
                        { name = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        enabled = podeEditar,
                        isError = !nameOk,
                        supportingText = if (nameOk) null else ({ Text("Pelo menos 2 caracteres.") }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        description,
                        { description = it },
                        label = { Text("Descrição") },
                        enabled = podeEditar,
                        isError = !descriptionOk,
                        supportingText = if (descriptionOk) null else ({ Text("Pelo menos 3 caracteres.") }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                extras()
                if (onExcluir != null) {
                    item {
                        TextButton(onClick = onExcluir) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = PopRed, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Excluir", color = PopRed)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (podeEditar) {
                Button(
                    enabled = nameOk && descriptionOk,
                    onClick = {
                        onSalvar(name, description)
                        onDismiss()
                    },
                ) { Text("Salvar") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (podeEditar) "Cancelar" else "Fechar") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectorEditorDialog(
    store: PopStore,
    sector: CompanySector,
    members: List<CompanyMember>,
    pessoasNoSetor: Int,
    onDismiss: () -> Unit,
) {
    var managerId by remember { mutableStateOf(sector.managerId) }
    var confirmandoExclusao by remember { mutableStateOf(false) }
    val podeTrocarGestor = store.permissions.canAssignSectorManager
    // Acesso do gestor (F7). Nulo = servidor anterior ao campo: a opcao nao aparece.
    val podeAcesso = podeTrocarGestor && sector.managerAccessMode != null
    var modo by remember { mutableStateOf(sector.managerAccessMode ?: "own") }
    var escolhidos by remember { mutableStateOf(sector.managerVisibleDepartmentIds.toSet()) }
    val outrosSetores = store.selectedCompany?.sectors.orEmpty()
        .filter { it.id != sector.id }
        .sortedBy { it.name.lowercase() }
    EntityManageDialog(
        titulo = "Editar setor",
        nomeInicial = sector.name,
        descricaoInicial = sector.description,
        podeEditar = true,
        onSalvar = { name, description ->
            val listaFinal = if (modo == "selected") escolhidos.toList() else emptyList()
            // So manda o acesso quando mudou, ou quando o gestor mudou junto (o servidor aplica no
            // gestor que fica): editar so o nome nao sobrescreve o que alguem gravou no painel.
            val acessoMudou = modo != sector.managerAccessMode ||
                listaFinal.toSet() != (if (modo == "selected") sector.managerVisibleDepartmentIds.toSet() else emptySet())
            store.updateSector(
                sector.id,
                name,
                description,
                managerId.takeIf { podeTrocarGestor && it != sector.managerId },
                acesso = if (podeAcesso && (acessoMudou || managerId != sector.managerId)) modo to listaFinal else null,
            )
        },
        onExcluir = if (sector.canDelete) ({ confirmandoExclusao = true }) else null,
        onDismiss = onDismiss,
        extras = {
            if (podeTrocarGestor) {
                item {
                    Text("Gestor", fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        members.sortedBy { it.name.lowercase() }.forEach { pessoa ->
                            FilterChip(
                                selected = managerId == pessoa.id,
                                onClick = { managerId = pessoa.id },
                                label = { Text(pessoa.name, fontSize = 10.sp) },
                            )
                        }
                    }
                }
            }
            if (podeAcesso) {
                item {
                    Text("Acesso do gestor", fontWeight = FontWeight.SemiBold)
                    // Os tres modos do painel, com os mesmos nomes no fio ("own", "selected", "all").
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            "own" to "Setor próprio e gerenciados",
                            "selected" to "Escolher setores",
                            "all" to "Todos os setores",
                        ).forEach { (valor, rotulo) ->
                            FilterChip(
                                selected = modo == valor,
                                onClick = { modo = valor },
                                label = { Text(rotulo, fontSize = 10.sp) },
                            )
                        }
                    }
                }
                if (modo == "selected") {
                    item {
                        Text("Setores a mais que o gestor enxerga", fontSize = 12.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            outrosSetores.forEach { outro ->
                                val marcado = outro.id in escolhidos
                                FilterChip(
                                    selected = marcado,
                                    onClick = { escolhidos = if (marcado) escolhidos - outro.id else escolhidos + outro.id },
                                    label = { Text(outro.name, fontSize = 10.sp) },
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Vale para o gestor escolhido acima. Tarefas atribuídas diretamente a ele continuam visíveis.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                }
            }
        },
    )
    if (confirmandoExclusao) {
        ConfirmEntityDeleteDialog(
            titulo = "Excluir ${sector.name}?",
            // O servidor tambem recusa. Avisar aqui evita tocar em Excluir para receber um erro.
            bloqueio = when {
                pessoasNoSetor == 1 -> "Este setor ainda tem 1 pessoa. Mova-a para outro setor antes de excluir."
                pessoasNoSetor > 1 -> "Este setor ainda tem $pessoasNoSetor pessoas. Mova-as para outro setor antes de excluir."
                else -> null
            },
            aviso = "As tarefas deste setor passam para a empresa. Esta ação não pode ser desfeita.",
            onConfirm = {
                store.deleteSector(sector.id)
                confirmandoExclusao = false
                onDismiss()
            },
            onDismiss = { confirmandoExclusao = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupEditorDialog(
    store: PopStore,
    group: CompanyGroup,
    members: List<CompanyMember>,
    onDismiss: () -> Unit,
) {
    // Comeca da lista crua do servidor, e nao das pessoas visiveis: quem esta fora da tela (convite
    // pendente, gente de setor que este usuario nao enxerga) continua no grupo ao salvar.
    var memberIds by remember { mutableStateOf(group.memberIds) }
    var leaderId by remember { mutableStateOf(group.leaderId) }
    var confirmandoExclusao by remember { mutableStateOf(false) }
    val podeEditar = store.permissions.canEditGroups
    EntityManageDialog(
        titulo = if (podeEditar) "Editar grupo" else group.name,
        nomeInicial = group.name,
        descricaoInicial = group.description,
        podeEditar = podeEditar,
        onSalvar = { name, description -> store.updateGroup(group.id, name, description, memberIds, leaderId) },
        onExcluir = if (store.permissions.canDeleteGroups) ({ confirmandoExclusao = true }) else null,
        onDismiss = onDismiss,
        extras = {
            if (podeEditar) {
                item {
                    Text("Membros", fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        members.sortedBy { it.name.lowercase() }.forEach { pessoa ->
                            val dentro = pessoa.id in memberIds
                            FilterChip(
                                selected = dentro,
                                onClick = {
                                    if (dentro) {
                                        memberIds = memberIds - pessoa.id
                                        // O lider sempre faz parte do grupo: quem sai deixa de liderar.
                                        if (leaderId == pessoa.id) leaderId = ""
                                    } else {
                                        memberIds = memberIds + pessoa.id
                                    }
                                },
                                label = { Text(pessoa.name, fontSize = 10.sp) },
                            )
                        }
                    }
                }
                val candidatos = members.filter { it.id in memberIds }.sortedBy { it.name.lowercase() }
                if (candidatos.isNotEmpty()) {
                    item {
                        Text("Líder (opcional)", fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            candidatos.forEach { pessoa ->
                                FilterChip(
                                    selected = leaderId == pessoa.id,
                                    onClick = { leaderId = if (leaderId == pessoa.id) "" else pessoa.id },
                                    label = { Text(pessoa.name, fontSize = 10.sp) },
                                )
                            }
                        }
                    }
                }
            }
        },
    )
    if (confirmandoExclusao) {
        ConfirmEntityDeleteDialog(
            titulo = "Excluir ${group.name}?",
            bloqueio = null,
            aviso = "As tarefas deste grupo passam para a empresa. Esta ação não pode ser desfeita.",
            onConfirm = {
                store.deleteGroup(group.id)
                confirmandoExclusao = false
                onDismiss()
            },
            onDismiss = { confirmandoExclusao = false },
        )
    }
}

@Composable
private fun ConfirmEntityDeleteDialog(
    titulo: String,
    bloqueio: String?,
    aviso: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmar: String = "Excluir",
    // No convite o botao vermelho ja se chama "Cancelar convite"; um segundo "Cancelar" ao lado
    // deixaria ambiguo qual dos dois desiste.
    voltar: String = "Cancelar",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = { Text(bloqueio ?: aviso) },
        confirmButton = {
            if (bloqueio == null) {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = PopRed, contentColor = Color.White),
                ) { Text(confirmar) }
            } else {
                TextButton(onClick = onDismiss) { Text("Entendi") }
            }
        },
        dismissButton = if (bloqueio == null) ({
            TextButton(onClick = onDismiss) { Text(voltar) }
        }) else null,
    )
}

@Composable
private fun PopCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable ColumnScope.() -> Unit,
) {
    // O painel web separa cartao do fundo com --shadow-elegant. Aqui isso nao funciona: sombra
    // preta sobre fundo quase preto nao aparece. A definicao vem de um fio de contorno, que e como
    // o proprio iOS separa cartao do fundo no escuro.
    //
    // Aplicado so quando o cartao usa a cor de superficie padrao -- cartao colorido (tarefa urgente,
    // em vermelho) ja se separa sozinho, e um contorno ali so sujaria a borda.
    val isDefaultSurface = containerColor == MaterialTheme.colorScheme.surface
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
        border = if (isDefaultSurface) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), content = content)
    }
}

@Composable
private fun SectionTitle(title: String) {
    // Era negrito 16sp, do mesmo tamanho e peso do conteudo que anunciava -- entao nao anunciava
    // nada. Rotulo pequeno, apagado e com letra aberta separa as secoes por hierarquia em vez de
    // por volume, e e a convencao de lista agrupada do iOS em vez da de cabecalho do Material.
    Text(
        title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

@Composable
private fun EmptyState(title: String, detail: String) {
    PopCard {
        Text(title, fontWeight = FontWeight.Bold)
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

/**
 * Espelham a validacao do servidor para que a interface recuse antes de gastar uma ida a rede.
 * requiredText() em mobile-api.server.ts:596 compara depois de trim, e o minimo padrao e 2;
 * descricao de setor e de grupo exige 3. A expressao e a mesma de mobile-api.server.ts:809.
 */
internal fun String.hasAtLeast(minimum: Int) = trim().length >= minimum

private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

internal fun isValidEmail(value: String) = emailPattern.matches(value.trim())

private fun priorityColor(priority: Priority): Color = when (priority) {
    Priority.Low -> PopGreen
    Priority.Medium -> Color(0xFFFFB000)
    Priority.High -> PopOrange
    Priority.Urgent -> PopRed
}
