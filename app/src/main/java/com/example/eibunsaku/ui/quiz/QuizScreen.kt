package com.example.eibunsaku.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eibunsaku.api.GradingResult
import com.example.eibunsaku.data.categoryLabel
import com.example.eibunsaku.tts.SpeechManager
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.QuizPhase
import com.example.eibunsaku.ui.components.SectionCard
import com.example.eibunsaku.ui.components.judgementColor
import com.example.eibunsaku.ui.components.scoreColor
import com.example.eibunsaku.ui.theme.Amber500
import com.example.eibunsaku.ui.theme.Emerald400
import com.example.eibunsaku.ui.theme.MonoStyle
import com.example.eibunsaku.ui.theme.Rose400
import com.example.eibunsaku.ui.theme.Stone100
import com.example.eibunsaku.ui.theme.Stone400
import com.example.eibunsaku.ui.theme.Stone500
import com.example.eibunsaku.ui.theme.Stone950

@Composable
fun QuizScreen(
    appViewModel: AppViewModel,
    speechManager: SpeechManager,
) {
    val state by appViewModel.quiz.collectAsStateWithLifecycle()
    val problem = state.current

    // Stop any speech when leaving the quiz screen.
    DisposableEffect(Unit) {
        onDispose { speechManager.stop() }
    }

    if (problem == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("問題がありません", color = Stone400)
        }
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // ----- Header -----
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { appViewModel.quit() }) {
                Text("← 終了", color = Stone400)
            }
            Spacer(Modifier.weight(1f))
            Text(state.categoryLabel, color = Amber500, fontSize = 13.sp)
        }
        Text(
            "${state.index + 1}/${state.total} · ○${state.correct} · △${state.partial} · ${state.accuracyPercent}%",
            color = Stone500,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(12.dp))

        // ----- Problem card -----
        SectionCard {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Question ${state.index + 1} · ${categoryLabel(problem.category)}",
                    color = Stone500,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(problem.jp, color = Stone100, fontSize = 20.sp)
            }
        }
        Spacer(Modifier.height(16.dp))

        when (state.phase) {
            QuizPhase.Input, QuizPhase.Grading -> {
                InputArea(
                    input = state.input,
                    grading = state.phase == QuizPhase.Grading,
                    error = state.error,
                    onChange = appViewModel::updateInput,
                    onGrade = appViewModel::grade,
                    onSkip = appViewModel::skip,
                    onRetry = appViewModel::retryGrade,
                )
            }
            QuizPhase.Result -> {
                state.result?.let { result ->
                    ResultArea(
                        result = result,
                        userAnswer = state.input.trim(),
                        modelAnswer = problem.model,
                        isLast = state.isLast,
                        speechManager = speechManager,
                        onNext = appViewModel::next,
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InputArea(
    input: String,
    grading: Boolean,
    error: String?,
    onChange: (String) -> Unit,
    onGrade: () -> Unit,
    onSkip: () -> Unit,
    onRetry: () -> Unit,
) {
    OutlinedTextField(
        value = input,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        placeholder = { Text("英訳を入力...", color = Stone500) },
        textStyle = MonoStyle.copy(color = Stone100),
        enabled = !grading,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
    )
    Spacer(Modifier.height(12.dp))

    if (grading) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(color = Amber500, strokeWidth = 2.dp, modifier = Modifier.height(20.dp))
            Text("採点中... Haiku 4.5", color = Stone400)
        }
    } else {
        Button(
            onClick = onGrade,
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank(),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Stone950),
        ) { Text("AI採点する", fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onSkip, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(4.dp)) {
            Text("わからない（スキップ）", color = Stone400)
        }

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = Rose400, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onRetry) { Text("再試行", color = Amber500) }
        }
    }
}

@Composable
private fun ResultArea(
    result: GradingResult,
    userAnswer: String,
    modelAnswer: String,
    isLast: Boolean,
    speechManager: SpeechManager,
    onNext: () -> Unit,
) {
    // ----- Score card -----
    SectionCard(accent = scoreColor(result.score)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                result.judgement,
                color = judgementColor(result.judgement),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
            Column(Modifier.padding(start = 16.dp)) {
                Text("${result.score}点", color = Stone100, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (result.label.isNotBlank()) {
                    Text(result.label, color = Stone400, fontSize = 13.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))

    // ----- Your answer -----
    SectionCard {
        Column(Modifier.padding(16.dp)) {
            Text("あなたの回答", color = Stone500, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(userAnswer, style = MonoStyle, color = Stone100)
        }
    }
    Spacer(Modifier.height(12.dp))

    // ----- AI evaluation -----
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AI評価", color = Stone500, fontSize = 12.sp)
            if (result.correctness.isNotBlank()) EvalLine("意味", result.correctness)
            if (result.grammar.isNotBlank()) EvalLine("文法", result.grammar)
            if (result.naturalness.isNotBlank()) EvalLine("自然さ", result.naturalness)

            if (result.userAnswerValid) {
                Spacer(Modifier.height(4.dp))
                Text("✓ あなたの表現も正解", color = Emerald400, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    // ----- Corrections -----
    if (result.corrections.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SectionCard(accent = Rose400) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("修正ポイント", color = Stone500, fontSize = 12.sp)
                result.corrections.forEach { c ->
                    Column {
                        Row {
                            Text(c.wrong, color = Rose400, style = MonoStyle.copy(fontSize = 14.sp))
                            Text("  →  ", color = Stone500)
                            Text(c.right, color = Emerald400, style = MonoStyle.copy(fontSize = 14.sp))
                        }
                        if (c.reason.isNotBlank()) {
                            Text(c.reason, color = Stone400, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // ----- Better phrasing -----
    if (result.betterPhrasing.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Column(Modifier.padding(16.dp)) {
                Text("💡 より自然な表現", color = Stone500, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(result.betterPhrasing, color = Stone100, fontSize = 14.sp)
            }
        }
    }

    // ----- Model answer with TTS -----
    Spacer(Modifier.height(12.dp))
    SectionCard(accent = Amber500) {
        Column(Modifier.padding(16.dp)) {
            Text("模範解答", color = Amber500, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(modelAnswer, style = MonoStyle, color = Stone100)
            Spacer(Modifier.height(10.dp))
            SpeechRow(text = modelAnswer, speechManager = speechManager, showSlow = true)

            if (result.alternativeOK.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text("別解", color = Stone500, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(result.alternativeOK, style = MonoStyle, color = Stone100)
                Spacer(Modifier.height(8.dp))
                SpeechRow(text = result.alternativeOK, speechManager = speechManager, showSlow = false)
            }
        }
    }

    // ----- Next -----
    Spacer(Modifier.height(16.dp))
    Button(
        onClick = onNext,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Stone950),
    ) { Text(if (isLast) "結果を見る →" else "次の問題 →", fontWeight = FontWeight.Bold) }
}

@Composable
private fun EvalLine(label: String, value: String) {
    Row {
        Text("$label: ", color = Stone500, fontSize = 13.sp)
        Text(value, color = Stone100, fontSize = 13.sp)
    }
}

@Composable
private fun SpeechRow(text: String, speechManager: SpeechManager, showSlow: Boolean) {
    var speaking by remember { mutableStateOf(false) }
    val enabled = speechManager.isReady

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showSlow) {
            SpeechButton(
                label = if (speaking) "■ 停止" else "🔊 0.85x",
                enabled = enabled,
            ) {
                if (speaking) {
                    speechManager.stop(); speaking = false
                } else {
                    speaking = true
                    speechManager.speak(text, rate = 0.85f) { speaking = false }
                }
            }
        }
        SpeechButton(
            label = if (speaking) "■ 停止" else "🔊 1.0x",
            enabled = enabled,
        ) {
            if (speaking) {
                speechManager.stop(); speaking = false
            } else {
                speaking = true
                speechManager.speak(text, rate = 1.0f) { speaking = false }
            }
        }
    }
    if (!enabled) {
        Spacer(Modifier.height(4.dp))
        Text("※ 英語の音声エンジンが見つかりません（設定→言語と入力→テキスト読み上げ）", color = Stone500, fontSize = 11.sp)
    }
}

@Composable
private fun SpeechButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(4.dp)) {
        Text(label, color = Amber500, fontSize = 13.sp)
    }
}
