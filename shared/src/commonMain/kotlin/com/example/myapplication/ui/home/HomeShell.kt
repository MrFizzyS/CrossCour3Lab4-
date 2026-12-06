package com.example.myapplication.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.myapplication.generated.resources.*
import com.example.myapplication.ui.saved.SavedScreen
import com.example.myapplication.ui.theme.LocalPaper
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeShell(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onShowOnboarding: () -> Unit,
    onSignedOut: () -> Unit
) {
    val paper = LocalPaper.current
    var tab by rememberSaveable { mutableIntStateOf(0) }

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = paper.ink,
        selectedTextColor = paper.ink,
        indicatorColor = paper.rule.copy(alpha = 0.6f),
        unselectedIconColor = paper.ink.copy(alpha = 0.6f),
        unselectedTextColor = paper.ink.copy(alpha = 0.6f)
    )

    Scaffold(
        containerColor = paper.desk,
        bottomBar = {
            NavigationBar(containerColor = paper.paper, contentColor = paper.ink) {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Text("🌐") },
                    label = { Text(stringResource(Res.string.tab_network)) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Text("💾") },
                    label = { Text(stringResource(Res.string.tab_database)) },
                    colors = itemColors
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> HomeScreen(darkTheme, onDarkThemeChange, onShowOnboarding, onSignedOut)
                else -> SavedScreen()
            }
        }
    }
}