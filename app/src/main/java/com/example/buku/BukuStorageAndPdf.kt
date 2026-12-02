package com.example.buku

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.min

class BukuStorageAndPdf(private val context: Context) {

    private val baseDir: File by lazy {
        File(context.filesDir, "buku_profil").apply { mkdirs() }
    }
    private val photosDir: File by lazy {
        File(baseDir, "photos").apply { mkdirs() }
    }
    private val booksFile: File by lazy {
        File(baseDir, "books.json")
    }
    private val exportDir: File by lazy {
        File(context.cacheDir, "exports").apply { mkdirs() }
    }

    fun copyImageToStorage(uri: Uri, prefix: String = "img"): String? {
        return runCatching {
            val out = File(photosDir, "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(out).use { output -> input.copyTo(output) }
            }
            out.absolutePath
        }.getOrNull()
    }

    fun loadAllBooks(): List<BookItem> {
        if (!booksFile.exists()) {
            val sample = createStarterBook()
            saveAllBooks(listOf(sample))
            return listOf(sample)
        }
        return runCatching {
            val arr = JSONArray(booksFile.readText())
            (0 until arr.length()).map { parseBookJson(arr.getJSONObject(it)) }
                .sortedByDescending { it.updatedAt }
        }.getOrElse { emptyList() }
    }

    fun saveAllBooks(books: List<BookItem>) {
        val arr = JSONArray()
        books.forEach { arr.put(serializeBookJson(it)) }
        booksFile.writeText(arr.toString())
    }

    fun nowFormatted(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    private fun createStarterBook(): BookItem {
        val now = nowFormatted()
        return BookItem(
            id = "BK" + System.currentTimeMillis().toString(36).uppercase(),
            kindId = BookKind.APP.id,
            title = "Studio Suara AI",
            subtitle = "Presentasi Pintar & Kloning Suara",
            author = "Tim Kreatif",
            organization = "CineSlideStudio",
            coverId = "M1",
            chapters = BookKind.APP.defaultChapters.mapIndexed { idx, ch ->
                ChapterEntry(
                    title = ch,
                    body = when (idx) {
                        0 -> "Studio Suara AI adalah aplikasi terpadu untuk membuat presentasi video bernarasi AI serta buku profil profesional langsung dari ponsel."
                        1 -> "• 17 tata letak slide & 50 animasi pembuka.\n• Kloning suara & TTS AI lewat Google Colab.\n• Buku Profil Studio dengan 100 tema cover & ekspor PDF."
                        else -> ""
                    }
                )
            },
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Generates a real multi-page PDF matching the web read() print layout:
     * Cover page -> Daftar Isi -> Chapters + Contacts -> Lampiran Photo pages.
     */
    fun exportBookToPdf(
        book: BookItem,
        paperSize: PdfPaperSize,
        landscape: Boolean,
        layoutMode: PdfLayoutMode
    ): File {
        val wMm = if (landscape) paperSize.heightMm else paperSize.widthMm
        val hMm = if (landscape) paperSize.widthMm else paperSize.heightMm
        // 72 pt/inch -> 1 mm = 2.83465 pt
        val pageW = (wMm * 2.83465f).toInt().coerceAtLeast(300)
        val pageH = (hMm * 2.83465f).toInt().coerceAtLeast(400)
        val marginX = (18f * 2.83465f)
        val marginY = (16f * 2.83465f)
        val contentW = (pageW - 2 * marginX).toInt().coerceAtLeast(100)

        val kind = BookKind.fromId(book.kindId)
        val pdf = PdfDocument()
        var pageNum = 1

        // 1) Cover Page
        val covInfo = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum++).create()
        val covPage = pdf.startPage(covInfo)
        drawPdfCover(covPage.canvas, pageW.toFloat(), pageH.toFloat(), book, kind)
        pdf.finishPage(covPage)

        // 2) Daftar Isi (TOC) Page
        val tocItems = mutableListOf<String>()
        val nonEmptyChapters = book.chapters.filter { it.title.isNotBlank() || it.body.isNotBlank() }
        nonEmptyChapters.forEachIndexed { idx, ch -> tocItems.add(ch.title.ifBlank { "Bab ${idx + 1}" }) }
        val contacts = listOf(
            "Alamat" to book.address,
            "Telepon / WA" to book.phone,
            "Email" to book.email,
            "Website" to book.website
        ).filter { it.second.isNotBlank() }
        if (contacts.isNotEmpty()) tocItems.add("Kontak")
        val activeLampiran = book.lampiran.filter { it.photos.isNotEmpty() }
        activeLampiran.forEachIndexed { i, lp -> tocItems.add("Lampiran: ${lp.title.ifBlank { "Lampiran ${i + 1}" }}") }

        run {
            val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum++).create()
            val p = pdf.startPage(info)
            val c = p.canvas
            c.drawColor(android.graphics.Color.WHITE)
            val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#0F172A")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val linePaint = Paint().apply {
                color = kind.accentColor.toArgbInt()
                strokeWidth = 2.5f
            }
            var y = marginY + 20f
            c.drawText("${kind.emoji} Daftar Isi", marginX, y, hPaint)
            y += 10f
            c.drawLine(marginX, y, pageW - marginX, y, linePaint)
            y += 26f

            val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#1E293B")
                textSize = 13f
            }
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = kind.accentColor.toArgbInt() }
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 10f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val dotPaint = Paint().apply {
                color = android.graphics.Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }
            tocItems.forEachIndexed { idx, label ->
                if (y < pageH - marginY - 24f) {
                    c.drawCircle(marginX + 10f, y - 4f, 10f, badgePaint)
                    c.drawText("${idx + 1}", marginX + 10f, y, badgeTextPaint)
                    c.drawText(label, marginX + 30f, y, itemPaint)
                    c.drawLine(marginX, y + 10f, pageW - marginX, y + 10f, dotPaint)
                    y += 28f
                }
            }
            pdf.finishPage(p)
        }

        // 3) Chapters & Contacts
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#0F172A")
            textSize = 11.5f
        }
        val chTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#0F172A")
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val accentPaint = Paint().apply {
            color = kind.accentColor.toArgbInt()
            strokeWidth = 2.5f
        }

        var currentPage: PdfDocument.Page? = null
        var curY = marginY

        fun startFreshTextPage() {
            currentPage?.let { pdf.finishPage(it) }
            val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum++).create()
            currentPage = pdf.startPage(info)
            currentPage!!.canvas.drawColor(android.graphics.Color.WHITE)
            curY = marginY + 18f
        }

        startFreshTextPage()

        val allSections = nonEmptyChapters.map { "${kind.emoji} ${it.title}" to it.body.trim() }.toMutableList()
        if (contacts.isNotEmpty()) {
            allSections.add("📇 Kontak" to contacts.joinToString("\n") { "${it.first}: ${it.second}" })
        }

        allSections.forEachIndexed { idx, (secTitle, secBody) ->
            if (layoutMode == PdfLayoutMode.PER_CHAPTER && idx > 0) {
                startFreshTextPage()
            } else if (curY + 80f > pageH - marginY) {
                startFreshTextPage()
            }

            val canvas = currentPage!!.canvas
            canvas.drawText(secTitle, marginX, curY, chTitlePaint)
            curY += 8f
            canvas.drawLine(marginX, curY, pageW - marginX, curY, accentPaint)
            curY += 16f

            if (secBody.isNotBlank()) {
                val layout = StaticLayout.Builder.obtain(secBody, 0, secBody.length, bodyPaint, contentW)
                    .setLineSpacing(4f, 1.25f)
                    .build()

                var lineIdx = 0
                while (lineIdx < layout.lineCount) {
                    val lineStart = layout.getLineStart(lineIdx)
                    val lineEnd = layout.getLineEnd(lineIdx)
                    val lineText = secBody.substring(lineStart, lineEnd).trimEnd('\n')
                    val lineH = (layout.getLineBottom(lineIdx) - layout.getLineTop(lineIdx)).toFloat()
                    if (curY + lineH > pageH - marginY) {
                        startFreshTextPage()
                    }
                    currentPage!!.canvas.drawText(lineText, marginX, curY + 10f, bodyPaint)
                    curY += lineH + 2f
                    lineIdx++
                }
            }
            curY += 18f
        }
        currentPage?.let { pdf.finishPage(it) }

        // 4) Lampiran Photo Pages
        activeLampiran.forEachIndexed { idx, lp ->
            val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum++).create()
            val p = pdf.startPage(info)
            drawPdfLampiranPage(p.canvas, pageW.toFloat(), pageH.toFloat(), lp, idx, book.watermark, book)
            pdf.finishPage(p)
        }

        val safeTitle = book.title.ifBlank { "BukuProfil" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val outFile = File(exportDir, "${safeTitle}_${System.currentTimeMillis().toString().takeLast(5)}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun sharePdf(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Simpan / Bagikan Buku Profil PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawPdfCover(c: Canvas, w: Float, h: Float, book: BookItem, kind: BookKind) {
        val pal = BukuCatalogs.paletteFor(book.coverId)
        val cfg = book.coverConfig
        val bgCol = parseHexOrNull(cfg.customBgHex) ?: pal.bg.toArgbInt()
        val acCol = parseHexOrNull(cfg.customAccentHex) ?: pal.accent.toArgbInt()
        val txCol = parseHexOrNull(cfg.customTextHex) ?: pal.text.toArgbInt()

        c.drawColor(bgCol)
        // Subtle geometric band
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.secondary.toArgbInt(); alpha = 95 }
        c.drawCircle(w * 0.82f, h * 0.2f, min(w, h) * 0.34f, secPaint)

        // Decorative border line
        val lineIdx = cfg.lineStyle ?: if (book.coverId.startsWith("M")) 0 else 1
        if (lineIdx > 0) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = parseHexOrNull(cfg.lineColorHex) ?: acCol
                style = Paint.Style.STROKE
                strokeWidth = cfg.lineWidth * 1.4f
                alpha = (cfg.lineOpacity * 255).toInt().coerceIn(20, 255)
            }
            c.drawRect(w * 0.06f, h * 0.05f, w * 0.94f, h * 0.95f, borderPaint)
        }

        // Icon circle + emoji
        val iconStr = cfg.customIcon.ifBlank { kind.emoji }
        val circleBg = parseHexOrNull(cfg.iconCircleHex) ?: android.graphics.Color.WHITE
        val icPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = circleBg }
        c.drawCircle(w * 0.17f, h * 0.57f, 26f, icPaint)
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        c.drawText(iconStr, w * 0.17f, h * 0.57f + 9f, emojiPaint)

        // Title / Subtitle / Author
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = txCol
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val tLayout = StaticLayout.Builder.obtain(
            book.title.ifBlank { "Judul Buku" }, 0, book.title.ifBlank { "Judul Buku" }.length,
            titlePaint, (w * 0.78f).toInt()
        ).build()
        c.save()
        c.translate(w * 0.11f, h * 0.64f)
        tLayout.draw(c)
        c.restore()

        val ruleY = h * 0.65f + tLayout.height + 12f
        val rulePaint = Paint().apply { color = acCol; strokeWidth = 5f }
        c.drawLine(w * 0.11f, ruleY, w * 0.28f, ruleY, rulePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = txCol
            alpha = 220
            textSize = 15f
        }
        if (book.subtitle.isNotBlank()) {
            c.drawText(book.subtitle.take(64), w * 0.11f, ruleY + 26f, subPaint)
        }
        val byline = listOf(book.author, book.organization).filter { it.isNotBlank() }.joinToString(" · ")
        if (byline.isNotBlank()) {
            val byPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = txCol
                alpha = 190
                textSize = 12.5f
            }
            c.drawText(byline, w * 0.11f, h * 0.88f, byPaint)
        }
    }

    private fun drawPdfLampiranPage(
        c: Canvas,
        w: Float,
        h: Float,
        page: LampiranPage,
        idx: Int,
        wm: WatermarkConfig,
        book: BookItem
    ) {
        val th = BukuCatalogs.LAMPIRAN_THEMES.getOrElse(page.themeIndex) { BukuCatalogs.LAMPIRAN_THEMES[0] }
        c.drawColor(th.bg.toArgbInt())
        val mx = w * 0.07f
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = th.accent.toArgbInt()
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("LAMPIRAN ${idx + 1}", mx, h * 0.08f, topPaint)

        val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = th.ink.toArgbInt()
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        c.drawText(page.title.ifBlank { "Lampiran ${idx + 1}" }, mx, h * 0.125f, hPaint)
        val linePaint = Paint().apply { color = th.accent.toArgbInt(); strokeWidth = 3f }
        c.drawLine(mx, h * 0.145f, w - mx, h * 0.145f, linePaint)

        val photos = page.photos.take(6)
        val cols = if (photos.size <= 2) 1 else 2
        val rows = ((photos.size + cols - 1) / cols).coerceAtLeast(1)
        val gridTop = h * 0.17f
        val gridH = h * 0.76f
        val cellW = (w - 2 * mx) / cols
        val cellH = gridH / rows

        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = th.ink.toArgbInt()
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
        }

        photos.forEachIndexed { pIdx, photo ->
            val col = pIdx % cols
            val row = pIdx / cols
            val cx = mx + col * cellW + 6f
            val cy = gridTop + row * cellH + 6f
            val cw = cellW - 12f
            val ch = cellH - 28f

            val bmp = decodeScaledBitmap(photo.uriString, 700)
            if (bmp != null) {
                val scale = min(cw / bmp.width, ch / bmp.height)
                val dw = bmp.width * scale
                val dh = bmp.height * scale
                val left = cx + (cw - dw) / 2f
                val top = cy + (ch - dh) / 2f
                c.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), null)
                bmp.recycle()
            }
            if (photo.caption.isNotBlank()) {
                c.drawText(photo.caption.take(36), cx + cw / 2f, cy + ch + 14f, capPaint)
            }
        }

        // Watermark
        if (wm.mode == "text") {
            val wmTxt = wm.text.ifBlank { book.organization.ifBlank { book.title } }
            if (wmTxt.isNotBlank()) {
                val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = th.ink.toArgbInt()
                    alpha = (wm.opacity * 255).toInt().coerceIn(10, 180)
                    textSize = 32f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                c.save()
                c.rotate(-28f, w / 2f, h / 2f)
                c.drawText(wmTxt, w / 2f, h / 2f, wmPaint)
                c.restore()
            }
        }
    }

    private fun decodeScaledBitmap(pathOrUri: String, maxDim: Int): Bitmap? {
        if (pathOrUri.isBlank()) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (pathOrUri.startsWith("content://")) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } else {
                BitmapFactory.decodeFile(pathOrUri, opts)
            }
            var sample = 1
            val maxSide = maxOf(opts.outWidth, opts.outHeight)
            while (maxSide / sample > maxDim) sample *= 2
            val decOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            if (pathOrUri.startsWith("content://")) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use {
                    BitmapFactory.decodeStream(it, null, decOpts)
                }
            } else {
                BitmapFactory.decodeFile(pathOrUri, decOpts)
            }
        }.getOrNull()
    }

    private fun parseHexOrNull(hex: String): Int? {
        if (hex.isBlank()) return null
        return runCatching { android.graphics.Color.parseColor(hex) }.getOrNull()
    }

    private fun androidx.compose.ui.graphics.Color.toArgbInt(): Int {
        return android.graphics.Color.argb(
            (alpha * 255).toInt(),
            (red * 255).toInt(),
            (green * 255).toInt(),
            (blue * 255).toInt()
        )
    }

    // ---- JSON Serialization ----

    private fun serializeBookJson(b: BookItem): JSONObject {
        val cc = b.coverConfig
        val cfgObj = JSONObject().apply {
            put("ik", cc.customIcon)
            put("ic", cc.iconCircleHex)
            if (cc.lineStyle != null) put("g", cc.lineStyle)
            put("gc", cc.lineColorHex)
            put("gw", cc.lineWidth.toDouble())
            put("go", cc.lineOpacity.toDouble())
            put("gd", cc.lineDashMode)
            put("fx", cc.flipX)
            put("fy", cc.flipY)
            put("cb", cc.customBgHex)
            put("ca", cc.customAccentHex)
            put("ct", cc.customTextHex)
        }
        val chArr = JSONArray().apply {
            b.chapters.forEach { ch ->
                put(JSONObject().apply {
                    put("t", ch.title)
                    put("b", ch.body)
                })
            }
        }
        val lamArr = JSONArray().apply {
            b.lampiran.forEach { pg ->
                put(JSONObject().apply {
                    put("id", pg.id)
                    put("j", pg.title)
                    put("t", pg.themeIndex)
                    put("f", JSONArray().apply {
                        pg.photos.forEach { ph ->
                            put(JSONObject().apply {
                                put("id", ph.id)
                                put("u", ph.uriString)
                                put("k", ph.caption)
                            })
                        }
                    })
                })
            }
        }
        val wmObj = JSONObject().apply {
            put("m", b.watermark.mode)
            put("t", b.watermark.text)
            put("u", b.watermark.logoUri ?: "")
            put("pos", b.watermark.position)
            put("op", b.watermark.opacity.toDouble())
        }
        return JSONObject().apply {
            put("id", b.id)
            put("jenis", b.kindId)
            put("judul", b.title)
            put("subjudul", b.subtitle)
            put("penulis", b.author)
            put("organisasi", b.organization)
            put("cover", b.coverId)
            put("alamat", b.address)
            put("telepon", b.phone)
            put("email", b.email)
            put("website", b.website)
            put("chapters", chArr)
            put("cfg", cfgObj)
            put("lam", lamArr)
            put("wm", wmObj)
            put("dibuat", b.createdAt)
            put("diubah", b.updatedAt)
        }
    }

    private fun parseBookJson(o: JSONObject): BookItem {
        val kindId = o.optString("jenis", "app")
        val kind = BookKind.fromId(kindId)
        val chArr = o.optJSONArray("chapters")
        val chapters = if (chArr != null && chArr.length() > 0) {
            (0 until chArr.length()).map { idx ->
                val c = chArr.getJSONObject(idx)
                ChapterEntry(c.optString("t"), c.optString("b"))
            }
        } else {
            kind.defaultChapters.map { ChapterEntry(it, "") }
        }
        val cfgObj = o.optJSONObject("cfg") ?: JSONObject()
        val coverConfig = CoverConfig(
            customIcon = cfgObj.optString("ik", ""),
            iconCircleHex = cfgObj.optString("ic", ""),
            lineStyle = if (cfgObj.has("g")) cfgObj.optInt("g") else null,
            lineColorHex = cfgObj.optString("gc", ""),
            lineWidth = cfgObj.optDouble("gw", 3.0).toFloat(),
            lineOpacity = cfgObj.optDouble("go", 1.0).toFloat(),
            lineDashMode = cfgObj.optInt("gd", 0),
            flipX = cfgObj.optBoolean("fx", false),
            flipY = cfgObj.optBoolean("fy", false),
            customBgHex = cfgObj.optString("cb", ""),
            customAccentHex = cfgObj.optString("ca", ""),
            customTextHex = cfgObj.optString("ct", "")
        )
        val lamArr = o.optJSONArray("lam") ?: JSONArray()
        val lampiran = (0 until lamArr.length()).map { i ->
            val p = lamArr.getJSONObject(i)
            val phArr = p.optJSONArray("f") ?: JSONArray()
            LampiranPage(
                id = p.optString("id", UUID.randomUUID().toString()),
                title = p.optString("j", "Lampiran ${i + 1}"),
                themeIndex = p.optInt("t", 0),
                photos = (0 until phArr.length()).map { k ->
                    val ph = phArr.getJSONObject(k)
                    LampiranPhoto(
                        id = ph.optString("id", UUID.randomUUID().toString()),
                        uriString = ph.optString("u", ""),
                        caption = ph.optString("k", "")
                    )
                }
            )
        }
        val wmObj = o.optJSONObject("wm") ?: JSONObject()
        val wm = WatermarkConfig(
            mode = wmObj.optString("m", "none"),
            text = wmObj.optString("t", ""),
            logoUri = wmObj.optString("u", "").ifBlank { null },
            position = wmObj.optString("pos", "c"),
            opacity = wmObj.optDouble("op", 0.18).toFloat()
        )
        return BookItem(
            id = o.optString("id", ""),
            kindId = kindId,
            title = o.optString("judul", ""),
            subtitle = o.optString("subjudul", ""),
            author = o.optString("penulis", ""),
            organization = o.optString("organisasi", ""),
            coverId = o.optString("cover", "A1"),
            address = o.optString("alamat", ""),
            phone = o.optString("telepon", ""),
            email = o.optString("email", ""),
            website = o.optString("website", ""),
            chapters = chapters,
            coverConfig = coverConfig,
            lampiran = lampiran,
            watermark = wm,
            createdAt = o.optString("dibuat", ""),
            updatedAt = o.optString("diubah", "")
        )
    }
}
