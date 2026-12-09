package com.example.myapplication.domain

import com.example.myapplication.domain.model.CurrentUser

interface SessionStorage {
    fun get(): CurrentUser?
    fun save(user: CurrentUser)
    fun clear()
}