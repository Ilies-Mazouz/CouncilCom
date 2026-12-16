package org.example.project

import com.auth0.jwt.JWT
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import org.example.project.plugins.jwtAlgorithm
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module()
        }
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun testCouncilsReturnsJson() = testApplication {
        application {
            module()
        }
        // A token for user 1 (alice), signed with the test secret
        val token = JWT.create().withClaim("userId", 1).sign(jwtAlgorithm())
        val response = client.get("/councils") {
            bearerAuth(token)
        }
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(ContentType.Application.Json, response.contentType()?.withoutParameters())
        assertContains(response.bodyAsText(), "UAB Sports Council")
    }
}
