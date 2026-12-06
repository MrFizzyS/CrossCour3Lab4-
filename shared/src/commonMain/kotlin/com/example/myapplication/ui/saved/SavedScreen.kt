package com.example.myapplication.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.data.Todo
import com.example.myapplication.generated.resources.*
import com.example.myapplication.ui.components.PaperSheet
import com.example.myapplication.ui.theme.LocalPaper
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedScreen(viewModel: SavedViewModel = koinViewModel()) {
    val paper = LocalPaper.current
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val byUser by viewModel.byUser.collectAsStateWithLifecycle()
    var grouped by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(paper.desk).safeDrawingPadding().padding(12.dp)) {
        PaperSheet(Modifier.fillMaxSize()) {
            Text(
                stringResource(Res.string.saved_title),
                style = MaterialTheme.typography.headlineMedium,
                color = paper.ink,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !grouped,
                    onClick = { grouped = false },
                    label = { Text(stringResource(Res.string.saved_all)) }
                )
                FilterChip(
                    selected = grouped,
                    onClick = { grouped = true },
                    label = { Text(stringResource(Res.string.saved_by_user)) }
                )
            }

            if (saved.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(stringResource(Res.string.saved_empty), color = paper.ink.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
                    if (!grouped) {
                        items(saved, key = { it.todo.id }) { item ->
                            SavedRow(
                                todo = item.todo,
                                subtitle = stringResource(Res.string.saved_at, formatSavedAt(item.savedAt)),
                                onRemove = { viewModel.onRemove(item.todo) }
                            )
                        }
                    } else {
                        byUser.forEach { group ->
                            item(key = "user-${group.userId}") {
                                Text(
                                    stringResource(Res.string.task_user, group.userId),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = paper.ink,
                                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                                )
                            }
                            items(group.todos, key = { it.id }) { todo ->
                                SavedRow(todo = todo, subtitle = null, onRemove = { viewModel.onRemove(todo) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedRow(todo: Todo, subtitle: String?, onRemove: () -> Unit) {
    val paper = LocalPaper.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(todo.todo, style = MaterialTheme.typography.bodyLarge, color = paper.ink)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = paper.ink.copy(alpha = 0.7f)
                    )
                }
            }
            Box(
                Modifier.size(44.dp).clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) { Text("★", color = paper.margin, fontSize = 24.sp) }
        }
        HorizontalDivider(color = paper.rule)
    }
}

@OptIn(ExperimentalTime::class)
private fun formatSavedAt(millis: Long): String =
    Instant.fromEpochMilliseconds(millis).toString().take(16).replace('T', ' ')