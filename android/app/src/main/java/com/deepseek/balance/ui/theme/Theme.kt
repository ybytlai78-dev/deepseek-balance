package com.deepseek.balance.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** 品牌主色：金色 */
val BrandGold = Color(0xFFC9A227)

/** 品牌金色（浅） */
val BrandGoldLight = Color(0xFFE8C547)

/** 品牌金色（深） */
val BrandGoldDark = Color(0xFF9A7B1A)

/** @deprecated 请使用 [BrandGold] */
@Deprecated("Use BrandGold", ReplaceWith("BrandGold"))
val DeepBlue = BrandGold

/** 语义色（深浅通用） */
val Danger = Color(0xFFEF4444)
val Warning = Color(0xFFF59E0B)
val Success = Color(0xFF10B981)

/** 正文深灰 */
val TextPrimary = Color(0xFF2D2D2D)

/** @deprecated 请使用 MaterialTheme.colorScheme.onSurfaceVariant */
val TextSecondary @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

/** 页面安全边距 */
object AppSpacing {
  val screenHorizontal = 20.dp
  val screenVertical = 16.dp
  val titleToSubtitle = 8.dp
  val subtitleToGuide = 28.dp
  val guideToExamples = 16.dp
  val exampleGap = 10.dp
  val inputBottom = 12.dp
}

/** 动画时长令牌（毫秒） */
object AnimationTokens {
  const val fast = 200
  const val normal = 300
  const val slow = 400
  const val countUp = 600
  const val shimmer = 1200
}

/** 卡片阴影深度 */
object ElevationTokens {
  val card = 2.dp
  val button = 1.dp
  val elevated = 4.dp
}

private val LightColorScheme = lightColorScheme(
  primary = BrandGold,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFFF3D2),
  onPrimaryContainer = BrandGoldDark,
  background = Color(0xFFFAF8F4),
  onBackground = TextPrimary,
  surface = Color(0xFFFFFCF7),
  onSurface = TextPrimary,
  surfaceVariant = Color(0xFFF3EFE5),
  onSurfaceVariant = Color(0xFF9A958C),
  outline = Color(0xFFE5E0D6),
  outlineVariant = Color(0xFFEEE9DF),
  error = Danger,
)

private val DarkColorScheme = darkColorScheme(
  primary = BrandGoldLight,
  onPrimary = Color(0xFF1A1408),
  primaryContainer = Color(0xFF3A2E10),
  onPrimaryContainer = BrandGoldLight,
  background = Color(0xFF0C0C0C),
  onBackground = Color(0xFFE5E0D6),
  surface = Color(0xFF16140F),
  onSurface = Color(0xFFE5E0D6),
  surfaceVariant = Color(0xFF201E18),
  onSurfaceVariant = Color(0xFF8C8A84),
  outline = Color(0xFF2E2C26),
  outlineVariant = Color(0xFF222018),
  error = Danger,
)

private val AppTypography = Typography(
  headlineLarge = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 30.sp,
    letterSpacing = (-0.5).sp,
  ),
  headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp),
  titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
  bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
  labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
)

private val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

/**
 * 输入框表面渐变（暖色微光）
 * @param darkTheme 是否深色模式
 */
@Composable
fun inputSurfaceBrush(darkTheme: Boolean = isSystemInDarkTheme()): Brush {
  return if (darkTheme) {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFF1C1A12),
        Color(0xFF16140F),
      ),
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFFFFF9EE),
        Color(0xFFFAF8F4),
      ),
    )
  }
}

/**
 * 空状态鲸鱼卡片底纹渐变
 * @param darkTheme 是否深色模式
 */
@Composable
fun whaleCardBrush(darkTheme: Boolean = isSystemInDarkTheme()): Brush {
  return if (darkTheme) {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFF1F1A0E),
        Color(0xFF16140F),
      ),
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFFFFF6E0),
        Color(0xFFFAF8F4),
      ),
    )
  }
}

/**
 * 页面背景渐变（暖米色基调）
 * @param darkTheme 是否深色模式
 */
@Composable
fun pageBackgroundBrush(darkTheme: Boolean = isSystemInDarkTheme()): Brush {
  return if (darkTheme) {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFF0C0C0C),
        Color(0xFF12100A),
      ),
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFFFAF8F4),
        Color(0xFFF5F0E5),
      ),
    )
  }
}

/**
 * DeepSeek 氪金版主题（金色品牌 · 支持深/浅色）
 * @param darkTheme 是否使用深色主题
 */
@Composable
fun DeepSeekTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val view = LocalView.current

  SideEffect {
    val window = (view.context as Activity).window
    window.statusBarColor = colorScheme.background.toArgb()
    window.navigationBarColor = colorScheme.background.toArgb()
    WindowCompat.getInsetsController(window, view).apply {
      isAppearanceLightStatusBars = !darkTheme
      isAppearanceLightNavigationBars = !darkTheme
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
