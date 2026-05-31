package com.example.eibunsaku.data

import kotlinx.serialization.Serializable

/** A single drill item: Japanese prompt, model English translation, and category id. */
@Serializable
data class Problem(
    val jp: String,
    val model: String,
    val category: String,
)

/** Category metadata for the home screen grid (spec section 5). */
data class Category(
    val id: String,
    val label: String,
)

val CATEGORIES: List<Category> = listOf(
    Category("piping", "配管"),
    Category("equipment", "機器"),
    Category("design", "設計"),
    Category("process", "プロセス設計"),
    Category("construction", "建設・施工"),
    Category("procurement", "調達"),
    Category("safety", "安全"),
    Category("schedule", "工程"),
    Category("quality", "品質"),
    Category("commissioning", "試運転"),
    Category("negotiation", "交渉・契約"),
    Category("report", "報告・進捗"),
    Category("troubleshooting", "トラブル対応"),
    Category("meeting", "会議"),
    Category("email", "メール"),
    Category("general", "一般"),
)

private val CATEGORY_LABELS: Map<String, String> = CATEGORIES.associate { it.id to it.label }

fun categoryLabel(id: String): String = CATEGORY_LABELS[id] ?: id
