package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Notes that other councils passed on to one of my councils
@Composable
fun InboxScreen(api: ApiClient, onBack: () -> Unit) {
    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    // council id -> name, to show where a note comes from
    var councilNames by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            notes = api.inbox()
            councilNames = api.councils().associate { it.id to it.name }
        } catch (e: Exception) {
            error = "Could not load your inbox"
        }
        loaded = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Header(title = "Inbox", onBack = onBack)
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
        if (loaded && error == null && notes.isEmpty()) {
            Text("Nothing passed on to your councils yet.", modifier = Modifier.padding(16.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(notes, key = { it.id }) { note ->
                NoteCard(note) {
                    // I may not sit on the council the note was written in
                    val from = councilNames[note.councilId] ?: "another council"
                    Text("From: $from", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
