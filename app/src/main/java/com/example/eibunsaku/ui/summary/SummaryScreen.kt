package com.example.eibunsaku.ui.summary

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eibunsaku.data.SessionLogEntry
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.components.SectionCard
import com.example.eibunsaku.ui.components.judgementColor
import com.example.eibunsaku.ui.theme.Amber500
import com.example.eibunsaku.ui.theme.MonoStyle
import com.example.eibunsaku.ui.theme.Stone100
import com.example.eibunsaku.ui.theme.Stone400
import com.example.eibunsaku.ui.theme.Stone500
import com.example.eibunsaku.ui.theme.Stone950

@Composable
fun SummaryScreen(
    appViewModel: AppViewModel,
    onRetry: () -> Unit,
    onHome: () -> Unit,
) {
    val record by appViewModel.lastSession.collectAsStateWithLifecycle()

    if (record == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("結果がありません", color = Stone400)
        }
        return
    }
    val r = record!!
    val accuracy = if (r.attempted == 0) 0 else (r.correct * 100) / r.attempted

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Session Complete", style = MaterialTheme.typography.headlineMedium, color = Stone100)
                Text("お疲れさまでした", color = Amber500, fontSize = 13.sp)
            }
        }

        // ----- Score card -----
        item {
            SectionCard(accent = Amber500) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatBig("平均", "${r.avgScore}")
                    StatBig("正答率", "${accuracy}%")
                }
            }
        }
        item {
            SectionCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatSmall("問題", "${r.total}")
                    StatSmall("○", "${r.correct}")
                    StatSmall("△", "${r.partial}")
                    StatSmall("✗", "${r.attempted - r.correct - r.partial}")
                    StatSmall("skip", "${r.total - r.attempted}")
                }
            }
        }

        // ----- Action buttons -----
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { appViewModel.restartLast(); onRetry() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Stone950),
                ) { Text("もう一度", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(4.dp),
                ) { Text("ホームへ", color = Stone400) }
            }
        }

        item {
            Text("問題別の結果", color = Stone500, fontSize = 12.sp)
        }

        // ----- Per-question results -----
        items(r.details) { entry ->
            ResultRow(entry)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ResultRow(entry: SessionLogEntry) {
    SectionCard(accent = judgementColor(entry.judgement)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.judgement, color = judgementColor(entry.judgement), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Text(if (entry.judgement == "—") "—" else "${entry.score}", color = Stone400, fontSize = 13.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text(entry.jp, color = Stone100, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("あなた: ${entry.userAnswer}", style = MonoStyle.copy(fontSize = 13.sp), color = Stone400)
            if (entry.judgement != "○") {
                Spacer(Modifier.height(2.dp))
                Text("模範: ${entry.modelAnswer}", style = MonoStyle.copy(fontSize = 13.sp), color = Amber500)
            }
        }
    }
}

@Composable
private fun StatBig(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Stone100, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Stone400, fontSize = 12.sp)
    }
}

@Composable
private fun StatSmall(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Stone100, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Stone500, fontSize = 11.sp)
    }
}
