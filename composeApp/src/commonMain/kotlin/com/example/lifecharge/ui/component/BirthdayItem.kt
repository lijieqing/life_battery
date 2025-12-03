package com.example.lifecharge.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lifecharge.data.model.BirthdayInfo
import kotlinx.datetime.LocalDateTime

/**
 * 生日信息列表项组件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BirthdayItem(
    birthday: BirthdayInfo,
    currentDateTime: LocalDateTime,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysLived = birthday.calculateDaysLived(currentDateTime)
    val monthsLived = birthday.calculateMonthsLived(currentDateTime)
    val yearsLived = birthday.calculateYearsLived(currentDateTime)
    val batteryPercentage = birthday.calculateRemainingBatteryPercentage(currentDateTime)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp) // 增加高度以适配卡通风格
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = { },
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // 名字标题
            Text(
                text = birthday.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：时间信息
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoCard(
                        label = "已存在",
                        value = "$daysLived 天"
                    )
                    InfoCard(
                        label = "约",
                        value = "$monthsLived 个月"
                    )
                    InfoCard(
                        label = "约",
                        value = "$yearsLived 年"
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 右侧：电量显示
                LifeChargeDisplay(
                    percentage = batteryPercentage,
                    modifier = Modifier.size(140.dp)
                )
            }
        }
    }
}

