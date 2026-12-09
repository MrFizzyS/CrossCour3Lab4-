package com.example.myapplication.data

import com.example.myapplication.domain.TodoRepository
import com.example.myapplication.domain.model.TodoPage
import kotlin.coroutines.cancellation.CancellationException

class TodoRepositoryImpl(private val api: TodoApi) : TodoRepository {

    override suspend fun getTodos(limit: Int, offset: Int, ownerId: Int?): Result<TodoPage> =
        try {
            Result.success(api.getTodosPage(limit, offset, ownerId).toPage(offset))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}