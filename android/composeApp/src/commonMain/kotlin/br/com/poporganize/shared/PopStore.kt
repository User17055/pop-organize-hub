package br.com.poporganize.shared

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import br.com.poporganize.shared.sync.*
import kotlin.math.absoluteValue
import kotlin.random.Random

class PopStore(private val platform: PopPlatformServices, private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)) {
    // As tres bandeiras sao necessarias JUNTAS, e nenhuma delas pode sair sozinha.
    //
    // `encodeDefaults = true` precisa ficar: o mobileTaskSchema tem 18 campos estritamente
    // obrigatorios (sem .optional() e sem .default()) que no ApiTask tem valor padrao --
    // description "", completed false, dueTime "", reminder "Sem lembrete", recurrenceInterval 1,
    // e mais. Sem a bandeira, toda tarefa comum omitiria essas chaves e o zod reprovaria a carga.
    //
    // `explicitNulls = false` precisa ENTRAR, e e o conserto. O ApiTask tem quatro campos
    // nulaveis -- serverId, assignmentType, assignmentTargetId, assignmentTargetLabel -- e com
    // encodeDefaults sozinho eles saiam como `null` explicito. Do outro lado os quatro sao
    // `.optional()` no zod, que aceita a chave AUSENTE e recusa `null`. Como `tasks` e um array,
    // um unico item ruim reprova a carga inteira: nenhuma tarefa sincronizava, e
    // assignmentTargetId e nulo em toda tarefa "Sem responsavel", ou seja, quase sempre.
    //
    // E o mesmo mecanismo que quebrava o login com Apple no MainViewController.kt, mas o conserto
    // ali foi o oposto -- tirar encodeDefaults -- porque a rota da Apple nao tem campo obrigatorio
    // com default. Mesma bandeira, correcao invertida em cada arquivo: por isso ha trava no
    // validador para nao copiarem a linha de um para o outro.
    //
    // Conferido rodando os tres arranjos contra kotlinx-serialization-json 1.8.1, a versao do
    // projeto, e a saida contra o schema real extraido de tasks.ts.
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    /** A ultima sincronizacao disparada, para o signOut nao revogar o token por baixo dela. */
    private var syncJob: Job? = null
    private val taskSyncMutex = Mutex()
    private val organizationMutex = Mutex()
    private var calendarZoomSaveJob: Job? = null

    var state by mutableStateOf(
        restore(),
    )
        private set

    var message by mutableStateOf("Dados salvos neste ${platform.platformName}")
        private set

    /** Verdadeiro enquanto refreshNow() esta buscando dados; alimenta o puxar-para-atualizar. */
    var syncing by mutableStateOf(false)
        private set

    val selectedCompany: CompanyWorkspace?
        get() = state.companies.firstOrNull { it.id == state.selectedCompanyId }

    val visibleTasks: List<PopTask>
        get() = when (state.workspace) {
            WorkspaceKind.Personal -> state.tasks.filter { it.workspace == WorkspaceKind.Personal }
            WorkspaceKind.Company -> state.tasks.filter {
                it.workspace == WorkspaceKind.Company && it.companyId == state.selectedCompanyId
            }
        }

    private val currentWorkspaceId: String?
        get() = if (state.workspace == WorkspaceKind.Company) state.selectedCompanyId else state.personalWorkspaceId

    val taskOrganization: TaskOrganization
        get() = currentWorkspaceId?.let { state.taskOrganizations[it] } ?: TaskOrganization()

    val taskOrganizationLoaded: Boolean
        get() = currentWorkspaceId?.let { it in state.taskOrganizationBaselines } == true

    private val calendarPreferenceKey: String
        get() = "${state.currentUser?.id ?: "guest"}:${currentWorkspaceId ?: "personal"}"

    val calendarHourlyView: Boolean
        get() = state.calendarHourlyByWorkspace[calendarPreferenceKey] ?: false

    val calendarZoom: Float
        get() = state.calendarZoomByWorkspace[calendarPreferenceKey] ?: 100f

    fun setCalendarHourlyView(value: Boolean) {
        state = state.copy(calendarHourlyByWorkspace = state.calendarHourlyByWorkspace + (calendarPreferenceKey to value))
        persist()
    }

    fun setCalendarZoom(value: Float) {
        state = state.copy(calendarZoomByWorkspace = state.calendarZoomByWorkspace +
            (calendarPreferenceKey to value.coerceIn(58f, 180f)))
        calendarZoomSaveJob?.cancel()
        calendarZoomSaveJob = scope.launch { delay(400); persist() }
    }

    fun updateTaskOrganization(next: TaskOrganization) {
        val token = state.apiToken ?: return
        val workspaceId = currentWorkspaceId ?: return
        if (!taskOrganizationLoaded) return
        state = state.copy(
            taskOrganizations = state.taskOrganizations + (workspaceId to next),
            taskOrganizationMutationIds = state.taskOrganizationMutationIds + (workspaceId to newOrganizationMutationId()),
        )
        persist()
        scope.launch { syncTaskOrganization(token, workspaceId) }
    }

    private suspend fun syncTaskOrganization(token: String, workspaceId: String) {
        try {
        organizationMutex.withLock {
            if (state.apiToken != token) return@withLock
            val base = state.taskOrganizationBaselines[workspaceId]
            val local = state.taskOrganizations[workspaceId]
            if (base != null && local != null && local != base) {
                val mutationId = state.taskOrganizationMutationIds[workspaceId] ?: newOrganizationMutationId().also { id ->
                    state = state.copy(taskOrganizationMutationIds = state.taskOrganizationMutationIds + (workspaceId to id))
                    persist()
                }
                val response = platform.apiRequest(
                    path = "task-lists", method = "PUT",
                    body = json.encodeToString(TaskOrganizationPayload(local.folders, local.lists, base,
                        TaskOrganizationSyncRequest(mutationId))),
                    token = token, workspaceId = workspaceId,
                )
                if (state.apiToken != token) return@withLock
                if (!response.successful) {
                    message = apiError(response, "Não foi possível sincronizar a organização.")
                    return@withLock
                }
                val remote = runCatching { json.decodeFromString<TaskOrganization>(response.body) }.getOrNull()
                if (remote == null) {
                    message = "Resposta inválida ao salvar a organização."
                    return@withLock
                }
                val unchanged = state.taskOrganizations[workspaceId] == local
                state = state.copy(
                    taskOrganizations = if (unchanged) state.taskOrganizations + (workspaceId to remote)
                        else state.taskOrganizations,
                    taskOrganizationBaselines = state.taskOrganizationBaselines + (workspaceId to remote),
                    taskOrganizationMutationIds = if (unchanged) state.taskOrganizationMutationIds - workspaceId
                        else state.taskOrganizationMutationIds,
                )
                persist()
                if (!unchanged) scope.launch { syncTaskOrganization(token, workspaceId) }
                return@withLock
            }
            val response = platform.apiRequest(path = "task-lists", token = token, workspaceId = workspaceId)
            if (state.apiToken != token) return@withLock
            if (!response.successful) {
                message = apiError(response, "Não foi possível carregar a organização.")
                return@withLock
            }
            val remote = runCatching { json.decodeFromString<TaskOrganization>(response.body) }.getOrNull()
                ?: return@withLock
            if (state.taskOrganizations[workspaceId] == local) {
                state = state.copy(
                    taskOrganizations = state.taskOrganizations + (workspaceId to remote),
                    taskOrganizationBaselines = state.taskOrganizationBaselines + (workspaceId to remote),
                )
                persist()
            }
        }
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (_: Exception) {
            if (state.apiToken == token) message = "Sem conexão. A organização continua salva no aparelho."
        }
    }

    /**
     * Quem pode mexer em checklist. **Quem decide e o servidor**, em `permissions.isAdmin`.
     *
     * Ate aqui esta regra era reproduzida localmente, adivinhando pelo texto do cargo, e isso
     * estava certo enquanto o servidor enforcava subtarefa do mesmo jeito. Deixou de estar: o
     * `isAdminUser` que o PUT consulta passou a reconhecer tambem quem esta em grupo de permissao
     * com todas as permissoes, e o aplicativo nao. Quem tem cargo sem "admin" no texto mas o grupo
     * cheio -- o caso comum de quem administra sem ser dono -- ficava sem marcar checklist no
     * telefone **enquanto o servidor teria aceitado**. Reproduzir a regra do outro lado e a familia
     * de bug mais cara deste repositorio; a saida e o servidor mandar o resultado pronto.
     *
     * O ramo de baixo so roda quando o campo nao veio, isto e, contra servidor anterior a ele. Ele
     * e a regra antiga inteira, inclusive o `isOwner` -- que existe porque o servidor **reescreve o
     * cargo antes de enviar**: o proprietario sai como "Proprietário" na lista de membros, enquanto
     * o cargo cru, que ele mesmo confere na escrita, continua "Administrador". Sem essa linha o
     * dono da empresa era justamente quem ficava sem editar checklist.
     */
    val isCurrentUserAdmin: Boolean
        get() {
            if (state.workspace == WorkspaceKind.Personal) return true
            permissions.isAdmin?.let { return it }
            if (permissions.isOwner) return true
            val email = state.currentUser?.email ?: return false
            // `activeMembers`, e nao `members`: um CONVITE pendente com cargo administrativo nao
            // pode conceder poder a ninguem -- ele nem tem conta ainda. Este e um caminho de
            // permissao, entao a lista tem de ser so de gente de verdade.
            return selectedCompany?.activeMembers
                ?.firstOrNull { it.email.equals(email, ignoreCase = true) }
                ?.role
                ?.contains("admin", ignoreCase = true) == true
        }

    /**
     * Permissoes do espaco ativo, como o servidor as resolveu. A interface deve consultar isto
     * antes de oferecer qualquer acao de escrita: sem sessao nao ha permissao nenhuma, e no modo
     * convidado so existe o espaco pessoal local.
     */
    val permissions: WorkspacePermissions
        get() = when {
            state.guestMode -> WorkspacePermissions(canCreateTasks = true)
            state.apiToken.isNullOrBlank() -> WorkspacePermissions()
            state.workspace == WorkspaceKind.Company -> selectedCompany?.permissions
                ?: WorkspacePermissions()
            else -> state.personalPermissions
        }

    init {
        publishNotifications()
    }

    fun finishOnboarding() = update { copy(onboardingComplete = true) }

    fun continueAsGuest() = update {
        copy(guestMode = true, currentUser = null, workspace = WorkspaceKind.Personal)
    }

    fun signIn(user: UserProfile, token: String) {
        update(sync = false) {
            val cached = if (currentUser?.id == user.id) OfflineTaskChanges(
                tasks, taskSyncBaselines, pendingTaskDeletionsByWorkspace, syncRecoveryTasks,
                taskOrganizations, taskOrganizationBaselines, taskOrganizationMutationIds,
            ) else offlineAccounts[user.id]
            copy(currentUser = user, guestMode = false, apiToken = token,
                tasks = cached?.tasks ?: if (guestMode && currentUser == null) tasks else emptyList(), taskSyncBaselines = cached?.baselines.orEmpty(), lastRemoteTasks = emptyMap(),
                pendingTaskDeletionsByWorkspace = cached?.deletions.orEmpty(),
                syncRecoveryTasks = cached?.recovery.orEmpty(), pendingDeletedServerIds = emptyList(),
                taskOrganizations = cached?.organizations.orEmpty(),
                taskOrganizationBaselines = cached?.organizationBaselines.orEmpty(),
                taskOrganizationMutationIds = cached?.organizationMutationIds.orEmpty())
        }
        scope.launch { refreshFromServer() }
    }

    fun signOut() {
        // Sair precisa encerrar a sessao no servidor tambem. Antes isto so limpava o estado local,
        // e o token seguia valido para sempre do outro lado -- quem tivesse copiado o token de um
        // aparelho perdido continuava com acesso, e nao havia como cortar sem apagar a conta.
        //
        // Melhor esforco, de proposito: o estado local e limpo mesmo se a chamada falhar. Prender
        // alguem dentro do aplicativo porque a rede caiu seria pior do que uma sessao orfa no
        // servidor, e o token local ja vai embora aqui de qualquer forma.
        val token = state.apiToken
        if (!token.isNullOrBlank()) {
            // Espera a sincronizacao que ja estava no ar antes de revogar o token.
            //
            // `update(sync = true)` dispara syncTasks() e devolve o controle na hora. Quem
            // concluia uma tarefa e tocava "Sair" no segundo seguinte tinha duas corrotinas na
            // fila: o PUT carrega a lista visivel inteira, o logout precisa de um round-trip
            // curto. Chegando primeiro, o logout apagava a sessao e o PUT voltava 401 -- e o
            // estado local ja tinha sido limpo aqui embaixo, entao a conclusao nao sobrava em
            // lugar nenhum. Antes de este PR existir o token continuava valido e o PUT completava,
            // ou seja, foi regressao introduzida junto com o logout.
            //
            // O `join` nao prende ninguem: isto ja roda fora da thread da interface, e a tela de
            // login aparece assim que o update() abaixo executa, sem esperar por nada disto.
            val pendente = syncJob
            scope.launch {
                runCatching { pendente?.join() }
                runCatching { platform.apiRequest(path = "auth/logout", method = "POST", token = token) }
            }
        }
        update {
            copy(
                offlineAccounts = currentUser?.id?.let { id -> offlineAccounts + (id to OfflineTaskChanges(
                    tasks, taskSyncBaselines, pendingTaskDeletionsByWorkspace, syncRecoveryTasks,
                    taskOrganizations, taskOrganizationBaselines, taskOrganizationMutationIds,
                )) } ?: offlineAccounts,
                taskSyncBaselines = emptyMap(), lastRemoteTasks = emptyMap(), pendingTaskDeletionsByWorkspace = emptyMap(), syncRecoveryTasks = emptyList(),
                currentUser = null,
                guestMode = false,
                workspace = WorkspaceKind.Personal,
                selectedCompanyId = null,
                personalWorkspaceId = null,
                apiToken = null,
                companies = emptyList(),
                tasks = emptyList(),
                pendingDeletedServerIds = emptyList(),
                taskOrganizations = emptyMap(),
                taskOrganizationBaselines = emptyMap(),
                taskOrganizationMutationIds = emptyMap(),
            )
        }
    }

    fun setTheme(theme: PopThemeMode) = update { copy(theme = theme) }

    fun selectPersonal() {
        update(sync = false) { copy(workspace = WorkspaceKind.Personal) }
        scope.launch { refreshTasks() }
    }

    fun selectCompany(companyId: String) {
        update(sync = false) { copy(workspace = WorkspaceKind.Company, selectedCompanyId = companyId) }
        scope.launch { refreshTasks() }
    }

    fun createCompany(name: String, description: String) {
        if (state.companies.size >= 3) return
        val token = state.apiToken ?: return
        scope.launch {
            val body = """{"action":"createCompany","name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())}}"""
            val response = platform.apiRequest(path = "workspaces", method = "POST", body = body, token = token)
            if (response.successful) {
                refreshFromServer()
                message = "Empresa criada."
            } else {
                message = apiError(response, "Não foi possível criar a empresa.")
            }
        }
    }

    fun addTask(
        title: String,
        description: String,
        dueDate: String,
        dueTime: String,
        priority: Priority,
        assignment: AssignmentTarget,
        checklistTitles: List<String> = emptyList(),
        recurrence: RecurrenceKind = RecurrenceKind.None,
        // Os dias marcados no editor, com os codigos do fio (`CODIGOS_DOS_DIAS`). Ver `detalheDosDias`.
        diasDaRepeticao: Collection<String> = emptyList(),
        /**
         * Nomes de quem responde pela tarefa, DENTRO do alvo.
         *
         * Um alvo de setor com responsavel escolhido e a combinacao que faltava: a tarefa continua
         * aparecendo no setor, e alguem de dentro dele responde por ela. Nome, e nao id, porque
         * nome e o que o fio carrega -- o servidor resolve com
         * `employees.find(name === assignee || email === assignee)`.
         */
        responsaveis: List<String> = emptyList(),
        // Texto, como no fio: ver `TaskSchedule.kt`. O lembrete e pessoal (o servidor guarda um por
        // pessoa) e a duracao vai no formato que o `parseTaskDuration` do servidor le.
        reminder: String = SEM_LEMBRETE,
        duration: String = SEM_DURACAO,
        attachment: PickedAttachment? = null,
    ) {
        val taskId = newId("task")
        // Teto de TRES, e ele e rigido do outro lado: o schema movel tem `.max(3)` em `assignees`
        // e, como `tasks` e um array, quatro nomes reprovam a CARGA TODA -- nada sincroniza, nao
        // so a tarefa errada. O servidor tambem corta em tres na leitura, entao o quarto nome
        // nunca voltaria de qualquer forma.
        val encarregados = responsaveis.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(3)
        val task = PopTask(
            id = taskId,
            title = title.trim(),
            description = description.trim(),
            dueDate = dueDate.ifBlank { todayIso() },
            dueTime = dueTime.trim(),
            priority = priority,
            workspace = state.workspace,
            companyId = state.selectedCompanyId.takeIf { state.workspace == WorkspaceKind.Company },
            assignment = assignment,
            // NULO quando ninguem foi escolhido, e NUNCA lista vazia.
            //
            // O servidor faz `Array.isArray(item.assignees) ? item.assignees : [item.assignee]`, e
            // `Array.isArray([])` e TRUE -- mandar lista vazia entraria no primeiro ramo com zero
            // nomes e gravaria `responsibleIds = []`, apagando responsavel em vez de nao mexer.
            // Com nulo e `explicitNulls = false` a chave sai do JSON, o `.optional()` do zod
            // aceita a ausencia, e o servidor cai no ramo de tras.
            assignees = encarregados.takeIf { it.isNotEmpty() },
            // Espelha o que o servidor produz na LEITURA (`assignees.join(", ")`), para os dois
            // campos nao se contradizerem na ida e na volta.
            assignee = encarregados.joinToString(", "),
            createdBy = state.currentUser?.name.orEmpty(),
            // O servidor grava `assignedById = account.id` na criacao; espelhar aqui faz a tarefa
            // nova cair no filtro "Empresa" antes da primeira sincronizacao.
            assignedById = state.currentUser?.id.orEmpty(),
            checklist = if (isCurrentUserAdmin) {
                checklistTitles.filter { it.isNotBlank() }.map {
                    ChecklistItem(id = newId("check"), title = it.trim())
                }
            } else {
                emptyList()
            },
            recurrence = recurrence,
            // Sem preencher a regra crua aqui, a tarefa nasceria com o default "Nao repetir" e o
            // servidor descartaria a recorrencia que o usuario acabou de escolher.
            recurrenceRule = recurrence.toServerRule(),
            recurrenceDetail = detalheDosDias(recurrence, diasDaRepeticao),
            recurrenceSeriesId = taskId.takeIf { recurrence != RecurrenceKind.None },
            // Os tetos do schema movel (`max(200)` e `max(100)`): acima, a carga inteira e recusada.
            reminder = reminder.trim().take(200),
            duration = duration.trim().take(100),
            attachmentName = attachment?.name.orEmpty().take(500),
            attachmentMimeType = attachment?.mimeType.orEmpty().take(200),
            attachmentData = attachment?.encodedData.orEmpty(),
        )
        update { copy(tasks = listOf(task) + tasks) }
        platform.playActionSound()
    }

    /**
     * Grava a edicao de uma tarefa que ja existe.
     *
     * A sincronizacao reenvia a tarefa inteira, entao o que nao foi tocado aqui segue igual. Alvo,
     * responsaveis e recorrencia so mudam com a permissao de cada um, a mesma que o servidor confere
     * ao gravar. `novaRecorrencia` nulo quer dizer "nao mexeu": a regra crua do cofre volta intacta,
     * inclusive a "Personalizada" que o enum nao representa.
     */
    fun editTask(
        taskId: String,
        title: String,
        description: String,
        dueDate: String,
        dueTime: String,
        priority: Priority,
        assignment: AssignmentTarget,
        checklistLines: List<String>,
        novaRecorrencia: RecurrenceKind?,
        responsaveis: List<String>,
        escopoDaData: String? = null,
        // Os dias da regra nova; so contam junto com `novaRecorrencia`.
        novosDias: Collection<String> = emptyList(),
        // Nulo = nao mexeu, e o valor atual volta intacto.
        reminder: String? = null,
        duration: String? = null,
        attachment: PickedAttachment? = null,
        removeAttachment: Boolean = false,
    ) {
        val alvo = state.tasks.firstOrNull { it.id == taskId } ?: return
        if (!alvo.canEdit) return
        val podeMudarChecklist = isCurrentUserAdmin
        update {
            copy(
                tasks = tasks.map { task ->
                    if (task.id != taskId) {
                        task
                    } else {
                        task.comEdicao(
                            title, description, dueDate, dueTime, priority, assignment,
                            if (podeMudarChecklist) checklistLines else null,
                            novaRecorrencia, novosDias, responsaveis, escopoDaData,
                        ).let { editada ->
                            editada.copy(
                                reminder = reminder?.trim()?.take(200) ?: editada.reminder,
                                duration = duration?.trim()?.take(100) ?: editada.duration,
                                attachmentName = if (removeAttachment) "" else attachment?.name?.take(500) ?: editada.attachmentName,
                                attachmentUri = if (removeAttachment || attachment != null) "" else editada.attachmentUri,
                                attachmentMimeType = if (removeAttachment) "" else attachment?.mimeType?.take(200) ?: editada.attachmentMimeType,
                                attachmentData = if (removeAttachment) "" else attachment?.encodedData ?: editada.attachmentData,
                            )
                        }
                    }
                },
            )
        }
        platform.playActionSound()
    }

    fun toggleTask(taskId: String) {
        val alvo = state.tasks.firstOrNull { it.id == taskId } ?: return
        // Cancelada ("nao sera feita", F11) se reabre pela justificativa, que grava o comentario
        // automatico. Marcar como concluida por aqui contornaria isso.
        if (alvo.canceled) {
            message = "Tarefa cancelada. Para retomá-la, abra a tarefa e toque em Reabrir."
            return
        }
        // Concluir atividade FUTURA sem a permissao exclusiva do Administrador e recusado pelo
        // servidor -- e uma recusa nao pode derrubar a carga INTEIRA por causa de um item errado.
        // O toque errado na agenda custava a sincronizacao do aparelho inteiro ate alguem perceber.
        //
        // A fonte fiel seria o flag `canComplete`, que o servidor ja manda e o app ignora. Le-lo
        // exige campo novo no ApiTask, e ISSO E PERIGOSO HOJE: o `json` daqui usa
        // `encodeDefaults = true` -- que e obrigatorio, porque o schema movel tem 18 campos
        // estritamente exigidos que no ApiTask tem valor padrao -- entao todo campo novo passa a
        // ser enviado sempre, com o proprio padrao. Foi assim que `recurrenceTimes` travou tudo do
        // lado do servidor. Quando o schema do servidor for afrouxado, trocar esta regra pelo flag.
        if (!alvo.completed && tarefaFutura(alvo) && !alvo.canCompleteAnytime) {
            message = "Somente o administrador pode concluir uma atividade antes da data."
            return
        }
        update { copy(tasks = tasks.map { if (it.id == taskId) it.copy(completed = !it.completed) else it }) }
        platform.playActionSound()
    }

    fun deleteTask(taskId: String) {
        update {
            val removed = tasks.firstOrNull { it.id == taskId }
            copy(
                tasks = tasks.filterNot { it.id == taskId },
                pendingTaskDeletionsByWorkspace = removed?.serverId?.let { id ->
                    val workspaceId = if (removed.workspace == WorkspaceKind.Company) removed.companyId else personalWorkspaceId
                    if (workspaceId == null) pendingTaskDeletionsByWorkspace else pendingTaskDeletionsByWorkspace +
                        (workspaceId to (pendingTaskDeletionsByWorkspace[workspaceId].orEmpty() + id).distinct())
                } ?: pendingTaskDeletionsByWorkspace,
            )
        }
        platform.playActionSound()
    }

    fun toggleChecklistItem(taskId: String, itemId: String) {
        if (!isCurrentUserAdmin) return
        update {
            copy(
                tasks = tasks.map { task ->
                    if (task.id != taskId) task
                    else task.copy(
                        checklist = task.checklist.map { item ->
                            if (item.id == itemId) item.copy(done = !item.done) else item
                        },
                    )
                },
            )
        }
        platform.playActionSound()
    }

    /**
     * Reatribuir mexe em ONDE a tarefa mora, e so mexe em QUEM responde quando o novo destino e
     * uma pessoa.
     *
     * O servidor guarda os dois separados -- `task.target` e `task.responsibleIds` -- e e por isso
     * que uma tarefa pode viver no setor Comercial tendo a Ana como responsavel. Mover para um
     * setor, um grupo ou a empresa **preserva** os responsaveis: mudar de lugar nao e motivo para
     * apagar quem estava encarregado, e o app nao deve destruir o que nao sabe exibir.
     *
     * Mover para uma pessoa e o unico caso em que a resposta e obvia: quem responde passa a ser
     * ela. O nome vai nos dois campos porque o `assignees` tem precedencia no servidor -- deixar o
     * antigo ali faria a lista antiga vencer o alvo novo.
     */
    fun moveTask(taskId: String, assignment: AssignmentTarget) {
        update {
            copy(
                tasks = tasks.map { task ->
                    when {
                        task.id != taskId -> task
                        assignment.kind == AssignmentKind.Person -> task.copy(
                            assignment = assignment,
                            assignee = assignment.label,
                            assignees = listOf(assignment.label),
                        )
                        else -> task.copy(assignment = assignment)
                    }
                },
            )
        }
        platform.playActionSound()
    }

    /** Reordena a lista visivel sem mudar o destino nem os dados da tarefa. */
    fun reorderTask(taskId: String, targetId: String, placeAfter: Boolean) {
        if (taskId == targetId) return
        update {
            val ordered = tasks.toMutableList()
            val sourceIndex = ordered.indexOfFirst { it.id == taskId }
            if (sourceIndex < 0) return@update this
            val source = ordered.removeAt(sourceIndex)
            val targetIndex = ordered.indexOfFirst { it.id == targetId }
            if (targetIndex < 0) return@update this
            ordered.add(if (placeAfter) targetIndex + 1 else targetIndex, source)
            copy(tasks = ordered)
        }
    }

    /**
     * Exclui TODAS as ocorrencias da mesma serie.
     *
     * "Somente esta data" nao precisa de funcao propria: `deleteTask` basta, porque desde 04/09 o
     * servidor registra a data excluida nas linhas que sobram da serie ao apagar uma ocorrencia.
     * Antes disso o `materializeRecurringTasks` recriava a linha apagada na chamada seguinte, e
     * por isso as duas exclusoes ficaram desligadas do build 9 ate agora.
     *
     * O agrupamento e por `recurrenceSeriesId`, que o servidor passou a mandar na mesma data como
     * `recurrenceParentId ?: id`. Antes ele era sempre nulo em tarefa vinda do servidor, e "toda a
     * recorrencia" casava exatamente UMA linha.
     *
     * NAO avancar `dueDate` aqui, nem em lugar nenhum: o PUT faz `existing.dueDate = item.dueDate`
     * e ADOTA o que o aparelho manda. Era assim que a serie saia de fase de forma permanente,
     * tambem para o Android e para o painel.
     */
    fun deleteTaskSeries(taskId: String) {
        update {
            val alvo = tasks.firstOrNull { it.id == taskId } ?: return@update this
            val serie = alvo.recurrenceSeriesId
            val removidas =
                if (serie == null) listOf(alvo) else tasks.filter { it.recurrenceSeriesId == serie && it.workspace == alvo.workspace && it.companyId == alvo.companyId }
            val ids = removidas.map { it.id }.toSet()
            copy(
                tasks = tasks.filterNot { it.id in ids },
                pendingTaskDeletionsByWorkspace = (if (alvo.workspace == WorkspaceKind.Company) alvo.companyId else personalWorkspaceId)?.let { workspaceId ->
                    pendingTaskDeletionsByWorkspace + (workspaceId to (pendingTaskDeletionsByWorkspace[workspaceId].orEmpty() + removidas.mapNotNull { it.serverId }).distinct())
                } ?: pendingTaskDeletionsByWorkspace,
            )
        }
        platform.playActionSound()
    }

    // `deleteRecurringOccurrence` e `nextRecurrenceDate` continuam REMOVIDAS. A primeira virou o
    // `deleteTask` comum, agora que o servidor registra a exclusao; a segunda avancava data
    // localmente, que e exatamente o que nao se pode fazer.
    //
    // O QUE MUDOU EM 04/09, porque este comentario dizia o contrario ate entao: o contrato movel
    // passou a trazer `recurrenceSeriesId` e `recurrenceExcludedDates`, e o servidor passou a
    // registrar sozinho a data excluida nas linhas que sobram da serie quando uma ocorrencia e
    // apagada pelo endpoint movel. Ou seja, o `materializeRecurringTasks` nao recria mais o que o
    // app apagou, e o app nao precisa marcar nada -- so apagar.
    //
    // O que continua valendo, e por isso a segunda funcao nao volta: avancar `dueDate` localmente
    // tirava a serie de fase de forma permanente, tambem para o Android e o painel. Desde 08/09 o
    // servidor tambem se defende disso (nao adota data de ocorrencia materializada), mas a regra
    // aqui e a mesma: NENHUM caminho do app mexe na data de uma ocorrencia.

    // O setor vem do dialogo (F7). Ate o build 20 era sempre o primeiro da lista, e a pessoa caia
    // num setor que ninguem escolheu. Nulo continua caindo no primeiro, para nao travar o convite.
    fun addMember(
        name: String,
        email: String,
        role: String,
        sectorId: String? = null,
        groupIds: List<String> = emptyList(),
        permissionGroupId: String = "",
        canCreateTasks: Boolean = true,
    ) {
        val sectorId = sectorId ?: selectedCompany?.sectors?.firstOrNull()?.id
        if (sectorId == null) {
            message = "Cadastre um setor no painel web antes de convidar uma pessoa."
            return
        }
        mutateWorkspace(
            """{"action":"inviteEmployee","name":${json.encodeToString(name.trim())},"email":${json.encodeToString(email.trim())},"role":${json.encodeToString(role.trim())},"departmentId":${json.encodeToString(sectorId)},"groupIds":${json.encodeToString(groupIds)},"permissionGroupId":${json.encodeToString(permissionGroupId)},"canCreateTasks":$canCreateTasks}""",
            "Convite enviado.",
        )
    }

    // O mesmo `removeEmployee` que o Android usa: com o id de um convite o servidor passa pelo
    // `removeInvitation`, que tambem solta as tarefas atribuidas ao convidado (alvo pessoal vai para
    // a empresa, responsavel e revisor saem). Permissao: `manage.employees`, a mesma de convidar.
    fun cancelInvitation(invitationId: String) = mutateWorkspace(
        """{"action":"removeEmployee","employeeId":${json.encodeToString(invitationId)}}""",
        "Convite cancelado.",
    )

    /**
     * Troca setor e funcao de uma pessoa (F7). O `updateEmployee` reescreve os grupos com o que
     * receber e, sem a lista, tira a pessoa de TODOS -- entao os grupos vao de volta exatamente
     * como o servidor mandou. Sem essa lista (servidor antigo) a troca nao e feita.
     * `permissionGroupId` e `canCreateTasks` ficam de fora de proposito: ausentes, o servidor nao
     * mexe neles.
     */
    fun updateMember(member: CompanyMember, sectorId: String, role: String) {
        val grupos = member.groupIds
        if (grupos == null) {
            message = "Atualize o servidor para trocar o setor pelo aplicativo."
            return
        }
        mutateWorkspace(
            """{"action":"updateEmployee","employeeId":${json.encodeToString(member.id)},"departmentId":${json.encodeToString(sectorId)},"role":${json.encodeToString(role.trim())},"groupIds":${json.encodeToString(grupos)}}""",
            "Pessoa atualizada.",
        )
    }

    fun updateMemberFull(
        member: CompanyMember,
        sectorId: String,
        role: String,
        groupIds: List<String>,
        permissionGroupId: String,
        canCreateTasks: Boolean,
    ) = mutateWorkspace(
        """{"action":"updateEmployee","employeeId":${json.encodeToString(member.id)},"departmentId":${json.encodeToString(sectorId)},"role":${json.encodeToString(role.trim())},"groupIds":${json.encodeToString(groupIds)},"permissionGroupId":${json.encodeToString(permissionGroupId)},"canCreateTasks":$canCreateTasks}""",
        "Pessoa atualizada.",
    )

    fun removeMember(memberId: String) = mutateWorkspace(
        """{"action":"removeEmployee","employeeId":${json.encodeToString(memberId)}}""",
        "Pessoa removida.",
    )

    fun resendInvitation(invitationId: String) = mutateWorkspace(
        """{"action":"resendInvitation","invitationId":${json.encodeToString(invitationId)}}""",
        "Convite reenviado.",
    )

    fun savePermissionGroup(
        groupId: String?,
        name: String,
        description: String,
        permissions: List<String>,
        memberIds: List<String>,
    ) = mutateWorkspace(
        """{"action":"${if (groupId == null) "createPermissionGroup" else "updatePermissionGroup"}","id":${json.encodeToString(groupId.orEmpty())},"name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())},"permissions":${json.encodeToString(permissions)},"memberIds":${json.encodeToString(memberIds)}}""",
        if (groupId == null) "Grupo de permissão criado." else "Grupo de permissão atualizado.",
    )

    fun deletePermissionGroup(groupId: String) = mutateWorkspace(
        """{"action":"deletePermissionGroup","id":${json.encodeToString(groupId)}}""",
        "Grupo de permissão excluído.",
    )

    fun addSector(name: String, description: String) = mutateWorkspace(
        """{"action":"createDepartment","name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())}}""",
        "Setor criado.",
    )

    fun addGroup(name: String, description: String) = mutateWorkspace(
        """{"action":"createGroup","name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())}}""",
        "Grupo criado.",
    )

    // `acesso` (F7): modo do gestor e setores escolhidos, so quando mudou. Nulo = o servidor nao
    // mexe no acesso, e uma edicao de nome nao sobrescreve o que outra pessoa gravou no painel.
    fun updateSector(
        sectorId: String,
        name: String,
        description: String,
        managerId: String?,
        acesso: Pair<String, List<String>>? = null,
    ) {
        val gestor = managerId?.let { ""","managerId":${json.encodeToString(it)}""" }.orEmpty()
        val modo = acesso?.let { (mode, setores) ->
            ""","managerAccessMode":${json.encodeToString(mode)},"managerVisibleDepartmentIds":${json.encodeToString(setores)}"""
        }.orEmpty()
        mutateWorkspace(
            """{"action":"updateDepartment","id":${json.encodeToString(sectorId)},"name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())}$gestor$modo}""",
            "Setor atualizado.",
        )
    }

    fun deleteSector(sectorId: String) = mutateWorkspace(
        """{"action":"deleteDepartment","id":${json.encodeToString(sectorId)}}""",
        "Setor excluído.",
    )

    fun updateGroup(groupId: String, name: String, description: String, memberIds: List<String>, leaderId: String) = mutateWorkspace(
        """{"action":"updateGroup","id":${json.encodeToString(groupId)},"name":${json.encodeToString(name.trim())},"description":${json.encodeToString(description.trim())},"memberIds":${json.encodeToString(memberIds)},"leaderId":${json.encodeToString(leaderId)}}""",
        "Grupo atualizado.",
    )

    fun deleteGroup(groupId: String) = mutateWorkspace(
        """{"action":"deleteGroup","id":${json.encodeToString(groupId)}}""",
        "Grupo excluído.",
    )

    fun updateMessage(value: String) {
        message = value
    }

    private fun updateSelectedCompany(transform: (CompanyWorkspace) -> CompanyWorkspace) {
        val selectedId = state.selectedCompanyId ?: return
        update { copy(companies = companies.map { if (it.id == selectedId) transform(it) else it }) }
    }

    private fun mutateWorkspace(body: String, successMessage: String) {
        val token = state.apiToken ?: return
        val workspaceId = state.selectedCompanyId ?: return
        scope.launch {
            val response = platform.apiRequest(
                path = "workspaces",
                method = "POST",
                body = body,
                token = token,
                workspaceId = workspaceId,
            )
            if (response.successful) {
                refreshFromServer()
                message = successMessage
            } else {
                message = apiError(response, "Não foi possível salvar o cadastro.")
            }
        }
    }

    private fun update(sync: Boolean = true, transform: PopState.() -> PopState) {
        state = state.transform()
        platform.saveState(json.encodeToString(state))
        publishNotifications()
        // A referencia fica guardada para o signOut poder esperar por ela. Ver o comentario la.
        if (sync && !state.apiToken.isNullOrBlank()) {
            val token = state.apiToken!!
            val kind = state.workspace
            val companyId = state.selectedCompanyId.takeIf { kind == WorkspaceKind.Company }
            val workspaceId = if (kind == WorkspaceKind.Company) companyId else state.personalWorkspaceId
            if (workspaceId != null) syncJob = scope.launch { syncTasks(token, kind, companyId, workspaceId) }
        }
    }

    private fun publishNotifications() {
        if (state.currentUser != null || state.guestMode) {
            // Cancelada nao sera feita: nao lembra dela (F11).
            platform.updateNotifications(state.tasks.filterNot { it.canceled }, state.currentUser?.firstName ?: "você")
        } else {
            platform.updateNotifications(emptyList(), "")
        }
    }

    private fun restore(): PopState {
        val saved = platform.loadState()
        if (!saved.isNullOrBlank()) {
            runCatching { json.decodeFromString<PopState>(saved) }.getOrNull()?.let { restored ->
                // Older queues had no workspace ownership. Do not send them to whichever space
                // happens to be selected after a restart; preserve the tasks for review instead.
                return if (restored.pendingDeletedServerIds.isEmpty()) restored else restored.copy(
                    pendingDeletedServerIds = emptyList(), syncRecoveryTasks = (restored.syncRecoveryTasks + restored.tasks).distinctBy { it.id })
            }
        }
        return PopState(
            tasks = listOf(
                PopTask(newId("task"), "Planejar minha semana", "Revisar prioridades e organizar os próximos dias.", todayIso(), priority = Priority.High),
                PopTask(newId("task"), "Organizar documentos", "Separar os documentos importantes.", todayIso(), priority = Priority.Medium),
            ),
        )
    }

    suspend fun requestEmailCode(email: String): String? {
        val response = platform.apiRequest(
            path = "auth/email/request-code",
            method = "POST",
            body = "{\"email\":${json.encodeToString(email.trim().lowercase())}}",
        )
        if (!response.successful) {
            return runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                ?: "Não foi possível enviar o código."
        }
        return null
    }

    suspend fun verifyEmailCode(email: String, code: String): String? {
        val response = platform.apiRequest(
            path = "auth/email/verify-code",
            method = "POST",
            body = "{\"email\":${json.encodeToString(email.trim().lowercase())},\"code\":${json.encodeToString(code)}}",
        )
        if (!response.successful) {
            return runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                ?: "Não foi possível confirmar o código."
        }
        val session = runCatching { json.decodeFromString<ApiSession>(response.body) }.getOrNull()
            ?: return "O servidor retornou uma sessão inválida."
        signIn(
            UserProfile(session.user.id, session.user.name, session.user.email, session.user.photoUrl),
            session.token,
        )
        return null
    }

    suspend fun completeSignIn(result: AuthResult): String? = when (result) {
        is AuthResult.Success -> {
            signIn(result.user, result.token)
            null
        }
        is AuthResult.Failure -> result.message
        AuthResult.Cancelled -> "Login cancelado"
    }

    suspend fun updateProfilePhoto(dataUrl: String): String? {
        val token = state.apiToken ?: return "Entre na conta para alterar a foto."
        val response = platform.apiRequest(path = "account", method = "PUT",
            body = "{\"avatar\":${json.encodeToString(dataUrl)}}", token = token)
        if (!response.successful) {
            return runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                ?: "Não foi possível atualizar a foto."
        }
        val user = runCatching { json.decodeFromString<ApiAccountResponse>(response.body).user }.getOrNull()
            ?: return "O servidor retornou uma conta inválida."
        update(sync = false) { copy(currentUser = currentUser?.copy(avatarUrl = user.photoUrl)) }
        return null
    }

    suspend fun deleteAccount(): String? {
        val token = state.apiToken ?: return "Entre na conta antes de solicitar a exclusão."
        val response = platform.apiRequest(path = "account", method = "DELETE", token = token)
        if (!response.successful) {
            return runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                ?: "Não foi possível excluir a conta."
        }
        signOut()
        message = "Conta excluída."
        return null
    }

    /**
     * Recarrega espacos e tarefas sem exigir um escopo de corrotina de quem chama. Usado ao voltar
     * do segundo plano e no puxar-para-atualizar: ate agora o unico refresh acontecia no login, e
     * quem editasse pelo painel web nao via a mudanca no iPhone ate sair e entrar de novo.
     */
    fun refreshNow() {
        if (state.apiToken.isNullOrBlank() || syncing) return
        syncing = true
        scope.launch {
            try {
                refreshFromServer()
            } finally {
                syncing = false
            }
        }
    }

    suspend fun refreshFromServer() {
        val token = state.apiToken ?: return
        val response = platform.apiRequest(path = "workspaces", token = token)
        if (!response.successful) {
            message = runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull()
                ?: "Falha ao carregar seus espaços."
            return
        }
        val remote = runCatching {
            require(json.parseToJsonElement(response.body).jsonObject["workspaces"] is JsonArray)
            json.decodeFromString<ApiWorkspaceResponse>(response.body)
        }.getOrNull()
            ?: return
        val personalId = remote.workspaces.firstOrNull { it.kind == "personal" }?.id
        val companies = remote.workspaces.filter { it.kind == "company" }.map { workspace ->
            CompanyWorkspace(
                id = workspace.id,
                name = workspace.name,
                description = workspace.description,
                members = workspace.employees.map { employee ->
                    CompanyMember(
                        id = employee.id,
                        name = employee.name,
                        email = employee.email,
                        role = employee.role,
                        sectorId = employee.sectorId.ifBlank { null },
                        pending = employee.pending,
                        groupIds = employee.groupIds,
                        isOwner = employee.isOwner,
                        permissionGroupId = employee.permissionGroupId,
                        canCreateTasks = employee.canCreateTasks,
                    )
                },
                sectors = workspace.sectors,
                groups = workspace.groups,
                permissionGroups = workspace.permissionGroups,
                permissions = workspace.toPermissions(),
            )
        }
        // O logout pode ter acontecido enquanto esta resposta viajava. Sem esta guarda, o copy
        // abaixo repovoa `companies` e `personalWorkspaceId` numa sessao ja encerrada, e o
        // `persist()` da linha seguinte GRAVA EM DISCO os nomes das empresas, os e-mails dos
        // funcionarios e os setores da conta anterior -- num aparelho que pode ser compartilhado.
        //
        // O conserto do signOut (fazer o logout esperar o syncJob) nao cobria isto: o
        // refreshFromServer e disparado por outros quatro caminhos e NAO e rastreado pelo syncJob.
        // Comparar o token e mais preciso do que testar se ele existe: pega tambem a troca de
        // conta, em que a resposta da conta antiga chegaria com uma sessao nova ja aberta.
        if (state.apiToken != token) return
        state = state.copy(
            personalWorkspaceId = personalId,
            personalPermissions = remote.workspaces.firstOrNull { it.kind == "personal" }
                ?.toPermissions()
                ?: state.personalPermissions,
            companies = companies,
            selectedCompanyId = state.selectedCompanyId?.takeIf { id -> companies.any { it.id == id } },
            workspace = if (state.workspace == WorkspaceKind.Company && companies.isEmpty()) WorkspaceKind.Personal else state.workspace,
        )
        persist()
        refreshTasks()
    }

    fun syncReviewTasks(): List<PopTask> {
        val kind = state.workspace
        val companyId = state.selectedCompanyId.takeIf { kind == WorkspaceKind.Company }
        val id = if (kind == WorkspaceKind.Company) companyId else state.personalWorkspaceId
        val wire = TaskSyncWire(json) { it.toPopTask(kind, companyId).toApiTask() }
        val base = state.taskSyncBaselines[id].orEmpty().associateBy { it.serverId }
        val remote = state.lastRemoteTasks[id].orEmpty()
        val dirty = scopeTasks(kind, companyId).filter { task -> task.serverId.isNullOrBlank() ||
            base[task.serverId]?.let { wire.mutation(it, task.toApiTask()) != null } == true }
        val deleted = remote.filter { it.serverId in state.pendingTaskDeletionsByWorkspace[id].orEmpty() }.map { it.toPopTask(kind, companyId) }
        val recovered = state.syncRecoveryTasks.filter { it.workspace == kind && (kind == WorkspaceKind.Personal || it.companyId == companyId) }
        return (dirty + deleted + recovered).distinctBy { json.encodeToString(it) }
    }

    fun remoteReviewTask(task: PopTask): PopTask? {
        val id = if (task.workspace == WorkspaceKind.Company) task.companyId else state.personalWorkspaceId
        return state.lastRemoteTasks[id]?.firstOrNull { it.serverId == task.serverId }?.toPopTask(task.workspace, task.companyId)
    }

    fun resolveSyncTask(local: PopTask, useLocal: Boolean) {
        val token = state.apiToken ?: return
        val kind = local.workspace
        val companyId = local.companyId.takeIf { kind == WorkspaceKind.Company }
        val id = (if (kind == WorkspaceKind.Company) companyId else state.personalWorkspaceId) ?: return
        scope.launch {
            taskSyncMutex.withLock {
                if (state.apiToken != token) return@withLock
                val remote = state.lastRemoteTasks[id]?.firstOrNull { it.serverId == local.serverId }
                val wire = TaskSyncWire(json) { it.toPopTask(kind, companyId).toApiTask() }
                val chosen = if (!useLocal) remote?.toPopTask(kind, companyId)
                    else if (remote != null) wire.reconcile(remote, local.toApiTask(), remote).first.toPopTask(kind, companyId)
                    else {
                        val allowed = if (kind == WorkspaceKind.Personal) state.personalPermissions.canCreateTasks else state.companies.firstOrNull { it.id == id }?.permissions?.canCreateTasks == true
                        if (!allowed) { message = "Seu acesso não permite criar tarefas neste espaço."; return@withLock }
                        local.copy(id = newId("task"), serverId = null, clientId = "")
                    }
                state = state.copy(
                    tasks = state.tasks.filterNot { it.workspace == kind && it.companyId == companyId && (it.id == local.id || !it.serverId.isNullOrBlank() && it.serverId == local.serverId) } + listOfNotNull(chosen),
                    taskSyncBaselines = state.taskSyncBaselines + (id to (state.taskSyncBaselines[id].orEmpty().filterNot { it.serverId == local.serverId } + listOfNotNull(remote))),
                    pendingTaskDeletionsByWorkspace = state.pendingTaskDeletionsByWorkspace + (id to state.pendingTaskDeletionsByWorkspace[id].orEmpty().filterNot { it == local.serverId }),
                    syncRecoveryTasks = state.syncRecoveryTasks.filterNot { it.workspace == kind && it.companyId == companyId && it.id == local.id },
                )
                persist()
            }
            syncTasks(token, kind, companyId, id)
        }
    }

    private fun scopeTasks(kind: WorkspaceKind, companyId: String?) = state.tasks.filter {
        it.workspace == kind && (kind == WorkspaceKind.Personal || it.companyId == companyId)
    }

    private suspend fun refreshTasks() {
        val token = state.apiToken ?: return
        val kind = state.workspace
        val companyId = state.selectedCompanyId.takeIf { kind == WorkspaceKind.Company }
        val workspaceId = (if (kind == WorkspaceKind.Company) companyId else state.personalWorkspaceId) ?: return
        syncTasks(token, kind, companyId, workspaceId)
        syncTaskOrganization(token, workspaceId)
    }

    private suspend fun syncTasks(token: String, kind: WorkspaceKind, companyId: String?, workspaceId: String) = taskSyncMutex.withLock {
        if (state.apiToken != token) return@withLock
        val ownerId = state.currentUser?.id ?: return@withLock
        val taskWire = TaskSyncWire(json) { it.toPopTask(kind, companyId).toApiTask() }
        val snapshot = scopeTasks(kind, companyId)
        val base = state.taskSyncBaselines[workspaceId]
        val bases = base.orEmpty().associateBy { it.serverId }
        val deletions = state.pendingTaskDeletionsByWorkspace[workspaceId].orEmpty()
        val canCreate = if (kind == WorkspaceKind.Personal) state.personalPermissions.canCreateTasks
            else state.companies.firstOrNull { it.id == companyId }?.permissions?.canCreateTasks == true
        val changed = cargaAceitavel(snapshot).mapNotNull { local ->
            if (local.serverId.isNullOrBlank()) local.toApiTask().takeIf { canCreate }
            else bases[local.serverId]?.let { taskWire.mutation(it, local.toApiTask()) }
        }
        // A lista local segue a ordem da ultima resposta do servidor; se o usuario arrastou uma
        // tarefa, a ordem local difere dela e vai junto, senao a proxima leitura desfaz o arrasto.
        val ordemBase = state.lastRemoteTasks[workspaceId]?.mapNotNull { it.serverId?.takeIf(String::isNotBlank) }
        val ordemLocal = snapshot.mapNotNull { it.serverId?.takeIf(String::isNotBlank) }
        val ordemMudou = ordemBase != null && run {
            val local = ordemLocal.toSet()
            val remota = ordemBase.toSet()
            ordemLocal.filter { it in remota } != ordemBase.filter { it in local }
        }
        var uploadError: String? = null
        var submitted = false
        try {
            if (changed.isNotEmpty() || deletions.isNotEmpty() || ordemMudou) {
                val payload = ApiTasksPayload(changed,
                    baseTasks = base.orEmpty().filter { it.serverId in deletions || changed.any { item -> item.serverId == it.serverId } },
                    deletedServerIds = deletions,
                    taskOrder = ordemLocal.takeIf { ordemMudou },
                    baseTaskOrder = ordemBase.takeIf { ordemMudou })
                val response = platform.apiRequest(path = "tasks", method = "PUT", body = json.encodeToString(payload), token = token, workspaceId = workspaceId)
                if (state.apiToken != token) return@withLock
                if (response.successful && runCatching { json.parseToJsonElement(response.body).jsonObject["ok"]?.jsonPrimitive?.booleanOrNull == true }.getOrDefault(false)) {
                    // Never acknowledge a deletion added while this request was in flight.
                    val remaining = remainingTaskDeletions(state.pendingTaskDeletionsByWorkspace[workspaceId].orEmpty(), deletions)
                    state = state.copy(pendingTaskDeletionsByWorkspace = state.pendingTaskDeletionsByWorkspace + (workspaceId to remaining))
                    persist()
                    submitted = true
                } else uploadError = apiError(response, "Não foi possível enviar as alterações.")
            }
        } catch (error: kotlinx.coroutines.CancellationException) { throw error }
        catch (error: Exception) { uploadError = error.message ?: "Sem conexão para enviar as alterações." }
        // A denied upload must never prevent incoming assignments from being read.
        val response = try { platform.apiRequest(path = "tasks", token = token, workspaceId = workspaceId) }
        catch (error: kotlinx.coroutines.CancellationException) { throw error }
        catch (_: Exception) { message = "Sem conexão. As alterações continuam salvas no aparelho."; return@withLock }
        if (state.apiToken != token) return@withLock
        if (!response.successful) { message = apiError(response, "Não foi possível atualizar as tarefas."); return@withLock }
        val remote = runCatching {
            require(json.parseToJsonElement(response.body).jsonObject["tasks"] is JsonArray)
            json.decodeFromString<ApiTasksResponse>(response.body).tasks
        }.getOrNull()
            ?: run { message = "Resposta inválida. Os dados locais foram preservados."; return@withLock }
        val latest = scopeTasks(kind, companyId)
        var pending = state.pendingTaskDeletionsByWorkspace[workspaceId].orEmpty()
        val merged = mutableListOf<PopTask>()
        val nextBase = mutableListOf<ApiTask>()
        val matched = mutableSetOf<String>()
        val recovery = state.syncRecoveryTasks.toMutableList()
        if (base == null && snapshot.any { !it.serverId.isNullOrBlank() }) {
            recovery.addAll(snapshot)
            message = "A lista foi atualizada. A cópia anterior ficou preservada para revisão."
        }
        remote.forEach { incoming ->
            val local = latest.firstOrNull { !it.serverId.isNullOrBlank() && it.serverId == incoming.serverId }
                ?: latest.firstOrNull { it.serverId.isNullOrBlank() && incoming.serverId == "native-$ownerId-${it.toApiTask().clientId.ifBlank { it.toApiTask().id.toString() }}" }
            if (local != null) matched.add(local.id)
            val sent = changed.firstOrNull { it.serverId == incoming.serverId ||
                (it.serverId.isNullOrBlank() && incoming.serverId == "native-$ownerId-${it.clientId.ifBlank { it.id.toString() }}") }
            val original = bases[incoming.serverId] ?: sent ?:
                snapshot.firstOrNull { base == null && it.serverId == incoming.serverId }?.toApiTask()
            val result = if (original != null && local != null)
                taskWire.reconcile(original, local.toApiTask(), incoming, sent.takeIf { submitted }) else incoming to incoming
            if (local != null && !incoming.canEdit && original != null &&
                taskHasChanges(taskWire.fields(original), taskWire.raw(local.toApiTask()))) recovery.add(local)
            nextBase.add(if (incoming.serverId in pending && incoming.canDelete) bases[incoming.serverId] ?: result.second else result.second)
            if (incoming.serverId in pending && incoming.canDelete) return@forEach
            if (incoming.serverId in pending && !incoming.canDelete) pending = pending.filterNot { it == incoming.serverId }
            merged.add(result.first.toPopTask(kind, companyId))
        }
        latest.filter { it.serverId.isNullOrBlank() && it.id !in matched }.forEach(merged::add)
        latest.filter { local -> !local.serverId.isNullOrBlank() && remote.none { it.serverId == local.serverId } &&
            bases[local.serverId]?.let { taskHasChanges(taskWire.fields(it), taskWire.raw(local.toApiTask())) } == true }.forEach(recovery::add)
        state = state.copy(
            tasks = state.tasks.filterNot { it.workspace == kind && (kind == WorkspaceKind.Personal || it.companyId == companyId) } + merged,
            taskSyncBaselines = state.taskSyncBaselines + (workspaceId to nextBase),
            lastRemoteTasks = state.lastRemoteTasks + (workspaceId to remote),
            pendingTaskDeletionsByWorkspace = state.pendingTaskDeletionsByWorkspace + (workspaceId to pending),
            syncRecoveryTasks = recovery.distinctBy { listOf(it.id, it.title, it.description, it.dueDate, it.completed.toString()) },
        )
        if (uploadError != null) message = "$uploadError As alterações continuam salvas no aparelho."
        else if (merged.any { it.serverId.isNullOrBlank() || nextBase.firstOrNull { old -> old.serverId == it.serverId }?.let { old -> taskWire.mutation(old, it.toApiTask()) != null } == true } || pending.isNotEmpty())
            message = "Há alterações pendentes neste espaço. Abra Mais → Sincronização para revisar."
        else if (base != null) message = "Dados sincronizados"
        persist()
        publishNotifications()
    }

    /**
     * Verdadeiro para ocorrencia de serie recorrente cuja data ainda nao chegou.
     *
     * Espelha a guarda de `mobile-api.server.ts:1702`. Comparacao de String funciona porque as
     * datas sao ISO `AAAA-MM-DD`, em que ordem lexicografica e ordem cronologica.
     */
    private fun tarefaFutura(task: PopTask): Boolean = task.dueDate > todayIso()

    /**
     * O que NAO pode ir na carga, porque o servidor recusa a carga inteira por causa dele.
     *
     * Substitui a antiga `reverterConclusoesFuturas`, que desfazia a conclusao localmente ao
     * receber 409. Aquela abordagem falhou em aparelho no dia 31/08 e o motivo importa:
     *
     *   1. sync falha com 409 -> reverte local -> a lista fica limpa
     *   2. o sync seguinte passa -> e o sucesso chama `refreshTasks()`, que troca a lista pela do
     *      servidor -- e o SERVIDOR ainda tem aquelas ocorrencias como concluidas
     *   3. proximo sync falha com 409 de novo, e assim para sempre
     *
     * Ou seja: **o servidor guarda dado que a validacao dele mesmo recusa** (`mobile-api.server.ts`
     * grava a conclusao por outro caminho e a recusa no PUT). Reverter local briga com isso
     * eternamente -- e, pior, ALTERA dado do usuario para contornar bug de servidor.
     *
     * Omitir e melhor por tres razoes:
     *
     *   - nao destroi nada: `replaceMobileTasks` so apaga o que vem em `deletedServerIds`; tarefa
     *     ausente da carga fica intocada;
     *   - desbloqueia todo o resto -- era UM item impedindo qualquer tarefa nova de subir;
     *   - a divergencia que sobra e estavel e honesta: o app mostra concluida porque o servidor diz
     *     que esta, e o proximo `refreshTasks` confirma isso em vez de desfazer.
     *
     * Quando o servidor parar de aceitar essa conclusao por outro caminho, este filtro vira inocuo
     * sozinho -- nao ha nada para desligar depois.
     *
     * O conserto de raiz e do servidor e tem duas partes: aplicar a mesma checagem nos caminhos que
     * hoje gravam a conclusao sem passar por ela (painel e Android sao os candidatos), e limpar as
     * ocorrencias ja gravadas assim.
     */
    private fun cargaAceitavel(tasks: List<PopTask>): List<PopTask> =
        tasks.filterNot { it.completed && tarefaFutura(it) && !it.canCompleteAnytime }

    private fun persist() = platform.saveState(json.encodeToString(state.semAnexoEmDisco()))

    suspend fun pickAttachment(): PickedAttachment? = platform.pickAttachment()

    suspend fun loadProfileImage(photoUrl: String): ByteArray? = platform.loadProfileImage(photoUrl)

    fun openAttachment(name: String, encodedData: String, mimeType: String): Boolean =
        platform.openAttachment(name, encodedData, mimeType)

    /**
     * Pede o link de um anexo enviado pelo painel. O Safari nao leva o token do aparelho, entao o
     * servidor devolve um endereco de poucos minutos (`createMobileAttachmentLink`) e o download
     * sai por la, como arquivo para salvar. Quem abre e a tela, pelo `LocalUriHandler`.
     */
    internal suspend fun linkDoAnexoDoPainel(anexo: ApiPanelAttachment): LinkDeAnexo {
        val token = state.apiToken ?: return LinkDeAnexo(erro = "Entre na conta para baixar anexos.")
        if (anexo.fileId.isBlank()) {
            return LinkDeAnexo(erro = "Este anexo é antigo: o painel guardou só o nome.")
        }
        val response = platform.apiRequest(path = "anexos/${anexo.fileId}", method = "POST", token = token)
        if (!response.successful) return LinkDeAnexo(erro = apiError(response, "Não foi possível abrir o anexo."))
        val url = runCatching { json.decodeFromString<ApiAttachmentLink>(response.body).url }.getOrNull()
        if (url.isNullOrBlank()) return LinkDeAnexo(erro = "O servidor devolveu um link inválido.")
        return LinkDeAnexo(url = url)
    }

    /**
     * Justificar tarefa nao concluida (F11), pela acao `justifyTask` do endpoint movel -- nunca pelo
     * PUT, que nao carrega a justificativa. `kind` e "later" ("vou fazer depois", so em atrasada) ou
     * "not_done" ("nao sera feita", vira Cancelada); `kind` nulo desfaz (a cancelada volta a
     * pendente). A regra e o comentario automatico ficam no servidor. Vai no espaco da propria
     * tarefa, empresa ou pessoal. Devolve a mensagem de erro, ou nulo se deu certo.
     */
    internal suspend fun justificarTarefa(task: PopTask, kind: String?, text: String): String? {
        val token = state.apiToken ?: return "Entre na conta para justificar tarefas."
        val serverId = task.serverId ?: return "Aguarde a tarefa sincronizar antes de justificar."
        val workspaceId = (if (task.workspace == WorkspaceKind.Company) task.companyId else state.personalWorkspaceId)
            ?: return "Espaço da tarefa não encontrado."
        val body = if (kind == null) {
            """{"action":"justifyTask","taskId":${json.encodeToString(serverId)},"undo":true}"""
        } else {
            """{"action":"justifyTask","taskId":${json.encodeToString(serverId)},"kind":${json.encodeToString(kind)},"text":${json.encodeToString(text.trim())}}"""
        }
        val response = platform.apiRequest(path = "workspaces", method = "POST", body = body, token = token, workspaceId = workspaceId)
        if (state.apiToken != token) return null
        if (!response.successful) return apiError(response, "Não foi possível salvar a justificativa.")
        refreshTasks()
        message = when (kind) {
            null -> if (task.canceled) "Tarefa reaberta." else "Justificativa removida."
            "not_done" -> "Tarefa cancelada."
            else -> "Justificativa salva."
        }
        return null
    }

    private fun apiError(response: ApiResponse, fallback: String): String =
        runCatching { json.decodeFromString<ApiError>(response.body).error }.getOrNull() ?: fallback
}

private fun ApiWorkspace.toPermissions() = WorkspacePermissions(
    isOwner = isOwner,
    isAdmin = isAdmin,
    canCreateTasks = canCreateTasks,
    canAssignTasks = canAssignTasks,
    canViewCalendar = canViewCalendar,
    canViewGroups = canViewGroups,
    canViewDepartments = canViewDepartments,
    canViewReports = canViewReports,
    canViewEmployees = canViewEmployees,
    canViewCompany = canViewCompany,
    canManageEmployees = canManageEmployees,
    canManageDepartments = canManageDepartments,
    canManageGroups = canManageGroups,
    canEditGroups = canEditGroups,
    canDeleteGroups = canDeleteGroups,
    canAssignSectorManager = canAssignSectorManager,
    canManagePermissions = canManagePermissions,
)

internal fun ApiTask.toPopTask(kind: WorkspaceKind, companyId: String?) = PopTask(
    id = id.toString(),
    serverId = serverId,
    clientId = clientId,
    title = title,
    description = description,
    dueDate = dueDate,
    dueTime = dueTime,
    priority = Priority.entries.firstOrNull { it.label.equals(priority, ignoreCase = true) } ?: Priority.Medium,
    completed = completed,
    workspace = kind,
    companyId = companyId,
    assignment = AssignmentTarget(
        kind = when (assignmentType) {
            "user" -> AssignmentKind.Person
            "department" -> AssignmentKind.Sector
            "group" -> AssignmentKind.Group
            else -> AssignmentKind.None
        },
        id = assignmentTargetId,
        label = assignmentTargetLabel ?: assignee.ifBlank { "Sem responsável" },
    ),
    createdBy = createdBy,
    checklist = checklist,
    // "Personalizada" nao tem equivalente no enum e cai aqui no else. Isso deixou de ser perda
    // porque a regra crua segue guardada abaixo e volta intacta ao servidor; o enum agora e so
    // o que a interface consegue desenhar.
    recurrence = when (recurrenceRule) {
        "Diária" -> RecurrenceKind.Daily
        "Semanal" -> RecurrenceKind.Weekly
        "Mensal" -> RecurrenceKind.Monthly
        "Anual" -> RecurrenceKind.Yearly
        else -> RecurrenceKind.None
    },
    recurrenceRule = recurrenceRule,
    recurrenceDetail = recurrenceDetail,
    recurrenceInterval = recurrenceInterval,
    recurrenceEndMode = recurrenceEndMode,
    recurrenceEndValue = recurrenceEndValue,
    recurrenceOccurrence = recurrenceOccurrence,
    recurrenceTimes = recurrenceTimes,
    // Vazio vira nulo para nao confundir "o servidor nao mandou" com "a serie se chama vazio":
    // tarefa criada aqui usa o proprio id como serie, e null e o valor que o resto do app espera
    // quando nao ha serie conhecida.
    recurrenceSeriesId = recurrenceSeriesId.ifBlank { null },
    requiresReview = requiresReview,
    isReviewer = isReviewer,
    awaitingReview = awaitingReview,
    assignedById = assignedById,
    recurrenceExcludedDates = recurrenceExcludedDates,
    recurrenceSlotDate = recurrenceSlotDate,
    canEdit = canEdit,
    canMove = canMove,
    canAssign = canAssign,
    canManageRecurrence = canManageRecurrence,
    canComplete = canComplete,
    canCompleteAnytime = canCompleteAnytime,
    canDelete = canDelete,
    panelAttachments = panelAttachments.orEmpty(),
    assignee = assignee,
    assignees = assignees,
    assignedBy = assignedBy,
    reminder = reminder,
    attachmentName = attachmentName,
    attachmentUri = attachmentUri,
    attachmentMimeType = attachmentMimeType,
    attachmentData = attachmentData,
    duration = duration,
    // Servidor antigo nao manda: nao cancelada, sem justificativa, e sem o botao de justificar.
    canceled = canceled == true,
    justification = justification,
    canJustify = canJustify == true,
)

/** Resultado de `linkDoAnexoDoPainel`: o endereco para abrir, ou a mensagem para mostrar. */
internal data class LinkDeAnexo(val url: String? = null, val erro: String? = null)

/**
 * Os dias da semana como atravessam o fio, de segunda a domingo: os mesmos `dayTokens` do servidor
 * (`mobile-api.server.ts`) e o mesmo `dayOrder` do app Android.
 */
internal val CODIGOS_DOS_DIAS = listOf("S", "T", "Q", "Q2", "S2", "Sá", "D")

/**
 * O `recurrenceDetail` de uma regra escolhida no editor. A mesma palavra do fio tem sentidos opostos:
 * em "Diária" lista os dias que a serie PULA, em "Semanal" os dias em que ela REPETE (o servidor
 * converte em `excludedWeekDays` e `weekDays`). Nas outras regras vai vazio, e o servidor cai no
 * dia da data ("Mensal" leria o texto como dia do mes).
 *
 * "Diária" nunca pula os sete dias: o painel recusa mais de seis (`excludedWeekDays.max(6)`) e a
 * serie nao teria dia nenhum. O editor ja impede; aqui, sete viram "todos os dias".
 */
internal fun detalheDosDias(regra: RecurrenceKind, dias: Collection<String>): String {
    val escolhidos = CODIGOS_DOS_DIAS.filter { it in dias }
    return when (regra) {
        RecurrenceKind.Daily -> if (escolhidos.size >= CODIGOS_DOS_DIAS.size) "" else escolhidos.joinToString(",")
        RecurrenceKind.Weekly -> escolhidos.joinToString(",")
        else -> ""
    }
}

/** Os dias de uma tarefa que ja existe, lidos do fio; so "Diária" e "Semanal" os tem. */
internal fun PopTask.diasDaRegra(): Set<String> =
    if (recurrence == RecurrenceKind.Daily || recurrence == RecurrenceKind.Weekly) {
        recurrenceDetail.split(",").map { it.trim() }.filter { it in CODIGOS_DOS_DIAS }.toSet()
    } else {
        emptySet()
    }

private val nomesCurtosDosDias = mapOf(
    "S" to "seg", "T" to "ter", "Q" to "qua", "Q2" to "qui", "S2" to "sex", "Sá" to "sáb", "D" to "dom",
)

/** "seg, qua e sex", na ordem da semana. */
internal fun nomesDosDias(dias: Collection<String>): String {
    val nomes = CODIGOS_DOS_DIAS.filter { it in dias }.mapNotNull { nomesCurtosDosDias[it] }
    return if (nomes.size <= 1) nomes.joinToString("") else nomes.dropLast(1).joinToString(", ") + " e " + nomes.last()
}

/** Como a regra aparece no detalhe: "Diária, exceto sáb e dom", "Semanal: seg e qua". */
internal fun PopTask.resumoDaRecorrencia(): String {
    val dias = diasDaRegra()
    return when {
        dias.isEmpty() -> recurrence.label
        recurrence == RecurrenceKind.Daily -> "Diária, exceto ${nomesDosDias(dias)}"
        else -> "Semanal: ${nomesDosDias(dias)}"
    }
}

/** O alcance de uma mudanca de data, com as mesmas palavras do `dateMoveScope` no servidor. */
internal const val DATA_SO_ESTA = "this"
internal const val DATA_E_SEGUINTES = "following"

/** A data que a ocorrencia ocupa na serie, mesmo depois de movida "so esta". */
internal fun PopTask.posicaoNaSerie(): String = recurrenceSlotDate.ifBlank { dueDate }

/** Mudar a data de uma tarefa assim precisa de pedido explicito: ver `dateMoveFrom` no ApiTask. */
internal fun PopTask.fazParteDeSerie(): Boolean =
    recurrence != RecurrenceKind.None ||
        recurrenceRule != "Não repetir" ||
        (recurrenceSeriesId != null && recurrenceSeriesId != (serverId ?: id))

/** Quem responde hoje, como a tela mostra. "Sem responsável" e o texto que o servidor manda para ninguem. */
internal fun PopTask.responsaveisAtuais(): List<String> =
    (assignees?.takeIf { it.isNotEmpty() } ?: listOf(assignee))
        .map { it.trim() }
        .filter { it.isNotBlank() && it != "Sem responsável" }

private fun PopTask.comEdicao(
    novoTitulo: String,
    novaDescricao: String,
    novaData: String,
    novaHora: String,
    novaPrioridade: Priority,
    novoAlvo: AssignmentTarget,
    linhasDoChecklist: List<String>?,
    novaRecorrencia: RecurrenceKind?,
    novosDias: Collection<String>,
    novosResponsaveis: List<String>,
    escopoDaData: String?,
): PopTask {
    val alvoFinal = when {
        !canMove && !canAssign -> assignment
        novoAlvo.kind == AssignmentKind.Person && !canAssign -> assignment
        else -> novoAlvo
    }
    val alvoMudou = alvoFinal.kind != assignment.kind || alvoFinal.id != assignment.id
    val encarregados = novosResponsaveis.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(3)
    val responsaveisMudaram = encarregados.toSet() != responsaveisAtuais().toSet()
    val comResponsaveis = when {
        !canAssign || (!alvoMudou && !responsaveisMudaram) -> this
        alvoFinal.kind == AssignmentKind.Person ->
            copy(assignee = alvoFinal.label, assignees = listOf(alvoFinal.label))
        // Nulo e `assignee` vazio, e nao lista vazia: ver a nota no `assignees` do ApiTask. O servidor
        // cai em `[item.assignee]`, nao resolve ninguem e grava sem responsavel.
        else -> copy(assignee = encarregados.joinToString(", "), assignees = encarregados.takeIf { it.isNotEmpty() })
    }
    val comRecorrencia = if (novaRecorrencia == null || !canManageRecurrence) {
        comResponsaveis
    } else {
        // Regra nova comeca limpa: intervalo, fim e horarios eram da regra antiga. O servidor divide
        // a serie a partir desta ocorrencia (`changeSeriesRecurrence`).
        comResponsaveis.copy(
            recurrence = novaRecorrencia,
            recurrenceRule = novaRecorrencia.toServerRule(),
            recurrenceDetail = detalheDosDias(novaRecorrencia, novosDias),
            recurrenceInterval = 1,
            recurrenceEndMode = "Nunca",
            recurrenceEndValue = "",
            recurrenceOccurrence = 1,
            recurrenceTimes = emptyList(),
            recurrenceSeriesId = (serverId ?: id).takeIf { novaRecorrencia != RecurrenceKind.None },
        )
    }
    val dataFinal = if (parseIsoDate(novaData) == null) dueDate else novaData
    // A referencia e a data que o servidor conhece, mesmo com outra edicao ainda por sincronizar.
    val dataNoServidor = dateMoveFrom ?: dueDate
    val pedirMudanca = fazParteDeSerie() && dataFinal != dataNoServidor
    return comRecorrencia.copy(
        dateMoveFrom = dataNoServidor.takeIf { pedirMudanca },
        dateMoveScope = when {
            !pedirMudanca -> null
            // Regra nova ja vale a partir desta ocorrencia; nao ha o que perguntar.
            novaRecorrencia != null && canManageRecurrence -> DATA_E_SEGUINTES
            else -> escopoDaData ?: dateMoveScope ?: DATA_SO_ESTA
        },
        // Os tetos do schema movel: um valor acima reprova a carga inteira, nao so esta tarefa.
        title = novoTitulo.trim().take(300),
        description = novaDescricao.trim().take(10_000),
        dueDate = dataFinal,
        dueTime = if (recurrenceTimes.isNotEmpty()) dueTime else novaHora.trim(),
        priority = novaPrioridade,
        assignment = alvoFinal,
        checklist = linhasDoChecklist?.let { mesclarChecklist(checklist, it) } ?: checklist,
    )
}

/** Linha que continua igual mantem o id e a marca; so linha nova nasce desmarcada. */
private fun mesclarChecklist(atual: List<ChecklistItem>, linhas: List<String>): List<ChecklistItem> {
    val sobrando = atual.toMutableList()
    return linhas.map { it.trim().take(200) }.filter { it.isNotBlank() }.take(100).map { titulo ->
        val indice = sobrando.indexOfFirst { it.title == titulo }
        if (indice >= 0) sobrando.removeAt(indice) else ChecklistItem(id = newId("check"), title = titulo)
    }
}

internal fun PopTask.toApiTask() = ApiTask(
    id = id.toIntOrNull() ?: id.hashCode().absoluteValue.coerceAtLeast(1),
    serverId = serverId,
    clientId = clientId.ifBlank { if (serverId.isNullOrBlank()) id else "" },
    title = title,
    department = if (workspace == WorkspaceKind.Personal) "Pessoal" else assignment.label,
    dueLabel = dueDate,
    priority = priority.label,
    dueDate = dueDate,
    completed = completed,
    description = description,
    // O `assignee` do servidor e o NOME DE UMA PESSOA -- ele resolve com
    // `employees.find(name === assignee || email === assignee)`. Ate aqui o app mandava
    // `assignment.label`, que numa tarefa de setor e o nome do SETOR: o servidor procurava um
    // funcionario chamado "Comercial", nao achava, e gravava `responsibleIds = []`. Concluir uma
    // tarefa qualquer no iPhone tirava Ana e Bruno de todas as tarefas de setor do espaco.
    //
    // Agora vai o valor cru que veio do servidor. O `ifBlank` cobre o unico caso em que nao ha
    // valor cru: tarefa criada aqui. Se o alvo dela for uma pessoa, o label E o nome dela e o
    // servidor resolve; para setor, grupo ou empresa vai vazio, que o `mobileResponsibleId` trata
    // como "sem responsavel" em vez de inventar um.
    assignee = assignee.ifBlank {
        if (assignment.kind == AssignmentKind.Person) assignment.label else ""
    },
    assignees = assignees,
    assignedBy = assignedBy,
    reminder = reminder,
    attachmentName = attachmentName,
    attachmentUri = attachmentUri,
    attachmentMimeType = attachmentMimeType,
    attachmentData = attachmentData,
    duration = duration,
    createdBy = createdBy,
    recurrence = wireRule(),
    dueTime = dueTime,
    recurrenceRule = wireRule(),
    recurrenceDetail = recurrenceDetail,
    recurrenceInterval = recurrenceInterval,
    recurrenceEndMode = recurrenceEndMode,
    recurrenceEndValue = recurrenceEndValue,
    recurrenceOccurrence = recurrenceOccurrence,
    recurrenceTimes = recurrenceTimes,
    dateMoveFrom = dateMoveFrom,
    dateMoveScope = dateMoveScope,
    assignmentType = when (assignment.kind) {
        AssignmentKind.Person -> "user"
        AssignmentKind.Sector -> "department"
        AssignmentKind.Group -> "group"
        AssignmentKind.None -> if (workspace == WorkspaceKind.Company) "company" else "user"
    },
    // requiresReview, isReviewer, recurrenceSeriesId, recurrenceExcludedDates e recurrenceSlotDate NAO sao mapeados
    // de proposito: sao so de leitura e o servidor os descarta na volta. Os defaults do ApiTask
    // seguem no JSON por causa do encodeDefaults, e o zod os ignora.
    assignmentTargetId = assignment.id,
    assignmentTargetLabel = assignment.label,
    checklist = checklist,
)

/**
 * "Nao repetir" e a palavra que o servidor entende para ausencia de recorrencia -- "Sem
 * recorrencia", o label do enum, nao aparece em lugar nenhum do mobile-api.server.ts.
 *
 * A diferenca nao era cosmetica. Em mobileTaskRecurrence() a guarda testa exatamente
 * `item.recurrenceRule === "Nao repetir"`; recebendo "Sem recorrencia" ela nao dispara, nenhum dos
 * ramos (Diaria/Semanal/Mensal/Anual) casa, e a funcao cai no return final, que devolve uma
 * recorrencia *custom diaria*. Como o PUT de tarefas faz `existing.recurrence =
 * mobileTaskRecurrence(item)` sem condicao, toda tarefa comum sincronizada pelo iPhone viraria uma
 * tarefa que se repete todo dia -- inclusive para quem abre pelo Android ou pelo painel.
 */
private fun RecurrenceKind.toServerRule(): String = when (this) {
    RecurrenceKind.None -> "Não repetir"
    else -> label
}

/**
 * A regra que vai no PUT: a crua do servidor, guardada no cofre.
 *
 * O `if` cobre a tarefa que foi salva no aparelho antes do cofre existir. Nela o campo cru
 * desserializa com o default "Nao repetir" enquanto o enum ainda diz Semanal, e mandar o default
 * apagaria no servidor justamente a recorrencia que o cofre veio proteger. Nesse caso o enum e
 * quem sabe mais, e e ele que decide.
 */
private fun PopTask.wireRule(): String =
    if (recurrenceRule == "Não repetir" && recurrence != RecurrenceKind.None) {
        recurrence.toServerRule()
    } else {
        recurrenceRule
    }

internal fun todayIso(): String = Clock.System.now()
    .toLocalDateTime(TimeZone.currentSystemDefault())
    .date
    .toString()

internal fun greetingForCurrentTime(): String = when (
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
) {
    in 5..11 -> "Bom dia"
    in 12..17 -> "Boa tarde"
    else -> "Boa noite"
}

/**
 * O estado que vai para o disco, sem o arquivo dos anexos.
 *
 * O `attachmentData` e o arquivo inteiro em base64 (ate ~27 MB) e chega em toda leitura de
 * tarefas, inclusive os anexados por colegas no Android. Gravado no `NSUserDefaults`, ele
 * aparecia ate quatro vezes (tarefa, base, ultima resposta e conta offline) e era regravado a
 * cada acao. Fica so na memoria: a proxima leitura devolve o arquivo.
 *
 * Tirar da base e da tarefa ao mesmo tempo mantem o "nao mudou" que protege o anexo no
 * servidor: base e local voltam ambos vazios e a fusao do servidor fica com o dele. So o
 * anexo escolhido aqui e ainda nao enviado continua no disco, senao ele se perderia.
 */
internal fun PopState.semAnexoEmDisco(): PopState = copy(
    tasks = tasks.semAnexoJaNoServidor(taskSyncBaselines),
    taskSyncBaselines = taskSyncBaselines.semArquivo(),
    lastRemoteTasks = lastRemoteTasks.semArquivo(),
    syncRecoveryTasks = syncRecoveryTasks.semAnexoJaNoServidor(taskSyncBaselines),
    offlineAccounts = offlineAccounts.mapValues { (_, conta) ->
        conta.copy(
            tasks = conta.tasks.semAnexoJaNoServidor(conta.baselines),
            baselines = conta.baselines.semArquivo(),
            recovery = conta.recovery.semAnexoJaNoServidor(conta.baselines),
        )
    },
)

private fun Map<String, List<ApiTask>>.semArquivo(): Map<String, List<ApiTask>> = mapValues { (_, lista) ->
    lista.map { if (it.attachmentData.isEmpty()) it else it.copy(attachmentData = "") }
}

private fun List<PopTask>.semAnexoJaNoServidor(bases: Map<String, List<ApiTask>>): List<PopTask> {
    if (none { it.attachmentData.isNotEmpty() }) return this
    val noServidor = HashMap<String, String>()
    bases.values.forEach { lista -> lista.forEach { base -> base.serverId?.let { noServidor[it] = base.attachmentData } } }
    return map { tarefa ->
        val enviado = tarefa.serverId?.let { noServidor[it] }
        if (tarefa.attachmentData.isNotEmpty() && enviado == tarefa.attachmentData) tarefa.copy(attachmentData = "")
        else tarefa
    }
}

internal fun newId(prefix: String): String ="$prefix-${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(1000, 9999)}"

private fun newOrganizationMutationId(): String {
    val digits = "0123456789abcdef"
    fun randomHex(count: Int) = buildString { repeat(count) { append(digits[Random.nextInt(16)]) } }
    return "${randomHex(8)}-${randomHex(4)}-4${randomHex(3)}-${digits[8 + Random.nextInt(4)]}${randomHex(3)}-${randomHex(12)}"
}
