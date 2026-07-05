package com.deepseek.balance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepseek.balance.data.aggregator.UsageAggregator
import com.deepseek.balance.data.model.MODEL_LABELS
import com.deepseek.balance.data.model.TIME_RANGE_LABELS
import com.deepseek.balance.data.model.TimeRange
import com.deepseek.balance.data.model.UsageSummary
import com.deepseek.balance.ui.theme.TextSecondary

/**
 * 用量统计卡片
 * @param summary 聚合用量
 * @param selectedRange 当前时间范围
 * @param onRangeChange 时间范围切换回调
 */
@Composable
fun UsageStatsCard(
  summary: UsageSummary,
  selectedRange: TimeRange,
  onRangeChange: (TimeRange) -> Unit,
  modifier: Modifier = Modifier,
) {
  AppCard(modifier = modifier) {
    Text("用量统计", style = MaterialTheme.typography.titleMedium)

    TabRow(
      items = TimeRange.entries.toList(),
      selected = selectedRange,
      onSelect = onRangeChange,
      label = { TIME_RANGE_LABELS.getValue(it) },
      modifier = Modifier.padding(top = 12.dp),
    )

    if (summary.totalTokens <= 0) {
      Column(modifier = Modifier.padding(top = 16.dp)) {
        Text("暂无用量数据", style = MaterialTheme.typography.bodyMedium)
        Text(
          "DeepSeek 官方 API Key 暂不支持直接查询历史用量。请在设置区导入平台导出的 amount CSV 文件。",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TokenStatItem("输入 Token", summary.promptTokens, Modifier.weight(1f))
        TokenStatItem("输出 Token", summary.completionTokens, Modifier.weight(1f))
        TokenStatItem("总消耗", summary.totalTokens, Modifier.weight(1f))
      }

      Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MODEL_LABELS.forEach { (model, label) ->
          val usage = summary.byModel[model] ?: return@forEach
          val total = usage.promptTokens + usage.completionTokens
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
              "入 ${UsageAggregator.formatTokenCount(usage.promptTokens)} · " +
                "出 ${UsageAggregator.formatTokenCount(usage.completionTokens)} · " +
                UsageAggregator.formatTokenCount(total),
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TokenStatItem(
  label: String,
  value: Int,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    Text(
      UsageAggregator.formatTokenCount(value),
      style = MaterialTheme.typography.titleMedium,
    )
  }
}
