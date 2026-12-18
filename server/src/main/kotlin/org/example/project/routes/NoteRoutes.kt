package org.example.project.routes

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Note
import org.example.project.NoteRequest
import org.example.project.PassOnRequest
import org.example.project.db.Councils
import org.example.project.db.Memberships
import org.example.project.db.NoteTargets
import org.example.project.db.Notes
import org.example.project.db.Users
import org.example.project.plugins.userId
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Route.noteRoutes() {
    route("/councils/{id}/notes") {

        get {
            val councilId = call.parameters["id"]?.toIntOrNull()
            if (councilId == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid council id")
                return@get
            }
            val userId = call.userId()

            // Only members of the council may read its notes
            if (transaction { roleIn(councilId, userId) } == null) {
                call.respond(HttpStatusCode.Forbidden, "You are not a member of this council")
                return@get
            }

            val notes = transaction {
                (Notes innerJoin Users)
                    .selectAll()
                    .where { Notes.council eq councilId }
                    .orderBy(Notes.createdAt, SortOrder.DESC)
                    .map { it.toNote() }
            }
            call.respond(notes)
        }

        post {
            val councilId = call.parameters["id"]?.toIntOrNull()
            if (councilId == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid council id")
                return@post
            }
            val userId = call.userId()
            val request = call.receive<NoteRequest>()

            // Only members may write in a council (so the council also exists)
            if (transaction { roleIn(councilId, userId) } == null) {
                call.respond(HttpStatusCode.Forbidden, "You are not a member of this council")
                return@post
            }

            val note = transaction {
                val author = Users.selectAll()
                    .where { Users.id eq userId }
                    .single()
                val now = System.currentTimeMillis()
                val noteId = Notes.insertAndGetId {
                    it[council] = councilId
                    it[Notes.author] = userId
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

            call.respond(HttpStatusCode.Created, note)
        }
    }

    post("/notes/{id}/pass-on") {
        val noteId = call.parameters["id"]?.toIntOrNull()
        if (noteId == null) {
            call.respond(HttpStatusCode.BadRequest, "Invalid note id")
            return@post
        }
        val userId = call.userId()
        val request = call.receive<PassOnRequest>()

        // The council the note was written in, or null if the note doesn't exist
        val noteCouncilId = transaction {
            Notes.selectAll()
                .where { Notes.id eq noteId }
                .singleOrNull()
                ?.get(Notes.council)?.value
        }
        if (noteCouncilId == null) {
            call.respond(HttpStatusCode.NotFound, "Note not found")
            return@post
        }
        // Only members of the note's council may pass it on
        if (transaction { roleIn(noteCouncilId, userId) } == null) {
            call.respond(HttpStatusCode.Forbidden, "You are not a member of this council")
            return@post
        }

        transaction {
            // Keep only councils that exist
            val existingCouncils = Councils.selectAll()
                .where { Councils.id inList request.councilIds }
                .map { it[Councils.id].value }
            // Skip the note's own council and councils it was already passed to
            val alreadyTargeted = NoteTargets.selectAll()
                .where { NoteTargets.note eq noteId }
                .map { it[NoteTargets.council].value }
            val newTargets = existingCouncils
                .filter { it != noteCouncilId }
                .filter { it !in alreadyTargeted }

            NoteTargets.batchInsert(newTargets) { councilId ->
                this[NoteTargets.note] = noteId
                this[NoteTargets.council] = councilId
            }
        }
        call.respond(HttpStatusCode.NoContent)
    }

    get("/inbox") {
        val userId = call.userId()

        val notes = transaction {
            // The councils the current user sits on
            val myCouncils = Memberships.select(Memberships.council)
                .where { Memberships.user eq userId }
                .map { it[Memberships.council].value }

            (Notes innerJoin Users innerJoin NoteTargets)
                .selectAll()
                .where { NoteTargets.council inList myCouncils }
                .orderBy(Notes.createdAt, SortOrder.DESC)
                .map { it.toNote() }
                // A note passed on to two of my councils should show only once
                .distinctBy { it.id }
        }
        call.respond(notes)
    }
}

// Notes joined with Users: one row becomes one Note DTO
private fun ResultRow.toNote() = Note(
    id = this[Notes.id].value,
    councilId = this[Notes.council].value,
    authorName = this[Users.displayName],
    title = this[Notes.title],
    content = this[Notes.content],
    createdAt = this[Notes.createdAt],
)
