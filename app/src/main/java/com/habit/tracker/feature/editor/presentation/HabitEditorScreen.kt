package com.habit.tracker.feature.editor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.habit.tracker.core.designsystem.*
import org.koin.androidx.compose.koinViewModel

@Composable
fun HabitEditorScreen(
    habitId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: HabitEditorViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // 保存成功后返回
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }
    
    // 显示错误
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            // 可以通过 Snackbar 显示错误
        }
    }
    
    Scaffold(
        topBar = {
            EditorTopAppBar(
                isEditMode = habitId != null,
                onNavigateBack = onNavigateBack,
                onDelete = { viewModel.deleteHabit() }
            )
        },
        containerColor = HabitBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(HabitBackground),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PaddingValues(16.dp).let { padding ->
                Column(
                    modifier = Modifier.padding(padding),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // 名称输入
                    NameInputSection(
                        name = uiState.name,
                        onNameChange = { viewModel.onNameChange(it) }
                    )
                    
                    // 图标选择
                    IconSelectorSection(
                        selectedIcon = uiState.selectedIcon,
                        onIconSelect = { viewModel.onIconSelect(it) }
                    )
                    
                    // 颜色选择
                    ColorSelectorSection(
                        selectedColor = uiState.selectedColor,
                        onColorSelect = { viewModel.onColorSelect(it) }
                    )
                    
                    // 重复周期
                    RepeatTypeSection(
                        repeatType = uiState.repeatType,
                        repeatDays = uiState.repeatDays,
                        onRepeatTypeChange = { viewModel.onRepeatTypeChange(it) },
                        onRepeatDaysChange = { viewModel.onRepeatDaysChange(it) }
                    )
                    
                    // 提醒设置
                    ReminderSection(
                        remindEnabled = uiState.remindEnabled,
                        remindTime = uiState.remindTime,
                        onRemindEnabledChange = { viewModel.onRemindEnabledChange(it) },
                        onRemindTimeChange = { viewModel.onRemindTimeChange(it) }
                    )
                    
                    // 目标天数
                    TargetDaysSection(
                        targetDays = uiState.targetDays,
                        onTargetDaysChange = { viewModel.onTargetDaysChange(it) }
                    )

                    // 物质奖励设置
                    RewardSection(
                        rewardName = uiState.rewardName,
                        rewardDescription = uiState.rewardDescription,
                        onRewardNameChange = { viewModel.onRewardNameChange(it) },
                        onRewardDescriptionChange = { viewModel.onRewardDescriptionChange(it) }
                    )
                }
            }
            
            // 底部按钮
            BottomActionsSection(
                onSave = { viewModel.saveHabit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun EditorTopAppBar(
    isEditMode: Boolean,
    onNavigateBack: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    TopAppBar(
        title = {
            Text(
                text = if (isEditMode) "编辑习惯" else "新建习惯",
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
            if (isEditMode) {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = HabitError
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = HabitCardBackground
        )
    )
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这个习惯吗？相关打卡记录也会被删除。") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("删除", color = HabitError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun NameInputSection(
    name: String,
    onNameChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "名称",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )
        
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("输入习惯名称", color = HabitTextHint) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            textStyle = LocalTextStyle.current.copy(color = HabitTextPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HabitPrimary,
                unfocusedBorderColor = HabitDivider
            )
        )
    }
}

@Composable
fun IconSelectorSection(
    selectedIcon: Int,
    onIconSelect: (Int) -> Unit
) {
    val icons = listOf(
        1 to Icons.Default.WbSunny,
        2 to Icons.Default.MenuBook,
        3 to Icons.Default.FitnessCenter,
        4 to Icons.Default.CheckCircle,
        5 to Icons.Default.Star,
        6 to Icons.Default.Favorite,
        7 to Icons.Default.LocalCafe,
        8 to Icons.Default.MusicNote,
        9 to Icons.Default.Home,
        10 to Icons.Default.Work,
        11 to Icons.Default.School,
        12 to Icons.Default.SelfImprovement
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "图标",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )
        
        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(120.dp)
        ) {
            items(icons) { (id, icon) ->
                IconItem(
                    icon = icon,
                    isSelected = selectedIcon == id,
                    onClick = { onIconSelect(id) }
                )
            }
        }
    }
}

@Composable
fun IconItem(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isSelected) HabitPrimary.copy(alpha = 0.1f) else HabitCardBackground)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) HabitPrimary else HabitDivider,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "图标",
            tint = if (isSelected) HabitPrimary else HabitTextSecondary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ColorSelectorSection(
    selectedColor: String,
    onColorSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "颜色",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            HabitColors.forEach { color ->
                ColorItem(
                    color = color,
                    isSelected = selectedColor == color.toHex(),
                    onClick = { onColorSelect(color.toHex()) }
                )
            }
        }
    }
}

@Composable
fun ColorItem(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 3.dp,
                        color = HabitTextPrimary,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    )
}

@Composable
fun RepeatTypeSection(
    repeatType: String,
    repeatDays: List<Int>,
    onRepeatTypeChange: (String) -> Unit,
    onRepeatDaysChange: (List<Int>) -> Unit
) {
    val repeatTypes = listOf("每天", "工作日", "周末", "自定义")
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "重复周期",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )
        
        // 重复类型选择
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            repeatTypes.forEach { type ->
                FilterChip(
                    selected = repeatType == type,
                    onClick = { onRepeatTypeChange(type) },
                    label = { Text(type) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HabitPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        
        // 自定义星期选择
        if (repeatType == "自定义") {
            val weekDays = listOf("一", "二", "三", "四", "五", "六", "日")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                weekDays.forEachIndexed { index, day ->
                    val dayNumber = index + 1
                    WeekDayChip(
                        day = day,
                        isSelected = repeatDays.contains(dayNumber),
                        onClick = {
                            val newDays = if (repeatDays.contains(dayNumber)) {
                                repeatDays - dayNumber
                            } else {
                                repeatDays + dayNumber
                            }
                            onRepeatDaysChange(newDays)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.WeekDayChip(
    day: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(day, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = HabitPrimary,
            selectedLabelColor = Color.White
        ),
        modifier = Modifier.weight(1f)
    )
}

@Composable
fun ReminderSection(
    remindEnabled: Boolean,
    remindTime: String,
    onRemindEnabledChange: (Boolean) -> Unit,
    onRemindTimeChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "提醒",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HabitTextPrimary
            )
            
            Switch(
                checked = remindEnabled,
                onCheckedChange = onRemindEnabledChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = HabitPrimary
                )
            )
        }
        
        if (remindEnabled) {
            TimePicker(
                time = remindTime,
                onTimeChange = onRemindTimeChange
            )
        }
    }
}

@Composable
fun TimePicker(
    time: String,
    onTimeChange: (String) -> Unit
) {
    var hour by remember { mutableStateOf(time.split(":")[0].toInt()) }
    var minute by remember { mutableStateOf(time.split(":")[1].toInt()) }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        // 小时选择
        TimeNumberPicker(
            value = hour,
            range = 0..23,
            onValueChange = {
                hour = it
                onTimeChange("${it.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}")
            }
        )
        
        Text(
            text = ":",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        
        // 分钟选择
        TimeNumberPicker(
            value = minute,
            range = 0..59,
            onValueChange = {
                minute = it
                onTimeChange("${hour.toString().padStart(2, '0')}:${it.toString().padStart(2, '0')}")
            }
        )
    }
}

@Composable
fun TimeNumberPicker(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(
            onClick = {
                if (value > range.first) {
                    onValueChange(value - 1)
                }
            }
        ) {
            Icon(Icons.Default.Remove, contentDescription = "减少")
        }
        
        Text(
            text = value.toString().padStart(2, '0'),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.Center
        )
        
        IconButton(
            onClick = {
                if (value < range.last) {
                    onValueChange(value + 1)
                }
            }
        ) {
            Icon(Icons.Default.Add, contentDescription = "增加")
        }
    }
}

@Composable
fun TargetDaysSection(
    targetDays: String,
    onTargetDaysChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "目标天数（可选）",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )
        
        OutlinedTextField(
            value = targetDays,
            onValueChange = {
                if (it.isEmpty() || it.all { c -> c.isDigit() }) {
                    onTargetDaysChange(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("例如：30", color = HabitTextHint) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HabitPrimary,
                unfocusedBorderColor = HabitDivider,
                focusedTextColor = HabitTextPrimary,
                unfocusedTextColor = HabitTextPrimary,
                cursorColor = HabitPrimary
            )
        )
    }
}

@Composable
fun RewardSection(
    rewardName: String,
    rewardDescription: String,
    onRewardNameChange: (String) -> Unit,
    onRewardDescriptionChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "物质奖励（可选）",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HabitTextPrimary
        )

        // 奖励名称输入
        OutlinedTextField(
            value = rewardName,
            onValueChange = onRewardNameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("例如：看一场电影、买一件衣服", color = HabitTextHint) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HabitPrimary,
                unfocusedBorderColor = HabitDivider,
                focusedTextColor = HabitTextPrimary,
                unfocusedTextColor = HabitTextPrimary,
                cursorColor = HabitPrimary
            )
        )

        // 奖励描述输入
        OutlinedTextField(
            value = rewardDescription,
            onValueChange = onRewardDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("奖励详细说明（可选）", color = HabitTextHint) },
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HabitPrimary,
                unfocusedBorderColor = HabitDivider,
                focusedTextColor = HabitTextPrimary,
                unfocusedTextColor = HabitTextPrimary,
                cursorColor = HabitPrimary
            )
        )
    }
}

@Composable
fun BottomActionsSection(
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onSave,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HabitPrimary
        )
    ) {
        Text(
            text = "保存",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
