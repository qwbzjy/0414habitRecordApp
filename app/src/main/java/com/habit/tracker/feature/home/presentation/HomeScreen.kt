package com.habit.tracker.feature.home.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToEditor: (Long?) -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("习惯打卡") },
                actions = {
                    IconButton(onClick = onNavigateToStatistics) {
                        Icon(
                            androidx.compose.material.icons.Icons.Default.Star,
                            contentDescription = "统计"
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = "设置"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToEditor(null) }) {
                Icon(
                    androidx.compose.material.icons.Icons.Default.Add,
                    contentDescription = "添加习惯"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text("首页 - 习惯列表")
        }
    }
}
