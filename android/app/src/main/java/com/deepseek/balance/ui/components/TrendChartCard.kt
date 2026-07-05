package com.deepseek.balance.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.deepseek.balance.data.model.DailyTrendPoint
import com.deepseek.balance.data.model.TIME_RANGE_LABELS
import com.deepseek.balance.data.model.TimeRange
import com.deepseek.balance.ui.theme.BrandGold
import com.deepseek.balance.ui.theme.TextSecondary

/**
 * Token 消耗趋势图（Canvas 折线图）
 * @param dailyTrend 每日趋势数据
 * @param selectedRange 当前时间范围
 */
@Composable
fun TrendChartCard(
  dailyTrend: List<DailyTrendPoint>,
  selectedRange: TimeRange,
  modifier: Modifier = Modifier,
) {
  AppCard(modifier = modifier) {
    Text("消耗趋势", style = MaterialTheme.typography.titleMedium)
    Text(
      TIME_RANGE_LABELS.getValue(selectedRange),
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
      modifier = Modifier.padding(top = 4.dp),
    )

    if (dailyTrend.isEmpty() || dailyTrend.all { it.tokens == 0 }) {
      Text(
        "暂无趋势数据，请先导入用量 CSV",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 16.dp),
      )
    } else {
      val maxTokens = dailyTrend.maxOf { it.tokens }.coerceAtLeast(1).toFloat()

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .padding(top = 12.dp),
      ) {
        val width = size.width
        val height = size.height
        val stepX = if (dailyTrend.size <= 1) 0f else width / (dailyTrend.size - 1)

        val path = Path()
        dailyTrend.forEachIndexed { index, point ->
          val x = stepX * index
          val y = height - (point.tokens / maxTokens) * height
          if (index == 0) {
            path.moveTo(x, y)
          } else {
            path.lineTo(x, y)
          }
        }

        drawPath(
          path = path,
          color = BrandGold,
          style = Stroke(width = 4f, cap = StrokeCap.Round),
        )

        dailyTrend.forEachIndexed { index, point ->
          val x = stepX * index
          val y = height - (point.tokens / maxTokens) * height
          drawCircle(
            color = BrandGold,
            radius = 5f,
            center = Offset(x, y),
          )
        }
      }
    }
  }
}
