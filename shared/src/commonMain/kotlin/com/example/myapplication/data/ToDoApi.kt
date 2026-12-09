package com.example.myapplication.data

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class TodoApi(
    private val client: HttpClient = HttpClient {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }
) {
    private val log = Logger.withTag("TodoApi")

    suspend fun getTodos(): List<Todo> {
        log.i { "Loading todos from API..." }
        val response: TodosResponse = client.get("https://dummyjson.com/todos?limit=20").body()
        log.i { "Loaded ${response.todos.size} todos" }
        return response.todos
    }

    suspend fun getTodosPage(limit: Int, skip: Int, userId: Int? = null): TodosResponse {
        log.i { "Loading todos page: limit=$limit, skip=$skip, userId=$userId" }
        val url = if (userId == null) {
            "https://dummyjson.com/todos"
        } else {
            "https://dummyjson.com/users/$userId/todos"
        }
        return client.get(url) {
            parameter("limit", limit)
            parameter("skip", skip)
        }.body()
    }
}