package com.example.eibunsaku.api

import kotlinx.serialization.Serializable

@Serializable
data class Correction(
    val wrong: String = "",
    val right: String = "",
    val reason: String = "",
)

/** Parsed AI grading result (spec 4.2). Defaults keep parsing resilient. */
@Serializable
data class GradingResult(
    val score: Int = 50,
    val judgement: String = "△",
    val label: String = "",
    val correctness: String = "",
    val grammar: String = "",
    val naturalness: String = "",
    val corrections: List<Correction> = emptyList(),
    val betterPhrasing: String = "",
    val userAnswerValid: Boolean = false,
    val alternativeOK: String = "",
) {
    companion object {
        /** Fallback returned when the response can't be parsed (spec 6.4). */
        fun parseError(): GradingResult = GradingResult(
            score = 50,
            judgement = "△",
            label = "採点エラー(再試行を推奨)",
            correctness = "採点結果の解析に失敗しました。もう一度お試しください。",
        )
    }
}
