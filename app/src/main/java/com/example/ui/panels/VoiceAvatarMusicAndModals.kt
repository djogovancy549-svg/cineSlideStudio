package com.example.ui.panels

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.StudioCatalogs
import com.example.data.StudioUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioDurationHelpers
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuaraAiPanel(state: StudioUiState, vm: StudioViewModel) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val col = state.colab

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.toggleVoiceRecording()
        else vm.setStatus("Izin mikrofon dibutuhkan untuk merekam suara contoh.", true)
    }

    val refAudioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) vm.importReferenceAudio(uri) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionCard(
            title = "Koneksi Colab & Suara AI",
            subtitle = "Hubungkan ke GPU Colab gratis untuk kloning suara & TTS AI.",
            accentColor = FlexSuaraAi
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (col.connected) StudioOk.copy(alpha = 0.12f) else StudioField,
                border = BorderStroke(1.dp, if (col.connected) StudioOk else StudioLine),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (col.connected) StudioOk else StudioBad)
                    )
                    Text(
                        text = if (col.connected) "Terhubung (${col.gpuInfo})" else "Belum terhubung ke server Colab",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (col.connected) StudioOk else StudioText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            StudioSecondaryButton("Langkah 1: Buka Google Colab", {
                uriHandler.openUri(StudioCatalogs.COLAB_NOTEBOOK_URL)
            }, icon = Icons.AutoMirrored.Filled.OpenInNew, accent = FlexSuaraAi, modifier = Modifier.fillMaxWidth())

            StudioStepTipCard(
                text = "Jalankan VoxCPM2_Server.ipynb di GPU T4, lalu salin seluruh baris URL|TOKEN dan tempel di bawah.",
                accentColor = FlexSuaraAi
            )

            StudioTextField(
                label = "Langkah 2: Tempel kode koneksi (URL|TOKEN)",
                value = col.connectionCode,
                onValueChange = { vm.updateColabCode(it) },
                placeholder = "https://xxx.trycloudflare.com|TOKEN_ANDA",
                testTag = "colab_code_input"
            )
            StudioPrimaryButton(
                text = if (state.isBusy) "Menghubungkan..." else "Hubungkan Server",
                icon = Icons.Default.Link,
                onClick = { vm.connectToColab() },
                enabled = !state.isBusy,
                containerColor = FlexSuaraAi,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                testTag = "colab_connect_btn"
            )
        }

        StudioSectionCard(
            title = "Kloning & Gaya Suara",
            subtitle = "Pilih suara kloning sendiri atau suara AI Cewek/Cowok.",
            accentColor = FlexSuaraAi
        ) {
            StudioDropdown(
                label = "Mode suara",
                selectedLabel = when (col.voiceMode) { "female" -> "Cewek AI"; "male" -> "Cowok AI"; else -> "Suaraku (kloning)" },
                options = listOf("clone" to "Suaraku (kloning)", "female" to "Cewek AI", "male" to "Cowok AI"),
                onSelect = { m -> vm.updateColabConfig { it.copy(voiceMode = m) } }
            )

            if (col.voiceMode == "clone") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioPrimaryButton(
                        text = if (col.isRecording) "Stop (${col.recordingElapsedSec}s)" else "Rekam Suara",
                        icon = if (col.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm || col.isRecording) vm.toggleVoiceRecording()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        containerColor = if (col.isRecording) StudioBad else FlexSuaraAi,
                        contentColor = Color.White,
                        testTag = "record_voice_btn"
                    )
                    StudioSecondaryButton("Unggah Audio", { refAudioPicker.launch("audio/*") }, icon = Icons.Default.UploadFile)
                    if (col.refAudioPath != null) {
                        StudioSecondaryButton("Dengar (${String.format("%.1f", col.refAudioDurationSec)}s)", { vm.playReferenceAudio() }, icon = Icons.Default.PlayArrow, accent = StudioGold)
                    }
                }
                StudioTextField(
                    label = "Teks yang diucapkan di rekaman (opsional)",
                    value = col.refTranscript,
                    onValueChange = { t -> vm.updateColabConfig { it.copy(refTranscript = t) } }
                )
            }

            StudioDropdown(
                label = "Gaya suara (opsional)",
                selectedLabel = StudioCatalogs.VOICE_STYLE_PRESETS.firstOrNull { it.first == col.stylePrompt }?.second ?: "Kustom",
                options = StudioCatalogs.VOICE_STYLE_PRESETS,
                onSelect = { p -> vm.updateColabConfig { it.copy(stylePrompt = p) } }
            )
            StudioTextField(
                label = "Atau tulis gaya sendiri (Inggris)",
                value = col.stylePrompt,
                onValueChange = { s -> vm.updateColabConfig { it.copy(stylePrompt = s) } },
                placeholder = "contoh: calm, warm, clear"
            )
            StudioDropdown(
                label = "Kualitas generasi",
                selectedLabel = when (col.steps) { 6 -> "Cepat (6 steps)"; 16 -> "Terbaik (16 steps)"; else -> "Seimbang (10 steps)" },
                options = listOf(6 to "Cepat (6 steps)", 10 to "Seimbang (10 steps)", 16 to "Terbaik (16 steps)"),
                onSelect = { s -> vm.updateColabConfig { it.copy(steps = s) } }
            )
        }
    }
}

@Composable
fun AvatarPanel(state: StudioUiState, vm: StudioViewModel) {
    val av = state.avatar
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) vm.setAvatarCustomImage(uri) }

    StudioSectionCard(
        title = "Avatar Presenter",
        subtitle = "Presenter virtual dengan gerakan mulut lip-sync saat narasi diputar.",
        accentColor = FlexAvatar
    ) {
        StudioDropdown(
            label = "Karakter presenter",
            selectedLabel = StudioCatalogs.AVATAR_CHARACTERS.firstOrNull { it.first == av.type }?.second ?: "Tanpa avatar",
            options = StudioCatalogs.AVATAR_CHARACTERS,
            onSelect = { t -> vm.updateAvatar { it.copy(type = t) } }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StudioDropdown(
                    label = "Warna kulit",
                    selectedLabel = StudioCatalogs.AVATAR_SKINS.getOrElse(av.skin) { "Cerah" },
                    options = StudioCatalogs.AVATAR_SKINS.mapIndexed { i, n -> i to n },
                    onSelect = { s -> vm.updateAvatar { it.copy(skin = s) } }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StudioDropdown(
                    label = "Warna pakaian",
                    selectedLabel = StudioCatalogs.AVATAR_CLOTHES.firstOrNull { it.first == av.clothingColor }?.second ?: "Navy",
                    options = StudioCatalogs.AVATAR_CLOTHES,
                    onSelect = { c -> vm.updateAvatar { it.copy(clothingColor = c) } }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StudioDropdown(
                    label = "Posisi",
                    selectedLabel = if (av.pos == "l") "Kiri bawah" else "Kanan bawah",
                    options = listOf("r" to "Kanan bawah", "l" to "Kiri bawah"),
                    onSelect = { p -> vm.updateAvatar { it.copy(pos = p) } }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StudioDropdown(
                    label = "Ukuran",
                    selectedLabel = when (av.size) { "s" -> "Kecil"; "l" -> "Besar"; else -> "Sedang" },
                    options = listOf("s" to "Kecil", "m" to "Sedang", "l" to "Besar"),
                    onSelect = { z -> vm.updateAvatar { it.copy(size = z) } }
                )
            }
        }

        if (av.type == "foto" || av.type == "img") {
            StudioPrimaryButton(
                text = if (av.type == "foto") "Unggah Foto Wajah" else "Pilih Gambar PNG Transparan",
                icon = Icons.Default.AddPhotoAlternate,
                onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                containerColor = FlexAvatar,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
            if (av.type == "foto") {
                StudioCheckboxRow("Saya memakai foto sendiri / sudah mendapat izin", av.photoConsent) { c ->
                    vm.updateAvatar { it.copy(photoConsent = c) }
                }
                StudioCheckboxRow("Tampilkan label \"Dibuat dengan AI\"", av.showAiLabel) { c ->
                    vm.updateAvatar { it.copy(showAiLabel = c) }
                }
                StudioLabeledSlider("Zoom foto", av.photoZoom, 0.3f..2f, { v -> vm.updateAvatar { it.copy(photoZoom = v) } })
                StudioLabeledSlider("Posisi mulut (atas-bawah)", av.mouthY, -0.9f..-0.1f, { v -> vm.updateAvatar { it.copy(mouthY = v) } })
            } else {
                StudioLabeledSlider("Posisi mulut kiri-kanan (%)", av.pngMouthX, 0f..100f, { v -> vm.updateAvatar { it.copy(pngMouthX = v) } })
                StudioLabeledSlider("Posisi mulut atas-bawah (%)", av.pngMouthY, 0f..100f, { v -> vm.updateAvatar { it.copy(pngMouthY = v) } })
                StudioLabeledSlider("Lebar mulut", av.pngMouthW, 4f..40f, { v -> vm.updateAvatar { it.copy(pngMouthW = v) } })
            }
        }
    }
}

@Composable
fun MusikPanel(state: StudioUiState, vm: StudioViewModel) {
    val musicPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) vm.setBackgroundMusic(uri) }

    StudioSectionCard(
        title = "Musik Latar (MP3 / WAV)",
        subtitle = state.music.name,
        accentColor = FlexMusik
    ) {
        if (state.music.uriString == null) {
            StudioStepTipCard("Pilih file audio MP3 atau WAV sebagai musik pengiring presentasi.", accentColor = FlexMusik)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioPrimaryButton("Pilih Musik", { musicPicker.launch("audio/*") }, icon = Icons.Default.MusicNote, containerColor = FlexMusik, contentColor = Color(0xFF03232A))
            if (state.music.uriString != null) {
                StudioSecondaryButton("Hapus Musik", { vm.clearBackgroundMusic() }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
            }
        }
        StudioLabeledSlider(
            label = "Volume musik",
            value = state.music.volumePercent.toFloat(),
            valueRange = 0f..100f,
            onValueChange = { vm.setMusicVolume(it.toInt()) },
            valueDisplay = "${state.music.volumePercent}%"
        )
        StudioCheckboxRow("Kecilkan musik otomatis saat narasi berbicara", state.music.duckDuringNarration) { c ->
            vm.setMusicDucking(c)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProyekAndSosmedModal(
    state: StudioUiState,
    vm: StudioViewModel,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val modal = state.activeModal ?: return
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = StudioPanel,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, StudioLine),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (modal == "proyek") "Pustaka Proyek Lokal" else "Ekspor Media Sosial",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioGold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup dialog", tint = StudioText)
                    }
                }

                if (modal == "proyek") {
                    StudioTextField("Nama proyek", state.projectName, { vm.updateProjectName(it) })
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioPrimaryButton("Simpan Proyek", { vm.saveProjectNow() }, icon = Icons.Default.Save, containerColor = FlexProyek, contentColor = Color.White)
                        StudioSecondaryButton("Proyek Baru", { vm.createNewProject() }, icon = Icons.Default.Add, accent = StudioGold)
                    }
                    HorizontalDivider(color = StudioLine)
                    if (state.savedProjects.isEmpty()) {
                        StudioStepTipCard("Belum ada proyek tersimpan di penyimpanan lokal.", accentColor = FlexProyek)
                    } else {
                        state.savedProjects.forEach { proj ->
                            Surface(color = StudioField, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, StudioLine), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(proj.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = StudioText)
                                        Text(
                                            "${proj.sceneCount} adegan · ${StudioDurationHelpers.formatTime(proj.totalDurationSec)} · ${proj.updatedAtText}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioMuted
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StudioSecondaryButton("Buka", { vm.loadSavedProject(proj.id) }, icon = Icons.Default.FolderOpen, accent = FlexNarasi)
                                        StudioSecondaryButton("Hapus", { vm.deleteSavedProject(proj.id) }, icon = Icons.Default.DeleteOutline, accent = StudioBad)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val plat = StudioCatalogs.SOC_PLATFORMS.getOrElse(state.selectedSocialPlatformIndex) { StudioCatalogs.SOC_PLATFORMS[0] }
                    StudioDropdown(
                        label = "Platform / format video",
                        selectedLabel = "${plat.name} · ${plat.width}×${plat.height}",
                        options = StudioCatalogs.SOC_PLATFORMS.mapIndexed { idx, p -> idx to "${p.name} · ${p.width}×${p.height}" },
                        onSelect = { idx -> vm.selectSocialPlatform(idx) }
                    )
                    StudioStepTipCard(plat.note, accentColor = FlexSosmed)
                    StudioTextField(
                        label = "Caption",
                        value = state.socialCaption,
                        onValueChange = { vm.updateSocialCopy(it, state.socialHashtags) },
                        singleLine = false,
                        minLines = 2
                    )
                    StudioTextField(
                        label = "Hashtag",
                        value = state.socialHashtags,
                        onValueChange = { vm.updateSocialCopy(state.socialCaption, it) }
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioSecondaryButton("Salin Caption + Hashtag", {
                            val combined = "${state.socialCaption}\n\n${state.socialHashtags}".trim()
                            clipboard.setText(AnnotatedString(combined))
                            vm.setStatus("Caption dan hashtag disalin.")
                        }, icon = Icons.Default.ContentCopy, accent = FlexSosmed)
                        StudioSecondaryButton("Buka Halaman Unggah", {
                            uriHandler.openUri(plat.uploadUrl)
                        }, icon = Icons.AutoMirrored.Filled.OpenInNew, accent = FlexTeks)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioPrimaryButton("Ekspor & Bagikan PPTX", { vm.exportAndSharePptx() }, icon = Icons.Default.Slideshow, containerColor = StudioGold, contentColor = StudioGoldInk)
                        StudioSecondaryButton("Bagikan Audio Adegan", { vm.shareCurrentSceneAudio() }, icon = Icons.Default.Share, accent = FlexNarasi)
                    }
                }
            }
        }
    }
}
