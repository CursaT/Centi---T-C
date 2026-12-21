package com.centi.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.centi.app.model.Risk
import com.centi.app.model.Severity

// ---- Palette -------------------------------------------------------------

val CentiGreen = Color(0xFF3DDC57)
val CentiGreenLight = Color(0xFF9DFF70)
val CentiGreenDeep = Color(0xFF1F9A3B)

val NavyTop = Color(0xFF161B2E)
val NavyBottom = Color(0xFF0A0C13)
val TextPrimary = Color(0xFFECEFF4)
val TextMuted = Color(0xFF9AA0B5)

val RiskGreen = Color(0xFF2FBF4F)
val RiskAmber = Color(0xFFE08A1E)
val RiskRed = Color(0xFFD13B3B)

/** Fill and border for a segment card, plus the color of its badge. */
class Tone(val fill: Color, val border: Color, val badge: Color)

fun severityTone(severity: Severity): Tone = when (severity) {
    Severity.HIGH -> Tone(Color(0xFF3A1717), Color(0xFFB8403A), RiskRed)
    Severity.MEDIUM -> Tone(Color(0xFF3A2812), Color(0xFFB87420), RiskAmber)
    Severity.LOW -> Tone(Color(0xFF10301F), Color(0xFF2E9E48), RiskGreen)
}

fun riskTone(risk: Risk): Tone = when (risk) {
    Risk.RED -> severityTone(Severity.HIGH)
    Risk.YELLOW -> severityTone(Severity.MEDIUM)
    Risk.GREEN -> severityTone(Severity.LOW)
}

val GreenTone = Tone(Color(0xFF10301F), Color(0xFF2E9E48), RiskGreen)

fun severityColor(severity: Severity): Color = severityTone(severity).badge

// ---- Building blocks -------------------------------------------------------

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

/** A tinted, bordered card with centipede legs. Pass onClick to make it tappable. */
@Composable
fun SegmentCard(
    tone: Tone,
    modifier: Modifier = Modifier,
    joint: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .segmentBody(fill = tone.fill, stroke = tone.border, joint = joint)
            .then(
                if (onClick != null) {
                    Modifier.clip(shape).clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(16.dp),
        content = content
    )
}

/** Dark pill with a green outline and an icon, for the quick actions above the text box. */
@Composable
fun CentiChip(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF10281A))
            .border(1.dp, CentiGreen.copy(alpha = 0.55f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CentiGreenLight,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

/** Full-width pill button drawn like a centipede body. Green when filled, outlined when secondary. */
@Composable
fun CentipedeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    outlined: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    val textColor = when {
        !enabled -> Color(0xFF6B7085)
        outlined -> CentiGreen
        else -> Color.White
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .then(
                when {
                    !enabled -> Modifier.background(Color(0xFF262A38))
                    outlined -> Modifier.border(1.5.dp, CentiGreen, shape)
                    else -> Modifier.background(
                        Brush.verticalGradient(listOf(Color(0xFF4AD35F), Color(0xFF168A33)))
                    )
                }
            )
            .drawBehind {
                if (enabled) {
                    drawSegmentArcs(
                        if (outlined) CentiGreen.copy(alpha = 0.3f) else Color(0xFF0B4A1C).copy(alpha = 0.55f)
                    )
                }
            }
            .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun Disclaimer(modifier: Modifier = Modifier) {
    Text(
        text = "Centi is an AI tool, not a lawyer. It can miss things or get things wrong, so don't treat it as legal advice. " +
            "With a free Google key, Google may use what you paste to improve its products, so only paste public terms and policies.",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        modifier = modifier
    )
}
