package com.example.buku

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class BookKind(
    val id: String,
    val label: String,
    val emoji: String,
    val accentColor: Color,
    val defaultChapters: List<String>
) {
    APP(
        id = "app",
        label = "Profil Aplikasi",
        emoji = "📱",
        accentColor = Color(0xFF6366F1),
        defaultChapters = listOf("Tentang Aplikasi", "Fitur Utama", "Teknologi", "Cara Instalasi", "Roadmap", "Dukungan")
    ),
    PRIBADI(
        id = "pribadi",
        label = "Profil Pribadi",
        emoji = "🧑‍💼",
        accentColor = Color(0xFFEC4899),
        defaultChapters = listOf("Tentang Saya", "Pendidikan", "Pengalaman", "Keahlian", "Prestasi", "Minat & Hobi")
    ),
    PERUSAHAAN(
        id = "perusahaan",
        label = "Profil Perusahaan",
        emoji = "🏢",
        accentColor = Color(0xFF0EA5E9),
        defaultChapters = listOf("Tentang Perusahaan", "Visi & Misi", "Layanan", "Struktur Organisasi", "Portofolio", "Klien & Mitra")
    ),
    USAHA(
        id = "usaha",
        label = "Profil Usaha",
        emoji = "🏪",
        accentColor = Color(0xFFF59E0B),
        defaultChapters = listOf("Cerita Usaha", "Produk", "Keunggulan", "Daftar Harga", "Testimoni", "Cara Pemesanan")
    ),
    PANDUAN(
        id = "panduan",
        label = "Buku Panduan",
        emoji = "📖",
        accentColor = Color(0xFF10B981),
        defaultChapters = listOf("Pendahuluan", "Persiapan", "Langkah Penggunaan", "Tips & Trik", "FAQ", "Penutup")
    );

    companion object {
        fun fromId(id: String): BookKind = entries.firstOrNull { it.id == id } ?: APP
    }
}

enum class BukuNavSection(val label: String) {
    DASHBOARD("Dashboard"),
    BUAT_EDIT("Buat / Edit Buku"),
    KOLEKSI("Koleksi Buku"),
    GALERI("Galeri Cover (100)"),
    BACA("Baca & Ekspor PDF"),
    PANDUAN("Panduan Singkat")
}

enum class BukuDesignerTab(val label: String) {
    TEMA("Tema (100)"),
    IKON("Ikon & Lingkaran"),
    GARIS("Garis (35 Gaya)"),
    WARNA("Warna & Palet")
}

enum class PdfPaperSize(val label: String, val widthMm: Float, val heightMm: Float) {
    A4("A4 (210 × 297 mm)", 210f, 297f),
    LEGAL("Legal / Folio (216 × 356 mm)", 215.9f, 355.6f),
    F4("F4 (215 × 330 mm)", 215f, 330f),
    LETTER("Letter (216 × 279 mm)", 215.9f, 279.4f)
}

enum class PdfLayoutMode(val label: String) {
    FLOW("Padat (hemat halaman)"),
    PER_CHAPTER("Satu bab per halaman")
}

data class ChapterEntry(
    val title: String = "",
    val body: String = ""
)

data class LampiranPhoto(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String = "",
    val caption: String = ""
)

data class LampiranPage(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Lampiran 1",
    val themeIndex: Int = 0, // 0..29 (30 TH themes)
    val photos: List<LampiranPhoto> = emptyList()
)

data class WatermarkConfig(
    val mode: String = "none", // "none", "text", "logo"
    val text: String = "",
    val logoUri: String? = null,
    val position: String = "c", // "c" tengah, "b" pojok kanan bawah, "t" berulang, "f" di tiap foto
    val opacity: Float = 0.18f
)

data class CoverConfig(
    val customIcon: String = "", // "" = auto from BookKind
    val iconCircleHex: String = "", // "" = default white/glass
    val lineStyle: Int? = null, // 0..35; null = auto (0 for M, 1 for others)
    val lineColorHex: String = "",
    val lineWidth: Float = 3f,
    val lineOpacity: Float = 1f,
    val lineDashMode: Int = 0, // 0 Solid, 1 Putus, 2 Titik, 3 Titik-garis
    val flipX: Boolean = false,
    val flipY: Boolean = false,
    val customBgHex: String = "",
    val customAccentHex: String = "",
    val customTextHex: String = ""
)

data class BookItem(
    val id: String = "",
    val kindId: String = "app",
    val title: String = "",
    val subtitle: String = "",
    val author: String = "",
    val organization: String = "",
    val coverId: String = "A1", // A1..A25, F1..F25, D1..D25, M1..M25
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String = "",
    val chapters: List<ChapterEntry> = BookKind.APP.defaultChapters.map { ChapterEntry(it, "") },
    val coverConfig: CoverConfig = CoverConfig(),
    val lampiran: List<LampiranPage> = emptyList(),
    val watermark: WatermarkConfig = WatermarkConfig(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class BukuUiState(
    val books: List<BookItem> = emptyList(),
    val section: BukuNavSection = BukuNavSection.DASHBOARD,
    val editorBook: BookItem = BookItem(),
    val readingBookId: String? = null,
    val searchQuery: String = "",
    val filterKindId: String = "",
    val coverCategory: String = "A", // A, F, D, M
    val galleryCategory: String = "A",
    val designerTab: BukuDesignerTab = BukuDesignerTab.TEMA,
    val paperSize: PdfPaperSize = PdfPaperSize.A4,
    val isLandscapePdf: Boolean = false,
    val pdfLayoutMode: PdfLayoutMode = PdfLayoutMode.FLOW,
    val statusMessage: String = "Kelola buku profil & ekspor ke PDF.",
    val isBusy: Boolean = false
)
