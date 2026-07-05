package com.deepseek.balance.worker

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.deepseek.balance.data.repository.BalanceRepository
import com.deepseek.balance.notification.LowBalanceNotifier
import com.deepseek.balance.widget.BalanceGlanceWidget
import com.deepseek.balance.widget.WidgetStateKeys
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * 后台刷新余额并更新小组件
 */
@HiltWorker
class BalanceRefreshWorker @AssistedInject constructor(
  @Assisted appContext: Context,
  @Assisted params: WorkerParameters,
  private val repository: BalanceRepository,
  private val notifier: LowBalanceNotifier,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    if (!repository.hasApiKey()) return Result.success()

    return try {
      val settings = repository.settingsFlow.first()
      val response = repository.fetchAndCacheBalance() ?: return Result.retry()

      val selected = repository.pickBalanceInfo(response.balanceInfos, settings.currency)
      val total = selected?.totalBalance?.toDoubleOrNull() ?: 0.0
      val isLow = total < settings.balanceThreshold

      if (
        settings.lowBalanceNotificationEnabled &&
        isLow &&
        selected != null
      ) {
        val lastNotify = repository.getLastLowBalanceNotifyMillis()
        val now = System.currentTimeMillis()
        if (now - lastNotify > NOTIFY_COOLDOWN_MS) {
          notifier.notifyLowBalance(selected, settings.balanceThreshold)
          repository.setLastLowBalanceNotifyMillis(now)
        }
      }

      updateWidgets()
      Result.success()
    } catch (_: Exception) {
      updateWidgets()
      Result.retry()
    }
  }

  private suspend fun updateWidgets() {
    val widgetState = repository.getWidgetState()
    val manager = GlanceAppWidgetManager(applicationContext)
    val glanceIds = manager.getGlanceIds(BalanceGlanceWidget::class.java)

    for (glanceId in glanceIds) {
      updateAppWidgetState(applicationContext, glanceId) { prefs ->
        prefs[WidgetStateKeys.DISPLAY_TEXT] = widgetState.displayText
        prefs[WidgetStateKeys.IS_LOW_BALANCE] = widgetState.isLowBalance
        prefs[WidgetStateKeys.IS_AVAILABLE] = widgetState.isAvailable
        prefs[WidgetStateKeys.HAS_ERROR] = widgetState.hasError
      }
      BalanceGlanceWidget().update(applicationContext, glanceId)
    }
  }

  companion object {
    const val WORK_NAME = "balance_refresh_work"
    private const val NOTIFY_COOLDOWN_MS = 6L * 60 * 60 * 1000
  }
}
