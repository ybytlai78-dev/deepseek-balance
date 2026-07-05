package com.deepseek.balance.worker

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.deepseek.balance.data.model.WIDGET_REFRESH_INTERVAL_MS
import com.deepseek.balance.data.model.WidgetRefreshInterval
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 小组件后台刷新任务调度器
 */
@Singleton
class BalanceWorkScheduler @Inject constructor(
  private val workManager: WorkManager,
) {
  /**
   * 根据设置调度或取消后台刷新
   * @param interval 刷新间隔
   */
  fun schedule(interval: WidgetRefreshInterval) {
    workManager.cancelUniqueWork(BalanceRefreshWorker.WORK_NAME)

    if (interval == WidgetRefreshInterval.OFF) return

    val intervalMs = WIDGET_REFRESH_INTERVAL_MS.getValue(interval)
    val request = PeriodicWorkRequestBuilder<BalanceRefreshWorker>(
      intervalMs,
      TimeUnit.MILLISECONDS,
    ).build()

    workManager.enqueueUniquePeriodicWork(
      BalanceRefreshWorker.WORK_NAME,
      ExistingPeriodicWorkPolicy.UPDATE,
      request,
    )
  }

  /**
   * 立即触发一次刷新
   */
  fun refreshNow() {
    val request = androidx.work.OneTimeWorkRequestBuilder<BalanceRefreshWorker>().build()
    workManager.enqueue(request)
  }
}
