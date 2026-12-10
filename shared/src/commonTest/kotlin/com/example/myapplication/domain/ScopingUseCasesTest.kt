package com.example.myapplication.domain

import com.example.myapplication.domain.model.AuthError
import com.example.myapplication.domain.model.AuthException
import com.example.myapplication.domain.model.CurrentUser
import com.example.myapplication.domain.usecase.GetTodosPageUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import com.example.myapplication.testutil.FakeTodoRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class ScopingUseCasesTest {

    @Test
    fun getTodosPage_forAdmin_requestsAllOwners() = runTest {
        val repo = FakeTodoRepository()
        GetTodosPageUseCase(repo, FakeAuthRepository(currentUser = CurrentUser(1, "admin")))(20, 0)

        assertNull(repo.calls.single().third)
    }

    @Test
    fun getTodosPage_forRegularUser_requestsOnlyOwnTodos() = runTest {
        val repo = FakeTodoRepository()
        GetTodosPageUseCase(repo, FakeAuthRepository(currentUser = CurrentUser(7, "user")))(20, 40)

        assertEquals(Triple(20, 40, 7), repo.calls.single())
    }

    @Test
    fun getTodosPage_withoutSession_failsAsUnauthorized() = runTest {
        val repo = FakeTodoRepository()
        val result = GetTodosPageUseCase(repo, FakeAuthRepository(currentUser = null))(20, 0)

        val error = assertIs<AuthException>(result.exceptionOrNull())
        assertEquals(AuthError.UNAUTHORIZED, error.error)
        assertEquals(0, repo.calls.size)
    }
}