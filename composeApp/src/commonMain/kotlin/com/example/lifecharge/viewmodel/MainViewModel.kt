package com.example.lifecharge.viewmodel

import com.example.lifecharge.data.model.BirthdayInfo
import com.example.lifecharge.data.repository.BirthdayRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 跨平台 ViewModel 基类
 */
open class BaseViewModel {
    protected val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    open fun onCleared() {
        viewModelScope.cancel()
    }
}

/**
 * 主视图模型 - 跨平台实现
 */
class MainViewModel(private val repository: BirthdayRepository) : BaseViewModel() {

    val birthdayList: StateFlow<List<BirthdayInfo>> = repository.birthdayList

    // UI 状态
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // 对话框状态
    private val _dialogState = MutableStateFlow<DialogState>(DialogState.None)
    val dialogState: StateFlow<DialogState> = _dialogState.asStateFlow()

    // 导入冲突状态
    private val _conflictState = MutableStateFlow<ConflictState?>(null)
    val conflictState: StateFlow<ConflictState?> = _conflictState.asStateFlow()

    init {
        loadData()
    }

    /**
     * 加载数据
     */
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                repository.loadData()
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "加载失败")
            }
        }
    }

    /**
     * 显示添加对话框
     */
    fun showAddDialog() {
        _dialogState.value = DialogState.Add
    }

    /**
     * 显示编辑对话框
     */
    fun showEditDialog(birthday: BirthdayInfo) {
        _dialogState.value = DialogState.Edit(birthday)
    }

    /**
     * 关闭对话框
     */
    fun dismissDialog() {
        _dialogState.value = DialogState.None
    }

    /**
     * 添加生日信息
     */
    fun addBirthday(birthday: BirthdayInfo) {
        viewModelScope.launch {
            try {
                repository.addBirthday(birthday)
                dismissDialog()
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "添加失败")
            }
        }
    }

    /**
     * 更新生日信息
     */
    fun updateBirthday(birthday: BirthdayInfo) {
        viewModelScope.launch {
            try {
                repository.updateBirthday(birthday)
                dismissDialog()
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "更新失败")
            }
        }
    }

    /**
     * 删除生日信息
     */
    fun deleteBirthday(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteBirthday(id)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "删除失败")
            }
        }
    }

    /**
     * 导出数据
     */
    fun exportData(path: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Exporting(0f)
            try {
                repository.exportData(path)
                _uiState.value = UiState.Exporting(1f)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "导出失败")
            }
        }
    }

    /**
     * 导入数据
     */
    fun importData(path: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Importing(0f)
            try {
                val importedData = repository.importData(path)
                val conflicts = findConflicts(importedData.data)
                
                if (conflicts.isEmpty()) {
                    // 没有冲突，直接合并
                    repository.mergeImportedData(importedData.data)
                    _uiState.value = UiState.Importing(1f)
                    _uiState.value = UiState.Success
                } else {
                    // 有冲突，需要用户处理
                    handleConflicts(conflicts, importedData.data)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "导入失败")
            }
        }
    }

    /**
     * 查找冲突的数据
     */
    private fun findConflicts(importedList: List<BirthdayInfo>): List<ConflictPair> {
        val currentMap = repository.birthdayList.value.associateBy { it.id }
        val conflicts = mutableListOf<ConflictPair>()
        
        importedList.forEach { imported ->
            val existing = currentMap[imported.id]
            if (existing != null && existing != imported) {
                conflicts.add(ConflictPair(existing, imported))
            }
        }
        
        return conflicts
    }

    /**
     * 处理冲突
     */
    private fun handleConflicts(conflicts: List<ConflictPair>, importedList: List<BirthdayInfo>) {
        if (conflicts.isEmpty()) {
            viewModelScope.launch {
                repository.mergeImportedData(importedList)
                _uiState.value = UiState.Success
                _conflictState.value = null
            }
            return
        }

        val current = conflicts.first()
        val remaining = conflicts.drop(1)
        val progress = (conflicts.size - remaining.size).toFloat() / (conflicts.size + 1)

        _conflictState.value = ConflictState(
            existing = current.existing,
            imported = current.imported,
            progress = progress,
            remaining = remaining.size
        )
    }

    /**
     * 解决冲突 - 使用现有数据
     */
    fun resolveConflictWithExisting() {
        val state = _conflictState.value ?: return
        val importedList = buildImportListWithResolution(keepExisting = true)
        
        viewModelScope.launch {
            if (state.remaining == 0) {
                repository.mergeImportedData(importedList)
                _uiState.value = UiState.Success
                _conflictState.value = null
            } else {
                // 继续处理下一个冲突
                val conflicts = findConflicts(importedList)
                handleConflicts(conflicts, importedList)
            }
        }
    }

    /**
     * 解决冲突 - 使用导入数据
     */
    fun resolveConflictWithImported() {
        val state = _conflictState.value ?: return
        val importedList = buildImportListWithResolution(keepExisting = false)
        
        viewModelScope.launch {
            if (state.remaining == 0) {
                repository.mergeImportedData(importedList)
                _uiState.value = UiState.Success
                _conflictState.value = null
            } else {
                // 继续处理下一个冲突
                val conflicts = findConflicts(importedList)
                handleConflicts(conflicts, importedList)
            }
        }
    }

    private fun buildImportListWithResolution(keepExisting: Boolean): List<BirthdayInfo> {
        // 这里简化处理，实际应该维护一个待处理的导入列表
        return repository.birthdayList.value
    }

    /**
     * 获取当前时间
     */
    fun getCurrentDateTime() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

    /**
     * 生成唯一ID
     */
    fun generateId(): String {
        // 跨平台 UUID 生成
        return buildString {
            repeat(32) {
                append("0123456789abcdef".random())
            }
        }.let {
            "${it.substring(0, 8)}-${it.substring(8, 12)}-${it.substring(12, 16)}-${it.substring(16, 20)}-${it.substring(20)}"
        }
    }
}

/**
 * UI 状态
 */
sealed class UiState {
    data object Idle : UiState()
    data object Loading : UiState()
    data object Success : UiState()
    data class Error(val message: String) : UiState()
    data class Exporting(val progress: Float) : UiState()
    data class Importing(val progress: Float) : UiState()
}

/**
 * 对话框状态
 */
sealed class DialogState {
    data object None : DialogState()
    data object Add : DialogState()
    data class Edit(val birthday: BirthdayInfo) : DialogState()
}

/**
 * 冲突状态
 */
data class ConflictState(
    val existing: BirthdayInfo,
    val imported: BirthdayInfo,
    val progress: Float,
    val remaining: Int
)

/**
 * 冲突对
 */
data class ConflictPair(
    val existing: BirthdayInfo,
    val imported: BirthdayInfo
)
