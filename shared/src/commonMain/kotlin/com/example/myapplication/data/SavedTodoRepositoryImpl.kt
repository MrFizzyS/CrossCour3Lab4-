package com.example.myapplication.data

import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.TodoEntity
import com.example.myapplication.data.local.TodoMetaEntity
import com.example.myapplication.data.local.TodoWithMeta
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.domain.SavedTodoRepository
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import com.example.myapplication.data.local.TodoStatus
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalTime::class)
class SavedTodoRepositoryImpl(db: AppDatabase) : SavedTodoRepository {

    private val users = db.userDao()
    private val todos = db.todoDao()
    private val metas = db.todoMetaDao()

    override fun observeSavedIds(): Flow<Set<Int>> =
        todos.observeIds().map { it.toSet() }

    override fun observeSavedTodos(): Flow<List<SavedTodo>> =
        todos.observeTodosWithMeta().map { list -> list.map { it.toDomain() } }

    override fun observeUsersWithTodos(): Flow<List<UserTodos>> =
        users.observeUsersWithTodos().map { list ->
            list.filter { it.todos.isNotEmpty() }
                .map { UserTodos(it.user.userId, it.todos.map { t -> t.toDomain() }) }
        }

    override suspend fun toggleSaved(todo: Todo) {
        if (todos.count(todo.id) > 0) {
            metas.deleteById(todo.id)
            todos.deleteById(todo.id)
            users.deleteOrphans()
        } else {
            users.insert(UserEntity(todo.userId))
            todos.insert(
                TodoEntity(
                    id = todo.id,
                    title = todo.todo,
                    status = if (todo.completed) TodoStatus.DONE else TodoStatus.OPEN,
                    userId = todo.userId
                )
            )
            metas.insert(TodoMetaEntity(todo.id, Clock.System.now().toEpochMilliseconds()))
        }
    }

    private fun TodoEntity.toDomain() =
        Todo(id = id, todo = title, completed = status == TodoStatus.DONE, userId = userId)

    private fun TodoWithMeta.toDomain() = SavedTodo(todo.toDomain(), meta?.savedAt ?: 0L)
}