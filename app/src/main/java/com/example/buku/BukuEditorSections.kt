package com.example.buku

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BukuEditorSection(
    state: BukuUiState,
    vm: BukuViewModel
) {
    val book = state.editorBook
    var selectedChapterIdx by remember(book.id) { mutableIntStateOf(0) }
    var activeLampiranPageId by remember { mutableStateOf<String?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris ->
        val pageId = activeLampiranPageId
        if (pageId != null && uris.isNotEmpty()) {
            vm.addPhotosToLampiran(pageId, uris)
        }
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) vm.setWatermarkLogo(uri)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Live Cover Preview + Quick Save Row
        Surface(
            color = StudioPanel,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, FlexBuku.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCoverCanvas(
                    book = book,
                    compact = true,
                    modifier = Modifier.width(102.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val curKind = BookKind.fromId(book.kindId)
                    Text(
                        text = if (book.id.isBlank()) "Buku Baru" else "Edit Buku",
                        style = MaterialTheme.typography.labelSmall,
                        color = FlexBuku,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = book.title.ifBlank { "Judul belum diisi" },
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${curKind.emoji} ${curKind.label} · Cover ${book.coverId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudioPrimaryButton(
                            text = "Simpan",
                            icon = Icons.Default.Save,
                            onClick = vm::saveEditorBook,
                            containerColor = FlexBuku,
                            contentColor = Color.White,
                            modifier = Modifier.weight(1f),
                            testTag = "buku_save_button"
                        )
                    }
                }
            }
        }

        // Cover Designer Card (Dropdown-based)
        StudioSectionCard(
            title = "Desain Cover (${book.coverId})",
            accentColor = FlexBuku,
            collapsible = true,
            initiallyExpanded = true
        ) {
            StudioDropdown(
                label = "Bagian Desainer Cover",
                selectedLabel = state.designerTab.label,
                options = BukuDesignerTab.entries.map { it to it.label },
                onSelect = vm::setDesignerTab,
                testTag = "buku_designer_tab_dropdown"
            )

            when (state.designerTab) {
                BukuDesignerTab.TEMA -> {
                    val cat = state.coverCategory.ifBlank { "A" }
                    val themeIds = (1..25).map { "$cat$it" }
                    StudioDropdown(
                        label = "Kategori Cover (100 Total)",
                        selectedLabel = BukuCatalogs.COVER_CATEGORIES.firstOrNull { it.first == cat }?.second ?: cat,
                        options = BukuCatalogs.COVER_CATEGORIES,
                        onSelect = vm::setCoverCategory
                    )
                    StudioDropdown(
                        label = "Pilih Nomor Cover",
                        selectedLabel = "Cover ${book.coverId}",
                        options = themeIds.map { it to "Cover $it" },
                        onSelect = { cid -> vm.updateEditor { it.copy(coverId = cid) } }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        themeIds.forEach { cid ->
                            val selected = book.coverId == cid
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) StudioGold else StudioLine,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { vm.updateEditor { it.copy(coverId = cid) } }
                                    .padding(4.dp)
                            ) {
                                BookCoverCanvas(
                                    book = book,
                                    coverIdOverride = cid,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = cid,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) StudioGold else StudioMuted,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                BukuDesignerTab.IKON -> {
                    val iconOpts = listOf("" to "Otomatis (sesuai jenis buku)") +
                        BukuCatalogs.ICONS.map { it to "$it Ikon $it" }
                    val curIconLabel = if (book.coverConfig.customIcon.isBlank()) "Otomatis (sesuai jenis buku)"
                        else "${book.coverConfig.customIcon} Ikon ${book.coverConfig.customIcon}"
                    StudioDropdown(
                        label = "Ikon Cover (30 Pilihan)",
                        selectedLabel = curIconLabel,
                        options = iconOpts,
                        onSelect = { ic -> vm.updateCoverConfig { it.copy(customIcon = ic) } }
                    )
                    Text("Warna Lingkaran Ikon", style = MaterialTheme.typography.bodySmall, color = StudioMuted)
                    SwatchRow(
                        selectedHex = book.coverConfig.iconCircleHex,
                        includeAuto = true,
                        onSelect = { hex -> vm.updateCoverConfig { it.copy(iconCircleHex = hex) } }
                    )
                }

                BukuDesignerTab.GARIS -> {
                    val effectiveLine = book.coverConfig.lineStyle
                        ?: if (book.coverId.startsWith("M")) 0 else 1
                    val lineOpts = listOf(0 to "0. Tanpa Garis") +
                        BukuCatalogs.LINE_STYLE_NAMES.mapIndexed { idx, name -> (idx + 1) to "${idx + 1}. $name" }
                    val selectedLineLabel = lineOpts.firstOrNull { it.first == effectiveLine }?.second ?: "1. Bingkai Penuh"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(StudioField)
                                .border(1.dp, StudioLine, RoundedCornerShape(8.dp))
                                .padding(4.dp)
                        ) {
                            LineStylePreviewBox(styleIndex = effectiveLine, modifier = Modifier.fillMaxWidth())
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StudioDropdown(
                                label = "Gaya Garis Cover (35 Gaya)",
                                selectedLabel = selectedLineLabel,
                                options = lineOpts,
                                onSelect = { st -> vm.updateCoverConfig { it.copy(lineStyle = st) } }
                            )
                        }
                    }

                    val dashOpts = listOf(0 to "Solid", 1 to "Putus-putus", 2 to "Titik", 3 to "Titik-garis")
                    StudioDropdown(
                        label = "Pola Garis",
                        selectedLabel = dashOpts.firstOrNull { it.first == book.coverConfig.lineDashMode }?.second ?: "Solid",
                        options = dashOpts,
                        onSelect = { dm -> vm.updateCoverConfig { it.copy(lineDashMode = dm) } }
                    )

                    Text("Warna Garis", style = MaterialTheme.typography.bodySmall, color = StudioMuted)
                    SwatchRow(
                        selectedHex = book.coverConfig.lineColorHex,
                        includeAuto = true,
                        onSelect = { hex -> vm.updateCoverConfig { it.copy(lineColorHex = hex) } }
                    )

                    StudioLabeledSlider(
                        label = "Ketebalan Garis",
                        value = book.coverConfig.lineWidth,
                        valueRange = 1f..10f,
                        onValueChange = { w -> vm.updateCoverConfig { it.copy(lineWidth = w) } },
                        valueDisplay = "${book.coverConfig.lineWidth.roundToInt()} px"
                    )
                    StudioLabeledSlider(
                        label = "Opasitas Garis",
                        value = book.coverConfig.lineOpacity,
                        valueRange = 0.15f..1f,
                        onValueChange = { op -> vm.updateCoverConfig { it.copy(lineOpacity = op) } },
                        valueDisplay = "${(book.coverConfig.lineOpacity * 100).roundToInt()}%"
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            StudioCheckboxRow("Balik Horizontal", book.coverConfig.flipX) { fx ->
                                vm.updateCoverConfig { it.copy(flipX = fx) }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StudioCheckboxRow("Balik Vertikal", book.coverConfig.flipY) { fy ->
                                vm.updateCoverConfig { it.copy(flipY = fy) }
                            }
                        }
                    }

                    StudioSecondaryButton(
                        text = "Reset Garis",
                        icon = Icons.Default.Refresh,
                        onClick = vm::resetLineConfig,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                BukuDesignerTab.WARNA -> {
                    Text("Palet Cepat (10 Tema)", style = MaterialTheme.typography.bodySmall, color = StudioMuted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BukuCatalogs.PAL.forEachIndexed { idx, pal ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(pal.bg)
                                    .border(3.dp, pal.accent, CircleShape)
                                    .clickable { vm.applyQuickPalette(idx) }
                            )
                        }
                    }
                    StudioTextField(
                        label = "Warna Latar Custom (Hex, mis. #0F2742)",
                        value = book.coverConfig.customBgHex,
                        onValueChange = { v -> vm.updateCoverConfig { it.copy(customBgHex = v) } },
                        placeholder = "Kosongkan = ikut tema cover"
                    )
                    StudioTextField(
                        label = "Warna Aksen Custom (Hex, mis. #C9A227)",
                        value = book.coverConfig.customAccentHex,
                        onValueChange = { v -> vm.updateCoverConfig { it.copy(customAccentHex = v) } },
                        placeholder = "Kosongkan = ikut tema cover"
                    )
                    StudioTextField(
                        label = "Warna Teks Custom (Hex, mis. #FFFFFF)",
                        value = book.coverConfig.customTextHex,
                        onValueChange = { v -> vm.updateCoverConfig { it.copy(customTextHex = v) } },
                        placeholder = "Kosongkan = ikut tema cover"
                    )
                    StudioSecondaryButton(
                        text = "Reset Warna Cover",
                        icon = Icons.Default.Refresh,
                        onClick = vm::resetColorConfig,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Identitas Buku Card
        StudioSectionCard(
            title = "Identitas & Informasi Buku",
            accentColor = FlexTampilan,
            collapsible = true,
            initiallyExpanded = true
        ) {
            val curKind = BookKind.fromId(book.kindId)
            StudioDropdown(
                label = "Jenis Buku",
                selectedLabel = "${curKind.emoji} ${curKind.label}",
                options = BookKind.entries.map { it.id to "${it.emoji} ${it.label}" },
                onSelect = vm::setEditorKind
            )
            StudioTextField(
                label = "Judul Buku *",
                value = book.title,
                onValueChange = { v -> vm.updateEditor { it.copy(title = v) } },
                placeholder = "Contoh: Profil Studio Kreatif",
                testTag = "buku_title_input"
            )
            StudioTextField(
                label = "Subjudul / Tagline",
                value = book.subtitle,
                onValueChange = { v -> vm.updateEditor { it.copy(subtitle = v) } },
                placeholder = "Ringkasan singkat satu kalimat"
            )
            StudioTextField(
                label = "Penulis / Penyusun",
                value = book.author,
                onValueChange = { v -> vm.updateEditor { it.copy(author = v) } }
            )
            StudioTextField(
                label = "Organisasi / Perusahaan / Nama App",
                value = book.organization,
                onValueChange = { v -> vm.updateEditor { it.copy(organization = v) } }
            )
        }

        // 6 Chapters Card (Dropdown-guided so it stays clean & uncluttered)
        val filledChapters = book.chapters.count { it.body.isNotBlank() }
        StudioSectionCard(
            title = "Isi Bab Buku ($filledChapters/6 Terisi)",
            accentColor = FlexNarasi,
            collapsible = true,
            initiallyExpanded = true
        ) {
            val chapOptions = (0 until 6).map { idx ->
                val ch = book.chapters.getOrNull(idx)
                val mark = if (!ch?.body.isNullOrBlank()) " ✓" else ""
                idx to "Bab ${idx + 1}: ${ch?.title?.ifBlank { "Tanpa judul" } ?: "Bab ${idx + 1}"}$mark"
            }
            val safeIdx = selectedChapterIdx.coerceIn(0, 5)
            val curChap = book.chapters.getOrNull(safeIdx) ?: ChapterEntry("Bab ${safeIdx + 1}", "")

            StudioDropdown(
                label = "Pilih Bab yang Diedit",
                selectedLabel = chapOptions[safeIdx].second,
                options = chapOptions,
                onSelect = { selectedChapterIdx = it },
                testTag = "buku_chapter_dropdown"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioSecondaryButton(
                    text = "Bab Sebelumnya",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    onClick = { if (safeIdx > 0) selectedChapterIdx = safeIdx - 1 },
                    enabled = safeIdx > 0,
                    modifier = Modifier.weight(1f)
                )
                StudioSecondaryButton(
                    text = "Bab Berikutnya",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    onClick = { if (safeIdx < 5) selectedChapterIdx = safeIdx + 1 },
                    enabled = safeIdx < 5,
                    modifier = Modifier.weight(1f)
                )
            }

            StudioTextField(
                label = "Judul Bab ${safeIdx + 1}",
                value = curChap.title,
                onValueChange = { v -> vm.updateChapter(safeIdx, title = v) }
            )
            StudioTextField(
                label = "Isi Bab ${safeIdx + 1}",
                value = curChap.body,
                onValueChange = { v -> vm.updateChapter(safeIdx, body = v) },
                singleLine = false,
                minLines = 4,
                maxLines = 10,
                placeholder = "Tulis isi bab di sini..."
            )
        }

        // Kontak Card
        StudioSectionCard(
            title = "Informasi Kontak",
            accentColor = FlexSosmed,
            collapsible = true,
            initiallyExpanded = false
        ) {
            StudioTextField(
                label = "Alamat",
                value = book.address,
                onValueChange = { v -> vm.updateEditor { it.copy(address = v) } }
            )
            StudioTextField(
                label = "Telepon / WhatsApp",
                value = book.phone,
                onValueChange = { v -> vm.updateEditor { it.copy(phone = v) } }
            )
            StudioTextField(
                label = "Email",
                value = book.email,
                onValueChange = { v -> vm.updateEditor { it.copy(email = v) } }
            )
            StudioTextField(
                label = "Website / Tautan",
                value = book.website,
                onValueChange = { v -> vm.updateEditor { it.copy(website = v) } }
            )
        }

        // Watermark & Lampiran Foto Card
        StudioSectionCard(
            title = "Lampiran Foto (${book.lampiran.size}/20 Hal) & Watermark",
            accentColor = FlexMedia,
            collapsible = true,
            initiallyExpanded = false
        ) {
            val wm = book.watermark
            val wmModeOpts = listOf(
                "none" to "Tanpa Watermark",
                "text" to "Watermark Teks",
                "logo" to "Watermark Logo / Gambar"
            )
            StudioDropdown(
                label = "Mode Watermark Lampiran",
                selectedLabel = wmModeOpts.firstOrNull { it.first == wm.mode }?.second ?: "Tanpa Watermark",
                options = wmModeOpts,
                onSelect = { m -> vm.updateEditor { it.copy(watermark = it.watermark.copy(mode = m)) } }
            )

            if (wm.mode == "text") {
                StudioTextField(
                    label = "Teks Watermark",
                    value = wm.text,
                    onValueChange = { t -> vm.updateEditor { it.copy(watermark = it.watermark.copy(text = t)) } },
                    placeholder = "Kosongkan = pakai nama organisasi/judul"
                )
            } else if (wm.mode == "logo") {
                StudioSecondaryButton(
                    text = if (wm.logoUri != null) "Ganti Gambar Logo Watermark" else "Pilih Logo Watermark",
                    icon = Icons.Default.Image,
                    onClick = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (wm.mode != "none") {
                val posOpts = listOf(
                    "c" to "Tengah Diagonal",
                    "b" to "Pojok Kanan Bawah",
                    "t" to "Berulang di Halaman",
                    "f" to "Di Setiap Foto"
                )
                StudioDropdown(
                    label = "Posisi Watermark",
                    selectedLabel = posOpts.firstOrNull { it.first == wm.position }?.second ?: "Tengah Diagonal",
                    options = posOpts,
                    onSelect = { p -> vm.updateEditor { it.copy(watermark = it.watermark.copy(position = p)) } }
                )
                StudioLabeledSlider(
                    label = "Transparansi Watermark",
                    value = wm.opacity,
                    valueRange = 0.05f..0.60f,
                    onValueChange = { op -> vm.updateEditor { it.copy(watermark = it.watermark.copy(opacity = op)) } },
                    valueDisplay = "${(wm.opacity * 100).roundToInt()}%"
                )
            }

            HorizontalDivider(color = StudioLine)

            StudioPrimaryButton(
                text = "Tambah Halaman Lampiran (${book.lampiran.size}/20)",
                icon = Icons.Default.AddPhotoAlternate,
                onClick = vm::addLampiranPage,
                enabled = book.lampiran.size < 20,
                containerColor = FlexMedia,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            )

            book.lampiran.forEachIndexed { pageIdx, pg ->
                Surface(
                    color = StudioField,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StudioLine),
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
                            Text(
                                text = "Halaman ${pageIdx + 1} (${pg.photos.size}/6 foto)",
                                style = MaterialTheme.typography.labelMedium,
                                color = FlexMedia,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                IconButton(
                                    onClick = { vm.moveLampiranPage(pageIdx, -1) },
                                    enabled = pageIdx > 0,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Naik", tint = StudioMuted, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { vm.moveLampiranPage(pageIdx, 1) },
                                    enabled = pageIdx < book.lampiran.lastIndex,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Turun", tint = StudioMuted, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { vm.deleteLampiranPage(pg.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus halaman", tint = StudioBad, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        StudioTextField(
                            label = "Judul Lampiran",
                            value = pg.title,
                            onValueChange = { v ->
                                vm.updateEditor { b ->
                                    b.copy(lampiran = b.lampiran.map { if (it.id == pg.id) it.copy(title = v) else it })
                                }
                            }
                        )

                        val themeOpts = BukuCatalogs.LAMPIRAN_THEMES.mapIndexed { idx, th -> idx to "${idx + 1}. ${th.name}" }
                        StudioDropdown(
                            label = "Tema Halaman (30 Pilihan)",
                            selectedLabel = themeOpts.getOrNull(pg.themeIndex)?.second ?: "1. Klasik Putih",
                            options = themeOpts,
                            onSelect = { ti ->
                                vm.updateEditor { b ->
                                    b.copy(lampiran = b.lampiran.map { if (it.id == pg.id) it.copy(themeIndex = ti) else it })
                                }
                            }
                        )

                        if (pg.photos.size < 6) {
                            StudioSecondaryButton(
                                text = "Pilih Foto (${pg.photos.size}/6)",
                                icon = Icons.Default.AddAPhoto,
                                onClick = {
                                    activeLampiranPageId = pg.id
                                    multiPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                accent = FlexMedia,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        pg.photos.forEachIndexed { phIdx, ph ->
                            val bmp = rememberDecodedBitmap(ph.uriString)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StudioPanel)
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(StudioField),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(bmp, contentDescription = "Foto ${phIdx + 1}", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    } else {
                                        Icon(Icons.Default.Image, contentDescription = null, tint = StudioMuted)
                                    }
                                }
                                OutlinedTextField(
                                    value = ph.caption,
                                    onValueChange = { cap -> vm.updateLampiranPhotoCaption(pg.id, ph.id, cap) },
                                    singleLine = true,
                                    placeholder = { Text("Keterangan foto...", style = MaterialTheme.typography.labelSmall) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = StudioField,
                                        unfocusedContainerColor = StudioField,
                                        focusedTextColor = StudioText,
                                        unfocusedTextColor = StudioText,
                                        focusedBorderColor = FlexMedia,
                                        unfocusedBorderColor = StudioLine
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { vm.removeLampiranPhoto(pg.id, ph.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus foto", tint = StudioBad, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        StudioPrimaryButton(
            text = "Simpan & Buka Pratinjau Buku",
            icon = Icons.Default.CheckCircle,
            onClick = vm::saveEditorBook,
            containerColor = FlexBuku,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth(),
            testTag = "buku_save_bottom_button"
        )
    }
}

@Composable
private fun SwatchRow(
    selectedHex: String,
    includeAuto: Boolean,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (includeAuto) {
            val isAuto = selectedHex.isBlank()
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (isAuto) StudioGold.copy(alpha = 0.2f) else StudioField,
                border = BorderStroke(1.5.dp, if (isAuto) StudioGold else StudioLine),
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .clickable { onSelect("") }
            ) {
                Text(
                    "Auto",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAuto) StudioGold else StudioText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
        BukuCatalogs.SWATCHES.forEach { hex ->
            val col = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.White)
            val isSelected = selectedHex.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) StudioGold else StudioLine,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}
