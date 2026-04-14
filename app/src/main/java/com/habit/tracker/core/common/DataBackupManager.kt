package com.habit.tracker.core.common

import android.content.Context
import android.net.Uri
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * 数据备份管理器
 * 负责数据的导入导出功能
 */
class DataBackupManager(private val context: Context) {

    /**
     * 导出数据模型
     */
    @Serializable
    data class ExportData(
        val version: Int = 1,
        val exportTime: Long = System.currentTimeMillis(),
        val habits: List<Habit> = emptyList(),
        val records: List<HabitRecord> = emptyList()
    )

    /**
     * 导出数据到文件
     */
    suspend fun exportData(
        habits: List<Habit>,
        records: List<HabitRecord>,
        uri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val exportData = ExportData(
                habits = habits,
                records = records,
                exportTime = System.currentTimeMillis()
            )

            val jsonString = Json.encodeToString(exportData)

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(jsonString)
                    writer.flush()
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 从文件导入数据
     */
    suspend fun importData(uri: Uri): Result<ExportData> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
            } ?: return@withContext Result.failure(IllegalArgumentException("无法读取文件"))

            val exportData = Json.decodeFromString<ExportData>(jsonString)
            
            // 验证数据格式
            if (exportData.version != 1) {
                return@withContext Result.failure(IllegalStateException("不支持的备份文件格式"))
            }

            Result.success(exportData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成导出文件名
     */
    fun generateExportFileName(): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = dateFormat.format(Date())
        return "habit_tracker_backup_$timestamp.json"
    }
}
