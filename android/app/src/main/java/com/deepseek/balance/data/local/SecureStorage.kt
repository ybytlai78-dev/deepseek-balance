package com.deepseek.balance.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API Key 加密本地存储
 */
@Singleton
class SecureStorage @Inject constructor(
  @ApplicationContext context: Context,
) {
  private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
    context,
    FILE_NAME,
    MasterKey.Builder(context)
      .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
      .build(),
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
  )

  /**
   * 读取 API Key
   */
  fun loadApiKey(): String = prefs.getString(KEY_API, "").orEmpty()

  /**
   * 保存 API Key
   * @param apiKey DeepSeek API Key
   */
  fun saveApiKey(apiKey: String) {
    prefs.edit().putString(KEY_API, apiKey.trim()).apply()
  }

  /**
   * 清除 API Key
   */
  fun clearApiKey() {
    prefs.edit().remove(KEY_API).apply()
  }

  /**
   * 是否已配置 API Key
   */
  fun hasApiKey(): Boolean = loadApiKey().isNotBlank()

  private companion object {
    const val FILE_NAME = "deepseek_secure_prefs"
    const val KEY_API = "ds_api_key"
  }
}
