package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.AuthRepository
import com.example.myapplication.domain.TodoRepository
import com.example.myapplication.domain.model.AuthError
import com.example.myapplication.domain.model.AuthException
import com.example.myapplication.domain.model.TodoPage

class GetTodosPageUseCase(
    private val todoRepository: TodoRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(limit: Int, offset: Int): Result<TodoPage> {
        val user = authRepository.getCurrentUser()
            ?: return Result.failure(AuthException(AuthError.UNAUTHORIZED))
        return todoRepository.getTodos(limit, offset, ownerId = user.visibleOwnerId)
    }
}