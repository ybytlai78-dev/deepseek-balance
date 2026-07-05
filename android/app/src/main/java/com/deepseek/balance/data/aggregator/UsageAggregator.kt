package com.deepseek.balance.data.aggregator

import com.deepseek.balance.data.model.DailyTrendPoint
import com.deepseek.balance.data.model.DailyUsageRecord
import com.deepseek.balance.data.model.DeepSeekModel
import com.deepseek.balance.data.model.MODEL_LABELS
import com.deepseek.balance.data.model.ModelUsage
import com.deepseek.balance.data.model.TimeRange
import com.deepseek.balance.data.model.UsageSummary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 用量聚合与格式化工具
 */
object UsageAggregator {
  private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

  /**
   * 聚合指定时间范围内的用量
   * @param records 全部记录
   * @param range 时间范围
   */
  fun aggregateUsage(records: List<DailyUsageRecord>, range: TimeRange): UsageSummary {
    val (start, end) = getDateRange(range)
    val filtered = records.filter { it.date in start..end }

    val byModel = MODEL_LABELS.keys.associateWith { ModelUsage() }.toMutableMap()
    var promptTokens = 0
    var completionTokens = 0

    for (record in filtered) {
      for (model in MODEL_LABELS.keys) {
        val usage = record.models[model] ?: continue
        val current = byModel.getValue(model)
        byModel[model] = ModelUsage(
          promptTokens = current.promptTokens + usage.promptTokens,
          completionTokens = current.completionTokens + usage.completionTokens,
        )
        promptTokens += usage.promptTokens
        completionTokens += usage.completionTokens
      }
    }

    return UsageSummary(
      promptTokens = promptTokens,
      completionTokens = completionTokens,
      totalTokens = promptTokens + completionTokens,
      byModel = byModel,
      dailyTrend = buildDailyTrend(filtered, start, end),
    )
  }

  /**
   * 根据时间范围获取起止日期
   * @param range 时间范围
   */
  fun getDateRange(range: TimeRange): Pair<String, String> {
    val today = LocalDate.now()
    val end = today.format(dateFormatter)

    return when (range) {
      TimeRange.TODAY -> end to end
      TimeRange.YESTERDAY -> {
        val yesterday = today.minusDays(1).format(dateFormatter)
        yesterday to yesterday
      }
      TimeRange.DAYS_7 -> today.minusDays(6).format(dateFormatter) to end
      TimeRange.DAYS_30 -> today.minusDays(29).format(dateFormatter) to end
    }
  }

  /**
   * 格式化 Token 数量
   * @param value Token 数
   */
  fun formatTokenCount(value: Int): String {
    return when {
      value >= 1_000_000 -> "%.2fM".format(value / 1_000_000.0)
      value >= 10_000 -> "%.1fK".format(value / 1_000.0)
      else -> "%,d".format(value)
    }
  }

  /**
   * 格式化金额
   * @param value 金额字符串或数字
   * @param currency 货币代码
   */
  fun formatCurrency(value: String, currency: String): String {
    val num = value.toDoubleOrNull() ?: return "--"
    return formatCurrency(num, currency)
  }

  /**
   * 格式化金额
   * @param value 金额
   * @param currency 货币代码
   */
  fun formatCurrency(value: Double, currency: String): String {
    if (!value.isFinite()) return "--"
    val symbol = when (currency) {
      "CNY" -> "¥"
      "USD" -> "$"
      else -> ""
    }
    return "$symbol%.2f".format(value)
  }

  private fun buildDailyTrend(
    records: List<DailyUsageRecord>,
    start: String,
    end: String,
  ): List<DailyTrendPoint> {
    val map = records.associate { record ->
      record.date to record.models.values.sumOf { it.promptTokens + it.completionTokens }
    }

    val result = mutableListOf<DailyTrendPoint>()
    var cursor = LocalDate.parse(start)
    val endDate = LocalDate.parse(end)

    while (!cursor.isAfter(endDate)) {
      val key = cursor.format(dateFormatter)
      result.add(
        DailyTrendPoint(
          date = key,
          label = "${cursor.monthValue}/${cursor.dayOfMonth}",
          tokens = map[key] ?: 0,
        ),
      )
      cursor = cursor.plusDays(1)
    }

    return result
  }
}
