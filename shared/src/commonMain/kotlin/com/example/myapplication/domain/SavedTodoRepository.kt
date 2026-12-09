package com.example.myapplication.domain

import com.example.myapplication.data.Todo
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import kotlinx.coroutines.flow.Flow

interface SavedTodoRepository {
    fun observeSavedIds(ownerId: Int?): Flow<Set<Int>>
    fun observeSavedTodos(ownerId: Int?): Flow<List<SavedTodo>>
    fun observeUsersWithTodos(ownerId: Int?): Flow<List<UserTodos>>
    suspend fun toggleSaved(todo: Todo)
}