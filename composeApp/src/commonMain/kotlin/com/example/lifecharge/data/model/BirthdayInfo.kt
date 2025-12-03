package com.example.lifecharge.data.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * 生日信息数据模型
 */
@Serializable
data class BirthdayInfo(
    val id: String, // 唯一标识符
    val name: String, // 姓名
    val birthDateTime: LocalDateTime, // 生日日期和时间
    val estimatedLifeYears: Int, // 预估寿命（年）
    val createdAt: Long = System.currentTimeMillis(), // 创建时间
    val updatedAt: Long = System.currentTimeMillis() // 更新时间
) {
    /**
     * 计算已经存在的天数
     */
    fun calculateDaysLived(now: LocalDateTime): Long {
        return calculateDaysBetween(birthDateTime, now)
    }

    /**
     * 计算已经存在的月数
     */
    fun calculateMonthsLived(now: LocalDateTime): Int {
        val years = now.year - birthDateTime.year
        val months = now.monthNumber - birthDateTime.monthNumber
        return years * 12 + months
    }

    /**
     * 计算已经存在的年数
     */
    fun calculateYearsLived(now: LocalDateTime): Int {
        return now.year - birthDateTime.year
    }

    /**
     * 计算剩余电量百分比（精确到小数点后1位）
     */
    fun calculateRemainingBatteryPercentage(now: LocalDateTime): Float {
        val daysLived = calculateDaysLived(now)
        val totalDays = (estimatedLifeYears * 365.25).toLong() // 考虑闰年
        val percentage = ((totalDays - daysLived).toFloat() / totalDays * 100)
        return percentage.coerceIn(0f, 100f)
    }

    private fun calculateDaysBetween(start: LocalDateTime, end: LocalDateTime): Long {
        // 简单计算：转换为天数
        val startDays = start.year * 365L + start.dayOfYear
        val endDays = end.year * 365L + end.dayOfYear
        return (endDays - startDays).coerceAtLeast(0)
    }
}

/**
 * 导入导出的数据容器
 */
@Serializable
data class BirthdayDataExport(
    val version: Int = 1, // 数据格式版本
    val exportTime: Long = System.currentTimeMillis(),
    val data: List<BirthdayInfo>
)

