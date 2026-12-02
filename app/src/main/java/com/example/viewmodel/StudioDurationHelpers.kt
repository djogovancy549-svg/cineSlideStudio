package com.example.viewmodel

import com.example.data.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object StudioDurationHelpers {

    fun sceneDurationSec(sc: SceneItem): Float {
        var d = when {
            sc.vd > 0f -> sc.vd
            sc.audioDurationSec > 0f -> sc.audioDurationSec + 0.6f
            sc.layout == "video" && sc.mediaDurationSec > 0f -> max(3.5f, sc.mediaDurationSec - sc.vs)
            sc.layout == "gerak" -> max(sc.gd, 3.5f)
            sc.layout == "foto" -> max(5f, sc.imgs.size * 3.5f)
            sc.layout == "pembuka" || sc.layout == "penutup" -> 5.5f
            sc.text.isNotBlank() -> max(3.5f, sc.text.length / 13f)
            else -> 4.5f
        }
        if (sc.layout == "video" && sc.cues.isNotEmpty() && sc.vd <= 0f) {
            val maxCueEnd = sc.cues.maxOfOrNull { cue ->
                val est = if (cue.audioDurationSec > 0f) cue.audioDurationSec else max(1.2f, cue.text.length / 13f)
                (cue.vt - sc.vs) + est
            } ?: 0f
            d = max(d, maxCueEnd + 0.8f)
        }
        if (sc.ni.isNotEmpty() && sc.layout != "video" && sc.vd <= 0f) {
            val niEnd = sc.ni.maxOfOrNull { it.startSec + it.durSec } ?: 0f
            d = max(d, niEnd)
        }
        if (sc.amThemeIndex >= 0 && sc.amMinHoldSec > 0f && sc.vd <= 0f) {
            d = max(d, sc.amMinHoldSec)
        }
        if (sc.fx.isNotEmpty() && sc.vd <= 0f) {
            val fxEnd = sc.fx.filter { it.audioPath != null }.maxOfOrNull { it.startSec + it.readyDurationSec + 0.3f } ?: 0f
            d = max(d, fxEnd)
        }
        return d.coerceAtLeast(1.5f)
    }

    fun totalDurationSec(scenes: List<SceneItem>): Float =
        scenes.sumOf { sceneDurationSec(it).toDouble() }.toFloat()

    fun sceneOffsets(scenes: List<SceneItem>): List<Float> {
        var acc = 0f
        return scenes.map { sc ->
            val current = acc
            acc += sceneDurationSec(sc)
            current
        }
    }

    fun formatTime(seconds: Float): String {
        val s = max(0, seconds.toInt())
        return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
    }

    fun formatPrecise(seconds: Float): String {
        val a = kotlin.math.abs(seconds)
        val m = (a / 60).toInt()
        val s = (a % 60).toInt().toString().padStart(2, '0')
        val tenth = ((a % 1f) * 10).toInt()
        return "${if (seconds < 0) "-" else ""}$m:$s.$tenth"
    }

    fun splitPages(body: String): List<List<String>> {
        val lines = body.lines()
        val pages = mutableListOf<MutableList<String>>(mutableListOf())
        for (line in lines) {
            val t = line.trim()
            if (t == "---") {
                if (pages.last().isNotEmpty()) pages.add(mutableListOf())
            } else if (t.isNotEmpty()) {
                if (pages.last().size >= 8) pages.add(mutableListOf())
                pages.last().add(t)
            }
        }
        return pages.filter { it.isNotEmpty() }.ifEmpty { listOf(emptyList()) }
    }

    fun splitScriptIntoCues(sc: SceneItem, script: String): List<NarrationCue> {
        val sentences = Regex("[^.!?\\n]+[.!?]*").findAll(script)
            .map { it.value.trim() }
            .filter { it.length > 1 }
            .toList()
        if (sentences.isEmpty()) return emptyList()
        val vs = sc.vs
        val totalChars = sentences.sumOf { it.length }.coerceAtLeast(1)
        val span = if (sc.mediaDurationSec > 0f) {
            max(2f, (sc.mediaDurationSec - vs) * 0.92f)
        } else {
            totalChars / 13f + sentences.size * 0.4f
        }
        var cum = 0f
        return sentences.map { sentence ->
            val vt = ((vs + 0.4f + (cum / totalChars) * span) * 10f).toInt() / 10f
            cum += sentence.length
            NarrationCue(vt = vt, text = sentence)
        }
    }

    fun parseCaptionInput(raw: String, totalDur: Float): List<EduCaptionItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        // Check simple SRT timestamps: 00:00:01,000 --> 00:00:04,000
        val srtBlocks = trimmed.split(Regex("\\n\\s*\\n"))
        val srtParsed = mutableListOf<EduCaptionItem>()
        val timePattern = Regex("(\\d{2}):(\\d{2}):(\\d{2})[,.](\\d{3})\\s*-->\\s*(\\d{2}):(\\d{2}):(\\d{2})[,.](\\d{3})")
        for (blk in srtBlocks) {
            val lines = blk.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val tLine = lines.firstOrNull { timePattern.containsMatchIn(it) } ?: continue
            val m = timePattern.find(tLine) ?: continue
            val st = m.groupValues[1].toFloat() * 3600 + m.groupValues[2].toFloat() * 60 +
                m.groupValues[3].toFloat() + m.groupValues[4].toFloat() / 1000f
            val en = m.groupValues[5].toFloat() * 3600 + m.groupValues[6].toFloat() * 60 +
                m.groupValues[7].toFloat() + m.groupValues[8].toFloat() / 1000f
            val txt = lines.dropWhile { it != tLine }.drop(1).joinToString(" ")
            if (txt.isNotBlank()) srtParsed.add(EduCaptionItem(startSec = st, endSec = max(st + 0.6f, en), text = txt))
        }
        if (srtParsed.isNotEmpty()) return srtParsed

        // Plain script -> chunk into 4-word captions distributed over duration
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        val chunks = words.chunked(4).map { it.joinToString(" ") }
        val dur = max(totalDur, chunks.size * 1.6f)
        val slot = dur / chunks.size.coerceAtLeast(1)
        return chunks.mapIndexed { idx, txt ->
            val st = idx * slot
            EduCaptionItem(
                startSec = (st * 10f).toInt() / 10f,
                endSec = min(dur, ((st + slot) * 10f).toInt() / 10f),
                text = txt
            )
        }
    }
}
