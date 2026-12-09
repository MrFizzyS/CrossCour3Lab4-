package com.example.myapplication.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.myapplication.data.Todo
import com.example.myapplication.generated.resources.*
import com.example.myapplication.ui.adaptive.rememberWindowSize
import com.example.myapplication.ui.components.PaperSheet
import com.example.myapplication.ui.components.TodoListItem
import com.example.myapplication.ui.theme.LocalPaper
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onShowOnboarding: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val paper = LocalPaper.current
    val windowSize = rememberWindowSize()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val todos = viewModel.todos.collectAsLazyPagingItems()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToAuth -> onSignedOut()
            }
        }
    }

    val selectedTodo = selectedId?.let { id -> todos.itemSnapshotList.firstOrNull { it?.id == id } }

    val listPane: @Composable () -> Unit = {
        TodoListPane(
            todos = todos,
            displayName = state.displayName,
            selectedId = selectedId,
            savedIds = savedIds,
            isAdmin = state.isAdmin,
            onToggleSaved = viewModel::onToggleSaved,
            darkTheme = darkTheme,
            onDarkThemeChange = onDarkThemeChange,
            onShowOnboarding = onShowOnboarding,
            onLogout = viewModel::onLogout,
            onRefresh = {
                viewModel.resetEdits()
                todos.refresh()
            },
            onSelect = { id -> selectedId = id },
            onToggle = viewModel::onToggle,
            onDelete = viewModel::onDelete
        )
    }
    val detailPane: @Composable (onBack: (() -> Unit)?) -> Unit = { onBack ->
        TodoDetailPane(
            todo = selectedTodo,
            onBack = onBack,
            onToggle = { selectedTodo?.let(viewModel::onToggle) },
            onDelete = {
                selectedTodo?.let { viewModel.onDelete(it.id) }
                if (!windowSize.isWide) selectedId = null
            }
        )
    }

    Box(Modifier.fillMaxSize().background(paper.desk).safeDrawingPadding().padding(12.dp)) {
        if (windowSize.isWide) {

            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight()) { listPane() }
                Box(Modifier.weight(1f).fillMaxHeight()) { detailPane(null) }
            }
        } else {

            if (selectedId == null) listPane() else detailPane { selectedId = null }
        }
    }
}

@Composable
private fun TodoListPane(
    todos: LazyPagingItems<Todo>,
    displayName: String?,
    selectedId: Int?,
    savedIds: Set<Int>,
    isAdmin: Boolean,
    onToggleSaved: (Todo) -> Unit,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onShowOnboarding: () -> Unit,
    onLogout: () -> Unit,
    onRefresh: () -> Unit,
    onSelect: (Int) -> Unit,
    onToggle: (Todo) -> Unit,
    onDelete: (Int) -> Unit
) {
    val paper = LocalPaper.current
    val refreshState = todos.loadState.refresh
    val appendState = todos.loadState.append

    PaperSheet(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(Res.string.todos_title),
                style = MaterialTheme.typography.headlineMedium,
                color = paper.ink
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🌙")
                Spacer(Modifier.width(8.dp))
                Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
            }
        }
        if (displayName != null) {
            Text(
                stringResource(Res.string.home_greeting, displayName),
                style = MaterialTheme.typography.bodyLarge,
                color = paper.ink.copy(alpha = 0.75f)
            )
        }
        if (isAdmin) {
            Text(
                stringResource(Res.string.admin_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = paper.margin
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onRefresh) { Text(stringResource(Res.string.refresh), color = paper.ink) }
            TextButton(onClick = onShowOnboarding) { Text(stringResource(Res.string.test_onboarding), color = paper.ink) }
            TextButton(onClick = onLogout) { Text(stringResource(Res.string.logout), color = paper.ink) }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {

                todos.itemCount == 0 && refreshState is LoadState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = paper.ink)

                todos.itemCount == 0 && refreshState is LoadState.Error ->
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(Res.string.load_error), color = paper.ink)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { todos.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = paper.ink,
                                contentColor = paper.paper
                            )
                        ) { Text(stringResource(Res.string.retry)) }
                    }

                todos.itemCount == 0 ->
                    Text(
                        stringResource(Res.string.empty),
                        Modifier.align(Alignment.Center),
                        color = paper.ink
                    )

                else -> Column(Modifier.fillMaxSize()) {

                    if (refreshState is LoadState.Loading) {
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth(),
                            color = paper.ink,
                            trackColor = paper.rule
                        )
                    }
                    if (refreshState is LoadState.Error) {
                        ErrorRow(onRetry = { todos.retry() })
                    }
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(count = todos.itemCount, key = todos.itemKey { it.id }) { index ->
                            val todo = todos[index]
                            if (todo != null) {
                                TodoListItem(
                                    todo = todo,
                                    selected = todo.id == selectedId,
                                    isSaved = todo.id in savedIds,
                                    showOwner = isAdmin,
                                    onToggleSaved = { onToggleSaved(todo) },
                                    onClick = { onSelect(todo.id) },
                                    onToggle = { onToggle(todo) },
                                    onDelete = { onDelete(todo.id) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }

                        item(key = "append") {
                            when (appendState) {
                                is LoadState.Loading -> Box(
                                    Modifier.fillMaxWidth().padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator(color = paper.ink, strokeWidth = 2.dp) }

                                is LoadState.Error -> ErrorRow(onRetry = { todos.retry() })
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorRow(onRetry: () -> Unit) {
    val paper = LocalPaper.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(Res.string.load_error),
            Modifier.weight(1f),
            color = paper.margin
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(Res.string.retry), color = paper.ink)
        }
    }
}

@Composable
private fun TodoDetailPane(
    todo: Todo?,
    onBack: (() -> Unit)?,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val paper = LocalPaper.current
    PaperSheet(Modifier.fillMaxSize()) {
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text("← " + stringResource(Res.string.back_to_list), color = paper.ink)
            }
        } else {
            Spacer(Modifier.height(24.dp))
        }

        if (todo == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.select_task), color = paper.ink.copy(alpha = 0.7f))
            }
        } else {
            Text(
                todo.todo,
                style = MaterialTheme.typography.headlineMedium,
                color = paper.ink
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(if (todo.completed) Res.string.task_done else Res.string.task_open),
                style = MaterialTheme.typography.bodyLarge,
                color = paper.ink
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(Res.string.task_number, todo.id),
                style = MaterialTheme.typography.bodyMedium,
                color = paper.ink.copy(alpha = 0.75f)
            )
            Text(
                stringResource(Res.string.task_user, todo.userId),
                style = MaterialTheme.typography.bodyMedium,
                color = paper.ink.copy(alpha = 0.75f)
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = paper.ink,
                    contentColor = paper.paper
                )
            ) {
                Text(
                    stringResource(
                        if (todo.completed) Res.string.mark_open else Res.string.mark_done
                    )
                )
            }
            TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.delete_task), color = paper.margin)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}