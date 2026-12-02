package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class StudioAudioAndExport(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var currentRecordFile: File? = null

    private val activePlayers = mutableListOf<MediaPlayer>()
    private var musicPlayer: MediaPlayer? = null

    fun startVoiceRecording(): File {
        stopVoiceRecording(discard = true)
        val dir = File(context.cacheDir, "voice_refs").apply { mkdirs() }
        val file = File(dir, "ref_${System.currentTimeMillis()}.m4a")
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mr.setAudioSource(MediaRecorder.AudioSource.MIC)
        mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        mr.setAudioSamplingRate(24000)
        mr.setAudioEncodingBitRate(96000)
        mr.setOutputFile(file.absolutePath)
        mr.prepare()
        mr.start()
        recorder = mr
        currentRecordFile = file
        return file
    }

    fun stopVoiceRecording(discard: Boolean = false): File? {
        val mr = recorder
        val file = currentRecordFile
        recorder = null
        currentRecordFile = null
        if (mr != null) {
            runCatching { mr.stop() }
            runCatching { mr.reset() }
            runCatching { mr.release() }
        }
        if (discard && file != null && file.exists()) {
            file.delete()
            return null
        }
        return file
    }

    fun copyUriToCache(uri: Uri, subFolder: String, prefix: String): Pair<File, String>? {
        return runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("mp4") || mime.contains("video") -> "mp4"
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
                mime.contains("wav") -> "wav"
                mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                mime.contains("audio") -> "m4a"
                else -> "bin"
            }
            val dir = File(context.filesDir, subFolder).apply { mkdirs() }
            val out = File(dir, "${prefix}_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(out).use { output -> input.copyTo(output) }
            }
            out to mime
        }.getOrNull()
    }

    fun encodeFileBase64(path: String): String? = runCatching {
        val f = File(path)
        if (!f.exists()) return null
        Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
    }.getOrNull()

    fun probeDurationSec(pathOrUri: String): Float {
        val mmr = MediaMetadataRetriever()
        return try {
            if (pathOrUri.startsWith("content://") || pathOrUri.startsWith("file://")) {
                mmr.setDataSource(context, Uri.parse(pathOrUri))
            } else {
                mmr.setDataSource(pathOrUri)
            }
            val ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            (ms / 1000f).coerceAtLeast(0f)
        } catch (_: Exception) {
            0f
        } finally {
            runCatching { mmr.release() }
        }
    }

    fun playAudioFile(pathOrUri: String, volume: Float = 1f, speed: Float = 1f, loop: Boolean = false): MediaPlayer? {
        return runCatching {
            val mp = MediaPlayer()
            if (pathOrUri.startsWith("content://") || pathOrUri.startsWith("file://")) {
                mp.setDataSource(context, Uri.parse(pathOrUri))
            } else {
                mp.setDataSource(pathOrUri)
            }
            mp.isLooping = loop
            mp.setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f))
            mp.prepare()
            if (speed != 1f) {
                runCatching { mp.playbackParams = mp.playbackParams.setSpeed(speed.coerceIn(0.5f, 2f)) }
            }
            mp.setOnCompletionListener { finished ->
                activePlayers.remove(finished)
                runCatching { finished.release() }
            }
            mp.start()
            activePlayers.add(mp)
            mp
        }.getOrNull()
    }

    fun startBackgroundMusic(uriString: String?, volumePercent: Int) {
        stopBackgroundMusic()
        if (uriString.isNullOrBlank()) return
        val v = (volumePercent / 100f).coerceIn(0f, 1f)
        runCatching {
            val mp = MediaPlayer()
            if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                mp.setDataSource(context, Uri.parse(uriString))
            } else {
                mp.setDataSource(uriString)
            }
            mp.isLooping = true
            mp.setVolume(v, v)
            mp.prepare()
            mp.start()
            musicPlayer = mp
        }
    }

    fun setBackgroundMusicVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        runCatching { musicPlayer?.setVolume(v, v) }
    }

    fun stopBackgroundMusic() {
        val mp = musicPlayer
        musicPlayer = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
    }

    fun stopAllSounds() {
        stopBackgroundMusic()
        activePlayers.toList().forEach { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        activePlayers.clear()
    }

    /** Synthesizes crowd or ambient drama sound WAV locally (matching browser WebAudio generator). */
    suspend fun synthesizeWavEffect(kind: String, durationSec: Float, densityCode: String = "s"): String =
        withContext(Dispatchers.Default) {
            val sr = 22050
            val dur = durationSec.coerceIn(1f, 15f)
            val totalSamples = (sr * dur).toInt()
            val samples = ShortArray(totalSamples)
            val rng = Random(kind.hashCode() + totalSamples)
            val density = when (densityCode) {
                "k" -> 0.45f
                "b" -> 1.35f
                "x" -> 1.85f
                else -> 0.9f
            }

            var lp = 0f
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / sr
                val env = min(1f, t / 0.18f) * min(1f, (dur - t) / 0.35f).coerceAtLeast(0f)
                val white = (rng.nextFloat() * 2f - 1f)
                lp += 0.08f * (white - lp)
                val wave = when {
                    kind == "sorak" -> {
                        val f1 = sin(2.0 * PI * 240.0 * t).toFloat() * 0.35f
                        val f2 = sin(2.0 * PI * 365.0 * t + sin(t * 9.0)).toFloat() * 0.25f
                        (lp * 0.7f + f1 + f2) * density
                    }
                    kind == "tepuk" -> {
                        val burst = if (rng.nextFloat() < 0.03f * density) 1f else 0.15f
                        (white - lp) * burst * 0.95f
                    }
                    kind == "ramai" -> {
                        val mod = 0.5f + 0.5f * sin(2.0 * PI * 0.45 * t).toFloat()
                        lp * mod * 0.85f * density
                    }
                    kind == "cinematic_boom" -> {
                        val riser = if (t < dur * 0.45f) (t / (dur * 0.45f)) * (lp * 0.8f) else 0f
                        val boomT = (t - dur * 0.42f).coerceAtLeast(0f)
                        val boom = if (t >= dur * 0.42f) {
                            (sin(2.0 * PI * 52.0 * boomT).toFloat() * exp(-boomT * 1.8f) +
                                lp * exp(-boomT * 4f)) * 0.95f
                        } else 0f
                        riser + boom
                    }
                    else -> {
                        // Suara latar drama themes
                        val swell = 0.45f + 0.55f * sin(2.0 * PI * 0.25 * t).toFloat()
                        val sub = sin(2.0 * PI * 110.0 * t).toFloat() * 0.18f
                        (lp * swell * 0.75f + sub)
                    }
                }
                samples[i] = (wave * env * 22000f).coerceIn(-32767f, 32767f).toInt().toShort()
            }

            val dir = File(context.cacheDir, "fx_wav").apply { mkdirs() }
            val outFile = File(dir, "fx_${kind}_${System.currentTimeMillis()}.wav")
            writeMonoWav(outFile, sr, samples)
            outFile.absolutePath
        }

    private fun writeMonoWav(file: File, sampleRate: Int, samples: ShortArray) {
        val dataSize = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val pcm = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        samples.forEach { pcm.putShort(it) }

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(pcm.array())
        }
    }

    /** Generates a real valid .pptx archive using ZipOutputStream so users can open/share in PowerPoint/Slides. */
    suspend fun exportProjectPptx(state: StudioUiState): File = withContext(Dispatchers.IO) {
        val theme = StudioCatalogs.THEMES.getOrElse(state.themeIndex) { StudioCatalogs.THEMES[0] }
        val bgHex = String.format("%06X", theme.bg.toArgb24())
        val inkHex = String.format("%06X", theme.ink.toArgb24())
        val accHex = String.format("%06X", theme.accent.toArgb24())

        val safeName = state.projectName.replace(Regex("[^a-zA-Z0-9_\\- ]"), "").trim()
            .replace(" ", "-").ifBlank { "presentasi" }
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(outDir, "$safeName.pptx")

        val isPortrait = state.orientation == OrientationMode.PORTRAIT_9_16
        val cx = if (isPortrait) 6858000L else 12192000L
        val cy = if (isPortrait) 12192000L else 6858000L

        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            fun addEntry(path: String, xml: String) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(xml.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            val slideCount = state.scenes.size.coerceAtLeast(1)
            val slideOverrides = (1..slideCount).joinToString("") { idx ->
                """<Override PartName="/ppt/slides/slide$idx.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>"""
            }

            addEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
  <Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>
  <Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>
  $slideOverrides
</Types>"""
            )

            addEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>"""
            )

            val sldIdLst = (1..slideCount).joinToString("") { idx ->
                """<p:sldId id="${255 + idx}" r:id="rId${idx + 1}"/>"""
            }
            val presRels = (1..slideCount).joinToString("") { idx ->
                """<Relationship Id="rId${idx + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide$idx.xml"/>"""
            }

            addEntry(
                "ppt/presentation.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>
  <p:sldIdLst>$sldIdLst</p:sldIdLst>
  <p:sldSz cx="$cx" cy="$cy" type="custom"/>
  <p:notesSz cx="6858000" cy="9144000"/>
</p:presentation>"""
            )

            addEntry(
                "ppt/_rels/presentation.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>
  $presRels
</Relationships>"""
            )

            addEntry(
                "ppt/slideMasters/slideMaster1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst>
</p:sldMaster>"""
            )

            addEntry(
                "ppt/slideMasters/_rels/slideMaster1.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
</Relationships>"""
            )

            addEntry(
                "ppt/slideLayouts/slideLayout1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
</p:sldLayout>"""
            )

            state.scenes.forEachIndexed { idx, scene ->
                val num = idx + 1
                val titleXml = escapeXml(scene.title.ifBlank { "Adegan $num (${scene.layout})" })
                val bodyLines = scene.body.lines().filter { it.isNotBlank() && it.trim() != "---" }
                    .ifEmpty { listOf(scene.text.ifBlank { "Studio Suara AI" }) }
                val bodyParas = bodyLines.joinToString("") { line ->
                    """<a:p><a:r><a:rPr lang="id-ID" sz="2000"><a:solidFill><a:srgbClr val="$inkHex"/></a:solidFill></a:rPr><a:t>${escapeXml(line)}</a:t></a:r></a:p>"""
                }

                addEntry(
                    "ppt/slides/slide$num.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld>
    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="$bgHex"/></a:solidFill></p:bgPr></p:bg>
    <p:spTree>
      <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
      <p:grpSpPr/>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="2" name="Title"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="685800" y="550000"/><a:ext cx="${cx - 1371600}" cy="1100000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></p:spPr>
        <p:txBody><a:bodyPr/><a:lstStyle/><a:p><a:r><a:rPr lang="id-ID" sz="3600" b="1"><a:solidFill><a:srgbClr val="$accHex"/></a:solidFill></a:rPr><a:t>$titleXml</a:t></a:r></a:p></p:txBody>
      </p:sp>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="3" name="Body"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="685800" y="1850000"/><a:ext cx="${cx - 1371600}" cy="${cy - 2400000}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></p:spPr>
        <p:txBody><a:bodyPr/>$bodyParas</p:txBody>
      </p:sp>
    </p:spTree>
  </p:cSld>
</p:sld>"""
                )
                addEntry(
                    "ppt/slides/_rels/slide$num.xml.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
</Relationships>"""
                )
            }
        }
        outFile
    }

    fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    // Local JSON project storage (matches browser local storage table)
    private fun projectsDir(): File = File(context.filesDir, "studio_projects").apply { mkdirs() }

    fun saveProjectJson(state: StudioUiState, totalDurationSec: Float): SavedProjectSummary {
        val id = state.projectId.ifBlank { UUID.randomUUID().toString().take(8) }
        val nowStr = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID")).format(Date())
        val obj = JSONObject().apply {
            put("id", id)
            put("name", state.projectName)
            put("themeIndex", state.themeIndex)
            put("orientation", state.orientation.name)
            put("subtitleGlobalMode", state.subtitleGlobalMode.name)
            put("embedAudioInPptx", state.embedAudioInPptx)
            put("showTimerOnCanvas", state.showTimerOnCanvas)
            put("totalDurationSec", totalDurationSec.toDouble())
            put("updatedAtText", nowStr)
            put("colabCode", state.colab.connectionCode)
            put("voiceMode", state.colab.voiceMode)
            put("stylePrompt", state.colab.stylePrompt)
            put("steps", state.colab.steps)
            put("avatarType", state.avatar.type)
            put("avatarSkin", state.avatar.skin)
            put("avatarCol", state.avatar.clothingColor)
            put("avatarPos", state.avatar.pos)
            put("avatarSize", state.avatar.size)
            val arr = JSONArray()
            state.scenes.forEach { s ->
                arr.put(JSONObject().apply {
                    put("layout", s.layout)
                    put("title", s.title)
                    put("body", s.body)
                    put("text", s.text)
                    put("cap", s.cap)
                    put("av", s.av)
                    put("ps", s.ps)
                    put("pt", s.pt)
                    put("ft", s.ft)
                    put("fp", s.fp)
                    put("fc", s.fc)
                    put("gt", s.gt)
                    put("gs", s.gs.toDouble())
                    put("gd", s.gd.toDouble())
                    put("gp", s.gp)
                    put("ga", s.ga)
                    put("vs", s.vs.toDouble())
                    put("vd", s.vd.toDouble())
                    put("va", s.va)
                    put("audioPath", s.audioPath ?: "")
                    put("audioDurationSec", s.audioDurationSec.toDouble())
                    put("bgUri", s.bgUri ?: "")
                    put("bgIsVideo", s.bgIsVideo)
                    put("amThemeIndex", s.amThemeIndex)
                    put("amVolume", s.amVolume.toDouble())
                })
            }
            put("scenes", arr)
        }
        File(projectsDir(), "$id.json").writeText(obj.toString())
        return SavedProjectSummary(
            id = id,
            name = state.projectName,
            sceneCount = state.scenes.size,
            totalDurationSec = totalDurationSec,
            updatedAtText = nowStr,
            statusText = "Tersimpan di perangkat"
        )
    }

    fun listSavedProjects(): List<SavedProjectSummary> {
        return projectsDir().listFiles { f -> f.extension == "json" }
            ?.sortedByDescending { it.lastModified() }
            ?.mapNotNull { file ->
                runCatching {
                    val obj = JSONObject(file.readText())
                    val arr = obj.optJSONArray("scenes")
                    SavedProjectSummary(
                        id = obj.optString("id", file.nameWithoutExtension),
                        name = obj.optString("name", "Proyek"),
                        sceneCount = arr?.length() ?: 0,
                        totalDurationSec = obj.optDouble("totalDurationSec", 0.0).toFloat(),
                        updatedAtText = obj.optString("updatedAtText", "-"),
                        statusText = "Tersimpan lokal"
                    )
                }.getOrNull()
            }.orEmpty()
    }

    fun loadProject(projectId: String): Pair<StudioUiState, Boolean>? {
        val file = File(projectsDir(), "$projectId.json")
        if (!file.exists()) return null
        return runCatching {
            val obj = JSONObject(file.readText())
            val arr = obj.optJSONArray("scenes") ?: JSONArray()
            val scenes = mutableListOf<SceneItem>()
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                scenes.add(
                    SceneItem(
                        layout = s.optString("layout", "judul"),
                        title = s.optString("title", ""),
                        body = s.optString("body", ""),
                        text = s.optString("text", ""),
                        cap = s.optBoolean("cap", false),
                        av = s.optBoolean("av", true),
                        ps = s.optInt("ps", 0),
                        pt = s.optInt("pt", 0),
                        ft = s.optInt("ft", 2),
                        fp = s.optInt("fp", 0),
                        fc = s.optBoolean("fc", true),
                        gt = s.optInt("gt", 0),
                        gs = s.optDouble("gs", 1.0).toFloat(),
                        gd = s.optDouble("gd", 6.0).toFloat(),
                        gp = s.optInt("gp", 0),
                        ga = s.optInt("ga", 0),
                        vs = s.optDouble("vs", 0.0).toFloat(),
                        vd = s.optDouble("vd", 0.0).toFloat(),
                        va = s.optString("va", "mute"),
                        audioPath = s.optString("audioPath").takeIf { it.isNotBlank() && File(it).exists() },
                        audioDurationSec = s.optDouble("audioDurationSec", 0.0).toFloat(),
                        bgUri = s.optString("bgUri").takeIf { it.isNotBlank() },
                        bgIsVideo = s.optBoolean("bgIsVideo", false),
                        amThemeIndex = s.optInt("amThemeIndex", -1),
                        amVolume = s.optDouble("amVolume", 0.45).toFloat()
                    )
                )
            }
            val loaded = StudioUiState(
                projectId = obj.optString("id", projectId),
                projectName = obj.optString("name", "Proyek"),
                themeIndex = obj.optInt("themeIndex", 0),
                orientation = runCatching {
                    OrientationMode.valueOf(obj.optString("orientation", OrientationMode.LANDSCAPE_16_9.name))
                }.getOrDefault(OrientationMode.LANDSCAPE_16_9),
                subtitleGlobalMode = runCatching {
                    SubtitleGlobalMode.valueOf(obj.optString("subtitleGlobalMode", SubtitleGlobalMode.FOLLOW_SCENE.name))
                }.getOrDefault(SubtitleGlobalMode.FOLLOW_SCENE),
                embedAudioInPptx = obj.optBoolean("embedAudioInPptx", true),
                showTimerOnCanvas = obj.optBoolean("showTimerOnCanvas", true),
                scenes = if (scenes.isNotEmpty()) scenes else StudioCatalogs.defaultScenes(),
                avatar = AvatarConfig(
                    type = obj.optString("avatarType", ""),
                    skin = obj.optInt("avatarSkin", 0),
                    clothingColor = obj.optString("avatarCol", ""),
                    pos = obj.optString("avatarPos", "r"),
                    size = obj.optString("avatarSize", "m")
                ),
                colab = ColabConfig(
                    connectionCode = obj.optString("colabCode", ""),
                    voiceMode = obj.optString("voiceMode", "clone"),
                    stylePrompt = obj.optString("stylePrompt", ""),
                    steps = obj.optInt("steps", 10)
                )
            )
            loaded to true
        }.getOrNull()
    }

    fun deleteProject(projectId: String) {
        val file = File(projectsDir(), "$projectId.json")
        if (file.exists()) file.delete()
    }

    private fun androidx.compose.ui.graphics.Color.toArgb24(): Int {
        val r = (red * 255).toInt().coerceIn(0, 255)
        val g = (green * 255).toInt().coerceIn(0, 255)
        val b = (blue * 255).toInt().coerceIn(0, 255)
        return (r shl 16) or (g shl 8) or b
    }

    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
