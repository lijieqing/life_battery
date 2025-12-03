package com.example.lifecharge.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.lifecharge.data.model.BirthdayInfo
import kotlinx.datetime.*

/**
 * 新增/编辑生日信息对话框
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayDialog(
    birthday: BirthdayInfo? = null,
    onDismiss: () -> Unit,
    onConfirm: (BirthdayInfo) -> Unit,
    generateId: () -> String,
    getCurrentDateTime: () -> LocalDateTime
) {
    var name by remember { mutableStateOf(birthday?.name ?: "") }
    var estimatedLife by remember { mutableStateOf(birthday?.estimatedLifeYears?.toString() ?: "80") }
    var selectedDate by remember { 
        mutableStateOf(birthday?.birthDateTime?.date ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date) 
    }
    var selectedHour by remember { mutableStateOf(birthday?.birthDateTime?.hour ?: 0) }
    var selectedMinute by remember { mutableStateOf(birthday?.birthDateTime?.minute ?: 0) }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var lifeError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 标题
                Text(
                    text = if (birthday == null) "新增生日信息" else "编辑生日信息",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                // 名称输入框
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        nameError = it.isBlank()
                    },
                    label = { Text("姓名") },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("姓名不能为空") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                // 日期选择
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("选择日期: ${selectedDate}")
                }

                // 时间选择
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 小时
                    OutlinedTextField(
                        value = selectedHour.toString(),
                        onValueChange = { 
                            it.toIntOrNull()?.let { hour ->
                                if (hour in 0..23) selectedHour = hour
                            }
                        },
                        label = { Text("小时") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    // 分钟
                    OutlinedTextField(
                        value = selectedMinute.toString(),
                        onValueChange = { 
                            it.toIntOrNull()?.let { minute ->
                                if (minute in 0..59) selectedMinute = minute
                            }
                        },
                        label = { Text("分钟") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                }

                // 预估寿命输入框
                OutlinedTextField(
                    value = estimatedLife,
                    onValueChange = { 
                        estimatedLife = it
                        lifeError = it.toIntOrNull()?.let { age -> age <= 0 || age > 150 } ?: true
                    },
                    label = { Text("预估寿命（年）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = lifeError,
                    supportingText = if (lifeError) {
                        { Text("请输入1-150之间的数字") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 按钮行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 取消按钮
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("取消")
                    }

                    // 确认按钮
                    Button(
                        onClick = {
                            // 验证输入
                            if (name.isBlank()) {
                                nameError = true
                                return@Button
                            }
                            
                            val lifeYears = estimatedLife.toIntOrNull()
                            if (lifeYears == null || lifeYears <= 0 || lifeYears > 150) {
                                lifeError = true
                                return@Button
                            }

                            // 创建或更新生日信息
                            val birthDateTime = LocalDateTime(
                                selectedDate.year,
                                selectedDate.month,
                                selectedDate.dayOfMonth,
                                selectedHour,
                                selectedMinute
                            )

                            val birthdayInfo = BirthdayInfo(
                                id = birthday?.id ?: generateId(),
                                name = name,
                                birthDateTime = birthDateTime,
                                estimatedLifeYears = lifeYears,
                                createdAt = birthday?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )

                            onConfirm(birthdayInfo)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("确认")
                    }
                }
            }
        }
    }

    // 日期选择器对话框
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消")
                }
            }
        ) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDate.toEpochDays() * 86400000L
            )
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
            
            LaunchedEffect(datePickerState.selectedDateMillis) {
                datePickerState.selectedDateMillis?.let { millis ->
                    val instant = Instant.fromEpochMilliseconds(millis)
                    selectedDate = instant.toLocalDateTime(TimeZone.UTC).date
                }
            }
        }
    }
}

