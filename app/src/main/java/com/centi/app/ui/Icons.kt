package com.centi.app.ui

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector

/** A shield with a check mark cut out of it. Drawn by hand so we don't need the big icon pack. */
val ShieldIcon: ImageVector = materialIcon(name = "Centi.Shield") {
    materialPath(pathFillType = PathFillType.EvenOdd) {
        // Outer shield
        moveTo(12f, 1f)
        lineTo(3f, 5f)
        verticalLineToRelative(6f)
        curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9f, 12f)
        curveToRelative(5.16f, -1.26f, 9f, -6.45f, 9f, -12f)
        verticalLineTo(5f)
        close()
        // Check mark (cut out because of even-odd fill)
        moveTo(7.9f, 12.4f)
        lineTo(9.3f, 11f)
        lineTo(10.9f, 12.6f)
        lineTo(14.8f, 8.7f)
        lineTo(16.2f, 10.1f)
        lineTo(10.9f, 15.4f)
        close()
    }
}
