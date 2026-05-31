package com.example.eibunsaku.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.eibunsaku.ui.theme.Amber400
import com.example.eibunsaku.ui.theme.Emerald400
import com.example.eibunsaku.ui.theme.Rose400
import com.example.eibunsaku.ui.theme.Stone400
import com.example.eibunsaku.ui.theme.Stone800
import com.example.eibunsaku.ui.theme.Stone900

/** Judgement marker color: ○ green, △ amber, ✗ rose, — / skip grey. */
fun judgementColor(judgement: String): Color = when (judgement) {
    "○" -> Emerald400
    "△" -> Amber400
    "✗" -> Rose400
    else -> Stone400
}

/** Score color buckets, matching the judgement palette. */
fun scoreColor(score: Int): Color = when {
    score >= 70 -> Emerald400
    score >= 50 -> Amber400
    else -> Rose400
}

/**
 * Standard surface card with a subtle border and an optional left accent bar
 * (spec 9.3: `border-l-4`). Corners are kept small (spec 9.3).
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Stone900),
        border = BorderStroke(1.dp, Stone800),
    ) {
        if (accent != null) {
            Row(Modifier.height(IntrinsicSize.Min)) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(accent)
                )
                Box(Modifier.fillMaxWidth()) { content() }
            }
        } else {
            content()
        }
    }
}
