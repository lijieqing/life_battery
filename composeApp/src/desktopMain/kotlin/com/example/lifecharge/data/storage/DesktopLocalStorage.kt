package com.example.lifecharge.data.storage

import com.example.lifecharge.data.model.BirthdayInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Desktop (Windows/Linux/macOS) 平台本地存储实现
 */
class DesktopLocalStorage : LocalStorage {
    
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    private val dataFile: File
        get() {
            // 获取用户数据目录
            val userHome = System.getProperty("user.home")
            val appDataDir = File(userHome, ".lifecharge")
            
            // 确保目录存在
            if (!appDataDir.exists()) {
                appDataDir.mkdirs()
            }
            
            return File(appDataDir, "birthday_data.json")
        }

    override suspend fun saveBirthdayList(list: List<BirthdayInfo>) = withContext(Dispatchers.IO) {
        val jsonString = json.encodeToString(list)
        dataFile.writeText(jsonString)
    }

    override suspend fun loadBirthdayList(): List<BirthdayInfo> = withContext(Dispatchers.IO) {
        if (!dataFile.exists()) {
            return@withContext emptyList()
        }
        try {
            val jsonString = dataFile.readText()
            json.decodeFromString<List<BirthdayInfo>>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun saveToFile(path: String, content: String) = withContext(Dispatchers.IO) {
        File(path).writeText(content)
    }

    override suspend fun readFromFile(path: String): String = withContext(Dispatchers.IO) {
        File(path).readText()
    }
}

