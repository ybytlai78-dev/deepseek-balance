package com.deepseek.balance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepseek.balance.data.local.SettingsStorage
import com.deepseek.balance.data.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 应用级 ViewModel（主题等全局设置）
 */
@HiltViewModel
class MainViewModel @Inject constructor(
  private val settingsStorage: SettingsStorage,
) : ViewModel() {

  val settings: StateFlow<AppSettings> = settingsStorage.settingsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

  /**
   * 更新设置
   * @param patch 设置补丁
   */
  fun updateSettings(patch: AppSettings.() -> AppSettings) {
    viewModelScope.launch {
      settingsStorage.patchSettings(patch)
    }
  }
}
