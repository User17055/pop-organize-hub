package br.com.poporganize.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskOrganizationSyncTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }
    private val user = UserProfile("u1", "Ana", "ana@example.test")

    private inner class Platform : PopPlatformServices {
        override val platformName = "test"
        override val supportsAppleSignIn = false
        override val supportsGoogleSignIn = false
        var saved = json.encodeToString(PopState(currentUser = user, apiToken = "token",
            personalWorkspaceId = "p1", personalPermissions = WorkspacePermissions(canCreateTasks = true)))
        var remote = TaskOrganization()
        var offline = false
        var lastPayload: TaskOrganizationPayload? = null
        override fun loadState() = saved
        override fun saveState(value: String) { saved = value }
        override suspend fun signInWithGoogle() = AuthResult.Cancelled
        override suspend fun signInWithApple() = AuthResult.Cancelled
        override suspend fun apiRequest(path: String, method: String, body: String?, token: String?,
            workspaceId: String?): ApiResponse = when (path) {
            "workspaces" -> ApiResponse(200,
                "{\"workspaces\":[{\"id\":\"p1\",\"name\":\"Pessoal\",\"kind\":\"personal\",\"canCreateTasks\":true}]}")
            "tasks" -> ApiResponse(200, if (method == "PUT") "{\"ok\":true}" else "{\"tasks\":[]}")
            "task-lists" -> if (method == "GET") ApiResponse(200, json.encodeToString(remote)) else {
                if (offline) ApiResponse(503, "{\"error\":\"Sem conexão\"}") else {
                    val payload = json.decodeFromString<TaskOrganizationPayload>(body.orEmpty())
                    lastPayload = payload
                    remote = TaskOrganization(payload.folders, payload.lists)
                    ApiResponse(200, json.encodeToString(remote))
                }
            }
            else -> ApiResponse(200, "{\"ok\":true}")
        }
        override fun updateNotifications(tasks: List<PopTask>, firstName: String) {}
        override fun applyTheme(light: Boolean) {}
        override fun playActionSound() {}
        override fun openSupportEmail() {}
        override fun openExternalUrl(url: String) {}
    }

    @Test fun organizationLoadsAndSendsBaseWithStableMutationId() = runBlocking {
        val platform = Platform()
        platform.remote = TaskOrganization(folders = listOf(TaskFolder("f1", "Grupo")))
        val store = PopStore(platform, CoroutineScope(Dispatchers.Unconfined))
        store.refreshFromServer()
        assertTrue(store.taskOrganizationLoaded)
        assertEquals("Grupo", store.taskOrganization.folders.single().name)

        store.updateTaskOrganization(store.taskOrganization.copy(lists = listOf(TaskList("l1", "Lista", "f1"))))
        assertEquals("Lista", platform.remote.lists.single().name)
        assertEquals("Grupo", platform.lastPayload?.baseOrganization?.folders?.single()?.name)
        assertTrue(platform.lastPayload?.syncRequest?.mutationId.orEmpty().matches(
            Regex("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")))
        assertFalse("p1" in store.state.taskOrganizationMutationIds)
    }

    @Test fun offlineListChangeSurvivesLogoutAndSyncsAfterLogin() = runBlocking {
        val platform = Platform()
        val store = PopStore(platform, CoroutineScope(Dispatchers.Unconfined))
        store.refreshFromServer()
        platform.offline = true
        store.updateTaskOrganization(TaskOrganization(folders = listOf(TaskFolder("f1", "Equipe"))))
        assertTrue(platform.remote.folders.isEmpty())
        store.signOut()
        assertTrue(store.state.taskOrganizations.isEmpty())
        platform.offline = false
        store.signIn(user, "new-token")
        assertEquals("Equipe", platform.remote.folders.single().name)
        assertEquals("Equipe", store.taskOrganization.folders.single().name)
    }
}
