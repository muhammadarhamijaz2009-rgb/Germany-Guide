package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChecklistProgress
import com.example.model.StageProgress
import com.example.model.StageStatus
import com.example.model.VisaPathway
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.StatusSuccess

@Composable
fun ChecklistScreen(
    isUrdu: Boolean,
    activePathway: VisaPathway,
    checklistMap: Map<String, ChecklistProgress>,
    stageMap: Map<String, StageProgress>,
    onToggleLanguage: () -> Unit,
    onToggleChecklist: (String, Boolean, String?) -> Unit,
    onCycleStage: (String, StageStatus) -> Unit,
    onSaveStageNote: (String, StageStatus, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Documents, 1 = Stages
    var filterMode by remember { mutableIntStateOf(0) } // 0 = All, 1 = Pending, 2 = Done

    var editingDocKey by remember { mutableStateOf<String?>(null) }
    var editingDocTitle by remember { mutableStateOf("") }
    var editingDocCompleted by remember { mutableStateOf(false) }
    var editingNoteDraft by remember { mutableStateOf("") }

    var editingStageKey by remember { mutableStateOf<String?>(null) }
    var editingStageTitle by remember { mutableStateOf("") }
    var editingStageStatus by remember { mutableStateOf(StageStatus.NOT_STARTED) }
    var editingStageNote by remember { mutableStateOf("") }

    val context = LocalContext.current
    val docsDone = remember(activePathway.id, checklistMap) {
        activePathway.checklist.count {
            checklistMap["${activePathway.id}_${it.key}"]?.completed == true
        }
    }
    val stagesDone = remember(activePathway.id, stageMap) {
        activePathway.stages.count {
            StageStatus.fromKey(stageMap["${activePathway.id}_${it.key}"]?.status) == StageStatus.COMPLETED
        }
    }

    val shareProgress: () -> Unit = {
        val pendingDocs = activePathway.checklist.filter {
            checklistMap["${activePathway.id}_${it.key}"]?.completed != true
        }
        val summary = buildString {
            appendLine("Germany Guide — Visa Progress Summary")
            appendLine("Pathway: ${activePathway.title.en} (${activePathway.code})")
            appendLine("Documents: $docsDone / ${activePathway.checklist.size}")
            appendLine("Roadmap Stages: $stagesDone / ${activePathway.stages.size}")
            if (pendingDocs.isNotEmpty()) {
                appendLine()
                appendLine("Remaining Documents:")
                pendingDocs.forEach { appendLine("- ${it.title.get(isUrdu)}") }
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
            putExtra(Intent.EXTRA_SUBJECT, "Germany Visa Progress - ${activePathway.title.en}")
        }
        context.startActivity(Intent.createChooser(sendIntent, if (isUrdu) "پراگریس شیئر کریں" else "Share progress"))
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isUrdu) "پراسیس ٹریکر" else "Process Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${activePathway.title.get(isUrdu)} (${activePathway.code})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = shareProgress,
                    modifier = Modifier.testTag("tracker_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = if (isUrdu) "پراگریس شیئر کریں" else "Share progress summary",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                LanguageTogglePill(isUrdu = isUrdu, onToggle = onToggleLanguage)
            }
        }

        SecondaryTabRow(selectedTabIndex = modeTab) {
            Tab(
                selected = modeTab == 0,
                onClick = { modeTab = 0 },
                text = { Text("${if (isUrdu) "دستاویزات" else "Documents"} ($docsDone/${activePathway.checklist.size})") },
                modifier = Modifier.testTag("tracker_docs_tab")
            )
            Tab(
                selected = modeTab == 1,
                onClick = { modeTab = 1 },
                text = { Text("${if (isUrdu) "مراحل" else "Roadmap"} ($stagesDone/${activePathway.stages.size})") },
                modifier = Modifier.testTag("tracker_stages_tab")
            )
        }

        if (modeTab == 0) {
            val filtered = remember(activePathway.id, checklistMap, filterMode) {
                activePathway.checklist.filter { def ->
                    val done = checklistMap["${activePathway.id}_${def.key}"]?.completed == true
                    when (filterMode) {
                        1 -> !done
                        2 -> done
                        else -> true
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LinearProgressIndicator(
                        progress = { docsDone.toFloat() / activePathway.checklist.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = StatusSuccess,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            0 to if (isUrdu) "سب" else "All",
                            1 to if (isUrdu) "باقی" else "Pending",
                            2 to if (isUrdu) "مکمل" else "Done"
                        ).forEach { (idx, label) ->
                            FilterChip(
                                selected = filterMode == idx,
                                onClick = { filterMode = idx },
                                label = { Text(label) },
                                modifier = Modifier.testTag("checklist_filter_$idx")
                            )
                        }
                    }
                }

                items(filtered, key = { it.key }) { def ->
                    val progress = checklistMap["${activePathway.id}_${def.key}"]
                    val completed = progress?.completed == true
                    val note = progress?.note.orEmpty()

                    Surface(
                        onClick = { onToggleChecklist(def.key, !completed, null) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth().testTag("checklist_item_${def.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = completed,
                                onCheckedChange = { onToggleChecklist(def.key, it, null) }
                            )
                            Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                                Text(
                                    text = def.title.get(isUrdu),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = def.description.get(isUrdu),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (note.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    editingDocKey = def.key
                                    editingDocTitle = def.title.get(isUrdu)
                                    editingDocCompleted = completed
                                    editingNoteDraft = note
                                },
                                modifier = Modifier.testTag("edit_doc_note_${def.key}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = stringResource(R.string.desc_edit_note),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activePathway.stages, key = { it.key }) { stage ->
                    val progress = stageMap["${activePathway.id}_${stage.key}"]
                    val status = StageStatus.fromKey(progress?.status)
                    val note = progress?.note.orEmpty()

                    Surface(
                        onClick = { onCycleStage(stage.key, status) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth().testTag("stage_item_${stage.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (status) {
                                            StageStatus.COMPLETED -> StatusSuccess
                                            StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
                                            StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (status == StageStatus.COMPLETED) "✓" else stage.stepNumber.toString(),
                                    color = when (status) {
                                        StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurface
                                        StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onSecondary
                                        StageStatus.COMPLETED -> Color.White
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.title.get(isUrdu),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stage.summary.get(isUrdu),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${statusLabel(status, isUrdu)} • ${if (isUrdu) "تبدیل کرنے کے لیے ٹیپ کریں" else "Tap to advance"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (note.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    editingStageKey = stage.key
                                    editingStageTitle = stage.title.get(isUrdu)
                                    editingStageStatus = status
                                    editingStageNote = note
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = stringResource(R.string.desc_edit_note),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingDocKey != null) {
        AlertDialog(
            onDismissRequest = { editingDocKey = null },
            title = { Text(editingDocTitle, style = MaterialTheme.typography.titleMedium) },
            text = {
                OutlinedTextField(
                    value = editingNoteDraft,
                    onValueChange = { if (it.length <= 500) editingNoteDraft = it },
                    label = { Text(if (isUrdu) "ذاتی نوٹ" else "Personal note") },
                    modifier = Modifier.fillMaxWidth().testTag("doc_note_input"),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    val key = editingDocKey!!
                    onToggleChecklist(key, editingDocCompleted, editingNoteDraft)
                    editingDocKey = null
                }) {
                    Text(if (isUrdu) "محفوظ کریں" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDocKey = null }) {
                    Text(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    if (editingStageKey != null) {
        AlertDialog(
            onDismissRequest = { editingStageKey = null },
            title = { Text(editingStageTitle, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StageStatus.entries.forEach { st ->
                            FilterChip(
                                selected = editingStageStatus == st,
                                onClick = { editingStageStatus = st },
                                label = { Text(statusLabel(st, isUrdu), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = editingStageNote,
                        onValueChange = { if (it.length <= 500) editingStageNote = it },
                        label = { Text(if (isUrdu) "نوٹ" else "Note") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveStageNote(editingStageKey!!, editingStageStatus, editingStageNote)
                    editingStageKey = null
                }) {
                    Text(if (isUrdu) "محفوظ کریں" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingStageKey = null }) {
                    Text(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}
