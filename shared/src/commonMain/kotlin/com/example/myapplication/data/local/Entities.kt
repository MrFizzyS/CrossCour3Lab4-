package com.example.myapplication.data.local

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.ColumnInfo

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: Int,
    @ColumnInfo(defaultValue = "Unknown") val displayName: String = "Unknown"
)

object TodoStatus {
    const val OPEN = "OPEN"
    const val DONE = "DONE"
}
@Entity(
    tableName = "todos",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class TodoEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val status: String,
    val userId: Int
)

@Entity(
    tableName = "todo_meta",
    foreignKeys = [
        ForeignKey(
            entity = TodoEntity::class,
            parentColumns = ["id"],
            childColumns = ["todoId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TodoMetaEntity(
    @PrimaryKey val todoId: Int,
    val savedAt: Long
)