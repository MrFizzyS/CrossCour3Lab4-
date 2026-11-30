package com.example.myapplication.domain.model

import com.example.myapplication.data.Todo

data class TodoPage(
    val items: List<Todo>,
    val total: Int,
    val offset: Int
) {
    val hasMore: Boolean get() = offset + items.size < total
}