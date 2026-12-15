package org.example.project.routes

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.example.project.LoginRequest
import org.example.project.LoginResponse
import org.example.project.db.Users
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import java.util.Date

private const val TOKEN_VALIDITY_MS = 24 * 60 * 60 * 1000L // 24 hours

fun Route.authRoutes() {
    post("/login") {
        val request = call.receive<LoginRequest>()

        val user = transaction {
            Users.selectAll()
                .where { Users.username eq request.username }
                .singleOrNull()
        }

        // Same answer for "unknown user" and "wrong password",
        // so nobody can find out which usernames exist
        if (user == null || !BCrypt.checkpw(request.password, user[Users.passwordHash])) {
            call.respond(HttpStatusCode.Unauthorized, "Wrong username or password")
            return@post
        }

        val userId = user[Users.id].value
        val response = LoginResponse(
            token = createToken(userId),
            userId = userId,
            displayName = user[Users.displayName],
        )
        call.respond(response)
    }
}

private fun createToken(userId: Int): String {
    val secret = System.getenv("JWT_SECRET")
        ?: error("JWT_SECRET environment variable is not set")

    return JWT.create()
        .withClaim("userId", userId)
        .withExpiresAt(Date(System.currentTimeMillis() + TOKEN_VALIDITY_MS))
        .sign(Algorithm.HMAC256(secret))
}
