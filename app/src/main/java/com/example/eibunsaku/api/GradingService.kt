package com.example.eibunsaku.api

import com.example.eibunsaku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Result wrapper so the UI can distinguish hard failures from gradeable responses. */
sealed interface GradeOutcome {
    data class Success(val result: GradingResult) : GradeOutcome
    data class Failure(val message: String) : GradeOutcome
    data object MissingApiKey : GradeOutcome
}

/**
 * Calls the Anthropic Messages API (Haiku 4.5) to grade a user's translation.
 * Mirrors the request shape and JSON-recovery logic from the React reference app.
 */
class GradingService(
    private val apiKey: String = BuildConfig.ANTHROPIC_API_KEY,
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun grade(jp: String, model: String, userAnswer: String): GradeOutcome =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) return@withContext GradeOutcome.MissingApiKey

            val bodyJson = buildJsonObject {
                put("model", MODEL)
                put("max_tokens", 800)
                put("system", SYSTEM_PROMPT)
                put(
                    "messages",
                    JsonArray(
                        listOf(
                            buildJsonObject {
                                put("role", "user")
                                put("content", "日:$jp\n模:$model\n答:$userAnswer")
                            }
                        )
                    )
                )
            }.toString()

            val request = Request.Builder()
                .url(ENDPOINT)
                .addHeader("Content-Type", "application/json")
                .addHeader("anthropic-version", "2023-06-01")
                .addHeader("x-api-key", apiKey)
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { resp ->
                    if (resp.code == 429) {
                        return@withContext GradeOutcome.Failure("レート制限です。数秒後にもう一度お試しください。")
                    }
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext GradeOutcome.Failure("APIエラー (${resp.code})。設定とネットワークを確認してください。")
                    }
                    val text = extractText(raw)
                    GradeOutcome.Success(parseGrading(text))
                }
            } catch (e: IOException) {
                GradeOutcome.Failure("ネットワークに接続できません。再試行してください。")
            }
        }

    /** Pull the concatenated text blocks out of the Anthropic response envelope. */
    private fun extractText(rawResponse: String): String {
        val obj = runCatching { json.parseToJsonElement(rawResponse).jsonObject }.getOrNull()
            ?: return rawResponse
        val content = obj["content"] as? JsonArray ?: return rawResponse
        return content.mapNotNull { block ->
            val o = block.jsonObject
            if (o["type"]?.jsonPrimitive?.content == "text") {
                o["text"]?.jsonPrimitive?.content
            } else null
        }.joinToString("")
    }

    /** Parse the model's JSON output, with the recovery steps from spec 6.4. */
    private fun parseGrading(textIn: String): GradingResult {
        val text = textIn
            .replace(Regex("```json", RegexOption.IGNORE_CASE), "")
            .replace("```", "")
            .trim()

        decode(text)?.let { return it }

        // Recovery 1: slice from first '{' to last '}'.
        val s = text.indexOf('{')
        val e = text.lastIndexOf('}')
        if (s >= 0 && e > s) {
            decode(text.substring(s, e + 1))?.let { return it }
        }

        // Recovery 2: truncated tail — take from first '{' and append a closing brace.
        if (s >= 0) {
            decode(text.substring(s).trimEnd().trimEnd(',') + "}")?.let { return it }
        }

        return GradingResult.parseError()
    }

    private fun decode(candidate: String): GradingResult? =
        runCatching { json.decodeFromString<GradingResult>(candidate) }.getOrNull()

    companion object {
        private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
        private const val MODEL = "claude-haiku-4-5-20251001"

        // System prompt copied verbatim from the React reference app (spec 6.3).
        private val SYSTEM_PROMPT = """
ビジネス英語の採点者。JSONのみで回答(前置き/Markdown禁止)。

{
  "score": 0-100の整数,
  "judgement": "○"|"△"|"✗",
  "label": "正解"|"意味通じる"|"要修正",
  "correctness": "意味の正確性(日本語1文)",
  "grammar": "文法(日本語1文)",
  "naturalness": "自然さ(日本語1文)",
  "corrections": [{"wrong":"誤","right":"正","reason":"理由(短く)"}],
  "betterPhrasing": "より自然な表現の説明(無ければ空文字)",
  "userAnswerValid": true/false,
  "alternativeOK": "別解として成立する英文(無ければ空文字)"
}

基準: 90-100=○完璧 / 70-89=○or△軽微ミス / 50-69=△意味は通じる / 30-49=✗要修正 / 0-29=✗通じない
重要: 模範解答と表現が違うだけでは減点しない。意味が同じで英語が正しければ高得点。userAnswerValidは表現は違うが正しい場合true。
""".trim()
    }
}
