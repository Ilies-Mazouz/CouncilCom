package org.example.project

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch

// Lets the user pick the councils a note should be passed on to.
// Only my other councils are shown, not the council the note was written in.
@Composable
fun PassOnDialog(
    api: ApiClient,
    note: Note,
    onDone: (passedOnTo: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var councils by remember { mutableStateOf<List<Council>>(emptyList()) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(note.id) {
        try {
            councils = api.councils().filter { it.id != note.councilId }
        } catch (e: Exception) {
            error = "Could not load your councils"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pass on \"${note.title}\"") },
        text = {
            Column {
                if (councils.isEmpty() && error == null) {
                    Text("You have no other councils.")
                }
                councils.forEach { council ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = council.id in selected,
                            // A new Set every time, so Compose sees the change
                            onCheckedChange = { checked ->
                                selected = if (checked) selected + council.id else selected - council.id
                            },
                        )
                        Text(council.name)
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.isNotEmpty(),
                onClick = {
                    scope.launch {
                        try {
                            api.passOn(note.id, selected.toList())
                            onDone(selected.size)
                        } catch (e: Exception) {
                            error = "Could not pass on the note"
                        }
                    }
                },
            ) { Text("Pass on") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
