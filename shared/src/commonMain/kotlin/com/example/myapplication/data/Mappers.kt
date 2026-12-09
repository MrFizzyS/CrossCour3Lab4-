package com.example.myapplication.data

import com.example.myapplication.data.local.TodoEntity
import com.example.myapplication.data.local.TodoStatus
import com.example.myapplication.data.local.TodoWithMeta
import com.example.myapplication.data.local.UserWithTodos
import com.example.myapplication.data.remote.ProfileResponse
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.TodoPage
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.model.UserTodos

fun TodoEntity.toDomain() =
    Todo(id = id, todo = title, completed = status == TodoStatus.DONE, userId = userId)

fun Todo.toEntity() = TodoEntity(
    id = id,
    title = todo,
    status = if (completed) TodoStatus.DONE else TodoStatus.OPEN,
    userId = userId
)

fun TodoWithMeta.toDomain() = SavedTodo(todo.toDomain(), meta?.savedAt ?: 0L)

fun UserWithTodos.toDomain() = UserTodos(user.userId, todos.map { it.toDomain() })

fun ProfileResponse.toDomain() =
    UserProfile(id = id, username = username, firstName = firstName, role = role)

fun TodosResponse.toPage(offset: Int) = TodoPage(items = todos, total = total, offset = offset)