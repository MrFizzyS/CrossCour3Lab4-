package com.example.myapplication.ui.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.generated.resources.*
import com.example.myapplication.ui.adaptive.rememberWindowSize
import com.example.myapplication.ui.components.ChecklistIndicator
import com.example.myapplication.ui.components.PaperSheet
import com.example.myapplication.ui.theme.LocalPaper
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private data class OnboardingPage(
    val title: StringResource,
    val description: StringResource
)

private val pages = listOf(
    OnboardingPage(Res.string.onb_title_1, Res.string.onb_desc_1),
    OnboardingPage(Res.string.onb_title_2, Res.string.onb_desc_2),
    OnboardingPage(Res.string.onb_title_3, Res.string.onb_desc_3)
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val paper = LocalPaper.current
    val windowSize = rememberWindowSize()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { state.pageCount })

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToAuth -> onFinished()
            }
        }
    }
    LaunchedEffect(state.page) {
        if (pagerState.currentPage != state.page) pagerState.animateScrollToPage(state.page)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect {
            viewModel.onIntent(OnboardingIntent.PageChanged(it))
        }
    }

    Box(
        Modifier.fillMaxSize().background(paper.desk).safeDrawingPadding().padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        PaperSheet(Modifier.widthIn(max = 1100.dp).fillMaxWidth().fillMaxHeight()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { viewModel.onIntent(OnboardingIntent.Skip) }) {
                    Text(stringResource(Res.string.skip), color = paper.ink)
                }
            }
            if (windowSize.isWide) {
                WidePane(Modifier.weight(1f), pagerState, state, viewModel::onIntent)
            } else {
                NarrowPane(Modifier.weight(1f), pagerState, state, viewModel::onIntent)
            }
        }
    }
}

@Composable
private fun NarrowPane(
    modifier: Modifier,
    pagerState: PagerState,
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit
) {
    Column(modifier) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MiniTodoSheet(kind = index, active = pagerState.currentPage == index)
                Spacer(Modifier.height(32.dp))
                PageTexts(pages[index], TextAlign.Center)
            }
        }
        Controls(state, onIntent, Modifier.fillMaxWidth())
    }
}

@Composable
private fun WidePane(
    modifier: Modifier,
    pagerState: PagerState,
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxHeight()
        ) { index ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MiniTodoSheet(kind = index, active = pagerState.currentPage == index)
            }
        }
        Spacer(Modifier.width(24.dp))
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Crossfade(targetState = state.page) { page ->
                    Column { PageTexts(pages[page], TextAlign.Start) }
                }
                Spacer(Modifier.height(32.dp))
                Controls(state, onIntent, Modifier.widthIn(max = 360.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PageTexts(page: OnboardingPage, textAlign: TextAlign) {
    val paper = LocalPaper.current
    Text(
        stringResource(page.title),
        style = MaterialTheme.typography.headlineMedium,
        color = paper.ink,
        textAlign = textAlign
    )
    Spacer(Modifier.height(12.dp))
    Text(
        stringResource(page.description),
        style = MaterialTheme.typography.bodyLarge,
        color = paper.ink.copy(alpha = 0.8f),
        textAlign = textAlign
    )
}

@Composable
private fun Controls(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaper.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        ChecklistIndicator(
            pageCount = state.pageCount,
            currentPage = state.page,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Button(
            onClick = { onIntent(OnboardingIntent.Next) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = paper.ink,
                contentColor = paper.paper
            )
        ) {
            Text(stringResource(if (state.isLast) Res.string.start else Res.string.next))
        }
        Spacer(Modifier.height(16.dp))
    }
}