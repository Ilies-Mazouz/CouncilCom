package org.example.project.routes

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.Role
import org.example.project.Task
import org.example.project.TaskRequest
import org.example.project.db.Councils
import org.example.project.db.Memberships
import org.example.project.db.TaskAssignees
import org.example.project.db.Tasks
import org.example.project.db.Users
import org.example.project.plugins.userId
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Route.taskRoutes() {
    post("/councils/{id}/tasks") {
        val userId = call.userId()
        val councilId = call.parameters["id"]?.toIntOrNull()
        if (councilId == null) {
            call.respond(HttpStatusCode.BadRequest, "Invalid council id")
            return@post
        }
        val request = call.receive<TaskRequest>()

        // Only a chair of this council may create tasks
        val myRole = transaction { roleIn(councilId, userId) }
        if (myRole != Role.CHAIR) {
            call.respond(HttpStatusCode.Forbidden, "Only the chair can create tasks")
            return@post
        }

        val task = transaction {
            // Every assignee must be a member of this council
            val memberIds = Memberships.selectAll()
                .where { Memberships.council eq councilId }
                .map { it[Memberships.user].value }
            if (!memberIds.containsAll(request.assigneeIds)) return@transaction null

            val taskId = Tasks.insertAndGetId {
                it[council] = councilId
                it[createdBy] = userId
                it[title] = request.title
                it[description] = request.description
                it[deadline] = request.deadline
            }
            TaskAssignees.batchInsert(request.assigneeIds.distinct()) { assigneeId ->
                this[TaskAssignees.task] = taskId
                this[TaskAssignees.user] = assigneeId
            }

            (Tasks innerJoin Councils innerJoin Users)
                .selectAll()
                .where { Tasks.id eq taskId }
                .single()
                .toTask(request.assigneeIds.distinct())
        }

        if (task == null) {
            call.respond(HttpStatusCode.BadRequest, "Assignees must be members of the council")
        } else {
            call.respond(HttpStatusCode.Created, task)
        }
    }

    get("/tasks") {
        val userId = call.userId()

        val tasks = transaction {
            val myCouncils = Memberships.selectAll()
                .where { Memberships.user eq userId }
                .map { it[Memberships.council].value }

            // All tasks of my councils, joined with council name and creator
            val rows = (Tasks innerJoin Councils innerJoin Users)
                .selectAll()
                .where { Tasks.council inList myCouncils }
                .orderBy(Tasks.deadline)
                .toList()

            // task id -> the user ids it is assigned to
            val assignees = TaskAssignees.selectAll()
                .where { TaskAssignees.task inList rows.map { it[Tasks.id] } }
                .groupBy({ it[TaskAssignees.task].value }, { it[TaskAssignees.user].value })

            rows
                .map { row -> row.toTask(assignees[row[Tasks.id].value] ?: emptyList()) }
                // Mine = for the whole council, or I'm one of the assignees
                .filter { it.assigneeIds.isEmpty() || userId in it.assigneeIds }
        }
        call.respond(tasks)
    }
}

// The user's role in a council, or null if they are not a member.
// Also used by the note routes. Call it inside a transaction.
internal fun roleIn(councilId: Int, userId: Int): Role? =
    Memberships.selectAll()
        .where { (Memberships.council eq councilId) and (Memberships.user eq userId) }
        .singleOrNull()
        ?.get(Memberships.role)

// Tasks joined with Councils and Users (the creator): one row becomes one Task DTO
private fun ResultRow.toTask(assigneeIds: List<Int>) = Task(
    id = this[Tasks.id].value,
    councilId = this[Tasks.council].value,
    councilName = this[Councils.name],
    title = this[Tasks.title],
    description = this[Tasks.description],
    deadline = this[Tasks.deadline],
    createdByName = this[Users.displayName],
    assigneeIds = assigneeIds,
)
