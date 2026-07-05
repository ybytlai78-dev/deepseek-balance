package com.deepseek.balance.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.deepseek.balance.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * 通过 GitHub Releases API 检查更新、下载 APK、触发系统安装。
 *
 * 使用方式：
 *   val manager = UpdateManager(context)
 *   val release = manager.checkForUpdate()  // null 表示已是最新
 *   manager.downloadAndInstall(release)     // 下载完成后弹出安装界面
 */
class UpdateManager(private val context: Context) {

  companion object {
    /** GitHub 仓库所有者 */
    const val REPO_OWNER = "YOUR_USERNAME"

    /** GitHub 仓库名 */
    const val REPO_NAME = "deepseek-balance"

    /** GitHub API 地址 */
    private const val API_URL = "https://api.github.com"
  }

  private val client = OkHttpClient()
  private val json = Json { ignoreUnknownKeys = true }

  /** 当前应用版本 */
  val currentVersion: String get() = BuildConfig.VERSION_NAME

  /**
   * 检查是否有新版本可用。
   * @return [GitHubRelease] 如果远程版本大于当前版本，否则 null
   */
  suspend fun checkForUpdate(): GitHubRelease? = withContext(Dispatchers.IO) {
    try {
      val request = Request.Builder()
        .url("$API_URL/repos/$REPO_OWNER/$REPO_NAME/releases/latest")
        .header("Accept", "application/vnd.github+json")
        .build()
      val response = client.newCall(request).execute()
      if (!response.isSuccessful) return@withContext null

      val body = response.body?.string() ?: return@withContext null
      val release = json.decodeFromString<GitHubRelease>(body)
      val remoteVersion = release.tagName.removePrefix("v")

      if (compareVersion(remoteVersion, currentVersion) > 0) release else null
    } catch (_: Exception) {
      null
    }
  }

  /**
   * 下载 APK 并通过 FileProvider 触发安装。
   * 完成后弹出系统安装界面；用户需手动点击"安装"。
   */
  suspend fun downloadAndInstall(release: GitHubRelease) {
    val asset = release.assets.firstOrNull { it.name.endsWith(".apk") }
      ?: throw IllegalStateException("No APK asset found in release ${release.tagName}")

    val apkFile = File(context.cacheDir, "updates/${release.tagName}.apk").apply {
      parentFile?.mkdirs()
    }

    // 下载
    withContext(Dispatchers.IO) {
      val request = Request.Builder().url(asset.browserDownloadUrl).build()
      val response = client.newCall(request).execute()
      if (!response.isSuccessful) throw IllegalStateException("Download failed: HTTP ${response.code}")

      response.body?.byteStream()?.use { input ->
        FileOutputStream(apkFile).use { output -> input.copyTo(output) }
      } ?: throw IllegalStateException("Empty response body")
    }

    // 触发安装
    val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", apkFile)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, "application/vnd.android.package-archive")
      flags = Intent.FLAG_ACTIVITY_NEW_TASK
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(intent)
  }

  /**
   * 比较语义化版本号。
   * @return 正数表示 v1 > v2，0 相等，负数 v1 < v2
   */
  private fun compareVersion(v1: String, v2: String): Int {
    val parts1 = v1.split(".").map { it.toIntOrNull() ?: 0 }
    val parts2 = v2.split(".").map { it.toIntOrNull() ?: 0 }
    val maxLen = maxOf(parts1.size, parts2.size)
    for (i in 0 until maxLen) {
      val a = parts1.getOrElse(i) { 0 }
      val b = parts2.getOrElse(i) { 0 }
      if (a != b) return a - b
    }
    return 0
  }
}

/** GitHub Release 最小响应模型 */
@Serializable
data class GitHubRelease(
  @SerialName("tag_name") val tagName: String,
  val name: String? = null,
  val body: String? = null,
  val assets: List<GitHubAsset> = emptyList(),
)

@Serializable
data class GitHubAsset(
  val name: String,
  @SerialName("browser_download_url") val browserDownloadUrl: String,
)
