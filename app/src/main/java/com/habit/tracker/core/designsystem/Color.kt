package com.habit.tracker.core.designsystem

import androidx.compose.ui.graphics.Color

// 主色
val HabitPrimary = Color(0xFF4CAF50)
val HabitPrimaryDark = Color(0xFF388E3C)
val HabitPrimaryLight = Color(0xFFC8E6C9)

// 辅助色
val HabitSecondary = Color(0xFFFF9800)
val HabitSecondaryDark = Color(0xFFF57C00)
val HabitSecondaryLight = Color(0xFFFFE0B2)

// 背景色
val HabitBackground = Color(0xFFF8F9FA)
val HabitCardBackground = Color(0xFFFFFFFF)

// 文字颜色
val HabitTextPrimary = Color(0xFF212121)
val HabitTextSecondary = Color(0xFF757575)
val HabitTextHint = Color(0xFFBDBDBD)

// 状态颜色
val HabitCompleted = Color(0xFFE8F5E9)
val HabitUncompleted = Color(0xFFFFF3E0)
val HabitSkipped = Color(0xFFF5F5F5)
val HabitDivider = Color(0xFFE0E0E0)
val HabitError = Color(0xFFF44336)

// 习惯颜色列表（用于不同习惯的标识色）
val HabitColors = listOf(
    Color(0xFF4CAF50),  // 绿
    Color(0xFF2196F3),  // 蓝
    Color(0xFFFF9800),  // 橙
    Color(0xFFE91E63),  // 粉
    Color(0xFF9C27B0),  // 紫
    Color(0xFF00BCD4),  // 青
    Color(0xFFFFC107),  // 黄
    Color(0xFF795548),  // 棕
    Color(0xFF607D8B),  // 蓝灰
    Color(0xFFF44336)   // 红
)

/**
 * 将 Color 转换为十六进制字符串（不带 # 前缀）
 */
fun Color.toHex(): String {
    val alpha = (alpha * 255).toInt()
    val red = (red * 255).toInt()
    val green = (green * 255).toInt()
    val blue = (blue * 255).toInt()
    return "%02X%02X%02X%02X".format(alpha, red, green, blue).substring(2) // 去掉 alpha
}
