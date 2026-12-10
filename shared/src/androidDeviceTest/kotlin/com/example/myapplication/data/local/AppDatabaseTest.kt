package com.example.myapplication.data.local

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.data.SavedTodoRepositoryImpl
import com.example.myapplication.data.Todo
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var users: UserDao
    private lateinit var todos: TodoDao
    private lateinit var metas: TodoMetaDao

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder<AppDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        users = db.userDao()
        todos = db.todoDao()
        metas = db.todoMetaDao()
    }

    @After
    fun closeDb() = db.close()

    private fun todoEntity(id: Int, userId: Int, status: String = TodoStatus.OPEN) =
        TodoEntity(id = id, title = "Task $id", status = status, userId = userId)

    private suspend fun seed() {
        users.insert(UserEntity(1))
        users.insert(UserEntity(2))
        todos.insert(todoEntity(10, userId = 1))
        todos.insert(todoEntity(11, userId = 1, status = TodoStatus.DONE))
        todos.insert(todoEntity(20, userId = 2))
        metas.insert(TodoMetaEntity(todoId = 10, savedAt = 555L))
    }


    @Test
    fun insert_thenObserveAll_returnsRows() = runTest {
        seed()

        assertEquals(listOf(1, 2), users.observeAll().first().map { it.userId })
        assertEquals(listOf(10, 11, 20), todos.observeAll().first().map { it.id })
    }

    @Test
    fun user_defaultDisplayName_isUnknown() = runTest {
        users.insert(UserEntity(1))

        assertEquals("Unknown", users.observeAll().first().single().displayName)
    }

    @Test
    fun insertWithSameId_replacesTodo() = runTest {
        users.insert(UserEntity(1))
        todos.insert(todoEntity(10, 1, TodoStatus.OPEN))
        todos.insert(todoEntity(10, 1, TodoStatus.DONE))

        val rows = todos.observeAll().first()
        assertEquals(1, rows.size)
        assertEquals(TodoStatus.DONE, rows.single().status)
    }

    @Test
    fun update_changesStoredStatus() = runTest {
        users.insert(UserEntity(1))
        todos.insert(todoEntity(10, 1))

        todos.update(todoEntity(10, 1, TodoStatus.DONE))

        assertEquals(TodoStatus.DONE, todos.observeAll().first().single().status)
    }

    @Test
    fun deleteById_removesOnlyThatRow() = runTest {
        seed()

        todos.deleteById(11)

        assertEquals(listOf(10, 20), todos.observeAll().first().map { it.id })
    }

    @Test
    fun count_tellsWhetherTodoExists() = runTest {
        seed()

        assertEquals(1, todos.count(10))
        assertEquals(0, todos.count(999))
    }

    @Test
    fun deleteOrphans_removesUsersWithoutTodos() = runTest {
        seed()
        todos.deleteById(20)

        users.deleteOrphans()

        assertEquals(listOf(1), users.observeAll().first().map { it.userId })
    }


    @Test
    fun oneToOne_todoWithMeta_returnsMetaOrNull() = runTest {
        seed()

        val rows = todos.observeTodosWithMeta().first().associateBy { it.todo.id }

        assertEquals(555L, rows.getValue(10).meta?.savedAt)
        assertNull(rows.getValue(11).meta)
    }

    @Test
    fun oneToMany_userWithTodos_groupsTodosByUser() = runTest {
        seed()

        val rows = users.observeUsersWithTodos().first().associateBy { it.user.userId }

        assertEquals(listOf(10, 11), rows.getValue(1).todos.map { it.id })
        assertEquals(listOf(20), rows.getValue(2).todos.map { it.id })
    }


    @Test
    fun scopedQueries_returnOnlyOwnerRows() = runTest {
        seed()

        assertEquals(listOf(10, 11), todos.observeIdsByUser(1).first().sorted())
        assertEquals(listOf(20), todos.observeIdsByUser(2).first())
        assertEquals(listOf(20), todos.observeTodosWithMetaByUser(2).first().map { it.todo.id })
        assertEquals(2, users.observeUserWithTodos(2).first().single().user.userId)
    }


    @Test
    fun repository_toggleSaved_savesThenRemoves() = runTest {
        val repository = SavedTodoRepositoryImpl(db)
        val todo = Todo(id = 7, todo = "Walk", completed = true, userId = 3)

        repository.toggleSaved(todo)
        val savedItem = repository.observeSavedTodos(ownerId = null).first().single()
        assertEquals(todo, savedItem.todo)
        assertTrue(savedItem.savedAt > 0)

        repository.toggleSaved(todo)
        assertTrue(repository.observeSavedTodos(ownerId = null).first().isEmpty())
        assertTrue(users.observeAll().first().isEmpty())
    }

    @Test
    fun repository_regularUser_doesNotSeeOtherUsersSavedTodos() = runTest {
        val repository = SavedTodoRepositoryImpl(db)
        repository.toggleSaved(Todo(1, "mine", false, userId = 1))
        repository.toggleSaved(Todo(2, "foreign", false, userId = 2))

        assertEquals(setOf(1), repository.observeSavedIds(ownerId = 1).first())
        assertEquals(setOf(1, 2), repository.observeSavedIds(ownerId = null).first())
        assertEquals(listOf(2), repository.observeUsersWithTodos(ownerId = null).first().map { it.userId }.drop(1))
    }
}