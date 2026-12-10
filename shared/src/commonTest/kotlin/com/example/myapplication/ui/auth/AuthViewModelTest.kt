package com.example.myapplication.ui.auth

import com.example.myapplication.domain.model.AuthError
import com.example.myapplication.domain.model.AuthException
import com.example.myapplication.domain.usecase.FieldError
import com.example.myapplication.domain.usecase.LoginUseCase
import com.example.myapplication.domain.usecase.ValidatePasswordUseCase
import com.example.myapplication.domain.usecase.ValidateUsernameUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private lateinit var auth: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        auth = FakeAuthRepository()
        viewModel = AuthViewModel(
            ValidateUsernameUseCase(),
            ValidatePasswordUseCase(),
            LoginUseCase(auth)
        )
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun fill(user: String, password: String) {
        viewModel.onIntent(AuthIntent.UsernameChanged(user))
        viewModel.onIntent(AuthIntent.PasswordChanged(password))
    }

    @Test
    fun signIn_withEmptyFields_showsErrorsAndDoesNotCallLogin() {
        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(FieldError.EMPTY, viewModel.state.value.usernameError)
        assertEquals(FieldError.EMPTY, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun signIn_withShortPassword_showsTooShortError() {
        fill("emilys", "123")
        viewModel.onIntent(AuthIntent.SignIn)

        assertNull(viewModel.state.value.usernameError)
        assertEquals(FieldError.TOO_SHORT, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun typing_clearsFieldError() {
        viewModel.onIntent(AuthIntent.SignIn)
        viewModel.onIntent(AuthIntent.UsernameChanged("e"))

        assertNull(viewModel.state.value.usernameError)
    }

    @Test
    fun togglePasswordVisibility_flipsFlag() {
        viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
        assertTrue(viewModel.state.value.isPasswordVisible)
        viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
        assertFalse(viewModel.state.value.isPasswordVisible)
    }

    @Test
    fun signIn_withValidCredentials_navigatesHome() = runTest {
        fill("emilys", "emilyspass")
        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(AuthEffect.NavigateToHome, viewModel.effects.first())
        assertEquals(listOf("emilys" to "emilyspass"), auth.loginCalls)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun signIn_withWrongCredentials_emitsInvalidCredentialsError() = runTest {
        auth.loginResult = Result.failure(AuthException(AuthError.INVALID_CREDENTIALS))
        fill("emilys", "wrongpass")
        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(
            AuthEffect.ShowError(AuthError.INVALID_CREDENTIALS),
            viewModel.effects.first()
        )
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun signIn_withUnexpectedException_emitsUnknownError() = runTest {
        auth.loginResult = Result.failure(IllegalStateException("boom"))
        fill("emilys", "emilyspass")
        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(AuthEffect.ShowError(AuthError.UNKNOWN), viewModel.effects.first())
    }
}