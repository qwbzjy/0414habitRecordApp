package com.habit.tracker.feature.home.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habit.tracker.core.designsystem.*
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToEditor: (Long?) -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            HomeTopAppBar()
        },
        bottomBar = {
            HomeBottomBar(
                onNavigateToEditor = { onNavigateToEditor(null) },
                onNavigateToStatistics = onNavigateToStatistics,
                onNavigateToSettings = onNavigateToSettings
            )
        },
        containerColor = HabitBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(HabitBackground)
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HabitPrimary)
                    }
                }
                uiState.error != null -> {
                    val errorMessage = uiState.error ?: "未知错误"
                    EmptyStateView(
                        title = "出错了",
                        description = errorMessage,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.habits.isEmpty() -> {
                    EmptyStateView(
                        title = "还没有习惯",
                        description = "点击下方按钮创建你的第一个习惯吧",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 习惯列表
                        items(uiState.habits, key = { it.id }) { habit ->
                            HabitCard(
                                habit = habit,
                                onClick = { onNavigateToDetail(habit.id) },
                                onCheckIn = { viewModel.onEvent(HomeUiEvent.CheckInHabit(habit.id)) },
                                onUndoCheckIn = { viewModel.onEvent(HomeUiEvent.UndoCheckIn(habit.id)) }
                            )
                        }

                        // 今日完成度卡片
                        item {
                            TodayCompletionCard(
                                completionRate = uiState.todayCompletionRate
                            )
                        }

                        // 底部间距
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeTopAppBar() {
    TopAppBar(
        title = {
            Text(
                text = "打卡",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = HabitCardBackground,
            titleContentColor = HabitTextPrimary
        )
    )
}

@Composable
fun HabitCard(
    habit: HabitItem,
    onClick: () -> Unit,
    onCheckIn: () -> Unit,
    onUndoCheckIn: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 上半部分：图标 + 文字 + 箭头
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 左侧：图标 + 文字
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 图标
                    val habitColor = parseHabitColor(habit.color)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(habitColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconVector = getIconForHabit(habit.icon)
                        Icon(
                            imageVector = iconVector,
                            contentDescription = habit.name,
                            tint = habitColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // 文字
                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HabitTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (habit.isCompleted) {
                            // 已完成周期 - 显示完成标签
                            Text(
                                text = habit.statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = HabitPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (habit.isCheckedToday) {
                            Text(
                                text = habit.statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = HabitPrimary
                            )
                        } else {
                            // 进度条
                            ProgressBar(
                                progress = habit.progress,
                                color = habitColor
                            )
                        }
                    }
                }

                // 右侧：箭头
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "查看详情",
                    tint = HabitTextHint,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 下半部分：打卡操作按钮
            Spacer(modifier = Modifier.height(12.dp))
            if (habit.isCompleted) {
                // 已完成周期 - 显示完成按钮（禁用）
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HabitCompleted,
                        contentColor = HabitPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "已完成",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("周期已完成")
                }
            } else if (habit.isCheckedToday) {
                // 已打卡状态 - 显示撤销按钮
                OutlinedButton(
                    onClick = onUndoCheckIn,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HabitTextSecondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Undo,
                        contentDescription = "撤销打卡",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("撤销打卡")
                }
            } else {
                // 未打卡状态 - 显示打卡按钮
                Button(
                    onClick = onCheckIn,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HabitPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "打卡",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("今日打卡")
                }
            }
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    color: Color = HabitPrimary,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "progress"
    )
    
    Box(
        modifier = modifier
            .width(120.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(HabitDivider)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
    }
}

@Composable
fun TodayCompletionCard(
    completionRate: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 图标
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HabitCompleted),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "完成度",
                        tint = HabitPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Column {
                    Text(
                        text = "今日完成度",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = HabitTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ProgressBar(
                        progress = completionRate,
                        modifier = Modifier.width(120.dp)
                    )
                }
            }
            
            Text(
                text = "${(completionRate * 100).toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HabitPrimary
            )
        }
    }
}


@Composable
fun EmptyStateView(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.List,
            contentDescription = "空状态",
            tint = HabitTextHint,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = HabitTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = HabitTextHint,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HomeBottomBar(
    onNavigateToEditor: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    NavigationBar(
        containerColor = HabitCardBackground,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "首页",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("首页") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary,
                indicatorColor = HabitPrimaryLight
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = onNavigateToEditor,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "添加习惯",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("添加") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary,
                indicatorColor = HabitPrimaryLight
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = onNavigateToStatistics,
            icon = {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "统计",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("统计") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary,
                indicatorColor = HabitPrimaryLight
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = onNavigateToSettings,
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "设置",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("设置") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary,
                indicatorColor = HabitPrimaryLight
            )
        )
    }
}

/**
 * 解析习惯颜色值
 * 支持格式: "4CAF50" 或 "#4CAF50" 或 "FF4CAF50"
 * 返回包含完全不透明度的 Color 对象
 */
fun parseHabitColor(colorString: String): Color {
    val cleaned = colorString.removePrefix("#")
    return when (cleaned.length) {
        6 -> {
            // RGB 格式，添加 FF alpha
            Color(0xFF000000.toLong() or cleaned.toLong(16))
        }
        8 -> {
            // ARGB 格式
            Color(cleaned.toLong(16))
        }
        else -> {
            // 默认返回绿色
            HabitPrimary
        }
    }
}

fun getIconForHabit(iconId: Int): ImageVector {
    return when (iconId) {
        1 -> Icons.Default.WbSunny
        2 -> Icons.Default.MenuBook
        3 -> Icons.Default.FitnessCenter
        4 -> Icons.Default.CheckCircle
        5 -> Icons.Default.Star
        6 -> Icons.Default.Favorite
        7 -> Icons.Default.LocalCafe
        8 -> Icons.Default.MusicNote
        9 -> Icons.Default.Home
        10 -> Icons.Default.Work
        11 -> Icons.Default.School
        12 -> Icons.Default.SelfImprovement
        else -> Icons.Default.Star
    }
}
