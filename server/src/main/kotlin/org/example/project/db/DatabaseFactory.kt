package org.example.project.db

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseFactory {
    // H2 stores everything in one file: ./data/councilcom.mv.db
    private const val URL = "jdbc:h2:file:./data/councilcom"

    fun init() {
        Database.connect(URL, driver = "org.h2.Driver", user = "sa", password = "")
        transaction {
            // Creates the tables that don't exist yet
            SchemaUtils.create(
                Users, Councils, Memberships,
                Notes, NoteTargets,
                Tasks, TaskAssignees,
            )
        }
        Seed.run()
    }
}
