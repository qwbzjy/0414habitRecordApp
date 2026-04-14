package com.habit.tracker.feature.detail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.habit.tracker.core.common.DateUtils
import com.habit.tracker.core.designsystem.*
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import org.koin.androidx.compose.koinViewModel

@Composable
fun HabitDetailScreen(
    habitId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: () -> Unit,
    viewModel: HabitDetailViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            DetailTopAppBar(
                habitName = uiState.habit?.name ?: "习惯详情",
                onNavigateBack = onNavigateBack,
                onNavigateToEditor = onNavigateToEditor
            )
        },
        containerColor = HabitBackground
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HabitPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 统计卡片
                item {
                    StatsCards(
                        currentStreak = uiState.currentStreak,
                        longestStreak = uiState.longestStreak,
                        totalChecked = uiState.totalChecked,
                        monthChecked = uiState.monthChecked,
                        totalSkipped = uiState.totalSkipped
                    )
                }

                // 奖励信息卡片
                item {
                    val habit = uiState.habit
                    if (habit != null && (habit.rewardName.isNotEmpty() || habit.rewardDescription.isNotEmpty())) {
                        RewardInfoCard(
                            rewardName = habit.rewardName,
                            rewardDescription = habit.rewardDescription
                        )
                    }
                }

                // 日历
                item {
                    CalendarCard(
                        calendarData = uiState.calendarData,
                        year = uiState.selectedYear,
                        month = uiState.selectedMonth
                    )
                }
                
                // 今日打卡操作
                item {
                    TodayCheckInCard(
                        isCheckedToday = uiState.records.any { 
                            DateUtils.isSameDay(it.date, System.currentTimeMillis()) && it.status == 1 
                        },
                        onCheckIn = { viewModel.checkIn() },
                        onSkip = { viewModel.skip() }
                    )
                }
                
                // 历史记录
                item {
                    HistoryRecordsCard(
                        recordsByMonth = uiState.recordsByMonth,
                        totalRecords = uiState.records.size
                    )
                }
            }
        }
    }
}

@Composable
fun DetailTopAppBar(
    habitName: String,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = habitName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回"
                )
            }
        },
        actions = {
            IconButton(onClick = onNavigateToEditor) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "编辑"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = HabitCardBackground
        )
    )
}

@Composable
fun StatsCards(
    currentStreak: Int,
    longestStreak: Int,
    totalChecked: Int,
    monthChecked: Int,
    totalSkipped: Int
) {
    // 第一行
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "当前连续",
            value = "$currentStreak 天",
            icon = Icons.Default.LocalFireDepartment
        )

        StatCard(
            modifier = Modifier.weight(1f),
            title = "最长连续",
            value = "$longestStreak 天",
            icon = Icons.Default.TrendingUp
        )

        StatCard(
            modifier = Modifier.weight(1f),
            title = "本月打卡",
            value = "$monthChecked 次",
            icon = Icons.Default.CalendarMonth
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 第二行
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "累计打卡",
            value = "$totalChecked 天",
            icon = Icons.Default.CheckCircle
        )

        StatCard(
            modifier = Modifier.weight(1f),
            title = "累计跳过",
            value = "$totalSkipped 次",
            icon = Icons.Default.SkipNext
        )

        // 占位卡片
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = HabitCardBackground
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "坚持",
                    tint = HabitPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = HabitPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = HabitTextSecondary
            )
        }
    }
}

@Composable
fun CalendarCard(
    calendarData: List<CalendarDay>,
    year: Int,
    month: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 月份标题
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = year.toString() + "年" + month.toString() + "月",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextPrimary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 星期标题
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodySmall,
                        color = HabitTextSecondary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 日历网格
            CalendarGrid(calendarData = calendarData)
            
            // 图例
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = HabitPrimary, label = "已打卡")
                LegendItem(color = HabitError, label = "已跳过")
                LegendItem(color = HabitDivider, label = "未打卡")
            }
        }
    }
}

@Composable
fun CalendarGrid(
    calendarData: List<CalendarDay>
) {
    val weeks = calendarData.chunked(7)
    
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { day ->
                    CalendarDayItem(
                        day = day,
                        modifier = Modifier.weight(1f)
                    )
                }
                // 填充空白
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CalendarDayItem(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .then(
                when {
                    day.day == 0 -> Modifier // 空白
                    day.status == 1 -> Modifier.background(HabitPrimary)
                    day.status == 2 -> Modifier.background(HabitError)
                    day.isToday -> Modifier.border(2.dp, HabitPrimary, CircleShape)
                    else -> Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (day.day > 0) {
            Text(
                text = day.day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    day.status == 1 -> Color.White
                    day.status == 2 -> Color.White
                    day.isToday -> HabitPrimary
                    else -> HabitTextPrimary
                },
                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = HabitTextSecondary
        )
    }
}

@Composable
fun TodayCheckInCard(
    isCheckedToday: Boolean,
    onCheckIn: () -> Unit,
    onSkip: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "今日打卡",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (isCheckedToday) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "已打卡",
                        tint = HabitPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "今日已完成打卡",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HabitPrimary
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onCheckIn,
                        modifier = Modifier.weight(1f),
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
                        Text("打卡")
                    }
                    
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = HabitTextSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "跳过",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("跳过")
                    }
                }
            }
        }
    }
}

@Composable
fun RewardInfoCard(
    rewardName: String,
    rewardDescription: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = "奖励",
                    tint = HabitPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "物质奖励",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 奖励名称
            Text(
                text = rewardName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = HabitPrimary
            )

            // 奖励描述
            if (rewardDescription.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = rewardDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitTextSecondary
                )
            }
        }
    }
}

@Composable
fun HistoryRecordsCard(
    recordsByMonth: Map<String, List<HabitRecord>>,
    totalRecords: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "历史记录",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextPrimary
                )
                
                Text(
                    text = "共 $totalRecords 条",
                    style = MaterialTheme.typography.bodySmall,
                    color = HabitTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (recordsByMonth.isEmpty()) {
                Text(
                    text = "暂无打卡记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                )
            } else {
                // 按月分组显示
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    recordsByMonth.forEach { (month, records) ->
                        MonthRecordsSection(
                            month = month,
                            records = records
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthRecordsSection(
    month: String,
    records: List<HabitRecord>
) {
    Column {
        // 月份标题
        Text(
            text = month,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = HabitPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 该月的记录
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            records.forEach { record ->
                HistoryRecordItem(record = record)
            }
        }
    }
}

@Composable
fun HistoryRecordItem(
    record: HabitRecord
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 状态图标
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when (record.status) {
                            1 -> HabitCompleted
                            2 -> HabitSkipped
                            else -> HabitUncompleted
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (record.status) {
                        1 -> Icons.Default.Check
                        2 -> Icons.Default.Close
                        else -> Icons.Default.Remove
                    },
                    contentDescription = "状态",
                    tint = when (record.status) {
                        1 -> HabitPrimary
                        2 -> HabitError
                        else -> HabitTextSecondary
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
            
            Column {
                Text(
                    text = DateUtils.formatDate(record.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitTextPrimary
                )
                if (record.note.isNotEmpty()) {
                    Text(
                        text = record.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = HabitTextSecondary
                    )
                }
            }
        }
        
        Text(
            text = when (record.status) {
                1 -> "已打卡"
                2 -> "已跳过"
                else -> "未打卡"
            },
            style = MaterialTheme.typography.bodySmall,
            color = when (record.status) {
                1 -> HabitPrimary
                2 -> HabitError
                else -> HabitTextSecondary
            }
        )
    }
}
