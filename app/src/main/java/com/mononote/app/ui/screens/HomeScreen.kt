package com.mononote.app.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mononote.app.R
import com.mononote.app.data.model.TaskItem
import com.mononote.app.ui.components.BadgeVariant
import com.mononote.app.ui.components.ButtonSize
import com.mononote.app.ui.components.ButtonVariant
import com.mononote.app.ui.components.DraggableItem
import com.mononote.app.ui.components.MonoBadge
import com.mononote.app.ui.components.MonoButton
import com.mononote.app.ui.components.MonoCard
import com.mononote.app.ui.components.MonoCheckbox
import com.mononote.app.ui.components.MonoEmptyState
import com.mononote.app.ui.components.MonoTextField
import com.mononote.app.ui.components.dragContainer
import com.mononote.app.ui.components.rememberDragDropState
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography
import com.mononote.app.ui.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToNotes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val colors = MonoTheme.colors

    val activeTasks by viewModel.activeTasks.collectAsState()
    val completedTasks by viewModel.completedTasks.collectAsState()
    val totalActiveCount by viewModel.totalActiveCount.collectAsState()
    val isNotificationEnabled by viewModel.isNotificationEnabled.collectAsState()
    val subtasksMap by viewModel.subtasksMap.collectAsState()
    val swipeRightAction by viewModel.swipeRightAction.collectAsState()
    val swipeLeftAction by viewModel.swipeLeftAction.collectAsState()

    var quickAddText by remember { mutableStateOf("") }
    var isEditorOpen by remember { mutableStateOf(false) }
    var selectedTaskForEdit by remember { mutableStateOf<TaskItem?>(null) }
    var isCompletedSectionExpanded by remember { mutableStateOf(true) }
    val expandedSubtasks = remember { mutableStateMapOf<Long, Boolean>() }

    val listState = rememberLazyListState()
    val dragDropState = rememberDragDropState(
        listState = listState,
        onMove = { fromIndex, toIndex ->
            viewModel.reorderTasks(fromIndex, toIndex, activeTasks)
        },
        onDragEnd = {
            viewModel.saveReorderedTasks(activeTasks)
        }
    )

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (activeTasks.isNotEmpty() || completedTasks.isNotEmpty()) {
                                    val shareText = buildString {
                                        appendLine("MonoNote — Active Tasks (${activeTasks.size}):")
                                        appendLine()
                                        activeTasks.forEach { task ->
                                            append("• ${task.text}")
                                            if (task.dueDate != null) {
                                                val due = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(task.dueDate))
                                                append(" (Due: $due)")
                                            }
                                            appendLine()
                                            subtasksMap[task.id]?.forEach { subtask ->
                                                val status = if (subtask.isCompleted) "[✓]" else "[ ]"
                                                appendLine("    $status ${subtask.text}")
                                            }
                                        }
                                        if (completedTasks.isNotEmpty()) {
                                            appendLine()
                                            appendLine("Completed (${completedTasks.size}):")
                                            completedTasks.forEach { task ->
                                                appendLine("✓ ${task.text}")
                                            }
                                        }
                                    }
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share MonoNote Tasks"))
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share tasks",
                                tint = colors.foreground
                            )
                        }

                        Column {
                            Text(
                                text = "MonoNote",
                                style = Typography.headlineMedium.copy(color = colors.foreground)
                            )
                            Text(
                                text = "$totalActiveCount active tasks",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonoButton(
                            onClick = onNavigateToNotes,
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Sm
                        ) {
                            Text(text = "Notes")
                        }

                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = colors.foreground
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .padding(bottom = 12.dp)
            ) {
                // Quick Add Task Field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MonoTextField(
                        value = quickAddText,
                        onValueChange = { quickAddText = it },
                        placeholder = "Add a task...",
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        singleLine = true,
                        maxLines = 1,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (quickAddText.isNotBlank()) {
                                    viewModel.addTask(text = quickAddText.trim())
                                    quickAddText = ""
                                }
                            }
                        )
                    )

                    MonoButton(
                        onClick = {
                            selectedTaskForEdit = null
                            isEditorOpen = true
                        },
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Md,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Detailed task",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Action Bar: [Archive] [Live Pill] [Delete]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Archive Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.card)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable(enabled = completedTasks.isNotEmpty()) {
                                viewModel.clearCompletedTasks()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_archive),
                            contentDescription = "Archive completed tasks",
                            tint = if (completedTasks.isNotEmpty()) colors.foreground else colors.mutedForeground.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Center: Redesigned High-Contrast Monochrome Live Pill
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isNotificationEnabled) colors.primary else colors.card)
                            .border(
                                width = 1.dp,
                                color = if (isNotificationEnabled) colors.primary else colors.border,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable {
                                viewModel.togglePersistentNotification(!isNotificationEnabled)
                            }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isNotificationEnabled) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isNotificationEnabled) colors.primaryForeground else colors.mutedForeground,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "LIVE",
                                style = Typography.titleMedium.copy(
                                    color = if (isNotificationEnabled) colors.primaryForeground else colors.mutedForeground
                                )
                            )
                        }
                    }

                    // Right: Delete Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.card)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable(enabled = completedTasks.isNotEmpty()) {
                                viewModel.clearCompletedTasks()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete completed tasks",
                            tint = if (completedTasks.isNotEmpty()) colors.foreground else colors.mutedForeground.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .dragContainer(dragDropState),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Active Tasks List
            if (activeTasks.isEmpty() && completedTasks.isEmpty()) {
                item {
                    MonoEmptyState(
                        title = "No tasks yet",
                        description = "Capture your thoughts and tasks. They will seamlessly appear in your lockscreen notification shade.",
                        icon = Icons.Default.Checklist,
                        action = {
                            MonoButton(
                                onClick = {
                                    selectedTaskForEdit = null
                                    isEditorOpen = true
                                },
                                size = ButtonSize.Md
                            ) {
                                Text("Create First Task")
                            }
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = activeTasks,
                    key = { _, item -> item.id }
                ) { index, task ->
                    val subtasks = subtasksMap[task.id] ?: emptyList()
                    val isSubtasksExpanded = expandedSubtasks[task.id] == true

                    DraggableItem(
                        dragDropState = dragDropState,
                        index = index
                    ) { isDragging ->
                        SwipeableTaskCardItem(
                            task = task,
                            subtasks = subtasks,
                            isSubtasksExpanded = isSubtasksExpanded,
                            swipeRightAction = swipeRightAction,
                            swipeLeftAction = swipeLeftAction,
                            onToggleComplete = { viewModel.toggleTask(task.id, it) },
                            onToggleSubtaskComplete = { subtaskId, done ->
                                viewModel.toggleTask(subtaskId, done)
                            },
                            onAddSubtask = { text ->
                                viewModel.addSubtask(task.id, text)
                            },
                            onToggleExpandSubtasks = {
                                expandedSubtasks[task.id] = !isSubtasksExpanded
                            },
                            onEdit = {
                                selectedTaskForEdit = task
                                isEditorOpen = true
                            },
                            onDelete = { viewModel.deleteTask(task.id) }
                        )
                    }
                }

                // Completed Tasks Section
                if (completedTasks.isNotEmpty()) {
                    item(key = "completed_header_section") {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isCompletedSectionExpanded = !isCompletedSectionExpanded }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Completed (${completedTasks.size})",
                                style = Typography.titleMedium.copy(color = colors.mutedForeground)
                            )
                            Icon(
                                imageVector = if (isCompletedSectionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = colors.mutedForeground
                            )
                        }
                    }

                    if (isCompletedSectionExpanded) {
                        itemsIndexed(
                            items = completedTasks,
                            key = { _, item -> "completed_${item.id}" }
                        ) { _, task ->
                            CompletedTaskRow(
                                task = task,
                                onUncheck = { viewModel.toggleTask(task.id, false) },
                                onDelete = { viewModel.deleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet for Full Task Editor
    if (isEditorOpen) {
        TaskEditorSheet(
            initialTask = selectedTaskForEdit,
            existingSubtasks = selectedTaskForEdit?.let { subtasksMap[it.id] } ?: emptyList(),
            onDismiss = { isEditorOpen = false },
            onSave = { text, noteContent, dueDate, hasReminder, isPinned, subtasks, tags ->
                val editing = selectedTaskForEdit
                if (editing == null) {
                    viewModel.addTask(
                        text = text,
                        noteContent = noteContent,
                        dueDate = dueDate,
                        hasReminder = hasReminder,
                        isPinned = isPinned,
                        tags = tags,
                        subtasks = subtasks
                    )
                } else {
                    viewModel.updateTask(
                        task = editing.copy(
                            text = text,
                            noteContent = noteContent,
                            dueDate = dueDate,
                            hasReminder = hasReminder,
                            isPinned = isPinned,
                            tags = tags
                        ),
                        subtasks = subtasks
                    )
                }
            },
            onDelete = selectedTaskForEdit?.let { task ->
                {
                    viewModel.deleteTask(task.id)
                    isEditorOpen = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTaskCardItem(
    task: TaskItem,
    subtasks: List<TaskItem>,
    isSubtasksExpanded: Boolean,
    swipeRightAction: String,
    swipeLeftAction: String,
    onToggleComplete: (Boolean) -> Unit,
    onToggleSubtaskComplete: (Long, Boolean) -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleExpandSubtasks: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MonoTheme.colors

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Swiped Right
                    when (swipeRightAction) {
                        "DELETE" -> {
                            onDelete()
                            true
                        }
                        "COMPLETE" -> {
                            onToggleComplete(!task.isCompleted)
                            false
                        }
                        else -> false
                    }
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    // Swiped Left
                    when (swipeLeftAction) {
                        "COMPLETE" -> {
                            onToggleComplete(!task.isCompleted)
                            false
                        }
                        "DELETE" -> {
                            onDelete()
                            true
                        }
                        else -> false
                    }
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isStartToEnd = direction == SwipeToDismissBoxValue.StartToEnd
            val action = if (isStartToEnd) swipeRightAction else swipeLeftAction

            val backgroundColor = when (action) {
                "DELETE" -> colors.destructive.copy(alpha = 0.85f)
                "COMPLETE" -> colors.secondary
                else -> Color.Transparent
            }

            val icon = when (action) {
                "DELETE" -> Icons.Default.Delete
                "COMPLETE" -> Icons.Default.Check
                else -> Icons.Default.Check
            }

            val iconColor = when (action) {
                "DELETE" -> colors.destructiveForeground
                "COMPLETE" -> colors.foreground
                else -> colors.foreground
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (action != "NONE") {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        enableDismissFromStartToEnd = swipeRightAction != "NONE",
        enableDismissFromEndToStart = swipeLeftAction != "NONE"
    ) {
        TaskCardItem(
            task = task,
            subtasks = subtasks,
            isSubtasksExpanded = isSubtasksExpanded,
            onToggleComplete = onToggleComplete,
            onToggleSubtaskComplete = onToggleSubtaskComplete,
            onAddSubtask = onAddSubtask,
            onToggleExpandSubtasks = onToggleExpandSubtasks,
            onEdit = onEdit
        )
    }
}

@Composable
fun TaskCardItem(
    task: TaskItem,
    subtasks: List<TaskItem>,
    isSubtasksExpanded: Boolean,
    onToggleComplete: (Boolean) -> Unit,
    onToggleSubtaskComplete: (Long, Boolean) -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleExpandSubtasks: () -> Unit,
    onEdit: () -> Unit
) {
    val colors = MonoTheme.colors
    var newSubtaskInput by remember { mutableStateOf("") }

    MonoCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        onClick = onEdit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox
                MonoCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggleComplete
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Task Text & Meta
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (task.isPinned) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = colors.foreground,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 4.dp)
                            )
                        }
                        Text(
                            text = task.text,
                            style = Typography.titleMedium.copy(color = colors.foreground)
                        )
                    }

                    // Metadata Row: Reminder & Subtasks badge
                    if (task.dueDate != null || subtasks.isNotEmpty() || task.noteContent.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            task.dueDate?.let { due ->
                                val dueText = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(due))
                                MonoBadge(
                                    text = dueText,
                                    variant = BadgeVariant.Secondary,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(11.dp)
                                                .padding(end = 3.dp),
                                            tint = colors.foreground
                                        )
                                    }
                                )
                            }

                            if (subtasks.isNotEmpty()) {
                                val completedCount = subtasks.count { it.isCompleted }
                                MonoBadge(
                                    text = "$completedCount/${subtasks.size} subtasks",
                                    variant = BadgeVariant.Outline
                                )
                            }
                        }
                    }
                }

                // Subtask expansion chevron toggle
                IconButton(
                    onClick = onToggleExpandSubtasks,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isSubtasksExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand subtasks",
                        tint = if (subtasks.isNotEmpty()) colors.foreground else colors.mutedForeground.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Icon(
                    imageVector = Icons.Default.DragIndicator,
                    contentDescription = "Drag handle",
                    tint = colors.mutedForeground.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Expanded Nested Subtasks Checklist & Inline Subtask Addition
            AnimatedVisibility(
                visible = isSubtasksExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp, top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(
                        color = colors.border,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    subtasks.forEach { subtask ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonoCheckbox(
                                checked = subtask.isCompleted,
                                onCheckedChange = { onToggleSubtaskComplete(subtask.id, it) },
                                size = 18.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = subtask.text,
                                style = Typography.bodyMedium.copy(
                                    color = if (subtask.isCompleted) colors.mutedForeground else colors.foreground,
                                    textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                            )
                        }
                    }

                    // Quick inline subtask input
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MonoTextField(
                            value = newSubtaskInput,
                            onValueChange = { newSubtaskInput = it },
                            placeholder = "+ Add subtask...",
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            singleLine = true,
                            maxLines = 1,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newSubtaskInput.isNotBlank()) {
                                        onAddSubtask(newSubtaskInput.trim())
                                        newSubtaskInput = ""
                                    }
                                }
                            )
                        )

                        MonoButton(
                            onClick = {
                                if (newSubtaskInput.isNotBlank()) {
                                    onAddSubtask(newSubtaskInput.trim())
                                    newSubtaskInput = ""
                                }
                            },
                            variant = ButtonVariant.Secondary,
                            size = ButtonSize.Sm
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add subtask", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompletedTaskRow(
    task: TaskItem,
    onUncheck: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MonoTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.muted.copy(alpha = 0.45f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            MonoCheckbox(
                checked = true,
                onCheckedChange = { onUncheck() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = task.text,
                style = Typography.bodyLarge.copy(
                    color = colors.mutedForeground,
                    textDecoration = TextDecoration.LineThrough
                )
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = colors.mutedForeground,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

