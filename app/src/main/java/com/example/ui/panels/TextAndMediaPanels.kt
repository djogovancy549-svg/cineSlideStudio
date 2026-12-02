package com.example.ui.panels

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioDurationHelpers
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeksPanel(state: StudioUiState, vm: StudioViewModel) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionCard(
            title = "Judul & Isi Slide",
            subtitle = "Teks ditampilkan otomatis sesuai tata letak adegan yang dipilih.",
            accentColor = FlexTeks
        ) {
            StudioTextField(
                label = "Judul",
                value = sc.title,
                onValueChange = { txt -> vm.updateCurrentScene { it.copy(title = txt) } },
                placeholder = "Judul utama slide",
                testTag = "slide_title_input"
            )
            StudioTextField(
                label = "Isi slide (satu baris = satu poin)",
                value = sc.body,
                onValueChange = { txt -> vm.updateCurrentScene { it.copy(body = txt) } },
                singleLine = false,
                minLines = 4,
                placeholder = "Ketik --- di baris sendiri untuk pindah halaman manual.\nLayout Angka: 85% | Kepuasan pelanggan",
                testTag = "slide_body_input"
            )
            StudioStepTipCard(
                text = "Lebih dari 8 poin pindah halaman otomatis. Untuk Pembuka: baris 1 subjudul, baris 2 presenter, baris 3 tanggal.",
                accentColor = FlexTeks
            )
        }

        if (sc.layout == "video" || sc.tv.themeIndex >= 0) {
            StudioSectionCard(
                title = "Tema & Tulisan Video (25 Tema)",
                subtitle = "Tambahkan judul melayang, lower-third, dan ticker berita di atas video.",
                accentColor = FlexTampilan,
                collapsible = true,
                initiallyExpanded = true
            ) {
                StudioDropdown(
                    label = "Tema tulisan bergerak (25 pilihan)",
                    selectedLabel = if (sc.tv.themeIndex >= 0) {
                        "${sc.tv.themeIndex + 1}. ${StudioCatalogs.TH_THEMES[sc.tv.themeIndex].name}"
                    } else "Tanpa tema",
                    options = listOf(-1 to "Tanpa tema") + StudioCatalogs.TH_THEMES.mapIndexed { idx, th -> idx to "${idx + 1}. ${th.name}" },
                    onSelect = { idx -> vm.updateCurrentScene { it.copy(tv = it.tv.copy(themeIndex = idx)) } }
                )
                StudioCheckboxRow("Hiasan layar bergerak (ticker/sinema/scan)", sc.tv.deco) { c ->
                    vm.updateCurrentScene { it.copy(tv = it.tv.copy(deco = c)) }
                }
                StudioTextField(
                    label = "Teks ticker berita",
                    value = sc.tv.tickerInfo,
                    onValueChange = { t -> vm.updateCurrentScene { it.copy(tv = it.tv.copy(tickerInfo = t)) } }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioPrimaryButton("Tambah Tulisan", { vm.addVideoTextItem() }, icon = Icons.Default.Add, containerColor = FlexTeks, contentColor = StudioGoldInk)
                    StudioSecondaryButton("Pakai di Semua Video", { vm.applyVideoTextThemeToAll() }, icon = Icons.Default.DoneAll)
                }

                if (sc.tv.items.isEmpty()) {
                    StudioStepTipCard("Belum ada tulisan overlay. Ketuk Tambah Tulisan untuk memunculkan teks di detik tertentu.", accentColor = FlexTampilan)
                } else {
                    sc.tv.items.forEachIndexed { idx, item ->
                        Surface(
                            color = StudioField,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Tulisan #${idx + 1} (${item.startSec}s · ${item.durSec}s)", style = MaterialTheme.typography.labelMedium, color = StudioGold)
                                    StudioSecondaryButton("Hapus", {
                                        vm.updateCurrentScene { s -> s.copy(tv = s.tv.copy(items = s.tv.items.filterNot { it.id == item.id })) }
                                    }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                                }
                                StudioTextField("Teks utama", item.text, { v ->
                                    vm.updateCurrentScene { s -> s.copy(tv = s.tv.copy(items = s.tv.items.map { if (it.id == item.id) it.copy(text = v) else it })) }
                                })
                                StudioLabeledSlider("Mulai (detik)", item.startSec, 0f..30f, { v ->
                                    vm.updateCurrentScene { s -> s.copy(tv = s.tv.copy(items = s.tv.items.map { if (it.id == item.id) it.copy(startSec = v) else it })) }
                                })
                                StudioLabeledSlider("Posisi atas-bawah (%)", item.posY, 10f..92f, { v ->
                                    vm.updateCurrentScene { s -> s.copy(tv = s.tv.copy(items = s.tv.items.map { if (it.id == item.id) it.copy(posY = v) else it })) }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaPanel(state: StudioUiState, vm: StudioViewModel) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }
    var cutTimeInput by remember(sc.id) { mutableStateOf("2.5") }
    var captionBulkInput by remember { mutableStateOf("") }
    var chatDraft by remember { mutableStateOf("") }
    var brollMode by remember { mutableStateOf("ponsel") }

    val mediaPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = vm.getApplication<android.app.Application>().contentResolver.getType(uri).orEmpty()
            vm.setSceneBackgroundMedia(uri, isVideo = mime.startsWith("video"))
        }
    }

    val ovPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris -> vm.addOverlayPhotos(uris) }

    val brollPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = vm.getApplication<android.app.Application>().contentResolver.getType(uri).orEmpty()
            vm.addEduBroll(uri, isVideo = mime.startsWith("video"), mode = brollMode)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Latar / klip
        StudioSectionCard(
            title = "Latar / Klip (Gambar atau Video)",
            subtitle = sc.bgLabel.ifBlank { "Belum ada gambar atau video latar yang dipilih." },
            accentColor = FlexMedia
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPrimaryButton("Pilih Gambar / Video", {
                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                }, icon = Icons.Default.PermMedia, containerColor = FlexMedia, contentColor = Color.White, testTag = "pick_media_btn")
                if (sc.bgUri != null) {
                    StudioSecondaryButton("Hapus", { vm.clearSceneBackgroundMedia() }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                }
            }
            StudioDropdown(
                label = "Ukuran gambar / klip",
                selectedLabel = if (sc.fit == "penuh") "Penuh (isi area)" else "Pas (seluruh gambar terlihat)",
                options = listOf("pas" to "Pas (seluruh gambar terlihat)", "penuh" to "Penuh (isi area)"),
                onSelect = { f -> vm.updateCurrentScene { it.copy(fit = f) } }
            )
        }

        // Pengaturan Klip & Potong/Kecepatan
        if (sc.layout == "video" || sc.bgIsVideo) {
            StudioSectionCard(
                title = "Pengaturan Klip & Potong",
                subtitle = "Atur titik mulai, suara asli video, dan kecepatan per segmen.",
                accentColor = FlexSosmed,
                collapsible = true,
                initiallyExpanded = true
            ) {
                StudioLabeledSlider("Mulai klip (detik)", sc.vs, 0f..60f, { v ->
                    vm.updateCurrentScene { it.copy(vs = v) }
                }, "${String.format("%.1f", sc.vs)} dtk")
                StudioLabeledSlider("Durasi manual (0 = otomatis)", sc.vd, 0f..90f, { v ->
                    vm.updateCurrentScene { it.copy(vd = v) }
                }, "${String.format("%.1f", sc.vd)} dtk")
                StudioDropdown(
                    label = "Suara asli video",
                    selectedLabel = when (sc.va) { "low" -> "Kecil, di belakang narasi"; "full" -> "Normal"; else -> "Bisukan (dubbing penuh)" },
                    options = listOf("mute" to "Bisukan (dubbing penuh)", "low" to "Kecil, di belakang narasi", "full" to "Normal"),
                    onSelect = { v -> vm.updateCurrentScene { it.copy(va = v) } }
                )

                // Colored segment bar
                Row(
                    modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(6.dp)).background(StudioField),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    sc.sg.rates.forEach { rate ->
                        val col = when {
                            rate == 0f -> StudioBad
                            rate < 1f -> FlexSosmed
                            rate > 1f -> StudioGold
                            else -> StudioOk
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(col))
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StudioTextField("Potong di detik", cutTimeInput, { cutTimeInput = it }, modifier = Modifier.weight(1f))
                    StudioPrimaryButton("Potong", {
                        vm.cutVideoAtTime(cutTimeInput.toFloatOrNull() ?: 2f)
                    }, icon = Icons.Default.ContentCut, containerColor = FlexSosmed, contentColor = Color.White)
                }
                sc.sg.rates.forEachIndexed { segIdx, rate ->
                    StudioDropdown(
                        label = "Segmen ${segIdx + 1} kecepatan",
                        selectedLabel = if (rate == 0f) "Lewati (cut)" else "${rate}x",
                        options = listOf(0f to "Lewati (cut)", 0.5f to "0.5x Lambat", 1f to "1.0x Normal", 1.5f to "1.5x Cepat", 2f to "2.0x Sangat Cepat"),
                        onSelect = { r ->
                            vm.updateCurrentScene { s ->
                                val nr = s.sg.rates.toMutableList().apply { set(segIdx, r) }
                                s.copy(sg = s.sg.copy(rates = nr))
                            }
                        }
                    )
                }
            }

            // Foto di atas video (OVS 25)
            StudioSectionCard(
                title = "Foto Kecil di Atas Video (25 Model)",
                subtitle = "Foto overlay terpasang: ${sc.ovUris.size}/3",
                accentColor = FlexAvatar,
                collapsible = true,
                initiallyExpanded = sc.ovUris.isNotEmpty()
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSecondaryButton("Tambah Foto (Maks 3)", {
                        ovPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, icon = Icons.Default.AddPhotoAlternate, accent = FlexAvatar)
                    if (sc.ovUris.isNotEmpty()) {
                        StudioSecondaryButton("Hapus Semua", { vm.updateCurrentScene { it.copy(ovUris = emptyList()) } }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                    }
                }
                StudioDropdown(
                    label = "Model tampilan foto (25 pilihan)",
                    selectedLabel = "${sc.ovs + 1}. ${StudioCatalogs.OVS_MODELS.getOrElse(sc.ovs) { StudioCatalogs.OVS_MODELS[0] }}",
                    options = StudioCatalogs.OVS_MODELS.mapIndexed { idx, name -> idx to "${idx + 1}. $name" },
                    onSelect = { idx -> vm.updateCurrentScene { it.copy(ovs = idx) } }
                )
            }

            // Konten Edukasi
            StudioSectionCard(
                title = "Konten Edukasi (9:16, Caption, Chat, B-Roll)",
                subtitle = if (sc.ed.active) "Aktif · ${sc.ed.captions.size} caption · ${sc.ed.chats.size} chat" else "Ketuk untuk mengatur caption, chat WhatsApp, & B-roll",
                accentColor = FlexNarasi,
                collapsible = true,
                initiallyExpanded = sc.ed.active
            ) {
                StudioPrimaryButton("Pasang Preset Edukasi 9:16", { vm.applyEduPreset() }, icon = Icons.Default.Bolt, containerColor = FlexNarasi, contentColor = Color(0xFF042417))
                StudioDropdown(
                    label = "Tema animasi layar (25 pilihan)",
                    selectedLabel = if (sc.ed.themeIndex >= 0) "${sc.ed.themeIndex + 1}. ${StudioCatalogs.EDT_THEMES[sc.ed.themeIndex].name}" else "Tanpa tema (polos)",
                    options = listOf(-1 to "Tanpa tema (polos)") + StudioCatalogs.EDT_THEMES.mapIndexed { idx, e -> idx to "${idx + 1}. ${e.name}" },
                    onSelect = { idx -> vm.updateCurrentScene { it.copy(ed = it.ed.copy(active = idx >= 0, themeIndex = idx)) } }
                )
                StudioTextField(
                    label = "Impor caption / SRT / naskah",
                    value = captionBulkInput,
                    onValueChange = { captionBulkInput = it },
                    singleLine = false,
                    minLines = 2,
                    placeholder = "Tempel teks SRT atau naskah narasi..."
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSecondaryButton("Buat Caption Otomatis", {
                        val caps = StudioDurationHelpers.parseCaptionInput(
                            captionBulkInput.ifBlank { sc.text.ifBlank { "Belajar membuat video edukasi menarik" } },
                            StudioDurationHelpers.sceneDurationSec(sc)
                        )
                        vm.updateCurrentScene { it.copy(ed = it.ed.copy(active = true, captions = caps)) }
                        vm.setStatus("${caps.size} caption edukasi dibuat.")
                    }, icon = Icons.Default.Subtitles, accent = FlexNarasi)
                    StudioSecondaryButton("+ Kata Kunci", {
                        vm.updateCurrentScene { s ->
                            val kw = EduKeywordItem(text = "KATA KUNCI", sub = "Poin penting")
                            s.copy(ed = s.ed.copy(active = true, keywords = s.ed.keywords + kw))
                        }
                    }, icon = Icons.Default.Label)
                }
                StudioTextField("Teks chat WhatsApp", chatDraft, { chatDraft = it }, placeholder = "Halo! Gimana caranya?")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSecondaryButton("+ Chat Kiri", {
                        if (chatDraft.isNotBlank()) {
                            vm.updateCurrentScene { s ->
                                val nextT = (s.ed.chats.lastOrNull()?.timeSec ?: 0f) + 1.5f
                                s.copy(ed = s.ed.copy(active = true, chats = s.ed.chats + EduChatItem(timeSec = nextT, side = "l", text = chatDraft)))
                            }
                            chatDraft = ""
                        }
                    }, modifier = Modifier.weight(1f))
                    StudioSecondaryButton("+ Chat Kanan", {
                        if (chatDraft.isNotBlank()) {
                            vm.updateCurrentScene { s ->
                                val nextT = (s.ed.chats.lastOrNull()?.timeSec ?: 0f) + 1.5f
                                s.copy(ed = s.ed.copy(active = true, chats = s.ed.chats + EduChatItem(timeSec = nextT, side = "r", text = chatDraft)))
                            }
                            chatDraft = ""
                        }
                    }, modifier = Modifier.weight(1f))
                }
                StudioDropdown(
                    label = "Mode sisipan B-roll",
                    selectedLabel = brollMode,
                    options = listOf("ponsel" to "Bingkai ponsel", "penuh" to "Layar penuh", "pas" to "Pas latar blur"),
                    onSelect = { brollMode = it }
                )
                StudioSecondaryButton("Sisipkan B-roll (${sc.ed.brolls.size})", {
                    brollPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                }, icon = Icons.Default.VideoLibrary, accent = FlexMedia)
            }
        }
    }
}
