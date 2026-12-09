package com.example.myapplication.domain

import com.example.myapplication.domain.model.TodoPage

interface TodoRepository {
    suspend fun getTodos(limit: Int, offset: Int, ownerId: Int?): Result<TodoPage>
}