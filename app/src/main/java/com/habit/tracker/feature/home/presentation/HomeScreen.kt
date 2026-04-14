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
                onNavigateToStatistics = onNavigateToStatistics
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
                    EmptyStateView(
                        title = "出错了",
                        description = uiState.error,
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
                                onClick = { onNavigateToDetail(habit.id) }
                            )
                        }
                        
                        // 今日完成度卡片
                        item {
                            TodayCompletionCard(
                                completionRate = uiState.todayCompletionRate
                            )
                        }
                        
                        // 今日打卡按钮
                        item {
                            CheckInButton(
                                onClick = {
                                    // 一键打卡所有未完成习惯
                                    uiState.habits.filterNot { it.isCheckedToday }.forEach { habit ->
                                        viewModel.onEvent(HomeUiEvent.CheckInHabit(habit.id))
                                    }
                                }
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
                text = "习惯打卡",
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
    onClick: () -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 左侧：图标 + 文字
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 图标
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(habit.color.toLong(16)).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getIconForHabit(habit.icon),
                        contentDescription = habit.name,
                        tint = Color(habit.color.toLong(16)),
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
                    if (habit.isCheckedToday) {
                        Text(
                            text = habit.statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = HabitPrimary
                        )
                    } else {
                        // 进度条
                        ProgressBar(
                            progress = habit.progress,
                            color = Color(habit.color.toLong(16))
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
fun CheckInButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HabitPrimary
        )
    ) {
        Text(
            text = "今日打卡",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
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
    onNavigateToStatistics: () -> Unit
) {
    NavigationBar(
        containerColor = HabitCardBackground,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "首页"
                )
            },
            label = { Text("首页") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary
            )
        )
        
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToEditor,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "添加习惯"
                )
            },
            label = { Text("添加习惯") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary
            )
        )
        
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToStatistics,
            icon = {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "统计"
                )
            },
            label = { Text("统计") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitPrimary,
                selectedTextColor = HabitPrimary,
                unselectedIconColor = HabitTextSecondary,
                unselectedTextColor = HabitTextSecondary
            )
        )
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
        else -> Icons.Default.Star
    }
}
