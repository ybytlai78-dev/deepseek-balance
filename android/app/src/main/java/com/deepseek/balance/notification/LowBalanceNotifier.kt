package com.deepseek.balance.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.deepseek.balance.MainActivity
import com.deepseek.balance.R
import com.deepseek.balance.data.model.BalanceInfo
import com.deepseek.balance.data.aggregator.UsageAggregator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 低余额系统通知助手
 */
@Singleton
class LowBalanceNotifier @Inject constructor(
  @ApplicationContext private val context: Context,
) {
  private val notificationManager = NotificationManagerCompat.from(context)

  init {
    createChannel()
  }

  /**
   * 发送低余额通知
   * @param balance 当前余额信息
   * @param threshold 预警阈值
   */
  fun notifyLowBalance(balance: BalanceInfo, threshold: Double) {
    if (!notificationManager.areNotificationsEnabled()) return

    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val formatted = UsageAggregator.formatCurrency(balance.totalBalance, balance.currency)
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle(context.getString(R.string.notification_low_balance_title))
      .setContentText("当前余额 $formatted，低于 ¥${"%.0f".format(threshold)}，请及时充值")
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    notificationManager.notify(NOTIFICATION_ID, notification)
  }

  private fun createChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
      CHANNEL_ID,
      context.getString(R.string.notification_channel_name),
      NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
      description = context.getString(R.string.notification_channel_desc)
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager?.createNotificationChannel(channel)
  }

  companion object {
    private const val CHANNEL_ID = "low_balance"
    private const val NOTIFICATION_ID = 1001
  }
}
