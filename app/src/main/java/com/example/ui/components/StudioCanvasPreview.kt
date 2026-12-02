package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.StudioField
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioLine
import com.example.viewmodel.StudioDurationHelpers
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun StudioCanvasPreview(
    state: StudioUiState,
    modifier: Modifier = Modifier
) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }
    val theme = StudioCatalogs.THEMES.getOrElse(state.themeIndex) { StudioCatalogs.THEMES[0] }
    val aspect = if (state.orientation == OrientationMode.LANDSCAPE_16_9) 16f / 9f else 9f / 16f

    val bgBmp = rememberDecodedBitmap(if (!sc.bgIsVideo) sc.bgUri else null)
    val avCustomBmp = rememberDecodedBitmap(state.avatar.customUri)
    val slideBmp0 = rememberDecodedBitmap(sc.imgs.getOrNull(0))
    val slideBmp1 = rememberDecodedBitmap(sc.imgs.getOrNull(1))
    val slideBmp2 = rememberDecodedBitmap(sc.imgs.getOrNull(2))
    val montageBmp0 = rememberDecodedBitmap(sc.monUris.firstOrNull() ?: state.sharedMontageUris.firstOrNull())
    val ovBmp0 = rememberDecodedBitmap(sc.ovUris.firstOrNull())

    val slideBitmaps = listOfNotNull(slideBmp0, slideBmp1, slideBmp2)
    val montageBitmaps = listOfNotNull(montageBmp0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Pratinjau kanvas studio" },
        contentAlignment = Alignment.Center
    ) {
        val frameMod = if (state.orientation == OrientationMode.LANDSCAPE_16_9) {
            Modifier.fillMaxWidth().aspectRatio(aspect)
        } else {
            Modifier.heightIn(max = 320.dp).aspectRatio(aspect)
        }

        Canvas(
            modifier = frameMod
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(1.dp, StudioLine, RoundedCornerShape(12.dp))
        ) {
            val t = if (state.isPlaying) state.playbackSceneTimeSec else 1.8f
            val dur = StudioDurationHelpers.sceneDurationSec(sc)
            drawSceneFrame(
                state = state,
                sc = sc,
                theme = theme,
                t = t,
                dur = dur,
                bgBmp = bgBmp,
                slideBitmaps = slideBitmaps,
                montageBitmaps = montageBitmaps,
                ovBmp = ovBmp0,
                avCustomBmp = avCustomBmp
            )
        }
    }
}

@Composable
fun FullscreenCanvasDialog(
    state: StudioUiState,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            StudioCanvasPreview(
                state = state,
                modifier = Modifier.fillMaxSize().padding(12.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .background(StudioField.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
            ) {
                Icon(Icons.Default.Close, contentDescription = "Tutup layar penuh", tint = Color.White)
            }
        }
    }
}

private fun DrawScope.drawSceneFrame(
    state: StudioUiState,
    sc: SceneItem,
    theme: StudioThemeSpec,
    t: Float,
    dur: Float,
    bgBmp: ImageBitmap?,
    slideBitmaps: List<ImageBitmap>,
    montageBitmaps: List<ImageBitmap>,
    ovBmp: ImageBitmap?,
    avCustomBmp: ImageBitmap?
) {
    val w = size.width
    val h = size.height

    when (sc.layout) {
        "pembuka", "penutup" -> {
            val op = StudioCatalogs.OPN_STYLES.getOrElse(sc.ps) { StudioCatalogs.OPN_STYLES[0] }
            drawOpeningArt(op, t, montageBitmaps)
            val lines = sc.body.lines().filter { it.isNotBlank() && it.trim() != "---" }
            drawCenteredTextBlock(sc.title, lines, op.ink, op.accent, op.sub, t, sc.pt)
        }
        "gerak" -> {
            val gt = StudioCatalogs.GT_THEMES.getOrElse(sc.gt) { StudioCatalogs.GT_THEMES[0] }
            drawMotionThemeArt(gt, t, sc.gs)
            val lines = sc.body.lines().filter { it.isNotBlank() && it.trim() != "---" }.take(3)
            if (sc.gp != 3 && (sc.title.isNotBlank() || lines.isNotEmpty())) {
                val bandY = when (sc.gp) {
                    1 -> h * 0.62f
                    2 -> h * 0.08f
                    else -> h * 0.34f
                }
                drawRect(Color.Black.copy(alpha = 0.42f), Offset(0f, bandY), Size(w, h * 0.3f))
                drawTextNative(sc.title, w / 2f, bandY + h * 0.11f, h * 0.075f, Color.White, true, Paint.Align.CENTER)
                lines.forEachIndexed { idx, line ->
                    drawTextNative(line, w / 2f, bandY + h * (0.18f + idx * 0.055f), h * 0.04f, Color(0xFFFFD166), false, Paint.Align.CENTER)
                }
            }
        }
        "foto" -> {
            val pst = StudioCatalogs.PST_STYLES.getOrElse(sc.ps) { StudioCatalogs.PST_STYLES[0] }
            drawRect(pst.bgHex, size = size)
            if (slideBitmaps.isNotEmpty()) {
                val idx = ((t / 3.2f).toInt()) % slideBitmaps.size
                val bmp = slideBitmaps[idx]
                val pad = if (pst.family == "pola" || pst.family == "frame") w * 0.09f else 0f
                if (pad > 0f) {
                    drawRect(Color.White, Offset(pad - 10f, pad - 10f), Size(w - 2 * pad + 20f, h - 2 * pad + 32f))
                }
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(pad.toInt(), pad.toInt()),
                    dstSize = IntSize((w - 2 * pad).toInt().coerceAtLeast(1), (h - 2 * pad).toInt().coerceAtLeast(1))
                )
            } else {
                drawTextNative("Slide Foto (${sc.imgs.size}/10)", w / 2f, h / 2f, h * 0.06f, Color.White, true, Paint.Align.CENTER)
                drawTextNative(pst.name, w / 2f, h * 0.6f, h * 0.04f, StudioGold, false, Paint.Align.CENTER)
            }
            if (sc.body.isNotBlank()) {
                val ty = when (sc.fp) {
                    1 -> h * 0.5f
                    2 -> h * 0.16f
                    else -> h * 0.84f
                }
                drawRect(Color.Black.copy(alpha = 0.55f), Offset(0f, ty - h * 0.06f), Size(w, h * 0.12f))
                val shown = if (sc.ft == 2 && state.isPlaying) {
                    val count = ((t / dur) * sc.body.length).toInt().coerceIn(0, sc.body.length)
                    sc.body.take(count) + "|"
                } else sc.body
                drawTextNative(shown.lines().firstOrNull().orEmpty(), w / 2f, ty + h * 0.015f, h * 0.045f, Color.White, true, Paint.Align.CENTER)
            }
        }
        "video" -> {
            drawStudioThemeBackground(theme, t)
            if (bgBmp != null) {
                drawImage(bgBmp, dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)))
            } else {
                drawRect(Color(0xFF0A111D).copy(alpha = 0.65f), size = size)
                drawTextNative(
                    if (sc.bgIsVideo) "Klip Video: ${sc.bgLabel}" else "Video / Dubbing (pilih klip di Media)",
                    w / 2f,
                    h * 0.46f,
                    h * 0.05f,
                    Color.White,
                    true,
                    Paint.Align.CENTER
                )
            }
            if (ovBmp != null) {
                val ow = (w * 0.24f).toInt().coerceAtLeast(1)
                val oh = (h * 0.24f).toInt().coerceAtLeast(1)
                val ox = (w * 0.72f).toInt()
                val oy = (h * 0.08f).toInt()
                drawRect(Color.White, Offset(ox - 4f, oy - 4f), Size(ow + 8f, oh + 8f))
                drawImage(ovBmp, dstOffset = IntOffset(ox, oy), dstSize = IntSize(ow, oh))
            }
            // TH Video Text Overlay
            if (sc.tv.themeIndex in StudioCatalogs.TH_THEMES.indices) {
                val th = StudioCatalogs.TH_THEMES[sc.tv.themeIndex]
                if (sc.tv.deco && th.deco == "ticker") {
                    drawRect(th.boxColor, Offset(0f, h - h * 0.08f), Size(w, h * 0.07f))
                    drawTextNative(sc.tv.tickerInfo, w * 0.04f, h - h * 0.032f, h * 0.036f, th.inkColor, true, Paint.Align.LEFT)
                }
                sc.tv.items.filter { !state.isPlaying || (t >= it.startSec && t <= it.startSec + it.durSec) }
                    .take(2)
                    .forEach { item ->
                        val bx = w * (item.posX / 100f)
                        val by = h * (item.posY / 100f)
                        drawRoundRect(th.boxColor, Offset(bx - w * 0.32f, by - h * 0.07f), Size(w * 0.64f, h * 0.14f), CornerRadius(12f))
                        drawTextNative(item.text, bx, by, h * 0.048f, th.inkColor, true, Paint.Align.CENTER)
                    }
            }
            // Konten Edukasi overlay
            if (sc.ed.active || sc.ed.themeIndex >= 0) {
                drawEduOverlay(sc, t, state.isPlaying)
            }
        }
        else -> {
            drawStudioThemeBackground(theme, t)
            if (bgBmp != null) {
                drawImage(bgBmp, dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)), alpha = 0.35f)
            }
            drawStandardSlideLayout(sc, theme, state.currentPageIndex, bgBmp)
        }
    }

    // Adegan Iklan overlay
    if (sc.ad.mode.isNotEmpty()) {
        val pal = StudioCatalogs.AD_PALETTES[sc.ad.pal] ?: StudioCatalogs.AD_PALETTES.values.first()
        drawRect(Brush.verticalGradient(listOf(pal.first, pal.second)), size = size)
        drawTextNative(sc.ad.title, w * 0.06f, h * 0.25f, h * 0.075f, pal.third, true, Paint.Align.LEFT)
        drawTextNative(sc.ad.desc.take(64), w * 0.06f, h * 0.38f, h * 0.038f, pal.third, false, Paint.Align.LEFT)
        drawRoundRect(pal.third, Offset(w * 0.06f, h * 0.52f), Size(w * 0.24f, h * 0.1f), CornerRadius(12f))
        drawTextNative(sc.ad.b1, w * 0.18f, h * 0.585f, h * 0.036f, pal.first, true, Paint.Align.CENTER)
    }

    // Gaya Iklan overlay (Promo badge + CTA pill)
    if (sc.ik.on) {
        if (sc.ik.badge.isNotBlank()) {
            val badgeCol = parseHexColor(sc.ik.colHex, Color(0xFFFF2D55))
            drawCircle(badgeCol, w * 0.078f, Offset(w * 0.87f, h * 0.2f))
            drawTextNative(sc.ik.badge, w * 0.87f, h * 0.215f, h * 0.034f, Color.White, true, Paint.Align.CENTER)
        }
        if (sc.ik.cta.isNotBlank()) {
            val ctaCol = parseHexColor(sc.ik.col2Hex, Color(0xFFFFD400))
            drawRoundRect(ctaCol, Offset(w * 0.28f, h * 0.77f), Size(w * 0.44f, h * 0.12f), CornerRadius(h * 0.06f))
            drawTextNative(sc.ik.cta, w * 0.5f, h * 0.845f, h * 0.044f, Color(0xFF111111), true, Paint.Align.CENTER)
        }
    }

    // Intro Sinematik Avengers inserts
    sc.ni.forEachIndexed { idx, ni ->
        if (state.isPlaying && t >= ni.startSec && t < ni.startSec + ni.durSec) {
            val op = StudioCatalogs.OPN_STYLES.getOrElse(ni.styleIndex) { StudioCatalogs.OPN_STYLES[0] }
            drawOpeningArt(op, t - ni.startSec, montageBitmaps)
            drawCenteredTextBlock(ni.title, listOf(ni.line1, ni.line2, ni.line3).filter { it.isNotBlank() }, op.ink, op.accent, op.sub, t - ni.startSec, ni.textAnim)
        } else if (!state.isPlaying && idx < 3) {
            val badgeY = h * (0.04f + idx * 0.07f)
            drawRect(Color.Black.copy(alpha = 0.65f), Offset(w * 0.02f, badgeY), Size(w * 0.46f, h * 0.055f))
            drawRect(Color(0xFFFFB347), Offset(w * 0.02f, badgeY), Size(5f, h * 0.055f))
            drawTextNative("Intro ${idx + 1}: ${ni.startSec}s–${ni.startSec + ni.durSec}s", w * 0.035f, badgeY + h * 0.038f, h * 0.03f, Color.White, true, Paint.Align.LEFT)
        }
    }

    // Presenter Avatar
    if (sc.av && state.avatar.type.isNotEmpty()) {
        drawPresenterAvatar(state.avatar, theme, t, state.isPlaying, avCustomBmp)
    }

    // Subtitle Narasi
    val showSub = when (state.subtitleGlobalMode) {
        SubtitleGlobalMode.SHOW_ALL -> true
        SubtitleGlobalMode.HIDE_ALL -> false
        SubtitleGlobalMode.FOLLOW_SCENE -> sc.cap
    }
    if (showSub && sc.text.isNotBlank()) {
        drawRect(Color.Black.copy(alpha = 0.62f), Offset(w * 0.05f, h * 0.81f), Size(w * 0.72f, h * 0.14f))
        drawTextNative(sc.text.take(68), w * 0.07f, h * 0.895f, h * 0.036f, Color.White, false, Paint.Align.LEFT)
    }

    // Live On-screen Timer
    if (state.showTimerOnCanvas && state.isPlaying) {
        val label = "${StudioDurationHelpers.formatTime(state.playbackTotalElapsedSec)} / ${StudioDurationHelpers.formatTime(state.playbackTotalDurationSec)}"
        drawRoundRect(Color.Black.copy(alpha = 0.6f), Offset(w * 0.76f, h * 0.03f), Size(w * 0.21f, h * 0.065f), CornerRadius(24f))
        drawTextNative(label, w * 0.865f, h * 0.073f, h * 0.033f, Color.White, true, Paint.Align.CENTER)
    }
}

private fun DrawScope.drawCenteredTextBlock(
    title: String,
    lines: List<String>,
    ink: Color,
    accent: Color,
    sub: Color,
    t: Float,
    animIdx: Int
) {
    val w = size.width
    val h = size.height
    val reveal = easeOutCubic((t - 0.15f) / 0.7f)
    val dy = if (animIdx == 0) (1f - reveal) * h * 0.08f else 0f
    val shownTitle = if (animIdx == 2) title.take((title.length * reveal).toInt().coerceAtLeast(1)) else title
    drawTextNative(shownTitle, w / 2f, h * 0.44f + dy, h * 0.095f, ink.copy(alpha = reveal), true, Paint.Align.CENTER)
    drawRect(accent, Offset(w / 2f - w * 0.12f * reveal, h * 0.5f + dy), Size(w * 0.24f * reveal, 4f))
    lines.take(3).forEachIndexed { i, line ->
        drawTextNative(line, w / 2f, h * (0.59f + i * 0.065f) + dy, h * 0.042f, sub.copy(alpha = reveal), false, Paint.Align.CENTER)
    }
}

private fun DrawScope.drawStandardSlideLayout(
    sc: SceneItem,
    theme: StudioThemeSpec,
    pageIndex: Int,
    bgBmp: ImageBitmap?
) {
    val w = size.width
    val h = size.height
    val pages = StudioDurationHelpers.splitPages(sc.body)
    val lines = pages.getOrElse(pageIndex) { emptyList() }
    val padX = w * 0.07f

    when (sc.layout) {
        "judul", "bagian" -> {
            drawRect(theme.accent, Offset(w * 0.42f, h * 0.33f), Size(w * 0.16f, 5f))
            drawTextNative(sc.title, w / 2f, h * 0.46f, h * 0.09f, theme.ink, true, Paint.Align.CENTER)
            lines.take(2).forEachIndexed { idx, l ->
                drawTextNative(l, w / 2f, h * (0.58f + idx * 0.07f), h * 0.042f, theme.ink.copy(alpha = 0.8f), false, Paint.Align.CENTER)
            }
        }
        "angka" -> {
            drawTextNative(sc.title, padX, h * 0.15f, h * 0.065f, theme.ink, true, Paint.Align.LEFT)
            val cols = lines.take(4)
            cols.forEachIndexed { idx, l ->
                val parts = l.split("|")
                val num = parts.getOrNull(0)?.trim().orEmpty()
                val lbl = parts.getOrNull(1)?.trim().orEmpty()
                val cw = (w - 2 * padX) / cols.size.coerceAtLeast(1)
                val cx = padX + idx * cw + cw * 0.5f
                drawRoundRect(theme.bg2.copy(alpha = 0.65f), Offset(padX + idx * cw + 6f, h * 0.28f), Size(cw - 12f, h * 0.48f), CornerRadius(14f))
                drawTextNative(num, cx, h * 0.49f, h * 0.095f, theme.accent, true, Paint.Align.CENTER)
                drawTextNative(lbl.take(20), cx, h * 0.62f, h * 0.036f, theme.ink, false, Paint.Align.CENTER)
            }
        }
        "kutipan" -> {
            drawTextNative("“", w * 0.12f, h * 0.34f, h * 0.18f, theme.accent, true, Paint.Align.LEFT)
            drawTextNative(sc.title, w * 0.5f, h * 0.48f, h * 0.062f, theme.ink, true, Paint.Align.CENTER)
            lines.firstOrNull()?.let {
                drawTextNative("— $it", w * 0.5f, h * 0.66f, h * 0.04f, theme.accent, false, Paint.Align.CENTER)
            }
        }
        "split", "splitL", "kartu" -> {
            val leftImg = sc.layout == "splitL"
            val textX = if (leftImg) w * 0.52f else padX
            val imgX = if (leftImg) padX else w * 0.55f
            drawTextNative(sc.title, textX, h * 0.18f, h * 0.062f, theme.ink, true, Paint.Align.LEFT)
            lines.take(6).forEachIndexed { i, l ->
                drawTextNative("• $l", textX, h * (0.31f + i * 0.09f), h * 0.038f, theme.ink, false, Paint.Align.LEFT)
            }
            val boxW = w * 0.38f
            val boxH = h * 0.62f
            drawRoundRect(theme.accent.copy(alpha = 0.25f), Offset(imgX, h * 0.2f), Size(boxW, boxH), CornerRadius(16f))
            if (bgBmp != null) {
                drawImage(bgBmp, dstOffset = IntOffset(imgX.toInt(), (h * 0.2f).toInt()), dstSize = IntSize(boxW.toInt(), boxH.toInt()))
            } else {
                drawTextNative("Gambar", imgX + boxW / 2f, h * 0.52f, h * 0.04f, theme.ink.copy(alpha = 0.65f), false, Paint.Align.CENTER)
            }
        }
        else -> {
            drawTextNative(sc.title, padX, h * 0.16f, h * 0.068f, theme.ink, true, Paint.Align.LEFT)
            drawRect(theme.accent, Offset(padX, h * 0.21f), Size(w * 0.12f, 4f))
            lines.take(7).forEachIndexed { idx, l ->
                drawCircle(theme.accent, h * 0.012f, Offset(padX + 8f, h * (0.31f + idx * 0.09f)))
                drawTextNative(l, padX + 26f, h * (0.325f + idx * 0.09f), h * 0.04f, theme.ink, false, Paint.Align.LEFT)
            }
        }
    }
}

private fun DrawScope.drawEduOverlay(sc: SceneItem, t: Float, isPlaying: Boolean) {
    val w = size.width
    val h = size.height
    val th = StudioCatalogs.EDT_THEMES.getOrNull(sc.ed.themeIndex)
    val c1 = th?.c1 ?: Color(0xFF38BDF8)

    // Chat bubbles
    val activeChats = sc.ed.chats.filter { !isPlaying || (t >= it.timeSec && t < it.timeSec + sc.ed.chatLifeSec) }.takeLast(3)
    activeChats.forEachIndexed { i, chat ->
        val isR = chat.side == "r"
        val bx = if (isR) w * 0.36f else w * 0.05f
        val by = h * (0.08f + i * 0.13f)
        val bg = if (isR) (th?.rightChatBg ?: Color(0xFF2F7DE1)) else (th?.leftChatBg ?: Color(0xFFE9E9EE))
        val ink = if (isR) (th?.rightChatInk ?: Color.White) else (th?.leftChatInk ?: Color(0xFF16161B))
        drawRoundRect(bg, Offset(bx, by), Size(w * 0.58f, h * 0.1f), CornerRadius(18f))
        drawTextNative(chat.text.take(40), bx + 16f, by + h * 0.062f, h * 0.033f, ink, false, Paint.Align.LEFT)
    }

    // Keyword
    val kw = sc.ed.keywords.firstOrNull { !isPlaying || (t >= it.startSec && t <= it.startSec + it.durSec) }
    if (kw != null) {
        val ky = h * (sc.ed.keywordPosY / 100f)
        drawTextNative(kw.text, w / 2f, ky, h * 0.082f, c1, true, Paint.Align.CENTER)
        if (kw.sub.isNotBlank()) {
            drawTextNative(kw.sub, w / 2f, ky + h * 0.055f, h * 0.036f, Color.White, false, Paint.Align.CENTER)
        }
    }

    // Rounded Caption
    val cap = sc.ed.captions.firstOrNull { !isPlaying || (t >= it.startSec && t <= it.endSec) }
    if (cap != null) {
        val cy = h * (sc.ed.captionPosY / 100f)
        drawRoundRect(th?.capBg ?: Color.Black.copy(alpha = 0.72f), Offset(w * 0.1f, cy - h * 0.05f), Size(w * 0.8f, h * 0.1f), CornerRadius(24f))
        drawTextNative(cap.text.take(48), w / 2f, cy + h * 0.015f, h * 0.04f, th?.capInk ?: Color.White, true, Paint.Align.CENTER)
    }
}

private fun DrawScope.drawPresenterAvatar(
    av: AvatarConfig,
    theme: StudioThemeSpec,
    t: Float,
    isPlaying: Boolean,
    customBmp: ImageBitmap?
) {
    val w = size.width
    val h = size.height
    val scale = when (av.size) { "s" -> 0.22f; "l" -> 0.38f; else -> 0.30f }
    val avH = h * scale
    val avW = avH * 0.85f
    val cx = if (av.pos == "l") avW * 0.65f + w * 0.03f else w - avW * 0.65f - w * 0.03f
    val bottomY = h - h * 0.02f

    if ((av.type == "img" || av.type == "foto") && customBmp != null) {
        drawImage(
            customBmp,
            dstOffset = IntOffset((cx - avW / 2f).toInt(), (bottomY - avH).toInt()),
            dstSize = IntSize(avW.toInt().coerceAtLeast(1), avH.toInt().coerceAtLeast(1))
        )
        // Red dashed mouth calibration guide when paused
        if (!isPlaying) {
            val mx = cx + (av.pngMouthX - 50f) / 100f * avW
            val my = (bottomY - avH) + (av.pngMouthY / 100f) * avH
            drawCircle(Color.Red, avW * 0.14f, Offset(mx, my), style = Stroke(2f))
        }
        return
    }

    val skinCol = StudioCatalogs.SKIN_COLORS.getOrElse(av.skin) { StudioCatalogs.SKIN_COLORS[0] }
    val suitCol = when (av.clothingColor) {
        "a" -> theme.accent
        "b" -> Color(0xFF1D4ED8)
        "r" -> Color(0xFFB91C1C)
        "g" -> Color(0xFF15803D)
        "u" -> Color(0xFF7E22CE)
        "k" -> Color(0xFF18181B)
        "w" -> Color(0xFFE5E7EB)
        else -> Color(0xFF1E3A5F)
    }
    // Shoulders
    drawRoundRect(suitCol, Offset(cx - avW * 0.42f, bottomY - avH * 0.42f), Size(avW * 0.84f, avH * 0.44f), CornerRadius(avW * 0.25f))
    // Head
    val headR = avW * 0.26f
    val headY = bottomY - avH * 0.64f
    drawCircle(skinCol, headR, Offset(cx, headY))
    // Hair / Hijab
    if (av.type == "f2") {
        drawCircle(suitCol, headR * 1.15f, Offset(cx, headY - headR * 0.08f), style = Stroke(width = headR * 0.35f))
    } else {
        drawArc(Color(0xFF1E1B18), 180f, 180f, true, Offset(cx - headR * 1.05f, headY - headR * 1.05f), Size(headR * 2.1f, headR * 1.5f))
    }
    // Eyes + Lip-sync Mouth
    val blink = if (abs(sin(t * 1.3f)) > 0.985f) 1f else headR * 0.11f
    drawCircle(Color(0xFF111111), blink, Offset(cx - headR * 0.34f, headY - headR * 0.08f))
    drawCircle(Color(0xFF111111), blink, Offset(cx + headR * 0.34f, headY - headR * 0.08f))
    val mouthOpen = if (isPlaying) (0.25f + 0.75f * abs(sin(t * 14f))) else 0.15f
    drawOval(
        Color(0xFF8C2D2D),
        Offset(cx - headR * 0.22f, headY + headR * 0.32f),
        Size(headR * 0.44f, headR * 0.22f * mouthOpen)
    )
}

private fun DrawScope.drawTextNative(
    text: String,
    x: Float,
    y: Float,
    sizePx: Float,
    color: Color,
    bold: Boolean,
    align: Paint.Align
) {
    if (text.isBlank()) return
    drawIntoCanvas { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            textSize = sizePx.coerceAtLeast(10f)
            textAlign = align
            typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        canvas.nativeCanvas.drawText(text, x, y, paint)
    }
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
}
