package com.example.myapplication.ui.home

import com.example.myapplication.domain.model.AuthError
import com.example.myapplication.domain.model.AuthException
import com.example.myapplication.domain.model.CurrentUser
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.usecase.GetProfileUseCase
import com.example.myapplication.domain.usecase.GetTodosPageUseCase
import com.example.myapplication.domain.usecase.LogoutUseCase
import com.example.myapplication.domain.usecase.ObserveSavedTodoIdsUseCase
import com.example.myapplication.domain.usecase.ToggleSavedTodoUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import com.example.myapplication.testutil.FakeSavedTodoRepository
import com.example.myapplication.testutil.FakeTodoRepository
import com.example.myapplication.testutil.todo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(
        auth: FakeAuthRepository,
        saved: FakeSavedTodoRepository = FakeSavedTodoRepository()
    ) = HomeViewModel(
        GetProfileUseCase(auth),
        LogoutUseCase(auth),
        GetTodosPageUseCase(FakeTodoRepository(), auth),
        ObserveSavedTodoIdsUseCase(auth, saved),
        ToggleSavedTodoUseCase(saved)
    )

    @Test
    fun profileLoaded_forAdmin_setsNameAndAdminFlag() {
        val viewModel = createViewModel(FakeAuthRepository())

        assertEquals("Emily", viewModel.state.value.displayName)
        assertTrue(viewModel.state.value.isAdmin)
    }

    @Test
    fun profileLoaded_forRegularUser_isNotAdmin() {
        val auth = FakeAuthRepository(
            profileResult = Result.success(UserProfile(5, "bob", "Bob", "user"))
        )
        val viewModel = createViewModel(auth)

        assertEquals("Bob", viewModel.state.value.displayName)
        assertFalse(viewModel.state.value.isAdmin)
    }

    @Test
    fun unauthorizedProfile_logsOutAndNavigatesToAuth() = runTest {
        val auth = FakeAuthRepository(
            profileResult = Result.failure(AuthException(AuthError.UNAUTHORIZED))
        )
        val viewModel = createViewModel(auth)

        assertEquals(HomeEffect.NavigateToAuth, viewModel.effects.first())
        assertEquals(1, auth.logoutCalls)
    }

    @Test
    fun onLogout_logsOutAndNavigatesToAuth() = runTest {
        val auth = FakeAuthRepository()
        val viewModel = createViewModel(auth)

        viewModel.onLogout()

        assertEquals(HomeEffect.NavigateToAuth, viewModel.effects.first())
        assertEquals(1, auth.logoutCalls)
    }

    @Test
    fun savedIds_forRegularUser_containOnlyOwnTodos() = runTest {
        val saved = FakeSavedTodoRepository(
            listOf(todo(1, userId = 1), todo(2, userId = 2), todo(3, userId = 2))
        )
        val viewModel = createViewModel(
            FakeAuthRepository(currentUser = CurrentUser(2, "user")),
            saved
        )

        assertEquals(setOf(2, 3), viewModel.savedIds.first { it.isNotEmpty() })
    }

    @Test
    fun savedIds_forAdmin_containTodosOfAllUsers() = runTest {
        val saved = FakeSavedTodoRepository(listOf(todo(1, userId = 1), todo(2, userId = 2)))
        val viewModel = createViewModel(FakeAuthRepository(), saved)

        assertEquals(setOf(1, 2), viewModel.savedIds.first { it.isNotEmpty() })
    }

    @Test
    fun onToggleSaved_delegatesToRepository() = runTest {
        val saved = FakeSavedTodoRepository()
        val viewModel = createViewModel(FakeAuthRepository(), saved)
        val item = todo(7, userId = 1)

        viewModel.onToggleSaved(item)

        assertEquals(listOf(item), saved.toggled)
        assertEquals(setOf(7), viewModel.savedIds.first { it.isNotEmpty() })
    }
}