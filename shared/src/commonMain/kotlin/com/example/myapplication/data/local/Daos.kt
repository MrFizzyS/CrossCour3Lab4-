package com.example.myapplication.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("SELECT * FROM users ORDER BY userId")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("DELETE FROM users WHERE userId NOT IN (SELECT userId FROM todos)")
    suspend fun deleteOrphans()

    @Transaction
    @Query("SELECT * FROM users ORDER BY userId")
    fun observeUsersWithTodos(): Flow<List<UserWithTodos>>

    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun observeUserWithTodos(userId: Int): Flow<List<UserWithTodos>>
}

@Dao
interface TodoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: TodoEntity)

    @Update
    suspend fun update(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT COUNT(*) FROM todos WHERE id = :id")
    suspend fun count(id: Int): Int

    @Query("SELECT * FROM todos ORDER BY id")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT id FROM todos")
    fun observeIds(): Flow<List<Int>>

    @Query("SELECT id FROM todos WHERE userId = :userId")
    fun observeIdsByUser(userId: Int): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM todos ORDER BY id")
    fun observeTodosWithMeta(): Flow<List<TodoWithMeta>>

    @Transaction
    @Query("SELECT * FROM todos WHERE userId = :userId ORDER BY id")
    fun observeTodosWithMetaByUser(userId: Int): Flow<List<TodoWithMeta>>
}

@Dao
interface TodoMetaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meta: TodoMetaEntity)

    @Update
    suspend fun update(meta: TodoMetaEntity)

    @Query("DELETE FROM todo_meta WHERE todoId = :todoId")
    suspend fun deleteById(todoId: Int)

    @Query("SELECT * FROM todo_meta")
    fun observeAll(): Flow<List<TodoMetaEntity>>
}