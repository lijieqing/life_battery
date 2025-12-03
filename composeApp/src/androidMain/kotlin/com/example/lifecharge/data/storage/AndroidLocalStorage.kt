package com.example.lifecharge.data.storage

import android.content.Context
import com.example.lifecharge.data.model.BirthdayInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Android 平台本地存储实现
 */
class AndroidLocalStorage(private val context: Context) : LocalStorage {
    
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    private val dataFile: File
        get() = File(context.filesDir, "birthday_data.json")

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

