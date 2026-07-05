package com.deepseek.balance.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepseek.balance.update.GitHubRelease

/**
 * 新版本更新提示弹窗内容。
 * 配合 AlertDialog 使用：
 * ```kotlin
 * AlertDialog(
 *   onDismissRequest = { ... },
 *   confirmButton = { },
 *   dismissButton = { },
 *   text = { UpdateDialogContent(release, downloading, onDownload) }
 * )
 * ```
 */
@Composable
fun UpdateDialogContent(
  release: GitHubRelease,
  downloading: Boolean,
  onDownload: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
  ) {
    Text(
      "发现新版本 ${release.tagName}",
      style = MaterialTheme.typography.titleMedium,
    )
    Spacer(modifier = Modifier.height(8.dp))
    release.body?.let { notes ->
      val maxLen = 200
      val display = if (notes.length > maxLen) notes.take(maxLen) + "…" else notes
      Text(
        display,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))
    }
    Row(modifier = Modifier.fillMaxWidth()) {
      Button(
        onClick = onDownload,
        enabled = !downloading,
        modifier = Modifier.weight(1f),
      ) {
        Text(if (downloading) "下载中…" else "立即更新")
      }
      Spacer(modifier = Modifier.padding(8.dp))
      OutlinedButton(
        onClick = { /* dismissed by AlertDialog */ },
        enabled = !downloading,
        modifier = Modifier.weight(1f),
      ) {
        Text("稍后")
      }
    }
  }
}
