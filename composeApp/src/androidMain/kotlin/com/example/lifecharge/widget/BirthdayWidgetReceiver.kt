package com.example.lifecharge.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.lifecharge.R
import com.example.lifecharge.data.model.BirthdayInfo
import com.example.lifecharge.data.repository.BirthdayRepository
import com.example.lifecharge.data.storage.AndroidLocalStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Android Widget 接收器
 */
class BirthdayWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // 为每个 Widget 实例更新
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // 加载数据
                    val localStorage = AndroidLocalStorage(context)
                    val repository = BirthdayRepository(localStorage)
                    repository.loadData()
                    
                    val birthdayList = repository.birthdayList.value
                    
                    // 获取第一个生日信息（可以后续改进为可配置）
                    val birthday = birthdayList.firstOrNull()
                    
                    // 创建 RemoteViews
                    val views = RemoteViews(context.packageName, R.layout.widget_birthday)
                    
                    if (birthday != null) {
                        val currentDateTime = Clock.System.now()
                            .toLocalDateTime(TimeZone.currentSystemDefault())
                        
                        val batteryPercentage = birthday.calculateRemainingBatteryPercentage(currentDateTime)
                        val daysLived = birthday.calculateDaysLived(currentDateTime)
                        
                        views.setTextViewText(R.id.widget_name, birthday.name)
                        views.setTextViewText(
                            R.id.widget_battery, 
                            String.format("%.1f%%", batteryPercentage)
                        )
                        views.setTextViewText(R.id.widget_days, "已存在 $daysLived 天")
                    } else {
                        views.setTextViewText(R.id.widget_name, "暂无数据")
                        views.setTextViewText(R.id.widget_battery, "0.0%")
                        views.setTextViewText(R.id.widget_days, "请在应用中添加")
                    }
                    
                    // 更新 Widget
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}

