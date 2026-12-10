package com.example.myapplication.ui.saved

import com.example.myapplication.domain.model.CurrentUser
import com.example.myapplication.domain.usecase.ObserveSavedTodosUseCase
import com.example.myapplication.domain.usecase.ObserveUsersWithTodosUseCase
import com.example.myapplication.domain.usecase.ToggleSavedTodoUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import com.example.myapplication.testutil.FakeSavedTodoRepository
import com.example.myapplication.testutil.todo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModelTest {

    private val saved = FakeSavedTodoRepository(
        listOf(todo(1, userId = 1), todo(2, userId = 2), todo(3, userId = 2))
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(auth: FakeAuthRepository) = SavedViewModel(
        ObserveSavedTodosUseCase(auth, saved),
        ObserveUsersWithTodosUseCase(auth, saved),
        ToggleSavedTodoUseCase(saved)
    )

    @Test
    fun admin_seesSavedTodosOfAllUsers() = runTest {
        val viewModel = createViewModel(FakeAuthRepository())

        assertEquals(3, viewModel.saved.first { it.isNotEmpty() }.size)
        assertEquals(listOf(1, 2), viewModel.byUser.first { it.isNotEmpty() }.map { it.userId })
    }

    @Test
    fun regularUser_seesOnlyOwnSavedTodos() = runTest {
        val viewModel = createViewModel(FakeAuthRepository(currentUser = CurrentUser(2, "user")))

        val items = viewModel.saved.first { it.isNotEmpty() }
        assertEquals(listOf(2, 3), items.map { it.todo.id })
        assertEquals(listOf(2), viewModel.byUser.first { it.isNotEmpty() }.map { it.userId })
    }

    @Test
    fun withoutCurrentUser_nothingIsShown() = runTest {
        val viewModel = createViewModel(FakeAuthRepository(currentUser = null))

        assertEquals(emptyList(), viewModel.saved.first())
    }

    @Test
    fun onRemove_togglesTodoInRepository() = runTest {
        val viewModel = createViewModel(FakeAuthRepository())

        viewModel.onRemove(todo(2, userId = 2))

        assertEquals(listOf(2), saved.toggled.map { it.id })
    }
}