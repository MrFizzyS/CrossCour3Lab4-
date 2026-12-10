package com.example.myapplication.data

import com.example.myapplication.data.local.TodoEntity
import com.example.myapplication.data.local.TodoMetaEntity
import com.example.myapplication.data.local.TodoStatus
import com.example.myapplication.data.local.TodoWithMeta
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserWithTodos
import com.example.myapplication.data.remote.ProfileResponse
import com.example.myapplication.domain.model.CurrentUser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MappersTest {

    private val doneEntity = TodoEntity(10, "Buy milk", TodoStatus.DONE, userId = 3)
    private val openEntity = TodoEntity(11, "Walk", TodoStatus.OPEN, userId = 3)

    @Test
    fun todoEntity_withDoneStatus_isCompleted() {
        val todo = doneEntity.toDomain()
        assertEquals(Todo(10, "Buy milk", true, 3), todo)
    }

    @Test
    fun todoEntity_withOpenStatus_isNotCompleted() {
        assertFalse(openEntity.toDomain().completed)
    }

    @Test
    fun todo_toEntity_mapsCompletedToStatus() {
        assertEquals(TodoStatus.DONE, Todo(1, "a", true, 2).toEntity().status)
        assertEquals(TodoStatus.OPEN, Todo(1, "a", false, 2).toEntity().status)
    }

    @Test
    fun todo_roundTrip_keepsAllFields() {
        val original = Todo(5, "Plan trip", true, 7)
        assertEquals(original, original.toEntity().toDomain())
    }

    @Test
    fun todoWithMeta_usesSavedAtFromMeta() {
        val saved = TodoWithMeta(doneEntity, TodoMetaEntity(10, savedAt = 123L)).toDomain()
        assertEquals(123L, saved.savedAt)
        assertEquals(10, saved.todo.id)
    }

    @Test
    fun todoWithMeta_withoutMeta_hasZeroSavedAt() {
        assertEquals(0L, TodoWithMeta(doneEntity, null).toDomain().savedAt)
    }

    @Test
    fun userWithTodos_mapsAllTodos() {
        val result = UserWithTodos(UserEntity(3), listOf(doneEntity, openEntity)).toDomain()
        assertEquals(3, result.userId)
        assertEquals(listOf(10, 11), result.todos.map { it.id })
        assertEquals(listOf(true, false), result.todos.map { it.completed })
    }

    @Test
    fun profileResponse_mapsRoleAndIdentity() {
        val profile = ProfileResponse(1, "emilys", "Emily", "Johnson", "admin").toDomain()
        assertEquals("emilys", profile.username)
        assertEquals("Emily", profile.firstName)
        assertTrue(profile.isAdmin)
    }

    @Test
    fun profileResponse_defaultRole_isNotAdmin() {
        assertFalse(ProfileResponse(2, "u", "U").toDomain().isAdmin)
    }

    @Test
    fun todosResponse_toPage_keepsOffsetAndTotal() {
        val page = TodosResponse(todos = listOf(Todo(1, "a", false, 1)), total = 5)
            .toPage(offset = 4)
        assertEquals(4, page.offset)
        assertEquals(5, page.total)
    }

    @Test
    fun todoPage_hasMore_onlyWhenItemsRemain() {
        val items = listOf(Todo(1, "a", false, 1), Todo(2, "b", false, 1))
        assertTrue(TodosResponse(items, total = 5).toPage(0).hasMore)
        assertFalse(TodosResponse(items, total = 2).toPage(0).hasMore)
        assertFalse(TodosResponse(items, total = 5).toPage(3).hasMore)
    }

    @Test
    fun currentUser_visibleOwnerId_adminSeesAll_userSeesOwn() {
        assertNull(CurrentUser(1, "admin").visibleOwnerId)
        assertEquals(5, CurrentUser(5, "user").visibleOwnerId)
        assertEquals(6, CurrentUser(6, "moderator").visibleOwnerId)
    }
}