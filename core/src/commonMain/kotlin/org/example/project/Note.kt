package org.example.project

import kotlinx.serialization.Serializable

// A note as the server sends it to the client
@Serializable
data class Note(
    val id: Int,
    val councilId: Int,
    val authorName: String,
    val title: String,
    val content: String,
    val createdAt: Long, // epoch millis
)
