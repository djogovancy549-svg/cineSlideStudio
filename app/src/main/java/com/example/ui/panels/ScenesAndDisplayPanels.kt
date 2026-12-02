package com.example.ui.panels

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioDurationHelpers
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdeganPanel(state: StudioUiState, vm: StudioViewModel) {
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            vm.addSlide("foto")
            vm.addPhotoSlideImages(uris)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionCard(
            title = "Daftar Adegan (${state.scenes.size})",
            subtitle = "Ketuk adegan untuk mengedit, atau ubah urutannya.",
            accentColor = FlexAdegan
        ) {
            state.scenes.forEachIndexed { idx, sc ->
                val isSel = idx == state.currentSceneIndex
                val dur = StudioDurationHelpers.sceneDurationSec(sc)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSel) FlexAdegan.copy(alpha = 0.2f) else StudioField,
                    border = BorderStroke(1.dp, if (isSel) FlexAdegan else StudioLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { vm.selectScene(idx) }
                        .testTag("scene_row_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = layoutIconFor(sc.layout),
                            contentDescription = null,
                            tint = if (isSel) FlexAdegan else StudioMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${sc.title.ifBlank { sc.layout.uppercase() }}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = StudioText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${sc.layout.replaceFirstChar { it.uppercase() }} · ${String.format("%.1f", dur)} dtk" +
                                    (if (sc.audioPath != null) " · Suara AI siap" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sc.audioPath != null) StudioOk else StudioMuted
                            )
                        }
                        if (isSel) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Dipilih", tint = FlexAdegan, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StudioSecondaryButton("Naik", { vm.moveCurrentScene(-1) }, icon = Icons.Default.ArrowUpward, enabled = state.currentSceneIndex > 0, modifier = Modifier.weight(1f))
                StudioSecondaryButton("Turun", { vm.moveCurrentScene(1) }, icon = Icons.Default.ArrowDownward, enabled = state.currentSceneIndex < state.scenes.lastIndex, modifier = Modifier.weight(1f))
                StudioSecondaryButton("Hapus", { vm.deleteCurrentScene() }, icon = Icons.Default.DeleteOutline, accent = StudioBad, enabled = state.scenes.size > 1, modifier = Modifier.weight(1f))
            }
        }

        StudioSectionCard(
            title = "Tambah Adegan Baru",
            subtitle = "Sisipkan tepat setelah adegan yang sedang dipilih.",
            accentColor = FlexTampilan
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioPrimaryButton("Slide Poin", { vm.addSlide("poin") }, icon = Icons.Default.Add, containerColor = FlexAdegan, contentColor = Color.White, testTag = "add_slide_btn")
                StudioSecondaryButton("Video Dubbing", { vm.addSlide("video") }, icon = Icons.Default.Videocam, accent = FlexMedia)
                StudioSecondaryButton("Pembuka", { vm.addSlide("pembuka") }, icon = Icons.Default.Movie, accent = FlexTampilan)
                StudioSecondaryButton("Penutup", { vm.addSlide("penutup") }, icon = Icons.Default.Flag, accent = FlexTampilan)
                StudioSecondaryButton("Slide Foto", {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, icon = Icons.Default.PhotoLibrary, accent = FlexAvatar)
                StudioSecondaryButton("Intro Sinematik", { vm.addSlide("intro_avengers") }, icon = Icons.Default.AutoAwesome, accent = FlexEfek)
                StudioSecondaryButton("Animasi Gerak", { vm.addSlide("gerak") }, icon = Icons.Default.Animation, accent = FlexTeks)
            }
        }
    }
}

private fun layoutIconFor(id: String): ImageVector = when (id) {
    "pembuka" -> Icons.Default.Movie
    "foto" -> Icons.Default.PhotoLibrary
    "judul" -> Icons.Default.Title
    "poin" -> Icons.Default.FormatListBulleted
    "split" -> Icons.Default.ViewSidebar
    "splitL" -> Icons.Default.VerticalSplit
    "kartu" -> Icons.Default.CropPortrait
    "atas" -> Icons.Default.TableRows
    "tengah" -> Icons.Default.Panorama
    "kutipan" -> Icons.Default.FormatQuote
    "dua" -> Icons.Default.ViewColumn
    "angka" -> Icons.Default.LooksOne
    "garis" -> Icons.Default.Timeline
    "bagian" -> Icons.Default.Bookmark
    "penutup" -> Icons.Default.Flag
    "video" -> Icons.Default.Videocam
    "gerak" -> Icons.Default.AutoAwesome
    else -> Icons.Default.Layers
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TampilanPanel(state: StudioUiState, vm: StudioViewModel) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }

    val slidePhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris -> vm.addPhotoSlideImages(uris) }

    val sceneMontagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris -> vm.addMontageImages(uris, forScene = true) }

    val sharedMontagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris -> vm.addMontageImages(uris, forScene = false) }

    var layoutMenuOpen by remember { mutableStateOf(false) }
    val activeLayout = StudioCatalogs.LAYOUTS.firstOrNull { it.id == sc.layout } ?: StudioCatalogs.LAYOUTS[0]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionCard(
            title = "Tata Letak (17 Pilihan)",
            accentColor = FlexTampilan
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudioField,
                    border = BorderStroke(1.dp, FlexTampilan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { layoutMenuOpen = true }
                        .testTag("layout_dropdown")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                layoutIconFor(activeLayout.id),
                                contentDescription = activeLayout.label,
                                tint = FlexTampilan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = activeLayout.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudioText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (layoutMenuOpen) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Pilih tata letak",
                            tint = FlexTampilan
                        )
                    }
                }

                DropdownMenu(
                    expanded = layoutMenuOpen,
                    onDismissRequest = { layoutMenuOpen = false },
                    modifier = Modifier
                        .background(StudioPanel)
                        .widthIn(min = 220.dp)
                        .heightIn(max = 420.dp)
                ) {
                    StudioCatalogs.LAYOUTS.forEachIndexed { idx, layout ->
                        val on = sc.layout == layout.id
                        DropdownMenuItem(
                            modifier = Modifier
                                .background(if (on) FlexTampilan.copy(alpha = 0.16f) else Color.Transparent)
                                .testTag("layout_${layout.id}"),
                            leadingIcon = {
                                Icon(
                                    layoutIconFor(layout.id),
                                    contentDescription = null,
                                    tint = if (on) FlexTampilan else StudioMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "${idx + 1}. ${layout.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (on) FlexTampilan else StudioText,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = if (on) {
                                { Icon(Icons.Default.Check, contentDescription = "Terpilih", tint = FlexTampilan, modifier = Modifier.size(18.dp)) }
                            } else null,
                            onClick = {
                                vm.updateCurrentScene { it.copy(layout = layout.id) }
                                layoutMenuOpen = false
                            }
                        )
                    }
                }
            }
        }

        // Slide foto subpanel
        if (sc.layout == "foto") {
            StudioSectionCard(
                title = "Slide Foto (50 Animasi)",
                subtitle = "Foto tersimpan: ${sc.imgs.size} dari maks 10 foto.",
                accentColor = FlexAvatar
            ) {
                if (sc.imgs.isEmpty()) {
                    StudioStepTipCard("Tambahkan minimal 1 foto agar slide foto tampil maksimal.", accentColor = FlexAvatar)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioPrimaryButton("Tambah Foto", {
                        slidePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, icon = Icons.Default.AddPhotoAlternate, containerColor = FlexAvatar, contentColor = Color.White)
                    if (sc.imgs.isNotEmpty()) {
                        StudioSecondaryButton("Hapus Foto Terakhir", { vm.removePhotoSlideImage(sc.imgs.lastIndex) }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                    }
                }
                StudioDropdown(
                    label = "Gaya animasi foto (${StudioCatalogs.PST_STYLES.size} pilihan)",
                    selectedLabel = "${sc.ps + 1}. ${StudioCatalogs.PST_STYLES.getOrElse(sc.ps) { StudioCatalogs.PST_STYLES[0] }.name}",
                    options = StudioCatalogs.PST_STYLES.mapIndexed { idx, p -> idx to "${idx + 1}. ${p.name}" },
                    onSelect = { i -> vm.updateCurrentScene { it.copy(ps = i) } }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        StudioDropdown(
                            label = "Efek teks",
                            selectedLabel = if (sc.ft == 2) "Ketik (kursor)" else "Muncul perlahan",
                            options = listOf(2 to "Ketik (kursor)", 0 to "Muncul perlahan"),
                            onSelect = { v -> vm.updateCurrentScene { it.copy(ft = v) } }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StudioDropdown(
                            label = "Posisi teks",
                            selectedLabel = when (sc.fp) { 1 -> "Tengah"; 2 -> "Atas"; else -> "Bawah" },
                            options = listOf(0 to "Bawah", 1 to "Tengah", 2 to "Atas"),
                            onSelect = { v -> vm.updateCurrentScene { it.copy(fp = v) } }
                        )
                    }
                }
                StudioCheckboxRow("Bunyi ketikan saat teks muncul", sc.fc) { c ->
                    vm.updateCurrentScene { it.copy(fc = c) }
                }
                StudioPrimaryButton("Putar Slide Foto", { vm.playCurrentScene() }, icon = Icons.Default.PlayArrow)
            }
        }

        // Pembuka / Penutup subpanel
        if (sc.layout == "pembuka" || sc.layout == "penutup") {
            StudioSectionCard(
                title = "Animasi Pembuka / Penutup (50 Gaya)",
                subtitle = "Foto montase adegan: ${sc.monUris.size}/20 · Bersama: ${state.sharedMontageUris.size}/12",
                accentColor = FlexEfek
            ) {
                StudioDropdown(
                    label = "Gaya animasi sinematik (${StudioCatalogs.OPN_STYLES.size} pilihan)",
                    selectedLabel = "${sc.ps + 1}. ${StudioCatalogs.OPN_STYLES.getOrElse(sc.ps) { StudioCatalogs.OPN_STYLES[0] }.name}",
                    options = StudioCatalogs.OPN_STYLES.mapIndexed { idx, op -> idx to "${idx + 1}. ${op.name}" },
                    onSelect = { i -> vm.updateCurrentScene { it.copy(ps = i) } }
                )
                StudioDropdown(
                    label = "Animasi teks",
                    selectedLabel = when (sc.pt) { 1 -> "Zoom"; 2 -> "Ketik"; 3 -> "Geser dari kiri"; else -> "Naik + muncul" },
                    options = listOf(0 to "Naik + muncul", 1 to "Zoom", 2 to "Ketik", 3 to "Geser dari kiri"),
                    onSelect = { v -> vm.updateCurrentScene { it.copy(pt = v) } }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSecondaryButton("Foto Adegan Ini", {
                        sceneMontagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, icon = Icons.Default.AddPhotoAlternate, accent = FlexEfek)
                    StudioSecondaryButton("Foto Bersama", {
                        sharedMontagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, icon = Icons.Default.Collections)
                }
                StudioCheckboxRow("Dentuman & desis sinematik", sc.niSfx) { c ->
                    vm.updateCurrentScene { it.copy(niSfx = c) }
                }
                StudioCheckboxRow("Montase otomatis memakai foto proyek", sc.niAuto) { c ->
                    vm.updateCurrentScene { it.copy(niAuto = c) }
                }
                StudioPrimaryButton("Putar Animasi", { vm.playCurrentScene() }, icon = Icons.Default.PlayArrow, containerColor = FlexEfek, contentColor = Color.White)
            }
        }

        // Animasi gerak subpanel
        if (sc.layout == "gerak") {
            StudioSectionCard(
                title = "Animasi Gerak (50 Tema)",
                subtitle = "Latar visual bergerak halus untuk adegan teks atau transisi.",
                accentColor = FlexTeks
            ) {
                StudioDropdown(
                    label = "Tema latar bergerak (50 pilihan)",
                    selectedLabel = "${sc.gt + 1}. ${StudioCatalogs.GT_THEMES.getOrElse(sc.gt) { StudioCatalogs.GT_THEMES[0] }.name}",
                    options = StudioCatalogs.GT_THEMES.mapIndexed { idx, g -> idx to "${idx + 1}. ${g.name}" },
                    onSelect = { i -> vm.updateCurrentScene { it.copy(gt = i) } }
                )
                StudioLabeledSlider("Kecepatan gerak", sc.gs, 0.5f..2.0f, { v ->
                    vm.updateCurrentScene { it.copy(gs = v) }
                }, "${String.format("%.1f", sc.gs)}x")
                StudioLabeledSlider("Durasi minimal (detik)", sc.gd, 3f..20f, { v ->
                    vm.updateCurrentScene { it.copy(gd = v) }
                }, "${vFormat(sc.gd)} dtk")
                StudioDropdown(
                    label = "Posisi teks di layar",
                    selectedLabel = when (sc.gp) { 1 -> "Bawah"; 2 -> "Atas"; 3 -> "Tanpa teks"; else -> "Tengah" },
                    options = listOf(0 to "Tengah", 1 to "Bawah", 2 to "Atas", 3 to "Tanpa teks"),
                    onSelect = { v -> vm.updateCurrentScene { it.copy(gp = v) } }
                )
                StudioPrimaryButton("Putar Animasi Gerak", { vm.playCurrentScene() }, icon = Icons.Default.PlayArrow, containerColor = FlexTeks, contentColor = StudioGoldInk)
            }
        }
    }
}

private fun vFormat(v: Float): String = String.format("%.1f", v)
