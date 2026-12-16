package org.example.project

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int,
    val councilId: Int,
    val councilName: String,
    val title: String,
    val description: String,
    val deadline: Long, // epoch millis
    val createdByName: String,
    val assigneeIds: List<Int>, // empty = the whole council
)
