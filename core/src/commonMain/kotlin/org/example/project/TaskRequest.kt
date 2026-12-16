package org.example.project

import kotlinx.serialization.Serializable

// What a chair sends to create a task
@Serializable
data class TaskRequest(
    val title: String,
    val description: String,
    val deadline: Long, // epoch millis
    val assigneeIds: List<Int> = emptyList(), // empty = the whole council
)
