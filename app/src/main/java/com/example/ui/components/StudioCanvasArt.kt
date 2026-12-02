package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.MotionThemeSpec
import com.example.data.OpeningStyleSpec
import com.example.data.StudioThemeSpec
import kotlin.math.*

@Composable
fun rememberDecodedBitmap(path: String?): ImageBitmap? {
    var bmp by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        bmp = if (path.isNullOrBlank()) null else {
            runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, opts)
                var sample = 1
                while (opts.outWidth / sample > 1280 || opts.outHeight / sample > 1280) {
                    sample *= 2
                }
                val decOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val raw: Bitmap? = BitmapFactory.decodeFile(path, decOpts)
                raw?.asImageBitmap()
            }.getOrNull()
        }
    }
    return bmp
}

fun easeOutCubic(v: Float): Float {
    val c = v.coerceIn(0f, 1f)
    return 1f - (1f - c).pow(3)
}

fun seededRnd(i: Int): Float {
    val v = sin(i * 127.1) * 43758.5453
    return (v - floor(v)).toFloat()
}

fun DrawScope.drawStudioThemeBackground(theme: StudioThemeSpec, t: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(listOf(theme.bg, theme.bg2)),
        size = size
    )
    when (theme.artKey) {
        "wave", "pwav", "dwav", "laut" -> {
            for (layer in 0..2) {
                val path = Path().apply {
                    moveTo(0f, h)
                    val baseY = h * (0.74f + layer * 0.08f)
                    val amp = h * (0.045f - layer * 0.008f)
                    var x = 0f
                    while (x <= w + 12f) {
                        val y = baseY + sin(x * 0.008f + layer * 1.9f + t * 0.5f) * amp
                        lineTo(x, y)
                        x += 12f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, theme.accent.copy(alpha = 0.22f + layer * 0.14f))
            }
        }
        "mount", "salju", "danau", "fajar" -> {
            for (layer in 0..2) {
                val path = Path().apply {
                    moveTo(0f, h)
                    val baseY = h * (0.68f + layer * 0.1f)
                    val amp = h * (0.16f - layer * 0.03f)
                    var x = 0f
                    while (x <= w + 16f) {
                        val tri = abs(((x / (w * 0.25f) + layer * 0.7f) % 2f) - 1f)
                        lineTo(x, baseY - amp * tri)
                        x += 16f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, theme.bg2.copy(alpha = 0.65f + layer * 0.12f))
            }
        }
        "star", "bukitb", "gurun", "kota" -> {
            for (i in 0 until 75) {
                val sx = seededRnd(i) * w
                val sy = seededRnd(i + 500) * h * 0.85f
                val r = (seededRnd(i + 900) * 1.8f + 0.6f) * (w / 640f)
                drawCircle(Color.White.copy(alpha = 0.35f + 0.55f * seededRnd(i + 9)), r, Offset(sx, sy))
            }
            if (theme.artKey == "kota") {
                var x = 0f
                var idx = 0
                while (x < w) {
                    val bw = w * 0.055f
                    val bh = h * (0.15f + 0.25f * seededRnd(idx * 17))
                    drawRect(Color(0xFF0A1128), Offset(x, h - bh), Size(bw - 2f, bh))
                    x += bw
                    idx++
                }
            } else {
                drawCircle(Color(0xFFFDF6D8), w * 0.045f, Offset(w * 0.84f, h * 0.22f))
            }
        }
        "aur", "mist" -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(theme.accent.copy(alpha = 0.4f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.25f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.78f, h * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(theme.bg2.copy(alpha = 0.5f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.85f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.22f, h * 0.85f)
            )
        }
        "circ", "boke", "rain", "ring" -> {
            for (i in 0 until 8) {
                val cx = seededRnd(i + 11) * w
                val cy = seededRnd(i + 77) * h
                val r = w * (0.04f + seededRnd(i + 33) * 0.09f)
                if (theme.artKey == "ring") {
                    drawCircle(theme.accent.copy(alpha = 0.25f), r * 1.8f, Offset(w * 0.85f, h * 0.2f), style = Stroke(2f))
                } else {
                    drawCircle(theme.accent.copy(alpha = 0.16f + 0.08f * (i % 3)), r, Offset(cx, cy))
                }
            }
        }
        "grid", "chk", "hexa" -> {
            val step = w / 12f
            for (gx in 0..12) {
                drawLine(theme.ink.copy(alpha = 0.08f), Offset(gx * step, 0f), Offset(gx * step, h), 1f)
            }
            for (gy in 0..7) {
                drawLine(theme.ink.copy(alpha = 0.08f), Offset(0f, gy * step), Offset(w, gy * step), 1f)
            }
        }
        "sun", "pantai", "senja", "laguna" -> {
            drawCircle(theme.accent.copy(alpha = 0.45f), w * 0.14f, Offset(w * 0.75f, h * 0.42f))
            drawCircle(theme.accent.copy(alpha = 0.75f), w * 0.08f, Offset(w * 0.75f, h * 0.42f))
        }
        "hill", "padang", "sawah", "teh", "lav", "dune", "pinus", "musim", "pinsal" -> {
            for (layer in 0..2) {
                val path = Path().apply {
                    moveTo(0f, h)
                    val by = h * (0.76f + layer * 0.08f)
                    var x = 0f
                    while (x <= w + 12f) {
                        lineTo(x, by + sin(x * 0.007f + layer * 1.4f) * h * 0.04f)
                        x += 12f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, theme.accent.copy(alpha = 0.18f + layer * 0.12f))
            }
        }
        "line", "dot", "tri", "topo", "strp", "paper" -> {
            for (i in -3..10) {
                drawLine(
                    theme.accent.copy(alpha = 0.14f),
                    Offset(i * w * 0.12f, h),
                    Offset(i * w * 0.12f + h * 0.5f, 0f),
                    2f
                )
            }
        }
    }
}

fun DrawScope.drawOpeningArt(op: OpeningStyleSpec, t: Float, montageBitmaps: List<ImageBitmap>) {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(op.c1, op.c2)), size = size)

    if (op.family == "mont" && montageBitmaps.isNotEmpty()) {
        val idx = ((t / 0.48f).toInt()) % montageBitmaps.size
        val bmp = montageBitmaps[idx]
        drawImage(
            image = bmp,
            dstSize = androidx.compose.ui.unit.IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)),
            alpha = 0.72f
        )
        drawRect(op.c1.copy(alpha = 0.45f), size = size)
    }

    val e = easeOutCubic(t / 1.1f)
    when (op.family) {
        "wipe" -> {
            drawRect(op.accent, Offset.Zero, Size(w * 0.12f * e, h))
            drawRect(op.sub, Offset(w * 0.12f * e, 0f), Size(6f, h))
            drawRect(op.accent, Offset(w * 0.16f, h * 0.86f), Size(w * 0.35f * e, 4f))
        }
        "circle", "tornado", "hud" -> {
            for (i in 0..4) {
                val r = ((t * 95f + i * 70f) % (w * 0.48f)) + 16f
                drawCircle(
                    color = (if (i % 2 == 0) op.accent else op.sub).copy(alpha = (1f - r / (w * 0.5f)).coerceIn(0f, 0.7f)),
                    radius = r,
                    center = Offset(w / 2f, h / 2f),
                    style = Stroke(width = 3f)
                )
            }
        }
        "hero", "mont" -> {
            rotate(t * 8f, pivot = Offset(w / 2f, h / 2f)) {
                for (i in 0 until 12 step 2) {
                    val a1 = (i * 30f) * PI.toFloat() / 180f
                    val a2 = ((i + 1) * 30f) * PI.toFloat() / 180f
                    val path = Path().apply {
                        moveTo(w / 2f, h / 2f)
                        lineTo(w / 2f + cos(a1) * w, h / 2f + sin(a1) * w)
                        lineTo(w / 2f + cos(a2) * w, h / 2f + sin(a2) * w)
                        close()
                    }
                    drawPath(path, op.accent.copy(alpha = 0.12f * e))
                }
            }
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, op.sub.copy(alpha = 0.8f), Color.Transparent)),
                topLeft = Offset(0f, h / 2f - 2f),
                size = Size(w, 4f)
            )
            // Letterbox cinematic bars
            drawRect(Color.Black, Offset.Zero, Size(w, h * 0.08f * e))
            drawRect(Color.Black, Offset(0f, h - h * 0.08f * e), Size(w, h * 0.08f * e))
        }
        "curtain" -> {
            val cw = w * 0.5f * (1f - easeOutCubic((t - 0.2f) / 1.4f))
            drawRect(op.accent.copy(alpha = 0.9f), Offset.Zero, Size(cw, h))
            drawRect(op.accent.copy(alpha = 0.9f), Offset(w - cw, 0f), Size(cw, h))
        }
        "frame" -> {
            val m = w * 0.045f
            drawRect(op.sub, Offset(m, m), Size(w - 2 * m, h - 2 * m), style = Stroke(width = 4f))
        }
        else -> {
            for (i in 0 until 32) {
                val px = seededRnd(i) * w
                val py = ((h - ((t * (40f + seededRnd(i + 9) * 80f) + seededRnd(i + 50) * h) % h)))
                drawCircle(
                    color = (if (i % 2 == 0) op.accent else op.sub).copy(alpha = 0.65f),
                    radius = 2f + seededRnd(i + 3) * 4f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

fun DrawScope.drawMotionThemeArt(theme: MotionThemeSpec, t: Float, speed: Float) {
    val tt = t * speed
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(theme.sky), size = size)

    when (theme.kind) {
        "rain", "storm", "city_rain" -> {
            for (i in 0 until 60) {
                val rx = seededRnd(i) * w
                val ry = (seededRnd(i + 40) * h + tt * 420f) % h
                drawLine(Color.White.copy(alpha = 0.35f), Offset(rx, ry), Offset(rx - 8f, ry + 20f), 1.5f)
            }
        }
        "snow", "snow_night", "firefly", "stars", "aurora" -> {
            for (i in 0 until 70) {
                val sx = (seededRnd(i) * w + sin(tt + i) * 14f).coerceIn(0f, w)
                val sy = (seededRnd(i + 90) * h + tt * 32f) % h
                val col = if (theme.kind == "firefly") Color(0xFFD8FF7A) else Color.White
                drawCircle(col.copy(alpha = 0.5f + 0.4f * sin(tt * 2f + i)), 2.5f, Offset(sx, sy))
            }
        }
        "hud", "orbit", "rings" -> {
            for (i in 1..4) {
                rotate(tt * (25f - i * 8f), pivot = Offset(w / 2f, h / 2f)) {
                    drawCircle(
                        Color(0xFF5EC8FF).copy(alpha = 0.55f),
                        radius = h * (0.1f + i * 0.08f),
                        center = Offset(w / 2f, h / 2f),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
        "chart" -> {
            val cols = 7
            val bw = w * 0.07f
            val gap = w * 0.03f
            val startX = (w - (cols * bw + (cols - 1) * gap)) / 2f
            for (i in 0 until cols) {
                val grow = easeOutCubic((tt - i * 0.25f) / 0.7f)
                val bh = h * (0.18f + i * 0.065f) * grow
                drawRect(Color(0xFF2563EB), Offset(startX + i * (bw + gap), h * 0.85f - bh), Size(bw, bh))
            }
        }
        "eq" -> {
            val bars = 18
            val bw = w / (bars * 1.5f)
            for (i in 0 until bars) {
                val amp = 0.2f + 0.45f * abs(sin(tt * 5f + i * 0.6f))
                val bh = h * amp
                drawRect(
                    color = if (i % 2 == 0) Color(0xFFFF4FD8) else Color(0xFF4CC9F0),
                    topLeft = Offset(w * 0.1f + i * bw * 1.25f, h * 0.82f - bh),
                    size = Size(bw, bh)
                )
            }
        }
        else -> {
            for (layer in 0..2) {
                val path = Path().apply {
                    moveTo(0f, h)
                    val by = h * (0.68f + layer * 0.09f)
                    var x = 0f
                    while (x <= w + 12f) {
                        lineTo(x, by + sin(x * 0.008f + tt * (0.9f + layer * 0.3f) + layer) * h * 0.045f)
                        x += 12f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = 0.14f + layer * 0.08f))
            }
        }
    }
}
