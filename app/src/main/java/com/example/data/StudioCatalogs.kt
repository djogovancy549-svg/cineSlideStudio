package com.example.data

import androidx.compose.ui.graphics.Color

data class OpeningStyleSpec(
    val name: String,
    val family: String,
    val c1: Color,
    val c2: Color,
    val accent: Color,
    val sub: Color,
    val ink: Color,
    val variant: Int,
    val isAvengers: Boolean = false
)

data class PhotoAnimStyleSpec(
    val name: String,
    val family: String,
    val variant: Int,
    val bgHex: Color,
    val secHint: Float
)

data class MotionThemeSpec(
    val name: String,
    val sky: List<Color>,
    val kind: String
)

data class VideoTextThemeSpec(
    val name: String,
    val boxStyle: String,
    val anim: String,
    val deco: String,
    val boxColor: Color,
    val accentColor: Color,
    val inkColor: Color,
    val fontIdx: Int
)

data class EduThemeSpec(
    val name: String,
    val deco: String,
    val c1: Color,
    val c2: Color,
    val capStyle: String,
    val capBg: Color,
    val capInk: Color,
    val highlightWord: Boolean,
    val leftChatBg: Color,
    val leftChatInk: Color,
    val rightChatBg: Color,
    val rightChatInk: Color,
    val tr: String,
    val kwAnim: String,
    val isLight: Boolean = false
)

data class SocialPlatformSpec(
    val name: String,
    val width: Int,
    val height: Int,
    val uploadUrl: String,
    val note: String
)

data class AdPresetSpec(
    val name: String,
    val cam: String,
    val tr: String,
    val fil: String,
    val badge: String,
    val cta: String,
    val colHex: String,
    val col2Hex: String,
    val shine: Boolean
)

object StudioCatalogs {
    const val COLAB_NOTEBOOK_URL = "https://colab.research.google.com/"
    const val BUKU_PROFIL_URL = "https://script.google.com/macros/s/AKfycbxX41ktTQnMnkxZuqO7tTkeP3E4FFWHckEym4hqIwYAsimFDxT5UAjJiF3ZktU2tnG94w/exec"

    val THEMES: List<StudioThemeSpec> = listOf(
        // 10 Tema warna
        StudioThemeSpec("Navy Emas", Color(0xFF0F1C33), Color(0xFF1B3358), Color(0xFFFFFFFF), Color(0xFFE0B44C)),
        StudioThemeSpec("Putih Bersih", Color(0xFFF6F8FA), Color(0xFFDFE8EE), Color(0xFF13202B), Color(0xFF1D6B78)),
        StudioThemeSpec("Ungu Modern", Color(0xFF1C1033), Color(0xFF3A1F6B), Color(0xFFFFFFFF), Color(0xFFFF7AB8)),
        StudioThemeSpec("Hijau Alam", Color(0xFF0F2A22), Color(0xFF1D4D3C), Color(0xFFFFFFFF), Color(0xFF7FD48A)),
        StudioThemeSpec("Merah Elegan", Color(0xFF2A0F14), Color(0xFF5A1D27), Color(0xFFFFFFFF), Color(0xFFFF9D7A)),
        StudioThemeSpec("Biru Korporat", Color(0xFFF4F8FF), Color(0xFFD6E4FB), Color(0xFF0D2447), Color(0xFF2563EB)),
        StudioThemeSpec("Hitam Minimal", Color(0xFF0A0A0A), Color(0xFF1F1F1F), Color(0xFFF5F5F5), Color(0xFF00D1B2)),
        StudioThemeSpec("Krem Hangat", Color(0xFFFBF5EA), Color(0xFFEFE0C4), Color(0xFF3B2A1A), Color(0xFFC2571A)),
        StudioThemeSpec("Teal Segar", Color(0xFF06323A), Color(0xFF0C5560), Color(0xFFFFFFFF), Color(0xFFFFD166)),
        StudioThemeSpec("Abu Modern", Color(0xFFEEF0F3), Color(0xFFCFD5DD), Color(0xFF1C2430), Color(0xFFE11D48)),
        // 40 Tema gambar latar
        StudioThemeSpec("Gelombang Biru", Color(0xFFF7FBFF), Color(0xFFD9E8FB), Color(0xFF0D2447), Color(0xFF2563EB), "wave"),
        StudioThemeSpec("Pegunungan Senja", Color(0xFF1A1838), Color(0xFF8B4F7A), Color(0xFFFFFFFF), Color(0xFFFFB38A), "mount"),
        StudioThemeSpec("Bulatan Pastel", Color(0xFFFBF6EF), Color(0xFFF4C7B4), Color(0xFF33291F), Color(0xFFE07A5F), "circ"),
        StudioThemeSpec("Garis Geometris", Color(0xFF0B1220), Color(0xFF12203A), Color(0xFFFFFFFF), Color(0xFF4CC9F0), "line"),
        StudioThemeSpec("Aurora", Color(0xFF070B1A), Color(0xFF1A1040), Color(0xFFFFFFFF), Color(0xFF9EF0D0), "aur"),
        StudioThemeSpec("Bukit Hijau", Color(0xFFEAF6FF), Color(0xFFFDFCF0), Color(0xFF16351F), Color(0xFF2F8F4E), "hill"),
        StudioThemeSpec("Matahari Terbit", Color(0xFFFFE9D6), Color(0xFFFFF7EE), Color(0xFF4A2C1A), Color(0xFFE0662B), "sun"),
        StudioThemeSpec("Titik Halus", Color(0xFFF7F8FA), Color(0xFFE5E7EB), Color(0xFF111827), Color(0xFF2563EB), "dot"),
        StudioThemeSpec("Segitiga Teal", Color(0xFF06232B), Color(0xFF0B3B45), Color(0xFFFFFFFF), Color(0xFF5EEAD4), "tri"),
        StudioThemeSpec("Kertas Merah Muda", Color(0xFFFDF3EC), Color(0xFFF9D5D3), Color(0xFF4A1F2C), Color(0xFFC2415D), "paper"),
        StudioThemeSpec("Langit Berbintang", Color(0xFF050816), Color(0xFF14204A), Color(0xFFFFFFFF), Color(0xFFFDE68A), "star"),
        StudioThemeSpec("Garis Gelombang Gelap", Color(0xFF0A1020), Color(0xFF10203A), Color(0xFFFFFFFF), Color(0xFF5EEAD4), "dwav"),
        StudioThemeSpec("Kisi Minimal", Color(0xFFF3F4F6), Color(0xFFE5E7EB), Color(0xFF111827), Color(0xFF0D9488), "grid"),
        StudioThemeSpec("Kabut Pastel", Color(0xFFF8F5FF), Color(0xFFEFE8FF), Color(0xFF2B2540), Color(0xFF7C3AED), "mist"),
        StudioThemeSpec("Pasir Gurun", Color(0xFFFDF2E0), Color(0xFFF7E3C4), Color(0xFF4A3418), Color(0xFFB45309), "dune"),
        StudioThemeSpec("Pantai Senja", Color(0xFF2B1B4A), Color(0xFFC4457A), Color(0xFFFFFFFF), Color(0xFFFFD28A), "pantai"),
        StudioThemeSpec("Danau Pegunungan", Color(0xFFDFF1FF), Color(0xFFF7FBFF), Color(0xFF0F2A44), Color(0xFF2B7BB9), "danau"),
        StudioThemeSpec("Hutan Pinus", Color(0xFFE8EFE9), Color(0xFFF6FAF6), Color(0xFF12301F), Color(0xFF2F7D4F), "pinus"),
        StudioThemeSpec("Padang Rumput", Color(0xFFBFE3FF), Color(0xFFEAF7FF), Color(0xFF143018), Color(0xFF2F8F3A), "padang"),
        StudioThemeSpec("Sawah Terasering", Color(0xFFF4F7E3), Color(0xFFFFFDF0), Color(0xFF243A10), Color(0xFF5D8F1F), "sawah"),
        StudioThemeSpec("Gurun Malam", Color(0xFF070B1A), Color(0xFF1C2650), Color(0xFFFFFFFF), Color(0xFFFDD28A), "gurun"),
        StudioThemeSpec("Kota Malam", Color(0xFF060A18), Color(0xFF16224A), Color(0xFFFFFFFF), Color(0xFFFFD966), "kota"),
        StudioThemeSpec("Kota Senja", Color(0xFF2A1B4D), Color(0xFFA8456E), Color(0xFFFFFFFF), Color(0xFFFFCF70), "senja"),
        StudioThemeSpec("Gunung Salju", Color(0xFFCFE6FB), Color(0xFFF6FBFF), Color(0xFF102A43), Color(0xFF2F6FB0), "salju"),
        StudioThemeSpec("Bukit Lavender", Color(0xFFFBE9F2), Color(0xFFE9DDFF), Color(0xFF2A1B4A), Color(0xFF7A45D6), "lav"),
        StudioThemeSpec("Laut Tenang", Color(0xFFE9F6FF), Color(0xFFFFFFFF), Color(0xFF0E2A45), Color(0xFF1E78C2), "laut"),
        StudioThemeSpec("Fajar Berkabut", Color(0xFFF3D9C8), Color(0xFFF8EEE8), Color(0xFF3A2230), Color(0xFFB5543A), "fajar"),
        StudioThemeSpec("Hutan Musim Gugur", Color(0xFFFFE8C9), Color(0xFFFFF6E6), Color(0xFF3A1C0F), Color(0xFFC2531F), "musim"),
        StudioThemeSpec("Pinus Bersalju", Color(0xFFD9E4EE), Color(0xFFF4F8FB), Color(0xFF10222C), Color(0xFF2F6F8F), "pinsal"),
        StudioThemeSpec("Kebun Teh", Color(0xFFEEF8E8), Color(0xFFFBFFF6), Color(0xFF143A22), Color(0xFF238A52), "teh"),
        StudioThemeSpec("Bukit Berbintang", Color(0xFF050816), Color(0xFF26386E), Color(0xFFFFFFFF), Color(0xFFFDE68A), "bukitb"),
        StudioThemeSpec("Laguna Tropis", Color(0xFFC8F1F0), Color(0xFFFFFDF2), Color(0xFF073A42), Color(0xFF0F8A96), "laguna"),
        StudioThemeSpec("Cincin Cahaya", Color(0xFF0C1224), Color(0xFF16203A), Color(0xFFFFFFFF), Color(0xFF5EC8FF), "ring"),
        StudioThemeSpec("Garis Kontur", Color(0xFFF6F3EA), Color(0xFFECE6D4), Color(0xFF2A3320), Color(0xFF6B8F3A), "topo"),
        StudioThemeSpec("Strip Pastel", Color(0xFFFFF7EF), Color(0xFFFFE0CC), Color(0xFF3A2A2A), Color(0xFFE0705A), "strp"),
        StudioThemeSpec("Bokeh Hangat", Color(0xFF1A0F14), Color(0xFF2A1A20), Color(0xFFFFFFFF), Color(0xFFFFB36B), "boke"),
        StudioThemeSpec("Segi Enam", Color(0xFFF3F7F9), Color(0xFFE1ECF1), Color(0xFF10303D), Color(0xFF1F8AA8), "hexa"),
        StudioThemeSpec("Ombak Pastel", Color(0xFFFDF4FF), Color(0xFFF5F0FF), Color(0xFF35264A), Color(0xFF9B5DE5), "pwav"),
        StudioThemeSpec("Pelangi Boho", Color(0xFFFBF3E6), Color(0xFFF2E4CC), Color(0xFF4A3322), Color(0xFFD0624A), "rain"),
        StudioThemeSpec("Papan Catur Lembut", Color(0xFFF4F1EC), Color(0xFFE8E3DA), Color(0xFF25211C), Color(0xFFC0562C), "chk")
    )

    val LAYOUTS: List<LayoutSpec> = listOf(
        LayoutSpec("pembuka", "Pembuka"),
        LayoutSpec("foto", "Slide foto"),
        LayoutSpec("judul", "Judul"),
        LayoutSpec("poin", "Poin-poin"),
        LayoutSpec("split", "Teks + gambar"),
        LayoutSpec("splitL", "Gambar + teks"),
        LayoutSpec("kartu", "Kartu"),
        LayoutSpec("atas", "Gambar atas"),
        LayoutSpec("tengah", "Gambar tengah"),
        LayoutSpec("kutipan", "Kutipan"),
        LayoutSpec("dua", "Dua kolom"),
        LayoutSpec("angka", "Angka"),
        LayoutSpec("garis", "Linimasa"),
        LayoutSpec("bagian", "Bagian"),
        LayoutSpec("penutup", "Penutup"),
        LayoutSpec("video", "Video"),
        LayoutSpec("gerak", "Animasi gerak")
    )

    val OPN_STYLES: List<OpeningStyleSpec> = listOf(
        OpeningStyleSpec("Bisnis Biru", "wipe", Color(0xFF0B1F3A), Color(0xFF16427A), Color(0xFF00B4D8), Color(0xFF90E0EF), Color.White, 0),
        OpeningStyleSpec("Senja Hangat", "wipe", Color(0xFF2B1055), Color(0xFFD9495F), Color(0xFFFFB347), Color(0xFFFFD89B), Color.White, 1),
        OpeningStyleSpec("Monokrom Elegan", "wipe", Color(0xFF111111), Color(0xFF2A2A2A), Color(0xFFE5E5E5), Color(0xFF8C8C8C), Color.White, 0),
        OpeningStyleSpec("Cincin Cahaya", "circle", Color(0xFF0A1128), Color(0xFF1C2A5E), Color(0xFF4CC9F0), Color(0xFF7209B7), Color.White, 0),
        OpeningStyleSpec("Riak Hijau", "circle", Color(0xFF06231D), Color(0xFF0D4A3A), Color(0xFF2EE6A6), Color(0xFFB8F5DD), Color.White, 1),
        OpeningStyleSpec("Matahari Pagi", "circle", Color(0xFFFFF4E0), Color(0xFFFFE0B2), Color(0xFFFF8A3D), Color(0xFFFFC04D), Color(0xFF3A2412), 2),
        OpeningStyleSpec("Garis Diagonal", "lines", Color(0xFF101828), Color(0xFF1D2B4A), Color(0xFFFF5D73), Color(0xFFFFD166), Color.White, 0),
        OpeningStyleSpec("Garis Pastel", "lines", Color(0xFFFDF6EE), Color(0xFFF2E3D5), Color(0xFFEF8354), Color(0xFF4F6D7A), Color(0xFF2D3142), 1),
        OpeningStyleSpec("Garis Neon", "lines", Color(0xFF07070F), Color(0xFF12122A), Color(0xFF00F5D4), Color(0xFFF15BB5), Color.White, 0),
        OpeningStyleSpec("Bintang Naik", "part", Color(0xFF0B1026), Color(0xFF1B2A5A), Color(0xFFFFD166), Color.White, Color.White, 0),
        OpeningStyleSpec("Gelembung Laut", "part", Color(0xFF023E5A), Color(0xFF0A79A8), Color(0xFF90E0EF), Color(0xFFCAF0F8), Color.White, 1),
        OpeningStyleSpec("Konfeti Ceria", "part", Color(0xFFFFF7FB), Color(0xFFFFE3F1), Color(0xFFFF4D8D), Color(0xFF4D9BFF), Color(0xFF2B1D3A), 2),
        OpeningStyleSpec("Ubin Geometri", "blocks", Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF38BDF8), Color(0xFFF472B6), Color.White, 0),
        OpeningStyleSpec("Ubin Hangat", "blocks", Color(0xFFFFF3E6), Color(0xFFFFE0C2), Color(0xFFE76F51), Color(0xFF2A9D8F), Color(0xFF264653), 1),
        OpeningStyleSpec("Ubin Ungu", "blocks", Color(0xFF1A0B2E), Color(0xFF341F5A), Color(0xFFC77DFF), Color(0xFF80FFDB), Color.White, 0),
        OpeningStyleSpec("Ombak Samudra", "wave", Color(0xFF06283D), Color(0xFF1363A3), Color(0xFF47B5FF), Color(0xFFDFF6FF), Color.White, 0),
        OpeningStyleSpec("Ombak Pastel", "wave", Color(0xFFFDF4FF), Color(0xFFE9DCFF), Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFF2E2147), 1),
        OpeningStyleSpec("Ombak Senja", "wave", Color(0xFF3A0F2C), Color(0xFFC4456A), Color(0xFFFFB36B), Color(0xFFFFE29A), Color.White, 0),
        OpeningStyleSpec("Sorot Sinema", "spot", Color(0xFF050505), Color(0xFF161616), Color(0xFFF5C542), Color.White, Color.White, 0),
        OpeningStyleSpec("Sorot Biru", "spot", Color(0xFF030A1A), Color(0xFF0C2247), Color(0xFF5CC8FF), Color.White, Color.White, 1),
        OpeningStyleSpec("Sorot Emas", "spot", Color(0xFF120C04), Color(0xFF2B1D08), Color(0xFFFFCF5C), Color(0xFFFFF2C9), Color.White, 0),
        OpeningStyleSpec("Bingkai Minimal", "frame", Color(0xFFF7F5F0), Color(0xFFEBE7DE), Color(0xFF1F2937), Color(0xFFC0562C), Color(0xFF1F2937), 0),
        OpeningStyleSpec("Bingkai Gelap", "frame", Color(0xFF0F1115), Color(0xFF1A1D24), Color(0xFFE8C872), Color(0xFF8AA0B8), Color.White, 1),
        OpeningStyleSpec("Tirai Merah", "curtain", Color(0xFF1B0A10), Color(0xFF3D1020), Color(0xFFE63946), Color(0xFFFFD6A5), Color.White, 0),
        OpeningStyleSpec("Tirai Biru", "curtain", Color(0xFF0A1530), Color(0xFF14305F), Color(0xFF4DABF7), Color(0xFFE7F5FF), Color.White, 1),
        // 25–50 Sinematik & Montase Avengers
        OpeningStyleSpec("Gempa Bumi", "quake", Color(0xFF1A120C), Color(0xFF3B2416), Color(0xFFFF7A1A), Color(0xFFFFD7A0), Color.White, 0),
        OpeningStyleSpec("Gempa Retakan Merah", "quake", Color(0xFF12060A), Color(0xFF33101A), Color(0xFFFF2E4D), Color(0xFFFFB3BF), Color.White, 1),
        OpeningStyleSpec("Banjir Bandang", "flood", Color(0xFF0B1A22), Color(0xFF1F3B4A), Color(0xFF6B4A2B), Color(0xFF9A7A52), Color.White, 0),
        OpeningStyleSpec("Tsunami", "flood", Color(0xFF06142B), Color(0xFF0C3A6B), Color(0xFF1E88E5), Color(0xFFBFE6FF), Color.White, 1),
        OpeningStyleSpec("Tanah Longsor", "slide", Color(0xFF1C1410), Color(0xFF3A2A1E), Color(0xFF8B5A2B), Color(0xFFC49A6C), Color.White, 0),
        OpeningStyleSpec("Longsor Salju", "slide", Color(0xFF0C1A2B), Color(0xFF26496B), Color(0xFFDCECFF), Color(0xFF8FB8E0), Color.White, 1),
        OpeningStyleSpec("Medan Perang", "war", Color(0xFF0D0D0F), Color(0xFF2A1B14), Color(0xFFFF8A1F), Color(0xFFFFE08A), Color.White, 0),
        OpeningStyleSpec("Perang Udara", "war", Color(0xFF070B14), Color(0xFF16233F), Color(0xFFFF4D4D), Color(0xFF9BE7FF), Color.White, 1),
        OpeningStyleSpec("Ledakan Dahsyat", "war", Color(0xFF100606), Color(0xFF3A0F0A), Color(0xFFFFB02E), Color.White, Color.White, 2),
        OpeningStyleSpec("Gunung Meletus", "volc", Color(0xFF12070A), Color(0xFF3A0F10), Color(0xFFFF5A1F), Color(0xFFFFD24A), Color.White, 0),
        OpeningStyleSpec("Kebakaran Hutan", "volc", Color(0xFF0B0F0A), Color(0xFF2B1408), Color(0xFFFF6A00), Color(0xFFFFD166), Color.White, 1),
        OpeningStyleSpec("Badai Petir", "storm", Color(0xFF070A14), Color(0xFF1A2340), Color(0xFF7FB2FF), Color.White, Color.White, 0),
        OpeningStyleSpec("Badai Topan", "storm", Color(0xFF08141A), Color(0xFF17323D), Color(0xFF6FD0D9), Color(0xFFE6FBFF), Color.White, 1),
        OpeningStyleSpec("Badai Pasir", "storm", Color(0xFF2A1A0A), Color(0xFF6B4518), Color(0xFFE2A85A), Color(0xFFFFE2B0), Color.White, 2),
        OpeningStyleSpec("Puting Beliung", "tornado", Color(0xFF0E1218), Color(0xFF2A3340), Color(0xFF9FB3C8), Color(0xFFE1ECF5), Color.White, 0),
        OpeningStyleSpec("Pusaran Energi", "tornado", Color(0xFF07051A), Color(0xFF1D1252), Color(0xFF7C5CFF), Color(0xFF5EE7FF), Color.White, 1),
        OpeningStyleSpec("Hujan Meteor", "meteor", Color(0xFF03040D), Color(0xFF0F1740), Color(0xFFFF9A3D), Color.White, Color.White, 0),
        OpeningStyleSpec("Tabrakan Asteroid", "meteor", Color(0xFF06030A), Color(0xFF2A0F2A), Color(0xFFFF5D3A), Color(0xFFFFE9B0), Color.White, 1),
        OpeningStyleSpec("Kekeringan", "drought", Color(0xFF2B1406), Color(0xFF7A3A10), Color(0xFFD9A05B), Color(0xFFFFD77A), Color.White, 0),
        OpeningStyleSpec("Pahlawan Super", "hero", Color(0xFF05070F), Color(0xFF1B2A5A), Color(0xFFFFD166), Color.White, Color.White, 0, isAvengers = true),
        OpeningStyleSpec("Assemble Biru", "hero", Color(0xFF020611), Color(0xFF0A2A66), Color(0xFF35B6FF), Color.White, Color.White, 1, isAvengers = true),
        OpeningStyleSpec("Kekuatan Merah", "hero", Color(0xFF12040A), Color(0xFF4A0A1A), Color(0xFFFF3B4E), Color(0xFFFFD1A0), Color.White, 2, isAvengers = true),
        OpeningStyleSpec("Montase Avengers", "mont", Color(0xFF060812), Color(0xFF1A2348), Color(0xFFFFB347), Color.White, Color.White, 0, isAvengers = true),
        OpeningStyleSpec("Montase Hitam Putih", "mont", Color(0xFF09090B), Color(0xFF242429), Color(0xFFE4E4E7), Color.White, Color.White, 1, isAvengers = true),
        OpeningStyleSpec("Montase Berita Darurat", "mont", Color(0xFF140508), Color(0xFF450B14), Color(0xFFFF3B30), Color(0xFFFFD60A), Color.White, 2, isAvengers = true),
        OpeningStyleSpec("Montase Biru Terbelah", "mont", Color(0xFF030A18), Color(0xFF0D2854), Color(0xFF38BDF8), Color.White, Color.White, 3, isAvengers = true)
    )

    val PST_STYLES: List<PhotoAnimStyleSpec> = listOf(
        PhotoAnimStyleSpec("Zoom Masuk", "kb", 0, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Zoom Keluar", "kb", 1, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Geser Kiri", "kb", 2, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Geser Kanan", "kb", 3, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Pudar Silang", "cross", 0, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Dorong Horizontal", "cross", 1, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Dorong Vertikal", "cross", 2, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Zoom Silang", "cross", 3, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Kisi Rapi", "grid", 0, Color(0xFF10151F), 3.4f),
        PhotoAnimStyleSpec("Mosaik Utama", "grid", 1, Color(0xFF10151F), 3.4f),
        PhotoAnimStyleSpec("Kisi Melayang", "grid", 2, Color(0xFF10151F), 3.4f),
        PhotoAnimStyleSpec("Polaroid Sebar", "pola", 0, Color(0xFFEFE7D8), 3.6f),
        PhotoAnimStyleSpec("Polaroid Tumpuk", "pola", 1, Color(0xFFEFE7D8), 3.6f),
        PhotoAnimStyleSpec("Polaroid Gantung", "pola", 2, Color(0xFFEFE7D8), 3.6f),
        PhotoAnimStyleSpec("Rol Film", "film", 0, Color(0xFF1D140A), 2f),
        PhotoAnimStyleSpec("Rol Film Terbalik", "film", 1, Color(0xFF1D140A), 2f),
        PhotoAnimStyleSpec("Karusel", "car", 0, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Cover Flow", "car", 1, Color(0xFF0B0F1A), 1f),
        PhotoAnimStyleSpec("Tumpukan Terbang", "stack", 0, Color(0xFFE8E2D6), 1f),
        PhotoAnimStyleSpec("Tumpukan Geser", "stack", 1, Color(0xFFDFE7EE), 1f),
        PhotoAnimStyleSpec("Bingkai Galeri", "frame", 0, Color(0xFFE9E4DC), 3.4f),
        PhotoAnimStyleSpec("Panel Akordeon", "split", 0, Color(0xFF0B0B0B), 3f),
        PhotoAnimStyleSpec("Lingkaran", "circ", 0, Color(0xFF0E1A2B), 3.4f),
        PhotoAnimStyleSpec("Kartu Balik", "flip", 0, Color(0xFF14213D), 4f),
        PhotoAnimStyleSpec("Panorama", "pano", 0, Color(0xFF0E1621), 1f),
        PhotoAnimStyleSpec("Sinematik Zoom", "cine", 0, Color.Black, 3.5f),
        PhotoAnimStyleSpec("Sinematik Tarik", "cine", 1, Color.Black, 3.5f),
        PhotoAnimStyleSpec("Kilatan Putih", "kilat", 0, Color.Black, 3.35f),
        PhotoAnimStyleSpec("Paralaks Kartu", "para", 0, Color.Black, 3.5f),
        PhotoAnimStyleSpec("Balik 3D Horizontal", "rot3", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Balik 3D Vertikal", "rot3", 1, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Kubus Putar", "cube", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Tirai Tengah", "tirai", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Iris Lingkaran", "iris", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Sapuan Diagonal", "wipe", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Kerai Bergelombang", "blind", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Mozaik Muncul", "mozaik", 0, Color(0xFF0B0F1A), 3.6f),
        PhotoAnimStyleSpec("Putar Zoom", "spin", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Fokus Blur", "fokus", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Panel Terbuka", "belah", 0, Color(0xFF0B0F1A), 3.5f),
        PhotoAnimStyleSpec("Kolase Dinamis", "kolase", 0, Color(0xFF0F141D), 3.5f),
        PhotoAnimStyleSpec("Sorotan Lampu", "sorot", 0, Color(0xFF0B0F1A), 1.2f),
        PhotoAnimStyleSpec("Tempel Scrapbook", "scrap", 0, Color(0xFFE6DCC9), 3.5f),
        PhotoAnimStyleSpec("Kaskade Kartu", "kaskade", 0, Color(0xFF0F1724), 3.5f),
        PhotoAnimStyleSpec("Gulir Vertikal", "gulir", 0, Color(0xFF0F1724), 2.75f),
        PhotoAnimStyleSpec("Ayunan Gantung", "ayun", 0, Color(0xFFE8DFD0), 3.7f),
        PhotoAnimStyleSpec("Pop Elastis", "pop", 0, Color(0xFF0B0F1A), 3.4f),
        PhotoAnimStyleSpec("Cermin Refleksi", "cermin", 0, Color(0xFF05070D), 3.5f),
        PhotoAnimStyleSpec("Bingkai Emas", "emas", 0, Color(0xFF080604), 3.5f),
        PhotoAnimStyleSpec("Glitch Digital", "glitch", 0, Color.Black, 3.45f)
    )

    val GT_THEMES: List<MotionThemeSpec> = listOf(
        MotionThemeSpec("Pantai Pagi", listOf(Color(0xFF7EC8F0), Color(0xFFCFEEFB), Color(0xFFFFF1D0)), "beach"),
        MotionThemeSpec("Pantai Senja", listOf(Color(0xFF2B1B4A), Color(0xFFC4457A), Color(0xFFFFB36B)), "sunset"),
        MotionThemeSpec("Pelabuhan Camar", listOf(Color(0xFF9FD3EE), Color(0xFFE6F4FB)), "beach"),
        MotionThemeSpec("Badai di Laut", listOf(Color(0xFF10202E), Color(0xFF3B5568)), "storm"),
        MotionThemeSpec("Laut Malam Bulan", listOf(Color(0xFF050816), Color(0xFF10204A)), "night_sea"),
        MotionThemeSpec("Dasar Laut", listOf(Color(0xFF0A4A73), Color(0xFF06223A)), "underwater"),
        MotionThemeSpec("Hutan Pagi", listOf(Color(0xFFCFEACB), Color(0xFFF6FBE8)), "forest"),
        MotionThemeSpec("Sungai Tenang", listOf(Color(0xFFBFE3FF), Color(0xFFF4FBFF)), "river"),
        MotionThemeSpec("Gunung Salju", listOf(Color(0xFFCFE6FB), Color(0xFFF6FBFF)), "snow"),
        MotionThemeSpec("Padang Rumput", listOf(Color(0xFFBFE3FF), Color(0xFFEAF7FF)), "meadow"),
        MotionThemeSpec("Hujan Deras", listOf(Color(0xFF2A3442), Color(0xFF4B5B6C)), "rain"),
        MotionThemeSpec("Hujan Kota Malam", listOf(Color(0xFF0A1020), Color(0xFF1C2850)), "city_rain"),
        MotionThemeSpec("Salju Turun", listOf(Color(0xFF1A2740), Color(0xFF4A6285)), "snow_night"),
        MotionThemeSpec("Badai Petir", listOf(Color(0xFF0C1018), Color(0xFF2A3342)), "storm"),
        MotionThemeSpec("Fajar Berkabut", listOf(Color(0xFFF3D9C8), Color(0xFFF8EEE8)), "fog"),
        MotionThemeSpec("Langit Berbintang", listOf(Color(0xFF050816), Color(0xFF14204A)), "stars"),
        MotionThemeSpec("Aurora Utara", listOf(Color(0xFF040A18), Color(0xFF0C1C3A)), "aurora"),
        MotionThemeSpec("Matahari Terbit", listOf(Color(0xFF2B1055), Color(0xFFFF7A59), Color(0xFFFFD89B)), "sunrise"),
        MotionThemeSpec("Hutan Musim Gugur", listOf(Color(0xFFFFE8C9), Color(0xFFFFF6E6)), "autumn"),
        MotionThemeSpec("Taman Sakura", listOf(Color(0xFFFBE9F2), Color(0xFFFFF6FA)), "sakura"),
        MotionThemeSpec("Kebun Teh", listOf(Color(0xFFEEF8E8), Color(0xFFFBFFF6)), "tea"),
        MotionThemeSpec("Sawah Pagi", listOf(Color(0xFFF4F7E3), Color(0xFFFFFDF0)), "tea"),
        MotionThemeSpec("Hutan Kunang-kunang", listOf(Color(0xFF050F0D), Color(0xFF0B2A22)), "firefly"),
        MotionThemeSpec("Malam Perkemahan", listOf(Color(0xFF050816), Color(0xFF16224A)), "camp"),
        MotionThemeSpec("Gurun Malam", listOf(Color(0xFF070B1A), Color(0xFF1C2650), Color(0xFF46305A)), "stars"),
        MotionThemeSpec("Gurun Siang", listOf(Color(0xFFFFE9C8), Color(0xFFFFF7E6)), "meadow"),
        MotionThemeSpec("Kota Malam", listOf(Color(0xFF060A18), Color(0xFF16224A)), "city"),
        MotionThemeSpec("Kota Senja", listOf(Color(0xFF2A1B4D), Color(0xFFA8456E), Color(0xFFFFA56B)), "city"),
        MotionThemeSpec("Synthwave", listOf(Color(0xFF1A0536), Color(0xFF7A1D6A), Color(0xFFFF6A88)), "synth"),
        MotionThemeSpec("Hujan Kode", listOf(Color(0xFF000000), Color(0xFF021A0C)), "code"),
        MotionThemeSpec("Jaringan Data", listOf(Color(0xFF0B1220), Color(0xFF12203A)), "net"),
        MotionThemeSpec("HUD Futuristik", listOf(Color(0xFF050B18), Color(0xFF0B1F3A)), "hud"),
        MotionThemeSpec("Grafik Bisnis Naik", listOf(Color(0xFFF4F8FF), Color(0xFFD6E4FB)), "chart"),
        MotionThemeSpec("Orbit Tata Surya", listOf(Color(0xFF02030A), Color(0xFF10143A)), "orbit"),
        MotionThemeSpec("Hyperspace", listOf(Color(0xFF000000), Color(0xFF050818)), "warp"),
        MotionThemeSpec("Gelombang Abstrak", listOf(Color(0xFFF7FBFF), Color(0xFFD9E8FB)), "waves"),
        MotionThemeSpec("Gelembung Pastel", listOf(Color(0xFFFDF4FF), Color(0xFFE9F3FF)), "bubbles"),
        MotionThemeSpec("Bokeh Hangat", listOf(Color(0xFF1A0F14), Color(0xFF2A1A20)), "bokeh"),
        MotionThemeSpec("Cairan Warna", listOf(Color(0xFF1B0F3A), Color(0xFF0F2A4A)), "blob"),
        MotionThemeSpec("Poligon Melayang", listOf(Color(0xFF0F172A), Color(0xFF1E293B)), "poly"),
        MotionThemeSpec("Pesta Konfeti", listOf(Color(0xFFFFF7FB), Color(0xFFFFE3F1)), "confetti"),
        MotionThemeSpec("Equalizer Musik", listOf(Color(0xFF0A0A1A), Color(0xFF1A0F33)), "eq"),
        MotionThemeSpec("Pusaran Cahaya", listOf(Color(0xFF0A0E22), Color(0xFF1B1040)), "vortex"),
        MotionThemeSpec("Cincin Gelombang", listOf(Color(0xFF0C1224), Color(0xFF16203A)), "rings"),
        MotionThemeSpec("Hati Melayang", listOf(Color(0xFFFFE3EC), Color(0xFFFFD0DC)), "hearts"),
        MotionThemeSpec("Balon Udara", listOf(Color(0xFFBFE3FF), Color(0xFFFFF1D6)), "balloon"),
        MotionThemeSpec("Lentera Malam", listOf(Color(0xFF0B0F2A), Color(0xFF2A1A4A)), "lantern"),
        MotionThemeSpec("Api Unggun dan Bara", listOf(Color(0xFF120808), Color(0xFF2A0F0A)), "fire"),
        MotionThemeSpec("Kabut Pegunungan", listOf(Color(0xFFCFD9E6), Color(0xFFF4F7FB)), "fog"),
        MotionThemeSpec("Sorot Panggung", listOf(Color(0xFF050505), Color(0xFF161616)), "stage")
    )

    val TH_THEMES: List<VideoTextThemeSpec> = listOf(
        VideoTextThemeSpec("Berita Merah", "berita", "geser", "ticker", Color(0xFFC8102E), Color.White, Color.White, 0),
        VideoTextThemeSpec("Berita Biru", "berita", "wipe", "ticker", Color(0xFF0B3D91), Color(0xFFFFD200), Color.White, 0),
        VideoTextThemeSpec("Sinema", "polos", "pudar", "sinema", Color(0xFF000000), Color(0xFFE8D5A3), Color.White, 1),
        VideoTextThemeSpec("Neon Malam", "neon", "kedip", "sudut", Color(0xFF0A0022), Color(0xFFFF2BD6), Color.White, 0),
        VideoTextThemeSpec("Neon Cyan", "neon", "ketik", "scan", Color(0xFF001018), Color(0xFF00F0FF), Color(0xFFE6FFFF), 2),
        VideoTextThemeSpec("YouTuber", "stiker", "pantul", "sinar", Color(0xFFFFDE00), Color(0xFF111111), Color(0xFF111111), 3),
        VideoTextThemeSpec("Komik Pop", "stiker", "zoom", "titik", Color.White, Color(0xFFFF3B30), Color(0xFF111111), 3),
        VideoTextThemeSpec("Elegan Emas", "garis", "pudar", "bingkai", Color(0xFF14100A), Color(0xFFD4AF37), Color(0xFFFFF6DD), 1),
        VideoTextThemeSpec("Pernikahan", "garis", "naik", "bunga", Color(0xFF7A3B4E), Color(0xFFE8A0B4), Color.White, 1),
        VideoTextThemeSpec("Minimal Putih", "kartu", "naik", "kosong", Color.White, Color(0xFF111111), Color(0xFF111111), 0),
        VideoTextThemeSpec("Minimal Gelap", "kartu", "geser", "kosong", Color(0xFF111418), Color(0xFF4ADE80), Color.White, 0),
        VideoTextThemeSpec("Korporat", "samping", "wipe", "sudut", Color(0xFF0F2A4A), Color(0xFF38BDF8), Color.White, 0),
        VideoTextThemeSpec("Pemerintahan", "samping", "geser", "pita", Color(0xFF7A0C0C), Color(0xFFF2C14E), Color.White, 0),
        VideoTextThemeSpec("Pendidikan", "pil", "pantul", "gelembung", Color(0xFF1D6FD8), Color(0xFFFFD166), Color.White, 0),
        VideoTextThemeSpec("Alam Hijau", "pil", "naik", "daun", Color(0xFF1F6F43), Color(0xFFB7E36B), Color.White, 0),
        VideoTextThemeSpec("Olahraga", "miring", "geser", "garisCepat", Color(0xFFFF5A00), Color(0xFF111111), Color.White, 3),
        VideoTextThemeSpec("Gaming", "miring", "kedip", "scan", Color(0xFF6D28D9), Color(0xFF22D3EE), Color.White, 3),
        VideoTextThemeSpec("Teknologi", "teknis", "ketik", "kisi", Color(0xFF04121F), Color(0xFF2DD4BF), Color(0xFFE6FFFB), 2),
        VideoTextThemeSpec("Retro 80an", "bayang", "zoom", "kisi", Color(0xFF2B1055), Color(0xFFFF8A00), Color(0xFFFFE66D), 3),
        VideoTextThemeSpec("Pesta", "bayang", "pantul", "konfeti", Color(0xFFE11D74), Color(0xFF00C2FF), Color.White, 3),
        VideoTextThemeSpec("Natal / Salju", "pil", "pudar", "salju", Color(0xFFB3132B), Color.White, Color.White, 1),
        VideoTextThemeSpec("Ramadhan", "garis", "naik", "bintang", Color(0xFF063B2C), Color(0xFFF4C95D), Color(0xFFFFF8E1), 1),
        VideoTextThemeSpec("Kemerdekaan", "berita", "pantul", "pita", Color(0xFFD00000), Color.White, Color.White, 3),
        VideoTextThemeSpec("Perjalanan", "stiker", "geser", "bingkai", Color.White, Color(0xFF0EA5A4), Color(0xFF12333A), 0),
        VideoTextThemeSpec("Podcast", "samping", "naik", "suara", Color(0xFF18181B), Color(0xFFF472B6), Color.White, 0)
    )

    val TH_ANIMS = listOf(
        "" to "Ikuti tema",
        "pudar" to "Pudar",
        "naik" to "Naik",
        "geser" to "Geser",
        "zoom" to "Zoom",
        "pantul" to "Pantul",
        "ketik" to "Ketik",
        "wipe" to "Buka dari kiri",
        "kedip" to "Kedip neon"
    )

    val OVS_MODELS: List<String> = run {
        val anims = listOf("Pudar", "Geser", "Zoom", "Polaroid", "Lingkaran")
        val pos = listOf("Kanan atas", "Kanan tengah", "Kiri atas", "Kiri tengah", "Tengah atas")
        anims.flatMap { a -> pos.map { p -> "$a - $p" } }
    }

    val EDT_THEMES: List<EduThemeSpec> = listOf(
        EduThemeSpec("Siber Hijau", "ring", Color(0xFF2EE66A), Color(0xFFB8FFD0), "neon", Color(0xCC03160C), Color(0xFFEAFFF1), true, Color(0xFF10281B), Color(0xFFD8FFE6), Color(0xFF1FA35A), Color.White, "glitch", "glow"),
        EduThemeSpec("Biru Teknologi", "grid", Color(0xFF38BDF8), Color(0xFFBAE6FD), "neon", Color(0xCC04121F), Color(0xFFE6F7FF), true, Color(0xFF0E2A44), Color(0xFFDFF4FF), Color(0xFF2563EB), Color.White, "iris", "glow"),
        EduThemeSpec("Matrix Kode", "code", Color(0xFF2FE08A), Color(0xFFD8FFE9), "box", Color(0xC7000000), Color(0xFF2FE08A), false, Color(0xFF06180F), Color(0xFF2FE08A), Color(0xFF0F6B3E), Color(0xFFEAFFF1), "blind", "type"),
        EduThemeSpec("Pemerintahan", "corner", Color(0xFFF2C14E), Color.White, "box", Color(0xE60F2A4A), Color.White, false, Color(0xFFE9EDF3), Color(0xFF12233A), Color(0xFF0F2A4A), Color.White, "wipe", "slide"),
        EduThemeSpec("Berita Merah", "lines", Color.White, Color(0xFFFFD1D6), "bar", Color(0xFFC8102E), Color.White, false, Color(0xFFF1F1F4), Color(0xFF111111), Color(0xFFC8102E), Color.White, "slide", "slide"),
        EduThemeSpec("Berita Biru", "scan", Color(0xFFFFD200), Color.White, "bar", Color(0xFF0B3D91), Color.White, true, Color(0xFFE8EEFB), Color(0xFF0B1F4D), Color(0xFF0B3D91), Color.White, "wipe", "pop"),
        EduThemeSpec("Neon Ungu", "wave", Color(0xFFFF2BD6), Color(0xFF7C3AED), "neon", Color(0xCC140022), Color.White, true, Color(0xFF2A1046), Color(0xFFF5D9FF), Color(0xFFA21CAF), Color.White, "glitch", "glow"),
        EduThemeSpec("Cyan Futuristik", "corner", Color(0xFF00F0FF), Color.White, "neon", Color(0xCC001018), Color(0xFFE6FFFF), true, Color(0xFF04222E), Color(0xFFD9FBFF), Color(0xFF0891B2), Color.White, "iris", "glow"),
        EduThemeSpec("Emas Elegan", "bokeh", Color(0xFFD4AF37), Color(0xFFFFF6DD), "under", Color.Transparent, Color(0xFFFFF6DD), false, Color(0xFF2A2112), Color(0xFFFFF1C9), Color(0xFFB8902B), Color(0xFF1A1305), "fade", "stack"),
        EduThemeSpec("Minimal Putih", "dots", Color(0xFF111111), Color(0xFF4B5563), "pill", Color(0xF0FFFFFF), Color(0xFF111111), true, Color.White, Color(0xFF111111), Color(0xFF111111), Color.White, "fade", "slide", isLight = true),
        EduThemeSpec("Minimal Gelap", "corner", Color(0xFF4ADE80), Color.White, "pill", Color(0xD1111418), Color.White, true, Color(0xFF1F2937), Color.White, Color(0xFF16A34A), Color.White, "zoom", "pop"),
        EduThemeSpec("YouTuber", "burst", Color(0xFFFFDE00), Color(0xFFFF3B30), "sticker", Color(0xFFFFDE00), Color(0xFF111111), false, Color.White, Color(0xFF111111), Color(0xFFFF3B30), Color.White, "zoom", "pop"),
        EduThemeSpec("Komik Pop", "dots", Color(0xFFFF3B30), Color(0xFFFFDE00), "sticker", Color.White, Color(0xFF111111), true, Color.White, Color(0xFF111111), Color(0xFFFF3B30), Color.White, "flip", "pop", isLight = true),
        EduThemeSpec("Edukasi Biru", "part", Color(0xFFFFD166), Color.White, "pill", Color(0xEB1D6FD8), Color.White, true, Color(0xFFE6F0FF), Color(0xFF0D2447), Color(0xFF1D6FD8), Color.White, "zoom", "pop"),
        EduThemeSpec("Alam Hijau", "bokeh", Color(0xFFB7E36B), Color.White, "box", Color(0xE61F6F43), Color.White, false, Color(0xFFEAF6EC), Color(0xFF12301F), Color(0xFF1F6F43), Color.White, "wipe", "slide"),
        EduThemeSpec("Olahraga", "lines", Color(0xFFFF5A00), Color.White, "sticker", Color(0xFFFF5A00), Color.White, false, Color.White, Color(0xFF111111), Color(0xFF111111), Color(0xFFFF5A00), "slide", "slide"),
        EduThemeSpec("Gaming", "scan", Color(0xFF22D3EE), Color(0xFFA78BFA), "neon", Color(0xD11E0A3C), Color.White, true, Color(0xFF2B1A55), Color(0xFFE9E0FF), Color(0xFF6D28D9), Color.White, "glitch", "glow"),
        EduThemeSpec("Retro 80an", "grid", Color(0xFFFF8A00), Color(0xFFFF2BD6), "sticker", Color(0xFF2B1055), Color(0xFFFFE66D), false, Color(0xFF3A1670), Color(0xFFFFE66D), Color(0xFFFF8A00), Color(0xFF2B1055), "blind", "glow"),
        EduThemeSpec("Pesta Meriah", "part", Color(0xFF00C2FF), Color(0xFFFF4D8D), "pill", Color(0xEBE11D74), Color.White, true, Color.White, Color(0xFF3A0A24), Color(0xFF00A6E0), Color.White, "flip", "pop"),
        EduThemeSpec("Ramadhan", "bokeh", Color(0xFFF4C95D), Color(0xFFFFF8E1), "under", Color.Transparent, Color(0xFFFFF8E1), true, Color(0xFF0C4A38), Color(0xFFFFF8E1), Color(0xFFB8902B), Color(0xFF063B2C), "fade", "stack"),
        EduThemeSpec("Kemerdekaan", "burst", Color.White, Color(0xFFFF4D4D), "bar", Color(0xFFD00000), Color.White, false, Color.White, Color(0xFF7A0000), Color(0xFFD00000), Color.White, "slide", "pop"),
        EduThemeSpec("Podcast", "wave", Color(0xFFF472B6), Color(0xFFFBCFE8), "pill", Color(0xDB18181B), Color.White, true, Color(0xFF27272A), Color.White, Color(0xFFDB2777), Color.White, "zoom", "slide"),
        EduThemeSpec("Korporat", "corner", Color(0xFF38BDF8), Color.White, "box", Color(0xE00F2A4A), Color.White, false, Color(0xFFE8EEF6), Color(0xFF0F2A4A), Color(0xFF0F2A4A), Color.White, "wipe", "slide"),
        EduThemeSpec("Sinematik", "cine", Color(0xFFE8D5A3), Color.White, "under", Color.Transparent, Color.White, false, Color(0xFF222222), Color(0xFFF2EAD0), Color(0xFF8A7A4A), Color.White, "fade", "type"),
        EduThemeSpec("Api Semangat", "part", Color(0xFFFF6A1A), Color(0xFFFFD166), "sticker", Color(0xFF1A0A06), Color(0xFFFFD166), true, Color(0xFF2A1208), Color(0xFFFFE2B0), Color(0xFFFF6A1A), Color.White, "zoom", "glow")
    )

    val AMT_THEMES: List<String> = listOf(
        "Pantai pagi: ombak, camar, angin sepoi",
        "Pantai tenang: ombak lembut",
        "Pelabuhan: camar ramai",
        "Pantai berangin",
        "Pantai badai",
        "Pantai malam",
        "Hutan pagi: burung berkicau",
        "Hutan lebat: burung dan sungai",
        "Taman kota: burung dan angin",
        "Sungai mengalir",
        "Air terjun",
        "Danau pagi: riak dan burung",
        "Angin sepoi-sepoi",
        "Angin kencang",
        "Gunung berangin",
        "Hujan ringan",
        "Hujan deras",
        "Badai petir",
        "Hujan malam dan jangkrik",
        "Malam jangkrik",
        "Malam kodok",
        "Malam hutan: burung hantu",
        "Tepi sungai senja",
        "Sawah pagi: ayam dan burung",
        "Desa pagi: ayam berkokok",
        "Padang rumput siang",
        "Sore: tonggeret",
        "Api unggun malam",
        "Perapian hangat",
        "Lonceng angin",
        "Drama tegang",
        "Drama sedih",
        "Drama misteri",
        "Ruang sunyi: jam dinding",
        "Jantung berdebar"
    )

    val AD_PRESETS: List<AdPresetSpec> = listOf(
        AdPresetSpec("Promo Heboh", "punch", "sapu", "cerah", "PROMO!", "Pesan Sekarang", "#FF2D55", "#FFD400", true),
        AdPresetSpec("Diskon Kilat", "beat", "kilat", "cerah", "DISKON 50%", "Beli Sekarang", "#E11900", "#FFE600", true),
        AdPresetSpec("Produk Mewah", "in", "gelap", "hangat", "", "Lihat Koleksi", "#1A1408", "#E5C25A", true),
        AdPresetSpec("Anak Muda", "goyang", "bilah", "drama", "BARU!", "Coba Yuk", "#7C3AED", "#2EF2C2", false),
        AdPresetSpec("Sosialisasi Resmi", "in", "sapu", "", "", "Info Selengkapnya", "#0B3D91", "#FFD200", false),
        AdPresetSpec("Sinematik", "geser", "lingkaran", "drama", "", "", "#000000", "#FFFFFF", false)
    )

    val AD_PALETTES: Map<String, Triple<Color, Color, Color>> = mapOf(
        "biru" to Triple(Color(0xFFEEF1FF), Color(0xFF7FBBE8), Color(0xFF111827)),
        "hijau" to Triple(Color(0xFF0B2B26), Color(0xFF9A9CF5), Color.White),
        "putih" to Triple(Color.White, Color(0xFFDFE7EE), Color(0xFF0B1726)),
        "gelap" to Triple(Color(0xFF070B18), Color(0xFF1E2A55), Color.White),
        "jingga" to Triple(Color(0xFFFFF4E6), Color(0xFFFFB27A), Color(0xFF3A1D0B))
    )

    val SOC_PLATFORMS: List<SocialPlatformSpec> = listOf(
        SocialPlatformSpec("TikTok / Reels / Shorts (9:16)", 1080, 1920, "https://www.tiktok.com/upload", "Reels maks. sekitar 90 dtk; TikTok lebih panjang. Cek batas terbaru di aplikasi."),
        SocialPlatformSpec("Instagram Feed (4:5)", 1080, 1350, "https://www.instagram.com/", "Video feed Instagram sebaiknya di bawah 90 dtk."),
        SocialPlatformSpec("Instagram / Facebook persegi (1:1)", 1080, 1080, "https://www.facebook.com/", "Cocok untuk feed Facebook dan Instagram."),
        SocialPlatformSpec("Facebook (16:9)", 1280, 720, "https://www.facebook.com/", "Format lebar standar."),
        SocialPlatformSpec("Twitter / X (16:9)", 1280, 720, "https://x.com/compose/post", "Akun gratis biasanya dibatasi sekitar 140 dtk."),
        SocialPlatformSpec("YouTube (16:9 Full HD)", 1920, 1080, "https://studio.youtube.com/", "Format lebar standar.")
    )

    val AVATAR_CHARACTERS = listOf(
        "" to "Tanpa avatar",
        "f1" to "Cewek profesional (kuncir, blazer)",
        "f2" to "Cewek berhijab (blazer)",
        "f3" to "Cewek customer service (headset)",
        "m1" to "Cowok profesional (jas & dasi)",
        "m2" to "Cowok berkacamata (jas)",
        "m3" to "Cowok customer service (headset)",
        "foto" to "Foto saya (kepala 3D)",
        "img" to "Gambar sendiri (PNG transparan)"
    )

    val AVATAR_SKINS = listOf("Cerah", "Sawo muda", "Sawo matang", "Gelap")
    val SKIN_COLORS = listOf(Color(0xFFF5D0BA), Color(0xFFE4B48E), Color(0xFFC68B59), Color(0xFF8D5524))

    val AVATAR_CLOTHES = listOf(
        "" to "Navy (bawaan)",
        "a" to "Ikuti warna tema",
        "b" to "Biru",
        "r" to "Merah",
        "g" to "Hijau",
        "u" to "Ungu",
        "k" to "Hitam",
        "w" to "Putih"
    )

    val VOICE_STYLE_PRESETS = listOf(
        "" to "Bawaan",
        "deep, authoritative, confident, steady, slow and clear" to "Berwibawa",
        "calm, professional news anchor, clear and measured" to "Pembaca berita",
        "warm, friendly, gentle and reassuring" to "Hangat",
        "energetic, cheerful, slightly faster" to "Ceria"
    )

    fun defaultScenes(): List<SceneItem> = listOf(
        SceneItem(
            layout = "pembuka",
            title = "Presentasi Studio Suara AI",
            body = "Suara Narasi & Animasi Sinematik\nStudio Suara AI\nEdisi Mobile",
            text = "Selamat datang di Studio Suara AI, platform pembuat presentasi dan video bernarasi.",
            cap = false,
            av = true,
            ps = 0
        ),
        SceneItem(
            layout = "poin",
            title = "Keunggulan Utama",
            body = "Narasi dengan suaramu sendiri\nTema tampilan profesional\nEkspor video dan PPTX",
            text = "Berikut tiga keunggulan utama dari studio ini.",
            cap = true,
            av = true
        ),
        SceneItem(
            layout = "penutup",
            title = "Terima Kasih",
            body = "Sampai jumpa di karya berikutnya\nStudio Suara AI",
            text = "Terima kasih telah menyaksikan presentasi ini.",
            cap = false,
            av = true,
            ps = 1
        )
    )
}
