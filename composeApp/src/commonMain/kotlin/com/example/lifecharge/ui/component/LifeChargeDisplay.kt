package com.example.lifecharge.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 生命电量显示组件 - 核心UI组件，卡通风格
 */
@Composable
fun LifeChargeDisplay(
    percentage: Float,
    modifier: Modifier = Modifier
) {
    // 动画效果
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "percentage"
    )

    // 根据电量显示不同颜色
    val batteryColor = when {
        percentage >= 70f -> Color(0xFF4CAF50) // 绿色
        percentage >= 30f -> Color(0xFFFFC107) // 黄色
        else -> Color(0xFFFF5252) // 红色
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(180.dp)
        ) {
            // 背景圆环
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 24f
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
            }

            // 电量圆环
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 24f
                val sweepAngle = 360f * (animatedPercentage / 100f)
                
                // 渐变效果
                val gradient = Brush.sweepGradient(
                    colors = listOf(
                        batteryColor,
                        batteryColor.copy(alpha = 0.7f),
                        batteryColor
                    )
                )

                drawArc(
                    brush = gradient,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
            }

            // 中心文字
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format("%.1f%%", animatedPercentage),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = batteryColor
                )
                Text(
                    text = "剩余电量",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * 信息卡片组件
 */
@Composable
fun InfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

