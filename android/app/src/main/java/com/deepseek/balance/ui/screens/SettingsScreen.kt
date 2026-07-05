package com.deepseek.balance.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepseek.balance.BuildConfig
import com.deepseek.balance.ui.components.BalanceCard
import com.deepseek.balance.ui.components.SettingsPanel
import com.deepseek.balance.ui.components.UpdateDialogContent
import com.deepseek.balance.ui.theme.AppSpacing
import com.deepseek.balance.ui.theme.TextSecondary
import com.deepseek.balance.ui.theme.pageBackgroundBrush
import com.deepseek.balance.update.GitHubRelease
import com.deepseek.balance.update.UpdateManager
import com.deepseek.balance.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

/**
 * 设置页：余额监控 + API Key + 外观
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  viewModel: DashboardViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { /* 用户拒绝时静默处理 */ }

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  Scaffold(
    topBar = {
      Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        color = Color.Transparent,
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            "设置",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.weight(1f))
          IconButton(
            onClick = viewModel::refresh,
            enabled = !uiState.loading && uiState.hasApiKey,
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              Icons.Default.Refresh,
              contentDescription = "刷新余额",
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f),
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(pageBackgroundBrush(isSystemInDarkTheme()))
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.screenVertical),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AnimatedVisibility(
        visible = uiState.error != null,
        enter = slideInVertically(),
      ) {
        uiState.error?.let { error ->
          Surface(
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
            shape = MaterialTheme.shapes.medium,
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      BalanceCard(
        balance = uiState.selectedBalance,
        isAvailable = uiState.balance?.isAvailable ?: false,
        threshold = uiState.settings.balanceThreshold,
        loading = uiState.loading,
      )

      SettingsPanel(
        hasApiKey = uiState.hasApiKey,
        apiKeyMasked = uiState.apiKeyMasked,
        settings = uiState.settings,
        loading = uiState.loading,
        lastUpdated = uiState.lastUpdated,
        onSaveApiKey = viewModel::saveApiKey,
        onClearKey = viewModel::clearApiKey,
        onSettingsChange = viewModel::updateSettings,
        onRefresh = viewModel::refresh,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp)
          .alpha(0.55f),
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          "数据仅存于本机 · api.deepseek.com",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
      }

      // ── 版本 & 检查更新 ──
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      var updateRelease by remember { mutableStateOf<GitHubRelease?>(null) }
      var checkingUpdate by remember { mutableStateOf(false) }
      var downloading by remember { mutableStateOf(false) }
      var updateError by remember { mutableStateOf<String?>(null) }
      val updateManager = remember { UpdateManager(context) }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        "当前版本 v${BuildConfig.VERSION_NAME}",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier.fillMaxWidth(),
      )
      Button(
        onClick = {
          checkingUpdate = true
          updateError = null
          scope.launch {
            val release = updateManager.checkForUpdate()
            checkingUpdate = false
            if (release != null) {
              updateRelease = release
            } else {
              updateError = "已是最新版本"
            }
          }
        },
        enabled = !checkingUpdate,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      ) {
        Text(if (checkingUpdate) "检查中…" else "检查更新")
      }
      updateError?.let {
        Text(
          it,
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
      }

      // 更新弹窗
      updateRelease?.let { release ->
        AlertDialog(
          onDismissRequest = {
            if (!downloading) updateRelease = null
          },
          title = { Text("发现新版本") },
          text = {
            UpdateDialogContent(
              release = release,
              downloading = downloading,
              onDownload = {
                downloading = true
                scope.launch {
                  try {
                    updateManager.downloadAndInstall(release)
                  } catch (e: Exception) {
                    updateError = "下载失败：${e.message}"
                  } finally {
                    downloading = false
                    updateRelease = null
                  }
                }
              },
            )
          },
          confirmButton = { /* handled inside UpdateDialogContent */ },
          dismissButton = { /* handled inside UpdateDialogContent */ },
        )
      }
    }
  }
}
