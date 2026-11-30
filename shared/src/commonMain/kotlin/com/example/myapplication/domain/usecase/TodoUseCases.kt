package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.TodoRepository
import com.example.myapplication.domain.model.TodoPage

class GetTodosPageUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(limit: Int, offset: Int): Result<TodoPage> =
        repository.getTodos(limit, offset)
}