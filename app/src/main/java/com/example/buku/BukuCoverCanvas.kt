package com.example.buku

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.rememberDecodedBitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders any of the 100 Book Cover Themes (A1–A25, F1–F25, D1–D25, M1–M25),
 * all 35 decorative line geometries, icon badge, spine shadow, and typography.
 */
@Composable
fun BookCoverCanvas(
    book: BookItem,
    coverIdOverride: String? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val coverId = (coverIdOverride ?: book.coverId).ifBlank { "A1" }
    val kind = BookKind.fromId(book.kindId)
    val pal = BukuCatalogs.paletteFor(coverId)
    val cfg = book.coverConfig

    val bgCol = parseHex(cfg.customBgHex, pal.bg)
    val acCol = parseHex(cfg.customAccentHex, pal.accent)
    val txCol = parseHex(cfg.customTextHex, pal.text)
    val secCol = pal.secondary

    val kChar = coverId.firstOrNull()?.uppercaseChar() ?: 'A'
    val numIdx = ((coverId.drop(1).toIntOrNull() ?: 1) - 1).coerceAtLeast(0)
    val variant = numIdx % 5
    val lineIdx = cfg.lineStyle ?: if (kChar == 'M') 0 else 1

    Box(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .background(bgCol)
            .border(
                1.dp,
                Color(0xFF0F172A).copy(alpha = 0.14f),
                RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Theme background art
            when (kChar) {
                'D' -> drawDesignGraphicBg(variant, bgCol, acCol, secCol)
                'F' -> drawPhotoArtBg(variant, numIdx, bgCol, acCol, secCol)
                'M' -> drawModernArtBg(BukuCatalogs.modernDesignIndex(coverId), bgCol, acCol, secCol, pal.alt)
                else -> drawAnimatedStyleBg(variant, bgCol, acCol, secCol)
            }

            // White text card band for D0 (l0) or P2
            if ((kChar == 'D' && variant == 0) || (kChar == 'F' && variant == 2)) {
                if (kChar == 'D') {
                    drawRect(Color.White, Offset(0f, h * 0.56f), Size(w, h * 0.44f))
                    drawRect(acCol, Offset(0f, h * 0.56f), Size(w, 3f))
                } else {
                    drawRect(Color.White.copy(alpha = 0.93f), Offset(w * 0.10f, h * 0.30f), Size(w * 0.80f, h * 0.42f))
                    drawRect(acCol, Offset(w * 0.10f, h * 0.30f), Size(w * 0.80f, 3.5f))
                }
            }

            // 35 Line Style Overlay
            if (lineIdx in 1..35) {
                val lc = parseHex(cfg.lineColorHex, acCol).copy(alpha = cfg.lineOpacity.coerceIn(0.1f, 1f))
                drawBookLineStyle(
                    style = lineIdx,
                    color = lc,
                    strokePx = (cfg.lineWidth * (w / 300f)).coerceAtLeast(1f),
                    dashMode = cfg.lineDashMode,
                    flipX = cfg.flipX,
                    flipY = cfg.flipY
                )
            }

            // Book spine gloss on left 5%
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.28f), Color.White.copy(alpha = 0.16f), Color.Transparent),
                    startX = 0f,
                    endX = w * 0.06f
                ),
                size = Size(w * 0.06f, h)
            )
        }

        // Foreground typography + icon badge
        val centered = (kChar == 'D' && variant == 1) || (kChar == 'A' && numIdx % 2 == 1) || (kChar == 'F' && (variant == 2 || variant == 3))
        val topAligned = (kChar == 'F' && variant == 4) || (kChar == 'M' && BukuCatalogs.modernDesignIndex(coverId) in listOf(0, 1, 3, 4, 5))
        val effectiveTx = when {
            kChar == 'D' && variant == 0 -> Color(0xFF1B2A41)
            kChar == 'F' && variant == 2 -> Color(0xFF1B2A41)
            kChar == 'F' && variant == 0 -> Color.White
            else -> txCol
        }

        val iconStr = cfg.customIcon.ifBlank { kind.emoji }
        val circleBg = parseHex(cfg.iconCircleHex, Color.White.copy(alpha = 0.92f))

        Column(
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = when {
                topAligned -> Arrangement.Top
                centered -> Arrangement.Center
                else -> Arrangement.Bottom
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (compact) 8.dp else 14.dp,
                    end = if (compact) 6.dp else 12.dp,
                    top = if (compact) 8.dp else 18.dp,
                    bottom = if (compact) 8.dp else 14.dp
                )
        ) {
            if (!compact) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(circleBg)
                        .border(1.5.dp, acCol, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(iconStr, fontSize = 17.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
            } else {
                Text(iconStr, fontSize = 11.sp)
            }

            Text(
                text = book.title.ifBlank { "Judul Buku" },
                color = effectiveTx,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 8.sp else 15.sp,
                lineHeight = if (compact) 9.sp else 18.sp,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .padding(vertical = if (compact) 2.dp else 5.dp)
                    .width(if (compact) 14.dp else 28.dp)
                    .height(if (compact) 1.5.dp else 2.5.dp)
                    .background(acCol)
            )

            if (!compact && book.subtitle.isNotBlank()) {
                Text(
                    text = book.subtitle,
                    color = effectiveTx.copy(alpha = 0.86f),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            val by = listOf(book.author, book.organization).filter { it.isNotBlank() }.joinToString(" · ")
            if (!compact && by.isNotBlank()) {
                Text(
                    text = by,
                    color = effectiveTx.copy(alpha = 0.78f),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Miniature preview of a decorative line style (used in the 35-style picker).
 */
@Composable
fun LineStylePreviewBox(styleIndex: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.aspectRatio(3f / 4f)) {
        drawBookLineStyle(
            style = styleIndex,
            color = Color.White,
            strokePx = (size.width / 32f).coerceAtLeast(1.5f),
            dashMode = 0,
            flipX = false,
            flipY = false
        )
    }
}

/**
 * Native Lampiran Foto Page renderer (30 Themes + up to 6 photos + Watermark).
 */
@Composable
fun LampiranPageCard(
    page: LampiranPage,
    pageIndex: Int,
    watermark: WatermarkConfig,
    book: BookItem,
    modifier: Modifier = Modifier
) {
    val th = BukuCatalogs.LAMPIRAN_THEMES.getOrElse(page.themeIndex) { BukuCatalogs.LAMPIRAN_THEMES[0] }
    val wmLogoBmp = rememberDecodedBitmap(watermark.logoUri)
    val wmText = watermark.text.ifBlank { book.organization.ifBlank { book.title } }
    val hasWatermark = watermark.mode != "none" && ((watermark.mode == "text" && wmText.isNotBlank()) || (watermark.mode == "logo" && wmLogoBmp != null))

    Surface(
        color = th.bg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, th.accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth().aspectRatio(3f / 4f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Optional corner/side accent styles
            if (th.styleCode == "sd") {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(24.dp)
                        .background(th.accent)
                        .align(Alignment.CenterStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "LAMPIRAN",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.rotate(-90f),
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (th.styleCode == "sd") 32.dp else 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 14.dp
                    )
            ) {
                Text(
                    text = "LAMPIRAN ${pageIndex + 1}",
                    color = th.accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = page.title.ifBlank { "Lampiran ${pageIndex + 1}" },
                    color = th.ink,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = 10.dp)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(th.accent)
                )

                val photos = page.photos.take(6)
                if (photos.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Belum ada foto", color = th.ink.copy(alpha = 0.45f), fontSize = 12.sp)
                    }
                } else {
                    val rows = photos.chunked(if (photos.size <= 2) 1 else 2)
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { rowPhotos ->
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPhotos.forEach { ph ->
                                    LampiranPhotoCell(
                                        photo = ph,
                                        theme = th,
                                        perPhotoWmText = if (hasWatermark && watermark.position == "f" && watermark.mode == "text") wmText else null,
                                        perPhotoWmOpacity = watermark.opacity,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(th.accent)
                    .align(Alignment.BottomCenter)
            )

            // Page-level watermark (center/bottom-right/tiled)
            if (hasWatermark && watermark.position != "f") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(watermark.opacity.coerceIn(0.05f, 0.6f))
                        .padding(14.dp),
                    contentAlignment = if (watermark.position == "b") Alignment.BottomEnd else Alignment.Center
                ) {
                    if (watermark.mode == "logo" && wmLogoBmp != null) {
                        Image(
                            bitmap = wmLogoBmp,
                            contentDescription = "Watermark",
                            modifier = Modifier
                                .size(if (watermark.position == "b") 64.dp else 130.dp)
                                .let { if (watermark.position == "c") it.rotate(-28f) else it },
                            contentScale = ContentScale.Fit
                        )
                    } else if (wmText.isNotBlank()) {
                        Text(
                            text = wmText,
                            color = th.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (watermark.position == "b") 12.sp else 24.sp,
                            modifier = if (watermark.position == "c") Modifier.rotate(-28f) else Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LampiranPhotoCell(
    photo: LampiranPhoto,
    theme: LampiranThemeSpec,
    perPhotoWmText: String?,
    perPhotoWmOpacity: Float,
    modifier: Modifier = Modifier
) {
    val bmp = rememberDecodedBitmap(photo.uriString)
    val cardBg = when (theme.styleCode) {
        "po", "tp", "sc", "fr" -> Color.White
        "fi" -> Color.Black
        else -> Color.Transparent
    }
    val roundDp: Dp = if (theme.styleCode == "rd") 16.dp else 6.dp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(roundDp))
            .background(cardBg)
            .let {
                if (theme.styleCode == "fr") it.border(2.dp, theme.accent, RoundedCornerShape(roundDp))
                else it
            }
            .padding(if (cardBg != Color.Transparent) 5.dp else 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(roundDp))
                .background(theme.ink.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = photo.caption.ifBlank { "Foto lampiran" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("📷", fontSize = 18.sp)
            }
            if (perPhotoWmText != null) {
                Text(
                    text = perPhotoWmText,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .alpha(perPhotoWmOpacity.coerceIn(0.1f, 0.7f))
                )
            }
        }
        if (photo.caption.isNotBlank()) {
            Text(
                text = photo.caption,
                color = if (cardBg == Color.White) Color(0xFF334155) else if (cardBg == Color.Black) Color(0xFFE2E8F0) else theme.ink,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}

// ---- Canvas Art Renderers ----

private fun DrawScope.drawAnimatedStyleBg(variant: Int, bg: Color, ac: Color, sec: Color) {
    val w = size.width
    val h = size.height
    when (variant) {
        0 -> drawRect(Brush.linearGradient(listOf(bg, sec, bg)), size = size)
        1 -> {
            drawCircle(sec.copy(alpha = 0.55f), w * 0.45f, Offset(w * 0.1f, h * 0.18f))
            drawCircle(ac.copy(alpha = 0.35f), w * 0.4f, Offset(w * 0.9f, h * 0.78f))
        }
        2 -> drawRect(Brush.linearGradient(listOf(bg, sec)), size = size)
        3 -> {
            drawRect(Brush.linearGradient(listOf(bg, sec)), size = size)
            drawCircle(ac.copy(alpha = 0.45f), w * 0.55f, Offset(w * 0.95f, h * 0.18f), style = Stroke(2f))
            drawCircle(ac.copy(alpha = 0.35f), w * 0.35f, Offset(w * 0.92f, h * 0.2f), style = Stroke(2f))
        }
        else -> {
            drawRect(Brush.linearGradient(listOf(bg, sec)), size = size)
            for (i in -3..12) {
                drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, i * h * 0.12f), Offset(w, i * h * 0.12f - w * 0.5f), strokeWidth = 2f)
            }
        }
    }
}

private fun DrawScope.drawDesignGraphicBg(variant: Int, bg: Color, ac: Color, sec: Color) {
    val w = size.width
    val h = size.height
    when (variant) {
        0 -> {
            drawCircle(sec, w * 0.28f, Offset(w * 0.78f, h * 0.22f))
            drawCircle(ac, w * 0.34f, Offset(w * 0.78f, h * 0.22f), style = Stroke(2.5f))
        }
        1 -> {
            drawRect(Brush.linearGradient(listOf(bg, sec)), size = size)
            drawRect(ac, Offset(w * 0.05f, h * 0.05f), Size(w * 0.9f, h * 0.9f), style = Stroke(1.5f))
        }
        2 -> {
            drawRect(ac, Offset(0f, 0f), Size(w * 0.07f, h))
            drawCircle(sec, w * 0.5f, Offset(w, 0f))
        }
        3 -> {
            val path = Path().apply {
                moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * 0.32f); lineTo(0f, h * 0.48f); close()
            }
            drawPath(path, sec)
            drawLine(ac, Offset(0f, h * 0.48f), Offset(w, h * 0.32f), strokeWidth = 3f)
        }
        else -> {
            drawRect(ac, Offset(w * 0.14f, 0f), Size(w * 0.09f, h * 0.24f))
            drawRect(sec, Offset(w * 0.28f, 0f), Size(w * 0.05f, h * 0.15f))
        }
    }
}

private fun DrawScope.drawPhotoArtBg(variant: Int, seed: Int, bg: Color, ac: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val landscapeBrush = Brush.verticalGradient(
        listOf(
            sec.copy(alpha = 0.85f),
            Color(0xFF1E3A5F + (seed * 3137) % 0x111111),
            Color(0xFF0F172A)
        )
    )
    drawRect(landscapeBrush, size = size)
    // Stylized mountain/horizon silhouette for visual richness offline
    val mPath = Path().apply {
        moveTo(0f, h * 0.65f)
        lineTo(w * 0.32f, h * 0.42f)
        lineTo(w * 0.62f, h * 0.58f)
        lineTo(w * 0.85f, h * 0.38f)
        lineTo(w, h * 0.55f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(mPath, Color.Black.copy(alpha = 0.28f))

    when (variant) {
        0 -> drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))), size = size)
        1 -> {
            drawRect(bg, Offset(0f, h * 0.58f), Size(w, h * 0.42f))
            drawRect(ac, Offset(0f, h * 0.58f), Size(w, 3f))
        }
        3 -> {
            drawRect(bg.copy(alpha = 0.74f), size = size)
            drawRect(ac, Offset(w * 0.05f, h * 0.05f), Size(w * 0.9f, h * 0.9f), style = Stroke(1.5f))
        }
        4 -> {
            drawRect(bg, Offset(0f, 0f), Size(w, h * 0.5f))
            drawRect(ac, Offset(0f, h * 0.5f), Size(w, 3f))
        }
    }
}

private fun DrawScope.drawModernArtBg(designIdx: Int, bg: Color, ac: Color, sec: Color, alt: Color) {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(bg, sec.copy(alpha = 0.25f))), size = size)
    when (designIdx) {
        0 -> { // Gelombang
            val p = Path().apply {
                moveTo(0f, h * 0.58f)
                cubicTo(w * 0.25f, h * 0.48f, w * 0.45f, h * 0.68f, w * 0.7f, h * 0.6f)
                cubicTo(w * 0.85f, h * 0.55f, w * 0.95f, h * 0.52f, w, h * 0.54f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(p, ac.copy(alpha = 0.55f))
        }
        1, 2 -> { // Berlian / Kolase lingkaran
            drawCircle(ac.copy(alpha = 0.28f), w * 0.34f, Offset(w * 0.5f, h * 0.32f))
            drawCircle(ac, w * 0.34f, Offset(w * 0.5f, h * 0.32f), style = Stroke(3f))
            drawCircle(alt, w * 0.1f, Offset(w * 0.85f, h * 0.1f))
        }
        3 -> { // Gelembung
            listOf(Triple(0.82f, 0.38f, 0.06f), Triple(0.72f, 0.54f, 0.09f), Triple(0.56f, 0.72f, 0.13f)).forEach { (rx, ry, rr) ->
                drawCircle(Color.White.copy(alpha = 0.9f), w * rr, Offset(w * rx, h * ry))
                drawCircle(ac.copy(alpha = 0.7f), w * rr * 0.8f, Offset(w * rx, h * ry))
            }
        }
        7 -> { // Chevron
            val p = Path().apply { moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * 0.26f); lineTo(w * 0.5f, h * 0.45f); lineTo(0f, h * 0.26f); close() }
            drawPath(p, ac.copy(alpha = 0.85f))
        }
        else -> { // Sutra / Lengkung / Pita
            val p = Path().apply {
                moveTo(0f, h * 0.45f); lineTo(w, h * 0.05f); lineTo(w, h * 0.22f); lineTo(0f, h * 0.62f); close()
            }
            drawPath(p, ac.copy(alpha = 0.45f))
            drawCircle(sec.copy(alpha = 0.45f), w * 0.22f, Offset(w * 0.82f, h * 0.24f), style = Stroke(3f))
        }
    }
}

/**
 * Draws any of the 35 decorative line geometries matching G[0..34] from Index.html.
 */
private fun DrawScope.drawBookLineStyle(
    style: Int,
    color: Color,
    strokePx: Float,
    dashMode: Int,
    flipX: Boolean,
    flipY: Boolean
) {
    val w = size.width
    val h = size.height
    val pe = when (dashMode) {
        1 -> PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        2 -> PathEffect.dashPathEffect(floatArrayOf(3f, 12f))
        3 -> PathEffect.dashPathEffect(floatArrayOf(20f, 7f, 4f, 7f))
        else -> null
    }
    val st = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = pe)

    scale(scaleX = if (flipX) -1f else 1f, scaleY = if (flipY) -1f else 1f, pivot = Offset(w / 2f, h / 2f)) {
        val mx = w * (16f / 300f)
        val my = h * (16f / 400f)
        when (style) {
            1 -> drawRect(color, Offset(mx, my), Size(w - 2 * mx, h - 2 * my), style = st)
            2 -> {
                drawRect(color, Offset(mx * 0.85f, my * 0.85f), Size(w - 1.7f * mx, h - 1.7f * my), style = st)
                drawRect(color, Offset(mx * 1.5f, my * 1.5f), Size(w - 3f * mx, h - 3f * my), style = st)
            }
            3 -> { // Corner brackets
                val L = w * 0.13f
                listOf(
                    Offset(mx, my) to Offset(mx + L, my), Offset(mx, my) to Offset(mx, my + L),
                    Offset(w - mx, my) to Offset(w - mx - L, my), Offset(w - mx, my) to Offset(w - mx, my + L),
                    Offset(mx, h - my) to Offset(mx + L, h - my), Offset(mx, h - my) to Offset(mx, h - my - L),
                    Offset(w - mx, h - my) to Offset(w - mx - L, h - my), Offset(w - mx, h - my) to Offset(w - mx, h - my - L)
                ).forEach { (a, b) -> drawLine(color, a, b, strokePx) }
            }
            4 -> drawRoundRect(color, Offset(mx, my), Size(w - 2 * mx, h - 2 * my), CornerRadius(w * 0.08f), style = st)
            5 -> drawRect(color, Offset(mx, my), Size(w - 2 * mx, h - 2 * my), style = Stroke(strokePx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))))
            6 -> {
                drawLine(color, Offset(w * 0.08f, h * 0.07f), Offset(w * 0.92f, h * 0.07f), strokePx)
                drawLine(color, Offset(w * 0.08f, h * 0.93f), Offset(w * 0.92f, h * 0.93f), strokePx)
            }
            7 -> {
                drawLine(color, Offset(w * 0.07f, h * 0.88f), Offset(w * 0.93f, h * 0.88f), strokePx)
                drawLine(color, Offset(w * 0.07f, h * 0.905f), Offset(w * 0.93f, h * 0.905f), strokePx)
            }
            8 -> {
                drawLine(color, Offset(w * 0.09f, h * 0.06f), Offset(w * 0.09f, h * 0.94f), strokePx)
                drawLine(color, Offset(w * 0.12f, h * 0.06f), Offset(w * 0.12f, h * 0.94f), strokePx)
            }
            9 -> drawLine(color, Offset(0f, h * 0.75f), Offset(w, h * 0.22f), strokePx)
            10, 11, 34 -> { // Waves top / bottom / double
                val baseY = if (style == 11) h * 0.87f else h * 0.12f
                val path = Path().apply {
                    moveTo(0f, baseY)
                    for (i in 0..7) {
                        val x1 = (i + 0.5f) * (w / 8f)
                        val x2 = (i + 1f) * (w / 8f)
                        val cy = baseY + (if (i % 2 == 0) -h * 0.04f else h * 0.04f)
                        quadraticTo(x1, cy, x2, baseY)
                    }
                }
                drawPath(path, color, style = st)
            }
            12 -> { // Zigzag
                val path = Path().apply {
                    moveTo(0f, h * 0.9f)
                    for (i in 1..12) {
                        lineTo(i * (w / 12f), if (i % 2 == 1) h * 0.855f else h * 0.9f)
                    }
                }
                drawPath(path, color, style = st)
            }
            13 -> { // Concentric top-right
                for (r in 1..4) drawCircle(color, w * 0.12f * r, Offset(w, 0f), style = st)
            }
            14 -> { // Concentric bottom-left
                for (r in 1..3) drawCircle(color, w * 0.15f * r, Offset(0f, h), style = st)
            }
            15 -> {
                for (k in 0..3) drawLine(color, Offset(w * (0.66f + k * 0.1f), 0f), Offset(0f, h * (0.5f + k * 0.08f)), strokePx)
            }
            19 -> {
                val p = Path().apply { moveTo(w * 0.5f, h * 0.08f); lineTo(w * 0.9f, h * 0.38f); lineTo(w * 0.1f, h * 0.38f); close() }
                drawPath(p, color, style = st)
            }
            20 -> {
                val p = Path().apply { moveTo(w * 0.5f, my); lineTo(w - mx, h * 0.5f); lineTo(w * 0.5f, h - my); lineTo(mx, h * 0.5f); close() }
                drawPath(p, color, style = st)
            }
            21 -> drawCircle(color, min(w, h) * 0.36f, Offset(w * 0.5f, h * 0.42f), style = st)
            22 -> {
                drawLine(color, Offset(w * 0.91f, h * 0.06f), Offset(w * 0.91f, h * 0.94f), strokePx)
                drawLine(color, Offset(w * 0.935f, h * 0.06f), Offset(w * 0.935f, h * 0.94f), strokePx)
            }
            25 -> { // Architectural grid
                for (k in 1..4) {
                    drawLine(color.copy(alpha = color.alpha * 0.4f), Offset(w * (k * 0.2f), 0f), Offset(w * (k * 0.2f), h), strokePx * 0.8f)
                    drawLine(color.copy(alpha = color.alpha * 0.4f), Offset(0f, h * (k * 0.2f)), Offset(w, h * (k * 0.2f)), strokePx * 0.8f)
                }
            }
            27 -> { // Hexagon
                val cx = w * 0.5f
                val cy = h * 0.38f
                val r = min(w, h) * 0.32f
                val p = Path().apply {
                    for (i in 0..5) {
                        val a = (i * 60f - 90f) * PI.toFloat() / 180f
                        val px = cx + r * cos(a)
                        val py = cy + r * sin(a)
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(p, color, style = st)
            }
            33 -> {
                drawLine(color.copy(alpha = color.alpha * 0.5f), Offset(mx, my), Offset(w - mx, h - my), strokePx)
                drawLine(color.copy(alpha = color.alpha * 0.5f), Offset(w - mx, my), Offset(mx, h - my), strokePx)
            }
            35 -> {
                drawRect(color, Offset(mx * 1.4f, my * 1.4f), Size(w - 2.8f * mx, h - 2.8f * my), style = st)
                val rDot = strokePx * 1.6f
                drawCircle(color, rDot, Offset(mx * 1.4f, my * 1.4f))
                drawCircle(color, rDot, Offset(w - mx * 1.4f, my * 1.4f))
                drawCircle(color, rDot, Offset(mx * 1.4f, h - my * 1.4f))
                drawCircle(color, rDot, Offset(w - mx * 1.4f, h - my * 1.4f))
            }
            else -> { // Clean geometric variants for remaining styles
                drawRoundRect(color, Offset(mx * 1.3f, my * 1.3f), Size(w - 2.6f * mx, h - 2.6f * my), CornerRadius(w * 0.04f), style = st)
                drawLine(color, Offset(w * 0.1f, h * 0.86f), Offset(w * 0.9f, h * 0.86f), strokePx)
            }
        }
    }
}

private fun parseHex(hex: String, fallback: Color): Color {
    if (hex.isBlank()) return fallback
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
}
