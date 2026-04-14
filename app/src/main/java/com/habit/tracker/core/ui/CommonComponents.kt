package com.habit.tracker.core.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

/**
 * 全局 Snackbar 辅助函数
 */
@Composable
fun HandleSnackbarEvents(
    snackbarHostState: SnackbarHostState,
    eventFlow: Flow<String?>
) {
    LaunchedEffect(snackbarHostState) {
        eventFlow.collectLatest { message ->
            message?.let {
                snackbarHostState.showSnackbar(
                    message = it,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }
}

/**
 * 创建记住的 SnackbarHostState
 */
@Composable
fun rememberSnackbarHostState(): SnackbarHostState {
    return remember { SnackbarHostState() }
}
