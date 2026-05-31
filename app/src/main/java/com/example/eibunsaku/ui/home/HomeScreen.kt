package com.example.eibunsaku.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eibunsaku.data.CATEGORIES
import com.example.eibunsaku.data.ProblemRepository
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.components.SectionCard
import com.example.eibunsaku.ui.theme.Amber500
import com.example.eibunsaku.ui.theme.Stone100
import com.example.eibunsaku.ui.theme.Stone400
import com.example.eibunsaku.ui.theme.Stone500
import com.example.eibunsaku.ui.theme.Stone950

@Composable
fun HomeScreen(
    appViewModel: AppViewModel,
    onStartQuiz: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val history by appViewModel.history.collectAsStateWithLifecycle()
    val counts = remember { CATEGORIES.associate { it.id to ProblemRepository.countByCategory(it.id) } }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // ----- Header -----
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            Column {
                Text(
                    "瞬間英作文",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Stone100,
                )
                Text(
                    "Plant Engineer's Drill · 330 Questions",
                    color = Amber500,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        // ----- Random drill section -----
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            SectionCard(accent = Amber500) {
                Column(Modifier.padding(16.dp)) {
                    Text("⚡ ランダム出題", style = MaterialTheme.typography.titleLarge, color = Stone100)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "配管・機器・設計・プロセス設計・建設・調達・安全・会議・トラブル等、" +
                            "全16分野330問からランダム出題",
                        color = Stone400,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 50).forEach { n ->
                            Button(
                                onClick = { appViewModel.startRandom(n); onStartQuiz() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Stone950),
                            ) { Text("${n}問", fontWeight = FontWeight.Bold) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { appViewModel.startRandom(330); onStartQuiz() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                    ) { Text("全330問", color = Amber500, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // ----- History link (only when there's history) -----
        if (history.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                TextButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("学習履歴を見る (${history.size}件) →", color = Amber500)
                }
            }
        }

        // ----- Category section header -----
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            Column {
                Spacer(Modifier.height(8.dp))
                Text("分野別練習", style = MaterialTheme.typography.titleLarge, color = Stone100)
                Text("タップでそのカテゴリから10問", color = Stone500, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
            }
        }

        // ----- Category grid -----
        items(CATEGORIES) { category ->
            Card(
                onClick = { appViewModel.startCategory(category.id); onStartQuiz() },
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = Stone950),
                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.eibunsaku.ui.theme.Stone800),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        category.label,
                        color = Stone100,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${counts[category.id] ?: 0}問", color = Stone500, fontSize = 12.sp)
                }
            }
        }
    }
}
