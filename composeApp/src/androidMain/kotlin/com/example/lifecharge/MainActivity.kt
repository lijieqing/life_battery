package com.example.lifecharge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.example.lifecharge.data.repository.BirthdayRepository
import com.example.lifecharge.data.storage.AndroidLocalStorage
import com.example.lifecharge.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    private lateinit var viewModel: MainViewModel
    
    // 文件选择器 - 导出
    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { 
            contentResolver.openOutputStream(it)?.use { outputStream ->
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val localStorage = AndroidLocalStorage(this@MainActivity)
                        val jsonString = localStorage.exportToJson(viewModel.birthdayList.value)
                        outputStream.write(jsonString.toByteArray())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
    
    // 文件选择器 - 导入
    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            contentResolver.openInputStream(it)?.use { inputStream ->
                val jsonString = inputStream.bufferedReader().use { reader -> reader.readText() }
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        // 创建临时文件
                        val tempFile = createTempFile("import", ".json")
                        tempFile.writeText(jsonString)
                        viewModel.importData(tempFile.absolutePath)
                        tempFile.delete()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化存储和仓库
        val localStorage = AndroidLocalStorage(this)
        val repository = BirthdayRepository(localStorage)
        
        // 直接创建 ViewModel（跨平台方式）
        viewModel = MainViewModel(repository)

        setContent {
            App(
                viewModel = viewModel,
                onExportClick = {
                    exportLauncher.launch("birthday_export_${System.currentTimeMillis()}.json")
                },
                onImportClick = {
                    importLauncher.launch("application/json")
                }
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 清理 ViewModel 资源
        if (::viewModel.isInitialized) {
            viewModel.onCleared()
        }
    }
}
