package org.example.project

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlin.test.*

// Tests the whole API in memory: no real server, no network.
// The test task sets JWT_SECRET=test-secret (see server/build.gradle.kts).
class ApiTest {

    @Test
    fun councilsWithoutTokenReturns401() = testApplication {
        application { module() }

        val response = client.get("/councils")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun loginWithSeededUserReturnsToken() = testApplication {
        application { module() }

        val response = client.post("/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"username":"bram","password":"test123"}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val login = Json.decodeFromString<LoginResponse>(response.bodyAsText())
        assertTrue(login.token.isNotBlank())
        assertEquals("Bram Janssens", login.displayName)
    }

    @Test
    fun councilsWithTokenReturnsOnlyMyCouncils() = testApplication {
        application { module() }
        val token = client.login("bram")

        val councils = client.myCouncils(token)

        // Bram is CHAIR of SRS D&T and MEMBER of ASR, nothing else
        assertEquals(
            listOf("ASR" to Role.MEMBER, "SRS D&T" to Role.CHAIR),
            councils.map { it.name to it.role },
        )
    }

    @Test
    fun nonChairCreatingTaskGets403() = testApplication {
        application { module() }
        val token = client.login("bram")
        // Bram is only a MEMBER of ASR
        val asr = client.myCouncils(token).first { it.name == "ASR" }

        val response = client.post("/councils/${asr.id}/tasks") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Test","description":"Should fail","deadline":0}""")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun nonMemberReadingNotesGets403() = testApplication {
        application { module() }
        // Bram sits on ASR, so he can tell us its id
        val asr = client.myCouncils(client.login("bram")).first { it.name == "ASR" }
        // Chloé only sits on UAB Sports Council
        val chloeToken = client.login("chloe")

        val response = client.get("/councils/${asr.id}/notes") { bearerAuth(chloeToken) }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    // Logs in as a seeded user (all have password test123) and returns the token
    private suspend fun HttpClient.login(username: String): String {
        val response = post("/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"username":"$username","password":"test123"}""")
        }
        return Json.decodeFromString<LoginResponse>(response.bodyAsText()).token
    }

    private suspend fun HttpClient.myCouncils(token: String): List<Council> {
        val response = get("/councils") { bearerAuth(token) }
        return Json.decodeFromString<List<Council>>(response.bodyAsText())
    }
}
