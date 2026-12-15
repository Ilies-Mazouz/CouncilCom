package org.example.project

import kotlinx.serialization.Serializable

// What the client sends to create a note
@Serializable
data class NoteRequest(
    val title: String,
    val content: String,
)
