package com.deepseek.balance.data.api

import com.deepseek.balance.data.model.BalanceResponse
import retrofit2.http.GET
import retrofit2.http.Header

/**
 * DeepSeek 官方 API 接口
 */
interface DeepSeekApi {
  /**
   * 查询账户余额
   * @param authorization Bearer Token
   */
  @GET("user/balance")
  suspend fun getBalance(
    @Header("Authorization") authorization: String,
  ): BalanceResponse
}
