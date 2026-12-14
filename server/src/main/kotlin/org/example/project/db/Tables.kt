package org.example.project.db

import org.example.project.Role
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

// IntIdTable adds an auto-increment "id" primary key column
object Users : IntIdTable() {
    val username = varchar("username", 50).uniqueIndex()
    val displayName = varchar("display_name", 100)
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
