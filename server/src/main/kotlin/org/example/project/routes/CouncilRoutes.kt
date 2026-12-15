package org.example.project.routes

import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Council
import org.example.project.db.Councils
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Route.councilRoutes() {
    get("/councils") {
        val councils = transaction {
            // Turn every database row into a Council DTO
            Councils.selectAll().map { row ->
                Council(
                    id = row[Councils.id].value,
                    name = row[Councils.name],
                )
            }
        }
        call.respond(councils)
    }
}
