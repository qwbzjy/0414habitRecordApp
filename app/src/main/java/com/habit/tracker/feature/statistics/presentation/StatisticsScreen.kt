package com.habit.tracker.feature.statistics.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habit.tracker.core.designsystem.*
import org.koin.androidx.compose.koinViewModel

@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatisticsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "数据统计",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HabitCardBackground
                )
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
                // 统计概览卡片
                item {
                    OverviewCards(
                        totalHabits = uiState.totalHabits,
                        totalChecked = uiState.totalChecked,
                        weekRate = uiState.weekCompletionRate,
                        monthRate = uiState.monthCompletionRate
                    )
                }
                
                // 柱状图
                item {
                    BarChartCard(
                        data = uiState.barChartData,
                        title = "本周每日完成率"
                    )
                }
                
                // 折线图
                item {
                    LineChartCard(
                        data = uiState.lineChartData,
                        title = "近6个月完成趋势"
                    )
                }
            }
        }
    }
}

@Composable
fun OverviewCards(
    totalHabits: Int,
    totalChecked: Int,
    weekRate: Float,
    monthRate: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = "习惯总数",
                value = "$totalHabits",
                icon = Icons.Default.List
            )
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = "累计打卡",
                value = "$totalChecked",
                icon = Icons.Default.CheckCircle
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = "本周完成率",
                value = "${weekRate.toInt()}%",
                icon = Icons.Default.DateRange
            )
            OverviewCard(
                modifier = Modifier.weight(1f),
                title = "本月完成率",
                value = "${monthRate.toInt()}%",
                icon = Icons.Default.CalendarToday
            )
        }
    }
}

@Composable
fun OverviewCard(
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
                style = MaterialTheme.typography.headlineMedium,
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
fun BarChartCard(
    data: List<Float>,
    title: String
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (data.isEmpty()) {
                Text(
                    text = "暂无数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                )
            } else {
                BarChart(
                    data = data,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                
                // X轴标签
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    data.indices.forEach { index ->
                        Text(
                            text = "Day ${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HabitTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BarChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barWidth = size.width / (data.size * 2)
        val maxHeight = size.height * 0.8f
        
        data.forEachIndexed { index, value ->
            val barHeight = (value / 100f) * maxHeight
            val x = index * 2 * barWidth + barWidth / 2
            val y = size.height - barHeight
            
            // 绘制柱子
            drawRoundRect(
                color = HabitPrimary.copy(alpha = 0.3f + (value / 100f) * 0.7f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
        
        // 绘制Y轴刻度线
        for (i in 0..4) {
            val y = size.height * 0.8f - (i * size.height * 0.2f)
            drawLine(
                color = HabitDivider,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Composable
fun LineChartCard(
    data: List<Float>,
    title: String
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (data.isEmpty()) {
                Text(
                    text = "暂无数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                )
            } else {
                LineChart(
                    data = data,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                
                // X轴标签
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    data.indices.forEach { index ->
                        Text(
                            text = "M${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HabitTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val pointSpacing = size.width / (data.size - 1).coerceAtLeast(1)
        val maxHeight = size.height * 0.8f
        
        // 绘制网格线
        for (i in 0..4) {
            val y = size.height * 0.8f - (i * size.height * 0.2f)
            drawLine(
                color = HabitDivider,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }
        
        // 绘制折线
        if (data.size > 1) {
            val path = Path()
            
            data.forEachIndexed { index, value ->
                val x = index * pointSpacing
                val y = size.height * 0.8f - (value / 100f) * maxHeight
                
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            
            drawPath(
                path = path,
                color = HabitPrimary,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )
            
            // 绘制数据点
            data.forEachIndexed { index, value ->
                val x = index * pointSpacing
                val y = size.height * 0.8f - (value / 100f) * maxHeight
                
                drawCircle(
                    color = HabitPrimary,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y)
                )
                
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}
