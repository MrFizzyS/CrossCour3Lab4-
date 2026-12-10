package com.example.myapplication.ui.main

import com.example.myapplication.domain.usecase.IsOnboardingCompletedUseCase
import com.example.myapplication.domain.usecase.IsUserAuthorizedUseCase
import com.example.myapplication.domain.usecase.ResetOnboardingUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import com.example.myapplication.testutil.FakeOnboardingRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(
        onboarding: FakeOnboardingRepository,
        auth: FakeAuthRepository
    ) = MainViewModel(
        IsOnboardingCompletedUseCase(onboarding),
        IsUserAuthorizedUseCase(auth),
        ResetOnboardingUseCase(onboarding)
    )

    @Test
    fun state_reflectsOnboardingAndAuthorization() {
        val viewModel = createViewModel(
            FakeOnboardingRepository(initial = true),
            FakeAuthRepository(authorized = true)
        )

        assertEquals(MainState(onboardingCompleted = true, isAuthorized = true), viewModel.state.value)
    }

    @Test
    fun state_whenNotAuthorized_isFalse() {
        val viewModel = createViewModel(
            FakeOnboardingRepository(initial = true),
            FakeAuthRepository(authorized = false)
        )

        assertEquals(false, viewModel.state.value.isAuthorized)
    }

    @Test
    fun onTestOnboarding_resetsOnboardingFlag() {
        val onboarding = FakeOnboardingRepository(initial = true)
        val viewModel = createViewModel(onboarding, FakeAuthRepository())

        viewModel.onTestOnboarding()

        assertFalse(onboarding.completed)
    }
}