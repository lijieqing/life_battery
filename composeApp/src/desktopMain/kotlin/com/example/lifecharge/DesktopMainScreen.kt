package com.example.lifecharge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lifecharge.data.model.BirthdayInfo
import com.example.lifecharge.ui.component.*
import com.example.lifecharge.viewmodel.DialogState
import com.example.lifecharge.viewmodel.MainViewModel
import com.example.lifecharge.viewmodel.UiState

/**
 * Windows 桌面版主屏幕 - 3列布局
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopMainScreen(
    viewModel: MainViewModel,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit
) {
    val birthdayList by viewModel.birthdayList.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val dialogState by viewModel.dialogState.collectAsState()
    val conflictState by viewModel.conflictState.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var showItemMenu by remember { mutableStateOf(false) }
    var selectedBirthday by remember { mutableStateOf<BirthdayInfo?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "生命电量",
                        style = MaterialTheme.typography.headlineMedium
                    ) 
                },
                actions = {
                    // 列表不为空时显示的操作按钮
                    if (birthdayList.isNotEmpty()) {
                        // 新增按钮
                        IconButton(onClick = { viewModel.showAddDialog() }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "新增",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // 菜单按钮
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "菜单",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("导出生日信息") },
                                    onClick = {
                                        showMenu = false
                                        onExportClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("导入生日信息") },
                                    onClick = {
                                        showMenu = false
                                        onImportClick()
                                    }
                                )
                                Divider()
                                DropdownMenuItem(
                                    text = { Text("退出") },
                                    onClick = {
                                        showMenu = false
                                        // 退出应用
                                        System.exit(0)
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // 空状态
                birthdayList.isEmpty() -> {
                    EmptyState(
                        onAddClick = { viewModel.showAddDialog() }
                    )
                }

                // 列表状态 - 3列网格布局
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3), // Windows 平台使用3列
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = birthdayList,
                            key = { it.id }
                        ) { birthday ->
                            BirthdayItem(
                                birthday = birthday,
                                currentDateTime = viewModel.getCurrentDateTime(),
                                onLongClick = {
                                    selectedBirthday = birthday
                                    showItemMenu = true
                                }
                            )
                        }
                    }
                }
            }

            // 加载状态
            if (uiState is UiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    // 新增/编辑对话框
    when (val state = dialogState) {
        is DialogState.Add -> {
            BirthdayDialog(
                onDismiss = { viewModel.dismissDialog() },
                onConfirm = { viewModel.addBirthday(it) },
                generateId = { viewModel.generateId() },
                getCurrentDateTime = { viewModel.getCurrentDateTime() }
            )
        }
        is DialogState.Edit -> {
            BirthdayDialog(
                birthday = state.birthday,
                onDismiss = { viewModel.dismissDialog() },
                onConfirm = { viewModel.updateBirthday(it) },
                generateId = { viewModel.generateId() },
                getCurrentDateTime = { viewModel.getCurrentDateTime() }
            )
        }
        else -> { }
    }

    // 长按菜单对话框
    if (showItemMenu && selectedBirthday != null) {
        ItemMenuDialog(
            onDismiss = { showItemMenu = false },
            onEdit = {
                viewModel.showEditDialog(selectedBirthday!!)
            },
            onDelete = {
                viewModel.deleteBirthday(selectedBirthday!!.id)
                selectedBirthday = null
            }
        )
    }

    // 冲突对话框
    conflictState?.let { conflict ->
        ConflictDialog(
            existing = conflict.existing,
            imported = conflict.imported,
            progress = conflict.progress,
            remaining = conflict.remaining,
            onUseExisting = { viewModel.resolveConflictWithExisting() },
            onUseImported = { viewModel.resolveConflictWithImported() }
        )
    }

    // 导入导出进度对话框
    when (uiState) {
        is UiState.Exporting -> {
            ProgressDialog(
                title = "导出中...",
                progress = (uiState as UiState.Exporting).progress
            )
        }
        is UiState.Importing -> {
            if (conflictState == null) {
                ProgressDialog(
                    title = "导入中...",
                    progress = (uiState as UiState.Importing).progress
                )
            }
        }
        else -> { }
    }
}

/**
 * 空状态组件
 */
@Composable
private fun EmptyState(
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "还没有生日信息",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddClick,
            modifier = Modifier.size(width = 200.dp, height = 56.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("新增生日信息", style = MaterialTheme.typography.titleMedium)
        }
    }
}

