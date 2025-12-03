package com.example.lifecharge.data.storage

import com.example.lifecharge.data.model.BirthdayInfo
import com.example.lifecharge.data.model.BirthdayDataExport
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 本地存储接口
 */
interface LocalStorage {
    /**
     * 保存生日信息列表
     */
    suspend fun saveBirthdayList(list: List<BirthdayInfo>)

    /**
     * 读取生日信息列表
     */
    suspend fun loadBirthdayList(): List<BirthdayInfo>

    /**
     * 导出数据到字符串
     */
    fun exportToJson(list: List<BirthdayInfo>): String {
        val export = BirthdayDataExport(data = list)
        return Json.encodeToString(export)
    }

    /**
     * 从字符串导入数据
     */
    fun importFromJson(jsonString: String): BirthdayDataExport {
        return Json.decodeFromString(jsonString)
    }

    /**
     * 保存数据到文件路径
     */
    suspend fun saveToFile(path: String, content: String)

    /**
     * 从文件路径读取数据
     */
    suspend fun readFromFile(path: String): String
}

