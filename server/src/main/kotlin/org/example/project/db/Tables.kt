package org.example.project.db

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

// IntIdTable adds an auto-increment "id" primary key column
object Users : IntIdTable() {
    val username = varchar("username", 50).uniqueIndex()
    val displayName = varchar("display_name", 100)
}

object Councils : IntIdTable() {
    val name = varchar("name", 100)
}
