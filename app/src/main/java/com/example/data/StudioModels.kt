package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class FlexMenuTab(val label: String, val subtitle: String) {
    ADEGAN("Adegan", "Daftar & urutan slide"),
    TAMPILAN("Tampilan", "Tata letak & animasi"),
    TEKS("Teks", "Judul, isi & tulisan video"),
    MEDIA("Media", "Latar, potong & edukasi"),
    NARASI("Narasi", "Suara AI, cue & drama"),
    EFEK("Efek", "Intro Avengers & iklan"),
    SUARA_AI("Suara AI", "Koneksi Colab & kloning"),
    AVATAR("Avatar", "Presenter & kalibrasi"),
    MUSIK("Musik", "Musik latar & volume"),
    PROYEK("Proyek", "Simpan & kelola proyek"),
    SOSMED("Sosmed", "Format & unggah medsos"),
    BUKU_PROFIL("Buku Profil", "Buat & ekspor buku PDF")
}

enum class OrientationMode(val label: String, val ratioText: String) {
    LANDSCAPE_16_9("16:9", "1280×720"),
    PORTRAIT_9_16("9:16", "720×1280")
}

enum class SubtitleGlobalMode(val id: String, val label: String) {
    FOLLOW_SCENE("scene", "Subtitle: ikuti tiap adegan"),
    SHOW_ALL("on", "Subtitle: tampilkan semua"),
    HIDE_ALL("off", "Subtitle: sembunyikan semua")
}

data class NarrationCue(
    val id: String = UUID.randomUUID().toString(),
    val vt: Float = 0f,
    val text: String = "",
    val voiceMode: String = "follow", // "follow", "clone", "female", "male"
    val audioPath: String? = null,
    val audioDurationSec: Float = 0f
)

data class VideoTextItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "Teks baru",
    val sub: String = "",
    val startSec: Float = 0.5f,
    val durSec: Float = 4.0f,
    val animOverride: String = "", // "" = follow theme
    val sizeScale: Int = 56,
    val posX: Float = 50f,
    val posY: Float = 82f
)

data class VideoTextConfig(
    val themeIndex: Int = -1,
    val deco: Boolean = true,
    val fullClip: Boolean = false,
    val keepOrigAudio: Boolean = false,
    val tickerInfo: String = "Info terkini",
    val items: List<VideoTextItem> = emptyList()
)

data class SpeedSegment(
    val id: String = UUID.randomUUID().toString(),
    val endSec: Float = 5f,
    val rate: Float = 1f // 0f = lewati (skip), 0.25f..4f
)

data class SegmentCutConfig(
    val cutsSec: List<Float> = emptyList(),
    val rates: List<Float> = listOf(1f),
    val videoDurationSec: Float = 0f
)

data class EduCaptionItem(
    val id: String = UUID.randomUUID().toString(),
    val startSec: Float = 0f,
    val endSec: Float = 3f,
    val text: String = ""
)

data class EduChatItem(
    val id: String = UUID.randomUUID().toString(),
    val timeSec: Float = 1f,
    val side: String = "l", // "l" or "r"
    val text: String = ""
)

data class EduBrollItem(
    val id: String = UUID.randomUUID().toString(),
    val startSec: Float = 2f,
    val durSec: Float = 4f,
    val uriString: String? = null,
    val isVideo: Boolean = false,
    val mode: String = "penuh", // "penuh", "pas", "ponsel"
    val label: String = "Media B-roll"
)

data class EduKeywordItem(
    val id: String = UUID.randomUUID().toString(),
    val startSec: Float = 0.5f,
    val durSec: Float = 3f,
    val text: String = "KATA KUNCI",
    val sub: String = ""
)

data class EduContentConfig(
    val active: Boolean = false,
    val themeIndex: Int = -1,
    val decoMode: String = "all", // "all", "brol", "off"
    val autoZoomCuts: Boolean = false,
    val captionSize: Int = 44,
    val captionPosY: Int = 78,
    val chatLifeSec: Float = 6f,
    val keywordPosY: Int = 30,
    val captions: List<EduCaptionItem> = emptyList(),
    val chats: List<EduChatItem> = emptyList(),
    val brolls: List<EduBrollItem> = emptyList(),
    val keywords: List<EduKeywordItem> = emptyList()
)

data class AdStyleConfig(
    val on: Boolean = false,
    val cam: String = "", // "", "in", "out", "punch", "beat", "geser", "goyang"
    val tr: String = "",  // "", "kilat", "sapu", "bilah", "lingkaran", "gelap"
    val fil: String = "", // "", "cerah", "hangat", "dingin", "drama", "bw"
    val badge: String = "",
    val cta: String = "",
    val ctaSub: String = "",
    val ctaLastSec: Float = 0f,
    val colHex: String = "#FF2D55",
    val col2Hex: String = "#FFD400",
    val shine: Boolean = true
)

data class AdCardItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Kartu",
    val subtitle: String = "Keterangan",
    val uriString: String? = null
)

data class AdSceneConfig(
    val mode: String = "", // "", "presenter", "floating", "carousel"
    val pal: String = "biru",
    val title: String = "Judul Layanan Anda",
    val desc: String = "Tulis penjelasan singkat tentang layanan Anda di sini.",
    val b1: String = "Daftar",
    val b2: String = "Info Lengkap",
    val link: String = "Lihat paket dan harga",
    val leftWord: String = "ada",
    val rightWord: String = "untuk itu.",
    val presenterX: Float = 74f,
    val presenterScale: Float = 100f,
    val cards: List<AdCardItem> = emptyList()
)

data class CrowdSoundEffect(
    val id: String = UUID.randomUUID().toString(),
    val type: String = "sorak", // "yel", "sorak", "tepuk", "ramai", "berkas"
    val name: String = "Sorak",
    val startSec: Float = 0f,
    val durSec: Float = 3f,
    val volume: Float = 0.9f,
    val sizeCode: String = "s", // k, s, b, x
    val modeCode: Int = 0, // yel: 0 serempak, 1 panggil-jawab, 2 ulang 3x
    val text: String = "",
    val cheerAfter: Boolean = false,
    val audioPath: String? = null,
    val readyDurationSec: Float = 0f
)

data class CinematicInsert(
    val id: String = UUID.randomUUID().toString(),
    val styleIndex: Int = 0,
    val startSec: Float = 0f,
    val durSec: Float = 5f,
    val title: String = "JUDUL INTRO",
    val line1: String = "Subjudul atau tagline Anda",
    val line2: String = "",
    val line3: String = "",
    val textAnim: Int = 0, // 0 naik+muncul, 1 zoom, 2 ketik, 3 geser kiri
    val sfxEnabled: Boolean = true,
    val muteVideo: Boolean = true,
    val montageUris: List<String> = emptyList()
)

data class SceneItem(
    val id: String = UUID.randomUUID().toString(),
    val layout: String = "judul",
    val title: String = "",
    val body: String = "",
    val text: String = "", // Narasi AI
    val cap: Boolean = false,
    val av: Boolean = true,
    val fit: String? = null, // "pas" / "penuh"
    val bgUri: String? = null,
    val bgIsVideo: Boolean = false,
    val bgLabel: String = "",
    val audioPath: String? = null,
    val audioDurationSec: Float = 0f,
    val vs: Float = 0f, // clip start sec
    val vd: Float = 0f, // manual dur sec
    val va: String = "mute", // "mute", "low", "full"
    val mediaDurationSec: Float = 0f,
    // Foto slide & Pembuka/Penutup & Gerak
    val ps: Int = 0, // opening/closing or photo style index
    val pMixStyles: List<Int> = emptyList(),
    val pt: Int = 0, // opening text anim: 0..3
    val ft: Int = 2, // photo text effect: 2 ketik, 0 muncul
    val fp: Int = 0, // photo text pos: 0 bawah, 1 tengah, 2 atas
    val fc: Boolean = true, // typing sound
    val imgs: List<String> = emptyList(), // max 10 photos for "foto"
    val monUris: List<String> = emptyList(), // montage photos per opening/closing scene
    val niAuto: Boolean = false,
    val niSfx: Boolean = false,
    // Animasi gerak ("gerak")
    val gt: Int = 0,
    val gs: Float = 1f, // 0.5 .. 2.0
    val gd: Float = 6f, // min duration
    val gp: Int = 0, // 0 tengah, 1 bawah, 2 atas, 3 tanpa teks
    val ga: Int = 0, // 0 pudar, 1 naik, 2 zoom, 3 ketik
    // Tema tulisan video
    val tv: VideoTextConfig = VideoTextConfig(),
    // Foto di atas video (max 3)
    val ovs: Int = 0,
    val ovUris: List<String> = emptyList(),
    // Narasi sesuai video (cues)
    val cues: List<NarrationCue> = emptyList(),
    val cueAutoFit: Boolean = true,
    val cueMaxRate: Float = 1.25f,
    // Potong & kecepatan
    val sg: SegmentCutConfig = SegmentCutConfig(),
    // Konten edukasi
    val ed: EduContentConfig = EduContentConfig(),
    // Gaya iklan & Adegan iklan
    val ik: AdStyleConfig = AdStyleConfig(),
    val ad: AdSceneConfig = AdSceneConfig(),
    // Suara ramai & Suara latar drama
    val fx: List<CrowdSoundEffect> = emptyList(),
    val amThemeIndex: Int = -1,
    val amVolume: Float = 0.45f,
    val amContinuePrev: Boolean = false,
    val amStopPrev: Boolean = false,
    val amMinHoldSec: Float = 0f,
    // Intro sinematik sisipan (max 4)
    val ni: List<CinematicInsert> = emptyList()
)

data class AvatarConfig(
    val type: String = "", // "", f1..f3, m1..m3, "foto", "img"
    val skin: Int = 0,
    val clothingColor: String = "", // "", a, b, r, g, u, k, w
    val pos: String = "r", // "r", "l"
    val size: String = "m", // "s", "m", "l"
    val customUri: String? = null,
    val photoConsent: Boolean = false,
    val showAiLabel: Boolean = true,
    val bodyStyle: String = "f", // "f", "m", ""
    val photoZoom: Float = 0.8f,
    val photoShiftX: Float = 0f,
    val photoShiftY: Float = 0f,
    val headWidth: Float = 0.8f,
    val mouthY: Float = -0.44f,
    val mouthX: Float = 0f,
    val mouthWidth: Float = 0.38f,
    val pngMouthX: Float = 50f,
    val pngMouthY: Float = 38f,
    val pngMouthW: Float = 12f
)

data class MusicConfig(
    val uriString: String? = null,
    val name: String = "Belum ada musik.",
    val volumePercent: Int = 25,
    val duckDuringNarration: Boolean = true
)

data class ColabConfig(
    val connectionCode: String = "",
    val connected: Boolean = false,
    val gpuInfo: String = "",
    val voiceMode: String = "clone", // "clone", "female", "male"
    val refAudioPath: String? = null,
    val refAudioDurationSec: Float = 0f,
    val refTranscript: String = "",
    val stylePrompt: String = "",
    val steps: Int = 10,
    val isRecording: Boolean = false,
    val recordingElapsedSec: Int = 0
)

data class SavedProjectSummary(
    val id: String,
    val name: String,
    val sceneCount: Int,
    val totalDurationSec: Float,
    val updatedAtText: String,
    val statusText: String
)

data class StudioThemeSpec(
    val name: String,
    val bg: Color,
    val bg2: Color,
    val ink: Color,
    val accent: Color,
    val artKey: String? = null
)

data class LayoutSpec(
    val id: String,
    val label: String
)

data class StudioUiState(
    val projectId: String = "default_proj",
    val projectName: String = "Proyek baru",
    val themeIndex: Int = 0,
    val orientation: OrientationMode = OrientationMode.LANDSCAPE_16_9,
    val subtitleGlobalMode: SubtitleGlobalMode = SubtitleGlobalMode.FOLLOW_SCENE,
    val embedAudioInPptx: Boolean = true,
    val showTimerOnCanvas: Boolean = true,
    val scenes: List<SceneItem> = emptyList(),
    val currentSceneIndex: Int = 0,
    val currentPageIndex: Int = 0,
    val sharedMontageUris: List<String> = emptyList(),
    val avatar: AvatarConfig = AvatarConfig(),
    val music: MusicConfig = MusicConfig(),
    val colab: ColabConfig = ColabConfig(),
    val activeMenuTab: FlexMenuTab = FlexMenuTab.TAMPILAN,
    val isPlaying: Boolean = false,
    val isPlayingAll: Boolean = false,
    val isBusy: Boolean = false,
    val fullscreenPreview: Boolean = false,
    val playbackSceneTimeSec: Float = 0f,
    val playbackTotalElapsedSec: Float = 0f,
    val playbackTotalDurationSec: Float = 0f,
    val statusMessage: String = "Tambah teks narasi, buat suara AI, lalu ekspor PPTX atau Video.",
    val isStatusError: Boolean = false,
    val savedProjects: List<SavedProjectSummary> = emptyList(),
    val selectedSocialPlatformIndex: Int = 0,
    val socialFitMode: String = "pas",
    val socialRangeMode: String = "all",
    val socialCaption: String = "",
    val socialHashtags: String = "#video #presentasi #edukasi",
    val activeModal: String? = null // null, "proyek", "sosmed", "ekspor"
)
