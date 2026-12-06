package com.example.myapplication.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Todo
import com.example.myapplication.domain.model.SavedTodo
import com.example.myapplication.domain.model.UserTodos
import com.example.myapplication.domain.usecase.ObserveSavedTodosUseCase
import com.example.myapplication.domain.usecase.ObserveUsersWithTodosUseCase
import com.example.myapplication.domain.usecase.ToggleSavedTodoUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(
    observeSavedTodos: ObserveSavedTodosUseCase,
    observeUsersWithTodos: ObserveUsersWithTodosUseCase,
    private val toggleSavedTodo: ToggleSavedTodoUseCase
) : ViewModel() {

    val saved: StateFlow<List<SavedTodo>> = observeSavedTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val byUser: StateFlow<List<UserTodos>> = observeUsersWithTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onRemove(todo: Todo) {
        viewModelScope.launch { toggleSavedTodo(todo) }
    }
}