package org.example.project

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json

// Talks to the CouncilCom server. Every call is a suspend fun:
// it waits for the answer without blocking the UI thread.
class ApiClient(baseUrl: String = "http://localhost:8080") {

    private val http = HttpClient(CIO) {
        // Same JSON setup as the server, so the DTOs from core work on both sides
        install(ContentNegotiation) { json() }
        // Every request starts with this base URL
        defaultRequest { url(baseUrl) }
        // Throw an exception for 4xx/5xx answers instead of returning them
        expectSuccess = true
    }

    // Set by login(), sent with every other request
    private var token: String? = null

    // Returns null when the username or password is wrong
    suspend fun login(username: String, password: String): LoginResponse? {
        return try {
            val response: LoginResponse = http.post("login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(username, password))
            }.body()
            token = response.token
            response
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) null else throw e
        }
    }

    fun logout() {
        token = null
    }

    suspend fun councils(): List<Council> =
        http.get("councils") { withToken() }.body()

    suspend fun notes(councilId: Int): List<Note> =
        http.get("councils/$councilId/notes") { withToken() }.body()

    suspend fun createNote(councilId: Int, title: String, content: String): Note =
        http.post("councils/$councilId/notes") {
            withToken()
            contentType(ContentType.Application.Json)
            setBody(NoteRequest(title, content))
        }.body()

    suspend fun passOn(noteId: Int, councilIds: List<Int>) {
        http.post("notes/$noteId/pass-on") {
            withToken()
            contentType(ContentType.Application.Json)
            setBody(PassOnRequest(councilIds))
        }
    }

    suspend fun inbox(): List<Note> =
        http.get("inbox") { withToken() }.body()

    suspend fun tasks(): List<Task> =
        http.get("tasks") { withToken() }.body()

    suspend fun createTask(councilId: Int, request: TaskRequest): Task =
        http.post("councils/$councilId/tasks") {
            withToken()
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    // Adds "Authorization: Bearer <token>" to a request
    private fun HttpRequestBuilder.withToken() {
        token?.let { bearerAuth(it) }
    }
}
