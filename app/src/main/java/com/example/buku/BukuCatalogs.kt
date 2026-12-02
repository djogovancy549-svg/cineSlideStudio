package com.example.buku

import androidx.compose.ui.graphics.Color

data class BookPaletteSpec(
    val bg: Color,
    val accent: Color,
    val text: Color,
    val secondary: Color,
    val alt: Color = secondary
)

data class LampiranThemeSpec(
    val name: String,
    val styleCode: String, // cl, po, fi, fr, bd, ov, rd, tp, sp, mg, hd, cn, ds, sc, sd
    val bg: Color,
    val accent: Color,
    val ink: Color
)

data class BukuBannerSlide(
    val emoji: String,
    val color: Color,
    val title: String,
    val subtitle: String
)

object BukuCatalogs {
    // 10 color palettes matching PAL in Index.html
    val PAL: List<BookPaletteSpec> = listOf(
        BookPaletteSpec(Color(0xFFFFFFFF), Color(0xFF2563EB), Color(0xFF0F172A), Color(0xFFDBEAFE)),
        BookPaletteSpec(Color(0xFF2563EB), Color(0xFFFDE047), Color(0xFFFFFFFF), Color(0xFF60A5FA)),
        BookPaletteSpec(Color(0xFFF97316), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFB923C)),
        BookPaletteSpec(Color(0xFFFFFFFF), Color(0xFF059669), Color(0xFF0F172A), Color(0xFFD1FAE5)),
        BookPaletteSpec(Color(0xFF0F2742), Color(0xFFC9A227), Color(0xFFFFFFFF), Color(0xFF1D4373)),
        BookPaletteSpec(Color(0xFFFAF6EE), Color(0xFFB3862E), Color(0xFF1B2A41), Color(0xFFEFE6D2)),
        BookPaletteSpec(Color(0xFF10B981), Color(0xFFFEF08A), Color(0xFFFFFFFF), Color(0xFF34D399)),
        BookPaletteSpec(Color(0xFFFBBF24), Color(0xFF1E3A8A), Color(0xFF1F2937), Color(0xFFFDE68A)),
        BookPaletteSpec(Color(0xFFFFFFFF), Color(0xFFE11D48), Color(0xFF1F2937), Color(0xFFFFE4EA)),
        BookPaletteSpec(Color(0xFF38BDF8), Color(0xFF0C4A6E), Color(0xFF0C2A40), Color(0xFFBAE6FD))
    )

    // 4 Modern palettes (MV) + 10 foreground inks (MFG)
    private val MV = listOf(
        listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFFE0F2FE), Color(0xFF0C4A6E)),
        listOf(Color(0xFF2DD4BF), Color(0xFF0F766E), Color(0xFFCCFBF1), Color(0xFF134E4A)),
        listOf(Color(0xFFF472B6), Color(0xFF9D174D), Color(0xFFFCE7F3), Color(0xFF831843)),
        listOf(Color(0xFFD4A24C), Color(0xFF92651A), Color(0xFFFDF3DC), Color(0xFF5B3A0C))
    )
    private val MFG = listOf(
        Color(0xFF0F172A), Color(0xFF0F172A), Color(0xFF0F172A), Color(0xFFFFFFFF), Color(0xFF1F2937),
        Color(0xFF3B2A10), Color(0xFFFFFFFF), Color(0xFF0F172A), Color(0xFF0F172A), Color(0xFFFFFFFF)
    )

    fun modernDesignIndex(coverId: String): Int {
        val n = (coverId.drop(1).toIntOrNull() ?: 1) - 1
        return n.coerceAtLeast(0) % 10
    }

    fun modernVariantIndex(coverId: String): Int {
        val n = (coverId.drop(1).toIntOrNull() ?: 1) - 1
        val a = n.coerceAtLeast(0) % 10
        return (n / 10 + a) % 4
    }

    fun paletteFor(coverId: String): BookPaletteSpec {
        val clean = coverId.ifBlank { "A1" }
        if (clean.startsWith("M")) {
            val a = modernDesignIndex(clean)
            val v = modernVariantIndex(clean)
            val vec = MV[v]
            return BookPaletteSpec(bg = vec[1], accent = vec[0], text = MFG[a], secondary = vec[2], alt = vec[3])
        }
        val n = ((clean.drop(1).toIntOrNull() ?: 1) - 1).coerceAtLeast(0)
        return PAL[(n / 5 * 2 + n % 5) % PAL.size]
    }

    val COVER_CATEGORIES = listOf(
        "A" to "✨ Animasi (A1–A25)",
        "F" to "📷 Foto / Visual (F1–F25)",
        "D" to "🔷 Desain (D1–D25)",
        "M" to "🌊 Modern (M1–M25)"
    )

    // 30 Icons (IK)
    val ICONS = listOf(
        "📱", "🧑‍💼", "🏢", "🏪", "📖", "🚀", "💡", "🎯", "⭐", "🌿",
        "🎨", "💼", "🏆", "🔧", "🌍", "❤️", "📈", "🛒", "🎓", "🍽️",
        "🏠", "⚙️", "🔒", "☕", "🎵", "📷", "💻", "🌟", "🤝", "📚"
    )

    // 9 Color Swatches (SW)
    val SWATCHES = listOf(
        "#FFFFFF", "#FDE047", "#FB923C", "#EF4444", "#EC4899",
        "#8B5CF6", "#3B82F6", "#10B981", "#0F172A"
    )

    // 35 Line Style labels (1..35)
    val LINE_STYLE_NAMES = listOf(
        "Bingkai Penuh", "Bingkai Ganda", "Siku Pojok", "Bingkai Bulat", "Putus-Putus",
        "Garis Atas & Bawah", "Garis Ganda Bawah", "Garis Ganda Kiri", "Diagonal Dinamis", "Ombak Atas",
        "Ombak Bawah", "Zigzag Bawah", "Cincin Pojok Kanan", "Cincin Kiri Bawah", "Garis Miring Kiri Atas",
        "Garis Titik Atas & Bawah", "Garis Kembar Atas", "Kurva Mengalir", "Segitiga Geometris", "Berlian Penuh",
        "Lingkaran Tengah", "Garis Ganda Kanan", "Sudut Melengkung", "Tangga Modern", "Grid Arsitektur",
        "Sinar Sudut", "Heksagon Tengah", "Tiga Garis Bawah", "Bingkai Terpotong", "Dua Siku Bersilang",
        "Gelombang Ganda Bawah", "Garis Putus Titik", "Garis Silang X", "Ombak Kembar Atas", "Bingkai Titik Sudut"
    )

    // 30 Lampiran Photo Themes (TH)
    val LAMPIRAN_THEMES: List<LampiranThemeSpec> = listOf(
        LampiranThemeSpec("Klasik Putih", "cl", Color(0xFFFFFFFF), Color(0xFF4F46E5), Color(0xFF0F172A)),
        LampiranThemeSpec("Klasik Krem", "cl", Color(0xFFFAF6EE), Color(0xFFB3862E), Color(0xFF1B2A41)),
        LampiranThemeSpec("Polaroid Biru", "po", Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF0C4A6E)),
        LampiranThemeSpec("Polaroid Mawar", "po", Color(0xFFFFF1F2), Color(0xFFE11D48), Color(0xFF4C0519)),
        LampiranThemeSpec("Sinema Gelap", "fi", Color(0xFF0B1220), Color(0xFFFBBF24), Color(0xFFF1F5F9)),
        LampiranThemeSpec("Sinema Biru", "fi", Color(0xFF0F2742), Color(0xFF60A5FA), Color(0xFFFFFFFF)),
        LampiranThemeSpec("Bingkai Galeri", "fr", Color(0xFFF8FAFC), Color(0xFF0F172A), Color(0xFF0F172A)),
        LampiranThemeSpec("Bingkai Emas", "fr", Color(0xFFFFFDF7), Color(0xFFC9A227), Color(0xFF3B2A10)),
        LampiranThemeSpec("Pita Hijau", "bd", Color(0xFFFFFFFF), Color(0xFF059669), Color(0xFF0F172A)),
        LampiranThemeSpec("Pita Oranye", "bd", Color(0xFFFFF7ED), Color(0xFFF97316), Color(0xFF431407)),
        LampiranThemeSpec("Overlay Ungu", "ov", Color(0xFFFFFFFF), Color(0xFF7C3AED), Color(0xFF1E1B4B)),
        LampiranThemeSpec("Overlay Toska", "ov", Color(0xFFF0FDFA), Color(0xFF0F766E), Color(0xFF134E4A)),
        LampiranThemeSpec("Bulat Pastel", "rd", Color(0xFFFDF2F8), Color(0xFFEC4899), Color(0xFF500724)),
        LampiranThemeSpec("Bulat Lembut", "rd", Color(0xFFEFF6FF), Color(0xFF2563EB), Color(0xFF1E3A8A)),
        LampiranThemeSpec("Selotip Kertas", "tp", Color(0xFFFEF9C3), Color(0xFFCA8A04), Color(0xFF422006)),
        LampiranThemeSpec("Selotip Mint", "tp", Color(0xFFECFDF5), Color(0xFF10B981), Color(0xFF064E3B)),
        LampiranThemeSpec("Garis Modern", "sp", Color(0xFFFFFFFF), Color(0xFFEF4444), Color(0xFF111827)),
        LampiranThemeSpec("Garis Navy", "sp", Color(0xFF0F172A), Color(0xFF38BDF8), Color(0xFFE2E8F0)),
        LampiranThemeSpec("Majalah Emas", "mg", Color(0xFFFFFBEB), Color(0xFFD97706), Color(0xFF1C1917)),
        LampiranThemeSpec("Majalah Laut", "mg", Color(0xFFECFEFF), Color(0xFF0891B2), Color(0xFF083344)),
        LampiranThemeSpec("Header Biru", "hd", Color(0xFFFFFFFF), Color(0xFF2563EB), Color(0xFF0F172A)),
        LampiranThemeSpec("Header Merah", "hd", Color(0xFFFFF7F7), Color(0xFFBE123C), Color(0xFF1F1315)),
        LampiranThemeSpec("Ornamen Klasik", "cn", Color(0xFFFFFDF7), Color(0xFF92651A), Color(0xFF2B1D0A)),
        LampiranThemeSpec("Ornamen Hijau", "cn", Color(0xFFF7FDF9), Color(0xFF047857), Color(0xFF06281D)),
        LampiranThemeSpec("Mewah Hitam", "ds", Color(0xFF0C0C0F), Color(0xFFD4AF37), Color(0xFFF5F0E1)),
        LampiranThemeSpec("Mewah Marun", "ds", Color(0xFF2A0F17), Color(0xFFE0B866), Color(0xFFFDF2E3)),
        LampiranThemeSpec("Scrapbook Pink", "sc", Color(0xFFFFF1F5), Color(0xFFEC4899), Color(0xFF4A0D2A)),
        LampiranThemeSpec("Scrapbook Langit", "sc", Color(0xFFECF6FF), Color(0xFF0EA5E9), Color(0xFF0B3A5A)),
        LampiranThemeSpec("Sisi Ungu", "sd", Color(0xFFFFFFFF), Color(0xFF6D28D9), Color(0xFF1E1B4B)),
        LampiranThemeSpec("Sisi Jingga", "sd", Color(0xFFFFFAF2), Color(0xFFEA580C), Color(0xFF431407))
    )

    val BANNER_SLIDES = listOf(
        BukuBannerSlide("🚀", Color(0xFF6366F1), "Mulai Cerita Anda", "Buat buku profil yang berkesan dalam hitungan menit"),
        BukuBannerSlide("🏢", Color(0xFF0EA5E9), "Profil Perusahaan Profesional", "Tampilkan identitas dan layanan bisnis Anda"),
        BukuBannerSlide("🤝", Color(0xFF10B981), "Kerja Sama Tim", "Bagikan profil dan panduan ke seluruh tim"),
        BukuBannerSlide("📱", Color(0xFF8B5CF6), "Profil Aplikasi Modern", "Perkenalkan fitur dan teknologi aplikasi Anda"),
        BukuBannerSlide("✨", Color(0xFFEC4899), "100 Tema Cover Menawan", "Animasi, foto visual, dan desain grafis modern"),
        BukuBannerSlide("🏪", Color(0xFFF59E0B), "Promosikan Usaha Anda", "Tampil menarik dan profesional di mata pelanggan")
    )
}
