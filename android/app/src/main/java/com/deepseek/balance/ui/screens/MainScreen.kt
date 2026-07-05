package com.deepseek.balance.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/** 底部导航目的地 */
private sealed class MainDestination(
  val route: String,
  val label: String,
) {
  data object Chat : MainDestination("chat", "聊天")
  data object Settings : MainDestination("settings", "设置")
}

/**
 * 主界面：紧凑底部导航「聊天 | 设置」
 */
@Composable
fun MainScreen() {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination

  Scaffold(
    bottomBar = {
      Column {
        HorizontalDivider(
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
          thickness = 0.5.dp,
        )
        Surface(
          modifier = Modifier.fillMaxWidth().height(56.dp),
          color = MaterialTheme.colorScheme.background,
          tonalElevation = 0.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(MainDestination.Chat, MainDestination.Settings).forEach { dest ->
              val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val interactionSource = remember(dest.route) { MutableInteractionSource() }
              val isPressed by interactionSource.collectIsPressedAsState()
              val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.94f else 1f,
                animationSpec = tween(120),
                label = "navScale",
              )

              val iconColor = if (selected) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              }
              val textColor = iconColor
              val textWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal

              Surface(
                onClick = {
                  navController.navigate(dest.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                interactionSource = interactionSource,
                color = if (selected) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                } else {
                  MaterialTheme.colorScheme.background
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.scale(scale),
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                ) {
                  Icon(
                    when (dest) {
                      MainDestination.Chat -> Icons.AutoMirrored.Filled.Chat
                      MainDestination.Settings -> Icons.Default.Settings
                    },
                    contentDescription = dest.label,
                    modifier = Modifier.size(22.dp),
                    tint = iconColor,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    dest.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontSize = 11.sp,
                      fontWeight = textWeight,
                    ),
                    color = textColor,
                  )
                }
              }
            }
          }
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    NavHost(
      navController = navController,
      startDestination = MainDestination.Chat.route,
      modifier = Modifier.padding(padding),
    ) {
      composable(MainDestination.Chat.route) {
        ChatScreen()
      }
      composable(MainDestination.Settings.route) {
        SettingsScreen()
      }
    }
  }
}
