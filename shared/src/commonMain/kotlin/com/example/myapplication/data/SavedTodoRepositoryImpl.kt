package com.example.myapplication.data

import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.TodoMetaEntity
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.domain.SavedTodoRepository
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalTime::class)
class SavedTodoRepositoryImpl(db: AppDatabase) : SavedTodoRepository {

    private val users = db.userDao()
    private val todos = db.todoDao()
    private val metas = db.todoMetaDao()

    override fun observeSavedIds(ownerId: Int?): Flow<Set<Int>> =
        (if (ownerId == null) todos.observeIds() else todos.observeIdsByUser(ownerId))
            .map { it.toSet() }

    override fun observeSavedTodos(ownerId: Int?): Flow<List<SavedTodo>> =
        (if (ownerId == null) todos.observeTodosWithMeta() else todos.observeTodosWithMetaByUser(ownerId))
            .map { list -> list.map { it.toDomain() } }

    override fun observeUsersWithTodos(ownerId: Int?): Flow<List<UserTodos>> =
        (if (ownerId == null) users.observeUsersWithTodos() else users.observeUserWithTodos(ownerId))
            .map { list -> list.filter { it.todos.isNotEmpty() }.map { it.toDomain() } }

    override suspend fun toggleSaved(todo: Todo) {
        if (todos.count(todo.id) > 0) {
            metas.deleteById(todo.id)
            todos.deleteById(todo.id)
            users.deleteOrphans()
        } else {
            users.insert(UserEntity(todo.userId))
            todos.insert(todo.toEntity())
            metas.insert(TodoMetaEntity(todo.id, Clock.System.now().toEpochMilliseconds()))
        }
    }
}