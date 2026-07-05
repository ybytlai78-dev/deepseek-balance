package com.deepseek.balance.viewmodel



import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope

import com.deepseek.balance.data.model.AppSettings

import com.deepseek.balance.data.model.BalanceInfo

import com.deepseek.balance.data.model.BalanceResponse

import com.deepseek.balance.data.model.POLL_INTERVAL_MS

import com.deepseek.balance.data.model.PollInterval

import com.deepseek.balance.data.repository.BalanceRepository

import com.deepseek.balance.worker.BalanceWorkScheduler

import dagger.hilt.android.lifecycle.HiltViewModel

import kotlinx.coroutines.Job

import kotlinx.coroutines.delay

import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.flow.update

import kotlinx.coroutines.isActive

import kotlinx.coroutines.launch

import retrofit2.HttpException

import java.io.IOException

import javax.inject.Inject



/** 仪表盘 UI 状态 */

data class DashboardUiState(

  val hasApiKey: Boolean = false,

  val apiKeyMasked: String = "",

  val settings: AppSettings = AppSettings(),

  val balance: BalanceResponse? = null,

  val selectedBalance: BalanceInfo? = null,

  val loading: Boolean = false,

  val error: String? = null,

  val lastUpdated: Long? = null,

)



/**

 * 仪表盘 ViewModel

 */

@HiltViewModel

class DashboardViewModel @Inject constructor(

  private val repository: BalanceRepository,

  private val workScheduler: BalanceWorkScheduler,

) : ViewModel() {



  private val _uiState = MutableStateFlow(DashboardUiState())

  val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()



  private var pollJob: Job? = null



  init {

    viewModelScope.launch {

      repository.settingsFlow.collect { settings ->

        _uiState.update {

          it.copy(

            hasApiKey = repository.hasApiKey(),

            apiKeyMasked = repository.getApiKeyMasked(),

            settings = settings,

          )

        }

        restartPolling(settings.pollInterval)

        workScheduler.schedule(settings.widgetRefreshInterval)

      }

    }



    if (repository.hasApiKey()) {

      refresh()

    }

  }



  /**

   * 保存 API Key

   * @param apiKey API Key

   */

  fun saveApiKey(apiKey: String) {

    repository.saveApiKey(apiKey)

    _uiState.update {

      it.copy(

        hasApiKey = repository.hasApiKey(),

        apiKeyMasked = repository.getApiKeyMasked(),

      )

    }

    refresh()

  }



  /**

   * 清除 API Key

   */

  fun clearApiKey() {

    repository.clearApiKey()

    _uiState.update {

      it.copy(

        hasApiKey = false,

        apiKeyMasked = "",

        balance = null,

        selectedBalance = null,

        error = null,

      )

    }

  }



  /**

   * 更新设置

   * @param patch 设置补丁

   */

  fun updateSettings(patch: AppSettings.() -> AppSettings) {

    viewModelScope.launch {

      repository.updateSettings(patch)

    }

  }



  /**

   * 手动刷新余额

   */

  fun refresh() {

    if (!repository.hasApiKey()) return



    viewModelScope.launch {

      _uiState.update { it.copy(loading = true, error = null) }

      try {

        val settings = _uiState.value.settings

        val response = repository.fetchAndCacheBalance()

        val selected = response?.let {

          repository.pickBalanceInfo(it.balanceInfos, settings.currency)

        }

        _uiState.update {

          it.copy(

            balance = response,

            selectedBalance = selected,

            loading = false,

            lastUpdated = System.currentTimeMillis(),

          )

        }

        workScheduler.refreshNow()

      } catch (e: IOException) {

        _uiState.update { it.copy(loading = false, error = "网络错误，请检查连接") }

      } catch (e: HttpException) {

        _uiState.update {

          it.copy(loading = false, error = "API 错误：HTTP ${e.code()}")

        }

      } catch (e: Exception) {

        _uiState.update {

          it.copy(loading = false, error = e.message ?: "查询失败")

        }

      }

    }

  }



  private fun restartPolling(interval: PollInterval) {

    pollJob?.cancel()

    if (interval == PollInterval.OFF) return



    val ms = POLL_INTERVAL_MS.getValue(interval)

    pollJob = viewModelScope.launch {

      while (isActive) {

        delay(ms)

        refresh()

      }

    }

  }

}

