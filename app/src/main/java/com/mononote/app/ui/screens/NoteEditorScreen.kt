package com.mononote.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mononote.app.data.model.NoteItem
import com.mononote.app.ui.components.ButtonSize
import com.mononote.app.ui.components.ButtonVariant
import com.mononote.app.ui.components.MonoButton
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography
import com.mononote.app.ui.viewmodel.NotesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import android.content.Intent
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: Long,
    onNavigateBack: () -> Unit,
    viewModel: NotesViewModel = viewModel()
) {
    val context = LocalContext.current
    val colors = MonoTheme.colors

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var noteLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        if (noteId != 0L) {
            val notesList = viewModel.notes.value
            val existing = notesList.firstOrNull { it.id == noteId }
            if (existing != null) {
                title = existing.title
                content = existing.content
                isPinned = existing.isPinned
            }
        }
        noteLoaded = true
    }

    val wordCount = if (content.isBlank()) 0 else content.trim().split("\\s+".toRegex()).size
    val charCount = content.length

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.saveNote(noteId, title, content, isPinned, emptyList())
                    onNavigateBack()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.foreground
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = {
                        val shareText = buildString {
                            if (title.isNotBlank()) {
                                appendLine(title)
                                appendLine()
                            }
                            append(content)
                        }
                        if (shareText.isNotBlank()) {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Note"))
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Note",
                            tint = colors.foreground
                        )
                    }

                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (isPinned) colors.primary else colors.mutedForeground
                        )
                    }

                    if (noteId != 0L) {
                        IconButton(onClick = {
                            viewModel.deleteNote(NoteItem(id = noteId, title = title, content = content))
                            onNavigateBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = colors.destructive
                            )
                        }
                    }

                    MonoButton(
                        onClick = {
                            viewModel.saveNote(noteId, title, content, isPinned, emptyList())
                            onNavigateBack()
                        },
                        variant = ButtonVariant.Default,
                        size = ButtonSize.Sm
                    ) {
                        Text("Done")
                    }
                }
            }
        },
        bottomBar = {
            // Word & Character count footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.card)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$wordCount words • $charCount characters",
                    style = Typography.labelSmall.copy(color = colors.mutedForeground)
                )
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    style = Typography.labelSmall.copy(color = colors.mutedForeground)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Note Title Input
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = Typography.headlineMedium.copy(color = colors.foreground),
                cursorBrush = SolidColor(colors.foreground),
                singleLine = true,
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            text = "Title",
                            style = Typography.headlineMedium.copy(color = colors.mutedForeground)
                        )
                    }
                    inner()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Note Markdown Body Input
            BasicTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                textStyle = Typography.bodyLarge.copy(color = colors.foreground, lineHeight = Typography.bodyLarge.lineHeight),
                cursorBrush = SolidColor(colors.foreground),
                decorationBox = { inner ->
                    if (content.isEmpty()) {
                        Text(
                            text = "Start writing your note...",
                            style = Typography.bodyLarge.copy(color = colors.mutedForeground)
                        )
                    }
                    inner()
                }
            )
        }
    }
}
