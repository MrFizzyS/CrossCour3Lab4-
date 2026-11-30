package com.example.myapplication.data

import com.example.myapplication.domain.TodoRepository
import com.example.myapplication.domain.model.TodoPage
import kotlin.coroutines.cancellation.CancellationException

class TodoRepositoryImpl(private val api: TodoApi) : TodoRepository {

    override suspend fun getTodos(limit: Int, offset: Int): Result<TodoPage> =
        try {
            val response = api.getTodosPage(limit = limit, skip = offset)
            Result.success(TodoPage(items = response.todos, total = response.total, offset = offset))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}