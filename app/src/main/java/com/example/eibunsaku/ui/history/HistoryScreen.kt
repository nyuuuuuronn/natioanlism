package com.example.eibunsaku.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eibunsaku.data.SessionRecord
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.components.SectionCard
import com.example.eibunsaku.ui.theme.Amber500
import com.example.eibunsaku.ui.theme.Stone100
import com.example.eibunsaku.ui.theme.Stone400
import com.example.eibunsaku.ui.theme.Stone500

@Composable
fun HistoryScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
) {
    val history by appViewModel.history.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← ホーム", color = Stone400) }
        }
        Text("学習履歴", style = MaterialTheme.typography.headlineMedium, color = Stone100)
        Spacer(Modifier.height(12.dp))

        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("まだ履歴がありません", color = Stone400)
            }
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(history) { record ->
                HistoryCard(
                    record = record,
                    onRetryAll = { appViewModel.restartRecordAll(record); onStartQuiz() },
                    onRetryWrong = { appViewModel.restartRecordWrongOnly(record); onStartQuiz() },
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HistoryCard(
    record: SessionRecord,
    onRetryAll: () -> Unit,
    onRetryWrong: () -> Unit,
) {
    val wrongCount = record.details.count { it.judgement != "○" }
    SectionCard(accent = Amber500) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(formatDate(record.date), color = Stone500, fontSize = 12.sp)
                    Text(record.category, color = Stone100, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${record.avgScore}", color = Amber500, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("平均", color = Stone500, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${record.total}問 · ○${record.correct} · △${record.partial} · " +
                    "✗${record.attempted - record.correct - record.partial} · skip${record.total - record.attempted}",
                color = Stone400,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRetryAll,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(4.dp),
                ) { Text("↻ 全問 (${record.total})", color = Amber500, fontSize = 13.sp) }
                OutlinedButton(
                    onClick = onRetryWrong,
                    modifier = Modifier.weight(1f),
                    enabled = wrongCount > 0,
                    shape = RoundedCornerShape(4.dp),
                ) { Text("✗ 不正解のみ (${wrongCount})", color = Amber500, fontSize = 13.sp) }
            }
        }
    }
}

/** "2026-05-31T22:34:00" -> "2026/05/31 22:34" */
private fun formatDate(iso: String): String {
    return try {
        val date = iso.substringBefore('T').replace('-', '/')
        val time = iso.substringAfter('T').take(5)
        "$date $time"
    } catch (e: Exception) {
        iso
    }
}
