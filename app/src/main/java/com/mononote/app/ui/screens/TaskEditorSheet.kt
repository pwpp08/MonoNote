package com.mononote.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mononote.app.data.model.TaskItem
import com.mononote.app.ui.components.BadgeVariant
import com.mononote.app.ui.components.ButtonSize
import com.mononote.app.ui.components.ButtonVariant
import com.mononote.app.ui.components.MonoBadge
import com.mononote.app.ui.components.MonoButton
import com.mononote.app.ui.components.MonoCheckbox
import com.mononote.app.ui.components.MonoTextField
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    initialTask: TaskItem?,
    existingSubtasks: List<TaskItem> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        text: String,
        noteContent: String,
        dueDate: Long?,
        hasReminder: Boolean,
        isPinned: Boolean,
        subtasks: List<String>,
        tags: List<String>
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = MonoTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var taskText by remember { mutableStateOf(initialTask?.text ?: "") }
    var noteContent by remember { mutableStateOf(initialTask?.noteContent ?: "") }
    var dueDate by remember { mutableStateOf(initialTask?.dueDate) }
    var hasReminder by remember { mutableStateOf(initialTask?.hasReminder ?: false) }
    var isPinned by remember { mutableStateOf(initialTask?.isPinned ?: false) }
    var showDetailsField by remember { mutableStateOf(initialTask?.noteContent?.isNotBlank() == true) }
    var showReminderPicker by remember { mutableStateOf(initialTask?.dueDate != null) }

    val subtasksList = remember {
        mutableStateListOf<String>().apply {
            addAll(existingSubtasks.map { it.text })
        }
    }
    var newSubtaskText by remember { mutableStateOf("") }

    val tagList = remember {
        mutableStateListOf<String>().apply {
            initialTask?.tags?.let { addAll(it) }
        }
    }

    fun openDateTimePicker() {
        val calendar = Calendar.getInstance()
        dueDate?.let { calendar.timeInMillis = it }

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        dueDate = calendar.timeInMillis
                        hasReminder = true
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        contentColor = colors.foreground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.border)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialTask == null) "New task" else "Edit task",
                    style = Typography.titleLarge.copy(color = colors.foreground)
                )

                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Task",
                            tint = colors.destructive
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Task Text Field
            MonoTextField(
                value = taskText,
                onValueChange = { taskText = it },
                placeholder = "What needs to be done?",
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (taskText.isNotBlank()) {
                            onSave(
                                taskText.trim(),
                                noteContent.trim(),
                                dueDate,
                                hasReminder,
                                isPinned,
                                subtasksList.toList(),
                                tagList.toList()
                            )
                            onDismiss()
                        }
                    }
                )
            )

            // Reminder & details active pills
            if (dueDate != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dueStr = SimpleDateFormat("EEE, MMM dd, HH:mm", Locale.getDefault()).format(Date(dueDate!!))
                    MonoBadge(
                        text = dueStr,
                        variant = BadgeVariant.Secondary,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp).padding(end = 2.dp),
                                tint = colors.foreground
                            )
                        }
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear reminder",
                        tint = colors.mutedForeground,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                dueDate = null
                                hasReminder = false
                            }
                    )
                }
            }

            // Quick reminder chip presets
            if (showReminderPicker) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Quick Reminders",
                    style = Typography.labelSmall.copy(color = colors.mutedForeground)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Today 12:00
                    MonoButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 12)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            dueDate = cal.timeInMillis
                            hasReminder = true
                        },
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Today 12:00", style = Typography.labelSmall)
                    }

                    // Today 18:00
                    MonoButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 18)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            dueDate = cal.timeInMillis
                            hasReminder = true
                        },
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Today 18:00", style = Typography.labelSmall)
                    }

                    // Tomorrow 09:00
                    MonoButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                add(Calendar.DAY_OF_YEAR, 1)
                                set(Calendar.HOUR_OF_DAY, 9)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            dueDate = cal.timeInMillis
                            hasReminder = true
                        },
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Tmrw 09:00", style = Typography.labelSmall)
                    }

                    // Custom
                    MonoButton(
                        onClick = { openDateTimePicker() },
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Sm
                    ) {
                        Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Pick date/time", modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Attached Details (Optional)
            if (showDetailsField) {
                Spacer(modifier = Modifier.height(12.dp))
                MonoTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    placeholder = "Add details / description...",
                    singleLine = false,
                    maxLines = 3
                )
            }

            // Subtasks Section
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Subtasks (${subtasksList.size})",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                subtasksList.forEachIndexed { index, subtask ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.secondary)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "• $subtask",
                            style = Typography.bodySmall.copy(color = colors.foreground),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove subtask",
                            tint = colors.mutedForeground,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { subtasksList.removeAt(index) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MonoTextField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it },
                        placeholder = "Add subtask...",
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newSubtaskText.isNotBlank()) {
                                    subtasksList.add(newSubtaskText.trim())
                                    newSubtaskText = ""
                                }
                            }
                        )
                    )
                    MonoButton(
                        onClick = {
                            if (newSubtaskText.isNotBlank()) {
                                subtasksList.add(newSubtaskText.trim())
                                newSubtaskText = ""
                            }
                        },
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Sm
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Toolbar Row (Photo 3 Style): [≡ Details] [🕒 Time] [⭐ Pin] ---------------- [Save]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Details toggle icon
                    IconButton(
                        onClick = { showDetailsField = !showDetailsField },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Toggle Details",
                            tint = if (showDetailsField || noteContent.isNotBlank()) colors.foreground else colors.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Reminder toggle icon
                    IconButton(
                        onClick = {
                            showReminderPicker = !showReminderPicker
                            if (showReminderPicker && dueDate == null) {
                                openDateTimePicker()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Toggle Reminder",
                            tint = if (dueDate != null || showReminderPicker) colors.foreground else colors.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Star / Pin icon
                    IconButton(
                        onClick = { isPinned = !isPinned },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = "Toggle Pin / Star",
                            tint = if (isPinned) colors.primary else colors.mutedForeground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                MonoButton(
                    onClick = {
                        if (taskText.isNotBlank()) {
                            onSave(
                                taskText.trim(),
                                noteContent.trim(),
                                dueDate,
                                hasReminder,
                                isPinned,
                                subtasksList.toList(),
                                tagList.toList()
                            )
                            onDismiss()
                        }
                    },
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Md
                ) {
                    Text(text = "Save")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
