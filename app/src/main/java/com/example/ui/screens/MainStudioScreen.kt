package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.buku.BukuProfilScreen
import com.example.buku.BukuViewModel
import com.example.data.FlexMenuTab
import com.example.data.StudioUiState
import com.example.ui.components.*
import com.example.ui.panels.*
import com.example.ui.theme.*
import com.example.viewmodel.StudioViewModel

@Composable
fun MainStudioScreen(
    vm: StudioViewModel = viewModel(),
    bukuVm: BukuViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showInlinePreview by remember { mutableStateOf(true) }
    val isBukuMode = state.activeMenuTab == FlexMenuTab.BUKU_PROFIL

    Scaffold(
        containerColor = StudioBg,
        contentWindowInsets = WindowInsets.safeDrawing
        // Strictly NO bottomBar — full 11-item Flex Box menu lives inside the app
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 840.dp

            if (isWide) {
                Column(modifier = Modifier.fillMaxSize()) {
                    StudioTopHeader(
                        state = state,
                        onSelectTheme = vm::setTheme,
                        onToggleOrientation = vm::toggleOrientation,
                        onOpenModal = vm::setActiveModal,
                        onOpenColabMenu = { vm.selectMenuTab(FlexMenuTab.SUARA_AI) },
                        onSaveProject = vm::saveProjectNow,
                        onExportPptx = vm::exportAndSharePptx,
                        onOpenBukuProfil = { vm.selectMenuTab(FlexMenuTab.BUKU_PROFIL) }
                    )
                    if (isBukuMode) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 840.dp)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InAppFlexBoxMenu(
                                    state = state,
                                    onSelectTab = vm::selectMenuTab,
                                    onOpenModal = vm::setActiveModal
                                )
                                ActiveStudioPanelContent(state = state, vm = vm, bukuVm = bukuVm)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UnifiedStudioStage(
                                    state = state,
                                    showCanvas = true,
                                    onToggleCanvas = null,
                                    onSelectScene = vm::selectScene,
                                    onOpenScenesTab = { vm.selectMenuTab(FlexMenuTab.ADEGAN) },
                                    onQuickAddSlide = { vm.addSlide("poin") },
                                    onPlayScene = vm::playCurrentScene,
                                    onPlayAll = vm::playAllScenes,
                                    onStop = vm::stopPlayback,
                                    onFullscreen = { vm.setFullscreenPreview(true) },
                                    onSelectSubtitleMode = vm::setSubtitleGlobalMode,
                                    onToggleEmbedPptx = vm::setEmbedAudioInPptx,
                                    onToggleTimerOverlay = vm::setShowTimerOnCanvas
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InAppFlexBoxMenu(
                                    state = state,
                                    onSelectTab = vm::selectMenuTab,
                                    onOpenModal = vm::setActiveModal
                                )
                                ActiveStudioPanelContent(state = state, vm = vm, bukuVm = bukuVm)
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StudioTopHeader(
                        state = state,
                        onSelectTheme = vm::setTheme,
                        onToggleOrientation = vm::toggleOrientation,
                        onOpenModal = vm::setActiveModal,
                        onOpenColabMenu = { vm.selectMenuTab(FlexMenuTab.SUARA_AI) },
                        onSaveProject = vm::saveProjectNow,
                        onExportPptx = vm::exportAndSharePptx,
                        onOpenBukuProfil = { vm.selectMenuTab(FlexMenuTab.BUKU_PROFIL) }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isBukuMode) {
                            UnifiedStudioStage(
                                state = state,
                                showCanvas = showInlinePreview,
                                onToggleCanvas = { showInlinePreview = !showInlinePreview },
                                onSelectScene = vm::selectScene,
                                onOpenScenesTab = { vm.selectMenuTab(FlexMenuTab.ADEGAN) },
                                onQuickAddSlide = { vm.addSlide("poin") },
                                onPlayScene = vm::playCurrentScene,
                                onPlayAll = vm::playAllScenes,
                                onStop = vm::stopPlayback,
                                onFullscreen = { vm.setFullscreenPreview(true) },
                                onSelectSubtitleMode = vm::setSubtitleGlobalMode,
                                onToggleEmbedPptx = vm::setEmbedAudioInPptx,
                                onToggleTimerOverlay = vm::setShowTimerOnCanvas
                            )
                        }

                        InAppFlexBoxMenu(
                            state = state,
                            onSelectTab = vm::selectMenuTab,
                            onOpenModal = vm::setActiveModal
                        )

                        ActiveStudioPanelContent(state = state, vm = vm, bukuVm = bukuVm)

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    if (state.fullscreenPreview) {
        FullscreenCanvasDialog(
            state = state,
            onDismiss = { vm.setFullscreenPreview(false) }
        )
    }

    if (state.activeModal != null) {
        ProyekAndSosmedModal(
            state = state,
            vm = vm,
            onDismiss = { vm.setActiveModal(null) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveStudioPanelContent(
    state: StudioUiState,
    vm: StudioViewModel,
    bukuVm: BukuViewModel
) {
    when (state.activeMenuTab) {
        FlexMenuTab.ADEGAN -> AdeganPanel(state, vm)
        FlexMenuTab.TAMPILAN -> TampilanPanel(state, vm)
        FlexMenuTab.TEKS -> TeksPanel(state, vm)
        FlexMenuTab.MEDIA -> MediaPanel(state, vm)
        FlexMenuTab.NARASI -> NarasiPanel(state, vm)
        FlexMenuTab.EFEK -> EfekPanel(state, vm)
        FlexMenuTab.SUARA_AI -> SuaraAiPanel(state, vm)
        FlexMenuTab.AVATAR -> AvatarPanel(state, vm)
        FlexMenuTab.MUSIK -> MusikPanel(state, vm)
        FlexMenuTab.PROYEK -> {
            StudioSectionCard(
                title = "Proyek Lokal (${state.savedProjects.size})",
                accentColor = FlexProyek
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioPrimaryButton(
                        text = "Buka Daftar Proyek",
                        icon = Icons.Default.FolderOpen,
                        onClick = { vm.setActiveModal("proyek") },
                        containerColor = FlexProyek,
                        contentColor = Color.White,
                        testTag = "open_proyek_modal_btn"
                    )
                    StudioSecondaryButton(
                        text = "Simpan",
                        icon = Icons.Default.Save,
                        onClick = { vm.saveProjectNow() },
                        accent = StudioGold
                    )
                }
            }
        }
        FlexMenuTab.SOSMED -> {
            StudioSectionCard(
                title = "Ekspor & Media Sosial",
                accentColor = FlexSosmed
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioPrimaryButton(
                        text = "Buka Ekspor Sosmed",
                        icon = Icons.Default.Share,
                        onClick = { vm.setActiveModal("sosmed") },
                        containerColor = FlexSosmed,
                        contentColor = Color(0xFF042029),
                        testTag = "open_sosmed_modal_btn"
                    )
                    StudioSecondaryButton(
                        text = "Ekspor PPTX",
                        icon = Icons.Default.Slideshow,
                        onClick = { vm.exportAndSharePptx() },
                        accent = StudioGold
                    )
                    StudioSecondaryButton(
                        text = "Bagikan Audio",
                        icon = Icons.Default.Share,
                        onClick = { vm.shareCurrentSceneAudio() },
                        accent = FlexNarasi
                    )
                }
            }
        }
        FlexMenuTab.BUKU_PROFIL -> {
            BukuProfilScreen(
                vm = bukuVm,
                onImportBookToVideo = { book -> vm.importBookToScenes(book) }
            )
        }
    }
}
