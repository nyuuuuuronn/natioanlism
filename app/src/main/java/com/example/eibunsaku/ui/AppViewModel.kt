package com.example.eibunsaku.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eibunsaku.api.GradeOutcome
import com.example.eibunsaku.api.GradingResult
import com.example.eibunsaku.api.GradingService
import com.example.eibunsaku.data.HistoryRepository
import com.example.eibunsaku.data.Problem
import com.example.eibunsaku.data.ProblemRepository
import com.example.eibunsaku.data.SessionLogEntry
import com.example.eibunsaku.data.SessionRecord
import com.example.eibunsaku.data.categoryLabel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class QuizPhase { Input, Grading, Result }

data class QuizUiState(
    val problems: List<Problem> = emptyList(),
    val categoryLabel: String = "",
    val index: Int = 0,
    val input: String = "",
    val phase: QuizPhase = QuizPhase.Input,
    val result: GradingResult? = null,
    val error: String? = null,
    val log: List<SessionLogEntry> = emptyList(),
    val correct: Int = 0,
    val partial: Int = 0,
) {
    val current: Problem? get() = problems.getOrNull(index)
    val total: Int get() = problems.size
    val isLast: Boolean get() = index == problems.size - 1
    val answeredCount: Int get() = index // questions already committed
    val accuracyPercent: Int
        get() = if (answeredCount == 0) 0 else (correct * 100) / answeredCount
}

sealed interface QuizNav {
    data object Summary : QuizNav
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val historyRepo = HistoryRepository(app)
    private val grader = GradingService()

    init {
        ProblemRepository.load(app)
    }

    // ---- History ----
    val history: StateFlow<List<SessionRecord>> = historyRepo.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---- Quiz state ----
    private val _quiz = MutableStateFlow(QuizUiState())
    val quiz: StateFlow<QuizUiState> = _quiz.asStateFlow()

    private val _lastSession = MutableStateFlow<SessionRecord?>(null)
    val lastSession: StateFlow<SessionRecord?> = _lastSession.asStateFlow()

    private val navChannel = Channel<QuizNav>(Channel.BUFFERED)
    val navEvents = navChannel.receiveAsFlow()

    // ---- Session starters ----
    fun startRandom(count: Int) {
        val problems = ProblemRepository.random(count)
        beginSession(problems, "ランダム")
    }

    fun startCategory(categoryId: String, count: Int = 10) {
        val problems = ProblemRepository.randomFromCategory(categoryId, count)
        beginSession(problems, categoryLabel(categoryId))
    }

    /** Re-run an exact problem set (shuffled) — used by history "全問再テスト". */
    fun restart(problems: List<Problem>, label: String) {
        beginSession(problems.shuffled(), label)
    }

    /** Summary screen "もう一度": replay the just-finished session (same problems, shuffled). */
    fun restartLast() {
        val record = _lastSession.value ?: return
        restart(record.details.toProblems(), record.category)
    }

    /** History "全問再テスト": replay every problem of a past session (shuffled). */
    fun restartRecordAll(record: SessionRecord) {
        restart(record.details.toProblems(), record.category)
    }

    /** History "不正解のみ": replay only the non-○ problems of a past session (shuffled). */
    fun restartRecordWrongOnly(record: SessionRecord) {
        val wrong = record.details.filter { it.judgement != "○" }.toProblems()
        if (wrong.isNotEmpty()) restart(wrong, record.category)
    }

    private fun List<SessionLogEntry>.toProblems(): List<Problem> =
        map { Problem(jp = it.jp, model = it.modelAnswer, category = it.category) }

    private fun beginSession(problems: List<Problem>, label: String) {
        _quiz.value = QuizUiState(problems = problems, categoryLabel = label)
    }

    // ---- Quiz interactions ----
    fun updateInput(text: String) {
        _quiz.value = _quiz.value.copy(input = text)
    }

    fun grade() {
        val state = _quiz.value
        val problem = state.current ?: return
        if (state.input.isBlank() || state.phase == QuizPhase.Grading) return
        _quiz.value = state.copy(phase = QuizPhase.Grading, error = null)
        viewModelScope.launch {
            when (val outcome = grader.grade(problem.jp, problem.model, state.input.trim())) {
                is GradeOutcome.Success ->
                    _quiz.value = _quiz.value.copy(phase = QuizPhase.Result, result = outcome.result)
                is GradeOutcome.Failure ->
                    _quiz.value = _quiz.value.copy(phase = QuizPhase.Input, error = outcome.message)
                GradeOutcome.MissingApiKey ->
                    _quiz.value = _quiz.value.copy(
                        phase = QuizPhase.Input,
                        error = "APIキーが未設定です。local.properties に ANTHROPIC_API_KEY を設定してください。"
                    )
            }
        }
    }

    fun retryGrade() {
        _quiz.value = _quiz.value.copy(error = null)
        grade()
    }

    /** Commit the graded answer and advance (or finish). */
    fun next() {
        val state = _quiz.value
        val problem = state.current ?: return
        val result = state.result ?: return
        val entry = SessionLogEntry(
            jp = problem.jp,
            userAnswer = state.input.trim(),
            modelAnswer = problem.model,
            category = problem.category,
            score = result.score,
            judgement = result.judgement,
        )
        advance(state, entry)
    }

    fun skip() {
        val state = _quiz.value
        val problem = state.current ?: return
        val entry = SessionLogEntry(
            jp = problem.jp,
            userAnswer = "(スキップ)",
            modelAnswer = problem.model,
            category = problem.category,
            score = 0,
            judgement = "—",
        )
        advance(state, entry)
    }

    private fun advance(state: QuizUiState, entry: SessionLogEntry) {
        val newLog = state.log + entry
        val newCorrect = state.correct + if (entry.judgement == "○") 1 else 0
        val newPartial = state.partial + if (entry.judgement == "△") 1 else 0

        if (state.isLast) {
            finishSession(state.copy(log = newLog, correct = newCorrect, partial = newPartial))
        } else {
            _quiz.value = state.copy(
                index = state.index + 1,
                input = "",
                phase = QuizPhase.Input,
                result = null,
                error = null,
                log = newLog,
                correct = newCorrect,
                partial = newPartial,
            )
        }
    }

    /** End the session now (the "← 終了" button). Saves whatever has been answered. */
    fun quit() {
        finishSession(_quiz.value)
    }

    private fun finishSession(state: QuizUiState) {
        val record = buildRecord(state)
        _lastSession.value = record
        viewModelScope.launch {
            historyRepo.add(record)
            navChannel.send(QuizNav.Summary)
        }
    }

    private fun buildRecord(state: QuizUiState): SessionRecord {
        val log = state.log
        val attempted = log.count { it.judgement != "—" }
        val correct = log.count { it.judgement == "○" }
        val partial = log.count { it.judgement == "△" }
        val avg = if (attempted == 0) 0 else log.filter { it.judgement != "—" }.sumOf { it.score } / attempted
        val now = System.currentTimeMillis()
        return SessionRecord(
            id = now,
            date = isoFormat.format(Date(now)),
            category = state.categoryLabel,
            total = state.total,
            attempted = attempted,
            correct = correct,
            partial = partial,
            avgScore = avg,
            details = log,
        )
    }

    companion object {
        private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    }
}
