package com.habit.tracker.feature.settings.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habit.tracker.core.common.DataBackupManager
import com.habit.tracker.core.designsystem.*
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // 显示消息
    LaunchedEffect(uiState.showMessage) {
        uiState.showMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    // 显示错误消息
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // 导出文件选择器
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            viewModel.exportData(it)
        }
    }

    // 导入文件选择器
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.importData(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "设置",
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = HabitBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(HabitBackground),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 数据管理卡片
            DataManagementCard(
                onExport = {
                    // 触发导出，打开文件选择器
                    val fileName = DataBackupManager(context).generateExportFileName()
                    exportLauncher.launch(fileName)
                },
                onImport = {
                    // 触发导入，打开文件选择器
                    importLauncher.launch(arrayOf("application/json"))
                },
                onClear = { viewModel.clearData() },
                isExporting = uiState.isExporting,
                isImporting = uiState.isImporting
            )

            // 主题切换
            ThemeSwitchCard(
                isDarkMode = uiState.darkMode == "dark",
                onDarkModeChange = { viewModel.onDarkModeChange(it) }
            )

            // 提醒时间设置
            ReminderSettingsCard(
                remindEnabled = uiState.remindEnabled,
                remindTime = uiState.remindTime,
                onRemindEnabledChange = { viewModel.onRemindEnabledChange(it) },
                onRemindTimeChange = { viewModel.onRemindTimeChange(it) }
            )

            // 关于
            AboutCard()
        }
    }
}

@Composable
fun DataManagementCard(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClear: () -> Unit,
    isExporting: Boolean,
    isImporting: Boolean
) {
    var showClearDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "数据管理",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HabitTextPrimary
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 数据导出
                DataActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CloudUpload,
                    text = "数据导出",
                    isLoading = isExporting,
                    onClick = onExport,
                    outlined = true
                )
                
                // 数据导入
                DataActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CloudDownload,
                    text = "数据导入",
                    isLoading = isImporting,
                    onClick = onImport,
                    outlined = true
                )
                
                // 清空数据
                DataActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.DeleteSweep,
                    text = "清空数据",
                    isLoading = false,
                    onClick = { showClearDialog = true },
                    outlined = false,
                    containerColor = HabitError,
                    contentColor = Color.White
                )
            }
        }
    }
    
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("确认清空") },
            text = { Text("此操作不可恢复，确定要清空所有数据吗？") },
            confirmButton = {
                TextButton(onClick = {
                    onClear()
                    showClearDialog = false
                }) {
                    Text("确定", color = HabitError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun DataActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    outlined: Boolean,
    containerColor: Color = HabitPrimary,
    contentColor: Color = Color.White
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(24.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = HabitPrimary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = HabitPrimary
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text)
            }
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(24.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text)
            }
        }
    }
}

@Composable
fun ThemeSwitchCard(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "主题切换",
                    tint = HabitPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "深色模式",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HabitTextPrimary
                )
            }
            
            Switch(
                checked = isDarkMode,
                onCheckedChange = onDarkModeChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = HabitPrimary,
                    uncheckedThumbColor = androidx.compose.ui.graphics.Color(0xFFBDBDBD),
                    uncheckedTrackColor = androidx.compose.ui.graphics.Color(0xFFE0E0E0)
                )
            )
        }
    }
}

@Composable
fun ReminderSettingsCard(
    remindEnabled: Boolean,
    remindTime: String,
    onRemindEnabledChange: (Boolean) -> Unit,
    onRemindTimeChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "提醒设置",
                        tint = HabitPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "打卡提醒",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = HabitTextPrimary
                    )
                }
                
                Switch(
                    checked = remindEnabled,
                    onCheckedChange = onRemindEnabledChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = HabitPrimary,
                        uncheckedThumbColor = androidx.compose.ui.graphics.Color(0xFFBDBDBD),
                        uncheckedTrackColor = androidx.compose.ui.graphics.Color(0xFFE0E0E0)
                    )
                )
            }
            
            if (remindEnabled) {
                ReminderTimePicker(
                    time = remindTime,
                    onTimeChange = onRemindTimeChange
                )
            }
        }
    }
}

@Composable
fun ReminderTimePicker(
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
            modifier = Modifier.padding(horizontal = 8.dp),
            color = HabitTextPrimary
        )
        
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
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = HabitTextPrimary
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
fun AboutCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HabitCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "关于",
                    tint = HabitPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "关于",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HabitTextPrimary
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = HabitTextSecondary
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "更多",
                    tint = HabitTextHint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
