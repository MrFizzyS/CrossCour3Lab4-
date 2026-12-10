package com.example.myapplication.ui.onboarding

import com.example.myapplication.domain.usecase.SaveOnboardingCompletedUseCase
import com.example.myapplication.testutil.FakeOnboardingRepository
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class OnboardingViewModelTest {
    private lateinit var repository: FakeOnboardingRepository
    private lateinit var viewModel: OnboardingViewModel

    @BeforeTest
    fun setUp() {
        repository = FakeOnboardingRepository()
        viewModel = OnboardingViewModel(SaveOnboardingCompletedUseCase(repository))
    }

    @Test
    fun initialState_isFirstPage() {
        assertEquals(0, viewModel.state.value.page)
        assertFalse(viewModel.state.value.isLast)
    }

    @Test
    fun next_movesToNextPage() {
        viewModel.onIntent(OnboardingIntent.Next)
        assertEquals(1, viewModel.state.value.page)
    }

    @Test
    fun pageChanged_updatesPage() {
        viewModel.onIntent(OnboardingIntent.PageChanged(2))
        assertEquals(2, viewModel.state.value.page)
        assertTrue(viewModel.state.value.isLast)
    }

    @Test
    fun next_onLastPage_savesResultAndNavigates() = runTest {
        viewModel.onIntent(OnboardingIntent.PageChanged(2))

        viewModel.onIntent(OnboardingIntent.Next)

        assertTrue(repository.completed)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effects.first())
    }

    @Test
    fun skip_savesResultAndNavigates() = runTest {
        viewModel.onIntent(OnboardingIntent.Skip)

        assertTrue(repository.completed)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effects.first())
    }
}