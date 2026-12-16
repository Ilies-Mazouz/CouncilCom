package org.example.project

import kotlinx.serialization.Serializable

// role = the logged-in user's role in this council
@Serializable
data class Council(val id: Int, val name: String, val role: Role)
