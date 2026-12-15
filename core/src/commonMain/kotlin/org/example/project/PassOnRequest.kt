package org.example.project

import kotlinx.serialization.Serializable

// The councils a note should be passed on to
@Serializable
data class PassOnRequest(
    val councilIds: List<Int>,
)
