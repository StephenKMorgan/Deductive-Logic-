package com.therefore.logic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.therefore.logic.ext.VennDiagram
import com.therefore.logic.ui.theme.LocalPalette

/** Circle centres and radius for two or three circles in a [w] by [h] box. */
fun vennLayout(n: Int, w: Float, h: Float): Pair<List<Offset>, Float> =
    if (n == 2) listOf(Offset(w * 0.38f, h * 0.5f), Offset(w * 0.62f, h * 0.5f)) to minOf(w * 0.24f, h * 0.38f)
    else listOf(Offset(w * 0.39f, h * 0.38f), Offset(w * 0.61f, h * 0.38f), Offset(w * 0.5f, h * 0.63f)) to minOf(w * 0.2f, h * 0.3f)

/** The region (bit mask of circles) a point lies in; 0 is outside every circle. */
fun vennRegionAt(p: Offset, centres: List<Offset>, r: Float): Int =
    centres.foldIndexed(0) { i, m, c -> if ((p - c).getDistance() <= r) m or (1 shl i) else m }

/** Venn circles: tap a region to apply the current tool. Shaded regions are grey; X marks something there. */
@Composable
fun VennBoard(terms: List<String>, d: VennDiagram, onTap: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val measurer = rememberTextMeasurer()
    val n = terms.size
    Canvas(
        modifier.fillMaxWidth().height(if (n == 2) 220.dp else 300.dp)
            .pointerInput(n) {
                detectTapGestures { o ->
                    val (c, r) = vennLayout(n, size.width.toFloat(), size.height.toFloat())
                    val region = vennRegionAt(o, c, r)
                    if (region != 0) onTap(region)
                }
            }
            .semantics {
                contentDescription = "Venn diagram of ${terms.joinToString()}. Shaded: ${d.shaded.size} regions, X's: ${d.xs.size}"
            },
    ) {
        val (centres, r) = vennLayout(n, size.width, size.height)
        fun circle(i: Int) = Path().apply { addOval(Rect(centres[i], r)) }
        fun regionPath(mask: Int): Path {
            var path: Path? = null
            for (i in 0 until n) if (mask and (1 shl i) != 0) path = path?.let { Path.combine(PathOperation.Intersect, it, circle(i)) } ?: circle(i)
            var out = path ?: Path()
            for (i in 0 until n) if (mask and (1 shl i) == 0) out = Path.combine(PathOperation.Difference, out, circle(i))
            return out
        }
        for (m in d.shaded) drawPath(regionPath(m), p.ink.copy(alpha = 0.28f))
        for (i in 0 until n) drawCircle(p.accent, r, centres[i], style = Stroke(2.5.dp.toPx()))
        // Term labels outside each circle.
        val label = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.accent)
        terms.forEachIndexed { i, t ->
            val tl = measurer.measure(t, label)
            val dir = when {
                n == 2 -> if (i == 0) Offset(-1f, -0.8f) else Offset(1f, -0.8f)
                i == 0 -> Offset(-1f, -1f)
                i == 1 -> Offset(1f, -1f)
                else -> Offset(-1.1f, 0.9f)
            }
            // Just outside the circle, clear of its outline.
            val at = centres[i] + Offset(dir.x * r * 0.85f, dir.y * r * 1.12f)
            drawText(tl, topLeft = at - Offset(tl.size.width / 2f, tl.size.height / 2f))
        }
        // X marks, placed at the middle of each region (found by sampling).
        val xStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.bad)
        for (m in d.xs) {
            var sx = 0f; var sy = 0f; var k = 0
            val box = Size(size.width, size.height)
            for (gx in 0 until 60) for (gy in 0 until 60) {
                val pt = Offset(box.width * gx / 60f, box.height * gy / 60f)
                if (vennRegionAt(pt, centres, r) == m) { sx += pt.x; sy += pt.y; k++ }
            }
            if (k == 0) continue
            val xt = measurer.measure("X", xStyle)
            drawText(xt, topLeft = Offset(sx / k, sy / k) - Offset(xt.size.width / 2f, xt.size.height / 2f))
        }
    }
}
