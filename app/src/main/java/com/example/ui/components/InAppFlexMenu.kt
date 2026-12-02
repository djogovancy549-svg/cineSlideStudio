package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioDurationHelpers

/**
 * Compact 1-row Top Header — replaces multi-row chip clutter with a sleek brand + overflow menu + quick Ekspor.
 */
@Composable
fun StudioTopHeader(
    state: StudioUiState,
    onSelectTheme: (Int) -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenModal: (String) -> Unit,
    onOpenColabMenu: () -> Unit,
    onSaveProject: () -> Unit,
    onExportPptx: () -> Unit,
    onOpenBukuProfil: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    var themePickerOpen by remember { mutableStateOf(false) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    val curTheme = StudioCatalogs.THEMES.getOrElse(state.themeIndex) { StudioCatalogs.THEMES[0] }

    Surface(
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                        .clip(RoundedCornerShape(9.dp))
                        .background(Brush.linearGradient(listOf(StudioGold, FlexAvatar))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = StudioGoldInk,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Studio Suara AI",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.projectName} · ${state.scenes.size} adegan · ${state.orientation.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Colab GPU status dot pill
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (state.colab.connected) StudioOk.copy(alpha = 0.16f) else StudioField,
                    border = BorderStroke(1.dp, if (state.colab.connected) StudioOk else StudioLine),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenColabMenu)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (state.colab.connected) StudioOk else StudioBad)
                        )
                        Text(
                            text = if (state.colab.connected) "GPU" else "Colab",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.colab.connected) StudioOk else StudioMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Compact Tema icon button
                IconButton(
                    onClick = { themePickerOpen = true },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("theme_selector_chip")
                ) {
                    Icon(Icons.Default.Palette, contentDescription = "Tema (${curTheme.name})", tint = StudioGold, modifier = Modifier.size(20.dp))
                }

                // Primary Ekspor button
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudioGold,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenModal("sosmed") }
                        .testTag("export_video_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.MovieCreation, contentDescription = null, tint = StudioGoldInk, modifier = Modifier.size(16.dp))
                        Text("Ekspor", style = MaterialTheme.typography.labelMedium, color = StudioGoldInk, fontWeight = FontWeight.Bold)
                    }
                }

                // Overflow menu for secondary header tools (16:9/9:16, Simpan, PPTX, Buku Profil)
                Box {
                    IconButton(
                        onClick = { moreMenuOpen = true },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opsi lainnya", tint = StudioText)
                    }
                    DropdownMenu(
                        expanded = moreMenuOpen,
                        onDismissRequest = { moreMenuOpen = false },
                        modifier = Modifier.background(StudioPanel)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Format: ${state.orientation.label}", color = StudioText) },
                            leadingIcon = { Icon(Icons.Default.AspectRatio, contentDescription = null, tint = FlexSosmed) },
                            onClick = { onToggleOrientation(); moreMenuOpen = false },
                            modifier = Modifier.testTag("orientation_chip")
                        )
                        DropdownMenuItem(
                            text = { Text("Tema: ${curTheme.name}", color = StudioText) },
                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, tint = StudioGold) },
                            onClick = { themePickerOpen = true; moreMenuOpen = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Simpan Proyek", color = StudioText) },
                            leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, tint = FlexProyek) },
                            onClick = { onSaveProject(); moreMenuOpen = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Ekspor PPTX", color = StudioText) },
                            leadingIcon = { Icon(Icons.Default.Slideshow, contentDescription = null, tint = FlexAvatar) },
                            onClick = { onExportPptx(); moreMenuOpen = false },
                            modifier = Modifier.testTag("export_pptx_chip")
                        )
                        DropdownMenuItem(
                            text = { Text("Buku Profil Studio", color = StudioText) },
                            leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = FlexBuku) },
                            onClick = { onOpenBukuProfil(); moreMenuOpen = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Buku Profil (Web)", color = StudioMuted) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = StudioMuted) },
                            onClick = { uriHandler.openUri(StudioCatalogs.BUKU_PROFIL_URL); moreMenuOpen = false }
                        )
                    }
                }
            }
        }
    }

    if (themePickerOpen) {
        val themeOptions = StudioCatalogs.THEMES.mapIndexed { idx, th ->
            val group = if (idx < 10) "Warna" else "Latar"
            idx to "${idx + 1}. ${th.name} ($group)"
        }
        val selectedLabel = themeOptions.getOrNull(state.themeIndex)?.second ?: ""
        SearchableOptionDialog(
            title = "Tema Slide (50 Pilihan)",
            selectedLabel = selectedLabel,
            options = themeOptions,
            onSelect = { idx ->
                onSelectTheme(idx)
                themePickerOpen = false
            },
            onDismiss = { themePickerOpen = false }
        )
    }
}

/**
 * Unified compact Studio Stage Card: Scene stepper + optional Preview Canvas + Playback Transport + Progress.
 */
@Composable
fun UnifiedStudioStage(
    state: StudioUiState,
    showCanvas: Boolean,
    onToggleCanvas: (() -> Unit)? = null,
    onSelectScene: (Int) -> Unit,
    onOpenScenesTab: () -> Unit,
    onQuickAddSlide: () -> Unit,
    onPlayScene: () -> Unit,
    onPlayAll: () -> Unit,
    onStop: () -> Unit,
    onFullscreen: () -> Unit,
    onSelectSubtitleMode: (SubtitleGlobalMode) -> Unit,
    onToggleEmbedPptx: (Boolean) -> Unit,
    onToggleTimerOverlay: (Boolean) -> Unit
) {
    val curIdx = state.currentSceneIndex
    val curScene = state.scenes.getOrElse(curIdx) { SceneItem() }
    val curTitle = curScene.title.ifBlank { curScene.layout.uppercase() }
    val sceneDur = StudioDurationHelpers.sceneDurationSec(curScene)
    val totalDur = state.playbackTotalDurationSec.coerceAtLeast(1f)
    val progress = if (state.isPlaying) (state.playbackTotalElapsedSec / totalDur).coerceIn(0f, 1f) else 0f
    var optionsExpanded by remember { mutableStateOf(false) }

    Surface(
        color = StudioPanel,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, StudioLine),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar inside Stage: < 1/3 · Judul > | + | Perkecil
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { onSelectScene(curIdx - 1) },
                        enabled = curIdx > 0,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Adegan sebelumnya",
                            tint = if (curIdx > 0) StudioText else StudioMuted.copy(alpha = 0.35f)
                        )
                    }
                    Text(
                        text = "${curIdx + 1}/${state.scenes.size} · $curTitle",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenScenesTab)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    IconButton(
                        onClick = { onSelectScene(curIdx + 1) },
                        enabled = curIdx < state.scenes.lastIndex,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Adegan berikutnya",
                            tint = if (curIdx < state.scenes.lastIndex) StudioText else StudioMuted.copy(alpha = 0.35f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onQuickAddSlide, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah slide", tint = FlexAdegan, modifier = Modifier.size(20.dp))
                    }
                    if (onToggleCanvas != null) {
                        IconButton(onClick = onToggleCanvas, modifier = Modifier.size(38.dp)) {
                            Icon(
                                if (showCanvas) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showCanvas) "Sembunyikan pratinjau" else "Tampilkan pratinjau",
                                tint = StudioGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showCanvas) {
                StudioCanvasPreview(
                    state = state,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Compact Playback Transport Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudioPrimaryButton(
                    text = "Putar",
                    icon = Icons.Default.PlayArrow,
                    onClick = onPlayScene,
                    containerColor = FlexNarasi,
                    contentColor = Color(0xFF042417),
                    modifier = Modifier.weight(1f),
                    testTag = "play_scene_button"
                )
                StudioPrimaryButton(
                    text = "Semua",
                    icon = Icons.Default.PlaylistPlay,
                    onClick = onPlayAll,
                    containerColor = StudioGold,
                    contentColor = StudioGoldInk,
                    modifier = Modifier.weight(1f),
                    testTag = "play_all_button"
                )
                FilledTonalIconButton(
                    onClick = onStop,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (state.isPlaying) StudioBad else StudioField,
                        contentColor = if (state.isPlaying) Color.White else StudioBad
                    ),
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("stop_button")
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Henti", modifier = Modifier.size(20.dp))
                }
                FilledTonalIconButton(
                    onClick = onFullscreen,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = StudioField,
                        contentColor = FlexSosmed
                    ),
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("fullscreen_button")
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Layar penuh", modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { optionsExpanded = !optionsExpanded },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = "Opsi pemutaran",
                        tint = if (optionsExpanded) StudioGold else StudioMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Slim Timer + Progress + Brief Status Line
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${StudioDurationHelpers.formatTime(state.playbackTotalElapsedSec)} / ${StudioDurationHelpers.formatTime(state.playbackTotalDurationSec)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioText
                    )
                    Text(
                        text = state.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isStatusError) StudioBad else if (state.isPlaying) StudioGold else StudioMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
                if (state.isBusy) {
                    LinearProgressIndicator(
                        color = FlexSuaraAi,
                        trackColor = StudioField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = StudioGold,
                        trackColor = StudioField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }

            AnimatedVisibility(visible = optionsExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = StudioLine)
                    Text(
                        "Durasi adegan ini: ${StudioDurationHelpers.formatTime(sceneDur)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMuted
                    )
                    StudioDropdown(
                        label = "Tampilan subtitle global",
                        selectedLabel = state.subtitleGlobalMode.label,
                        options = SubtitleGlobalMode.entries.map { it to it.label },
                        onSelect = onSelectSubtitleMode,
                        testTag = "subtitle_global_dropdown"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            StudioCheckboxRow("Audio PPTX", state.embedAudioInPptx, onToggleEmbedPptx)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StudioCheckboxRow("Timer layar", state.showTimerOnCanvas, onToggleTimerOverlay)
                        }
                    }
                }
            }
        }
    }
}

private data class FlexMenuItemVisual(
    val tab: FlexMenuTab,
    val icon: ImageVector,
    val color: Color,
    val badge: String? = null
)

/**
 * Single clean In-App Dropdown Menu selector containing all 11 studio menus with icons and distinct colors.
 */
@Composable
fun InAppFlexBoxMenu(
    state: StudioUiState,
    onSelectTab: (FlexMenuTab) -> Unit,
    onOpenModal: (String) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val curScene = state.scenes.getOrElse(state.currentSceneIndex) { SceneItem() }
    val items = listOf(
        FlexMenuItemVisual(FlexMenuTab.ADEGAN, Icons.Default.ViewCarousel, FlexAdegan, "${state.scenes.size}"),
        FlexMenuItemVisual(FlexMenuTab.TAMPILAN, Icons.Default.DashboardCustomize, FlexTampilan),
        FlexMenuItemVisual(FlexMenuTab.TEKS, Icons.Default.Title, FlexTeks),
        FlexMenuItemVisual(FlexMenuTab.MEDIA, Icons.Default.PermMedia, FlexMedia),
        FlexMenuItemVisual(FlexMenuTab.NARASI, Icons.Default.RecordVoiceOver, FlexNarasi),
        FlexMenuItemVisual(FlexMenuTab.EFEK, Icons.Default.AutoAwesome, FlexEfek, if (curScene.ni.isNotEmpty() || curScene.ik.on) "On" else null),
        FlexMenuItemVisual(FlexMenuTab.SUARA_AI, Icons.Default.Hub, FlexSuaraAi, if (state.colab.connected) "GPU" else "Off"),
        FlexMenuItemVisual(FlexMenuTab.AVATAR, Icons.Default.FaceRetouchingNatural, FlexAvatar),
        FlexMenuItemVisual(FlexMenuTab.MUSIK, Icons.Default.MusicNote, FlexMusik),
        FlexMenuItemVisual(FlexMenuTab.PROYEK, Icons.Default.FolderCopy, FlexProyek, "${state.savedProjects.size}"),
        FlexMenuItemVisual(FlexMenuTab.SOSMED, Icons.Default.Share, FlexSosmed),
        FlexMenuItemVisual(FlexMenuTab.BUKU_PROFIL, Icons.Default.MenuBook, FlexBuku, "PDF")
    )
    val activeItem = items.firstOrNull { it.tab == state.activeMenuTab } ?: items[0]

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioPanel,
            border = BorderStroke(1.5.dp, activeItem.color.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { menuExpanded = true }
                .testTag("studio_menu_dropdown")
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(activeItem.color.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = activeItem.icon,
                            contentDescription = activeItem.tab.label,
                            tint = activeItem.color,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Menu: ${activeItem.tab.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (activeItem.badge != null) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = activeItem.color.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = activeItem.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = activeItem.color,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Pilih Menu",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMuted
                    )
                    Icon(
                        imageVector = if (menuExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Buka daftar menu",
                        tint = activeItem.color
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier
                .background(StudioPanel)
                .widthIn(min = 240.dp)
                .heightIn(max = 480.dp)
        ) {
            items.forEach { item ->
                val isSelected = state.activeMenuTab == item.tab
                DropdownMenuItem(
                    modifier = Modifier
                        .background(if (isSelected) item.color.copy(alpha = 0.14f) else Color.Transparent)
                        .testTag("flex_menu_${item.tab.name.lowercase()}"),
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(item.color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.color,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    },
                    text = {
                        Text(
                            text = item.tab.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) item.color else StudioText,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (item.tab == FlexMenuTab.SUARA_AI) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (state.colab.connected) StudioOk else StudioBad)
                                )
                            } else if (item.badge != null) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioMuted
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Aktif",
                                    tint = item.color,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        menuExpanded = false
                        if (item.tab == FlexMenuTab.PROYEK) {
                            onSelectTab(item.tab)
                            onOpenModal("proyek")
                        } else if (item.tab == FlexMenuTab.SOSMED) {
                            onSelectTab(item.tab)
                            onOpenModal("sosmed")
                        } else {
                            onSelectTab(item.tab)
                        }
                    }
                )
            }
        }
    }
}
