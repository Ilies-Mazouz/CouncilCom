package org.example.project

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.plugins.configureSerialization

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    configureSerialization()
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }
        get("/councils") {
            val councils = listOf(
                Council(1, "Student Council"),
                Council(2, "Faculty Council"),
                Council(3, "Education Committee"),
            )
            call.respond(councils)
        }
    }
}
