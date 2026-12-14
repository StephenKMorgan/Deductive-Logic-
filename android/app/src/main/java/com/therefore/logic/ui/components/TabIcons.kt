package com.therefore.logic.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Outline icons for the bottom tabs, drawn on a 24×24 grid. They're tinted by the navigation bar. */
object TabIcons {
    private fun icon(name: String, block: ImageVector.Builder.() -> Unit) =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(block).build()

    private fun ImageVector.Builder.stroke(build: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = build)

    private fun ImageVector.Builder.fill(build: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
        path(fill = SolidColor(Color.Black), pathBuilder = build)

    /** A house. */
    val Home: ImageVector = icon("Home") {
        stroke {
            moveTo(3f, 10.5f); lineTo(12f, 3f); lineTo(21f, 10.5f)
            moveTo(5.5f, 9f); lineTo(5.5f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 9f)
            moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f)
        }
    }

    /** An open book with the therefore dots above it. */
    val Learn: ImageVector = icon("Learn") {
        stroke {
            moveTo(12f, 8f); curveTo(9.5f, 6.3f, 6f, 6f, 2.5f, 6.5f); lineTo(2.5f, 19f); curveTo(6f, 18.5f, 9.5f, 18.8f, 12f, 20.5f)
            curveTo(14.5f, 18.8f, 18f, 18.5f, 21.5f, 19f); lineTo(21.5f, 6.5f); curveTo(18f, 6f, 14.5f, 6.3f, 12f, 8f)
            moveTo(12f, 8f); lineTo(12f, 20.5f)
        }
        fill {
            moveTo(12f, 1.2f); arcTo(1.2f, 1.2f, 0f, true, true, 11.99f, 1.2f); close()
            moveTo(9.2f, 4.4f); arcTo(1.1f, 1.1f, 0f, true, true, 9.19f, 4.4f); close()
            moveTo(14.8f, 4.4f); arcTo(1.1f, 1.1f, 0f, true, true, 14.79f, 4.4f); close()
        }
    }

    /** A game controller. */
    val Games: ImageVector = icon("Games") {
        stroke {
            moveTo(7f, 7f); lineTo(17f, 7f)
            curveTo(20f, 7f, 22f, 9.5f, 22f, 13f); curveTo(22f, 16.5f, 21f, 19f, 19f, 19f)
            curveTo(17f, 19f, 16f, 16.5f, 14.5f, 15.5f); lineTo(9.5f, 15.5f)
            curveTo(8f, 16.5f, 7f, 19f, 5f, 19f); curveTo(3f, 19f, 2f, 16.5f, 2f, 13f)
            curveTo(2f, 9.5f, 4f, 7f, 7f, 7f); close()
            moveTo(7f, 10f); lineTo(7f, 13.5f); moveTo(5.25f, 11.75f); lineTo(8.75f, 11.75f)
        }
        fill {
            moveTo(16.2f, 10.6f); arcTo(1.1f, 1.1f, 0f, true, true, 16.19f, 10.6f); close()
            moveTo(18.2f, 12.8f); arcTo(1.1f, 1.1f, 0f, true, true, 18.19f, 12.8f); close()
        }
    }
}
