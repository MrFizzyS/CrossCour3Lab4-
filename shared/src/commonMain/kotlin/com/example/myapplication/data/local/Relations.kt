package com.example.myapplication.data.local

import androidx.room3.Embedded
import androidx.room3.Relation

data class UserWithTodos(
    @Embedded val user: UserEntity,
    @Relation(parentColumns = ["userId"], entityColumns = ["userId"])
    val todos: List<TodoEntity>
)

data class TodoWithMeta(
    @Embedded val todo: TodoEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["todoId"])
    val meta: TodoMetaEntity?
)