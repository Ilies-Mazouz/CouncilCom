package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(
    api: ApiClient,
    council: Council,
    onBack: () -> Unit,
) {
    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    // The note whose pass-on dialog is open, or null when no dialog is shown
    var passingOn by remember { mutableStateOf<Note?>(null) }
    val scope = rememberCoroutineScope()

    // Load again whenever another council is opened
    LaunchedEffect(council.id) {
        try {
            notes = api.notes(council.id)
        } catch (e: Exception) {
            error = "Could not load the notes"
        }
    }

    fun addNote() {
        scope.launch {
            try {
                val note = api.createNote(council.id, title, content)
                // Newest first, same order as the server
                notes = listOf(note) + notes
                title = ""
                content = ""
                error = null
            } catch (e: Exception) {
                error = "Could not save the note"
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Header(title = "${council.name} (${council.role.name.lowercase()})", onBack = onBack)

        // Form for a new note
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Note") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = { addNote() }, enabled = title.isNotBlank() && content.isNotBlank()) {
                Text("Add note")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(notes, key = { it.id }) { note ->
                NoteCard(note) {
                    TextButton(onClick = { passingOn = note }) { Text("Pass on") }
                }
            }
        }
    }

    // Shown on top of the screen while passingOn is set
    passingOn?.let { note ->
        PassOnDialog(
            api,
            note,
            onDone = { count ->
                message = "\"${note.title}\" passed on to $count council(s)"
                passingOn = null
            },
            onDismiss = { passingOn = null },
        )
    }
}

// One note: title, author + date, text. Reused by the inbox.
@Composable
fun NoteCard(note: Note, footer: @Composable () -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${note.authorName} · ${formatDate(note.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(note.content)
            footer()
        }
    }
}
