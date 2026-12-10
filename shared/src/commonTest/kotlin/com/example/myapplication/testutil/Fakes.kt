package com.example.myapplication.testutil

import com.example.myapplication.data.Todo
import com.example.myapplication.domain.AuthRepository
import com.example.myapplication.domain.OnboardingRepository
import com.example.myapplication.domain.SavedTodoRepository
import com.example.myapplication.domain.TodoRepository
import com.example.myapplication.domain.model.CurrentUser
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.TodoPage
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.model.UserTodos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun todo(id: Int, userId: Int = 1, completed: Boolean = false) =
    Todo(id = id, todo = "Task $id", completed = completed, userId = userId)

class FakeOnboardingRepository(initial: Boolean = false) : OnboardingRepository {
    var completed: Boolean = initial
        private set

    override fun isCompleted() = completed
    override fun setCompleted(value: Boolean) { completed = value }
}

class FakeAuthRepository(
    var loginResult: Result<Unit> = Result.success(Unit),
    var profileResult: Result<UserProfile> =
        Result.success(UserProfile(1, "emilys", "Emily", "admin")),
    var authorized: Boolean = false,
    var currentUser: CurrentUser? = CurrentUser(1, "admin")
) : AuthRepository {
    val loginCalls = mutableListOf<Pair<String, String>>()
    var logoutCalls = 0

    override suspend fun login(username: String, password: String): Result<Unit> {
        loginCalls += username to password
        return loginResult
    }
    override suspend fun getProfile() = profileResult
    override suspend fun getCurrentUser() = currentUser
    override suspend fun logout() { logoutCalls++ }
    override suspend fun isAuthorized() = authorized
}

class FakeTodoRepository(
    var result: Result<TodoPage> = Result.success(TodoPage(emptyList(), 0, 0))
) : TodoRepository {
    val calls = mutableListOf<Triple<Int, Int, Int?>>()

    override suspend fun getTodos(limit: Int, offset: Int, ownerId: Int?): Result<TodoPage> {
        calls += Triple(limit, offset, ownerId)
        return result
    }
}

class FakeSavedTodoRepository(initial: List<Todo> = emptyList()) : SavedTodoRepository {
    val saved = MutableStateFlow(initial)
    val toggled = mutableListOf<Todo>()

    private fun visible(ownerId: Int?) =
        saved.map { list -> list.filter { ownerId == null || it.userId == ownerId } }

    override fun observeSavedIds(ownerId: Int?): Flow<Set<Int>> =
        visible(ownerId).map { list -> list.map { it.id }.toSet() }

    override fun observeSavedTodos(ownerId: Int?): Flow<List<SavedTodo>> =
        visible(ownerId).map { list -> list.map { SavedTodo(it, 1_000L) } }

    override fun observeUsersWithTodos(ownerId: Int?): Flow<List<UserTodos>> =
        visible(ownerId).map { list ->
            list.groupBy { it.userId }.map { (id, todos) -> UserTodos(id, todos) }
        }

    override suspend fun toggleSaved(todo: Todo) {
        toggled += todo
        saved.update { list ->
            if (list.any { it.id == todo.id }) list.filterNot { it.id == todo.id } else list + todo
        }
    }
}