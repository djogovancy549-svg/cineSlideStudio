package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.StudioAudioAndExport
import com.example.buku.BookItem
import com.example.buku.BookKind
import com.example.data.*
import com.example.network.ColabVoiceClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

class StudioViewModel(app: Application) : AndroidViewModel(app) {

    private val colabClient = ColabVoiceClient(app)
    val mediaHelper = StudioAudioAndExport(app)

    private val _uiState = MutableStateFlow(
        StudioUiState(
            scenes = StudioCatalogs.defaultScenes(),
            savedProjects = mediaHelper.listSavedProjects()
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var playJob: Job? = null
    private var recordTimerJob: Job? = null
    private var lastLoadedProjectListRefresh = 0L

    init {
        recalculateTotals()
        saveCurrentProjectSilently()
    }

    val currentScene: SceneItem
        get() {
            val s = _uiState.value
            return s.scenes.getOrElse(s.currentSceneIndex) {
                s.scenes.firstOrNull() ?: SceneItem()
            }
        }

    fun setStatus(msg: String, isError: Boolean = false) {
        _uiState.update { it.copy(statusMessage = msg, isStatusError = isError) }
    }

    fun selectMenuTab(tab: FlexMenuTab) {
        _uiState.update { it.copy(activeMenuTab = tab) }
    }

    fun setTheme(index: Int) {
        _uiState.update { it.copy(themeIndex = index.coerceIn(0, StudioCatalogs.THEMES.lastIndex)) }
        autoSave()
    }

    fun toggleOrientation() {
        _uiState.update {
            val next = if (it.orientation == OrientationMode.LANDSCAPE_16_9) {
                OrientationMode.PORTRAIT_9_16
            } else {
                OrientationMode.LANDSCAPE_16_9
            }
            it.copy(orientation = next)
        }
        autoSave()
    }

    fun setSubtitleGlobalMode(mode: SubtitleGlobalMode) {
        _uiState.update { it.copy(subtitleGlobalMode = mode) }
    }

    fun setEmbedAudioInPptx(embed: Boolean) {
        _uiState.update { it.copy(embedAudioInPptx = embed) }
    }

    fun setShowTimerOnCanvas(show: Boolean) {
        _uiState.update { it.copy(showTimerOnCanvas = show) }
    }

    fun setFullscreenPreview(full: Boolean) {
        _uiState.update { it.copy(fullscreenPreview = full) }
    }

    fun setActiveModal(modal: String?) {
        _uiState.update { it.copy(activeModal = modal) }
        if (modal == "proyek") {
            _uiState.update { it.copy(savedProjects = mediaHelper.listSavedProjects()) }
        }
    }

    fun selectSocialPlatform(index: Int) {
        val plat = StudioCatalogs.SOC_PLATFORMS.getOrElse(index) { return }
        val targetOrientation = if (plat.height > plat.width) {
            OrientationMode.PORTRAIT_9_16
        } else {
            OrientationMode.LANDSCAPE_16_9
        }
        _uiState.update {
            it.copy(
                selectedSocialPlatformIndex = index,
                orientation = targetOrientation,
                statusMessage = "Format ${plat.name} (${plat.width}×${plat.height}) dipilih.",
                isStatusError = false
            )
        }
    }

    fun updateSocialCopy(caption: String, hashtags: String) {
        _uiState.update { it.copy(socialCaption = caption, socialHashtags = hashtags) }
    }

    // ---- Scene Management (Adegan) ----

    fun selectScene(index: Int) {
        stopPlayback()
        _uiState.update {
            val clamped = index.coerceIn(0, (it.scenes.size - 1).coerceAtLeast(0))
            val sc = it.scenes.getOrNull(clamped)
            val suggestedTab = when {
                it.activeMenuTab == FlexMenuTab.ADEGAN -> FlexMenuTab.ADEGAN
                sc?.layout == "video" -> FlexMenuTab.MEDIA
                else -> it.activeMenuTab
            }
            it.copy(
                currentSceneIndex = clamped,
                currentPageIndex = 0,
                playbackSceneTimeSec = 0f,
                activeMenuTab = suggestedTab
            )
        }
        recalculateTotals()
    }

    fun updateCurrentScene(transform: (SceneItem) -> SceneItem) {
        _uiState.update { state ->
            val idx = state.currentSceneIndex
            if (idx !in state.scenes.indices) return@update state
            val updated = state.scenes.toMutableList()
            updated[idx] = transform(updated[idx])
            state.copy(scenes = updated)
        }
        recalculateTotals()
        autoSave()
    }

    fun addSlide(layout: String = "poin") {
        val newScene = when (layout) {
            "video" -> SceneItem(
                layout = "video",
                title = "Video Dubbing",
                body = "",
                text = "Narasi untuk video ini.",
                cap = true,
                av = true
            )
            "pembuka" -> SceneItem(
                layout = "pembuka",
                title = "Judul Pembuka Baru",
                body = "Subjudul Presentasi\nPresenter\nHari ini",
                text = "Mari kita mulai pembahasan ini.",
                ps = 0,
                av = true
            )
            "penutup" -> SceneItem(
                layout = "penutup",
                title = "Terima Kasih",
                body = "Ada pertanyaan?\nStudio Suara AI",
                text = "Sekian presentasi hari ini, terima kasih.",
                ps = 1,
                av = true
            )
            "foto" -> SceneItem(
                layout = "foto",
                title = "Galeri Foto",
                body = "",
                text = "",
                ps = 0,
                av = false
            )
            "gerak" -> SceneItem(
                layout = "gerak",
                title = "Judul Animasi Gerak",
                body = "Subjudul singkat",
                text = "",
                gt = 0,
                gd = 6f,
                av = true
            )
            "intro_avengers" -> SceneItem(
                layout = "pembuka",
                title = "JUDUL INTRO",
                body = "Subjudul atau tagline Anda\n\n",
                text = "",
                ps = StudioCatalogs.OPN_STYLES.indexOfFirst { it.name == "Montase Avengers" }.coerceAtLeast(0),
                niAuto = true,
                niSfx = true,
                av = false
            )
            else -> SceneItem(
                layout = "poin",
                title = "Slide Baru",
                body = "Poin pertama\nPoin kedua",
                text = "Penjelasan singkat untuk slide ini.",
                cap = false,
                av = true
            )
        }

        _uiState.update { state ->
            val insertIdx = (state.currentSceneIndex + 1).coerceAtMost(state.scenes.size)
            val list = state.scenes.toMutableList().apply { add(insertIdx, newScene) }
            val tab = when (layout) {
                "video" -> FlexMenuTab.MEDIA
                "intro_avengers", "pembuka", "penutup", "foto", "gerak" -> FlexMenuTab.TAMPILAN
                else -> FlexMenuTab.TAMPILAN
            }
            state.copy(
                scenes = list,
                currentSceneIndex = insertIdx,
                currentPageIndex = 0,
                activeMenuTab = tab
            )
        }
        recalculateTotals()
        autoSave()
        if (layout == "intro_avengers") {
            setStatus("Intro sinematik ditambahkan setelah adegan terpilih.")
        } else {
            setStatus("Adegan ${newScene.layout} ditambahkan.")
        }
    }

    fun importBookToScenes(book: BookItem) {
        stopPlayback()
        val kind = BookKind.fromId(book.kindId)
        val built = mutableListOf<SceneItem>()
        val metaLines = listOfNotNull(
            book.subtitle.takeIf { it.isNotBlank() },
            book.organization.takeIf { it.isNotBlank() },
            book.author.takeIf { it.isNotBlank() }?.let { "Oleh $it" }
        ).joinToString("\n")

        built.add(
            SceneItem(
                layout = "pembuka",
                title = book.title.ifBlank { kind.label },
                body = metaLines.ifBlank { kind.label },
                text = listOfNotNull(
                    book.title.takeIf { it.isNotBlank() },
                    book.subtitle.takeIf { it.isNotBlank() }
                ).joinToString(". "),
                ps = 0,
                av = true
            )
        )

        book.chapters.forEach { ch ->
            if (ch.title.isNotBlank() || ch.body.isNotBlank()) {
                val contentText = ch.body.ifBlank { ch.title }
                built.add(
                    SceneItem(
                        layout = "poin",
                        title = ch.title.ifBlank { "Bab" },
                        body = contentText,
                        text = "${ch.title}. $contentText".take(1400),
                        cap = true,
                        av = true
                    )
                )
            }
        }

        val contactLines = listOfNotNull(
            book.website.takeIf { it.isNotBlank() },
            book.email.takeIf { it.isNotBlank() },
            book.phone.takeIf { it.isNotBlank() },
            book.address.takeIf { it.isNotBlank() }
        )
        if (contactLines.isNotEmpty()) {
            built.add(
                SceneItem(
                    layout = "penutup",
                    title = book.organization.ifBlank { "Terima Kasih" },
                    body = contactLines.joinToString("\n"),
                    text = "Terima kasih telah menyimak profil ${book.title.ifBlank { "kami" }}.",
                    ps = 1,
                    av = true
                )
            )
        }

        _uiState.update { st ->
            st.copy(
                projectName = book.title.ifBlank { st.projectName },
                scenes = built,
                currentSceneIndex = 0,
                currentPageIndex = 0,
                activeMenuTab = FlexMenuTab.ADEGAN,
                statusMessage = "Buku \"${book.title.ifBlank { kind.label }}\" diubah menjadi ${built.size} slide.",
                isStatusError = false
            )
        }
        recalculateTotals()
        autoSave()
    }

    fun moveCurrentScene(delta: Int) {
        _uiState.update { state ->
            val i = state.currentSceneIndex
            val j = i + delta
            if (i !in state.scenes.indices || j !in state.scenes.indices) return@update state
            val list = state.scenes.toMutableList()
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
            state.copy(scenes = list, currentSceneIndex = j)
        }
        recalculateTotals()
        autoSave()
    }

    fun deleteCurrentScene() {
        _uiState.update { state ->
            if (state.scenes.size <= 1) {
                return@update state.copy(
                    statusMessage = "Minimal harus ada 1 adegan.",
                    isStatusError = true
                )
            }
            val list = state.scenes.toMutableList()
            list.removeAt(state.currentSceneIndex)
            val nextIdx = state.currentSceneIndex.coerceAtMost(list.lastIndex)
            state.copy(scenes = list, currentSceneIndex = nextIdx, currentPageIndex = 0)
        }
        recalculateTotals()
        autoSave()
    }

    // ---- Media Pickers ----

    fun setSceneBackgroundMedia(uri: Uri, isVideo: Boolean) {
        val copied = mediaHelper.copyUriToCache(uri, "scene_media", if (isVideo) "vid" else "img")
        val path = copied?.first?.absolutePath ?: uri.toString()
        val dur = if (isVideo) mediaHelper.probeDurationSec(path) else 0f
        updateCurrentScene { sc ->
            sc.copy(
                bgUri = path,
                bgIsVideo = isVideo,
                bgLabel = copied?.first?.name ?: "Media terpilih",
                mediaDurationSec = dur,
                layout = if (isVideo && sc.layout != "video") "video" else sc.layout,
                sg = if (isVideo && dur > 0f) sc.sg.copy(videoDurationSec = dur) else sc.sg
            )
        }
        setStatus(if (isVideo) "Video klip dipasang (${String.format("%.1f", dur)} dtk)." else "Gambar latar dipasang.")
    }

    fun clearSceneBackgroundMedia() {
        updateCurrentScene { it.copy(bgUri = null, bgIsVideo = false, bgLabel = "", mediaDurationSec = 0f) }
        setStatus("Latar / klip dihapus.")
    }

    fun addPhotoSlideImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val existing = currentScene.imgs.toMutableList()
        for (u in uris) {
            if (existing.size >= 10) break
            val copied = mediaHelper.copyUriToCache(u, "photo_slides", "ph")
            if (copied != null) existing.add(copied.first.absolutePath)
        }
        updateCurrentScene { it.copy(imgs = existing.take(10)) }
        setStatus("${existing.size}/10 foto di slide ini.")
    }

    fun removePhotoSlideImage(idx: Int) {
        updateCurrentScene { sc ->
            val list = sc.imgs.toMutableList()
            if (idx in list.indices) list.removeAt(idx)
            sc.copy(imgs = list)
        }
    }

    fun addMontageImages(uris: List<Uri>, forScene: Boolean, insertIndex: Int = -1) {
        val paths = uris.mapNotNull { mediaHelper.copyUriToCache(it, "montage", "mon")?.first?.absolutePath }
        if (paths.isEmpty()) return
        if (insertIndex >= 0) {
            updateCurrentScene { sc ->
                val niList = sc.ni.toMutableList()
                if (insertIndex in niList.indices) {
                    val q = niList[insertIndex]
                    niList[insertIndex] = q.copy(montageUris = (q.montageUris + paths).take(20))
                }
                sc.copy(ni = niList)
            }
        } else if (forScene) {
            updateCurrentScene { it.copy(monUris = (it.monUris + paths).take(20)) }
        } else {
            _uiState.update { it.copy(sharedMontageUris = (it.sharedMontageUris + paths).take(12)) }
        }
        setStatus("${paths.size} foto montase ditambahkan.")
    }

    fun addOverlayPhotos(uris: List<Uri>) {
        val paths = uris.mapNotNull { mediaHelper.copyUriToCache(it, "overlay", "ov")?.first?.absolutePath }
        if (paths.isEmpty()) return
        updateCurrentScene { sc -> sc.copy(ovUris = (sc.ovUris + paths).take(3)) }
        setStatus("Foto kecil di atas video ditambahkan.")
    }

    fun setBackgroundMusic(uri: Uri) {
        val copied = mediaHelper.copyUriToCache(uri, "music", "bgm")
        val path = copied?.first?.absolutePath ?: uri.toString()
        _uiState.update {
            it.copy(music = it.music.copy(uriString = path, name = copied?.first?.name ?: "Musik terpilih"))
        }
        setStatus("Musik latar siap: ${copied?.first?.name ?: "MP3/WAV"}.")
    }

    fun clearBackgroundMusic() {
        mediaHelper.stopBackgroundMusic()
        _uiState.update {
            it.copy(music = it.music.copy(uriString = null, name = "Belum ada musik."))
        }
    }

    fun setMusicVolume(percent: Int) {
        _uiState.update { it.copy(music = it.music.copy(volumePercent = percent.coerceIn(0, 100))) }
        mediaHelper.setBackgroundMusicVolume(percent / 100f)
    }

    fun setMusicDucking(duck: Boolean) {
        _uiState.update { it.copy(music = it.music.copy(duckDuringNarration = duck)) }
    }

    // ---- Avatar ----

    fun updateAvatar(transform: (AvatarConfig) -> AvatarConfig) {
        _uiState.update { it.copy(avatar = transform(it.avatar)) }
        autoSave()
    }

    fun setAvatarCustomImage(uri: Uri) {
        val copied = mediaHelper.copyUriToCache(uri, "avatar", "av")
        if (copied != null) {
            updateAvatar { it.copy(customUri = copied.first.absolutePath) }
            setStatus("Gambar / foto wajah avatar terpasang.")
        }
    }

    // ---- Video Text / Segments / Edu / Ad / Intro ----

    fun addVideoTextItem() {
        updateCurrentScene { sc ->
            val last = sc.tv.items.lastOrNull()
            val start = if (last != null) last.startSec + last.durSec + 0.3f else 0.5f
            val newItem = VideoTextItem(
                text = "Judul atau keterangan ${sc.tv.items.size + 1}",
                startSec = start
            )
            val th = if (sc.tv.themeIndex < 0) 0 else sc.tv.themeIndex
            sc.copy(tv = sc.tv.copy(themeIndex = th, items = sc.tv.items + newItem))
        }
    }

    fun applyVideoTextThemeToAll() {
        val curTv = currentScene.tv
        if (curTv.themeIndex < 0) {
            setStatus("Pilih tema tulisan video dulu.", true)
            return
        }
        _uiState.update { state ->
            state.copy(scenes = state.scenes.map { sc ->
                if (sc.layout == "video") sc.copy(tv = sc.tv.copy(themeIndex = curTv.themeIndex, deco = curTv.deco)) else sc
            })
        }
        setStatus("Tema \"${StudioCatalogs.TH_THEMES[curTv.themeIndex].name}\" dipakai di semua adegan video.")
    }

    fun cutVideoAtTime(cutSec: Float) {
        updateCurrentScene { sc ->
            val maxDur = max(sc.mediaDurationSec, 10f)
            if (cutSec <= 0.3f || cutSec >= maxDur - 0.3f) return@updateCurrentScene sc
            val cuts = (sc.sg.cutsSec + cutSec).distinct().sorted()
            val rates = sc.sg.rates.toMutableList()
            while (rates.size < cuts.size + 1) rates.add(1f)
            sc.copy(sg = sc.sg.copy(cutsSec = cuts, rates = rates, videoDurationSec = maxDur))
        }
        setStatus("Video dipotong di detik ${String.format("%.1f", cutSec)}.")
    }

    fun applyEduPreset() {
        _uiState.update { state ->
            val sc = state.scenes.getOrNull(state.currentSceneIndex) ?: return@update state
            val dur = max(StudioDurationHelpers.sceneDurationSec(sc), 12f)
            val sampleScript = sc.text.ifBlank {
                "Tahukah kamu? Video edukasi vertikal dengan caption bergerak bikin penonton bertahan tiga kali lebih lama."
            }
            val caps = StudioDurationHelpers.parseCaptionInput(sampleScript, dur)
            val updated = sc.copy(
                layout = "video",
                cap = false,
                ed = sc.ed.copy(
                    active = true,
                    themeIndex = if (sc.ed.themeIndex < 0) 0 else sc.ed.themeIndex,
                    captions = if (sc.ed.captions.isEmpty()) caps else sc.ed.captions,
                    keywords = if (sc.ed.keywords.isEmpty()) {
                        listOf(EduKeywordItem(startSec = 0.5f, durSec = 3f, text = "TIPS EDUKASI", sub = "Simak sampai selesai"))
                    } else sc.ed.keywords,
                    chats = if (sc.ed.chats.isEmpty()) {
                        listOf(
                            EduChatItem(timeSec = 1f, side = "l", text = "Gimana cara bikin konten menarik?"),
                            EduChatItem(timeSec = 2.6f, side = "r", text = "Pakai caption, chat & B-roll bertema!")
                        )
                    } else sc.ed.chats
                )
            )
            val list = state.scenes.toMutableList().apply { set(state.currentSceneIndex, updated) }
            state.copy(orientation = OrientationMode.PORTRAIT_9_16, scenes = list)
        }
        recalculateTotals()
        setStatus("Preset Konten Edukasi 9:16 + hiasan tema diaktifkan.")
    }

    fun addEduBroll(uri: Uri, isVideo: Boolean, mode: String) {
        val copied = mediaHelper.copyUriToCache(uri, "broll", if (isVideo) "brv" else "bri") ?: return
        updateCurrentScene { sc ->
            val last = sc.ed.brolls.lastOrNull()
            val start = if (last != null) last.startSec + last.durSec + 0.5f else 1.5f
            val br = EduBrollItem(
                startSec = start,
                durSec = 4f,
                uriString = copied.first.absolutePath,
                isVideo = isVideo,
                mode = mode,
                label = copied.first.name
            )
            sc.copy(ed = sc.ed.copy(active = true, brolls = sc.ed.brolls + br))
        }
        setStatus("B-roll ditambahkan ($mode).")
    }

    fun applyAdPreset(preset: AdPresetSpec) {
        updateCurrentScene { sc ->
            sc.copy(
                cap = false,
                ik = AdStyleConfig(
                    on = true,
                    cam = preset.cam,
                    tr = preset.tr,
                    fil = preset.fil,
                    badge = preset.badge,
                    cta = preset.cta,
                    colHex = preset.colHex,
                    col2Hex = preset.col2Hex,
                    shine = preset.shine
                )
            )
        }
        setStatus("Gaya iklan \"${preset.name}\" dipasang.")
    }

    fun addCinematicInsert() {
        updateCurrentScene { sc ->
            if (sc.ni.size >= 4) return@updateCurrentScene sc
            val last = sc.ni.lastOrNull()
            val t = if (last != null) last.startSec + last.durSec + 0.5f else 0f
            val avIdx = StudioCatalogs.OPN_STYLES.indexOfFirst { it.name == "Montase Avengers" }.coerceAtLeast(0)
            val item = CinematicInsert(
                styleIndex = avIdx,
                startSec = t,
                durSec = 5f,
                title = "JUDUL INTRO",
                line1 = "Subjudul atau tagline Anda",
                sfxEnabled = true,
                muteVideo = sc.layout == "video"
            )
            sc.copy(ni = sc.ni + item)
        }
        recalculateTotals()
        setStatus("Sisipan intro sinematik ditambahkan.")
    }

    fun splitVideoAndInsertIntro(splitSec: Float) {
        val idx = _uiState.value.currentSceneIndex
        val s = currentScene
        if (s.layout != "video" || !s.bgIsVideo) {
            setStatus("Pilih adegan video dulu.", true)
            return
        }
        if (s.audioPath != null || s.cues.isNotEmpty()) {
            setStatus("Hapus narasi AI/cue dulu, atau gunakan '+ Sisipan di adegan ini'.", true)
            return
        }
        val span = if (s.vd > 0f) s.vd else max(s.mediaDurationSec - s.vs, 6f)
        if (splitSec < 0.5f || splitSec > span - 0.5f) {
            setStatus("Isi detik pecah antara 0.5 dan ${String.format("%.1f", span - 0.5f)}.", true)
            return
        }
        val avIdx = StudioCatalogs.OPN_STYLES.indexOfFirst { it.name == "Montase Avengers" }.coerceAtLeast(0)
        val firstPart = s.copy(vd = splitSec)
        val introPart = SceneItem(
            layout = "pembuka",
            title = "JUDUL INTRO",
            body = "Subjudul atau tagline Anda",
            ps = avIdx,
            niAuto = true,
            niSfx = true,
            av = false
        )
        val secondPart = s.copy(
            id = UUID.randomUUID().toString(),
            title = "${s.title.ifBlank { "Video" }} (lanjutan)",
            vs = s.vs + splitSec,
            vd = max(0.5f, span - splitSec),
            audioPath = null,
            text = ""
        )
        _uiState.update { st ->
            val list = st.scenes.toMutableList()
            list[idx] = firstPart
            list.add(idx + 1, introPart)
            list.add(idx + 2, secondPart)
            st.copy(scenes = list, currentSceneIndex = idx + 1, activeMenuTab = FlexMenuTab.TAMPILAN)
        }
        recalculateTotals()
        setStatus("Video dipecah di detik ${String.format("%.1f", splitSec)} dan intro disisipkan.")
    }

    // ---- Crowd Sound & Drama Audio ----

    fun addCrowdEffect(type: String, fileUri: Uri? = null) {
        viewModelScope.launch {
            val idx = _uiState.value.currentSceneIndex
            val curSc = _uiState.value.scenes.getOrNull(idx) ?: return@launch
            val nextStart = (curSc.fx.lastOrNull()?.let { it.startSec + it.readyDurationSec } ?: 0f)
            if (type == "berkas" && fileUri != null) {
                val copied = mediaHelper.copyUriToCache(fileUri, "crowd_fx", "fx") ?: return@launch
                val dur = mediaHelper.probeDurationSec(copied.first.absolutePath).coerceAtLeast(1f)
                val fx = CrowdSoundEffect(
                    type = "berkas",
                    name = copied.first.name,
                    startSec = nextStart,
                    durSec = dur,
                    audioPath = copied.first.absolutePath,
                    readyDurationSec = dur
                )
                updateCurrentScene { it.copy(fx = it.fx + fx) }
                setStatus("Efek audio \"${fx.name}\" ditambahkan.")
            } else {
                val dur = when (type) {
                    "sorak" -> 3f
                    "tepuk" -> 4f
                    "ramai" -> 6f
                    else -> 3f
                }
                val title = when (type) {
                    "yel" -> "Yel-yel / slogan"
                    "sorak" -> "Sorak"
                    "tepuk" -> "Tepuk tangan"
                    else -> "Suasana ramai"
                }
                val path = if (type != "yel") mediaHelper.synthesizeWavEffect(type, dur, "s") else null
                val fx = CrowdSoundEffect(
                    type = type,
                    name = title,
                    startSec = nextStart,
                    durSec = dur,
                    text = if (type == "yel") "Maju terus! Pantang menyerah!" else "",
                    audioPath = path,
                    readyDurationSec = if (path != null) dur else 0f
                )
                updateCurrentScene { it.copy(fx = it.fx + fx) }
                setStatus(if (path != null) "$title dibuat (${dur.toInt()} dtk)." else "Isi teks yel-yel lalu klik Buat suara.")
            }
        }
    }

    fun generateOrRebuildCrowdEffect(effectId: String) {
        val fx = currentScene.fx.firstOrNull { it.id == effectId } ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                val path = if (fx.type == "yel") {
                    val res = requestTtsFromColab(fx.text.trim(), _uiState.value.colab.voiceMode)
                    res.first
                } else {
                    mediaHelper.synthesizeWavEffect(fx.type, fx.durSec, fx.sizeCode)
                }
                val dur = mediaHelper.probeDurationSec(path).coerceAtLeast(fx.durSec)
                updateCurrentScene { sc ->
                    sc.copy(fx = sc.fx.map { if (it.id == effectId) it.copy(audioPath = path, readyDurationSec = dur) else it })
                }
                setStatus("${fx.name} siap (${String.format("%.1f", dur)} dtk).")
            } catch (e: Exception) {
                setStatus(e.message ?: "Gagal membuat suara ramai.", true)
            } finally {
                _uiState.update { it.copy(isBusy = false) }
            }
        }
    }

    fun previewCrowdEffect(fx: CrowdSoundEffect) {
        val path = fx.audioPath
        if (path != null) {
            mediaHelper.playAudioFile(path, volume = fx.volume)
        } else {
            setStatus("Buat suaranya dulu sebelum diputar.", true)
        }
    }

    fun previewDramaTheme(themeIndex: Int, volume: Float) {
        if (themeIndex !in StudioCatalogs.AMT_THEMES.indices) {
            setStatus("Pilih tema suara latar drama dulu.", true)
            return
        }
        viewModelScope.launch {
            val name = StudioCatalogs.AMT_THEMES[themeIndex]
            val path = mediaHelper.synthesizeWavEffect("drama_$themeIndex", 5f, "s")
            mediaHelper.playAudioFile(path, volume = volume)
            setStatus("Memutar pratinjau suasana: $name.")
        }
    }

    // ---- Colab Connection, Recording & AI TTS ----

    fun updateColabCode(code: String) {
        _uiState.update { it.copy(colab = it.colab.copy(connectionCode = code)) }
    }

    fun connectToColab() {
        val code = _uiState.value.colab.connectionCode
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            setStatus("Menghubungkan ke Colab...")
            val res = colabClient.checkHealth(code)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    colab = it.colab.copy(connected = res.connected, gpuInfo = res.gpu)
                )
            }
            if (res.connected) {
                setStatus("Terhubung ke Colab (${res.gpu}).")
                autoSave()
            } else {
                setStatus(res.message, true)
            }
        }
    }

    fun updateColabConfig(transform: (ColabConfig) -> ColabConfig) {
        _uiState.update { it.copy(colab = transform(it.colab)) }
    }

    fun toggleVoiceRecording() {
        if (_uiState.value.colab.isRecording) {
            recordTimerJob?.cancel()
            val file = mediaHelper.stopVoiceRecording(discard = false)
            val dur = file?.let { mediaHelper.probeDurationSec(it.absolutePath) } ?: 0f
            _uiState.update {
                it.copy(
                    colab = it.colab.copy(
                        isRecording = false,
                        refAudioPath = file?.absolutePath,
                        refAudioDurationSec = dur
                    )
                )
            }
            setStatus("Rekaman suara contoh tersimpan (${String.format("%.1f", dur)} dtk).")
        } else {
            runCatching {
                mediaHelper.startVoiceRecording()
                _uiState.update { it.copy(colab = it.colab.copy(isRecording = true, recordingElapsedSec = 0)) }
                recordTimerJob?.cancel()
                recordTimerJob = viewModelScope.launch {
                    while (isActive) {
                        delay(1000L)
                        val next = _uiState.value.colab.recordingElapsedSec + 1
                        _uiState.update { it.copy(colab = it.colab.copy(recordingElapsedSec = next)) }
                        if (next >= 20) {
                            toggleVoiceRecording()
                            break
                        }
                    }
                }
                setStatus("Merekam suara contoh... bicara jelas 5–15 detik lalu klik Stop.")
            }.onFailure { e ->
                setStatus("Gagal merekam suara: ${e.message}", true)
            }
        }
    }

    fun importReferenceAudio(uri: Uri) {
        val copied = mediaHelper.copyUriToCache(uri, "voice_refs", "imp") ?: return
        val dur = mediaHelper.probeDurationSec(copied.first.absolutePath)
        _uiState.update {
            it.copy(colab = it.colab.copy(refAudioPath = copied.first.absolutePath, refAudioDurationSec = dur))
        }
        setStatus("Suara contoh diunggah (${String.format("%.1f", dur)} dtk).")
    }

    fun playReferenceAudio() {
        val p = _uiState.value.colab.refAudioPath
        if (p != null) mediaHelper.playAudioFile(p) else setStatus("Belum ada suara contoh.", true)
    }

    private suspend fun requestTtsFromColab(text: String, overrideMode: String): Pair<String, Float> {
        val col = _uiState.value.colab
        val refB64 = if (overrideMode == "clone") {
            col.refAudioPath?.let { mediaHelper.encodeFileBase64(it) }
        } else null
        val res = colabClient.generateSpeech(
            rawCode = col.connectionCode,
            mode = overrideMode,
            text = text,
            referenceBase64 = refB64,
            referenceText = col.refTranscript,
            style = col.stylePrompt,
            steps = col.steps,
            probeDuration = { mediaHelper.probeDurationSec(it) },
            onProgress = { p -> setStatus("Suara AI: $p") }
        )
        return res.filePath to res.durationSec
    }

    fun generateCurrentSceneNarration() {
        val idx = _uiState.value.currentSceneIndex
        val sc = currentScene
        if (sc.text.isBlank()) {
            setStatus("Isi teks narasi dulu.", true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            setStatus("Mengirim permintaan narasi ke Colab...")
            try {
                val (path, dur) = requestTtsFromColab(sc.text, _uiState.value.colab.voiceMode)
                _uiState.update { st ->
                    val list = st.scenes.toMutableList()
                    if (idx in list.indices) {
                        list[idx] = list[idx].copy(audioPath = path, audioDurationSec = dur)
                    }
                    st.copy(scenes = list, isBusy = false)
                }
                recalculateTotals()
                autoSave()
                setStatus("Narasi adegan ${idx + 1} selesai (${String.format("%.1f", dur)} dtk).")
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false) }
                setStatus(e.message ?: "Gagal membuat suara AI.", true)
            }
        }
    }

    fun generateAllScenesNarration() {
        val scenes = _uiState.value.scenes
        val pendingIndices = scenes.indices.filter { scenes[it].text.isNotBlank() && scenes[it].audioPath == null }
        if (pendingIndices.isEmpty()) {
            setStatus("Semua adegan bernarasi sudah punya suara.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                for ((step, idx) in pendingIndices.withIndex()) {
                    val sc = _uiState.value.scenes[idx]
                    setStatus("Membuat narasi ${step + 1} dari ${pendingIndices.size}...")
                    val (path, dur) = requestTtsFromColab(sc.text, _uiState.value.colab.voiceMode)
                    _uiState.update { st ->
                        val list = st.scenes.toMutableList()
                        list[idx] = list[idx].copy(audioPath = path, audioDurationSec = dur)
                        st.copy(scenes = list)
                    }
                }
                recalculateTotals()
                autoSave()
                setStatus("Semua narasi selesai dibuat.")
            } catch (e: Exception) {
                setStatus(e.message ?: "Terjadi kesalahan saat membuat suara.", true)
            } finally {
                _uiState.update { it.copy(isBusy = false) }
            }
        }
    }

    fun generateAllCuesForCurrentScene() {
        val idx = _uiState.value.currentSceneIndex
        val sc = currentScene
        val todo = sc.cues.filter { it.audioPath == null && it.text.isNotBlank() }
        if (todo.isEmpty()) {
            setStatus("Semua bagian narasi video sudah siap atau kosong.", true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                for ((k, cue) in todo.withIndex()) {
                    setStatus("Membuat narasi video ${k + 1} dari ${todo.size}...")
                    val mode = if (cue.voiceMode == "follow") _uiState.value.colab.voiceMode else cue.voiceMode
                    val (path, dur) = requestTtsFromColab(cue.text, mode)
                    _uiState.update { st ->
                        val list = st.scenes.toMutableList()
                        val updatedCues = list[idx].cues.map {
                            if (it.id == cue.id) it.copy(audioPath = path, audioDurationSec = dur) else it
                        }
                        list[idx] = list[idx].copy(cues = updatedCues)
                        st.copy(scenes = list)
                    }
                }
                recalculateTotals()
                setStatus("Semua suara narasi sesuai video siap!")
            } catch (e: Exception) {
                setStatus(e.message ?: "Gagal membuat suara cue.", true)
            } finally {
                _uiState.update { it.copy(isBusy = false) }
            }
        }
    }

    // ---- Real-Time 30fps Playback Engine ----

    fun playCurrentScene() = startPlaybackRange(
        startIdx = _uiState.value.currentSceneIndex,
        endIdx = _uiState.value.currentSceneIndex,
        playAll = false
    )

    fun playAllScenes() = startPlaybackRange(
        startIdx = 0,
        endIdx = _uiState.value.scenes.lastIndex.coerceAtLeast(0),
        playAll = true
    )

    fun stopPlayback() {
        playJob?.cancel()
        playJob = null
        mediaHelper.stopAllSounds()
        _uiState.update {
            it.copy(
                isPlaying = false,
                isPlayingAll = false,
                playbackSceneTimeSec = 0f,
                playbackTotalElapsedSec = 0f
            )
        }
    }

    private fun startPlaybackRange(startIdx: Int, endIdx: Int, playAll: Boolean) {
        stopPlayback()
        val state = _uiState.value
        if (state.scenes.isEmpty()) return

        playJob = viewModelScope.launch {
            val offsets = StudioDurationHelpers.sceneOffsets(state.scenes)
            val totalDur = StudioDurationHelpers.totalDurationSec(state.scenes)
            _uiState.update {
                it.copy(
                    isPlaying = true,
                    isPlayingAll = playAll,
                    playbackTotalDurationSec = totalDur
                )
            }

            // Background music
            mediaHelper.startBackgroundMusic(state.music.uriString, state.music.volumePercent)

            for (i in startIdx..endIdx) {
                if (!isActive) break
                val sc = _uiState.value.scenes.getOrNull(i) ?: break
                val dur = StudioDurationHelpers.sceneDurationSec(sc)
                _uiState.update {
                    it.copy(
                        currentSceneIndex = i,
                        currentPageIndex = 0,
                        playbackSceneTimeSec = 0f
                    )
                }

                // Trigger scene audio / cues / fx / drama / cinematic boom
                val hasNarration = sc.audioPath != null || sc.cues.any { it.audioPath != null }
                if (hasNarration && _uiState.value.music.duckDuringNarration) {
                    mediaHelper.setBackgroundMusicVolume((_uiState.value.music.volumePercent / 100f) * 0.25f)
                } else {
                    mediaHelper.setBackgroundMusicVolume(_uiState.value.music.volumePercent / 100f)
                }

                if (sc.layout != "video" || sc.cues.isEmpty()) {
                    sc.audioPath?.let { mediaHelper.playAudioFile(it) }
                }

                if (sc.amThemeIndex >= 0) {
                    val amPath = mediaHelper.synthesizeWavEffect("drama_${sc.amThemeIndex}", min(dur, 12f), "s")
                    mediaHelper.playAudioFile(amPath, volume = sc.amVolume)
                }

                if (sc.niSfx && (sc.layout == "pembuka" || sc.layout == "penutup")) {
                    val boomPath = mediaHelper.synthesizeWavEffect("cinematic_boom", min(dur, 6f), "b")
                    mediaHelper.playAudioFile(boomPath, volume = 0.85f)
                }

                val firedCues = mutableSetOf<String>()
                val firedFx = mutableSetOf<String>()
                val firedNi = mutableSetOf<String>()
                val tStartNs = System.nanoTime()

                while (isActive) {
                    val elapsed = (System.nanoTime() - tStartNs) / 1_000_000_000f
                    if (elapsed >= dur) break

                    // Schedule timed narration cues
                    sc.cues.forEach { cue ->
                        val cueT = cue.vt - sc.vs
                        if (cue.audioPath != null && elapsed >= max(0f, cueT) && firedCues.add(cue.id)) {
                            mediaHelper.playAudioFile(cue.audioPath)
                        }
                    }

                    // Schedule crowd fx
                    sc.fx.forEach { fx ->
                        if (fx.audioPath != null && elapsed >= fx.startSec && firedFx.add(fx.id)) {
                            mediaHelper.playAudioFile(fx.audioPath, volume = fx.volume)
                        }
                    }

                    // Schedule cinematic insert boom
                    sc.ni.forEach { ni ->
                        if (ni.sfxEnabled && elapsed >= ni.startSec && firedNi.add(ni.id)) {
                            launch {
                                val p = mediaHelper.synthesizeWavEffect("cinematic_boom", min(ni.durSec, 6f), "b")
                                mediaHelper.playAudioFile(p, volume = 0.85f)
                            }
                        }
                    }

                    val pages = StudioDurationHelpers.splitPages(sc.body)
                    val pageIdx = ((elapsed / dur) * pages.size).toInt().coerceIn(0, (pages.size - 1).coerceAtLeast(0))

                    _uiState.update { st ->
                        st.copy(
                            currentPageIndex = pageIdx,
                            playbackSceneTimeSec = elapsed,
                            playbackTotalElapsedSec = offsets.getOrElse(i) { 0f } + elapsed
                        )
                    }
                    delay(33L) // ~30 fps canvas animation
                }
            }
            stopPlayback()
        }
    }

    // ---- Projects & Exports ----

    fun updateProjectName(name: String) {
        _uiState.update { it.copy(projectName = name) }
        autoSave()
    }

    fun saveProjectNow() {
        val total = StudioDurationHelpers.totalDurationSec(_uiState.value.scenes)
        mediaHelper.saveProjectJson(_uiState.value, total)
        _uiState.update { it.copy(savedProjects = mediaHelper.listSavedProjects()) }
        setStatus("Proyek \"${_uiState.value.projectName}\" disimpan.")
    }

    fun createNewProject() {
        stopPlayback()
        val id = UUID.randomUUID().toString().take(8)
        _uiState.update {
            StudioUiState(
                projectId = id,
                projectName = "Proyek Baru",
                scenes = StudioCatalogs.defaultScenes(),
                colab = it.colab,
                savedProjects = mediaHelper.listSavedProjects()
            )
        }
        saveProjectNow()
    }

    fun loadSavedProject(projectId: String) {
        stopPlayback()
        val loaded = mediaHelper.loadProject(projectId)
        if (loaded != null) {
            _uiState.update {
                loaded.first.copy(
                    savedProjects = mediaHelper.listSavedProjects(),
                    activeModal = null,
                    statusMessage = "Proyek \"${loaded.first.projectName}\" dibuka."
                )
            }
            recalculateTotals()
        } else {
            setStatus("Gagal membuka proyek.", true)
        }
    }

    fun deleteSavedProject(projectId: String) {
        mediaHelper.deleteProject(projectId)
        _uiState.update { it.copy(savedProjects = mediaHelper.listSavedProjects()) }
        setStatus("Proyek dihapus dari daftar lokal.")
    }

    fun exportAndSharePptx() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            setStatus("Menyiapkan file PPTX...")
            try {
                val file = mediaHelper.exportProjectPptx(_uiState.value)
                mediaHelper.shareFile(
                    file,
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "Ekspor Presentasi PPTX"
                )
                setStatus("PPTX siap dibagikan: ${file.name}")
            } catch (e: Exception) {
                setStatus("Gagal ekspor PPTX: ${e.message}", true)
            } finally {
                _uiState.update { it.copy(isBusy = false) }
            }
        }
    }

    fun shareCurrentSceneAudio() {
        val p = currentScene.audioPath
        if (p == null) {
            setStatus("Adegan ini belum memiliki file suara AI.", true)
            return
        }
        val f = java.io.File(p)
        if (!f.exists()) {
            setStatus("File audio tidak ditemukan.", true)
            return
        }
        mediaHelper.shareFile(f, "audio/*", "Bagikan Audio Narasi")
    }

    private fun recalculateTotals() {
        val total = StudioDurationHelpers.totalDurationSec(_uiState.value.scenes)
        _uiState.update { it.copy(playbackTotalDurationSec = total) }
    }

    private fun autoSave() {
        val now = System.currentTimeMillis()
        if (now - lastLoadedProjectListRefresh > 800L) {
            lastLoadedProjectListRefresh = now
            saveCurrentProjectSilently()
        }
    }

    private fun saveCurrentProjectSilently() {
        val total = StudioDurationHelpers.totalDurationSec(_uiState.value.scenes)
        mediaHelper.saveProjectJson(_uiState.value, total)
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
        mediaHelper.stopVoiceRecording(discard = true)
    }
}
