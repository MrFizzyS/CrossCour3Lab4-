package com.example.myapplication.domain.model

data class CurrentUser(val id: Int, val role: String) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)

    val visibleOwnerId: Int? get() = if (isAdmin) null else id
}