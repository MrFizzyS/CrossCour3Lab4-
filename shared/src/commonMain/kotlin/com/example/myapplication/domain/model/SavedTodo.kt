package com.example.myapplication.domain.model

import com.example.myapplication.data.Todo

data class SavedTodo(val todo: Todo, val savedAt: Long)

data class UserTodos(val userId: Int, val todos: List<Todo>)