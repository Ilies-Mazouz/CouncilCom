package org.example.project.db

import org.example.project.Role
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

// Fills an empty database with sample data so the app has something to show.
// Every sample user gets the same test password.
object Seed {

    private const val TEST_PASSWORD = "test123"

    fun run() = transaction {
        // Only seed on the very first start
        if (Users.selectAll().count() > 0) return@transaction

        val alice = addUser("alice", "Alice Peeters")
        val bram = addUser("bram", "Bram Janssens")
        val chloe = addUser("chloe", "Chloé Dubois")
        val daan = addUser("daan", "Daan Maes")

        val asr = addCouncil("ASR")
        val srs = addCouncil("SRS D&T")
        val sports = addCouncil("UAB Sports Council")

        // Alice sits on all three councils
        addMembership(alice, asr, Role.CHAIR)
        addMembership(alice, srs, Role.MEMBER)
        addMembership(alice, sports, Role.MEMBER)
        addMembership(bram, srs, Role.CHAIR)
        addMembership(bram, asr, Role.MEMBER)
        addMembership(chloe, sports, Role.CHAIR)
        addMembership(daan, asr, Role.MEMBER)
        addMembership(daan, sports, Role.MEMBER)

        val budgetNote = addNote(
            asr, alice, "Budget 2027",
            "The student budget will be voted on in the January meeting.",
        )
        addNote(
            srs, bram, "New exam schedule",
            "Exams in D&T move one week later. Feedback welcome before Friday.",
        )
        addNote(
            sports, chloe, "Sports hall opening hours",
            "The sports hall stays open until 22:00 from next semester.",
        )

        // The budget note is passed on from ASR to the other two councils
        NoteTargets.insert {
            it[note] = budgetNote
            it[council] = srs
        }
        NoteTargets.insert {
            it[note] = budgetNote
            it[council] = sports
        }
    }

    private fun addUser(username: String, displayName: String): EntityID<Int> =
        Users.insertAndGetId {
            it[Users.username] = username
            it[Users.displayName] = displayName
            // Only the hash is stored, never the password itself
            it[Users.passwordHash] = BCrypt.hashpw(TEST_PASSWORD, BCrypt.gensalt())
        }

    private fun addCouncil(name: String): EntityID<Int> =
        Councils.insertAndGetId {
            it[Councils.name] = name
        }

    private fun addMembership(user: EntityID<Int>, council: EntityID<Int>, role: Role) {
        Memberships.insert {
            it[Memberships.user] = user
            it[Memberships.council] = council
            it[Memberships.role] = role
        }
    }

    private fun addNote(
        council: EntityID<Int>,
        author: EntityID<Int>,
        title: String,
        content: String,
    ): EntityID<Int> =
        Notes.insertAndGetId {
            it[Notes.council] = council
            it[Notes.author] = author
            it[Notes.title] = title
            it[Notes.content] = content
            it[Notes.createdAt] = System.currentTimeMillis()
        }
}
