package com.deepseek.balance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.deepseek.balance.data.local.SettingsStorage
import com.deepseek.balance.worker.BalanceWorkScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 开机后恢复小组件后台刷新任务
 */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

  @Inject
  lateinit var settingsStorage: SettingsStorage

  @Inject
  lateinit var workScheduler: BalanceWorkScheduler

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val settings = settingsStorage.settingsFlow.first()
        workScheduler.schedule(settings.widgetRefreshInterval)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
