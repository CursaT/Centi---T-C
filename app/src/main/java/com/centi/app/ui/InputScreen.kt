package com.centi.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val LOADING_MESSAGES = listOf(
    "Scanning for sneaky billing traps\u2026",
    "Translating corporate legalese\u2026",
    "Checking if they own your soul\u2026",
    "Hunting for the cancel button they hid\u2026",
    "Counting how many times it says \"perpetual\"\u2026",
    "Looking for where they sell your data\u2026",
    "Reading the part nobody reads\u2026",
    "Asking the fine print to speak up\u2026"
)

private val FieldFill = Color(0xFF0F2318)
private val FieldStroke = Color(0xFF2FA34A)

@Composable
fun InputScreen(
    text: String,
    loading: Boolean,
    scanning: Boolean,
    hasKey: Boolean,
    error: String?,
    onTextChange: (String) -> Unit,
    onPaste: () -> Unit,
    onScan: () -> Unit,
    onSample: () -> Unit,
    onAnalyze: () -> Unit,
    onClear: () -> Unit,
    onCancel: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val focus: FocusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Read the fine print before you sign your soul away.",
            style = MaterialTheme.typography.titleMedium,
            fontStyle = FontStyle.Italic,
            color = TextMuted
        )

        if (!hasKey) {
            KeyNudge(onOpenSettings)
        }

        if (loading) {
            LoadingPanel()
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CentiChip(ClipboardIcon, "Paste", onPaste)
                CentiChip(CameraIcon, "Scan photo", onScan)
                CentiChip(HookIcon, "Sample trap", onSample)
            }

            if (scanning) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = CentiGreen,
                    trackColor = Color(0xFF1B2A20)
                )
            }

            SegmentedTextBox(text = text, onTextChange = onTextChange)

            if (text.isNotEmpty()) {
                Text(
                    text = "${text.length} characters",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }

        if (error != null) {
            ErrorCard(error)
        }

        CentipedeButton(
            text = if (loading) "Reading the fine print\u2026" else "Analyze Fine Print",
            enabled = text.isNotBlank(),
            loading = loading,
            onClick = {
                if (!loading) {
                    focus.clearFocus()
                    onAnalyze()
                }
            }
        )

        if (loading) {
            TextButton(onClick = onCancel, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Cancel", color = TextMuted)
            }
        } else if (text.isNotEmpty()) {
            TextButton(onClick = onClear, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear", color = TextMuted)
            }
        }

        Disclaimer(modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
    }
}

/** The text box, drawn as a stack of centipede body segments. */
@Composable
private fun SegmentedTextBox(text: String, onTextChange: (String) -> Unit) {
    val style = TextStyle(color = TextPrimary, fontSize = 16.sp, lineHeight = 24.sp)
    BasicTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier
            .fillMaxWidth()
            .segmentedField(fill = FieldFill, stroke = FieldStroke)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        textStyle = style,
        cursorBrush = SolidColor(CentiGreen),
        minLines = 8,
        maxLines = 8,
        decorationBox = { inner ->
            Box {
                if (text.isEmpty()) {
                    Text(
                        text = "Paste terms & conditions here, or share text to Centi from another app",
                        style = style,
                        color = TextMuted
                    )
                }
                inner()
            }
        }
    )
}

@Composable
private fun KeyNudge(onOpenSettings: () -> Unit) {
    SegmentCard(tone = GreenTone) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Add your free Google key in Settings to get started.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOpenSettings) { Text("Add key", color = CentiGreen) }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    SegmentCard(tone = severityTone(com.centi.app.model.Severity.HIGH)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFFF8A80)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

/** A pulsing centipede and a joke that changes every two seconds. */
@Composable
private fun LoadingPanel() {
    var index by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            index = (index + 1) % LOADING_MESSAGES.size
        }
    }

    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    SegmentCard(tone = GreenTone, modifier = Modifier.padding(vertical = 4.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CentipedeLogo(modifier = Modifier.size(104.dp).scale(pulse))

            Crossfade(targetState = index, label = "loadingMessage") { i ->
                Text(
                    text = LOADING_MESSAGES[i],
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = TextPrimary
                )
            }

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = CentiGreen,
                trackColor = Color(0xFF1B2A20)
            )
        }
    }
}
