package org.example.project.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

// Name of the auth configuration, used later in authenticate(JWT_AUTH) { ... }
const val JWT_AUTH = "auth-jwt"

// What a valid token tells us: who is calling
data class UserPrincipal(val userId: Int)

// Used both to sign tokens (login) and to check them (here)
fun jwtAlgorithm(): Algorithm {
    val secret = System.getenv("JWT_SECRET")
        ?: error("JWT_SECRET environment variable is not set")
    return Algorithm.HMAC256(secret)
}

fun Application.configureSecurity() {
    // Read once at startup: the server refuses to start without a secret
    val algorithm = jwtAlgorithm()

    install(Authentication) {
        jwt(JWT_AUTH) {
            realm = "CouncilCom"
            // Checks the signature and the "exp" date of every token
            verifier(JWT.require(algorithm).build())
            // Runs after the token is verified: turn it into a UserPrincipal
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                if (userId != null) UserPrincipal(userId) else null
            }
            // Answer when the token is missing, invalid or expired
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, "Missing or invalid token")
            }
        }
    }
}

// The id of the logged-in user. Only use inside authenticate(JWT_AUTH) { ... },
// where Ktor guarantees a valid token.
fun ApplicationCall.userId(): Int = principal<UserPrincipal>()!!.userId
