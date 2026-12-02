package com.example.buku

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class BukuViewModel(app: Application) : AndroidViewModel(app) {

    private val storage = BukuStorageAndPdf(app)

    private val _uiState = MutableStateFlow(BukuUiState())
    val uiState: StateFlow<BukuUiState> = _uiState.asStateFlow()

    init {
        refreshBooks()
    }

    fun refreshBooks() {
        val list = storage.loadAllBooks()
        _uiState.update {
            it.copy(
                books = list,
                readingBookId = it.readingBookId ?: list.firstOrNull()?.id
            )
        }
    }

    fun setSection(sec: BukuNavSection) {
        if (sec == BukuNavSection.BUAT_EDIT && _uiState.value.editorBook.id.isEmpty() && _uiState.value.editorBook.title.isEmpty()) {
            startNewBook()
            return
        }
        _uiState.update { it.copy(section = sec) }
    }

    fun setStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun setSearch(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun setFilterKind(kindId: String) {
        _uiState.update { it.copy(filterKindId = kindId) }
    }

    fun setCoverCategory(cat: String) {
        _uiState.update { it.copy(coverCategory = cat) }
    }

    fun setGalleryCategory(cat: String) {
        _uiState.update { it.copy(galleryCategory = cat) }
    }

    fun setDesignerTab(tab: BukuDesignerTab) {
        _uiState.update { it.copy(designerTab = tab) }
    }

    fun startNewBook(coverId: String = "A1", lineStyle: Int? = null) {
        val kind = BookKind.APP
        val fresh = BookItem(
            id = "",
            kindId = kind.id,
            coverId = coverId,
            chapters = kind.defaultChapters.map { ChapterEntry(it, "") },
            coverConfig = CoverConfig(lineStyle = lineStyle)
        )
        _uiState.update {
            it.copy(
                editorBook = fresh,
                coverCategory = coverId.take(1).ifBlank { "A" },
                designerTab = if (lineStyle != null) BukuDesignerTab.GARIS else BukuDesignerTab.TEMA,
                section = BukuNavSection.BUAT_EDIT
            )
        }
    }

    fun openEdit(bookId: String) {
        val found = _uiState.value.books.firstOrNull { it.id == bookId } ?: return
        _uiState.update {
            it.copy(
                editorBook = found,
                coverCategory = found.coverId.take(1).ifBlank { "A" },
                section = BukuNavSection.BUAT_EDIT
            )
        }
    }

    fun openRead(bookId: String) {
        _uiState.update {
            it.copy(
                readingBookId = bookId,
                section = BukuNavSection.BACA
            )
        }
    }

    fun updateEditor(transform: (BookItem) -> BookItem) {
        _uiState.update { it.copy(editorBook = transform(it.editorBook)) }
    }

    fun setEditorKind(newKindId: String) {
        val oldKind = BookKind.fromId(_uiState.value.editorBook.kindId)
        val newKind = BookKind.fromId(newKindId)
        updateEditor { b ->
            val updatedChapters = (0 until 6).map { i ->
                val cur = b.chapters.getOrNull(i) ?: ChapterEntry()
                val replacedTitle = if (cur.title.isBlank() || cur.title == oldKind.defaultChapters.getOrNull(i)) {
                    newKind.defaultChapters[i]
                } else cur.title
                cur.copy(title = replacedTitle)
            }
            b.copy(kindId = newKind.id, chapters = updatedChapters)
        }
    }

    fun updateChapter(index: Int, title: String? = null, body: String? = null) {
        updateEditor { b ->
            val list = b.chapters.toMutableList()
            while (list.size < 6) list.add(ChapterEntry("Bab ${list.size + 1}", ""))
            val cur = list[index]
            list[index] = cur.copy(
                title = title ?: cur.title,
                body = body ?: cur.body
            )
            b.copy(chapters = list)
        }
    }

    fun updateCoverConfig(transform: (CoverConfig) -> CoverConfig) {
        updateEditor { it.copy(coverConfig = transform(it.coverConfig)) }
    }

    fun resetLineConfig() {
        updateCoverConfig {
            it.copy(
                lineStyle = null,
                lineColorHex = "",
                lineWidth = 3f,
                lineOpacity = 1f,
                lineDashMode = 0,
                flipX = false,
                flipY = false
            )
        }
    }

    fun resetColorConfig() {
        updateCoverConfig {
            it.copy(customBgHex = "", customAccentHex = "", customTextHex = "")
        }
    }

    fun applyQuickPalette(paletteIndex: Int) {
        val pal = BukuCatalogs.PAL.getOrElse(paletteIndex) { return }
        updateCoverConfig {
            it.copy(
                customBgHex = colorToHex(pal.bg),
                customAccentHex = colorToHex(pal.accent),
                customTextHex = colorToHex(pal.text)
            )
        }
    }

    // ---- Lampiran & Watermark ----

    fun addLampiranPage() {
        updateEditor { b ->
            if (b.lampiran.size >= 20) {
                setStatus("Maksimal 20 halaman lampiran.")
                return@updateEditor b
            }
            val nextIdx = b.lampiran.size
            val pg = LampiranPage(
                title = "Lampiran ${nextIdx + 1}",
                themeIndex = nextIdx % BukuCatalogs.LAMPIRAN_THEMES.size
            )
            b.copy(lampiran = b.lampiran + pg)
        }
    }

    fun deleteLampiranPage(pageId: String) {
        updateEditor { b -> b.copy(lampiran = b.lampiran.filterNot { it.id == pageId }) }
    }

    fun moveLampiranPage(index: Int, delta: Int) {
        updateEditor { b ->
            val target = index + delta
            if (index !in b.lampiran.indices || target !in b.lampiran.indices) return@updateEditor b
            val list = b.lampiran.toMutableList()
            val item = list.removeAt(index)
            list.add(target, item)
            b.copy(lampiran = list)
        }
    }

    fun addPhotosToLampiran(pageId: String, uris: List<Uri>) {
        if (uris.isEmpty()) return
        updateEditor { b ->
            val updated = b.lampiran.map { pg ->
                if (pg.id != pageId) pg
                else {
                    val remain = (6 - pg.photos.size).coerceAtLeast(0)
                    val newPhotos = uris.take(remain).mapNotNull { uri ->
                        val localPath = storage.copyImageToStorage(uri, "lam") ?: uri.toString()
                        LampiranPhoto(uriString = localPath)
                    }
                    pg.copy(photos = pg.photos + newPhotos)
                }
            }
            b.copy(lampiran = updated)
        }
    }

    fun updateLampiranPhotoCaption(pageId: String, photoId: String, caption: String) {
        updateEditor { b ->
            b.copy(lampiran = b.lampiran.map { pg ->
                if (pg.id != pageId) pg
                else pg.copy(photos = pg.photos.map { ph -> if (ph.id == photoId) ph.copy(caption = caption) else ph })
            })
        }
    }

    fun moveLampiranPhoto(pageId: String, photoIndex: Int, delta: Int) {
        updateEditor { b ->
            b.copy(lampiran = b.lampiran.map { pg ->
                if (pg.id != pageId) pg
                else {
                    val target = photoIndex + delta
                    if (photoIndex !in pg.photos.indices || target !in pg.photos.indices) pg
                    else {
                        val list = pg.photos.toMutableList()
                        val item = list.removeAt(photoIndex)
                        list.add(target, item)
                        pg.copy(photos = list)
                    }
                }
            })
        }
    }

    fun removeLampiranPhoto(pageId: String, photoId: String) {
        updateEditor { b ->
            b.copy(lampiran = b.lampiran.map { pg ->
                if (pg.id != pageId) pg else pg.copy(photos = pg.photos.filterNot { it.id == photoId })
            })
        }
    }

    fun setWatermarkLogo(uri: Uri) {
        val local = storage.copyImageToStorage(uri, "wm") ?: uri.toString()
        updateEditor { it.copy(watermark = it.watermark.copy(mode = "logo", logoUri = local)) }
    }

    // ---- Save / Duplicate / Delete / PDF ----

    fun saveEditorBook() {
        val draft = _uiState.value.editorBook
        if (draft.title.isBlank()) {
            setStatus("⚠️ Judul buku wajib diisi.")
            return
        }
        val now = storage.nowFormatted()
        val id = draft.id.ifBlank { "BK" + System.currentTimeMillis().toString(36).uppercase() }
        val saved = draft.copy(
            id = id,
            createdAt = draft.createdAt.ifBlank { now },
            updatedAt = now
        )
        val current = _uiState.value.books.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == id }
        if (existingIdx >= 0) current[existingIdx] = saved else current.add(0, saved)
        val sorted = current.sortedByDescending { it.updatedAt }
        storage.saveAllBooks(sorted)
        _uiState.update {
            it.copy(
                books = sorted,
                editorBook = saved,
                readingBookId = id,
                section = BukuNavSection.BACA,
                statusMessage = "✅ Buku \"${saved.title}\" tersimpan."
            )
        }
    }

    fun duplicateBook(bookId: String) {
        val src = _uiState.value.books.firstOrNull { it.id == bookId } ?: return
        val now = storage.nowFormatted()
        val copy = src.copy(
            id = "BK" + System.currentTimeMillis().toString(36).uppercase() + UUID.randomUUID().toString().take(2),
            title = "${src.title} (Salinan)",
            createdAt = now,
            updatedAt = now
        )
        val list = listOf(copy) + _uiState.value.books
        storage.saveAllBooks(list)
        _uiState.update { it.copy(books = list, statusMessage = "✅ Buku diduplikat.") }
    }

    fun deleteBook(bookId: String) {
        val list = _uiState.value.books.filterNot { it.id == bookId }
        storage.saveAllBooks(list)
        _uiState.update {
            it.copy(
                books = list,
                readingBookId = if (it.readingBookId == bookId) list.firstOrNull()?.id else it.readingBookId,
                statusMessage = "🗑️ Buku dihapus."
            )
        }
    }

    fun setPdfPaperSize(size: PdfPaperSize) {
        _uiState.update { it.copy(paperSize = size) }
    }

    fun setPdfLandscape(landscape: Boolean) {
        _uiState.update { it.copy(isLandscapePdf = landscape) }
    }

    fun setPdfLayoutMode(mode: PdfLayoutMode) {
        _uiState.update { it.copy(pdfLayoutMode = mode) }
    }

    fun exportCurrentReadingBookPdf() {
        val st = _uiState.value
        val book = st.books.firstOrNull { it.id == st.readingBookId } ?: st.editorBook
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusMessage = "Membuat file PDF...") }
            try {
                val pdfFile = withContext(Dispatchers.IO) {
                    storage.exportBookToPdf(book, st.paperSize, st.isLandscapePdf, st.pdfLayoutMode)
                }
                storage.sharePdf(pdfFile)
                _uiState.update { it.copy(isBusy = false, statusMessage = "PDF siap: ${pdfFile.name}") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, statusMessage = "Gagal ekspor PDF: ${e.message}") }
            }
        }
    }

    private fun colorToHex(color: androidx.compose.ui.graphics.Color): String {
        val r = (color.red * 255).toInt().coerceIn(0, 255)
        val g = (color.green * 255).toInt().coerceIn(0, 255)
        val b = (color.blue * 255).toInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", r, g, b)
    }
}
