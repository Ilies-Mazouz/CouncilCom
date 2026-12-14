package org.example.project.routes

import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Council

fun Route.councilRoutes() {
    get("/councils") {
        val councils = listOf(
            Council(1, "Student Council"),
            Council(2, "Faculty Council"),
            Council(3, "Education Committee"),
        )
        call.respond(councils)
    }
}
