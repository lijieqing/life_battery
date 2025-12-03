package com.example.lifecharge.data.repository

import com.example.lifecharge.data.model.BirthdayInfo
import com.example.lifecharge.data.model.BirthdayDataExport
import com.example.lifecharge.data.storage.LocalStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 生日信息数据仓库
 */
class BirthdayRepository(private val localStorage: LocalStorage) {
    
    private val _birthdayList = MutableStateFlow<List<BirthdayInfo>>(emptyList())
    val birthdayList: StateFlow<List<BirthdayInfo>> = _birthdayList.asStateFlow()

    /**
     * 加载数据
     */
    suspend fun loadData() {
        _birthdayList.value = localStorage.loadBirthdayList()
    }

    /**
     * 添加生日信息
     */
    suspend fun addBirthday(birthday: BirthdayInfo) {
        val newList = _birthdayList.value + birthday
        _birthdayList.value = newList
        localStorage.saveBirthdayList(newList)
    }

    /**
     * 更新生日信息
     */
    suspend fun updateBirthday(birthday: BirthdayInfo) {
        val newList = _birthdayList.value.map {
            if (it.id == birthday.id) birthday else it
        }
        _birthdayList.value = newList
        localStorage.saveBirthdayList(newList)
    }

    /**
     * 删除生日信息
     */
    suspend fun deleteBirthday(id: String) {
        val newList = _birthdayList.value.filter { it.id != id }
        _birthdayList.value = newList
        localStorage.saveBirthdayList(newList)
    }

    /**
     * 导出数据
     */
    suspend fun exportData(path: String) {
        val jsonString = localStorage.exportToJson(_birthdayList.value)
        localStorage.saveToFile(path, jsonString)
    }

    /**
     * 导入数据
     */
    suspend fun importData(path: String): BirthdayDataExport {
        val jsonString = localStorage.readFromFile(path)
        return localStorage.importFromJson(jsonString)
    }

    /**
     * 合并导入的数据
     */
    suspend fun mergeImportedData(importedList: List<BirthdayInfo>) {
        val currentMap = _birthdayList.value.associateBy { it.id }.toMutableMap()
        importedList.forEach { imported ->
            currentMap[imported.id] = imported
        }
        val newList = currentMap.values.toList()
        _birthdayList.value = newList
        localStorage.saveBirthdayList(newList)
    }

    /**
     * 根据ID查找生日信息
     */
    fun findById(id: String): BirthdayInfo? {
        return _birthdayList.value.find { it.id == id }
    }
}

