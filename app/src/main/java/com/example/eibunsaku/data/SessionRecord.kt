package com.example.eibunsaku.data

import kotlinx.serialization.Serializable

/** One answered (or skipped) question within a session. */
@Serializable
data class SessionLogEntry(
    val jp: String,
    val userAnswer: String,   // "(スキップ)" when skipped
    val modelAnswer: String,
    val category: String,
    val score: Int,           // 0 when skipped
    val judgement: String,    // "○" | "△" | "✗" | "—" (skip)
)

/** A completed study session, persisted to history (spec 4.4). */
@Serializable
data class SessionRecord(
    val id: Long,             // timestamp
    val date: String,         // ISO 8601
    val category: String,     // category label or "ランダム"
    val total: Int,
    val attempted: Int,       // answers excluding skips
    val correct: Int,         // count of ○
    val partial: Int,         // count of △
    val avgScore: Int,
    val details: List<SessionLogEntry>,
)
