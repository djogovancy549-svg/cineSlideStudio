package com.example.ui.panels

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioDurationHelpers
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NarasiPanel(state: StudioUiState, vm: StudioViewModel) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }
    var cueBulkScript by remember { mutableStateOf("") }

    val customFxPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) vm.addCrowdEffect("berkas", uri) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Narasi AI card
        StudioSectionCard(
            title = "Narasi AI (Suara Utama)",
            subtitle = if (sc.audioPath != null) "Audio siap (${String.format("%.1f", sc.audioDurationSec)} dtk)" else "Tulis naskah lalu ketuk Buat Narasi AI.",
            accentColor = FlexNarasi
        ) {
            StudioTextField(
                label = "Teks narasi (dibacakan AI)",
                value = sc.text,
                onValueChange = { txt -> vm.updateCurrentScene { it.copy(text = txt) } },
                singleLine = false,
                minLines = 3,
                placeholder = "Tulis naskah narasi untuk adegan ini...",
                testTag = "narration_input"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    StudioCheckboxRow("Subtitle di layar", sc.cap) { c ->
                        vm.updateCurrentScene { it.copy(cap = c) }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    StudioCheckboxRow("Tampilkan avatar", sc.av) { c ->
                        vm.updateCurrentScene { it.copy(av = c) }
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPrimaryButton(
                    text = if (state.isBusy) "Memproses..." else "Buat Narasi AI",
                    icon = Icons.Default.RecordVoiceOver,
                    onClick = { vm.generateCurrentSceneNarration() },
                    enabled = !state.isBusy,
                    containerColor = FlexNarasi,
                    contentColor = Color(0xFF042417),
                    testTag = "generate_narration_btn"
                )
                StudioSecondaryButton(
                    text = "Buat Semua Adegan",
                    icon = Icons.Default.AutoFixHigh,
                    onClick = { vm.generateAllScenesNarration() },
                    enabled = !state.isBusy
                )
                if (sc.audioPath != null) {
                    StudioSecondaryButton("Dengar Audio", { vm.mediaHelper.playAudioFile(sc.audioPath) }, icon = Icons.Default.PlayArrow, accent = StudioGold)
                    StudioSecondaryButton("Bagikan Audio", { vm.shareCurrentSceneAudio() }, icon = Icons.Default.Share, accent = FlexSosmed)
                }
            }
        }

        // Narasi sesuai video (cues)
        if (sc.layout == "video") {
            StudioSectionCard(
                title = "Narasi Sesuai Video (${sc.cues.size} Cue)",
                subtitle = "Atur kapan AI mulai bicara agar pas dengan kejadian di klip video.",
                accentColor = FlexSosmed,
                collapsible = true,
                initiallyExpanded = true
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioPrimaryButton("+ Cue di ${String.format("%.1f", state.playbackSceneTimeSec)}s", {
                        vm.updateCurrentScene { s ->
                            val vt = (s.cues.lastOrNull()?.vt ?: s.vs) + 1.5f
                            s.copy(cues = s.cues + NarrationCue(vt = vt, text = "Bagian narasi baru"))
                        }
                    }, icon = Icons.Default.Add, containerColor = FlexSosmed, contentColor = Color.White)
                    StudioSecondaryButton("Bagi Rata", {
                        val cues = sc.cues
                        if (cues.isNotEmpty()) {
                            val span = (sc.mediaDurationSec - sc.vs).coerceAtLeast(cues.size * 2f)
                            val updated = cues.mapIndexed { idx, c ->
                                c.copy(vt = sc.vs + 0.4f + idx * (span / cues.size))
                            }
                            vm.updateCurrentScene { it.copy(cues = updated) }
                        }
                    }, icon = Icons.Default.ViewWeek)
                    StudioSecondaryButton("Rapikan Jeda", {
                        var cursor = sc.vs
                        val sorted = sc.cues.sortedBy { it.vt }.map { c ->
                            val st = maxOf(c.vt, cursor)
                            val d = if (c.audioDurationSec > 0f) c.audioDurationSec else (c.text.length / 13f).coerceAtLeast(1.2f)
                            cursor = st + d + 0.35f
                            c.copy(vt = st)
                        }
                        vm.updateCurrentScene { it.copy(cues = sorted) }
                    }, icon = Icons.Default.AutoAwesomeMotion)
                }

                StudioTextField(
                    label = "Bagi naskah otomatis ke video",
                    value = cueBulkScript,
                    onValueChange = { cueBulkScript = it },
                    singleLine = false,
                    minLines = 2,
                    placeholder = "Tempel naskah lengkap, akan dipecah otomatis per kalimat..."
                )
                StudioSecondaryButton("Pecah Naskah ke Video", {
                    val split = StudioDurationHelpers.splitScriptIntoCues(sc, cueBulkScript)
                    if (split.isNotEmpty()) {
                        vm.updateCurrentScene { it.copy(cues = split) }
                        vm.setStatus("${split.size} bagian narasi dibuat.")
                    }
                }, icon = Icons.Default.Splitscreen)

                if (sc.cues.isEmpty()) {
                    StudioStepTipCard("Belum ada cue timeline. Tambahkan manual atau tempel naskah panjang di atas.", accentColor = FlexSosmed)
                } else {
                    sc.cues.forEachIndexed { idx, cue ->
                        Surface(color = StudioField, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Cue #${idx + 1} · ${StudioDurationHelpers.formatPrecise(cue.vt)}" +
                                            (if (cue.audioPath != null) " · Siap" else ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (cue.audioPath != null) StudioOk else StudioGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (cue.audioPath != null) {
                                            StudioSecondaryButton("Putar", { vm.mediaHelper.playAudioFile(cue.audioPath) }, icon = Icons.Default.PlayArrow)
                                        }
                                        StudioSecondaryButton("Hapus", {
                                            vm.updateCurrentScene { s -> s.copy(cues = s.cues.filterNot { it.id == cue.id }) }
                                        }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                                    }
                                }
                                StudioTextField("Teks cue", cue.text, { v ->
                                    vm.updateCurrentScene { s -> s.copy(cues = s.cues.map { if (it.id == cue.id) it.copy(text = v, audioPath = null) else it }) }
                                })
                                StudioLabeledSlider("Mulai di video (detik)", cue.vt, 0f..60f, { v ->
                                    vm.updateCurrentScene { s -> s.copy(cues = s.cues.map { if (it.id == cue.id) it.copy(vt = v) else it }) }
                                })
                                StudioDropdown(
                                    label = "Suara cue",
                                    selectedLabel = when (cue.voiceMode) { "clone" -> "Suaraku (kloning)"; "female" -> "Cewek AI"; "male" -> "Cowok AI"; else -> "Ikuti suara aktif" },
                                    options = listOf("follow" to "Ikuti suara aktif", "clone" to "Suaraku (kloning)", "female" to "Cewek AI", "male" to "Cowok AI"),
                                    onSelect = { m ->
                                        vm.updateCurrentScene { s -> s.copy(cues = s.cues.map { if (it.id == cue.id) it.copy(voiceMode = m) else it }) }
                                    }
                                )
                            }
                        }
                    }
                    StudioPrimaryButton("Buat Semua Suara Cue", { vm.generateAllCuesForCurrentScene() }, icon = Icons.Default.GraphicEq, enabled = !state.isBusy)
                }
            }
        }

        // Suara Ramai
        StudioSectionCard(
            title = "Suara Ramai (${sc.fx.size})",
            subtitle = "Yel-yel, sorak, tepuk tangan, atau efek audio sendiri.",
            accentColor = FlexAvatar,
            collapsible = true,
            initiallyExpanded = sc.fx.isNotEmpty()
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPrimaryButton("+ Yel-yel / Slogan", { vm.addCrowdEffect("yel") }, icon = Icons.Default.Campaign, containerColor = FlexAvatar, contentColor = Color.White)
                StudioSecondaryButton("+ Sorak", { vm.addCrowdEffect("sorak") }, accent = FlexAvatar)
                StudioSecondaryButton("+ Tepuk Tangan", { vm.addCrowdEffect("tepuk") }, accent = FlexAvatar)
                StudioSecondaryButton("+ Ramai", { vm.addCrowdEffect("ramai") }, accent = FlexAvatar)
                StudioSecondaryButton("+ Efek Sendiri", { customFxPicker.launch("audio/*") }, icon = Icons.Default.UploadFile)
            }
            if (sc.fx.isEmpty()) {
                StudioStepTipCard("Ketuk salah satu tombol di atas untuk menyisipkan efek suara penonton.", accentColor = FlexAvatar)
            } else {
                sc.fx.forEachIndexed { idx, fx ->
                    Surface(color = StudioField, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${idx + 1}. ${fx.name} · ${fx.startSec}s", style = MaterialTheme.typography.labelMedium, color = StudioGold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StudioSecondaryButton("Putar", { vm.previewCrowdEffect(fx) }, icon = Icons.Default.PlayArrow)
                                    StudioSecondaryButton("Hapus", {
                                        vm.updateCurrentScene { s -> s.copy(fx = s.fx.filterNot { it.id == fx.id }) }
                                    }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                                }
                            }
                            if (fx.type == "yel") {
                                StudioTextField("Teks yel-yel", fx.text, { txt ->
                                    vm.updateCurrentScene { s -> s.copy(fx = s.fx.map { if (it.id == fx.id) it.copy(text = txt) else it }) }
                                })
                                StudioPrimaryButton("Buat Suara Yel-yel (Colab)", { vm.generateOrRebuildCrowdEffect(fx.id) }, icon = Icons.Default.RecordVoiceOver, enabled = !state.isBusy)
                            }
                            StudioLabeledSlider("Mulai (detik)", fx.startSec, 0f..30f, { v ->
                                vm.updateCurrentScene { s -> s.copy(fx = s.fx.map { if (it.id == fx.id) it.copy(startSec = v) else it }) }
                            })
                            StudioLabeledSlider("Volume", fx.volume, 0.1f..1f, { v ->
                                vm.updateCurrentScene { s -> s.copy(fx = s.fx.map { if (it.id == fx.id) it.copy(volume = v) else it }) }
                            })
                        }
                    }
                }
            }
        }

        // Suara Latar Drama (35 Tema)
        StudioSectionCard(
            title = "Suara Latar Drama (35 Tema)",
            subtitle = if (sc.amThemeIndex in StudioCatalogs.AMT_THEMES.indices) {
                "Aktif: ${StudioCatalogs.AMT_THEMES[sc.amThemeIndex]}"
            } else "Tambahkan suara alam, hujan, ketegangan, atau suasana latar.",
            accentColor = FlexTeks,
            collapsible = true,
            initiallyExpanded = sc.amThemeIndex >= 0
        ) {
            StudioDropdown(
                label = "Pilih tema suasana (35 pilihan)",
                selectedLabel = if (sc.amThemeIndex in StudioCatalogs.AMT_THEMES.indices) {
                    "${sc.amThemeIndex + 1}. ${StudioCatalogs.AMT_THEMES[sc.amThemeIndex]}"
                } else "Tanpa suara latar drama",
                options = listOf(-1 to "Tanpa suara latar drama") + StudioCatalogs.AMT_THEMES.mapIndexed { idx, name -> idx to "${idx + 1}. $name" },
                onSelect = { idx -> vm.updateCurrentScene { it.copy(amThemeIndex = idx) } }
            )
            StudioLabeledSlider("Volume suara latar drama", sc.amVolume, 0f..1f, { v ->
                vm.updateCurrentScene { it.copy(amVolume = v) }
            }, "${(sc.amVolume * 100).toInt()}%")
            StudioCheckboxRow("Lanjutkan dari adegan sebelumnya", sc.amContinuePrev) { c ->
                vm.updateCurrentScene { it.copy(amContinuePrev = c) }
            }
            StudioCheckboxRow("Hentikan suara sebelumnya", sc.amStopPrev) { c ->
                vm.updateCurrentScene { it.copy(amStopPrev = c) }
            }
            StudioSecondaryButton("Dengar Tema Drama", { vm.previewDramaTheme(sc.amThemeIndex, sc.amVolume) }, icon = Icons.Default.PlayArrow, accent = FlexTeks)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EfekPanel(state: StudioUiState, vm: StudioViewModel) {
    val sc = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }
    var splitSecInput by remember(sc.id) { mutableStateOf("2.5") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Intro Sinematik Avengers
        StudioSectionCard(
            title = "Intro Sinematik (${sc.ni.size} Sisipan)",
            subtitle = "Tambahkan animasi judul sinematik lengkap dengan dentuman boom.",
            accentColor = FlexEfek
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPrimaryButton("Sisipan di Adegan Ini", { vm.addCinematicInsert() }, icon = Icons.Default.Add, containerColor = FlexEfek, contentColor = Color.White)
                StudioSecondaryButton("Intro Adegan Sendiri", { vm.addSlide("intro_avengers") }, icon = Icons.Default.Movie, accent = FlexEfek)
            }

            if (sc.ni.isEmpty()) {
                StudioStepTipCard("Belum ada sisipan intro di adegan ini. Ketuk Sisipan di Adegan Ini untuk menambahkan.", accentColor = FlexEfek)
            } else {
                sc.ni.forEachIndexed { idx, ni ->
                    Surface(color = StudioField, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Sisipan #${idx + 1} (${ni.startSec}s–${ni.startSec + ni.durSec}s)", style = MaterialTheme.typography.labelMedium, color = FlexEfek)
                                StudioSecondaryButton("Hapus", {
                                    vm.updateCurrentScene { s -> s.copy(ni = s.ni.filterNot { it.id == ni.id }) }
                                }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                            }
                            StudioDropdown(
                                label = "Gaya intro",
                                selectedLabel = StudioCatalogs.OPN_STYLES.getOrElse(ni.styleIndex) { StudioCatalogs.OPN_STYLES[0] }.name,
                                options = StudioCatalogs.OPN_STYLES.mapIndexed { i, op -> i to "${i + 1}. ${op.name}" },
                                onSelect = { stIdx ->
                                    vm.updateCurrentScene { s -> s.copy(ni = s.ni.map { if (it.id == ni.id) it.copy(styleIndex = stIdx) else it }) }
                                }
                            )
                            StudioTextField("Judul intro", ni.title, { v ->
                                vm.updateCurrentScene { s -> s.copy(ni = s.ni.map { if (it.id == ni.id) it.copy(title = v) else it }) }
                            })
                            StudioTextField("Subjudul", ni.line1, { v ->
                                vm.updateCurrentScene { s -> s.copy(ni = s.ni.map { if (it.id == ni.id) it.copy(line1 = v) else it }) }
                            })
                            StudioLabeledSlider("Mulai (detik)", ni.startSec, 0f..30f, { v ->
                                vm.updateCurrentScene { s -> s.copy(ni = s.ni.map { if (it.id == ni.id) it.copy(startSec = v) else it }) }
                            })
                            StudioCheckboxRow("Dentuman sinematik", ni.sfxEnabled) { c ->
                                vm.updateCurrentScene { s -> s.copy(ni = s.ni.map { if (it.id == ni.id) it.copy(sfxEnabled = c) else it }) }
                            }
                        }
                    }
                }
            }

            if (sc.layout == "video") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StudioTextField("Pecah video di (dtk)", splitSecInput, { splitSecInput = it }, modifier = Modifier.weight(1f))
                    StudioSecondaryButton("Pecah & Sisip", {
                        vm.splitVideoAndInsertIntro(splitSecInput.toFloatOrNull() ?: 2.5f)
                    }, icon = Icons.Default.ContentCut, accent = FlexEfek)
                }
            }
        }

        // Gaya Iklan
        StudioSectionCard(
            title = "Gaya Iklan (Kamera, Promo & CTA)",
            subtitle = if (sc.ik.on) "Aktif · ${sc.ik.badge.ifBlank { "Tanpa lencana" }}" else "Preset sekali klik untuk promo, diskon, & tombol CTA.",
            accentColor = StudioGold,
            collapsible = true,
            initiallyExpanded = true
        ) {
            Text("Pilihan sekali klik:", style = MaterialTheme.typography.bodySmall, color = StudioMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioCatalogs.AD_PRESETS.forEach { preset ->
                    StudioSecondaryButton(preset.name, { vm.applyAdPreset(preset) }, icon = Icons.Default.Bolt, accent = StudioGold)
                }
            }
            StudioCheckboxRow("Aktifkan gaya iklan", sc.ik.on) { c ->
                vm.updateCurrentScene { it.copy(ik = it.ik.copy(on = c)) }
            }
            StudioDropdown(
                label = "Gerak kamera",
                selectedLabel = sc.ik.cam.ifBlank { "Diam" },
                options = listOf("" to "Diam", "in" to "Zoom masuk", "out" to "Zoom keluar", "punch" to "Potong zoom", "beat" to "Zoom hentak", "geser" to "Geser", "goyang" to "Goyang"),
                onSelect = { v -> vm.updateCurrentScene { it.copy(ik = it.ik.copy(cam = v, on = true)) } }
            )
            StudioTextField("Label promo (starburst)", sc.ik.badge, { v ->
                vm.updateCurrentScene { it.copy(ik = it.ik.copy(badge = v, on = true)) }
            }, placeholder = "PROMO! / DISKON 50%")
            StudioTextField("Tombol ajakan (CTA)", sc.ik.cta, { v ->
                vm.updateCurrentScene { it.copy(ik = it.ik.copy(cta = v, on = true)) }
            }, placeholder = "Pesan Sekarang")
        }

        // Adegan Iklan
        StudioSectionCard(
            title = "Adegan Iklan (Presenter, Kartu, Karosel)",
            subtitle = if (sc.ad.mode.isNotEmpty()) "Mode aktif: ${sc.ad.mode}" else "Buat tampilan banner iklan profesional.",
            accentColor = FlexSosmed,
            collapsible = true,
            initiallyExpanded = sc.ad.mode.isNotEmpty()
        ) {
            StudioDropdown(
                label = "Mode adegan iklan",
                selectedLabel = when (sc.ad.mode) {
                    "presenter" -> "Presenter di depan gambar"
                    "floating" -> "Kartu foto melayang"
                    "carousel" -> "Karosel"
                    else -> "Nonaktif"
                },
                options = listOf("" to "Nonaktif", "presenter" to "Presenter di depan gambar", "floating" to "Kartu foto melayang", "carousel" to "Karosel"),
                onSelect = { m -> vm.updateCurrentScene { it.copy(ad = it.ad.copy(mode = m)) } }
            )
            if (sc.ad.mode.isNotEmpty()) {
                StudioDropdown(
                    label = "Palet warna iklan",
                    selectedLabel = sc.ad.pal,
                    options = StudioCatalogs.AD_PALETTES.keys.map { it to it.replaceFirstChar { c -> c.uppercase() } },
                    onSelect = { p -> vm.updateCurrentScene { it.copy(ad = it.ad.copy(pal = p)) } }
                )
                StudioTextField("Judul layanan", sc.ad.title, { v -> vm.updateCurrentScene { it.copy(ad = it.ad.copy(title = v)) } })
                StudioTextField("Deskripsi singkat", sc.ad.desc, { v -> vm.updateCurrentScene { it.copy(ad = it.ad.copy(desc = v)) } })
                StudioTextField("Tombol utama", sc.ad.b1, { v -> vm.updateCurrentScene { it.copy(ad = it.ad.copy(b1 = v)) } })
            }
        }
    }
}
