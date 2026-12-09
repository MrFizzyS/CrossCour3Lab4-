package com.example.myapplication.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.example.myapplication.data.Todo
import com.example.myapplication.domain.model.AuthError
import com.example.myapplication.domain.model.AuthException
import com.example.myapplication.domain.usecase.GetProfileUseCase
import com.example.myapplication.domain.usecase.GetTodosPageUseCase
import com.example.myapplication.domain.usecase.LogoutUseCase
import com.example.myapplication.domain.usecase.ObserveSavedTodoIdsUseCase
import com.example.myapplication.domain.usecase.ToggleSavedTodoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeState(val displayName: String? = null, val isAdmin: Boolean = false)

sealed interface HomeEffect {
    data object NavigateToAuth : HomeEffect
}

private data class TodoEdits(
    val completed: Map<Int, Boolean> = emptyMap(),
    val deleted: Set<Int> = emptySet()
)

class HomeViewModel(
    private val getProfile: GetProfileUseCase,
    private val logout: LogoutUseCase,
    getTodosPage: GetTodosPageUseCase,
    observeSavedTodoIds: ObserveSavedTodoIdsUseCase,
    private val toggleSavedTodo: ToggleSavedTodoUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val pager = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE * 2,
            prefetchDistance = PAGE_SIZE / 2,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { TodoPagingSource(getTodosPage) }
    )

    private val cachedTodos: Flow<PagingData<Todo>> = pager.flow.cachedIn(viewModelScope)

    private val edits = MutableStateFlow(TodoEdits())

    val todos: Flow<PagingData<Todo>> = combine(cachedTodos, edits) { paging, e ->
        paging
            .filter { it.id !in e.deleted }
            .map { it.copy(completed = e.completed[it.id] ?: it.completed) }
    }
    val savedIds: StateFlow<Set<Int>> = observeSavedTodoIds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    fun onToggleSaved(todo: Todo) {
        viewModelScope.launch { toggleSavedTodo(todo) }
    }

    init { loadProfile() }

    fun onToggle(todo: Todo) = edits.update {
        it.copy(completed = it.completed + (todo.id to !todo.completed))
    }

    fun onDelete(id: Int) = edits.update { it.copy(deleted = it.deleted + id) }

    fun resetEdits() { edits.value = TodoEdits() }

    private fun loadProfile() {
        viewModelScope.launch {
            getProfile().fold(
                onSuccess = { profile ->
                    _state.update {
                        it.copy(
                            displayName = profile.firstName.ifBlank { profile.username },
                            isAdmin = profile.isAdmin
                        )
                    }
                },
                onFailure = { e ->
                    if ((e as? AuthException)?.error == AuthError.UNAUTHORIZED) {
                        logout()
                        _effects.send(HomeEffect.NavigateToAuth)
                    }
                }
            )
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            logout()
            _effects.send(HomeEffect.NavigateToAuth)
        }
    }

    private companion object { const val PAGE_SIZE = 20 }
}