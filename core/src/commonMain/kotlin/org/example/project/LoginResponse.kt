package org.example.project

import kotlinx.serialization.Serializable

// The client sends the token back in the Authorization header of every request
@Serializable
data class LoginResponse(
    val token: String,
    val userId: Int,
    val displayName: String,
)
