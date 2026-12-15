package org.example.project.db

import org.example.project.Role
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

// IntIdTable adds an auto-increment "id" primary key column
object Users : IntIdTable() {
    val username = varchar("username", 50).uniqueIndex()
    val displayName = varchar("display_name", 100)
    val passwordHash = varchar("password_hash", 60) // BCrypt hashes are always 60 characters
}

object Councils : IntIdTable() {
    val name = varchar("name", 100)
}

// Which user sits on which council, and with which role
object Memberships : Table("memberships") {
    val user = reference("user_id", Users)
    val council = reference("council_id", Councils)
    val role = enumerationByName("role", 10, Role::class)

    override val primaryKey = PrimaryKey(user, council)
}

object Notes : IntIdTable() {
    val council = reference("council_id", Councils)
    val author = reference("author_id", Users)
    val title = varchar("title", 200)
    val content = text("content")
    val createdAt = long("created_at") // epoch millis
}

// A note that is "passed on" gets one row per council it is sent to
object NoteTargets : Table("note_targets") {
    val note = reference("note_id", Notes, onDelete = ReferenceOption.CASCADE)
    val council = reference("council_id", Councils)

    override val primaryKey = PrimaryKey(note, council)
}

object Tasks : IntIdTable() {
    val council = reference("council_id", Councils)
    val createdBy = reference("created_by", Users)
    val title = varchar("title", 200)
    val description = text("description")
    val deadline = long("deadline") // epoch millis
}

// No rows for a task = the task is for the whole council
object TaskAssignees : Table("task_assignees") {
    val task = reference("task_id", Tasks, onDelete = ReferenceOption.CASCADE)
    val user = reference("user_id", Users)

    override val primaryKey = PrimaryKey(task, user)
}
