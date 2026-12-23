package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VisaGuideCatalog
import com.example.model.TaskCategory
import com.example.model.VisaTask
import com.example.ui.components.LanguageTogglePill

@Composable
fun TasksScreen(
    isUrdu: Boolean,
    activeVisaId: String,
    tasks: List<VisaTask>,
    onToggleLanguage: () -> Unit,
    onAddTask: (visaId: String, title: String, category: TaskCategory, dueDate: String, note: String) -> Unit,
    onToggleTask: (VisaTask) -> Unit,
    onUpdateTask: (taskId: String, visaId: String, title: String, category: TaskCategory, dueDate: String, note: String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenProfileSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Pending, 2=Done
    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<VisaTask?>(null) }

    val filteredTasks = tasks.filter { task ->
        when (filterMode) {
            1 -> !task.completed
            2 -> task.completed
            else -> true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUrdu) "ذاتی کام اور یاد دہانی" else "Personal Tasks",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isUrdu) "کلاؤڈ میں محفوظ ٹاسک لسٹ" else "Synced with your Google account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguageTogglePill(isUrdu = isUrdu, onToggle = onToggleLanguage)
                    IconButton(
                        onClick = onOpenProfileSheet,
                        modifier = Modifier.testTag("tasks_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = stringResource(R.string.desc_settings),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to if (isUrdu) "سب (${tasks.size})" else "All (${tasks.size})",
                    1 to if (isUrdu) "باقی (${tasks.count { !it.completed }})" else "Pending (${tasks.count { !it.completed }})",
                    2 to if (isUrdu) "مکمل (${tasks.count { it.completed }})" else "Done (${tasks.count { it.completed }})"
                ).forEach { (idx, label) ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("tasks_filter_$idx")
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (isUrdu) "ابھی کوئی ٹاسک موجود نہیں" else "No tasks yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isUrdu) "نیچے + بٹن دبا کر گوئتھے امتحان، تصدیق یا اپوائنٹمنٹ کا ٹاسک شامل کریں۔"
                        else "Tap + to add reminders like booking IELTS, MOFA attestation, or opening your blocked account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        val category = TaskCategory.fromKey(task.category)
                        val pathway = VisaGuideCatalog.findById(task.visaId)
                        Surface(
                            onClick = {
                                editingTask = task
                                showDialog = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth().testTag("task_card_${task.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = task.completed,
                                    onCheckedChange = { onToggleTask(task) }
                                )
                                Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${category.label.get(isUrdu)} • ${pathway.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        if (task.dueDate.isNotBlank()) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.EventNote,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = task.dueDate,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (task.note.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = task.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteTask(task.id) },
                                    modifier = Modifier.testTag("delete_task_${task.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.desc_delete_task),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingTask = null
                showDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_task_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.desc_add_task))
        }
    }

    if (showDialog) {
        TaskEditorDialog(
            isUrdu = isUrdu,
            defaultVisaId = editingTask?.visaId ?: activeVisaId,
            existingTask = editingTask,
            onDismiss = {
                showDialog = false
                editingTask = null
            },
            onSave = { visaId, title, category, dueDate, note ->
                val current = editingTask
                if (current == null) {
                    onAddTask(visaId, title, category, dueDate, note)
                } else {
                    onUpdateTask(current.id, visaId, title, category, dueDate, note)
                }
                showDialog = false
                editingTask = null
            }
        )
    }
}

@Composable
private fun TaskEditorDialog(
    isUrdu: Boolean,
    defaultVisaId: String,
    existingTask: VisaTask?,
    onDismiss: () -> Unit,
    onSave: (visaId: String, title: String, category: TaskCategory, dueDate: String, note: String) -> Unit
) {
    var title by remember { mutableStateOf(existingTask?.title.orEmpty()) }
    var dueDate by remember { mutableStateOf(existingTask?.dueDate.orEmpty()) }
    var note by remember { mutableStateOf(existingTask?.note.orEmpty()) }
    var selectedCategory by remember { mutableStateOf(TaskCategory.fromKey(existingTask?.category)) }
    var selectedVisaId by remember { mutableStateOf(defaultVisaId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingTask == null) {
                    if (isUrdu) "نیا ٹاسک شامل کریں" else "New Preparation Task"
                } else {
                    if (isUrdu) "ٹاسک میں ترمیم کریں" else "Edit Task"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text(if (isUrdu) "عنوان" else "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_title_input")
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { if (it.length <= 40) dueDate = it },
                    label = { Text(if (isUrdu) "تاریخ (اختیاری)" else "Due date (optional)") },
                    placeholder = { Text("2026-09-15") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_due_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TaskCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label.get(isUrdu), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VisaGuideCatalog.allPathways) { p ->
                        FilterChip(
                            selected = selectedVisaId == p.id,
                            onClick = { selectedVisaId = p.id },
                            label = { Text(p.code, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    label = { Text(if (isUrdu) "نوٹ (اختیاری)" else "Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("task_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedVisaId, title, selectedCategory, dueDate, note) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("task_save_button")
            ) {
                Text(if (isUrdu) "محفوظ کریں" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUrdu) "منسوخ" else "Cancel")
            }
        }
    )
}
