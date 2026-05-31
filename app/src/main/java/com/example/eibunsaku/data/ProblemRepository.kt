package com.example.eibunsaku.data

import android.content.Context
import kotlinx.serialization.json.Json

/**
 * Loads the 330 problems from assets/problems.json once and keeps them in memory.
 */
object ProblemRepository {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var all: List<Problem> = emptyList()

    fun load(context: Context) {
        if (all.isNotEmpty()) return
        val text = context.assets.open("problems.json").bufferedReader().use { it.readText() }
        all = json.decodeFromString(text)
    }

    fun allProblems(): List<Problem> = all

    fun countByCategory(categoryId: String): Int = all.count { it.category == categoryId }

    /** Random [count] problems drawn from the whole pool. */
    fun random(count: Int): List<Problem> = all.shuffled().take(count)

    /** Random [count] problems drawn from a single category. */
    fun randomFromCategory(categoryId: String, count: Int): List<Problem> =
        all.filter { it.category == categoryId }.shuffled().take(count)
}
