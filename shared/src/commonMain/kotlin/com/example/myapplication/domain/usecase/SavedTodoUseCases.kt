package com.example.myapplication.domain.usecase

import com.example.myapplication.data.Todo
import com.example.myapplication.domain.AuthRepository
import com.example.myapplication.domain.SavedTodoRepository
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class ObserveSavedTodoIdsUseCase(
    private val auth: AuthRepository,
    private val saved: SavedTodoRepository
) {
    operator fun invoke(): Flow<Set<Int>> = flow {
        val user = auth.getCurrentUser()
        if (user == null) emit(emptySet()) else emitAll(saved.observeSavedIds(user.visibleOwnerId))
    }
}

class ObserveSavedTodosUseCase(
    private val auth: AuthRepository,
    private val saved: SavedTodoRepository
) {
    operator fun invoke(): Flow<List<SavedTodo>> = flow {
        val user = auth.getCurrentUser()
        if (user == null) emit(emptyList()) else emitAll(saved.observeSavedTodos(user.visibleOwnerId))
    }
}

class ObserveUsersWithTodosUseCase(
    private val auth: AuthRepository,
    private val saved: SavedTodoRepository
) {
    operator fun invoke(): Flow<List<UserTodos>> = flow {
        val user = auth.getCurrentUser()
        if (user == null) emit(emptyList()) else emitAll(saved.observeUsersWithTodos(user.visibleOwnerId))
    }
}

class ToggleSavedTodoUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(todo: Todo) = repository.toggleSaved(todo)
}