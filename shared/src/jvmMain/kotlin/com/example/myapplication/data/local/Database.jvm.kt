package com.example.myapplication.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val dir = File(System.getProperty("user.home"), ".myapplication").apply { mkdirs() }
    return Room.databaseBuilder<AppDatabase>(
        name = File(dir, "todos.db").absolutePath
    )
}