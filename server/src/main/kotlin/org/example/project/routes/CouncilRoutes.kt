package org.example.project.routes

import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Council
import org.example.project.db.Councils
import org.example.project.db.Memberships
import org.example.project.plugins.userId
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Route.councilRoutes() {
    get("/councils") {
        val userId = call.userId()

        val councils = transaction {
            // Only the councils I'm a member of, with my role in each
            (Councils innerJoin Memberships)
                .selectAll()
                .where { Memberships.user eq userId }
                .orderBy(Councils.name)
                .map { row ->
                    Council(
                        id = row[Councils.id].value,
                        name = row[Councils.name],
                        role = row[Memberships.role],
                    )
                }
        }
        call.respond(councils)
    }
}
