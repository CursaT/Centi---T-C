package com.centi.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.centi.app.model.Analysis
import com.centi.app.model.RedFlag
import com.centi.app.model.Risk

@Composable
fun ResultScreen(analysis: Analysis, onScanAnother: () -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        RiskBanner(analysis)
        TldrCard(analysis.tldr, riskTone(analysis.overallRisk))
        FlagsSection(analysis.redFlags)

        CentipedeButton(text = "Scan Another", onClick = onScanAnother, outlined = true)

        Disclaimer(modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
    }
}

@Composable
private fun RiskBanner(analysis: Analysis) {
    val (top, bottom, legs) = when (analysis.overallRisk) {
        Risk.GREEN -> Triple(Color(0xFF3BCB5A), Color(0xFF1B8F3A), Color(0xFF1E9440))
        Risk.YELLOW -> Triple(Color(0xFFF29B33), Color(0xFFC96A18), Color(0xFFC96A18))
        Risk.RED -> Triple(Color(0xFFE24A42), Color(0xFFA82222), Color(0xFFB02A25))
    }
    val label = when (analysis.overallRisk) {
        Risk.GREEN -> "SAFE"
        Risk.YELLOW -> "CAUTION"
        Risk.RED -> "DANGER"
    }
    val icon = when (analysis.overallRisk) {
        Risk.GREEN -> Icons.Default.CheckCircle
        Risk.YELLOW -> Icons.Default.Warning
        Risk.RED -> Icons.Default.Close
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLegs(legs, spacing = 36.dp, length = 8.dp)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(top, bottom)),
                    size = size,
                    cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                )
                drawSegmentArcs(
                    color = Color.Black.copy(alpha = 0.18f),
                    positions = floatArrayOf(0.18f, 0.38f, 0.62f, 0.82f)
                )
            }
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
        Text(
            text = analysis.headline,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (analysis.wasTruncated) {
            Text(
                text = "This document was very long, so only the first part was scanned.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun TldrCard(items: List<String>, tone: Tone) {
    SegmentCard(tone = tone) {
        Text(
            text = "TL;DR",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (items.isEmpty()) {
            Text(
                text = "Nothing to summarize.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        items.forEach { item ->
            Row(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "\u2022",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    modifier = Modifier.width(18.dp)
                )
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FlagsSection(flags: List<RedFlag>) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Red Flags Found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(10.dp))
            Pill(text = flags.size.toString(), color = if (flags.isEmpty()) RiskGreen else RiskRed)
        }

        if (flags.isEmpty()) {
            SegmentCard(tone = GreenTone) {
                Text(
                    text = "No red flags found. Suspiciously clean, so skim it anyway.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        } else {
            Text(
                text = "Tap a flag to see the exact words.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            flags.forEachIndexed { index, flag ->
                FlagCard(flag = flag, joint = index < flags.lastIndex)
            }
        }
    }
}

@Composable
private fun FlagCard(flag: RedFlag, joint: Boolean) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val tone = severityTone(flag.severity)

    SegmentCard(tone = tone, joint = joint, onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(text = flag.severity.name, color = tone.badge)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = flag.category,
                style = MaterialTheme.typography.labelLarge,
                color = TextMuted,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = flag.clauseSummary,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "THE EXACT WORDS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = tone.badge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.3f)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        if (flag.exactQuote.isBlank()) {
                            Text(
                                text = "No quote provided.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        } else {
                            Text(
                                text = "\u201C${flag.exactQuote}\u201D",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (flag.quoteVerified) {
                                    "\u2713 Found in the text you scanned"
                                } else {
                                    "\u26A0 Couldn't match this quote to your text. Double-check it."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (flag.quoteVerified) CentiGreen else RiskAmber
                            )
                        }
                    }
                }
            }
        }
    }
}
