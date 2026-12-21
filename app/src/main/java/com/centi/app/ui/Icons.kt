package com.centi.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun strokeIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    ).build()

val ClipboardIcon: ImageVector = strokeIcon("Centi.Clipboard") {
    // Board
    moveTo(8f, 5f)
    lineTo(6f, 5f)
    lineTo(6f, 21f)
    lineTo(18f, 21f)
    lineTo(18f, 5f)
    lineTo(16f, 5f)
    // Clip
    moveTo(9f, 3f)
    lineTo(15f, 3f)
    lineTo(15f, 7f)
    lineTo(9f, 7f)
    close()
    // Text lines
    moveTo(9f, 12f)
    lineTo(15f, 12f)
    moveTo(9f, 16f)
    lineTo(15f, 16f)
}

val CameraIcon: ImageVector = strokeIcon("Centi.Camera") {
    moveTo(3f, 8f)
    lineTo(7f, 8f)
    lineTo(9f, 5f)
    lineTo(15f, 5f)
    lineTo(17f, 8f)
    lineTo(21f, 8f)
    lineTo(21f, 19f)
    lineTo(3f, 19f)
    close()
    // Lens
    moveTo(12f, 10.5f)
    arcToRelative(3.5f, 3.5f, 0f, true, true, 0f, 7f)
    arcToRelative(3.5f, 3.5f, 0f, true, true, 0f, -7f)
    close()
}

val HookIcon: ImageVector = strokeIcon("Centi.Hook") {
    moveTo(15f, 3f)
    lineTo(15f, 14f)
    arcToRelative(4.5f, 4.5f, 0f, false, true, -9f, 0f)
    lineTo(6f, 11f)
    // Barb
    moveTo(4f, 13f)
    lineTo(6f, 11f)
    lineTo(8f, 13f)
    // Eye
    moveTo(13f, 3f)
    lineTo(17f, 3f)
}
