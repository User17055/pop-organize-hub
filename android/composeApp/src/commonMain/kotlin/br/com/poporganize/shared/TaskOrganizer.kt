package br.com.poporganize.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** A organização é privada por conta e espaço, como no Android e no endpoint task-lists. */
@Composable
internal fun TaskOrganizerDrawer(
    store: PopStore,
    tasks: List<PopTask>,
    onDismiss: () -> Unit,
    onOpenList: (TaskList) -> Unit,
) {
    val organization = store.taskOrganization
    val folders = organization.folders
    val lists = organization.lists
    var expandedIds by remember(folders) { mutableStateOf(folders.map { it.id }.toSet()) }
    var editingListId by remember { mutableStateOf<String?>(null) }
    val editingList = lists.firstOrNull { it.id == editingListId }
    var selectedTaskIds by remember(editingListId) { mutableStateOf(editingList?.taskIds.orEmpty().toSet()) }
    var createKind by remember { mutableStateOf<String?>(null) }
    var parentId by remember { mutableStateOf<String?>(null) }
    var newName by remember { mutableStateOf("") }

    fun startCreate(kind: String, parent: String? = null) {
        createKind = kind
        parentId = parent
        newName = ""
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Row(Modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxHeight().fillMaxWidth(.9f),
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 22.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(editingList?.name ?: "Organização", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(if (editingList == null) "Grupos, subgrupos e listas" else "Selecione as tarefas desta lista",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        IconButton(onClick = { if (editingList == null) onDismiss() else editingListId = null }) {
                            Icon(if (editingList == null) Icons.Rounded.Close else Icons.Rounded.ArrowBack,
                                if (editingList == null) "Fechar" else "Voltar")
                        }
                    }
                    HorizontalDivider()
                    if (!store.taskOrganizationLoaded) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (store.state.apiToken == null) Text("Entre na conta para organizar tarefas.")
                            else CircularProgressIndicator()
                        }
                    } else if (editingList != null) {
                        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(tasks, key = { it.id }) { task ->
                                val serverId = task.serverId
                                val checked = serverId != null && serverId in selectedTaskIds
                                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(14.dp)).clickable(enabled = !serverId.isNullOrBlank()) {
                                    if (serverId != null) selectedTaskIds = if (checked) selectedTaskIds - serverId else selectedTaskIds + serverId
                                }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = checked, enabled = !serverId.isNullOrBlank(), onCheckedChange = {
                                        if (serverId != null) selectedTaskIds = if (checked) selectedTaskIds - serverId else selectedTaskIds + serverId
                                    })
                                    Text(task.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        Button(onClick = {
                            store.updateTaskOrganization(organization.copy(lists = lists.map { list ->
                                if (list.id == editingList.id) list.copy(taskIds = selectedTaskIds.toList()) else list
                            }))
                            editingListId = null
                        }, modifier = Modifier.fillMaxWidth().padding(16.dp)) { Text("Salvar tarefas") }
                    } else {
                        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val roots = folders.filter { it.parentId.isNullOrBlank() }.sortedBy { it.position }
                            if (roots.isEmpty()) item {
                                Column(Modifier.fillMaxWidth().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.Groups, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                                    Text("Crie seu primeiro grupo", fontWeight = FontWeight.Bold)
                                    Text("Depois adicione subgrupos, listas e escolha as tarefas.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                }
                            }
                            roots.forEach { folder ->
                                item(key = folder.id) {
                                    Row(Modifier.fillMaxWidth().clickable {
                                        expandedIds = if (folder.id in expandedIds) expandedIds - folder.id else expandedIds + folder.id
                                    }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (folder.id in expandedIds) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                                        Icon(Icons.Rounded.Groups, null, tint = MaterialTheme.colorScheme.primary)
                                        Text(folder.name, Modifier.weight(1f).padding(start = 8.dp), fontWeight = FontWeight.Bold,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        IconButton(onClick = { startCreate("subgroup", folder.id) }) {
                                            Icon(Icons.Rounded.Add, "Criar subgrupo")
                                        }
                                        IconButton(onClick = { startCreate("list", folder.id) }) {
                                            Icon(Icons.Rounded.Checklist, "Criar lista")
                                        }
                                    }
                                }
                                if (folder.id in expandedIds) {
                                    folders.filter { it.parentId == folder.id }.sortedBy { it.position }.forEach { subgroup ->
                                        item(key = subgroup.id) {
                                            Row(Modifier.fillMaxWidth().padding(start = 30.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.Groups, null, tint = MaterialTheme.colorScheme.primary)
                                                Text(subgroup.name, Modifier.weight(1f).padding(start = 8.dp), maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis)
                                                IconButton(onClick = { startCreate("list", subgroup.id) }) {
                                                    Icon(Icons.Rounded.Add, "Criar lista")
                                                }
                                            }
                                        }
                                        lists.filter { it.folderId == subgroup.id }.sortedBy { it.position }.forEach { list ->
                                            item(key = list.id) {
                                                OrganizerListRow(list, tasks, Modifier.padding(start = 52.dp),
                                                    onOpen = { onOpenList(list) }, onEdit = { editingListId = list.id })
                                            }
                                        }
                                    }
                                    lists.filter { it.folderId == folder.id }.sortedBy { it.position }.forEach { list ->
                                        item(key = list.id) {
                                            OrganizerListRow(list, tasks, Modifier.padding(start = 30.dp),
                                                onOpen = { onOpenList(list) }, onEdit = { editingListId = list.id })
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        TextButton(onClick = { startCreate("group") }, modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Icon(Icons.Rounded.Add, null)
                            Text("Novo grupo", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f).fillMaxHeight().clickable(onClick = onDismiss))
        }
    }
    if (createKind != null) {
        AlertDialog(onDismissRequest = { createKind = null },
            title = { Text(when (createKind) { "list" -> "Nova lista"; "subgroup" -> "Novo subgrupo"; else -> "Novo grupo" }) },
            text = { OutlinedTextField(newName, { newName = it.take(80) }, label = { Text("Nome") }, singleLine = true) },
            confirmButton = { TextButton(enabled = newName.trim().length >= 2, onClick = {
                val updated = if (createKind == "list") organization.copy(lists = lists + TaskList(
                    id = newId("list"), name = newName.trim(), folderId = parentId, position = lists.size))
                else organization.copy(folders = folders + TaskFolder(
                    id = newId("folder"), name = newName.trim(),
                    parentId = parentId.takeIf { createKind == "subgroup" }, position = folders.size))
                store.updateTaskOrganization(updated)
                createKind = null
            }) { Text("Criar") } },
            dismissButton = { TextButton(onClick = { createKind = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun OrganizerListRow(list: TaskList, tasks: List<PopTask>, modifier: Modifier,
    onOpen: () -> Unit, onEdit: () -> Unit) {
    val count = tasks.count { it.aberta && it.serverId in list.taskIds }
    Row(modifier.fillMaxWidth().clickable(onClick = onOpen).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Checklist, null, tint = MaterialTheme.colorScheme.primary)
        Text(list.name, Modifier.weight(1f).padding(start = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(count.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Settings, "Selecionar tarefas") }
    }
}
