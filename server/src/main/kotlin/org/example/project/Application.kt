package org.example.project

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.db.DatabaseFactory
import org.example.project.plugins.configureSerialization
import org.example.project.plugins.JWT_AUTH
import org.example.project.plugins.configureSecurity
import org.example.project.routes.authRoutes
import org.example.project.routes.councilRoutes
import org.example.project.routes.noteRoutes
import org.example.project.routes.taskRoutes

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()
    configureSerialization()
    configureSecurity()
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }
        authRoutes()
        // Everything in here needs a valid token
        authenticate(JWT_AUTH) {
            councilRoutes()
            noteRoutes()
            taskRoutes()
        }
    }
}
