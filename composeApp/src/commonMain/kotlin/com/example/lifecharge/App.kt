package com.example.lifecharge

import androidx.compose.runtime.Composable
import com.example.lifecharge.ui.screen.MainScreen
import com.example.lifecharge.ui.theme.LifeChargeTheme
import com.example.lifecharge.viewmodel.MainViewModel

/**
 * 应用入口
 */
@Composable
fun App(
    viewModel: MainViewModel,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit
) {
    LifeChargeTheme {
        MainScreen(
            viewModel = viewModel,
            onExportClick = onExportClick,
            onImportClick = onImportClick
        )
    }
}

