package com.example.myapplication.domain.usecase

import com.example.myapplication.data.Todo
import com.example.myapplication.domain.SavedTodoRepository
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import kotlinx.coroutines.flow.Flow

class ObserveSavedTodoIdsUseCase(private val repository: SavedTodoRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedIds()
}

class ObserveSavedTodosUseCase(private val repository: SavedTodoRepository) {
    operator fun invoke(): Flow<List<SavedTodo>> = repository.observeSavedTodos()
}

class ObserveUsersWithTodosUseCase(private val repository: SavedTodoRepository) {
    operator fun invoke(): Flow<List<UserTodos>> = repository.observeUsersWithTodos()
}

class ToggleSavedTodoUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(todo: Todo) = repository.toggleSaved(todo)
}