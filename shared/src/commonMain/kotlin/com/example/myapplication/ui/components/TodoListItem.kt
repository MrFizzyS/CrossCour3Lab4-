package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.Todo
import com.example.myapplication.generated.resources.*
import com.example.myapplication.ui.theme.LocalPaper
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListItem(
    todo: Todo,
    selected: Boolean,
    isSaved: Boolean,
    showOwner: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onToggleSaved: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaper.current
    val state = rememberSwipeToDismissBoxState()

    LaunchedEffect(state.currentValue) {
        if (state.currentValue != SwipeToDismissBoxValue.Settled) onDelete()
    }

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
            val direction = state.dismissDirection
            if (direction != SwipeToDismissBoxValue.Settled) {
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    contentAlignment = if (direction == SwipeToDismissBoxValue.StartToEnd)
                        Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Text(
                        stringResource(Res.string.throw_away),
                        style = MaterialTheme.typography.labelLarge,
                        color = paper.margin
                    )
                }
            }
        }
    ) {
        Column(
            Modifier
                .graphicsLayer {
                    val direction = state.dismissDirection
                    val p = if (direction == SwipeToDismissBoxValue.Settled) 0f else state.progress
                    val dir = if (direction == SwipeToDismissBoxValue.StartToEnd) 1f else -1f
                    rotationZ = dir * p * 10f
                    val s = 1f - 0.2f * p
                    scaleX = s
                    scaleY = s
                    alpha = 1f - 0.5f * p
                }
                .fillMaxWidth()
                .background(paper.paper)
                .background(if (selected) paper.rule.copy(alpha = 0.35f) else Color.Transparent)
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clickable(onClick = onToggle)
                        .border(1.5.dp, paper.ink, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (todo.completed) Text("✓", color = paper.ink)
                }
                Spacer(Modifier.width(14.dp))
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(onClick = onClick)
                        .alpha(if (todo.completed) 0.55f else 1f)
                ) {
                    Text(
                        todo.todo,
                        style = MaterialTheme.typography.bodyLarge,
                        color = paper.ink,
                        textDecoration = if (todo.completed) TextDecoration.LineThrough else null
                    )
                    if (showOwner) {
                        Text(
                            stringResource(Res.string.task_user, todo.userId),
                            style = MaterialTheme.typography.bodyMedium,
                            color = paper.ink.copy(alpha = 0.65f)
                        )
                    }
                }
                Box(
                    Modifier.size(44.dp).clickable(onClick = onToggleSaved),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isSaved) "★" else "☆",
                        color = if (isSaved) paper.margin else paper.ink.copy(alpha = 0.7f),
                        fontSize = 24.sp
                    )
                }
            }
            HorizontalDivider(color = paper.rule)
        }
    }
}