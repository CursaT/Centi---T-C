package com.centi.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/** Space between stacked segment cards. The "joint" between them is drawn into this gap. */
val SegmentGap = 12.dp

/** The Centi logo: a green centipede curled into a C. */
@Composable
fun CentipedeLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = s * 0.46f
        val cy = s * 0.54f
        val radius = s * 0.30f
        val count = 12
        val startDeg = -50f
        val endDeg = -310f

        // Draw tail first so the head ends up on top.
        for (i in count - 1 downTo 0) {
            val t = i / (count - 1f)
            val a = (startDeg + (endDeg - startDeg) * t) * (PI.toFloat() / 180f)
            val dx = cos(a)
            val dy = sin(a)
            val px = cx + dx * radius
            val py = cy + dy * radius
            val segR = if (i == 0) s * 0.10f else s * (0.088f - 0.028f * t)
            val color = lerp(CentiGreenLight, CentiGreenDeep, t)
            val tx = -dy
            val ty = dx
            val legLen = s * 0.075f

            for (side in intArrayOf(-1, 1)) {
                val from = Offset(px + dx * segR * 0.5f, py + dy * segR * 0.5f)
                val to = Offset(
                    px + dx * (segR + legLen) + tx * side * legLen * 0.8f,
                    py + dy * (segR + legLen) + ty * side * legLen * 0.8f
                )
                drawLine(color, from, to, strokeWidth = s * 0.026f, cap = StrokeCap.Round)
            }
            drawCircle(color = color, radius = segR, center = Offset(px, py))
        }

        // Antennae on the head
        val ha = startDeg * (PI.toFloat() / 180f)
        val hdx = cos(ha)
        val hdy = sin(ha)
        val hx = cx + hdx * radius
        val hy = cy + hdy * radius
        var bx = hdx * 0.9f + (-hdy) * 0.35f
        var by = hdy * 0.9f + hdx * 0.35f
        val len = hypot(bx, by)
        bx /= len
        by /= len
        for (rot in floatArrayOf(-0.5f, 0.4f)) {
            val c = cos(rot)
            val sn = sin(rot)
            val ax = bx * c - by * sn
            val ay = bx * sn + by * c
            val from = Offset(hx + bx * s * 0.09f, hy + by * s * 0.09f)
            val to = Offset(from.x + ax * s * 0.14f, from.y + ay * s * 0.14f)
            drawLine(CentiGreenLight, from, to, strokeWidth = s * 0.022f, cap = StrokeCap.Round)
        }
    }
}

/** Short angled legs sticking out of the left and right edges. */
fun DrawScope.drawLegs(color: Color, spacing: Dp = 40.dp, length: Dp = 7.dp) {
    val count = max(2, (size.height / spacing.toPx()).toInt())
    val len = length.toPx()
    val width = 1.8.dp.toPx()
    for (i in 0 until count) {
        val y = size.height * (i + 0.5f) / count
        drawLine(color, Offset(0f, y), Offset(-len, y + len * 0.4f), strokeWidth = width, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width, y), Offset(size.width + len, y + len * 0.4f), strokeWidth = width, cap = StrokeCap.Round)
    }
}

/** Curved body-segment lines across a wide shape (used on the banner and the Analyze button). */
fun DrawScope.drawSegmentArcs(color: Color, positions: FloatArray = floatArrayOf(0.2f, 0.36f, 0.64f, 0.8f)) {
    val w = size.width
    val h = size.height
    for (f in positions) {
        val x = w * f
        val bulge = h * 0.3f * (if (f < 0.5f) -1f else 1f)
        val path = Path().apply {
            moveTo(x, 0f)
            cubicTo(x + bulge, h * 0.3f, x + bulge, h * 0.7f, x, h)
        }
        drawPath(path, color, style = Stroke(width = 1.6.dp.toPx()))
    }
}

/** A rounded card with a fill, a colored border, little legs on both sides, and optionally a joint below it. */
fun Modifier.segmentBody(
    fill: Color,
    stroke: Color,
    radius: Dp = 20.dp,
    legs: Boolean = true,
    joint: Boolean = false
): Modifier = this.drawBehind {
    val r = radius.toPx()
    val w = size.width
    val h = size.height

    if (legs) drawLegs(stroke)

    if (joint) {
        val gap = SegmentGap.toPx()
        val thick = 3.dp.toPx()
        drawLine(stroke, Offset(w * 0.3f, h), Offset(w * 0.3f, h + gap), strokeWidth = thick, cap = StrokeCap.Round)
        drawLine(stroke, Offset(w * 0.7f, h), Offset(w * 0.7f, h + gap), strokeWidth = thick, cap = StrokeCap.Round)
        drawLine(stroke, Offset(w * 0.3f, h + gap / 2f), Offset(w * 0.7f, h + gap / 2f), strokeWidth = thick, cap = StrokeCap.Round)
    }

    drawRoundRect(color = fill, size = size, cornerRadius = CornerRadius(r, r))
    drawRoundRect(color = stroke, size = size, cornerRadius = CornerRadius(r, r), style = Stroke(width = 1.5.dp.toPx()))
}

/** The big text box drawn as a stack of body segments, each with a leg on both sides. */
fun Modifier.segmentedField(
    fill: Color,
    stroke: Color,
    segmentHeight: Dp = 56.dp,
    gap: Dp = 4.dp,
    radius: Dp = 18.dp
): Modifier = this.drawBehind {
    val w = size.width
    val g = gap.toPx()
    val target = segmentHeight.toPx()
    val n = max(1, ((size.height + g) / (target + g)).toInt())
    val segH = (size.height - g * (n - 1)) / n
    val r = radius.toPx()
    val legLen = 7.dp.toPx()
    val legWidth = 2.dp.toPx()

    for (i in 0 until n) {
        val top = i * (segH + g)
        val mid = top + segH / 2f
        drawLine(stroke, Offset(0f, mid), Offset(-legLen, mid + legLen * 0.4f), strokeWidth = legWidth, cap = StrokeCap.Round)
        drawLine(stroke, Offset(w, mid), Offset(w + legLen, mid + legLen * 0.4f), strokeWidth = legWidth, cap = StrokeCap.Round)
        drawRoundRect(color = fill, topLeft = Offset(0f, top), size = Size(w, segH), cornerRadius = CornerRadius(r, r))
        drawRoundRect(
            color = stroke,
            topLeft = Offset(0f, top),
            size = Size(w, segH),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.8.dp.toPx())
        )
    }

    // Little feelers above and below the whole stack
    val tick = 7.dp.toPx()
    for (f in floatArrayOf(0.2f, 0.8f)) {
        drawLine(stroke, Offset(w * f, 0f), Offset(w * f, -tick), strokeWidth = legWidth, cap = StrokeCap.Round)
        drawLine(stroke, Offset(w * f, size.height), Offset(w * f, size.height + tick), strokeWidth = legWidth, cap = StrokeCap.Round)
    }
}
