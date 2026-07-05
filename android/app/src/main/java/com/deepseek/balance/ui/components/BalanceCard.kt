package com.deepseek.balance.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deepseek.balance.data.aggregator.UsageAggregator
import com.deepseek.balance.data.model.BalanceInfo
import com.deepseek.balance.ui.theme.AnimationTokens
import com.deepseek.balance.ui.theme.BrandGold
import com.deepseek.balance.ui.theme.BrandGoldLight
import com.deepseek.balance.ui.theme.Danger
import com.deepseek.balance.ui.theme.ElevationTokens
import com.deepseek.balance.ui.theme.Success
import com.deepseek.balance.ui.theme.TextSecondary
import com.deepseek.balance.ui.theme.Warning

/**
 * 余额展示卡片 — 闪烁骨架屏、计数动画、低余额脉冲
 */
@Composable
fun BalanceCard(
  balance: BalanceInfo?,
  isAvailable: Boolean,
  threshold: Double,
  loading: Boolean,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "balanceCard")

  AppCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("账户余额", style = MaterialTheme.typography.titleMedium)
      when {
        loading && balance == null -> StatusBadge("加载中", TextSecondary)
        balance != null -> StatusBadge(
          text = if (isAvailable) "可用" else "不可用",
          color = if (isAvailable) Success else Warning,
        )
      }
    }

    when {
      loading && balance == null -> {
        ShimmerSkeleton(infiniteTransition)
      }
      balance == null -> {
        Text(
          "请在下方设置中输入 API Key 后查询余额",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
      else -> {
        val total = balance.totalBalance.toDoubleOrNull() ?: 0.0
        val granted = balance.grantedBalance.toDoubleOrNull() ?: 0.0
        val toppedUp = balance.toppedUpBalance.toDoubleOrNull() ?: 0.0
        val isLow = total < threshold

        // 余额计数动画
        val animatedTotal by animateFloatAsState(
          targetValue = total.toFloat(),
          animationSpec = tween(AnimationTokens.countUp),
          label = "balanceCountUp",
        )

        // 低余额脉冲动画
        val pulseAlpha by infiniteTransition.animateFloat(
          initialValue = 1f,
          targetValue = if (isLow) 0.55f else 1f,
          animationSpec = infiniteRepeatable(tween(1000)),
          label = "pulseDanger",
        )

        Column(modifier = Modifier.padding(top = 12.dp)) {
          Text("总余额", style = MaterialTheme.typography.labelMedium)
          Text(
            text = UsageAggregator.formatCurrency(
              "%.2f".format(animatedTotal), balance.currency,
            ),
            style = MaterialTheme.typography.headlineMedium,
            color = if (isLow) Danger.copy(alpha = pulseAlpha) else BrandGold,
          )
          if (isLow) {
            Text(
              "余额低于 ¥${"%.0f".format(threshold)}，请及时充值",
              color = Danger.copy(alpha = pulseAlpha),
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(top = 4.dp),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            BalanceItem(
              label = "充值余额",
              value = UsageAggregator.formatCurrency(balance.toppedUpBalance, balance.currency),
              highlight = isLow,
              modifier = Modifier.weight(1f),
            )
            BalanceItem(
              label = "赠送余额",
              value = UsageAggregator.formatCurrency(balance.grantedBalance, balance.currency),
              modifier = Modifier.weight(1f),
            )
          }

          if (total > 0) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .weight((toppedUp / total).toFloat().coerceAtLeast(0.01f))
                    .height(6.dp)
                    .shadow(3.dp, RoundedCornerShape(3.dp))
                    .background(
                      Brush.horizontalGradient(
                        listOf(BrandGold, BrandGoldLight),
                      ),
                    ),
                )
                Box(
                  modifier = Modifier
                    .weight((granted / total).toFloat().coerceAtLeast(0.01f))
                    .height(6.dp)
                    .shadow(3.dp, RoundedCornerShape(3.dp))
                    .background(Success),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BalanceItem(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  highlight: Boolean = false,
) {
  Column(modifier = modifier) {
    Text(label, style = MaterialTheme.typography.labelMedium)
    Text(
      value,
      style = MaterialTheme.typography.titleMedium,
      color = if (highlight) Danger else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun StatusBadge(text: String, color: Color) {
  Surface(
    color = color.copy(alpha = 0.15f),
    shape = RoundedCornerShape(12.dp),
  ) {
    Text(
      text = text,
      color = color,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

/**
 * 骨架屏闪烁加载态 — 近似卡片布局
 */
@Composable
private fun ShimmerSkeleton(
  infiniteTransition: androidx.compose.animation.core.InfiniteTransition,
) {
  val shimmerOffset by infiniteTransition.animateFloat(
    initialValue = -1f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(
      tween(AnimationTokens.shimmer),
    ),
    label = "shimmerOffset",
  )

  val shimmerBrush = Brush.horizontalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.surfaceVariant,
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      MaterialTheme.colorScheme.surfaceVariant,
    ),
    startX = shimmerOffset * 300f,
    endX = (shimmerOffset + 1f) * 300f,
  )

  Column(modifier = Modifier.padding(top = 12.dp)) {
    // 大余额行
    Box(
      modifier = Modifier
        .fillMaxWidth(0.55f)
        .height(32.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(shimmerBrush),
    )
    // 子标签行
    Box(
      modifier = Modifier
        .fillMaxWidth(0.35f)
        .height(10.dp)
        .padding(top = 10.dp)
        .clip(RoundedCornerShape(5.dp))
        .background(shimmerBrush),
    )
    // 双列
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(shimmerBrush),
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(shimmerBrush),
      )
    }
    // 进度条
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 14.dp)
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp))
        .background(shimmerBrush),
    )
  }
}

/**
 * 通用卡片容器 — 微量阴影 + 顶部金色渐变装饰线
 */
@Composable
fun AppCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val cardShape = RoundedCornerShape(16.dp)
  val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .drawBehind {
        // 顶部金色渐变装饰线
        val accentWidth = size.width * 0.6f
        val accentLeft = (size.width - accentWidth) / 2f
        drawRect(
          brush = Brush.horizontalGradient(
            colors = listOf(
              Color.Transparent,
              BrandGoldLight.copy(alpha = 0.30f),
              Color.Transparent,
            ),
            startX = accentLeft,
            endX = accentLeft + accentWidth,
          ),
          topLeft = Offset(accentLeft, 0f),
          size = Size(accentWidth, 1.5f),
        )
      },
    shadowElevation = ElevationTokens.card,
    shape = cardShape,
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .border(1.dp, borderColor, cardShape)
        .padding(16.dp),
    ) {
      content()
    }
  }
}
