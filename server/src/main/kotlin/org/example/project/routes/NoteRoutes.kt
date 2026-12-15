package org.example.project.routes

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Note
import org.example.project.NoteRequest
import org.example.project.db.Councils
import org.example.project.db.Notes
import org.example.project.db.Users
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

// Until login exists every note is written by user 1 (replaced in step 3.4)
private const val TEMP_USER_ID = 1

fun Route.noteRoutes() {
    route("/councils/{id}/notes") {

        get {
            val councilId = call.parameters["id"]?.toIntOrNull()
            if (councilId == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid council id")
                return@get
            }

            val notes = transaction {
                (Notes innerJoin Users)
                    .selectAll()
                    .where { Notes.council eq councilId }
                    .orderBy(Notes.createdAt, SortOrder.DESC)
                    .map { row ->
                        Note(
                            id = row[Notes.id].value,
                            councilId = row[Notes.council].value,
                            authorName = row[Users.displayName],
                            title = row[Notes.title],
                            content = row[Notes.content],
                            createdAt = row[Notes.createdAt],
                        )
                    }
            }
            call.respond(notes)
        }

        post {
            val councilId = call.parameters["id"]?.toIntOrNull()
            if (councilId == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid council id")
                return@post
            }
            val request = call.receive<NoteRequest>()

            val note = transaction {
                // A note needs an existing council (foreign key)
                val councilExists = Councils.selectAll()
                    .where { Councils.id eq councilId }
                    .count() > 0
                if (!councilExists) return@transaction null

                val author = Users.selectAll()
                    .where { Users.id eq TEMP_USER_ID }
                    .single()
                val now = System.currentTimeMillis()
                val noteId = Notes.insertAndGetId {
                    it[council] = councilId
                    it[Notes.author] = TEMP_USER_ID
                    it[title] = request.title
                    it[content] = request.content
                    it[createdAt] = now
                }
                Note(
                    id = noteId.value,
                    councilId = councilId,
                    authorName = author[Users.displayName],
                    title = request.title,
                    content = request.content,
                    createdAt = now,
                )
            }

            if (note == null) {
                call.respond(HttpStatusCode.NotFound, "Council not found")
            } else {
                call.respond(HttpStatusCode.Created, note)
            }
        }
    }
}
