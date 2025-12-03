package com.example.lifecharge

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import com.example.lifecharge.data.repository.BirthdayRepository
import com.example.lifecharge.data.storage.DesktopLocalStorage
import com.example.lifecharge.ui.theme.LifeChargeTheme
import com.example.lifecharge.viewmodel.MainViewModel
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Windows/Desktop 应用主入口
 */
fun main() = application {
    // 初始化存储和仓库
    val localStorage = DesktopLocalStorage()
    val repository = BirthdayRepository(localStorage)
    
    // 直接创建 ViewModel（跨平台方式）
    val viewModel = MainViewModel(repository)

    val windowState = rememberWindowState(
        width = 1200.dp,
        height = 800.dp
    )

    Window(
        onCloseRequest = {
            viewModel.onCleared() // 清理资源
            exitApplication()
        },
        title = "生命电量",
        state = windowState
    ) {
        LifeChargeTheme {
            DesktopMainScreen(
                viewModel = viewModel,
                onExportClick = {
                    // 显示文件保存对话框
                    val fileDialog = FileDialog(null as Frame?, "导出生日信息", FileDialog.SAVE)
                    fileDialog.file = "birthday_export_${System.currentTimeMillis()}.json"
                    fileDialog.isVisible = true
                    
                    val directory = fileDialog.directory
                    val filename = fileDialog.file
                    
                    if (directory != null && filename != null) {
                        val filePath = File(directory, filename).absolutePath
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                viewModel.exportData(filePath)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                },
                onImportClick = {
                    // 显示文件打开对话框
                    val fileDialog = FileDialog(null as Frame?, "导入生日信息", FileDialog.LOAD)
                    fileDialog.file = "*.json"
                    fileDialog.isVisible = true
                    
                    val directory = fileDialog.directory
                    val filename = fileDialog.file
                    
                    if (directory != null && filename != null) {
                        val filePath = File(directory, filename).absolutePath
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                viewModel.importData(filePath)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }
            )
        }
    }
}
