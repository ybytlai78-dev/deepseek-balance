package com.deepseek.balance.data.parser

import com.deepseek.balance.data.model.DailyUsageRecord
import com.deepseek.balance.data.model.DeepSeekModel
import com.deepseek.balance.data.model.ModelUsage
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * DeepSeek 平台导出的 amount CSV 解析器
 */
object UsageCsvParser {
  /**
   * 解析 CSV 文本为每日用量记录
   * @param csvText CSV 文件内容
   */
  fun parseUsageCsv(csvText: String): List<DailyUsageRecord> {
    val lines = csvText.trim().lines()
    if (lines.size < 2) return emptyList()

    val header = splitCsvLine(lines.first()).map { it.lowercase().trim() }
    val dateIdx = findColumn(header, listOf("date", "日期", "time", "时间", "day"))
    val modelIdx = findColumn(header, listOf("model", "模型", "model_id", "model name"))
    val promptIdx = findColumn(
      header,
      listOf("prompt_tokens", "input_tokens", "输入token", "输入 tokens", "prompt token"),
    )
    val completionIdx = findColumn(
      header,
      listOf("completion_tokens", "output_tokens", "输出token", "输出 tokens", "completion token"),
    )
    val totalIdx = findColumn(header, listOf("total_tokens", "总token", "total token"))

    val dayMap = linkedMapOf<String, DailyUsageRecord>()

    for (line in lines.drop(1)) {
      val cols = splitCsvLine(line)
      if (cols.size < 2) continue

      val dateRaw = if (dateIdx >= 0) cols[dateIdx] else cols.first()
      val date = normalizeDateKey(dateRaw) ?: continue

      val modelRaw = if (modelIdx >= 0) cols[modelIdx] else ""
      val model = normalizeModel(modelRaw) ?: DeepSeekModel.CHAT

      var prompt = if (promptIdx >= 0) parseNumber(cols[promptIdx]) else 0
      var completion = if (completionIdx >= 0) parseNumber(cols[completionIdx]) else 0

      if (prompt == 0 && completion == 0 && totalIdx >= 0) {
        val total = parseNumber(cols[totalIdx])
        prompt = (total * 0.7).toInt()
        completion = total - prompt
      }

      if (prompt == 0 && completion == 0) continue

      val record = dayMap[date] ?: DailyUsageRecord(date = date)
      val existing = record.models[model] ?: ModelUsage()
      dayMap[date] = record.copy(
        models = record.models + (
          model to ModelUsage(
            promptTokens = existing.promptTokens + prompt,
            completionTokens = existing.completionTokens + completion,
          )
          ),
      )
    }

    return dayMap.values.sortedBy { it.date }
  }

  /**
   * 合并用量记录（按日期去重累加）
   * @param existing 已有记录
   * @param incoming 新导入记录
   */
  fun mergeUsageRecords(
    existing: List<DailyUsageRecord>,
    incoming: List<DailyUsageRecord>,
  ): List<DailyUsageRecord> {
    val map = linkedMapOf<String, DailyUsageRecord>()
    for (record in existing + incoming) {
      val prev = map[record.date]
      if (prev == null) {
        map[record.date] = record
        continue
      }
      val mergedModels = prev.models.toMutableMap()
      for ((model, usage) in record.models) {
        val current = mergedModels[model] ?: ModelUsage()
        mergedModels[model] = ModelUsage(
          promptTokens = current.promptTokens + usage.promptTokens,
          completionTokens = current.completionTokens + usage.completionTokens,
        )
      }
      map[record.date] = prev.copy(models = mergedModels)
    }
    return map.values.sortedBy { it.date }
  }

  private fun findColumn(header: List<String>, candidates: List<String>): Int {
    for (name in candidates) {
      val idx = header.indexOfFirst { it.contains(name) }
      if (idx >= 0) return idx
    }
    return -1
  }

  private fun splitCsvLine(line: String): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false

    for (ch in line) {
      when {
        ch == '"' -> inQuotes = !inQuotes
        ch == ',' && !inQuotes -> {
          result.add(current.toString().trim())
          current.clear()
        }
        else -> current.append(ch)
      }
    }
    result.add(current.toString().trim())
    return result
  }

  private fun normalizeDateKey(raw: String): String? {
    val text = raw.trim()
    if (text.isEmpty()) return null

    val iso = text.take(10)
    if (iso.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) return iso

    val slash = Regex("""(\d{4})[/-](\d{1,2})[/-](\d{1,2})""").find(text)
    if (slash != null) {
      val (y, m, d) = slash.destructured
      return "%s-%02d-%02d".format(y, m.toInt(), d.toInt())
    }

    return runCatching { LocalDate.parse(text.take(10)) }
      .getOrNull()
      ?.format(DateTimeFormatter.ISO_LOCAL_DATE)
  }

  private fun normalizeModel(raw: String): DeepSeekModel? {
    val lower = raw.lowercase()
    return when {
      "coder" in lower -> DeepSeekModel.CODER
      "chat" in lower || "reasoner" in lower || "deepseek" in lower -> DeepSeekModel.CHAT
      else -> null
    }
  }

  private fun parseNumber(raw: String): Int {
    val cleaned = raw.replace(Regex("""[,_\s]"""), "")
    return cleaned.toDoubleOrNull()?.toInt() ?: 0
  }
}
