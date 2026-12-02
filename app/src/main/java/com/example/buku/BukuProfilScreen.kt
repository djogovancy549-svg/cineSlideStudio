package com.example.buku

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudioCatalogs
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun BukuProfilScreen(
    vm: BukuViewModel,
    onImportBookToVideo: (BookItem) -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Compact Header + Section Dropdown Bar
        Surface(
            color = StudioPanel,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, FlexBuku.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(FlexBuku.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = FlexBuku, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Buku Profil Studio",
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${state.books.size} buku · 100 cover · Ekspor PDF",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { vm.startNewBook() },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = FlexBuku,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("buku_new_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Buat buku baru", modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = { uriHandler.openUri(StudioCatalogs.BUKU_PROFIL_URL) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Buka versi Web / Sheet",
                                tint = StudioMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                StudioDropdown(
                    label = "",
                    selectedLabel = "Halaman: ${state.section.label}",
                    options = BukuNavSection.entries.map { it to it.label },
                    onSelect = vm::setSection,
                    testTag = "buku_section_dropdown"
                )

                if (state.isBusy) {
                    LinearProgressIndicator(
                        color = FlexBuku,
                        trackColor = StudioField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }

                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when (state.section) {
            BukuNavSection.DASHBOARD -> BukuDashboardSection(state, vm)
            BukuNavSection.BUAT_EDIT -> BukuEditorSection(state, vm)
            BukuNavSection.KOLEKSI -> BukuKoleksiSection(state, vm)
            BukuNavSection.GALERI -> BukuGaleriSection(state, vm)
            BukuNavSection.BACA -> BukuBacaPdfSection(state, vm, onImportBookToVideo)
            BukuNavSection.PANDUAN -> BukuPanduanSection()
        }
    }
}

@Composable
private fun BukuDashboardSection(
    state: BukuUiState,
    vm: BukuViewModel
) {
    var slideIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            slideIdx = (slideIdx + 1) % BukuCatalogs.BANNER_SLIDES.size
        }
    }
    val curSlide = BukuCatalogs.BANNER_SLIDES[slideIdx]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 6-slide Auto-rotating Hero Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = curSlide.color.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, curSlide.color.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(curSlide.color.copy(alpha = 0.28f), StudioPanel)))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedContent(targetState = curSlide, label = "buku_banner") { sl ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(sl.emoji, fontSize = 36.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    sl.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    sl.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            BukuCatalogs.BANNER_SLIDES.indices.forEach { i ->
                                Box(
                                    modifier = Modifier
                                        .width(if (i == slideIdx) 18.dp else 7.dp)
                                        .height(7.dp)
                                        .clip(CircleShape)
                                        .background(if (i == slideIdx) StudioGold else StudioText.copy(alpha = 0.3f))
                                        .clickable { slideIdx = i }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { slideIdx = (slideIdx - 1 + BukuCatalogs.BANNER_SLIDES.size) % BukuCatalogs.BANNER_SLIDES.size },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Slide sebelumnya", tint = StudioText)
                            }
                            IconButton(
                                onClick = { slideIdx = (slideIdx + 1) % BukuCatalogs.BANNER_SLIDES.size },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Slide berikutnya", tint = StudioText)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioPrimaryButton(
                            text = "Buat Buku Baru",
                            icon = Icons.Default.Add,
                            onClick = { vm.startNewBook() },
                            containerColor = FlexBuku,
                            contentColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        StudioSecondaryButton(
                            text = "100 Cover",
                            icon = Icons.Default.Palette,
                            onClick = { vm.setSection(BukuNavSection.GALERI) },
                            accent = StudioGold
                        )
                    }
                }
            }
        }

        // Stat Summary + Category Breakdown
        StudioSectionCard(title = "Ringkasan Koleksi (${state.books.size} Buku)", accentColor = FlexBuku) {
            val total = state.books.size.coerceAtLeast(1)
            BookKind.entries.forEach { kind ->
                val count = state.books.count { it.kindId == kind.id }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${kind.emoji} ${kind.label}", style = MaterialTheme.typography.bodySmall, color = StudioText)
                        Text("$count", style = MaterialTheme.typography.labelMedium, color = kind.accentColor, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { count.toFloat() / total.toFloat() },
                        color = kind.accentColor,
                        trackColor = StudioField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }

        // Recent Books Row
        StudioSectionCard(title = "Buku Terbaru", accentColor = StudioGold) {
            if (state.books.isEmpty()) {
                StudioStepTipCard("Belum ada buku tersimpan. Ketuk Buat Buku Baru untuk memulai.")
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.books.take(8).forEach { bk ->
                        Column(
                            modifier = Modifier
                                .width(116.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioField)
                                .clickable { vm.openRead(bk.id) }
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            BookCoverCanvas(book = bk, compact = true, modifier = Modifier.fillMaxWidth())
                            Text(
                                text = bk.title.ifBlank { "Tanpa Judul" },
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BukuKoleksiSection(
    state: BukuUiState,
    vm: BukuViewModel
) {
    val q = state.searchQuery.trim().lowercase()
    val filtered = remember(state.books, q, state.filterKindId) {
        state.books.filter { b ->
            val matchKind = state.filterKindId.isBlank() || b.kindId == state.filterKindId
            val matchQuery = q.isBlank() ||
                b.title.lowercase().contains(q) ||
                b.subtitle.lowercase().contains(q) ||
                b.author.lowercase().contains(q) ||
                b.organization.lowercase().contains(q)
            matchKind && matchQuery
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioSectionCard(title = "Cari & Filter Koleksi (${filtered.size})", accentColor = FlexSosmed) {
            StudioTextField(
                label = "",
                value = state.searchQuery,
                onValueChange = vm::setSearch,
                placeholder = "Cari judul, penulis, atau organisasi..."
            )
            val filterOpts = listOf("" to "Semua Jenis Buku") +
                BookKind.entries.map { it.id to "${it.emoji} ${it.label}" }
            StudioDropdown(
                label = "Filter Jenis",
                selectedLabel = filterOpts.firstOrNull { it.first == state.filterKindId }?.second ?: "Semua Jenis Buku",
                options = filterOpts,
                onSelect = vm::setFilterKind
            )
        }

        if (filtered.isEmpty()) {
            StudioSectionCard(title = "Tidak ada buku", accentColor = StudioMuted) {
                StudioStepTipCard("Tidak ada buku yang sesuai pencarian. Coba ubah filter atau buat buku baru.")
                StudioPrimaryButton(
                    text = "Buat Buku Baru",
                    icon = Icons.Default.Add,
                    onClick = { vm.startNewBook() },
                    containerColor = FlexBuku,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            filtered.forEach { bk ->
                val kind = BookKind.fromId(bk.kindId)
                Surface(
                    color = StudioPanel,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCoverCanvas(
                            book = bk,
                            compact = true,
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { vm.openRead(bk.id) }
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "${kind.emoji} ${kind.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = kind.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                bk.title.ifBlank { "Tanpa Judul" },
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (bk.subtitle.isNotBlank()) {
                                Text(
                                    bk.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                StudioPrimaryButton(
                                    text = "Baca",
                                    icon = Icons.Default.MenuBook,
                                    onClick = { vm.openRead(bk.id) },
                                    containerColor = FlexBuku,
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalIconButton(
                                    onClick = { vm.openEdit(bk.id) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = StudioField, contentColor = StudioGold),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit buku", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = { vm.duplicateBook(bk.id) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = StudioField, contentColor = FlexSosmed),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Duplikat buku", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = { vm.deleteBook(bk.id) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = StudioField, contentColor = StudioBad),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus buku", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BukuGaleriSection(
    state: BukuUiState,
    vm: BukuViewModel
) {
    val cat = state.galleryCategory.ifBlank { "A" }
    val sampleBook = remember(state.editorBook.title, state.editorBook.kindId) {
        state.editorBook.copy(
            title = state.editorBook.title.ifBlank { "Profil Studio Anda" },
            subtitle = state.editorBook.subtitle.ifBlank { "Subjudul atau ringkasan singkat" }
        )
    }
    val coverIds = remember(cat) { (1..25).map { "$cat$it" } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioSectionCard(title = "Galeri 100 Cover Profesional", accentColor = StudioGold) {
            StudioDropdown(
                label = "Kategori Cover",
                selectedLabel = BukuCatalogs.COVER_CATEGORIES.firstOrNull { it.first == cat }?.second ?: cat,
                options = BukuCatalogs.COVER_CATEGORIES,
                onSelect = vm::setGalleryCategory
            )
        }

        coverIds.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { cid ->
                    Surface(
                        color = StudioPanel,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioLine),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BookCoverCanvas(
                                book = sampleBook,
                                coverIdOverride = cid,
                                compact = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cid, style = MaterialTheme.typography.labelMedium, color = StudioGold, fontWeight = FontWeight.Bold)
                                StudioPrimaryButton(
                                    text = "Pakai",
                                    onClick = { vm.startNewBook(coverId = cid) },
                                    containerColor = FlexBuku,
                                    contentColor = Color.White
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BukuBacaPdfSection(
    state: BukuUiState,
    vm: BukuViewModel,
    onImportBookToVideo: (BookItem) -> Unit
) {
    val book = state.books.firstOrNull { it.id == state.readingBookId } ?: state.editorBook
    val kind = BookKind.fromId(book.kindId)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioSectionCard(title = "Pratinjau & Ekspor PDF", accentColor = FlexBuku) {
            if (state.books.isNotEmpty()) {
                val bookOpts = state.books.map { it.id to (it.title.ifBlank { "Tanpa Judul" }) }
                StudioDropdown(
                    label = "Buku yang Dibaca",
                    selectedLabel = book.title.ifBlank { "Pilih Buku" },
                    options = bookOpts,
                    onSelect = vm::openRead
                )
            }

            StudioDropdown(
                label = "Ukuran Kertas PDF",
                selectedLabel = state.paperSize.label,
                options = PdfPaperSize.entries.map { it to it.label },
                onSelect = vm::setPdfPaperSize
            )

            StudioDropdown(
                label = "Tata Letak Bab PDF",
                selectedLabel = state.pdfLayoutMode.label,
                options = PdfLayoutMode.entries.map { it to it.label },
                onSelect = vm::setPdfLayoutMode
            )

            StudioCheckboxRow(
                label = "Orientasi Kertas Lanskap (Mendatar)",
                checked = state.isLandscapePdf,
                onCheckedChange = vm::setPdfLandscape
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPrimaryButton(
                    text = "Ekspor PDF",
                    icon = Icons.Default.PictureAsPdf,
                    onClick = vm::exportCurrentReadingBookPdf,
                    enabled = !state.isBusy,
                    containerColor = FlexBuku,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f),
                    testTag = "buku_export_pdf_button"
                )
                StudioSecondaryButton(
                    text = "Edit",
                    icon = Icons.Default.Edit,
                    onClick = { if (book.id.isNotBlank()) vm.openEdit(book.id) else vm.setSection(BukuNavSection.BUAT_EDIT) },
                    accent = StudioGold
                )
            }

            StudioSecondaryButton(
                text = "Jadikan Slide Video di Studio Suara AI",
                icon = Icons.Default.Slideshow,
                onClick = { onImportBookToVideo(book) },
                accent = FlexNarasi,
                modifier = Modifier.fillMaxWidth(),
                testTag = "buku_to_video_button"
            )
        }

        // Cover Sheet Preview
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BookCoverCanvas(book = book, modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth())
                }
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Text(
                    "${kind.emoji} ${kind.label.uppercase()}",
                    color = kind.accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    book.title.ifBlank { "Tanpa Judul" },
                    color = Color(0xFF0F172A),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                if (book.subtitle.isNotBlank()) {
                    Text(book.subtitle, color = Color(0xFF475569), fontSize = 14.sp)
                }

                book.chapters.forEachIndexed { idx, ch ->
                    if (ch.title.isNotBlank() || ch.body.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "BAB ${idx + 1} · ${ch.title.uppercase()}",
                                color = kind.accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                ch.body.ifBlank { "-" },
                                color = Color(0xFF1E293B),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                val contacts = listOfNotNull(
                    book.address.takeIf { it.isNotBlank() }?.let { "Alamat: $it" },
                    book.phone.takeIf { it.isNotBlank() }?.let { "Telepon: $it" },
                    book.email.takeIf { it.isNotBlank() }?.let { "Email: $it" },
                    book.website.takeIf { it.isNotBlank() }?.let { "Website: $it" }
                )
                if (contacts.isNotEmpty()) {
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("KONTAK", color = kind.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            contacts.forEach { c -> Text(c, color = Color(0xFF334155), fontSize = 12.sp) }
                        }
                    }
                }
            }
        }

        // Lampiran Photo Pages Preview
        book.lampiran.forEachIndexed { pageIdx, pg ->
            LampiranPageCard(
                page = pg,
                pageIndex = pageIdx,
                watermark = book.watermark,
                book = book
            )
        }
    }
}

@Composable
private fun BukuPanduanSection() {
    val steps = listOf(
        "1. Pilih Jenis Buku" to "Tentukan jenis buku (Aplikasi, Pribadi, Perusahaan, Usaha, atau Panduan) agar kerangka 6 bab otomatis menyesuaikan.",
        "2. Desain Cover dari 100 Pilihan" to "Gunakan tab Tema (A/F/D/M), Ikon (30 simbol), 35 Gaya Garis geometris, dan 10 Palet warna custom.",
        "3. Isi 6 Bab & Informasi Kontak" to "Pilih Bab 1–6 lewat menu dropdown dan isi konten serta alamat, WhatsApp, email, atau website Anda.",
        "4. Lampiran Foto & Watermark" to "Tambahkan hingga 20 halaman lampiran berisi 6 foto per halaman dengan 30 tema bingkai dan watermark teks/logo.",
        "5. Ekspor PDF Siap Cetak" to "Pilih ukuran kertas A4, Legal, F4, atau Letter lalu ekspor dan bagikan sebagai dokumen PDF multi-halaman.",
        "6. Ubah Jadi Slide Video" to "Ketuk \"Jadikan Slide Video\" di layar Baca untuk mengirim isi buku langsung menjadi slide presentasi di Studio Suara AI."
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        steps.forEach { (title, desc) ->
            StudioSectionCard(title = title, accentColor = FlexBuku) {
                Text(desc, style = MaterialTheme.typography.bodySmall, color = StudioText)
            }
        }
    }
}
