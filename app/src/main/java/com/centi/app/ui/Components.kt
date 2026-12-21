package com.centi.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.centi.app.model.Severity

val RiskGreen = Color(0xFF2E7D32)
val RiskAmber = Color(0xFFB45F06)
val RiskRed = Color(0xFFC62828)

fun severityColor(severity: Severity): Color = when (severity) {
    Severity.HIGH -> RiskRed
    Severity.MEDIUM -> RiskAmber
    Severity.LOW -> RiskGreen
}

/** A small rounded label, used for severity and counts. */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun Disclaimer(modifier: Modifier = Modifier) {
    Text(
        text = "Centi is an AI tool, not a lawyer. It can miss things or get things wrong, so don't treat it as legal advice. " +
            "With a free Google key, Google may use what you paste to improve its products, so only paste public terms and policies.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        modifier = modifier
    )
}
