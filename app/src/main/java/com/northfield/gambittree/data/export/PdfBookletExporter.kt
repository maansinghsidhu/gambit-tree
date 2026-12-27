package com.northfield.gambittree.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.gambittree.data.local.RepertoireBookEntity
import com.northfield.gambittree.domain.ExportSanitizer
import com.northfield.gambittree.domain.ParsedPgnNode
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.domain.PieceColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object PdfBookletExporter {
    suspend fun exportPdfBooklet(
        context: Context,
        book: RepertoireBookEntity,
        nodes: List<ParsedPgnNode>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = book.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "repertoire" }
        val outFile = File(dir, "$safeName-study-booklet.pdf")

        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 44f

        val titlePaint = Paint().apply {
            color = Color.rgb(0x17, 0x19, 0x1C)
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(0x6E, 0x4B, 0x2F)
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(0x22, 0x26, 0x2C)
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }
        val commentPaint = Paint().apply {
            color = Color.rgb(0x2F, 0x63, 0x47)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            isAntiAlias = true
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y = 60f

        canvas.drawText("GambitTree Study Booklet", margin, y, subtitlePaint)
        y += 24f
        canvas.drawText(book.title, margin, y, titlePaint)
        y += 18f
        canvas.drawText(
            "Perspective: ${book.perspective}   ECO: ${book.ecoCode.ifBlank { "-" }}   Moves: ${nodes.size}",
            margin,
            y,
            subtitlePaint,
        )
        y += 26f

        for (node in nodes) {
            if (y > pageHeight - 64f) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 56f
            }
            val moveNum = (node.ply + 1) / 2
            val prefix = if (node.ply % 2 == 1) "$moveNum." else "$moveNum..."
            val branchTag = if (node.isMainline) "[MAIN]" else "[VAR] "
            val nagText = PgnCodec.formatNagDisplay(node.nag)
            val line = "$branchTag $prefix ${node.san}$nagText"
            canvas.drawText(line, margin, y, bodyPaint)
            y += 15f
            if (node.comment.isNotBlank()) {
                val trimmed = node.comment.take(92)
                canvas.drawText("   Note: $trimmed", margin, y, commentPaint)
                y += 14f
            }
        }
        pdf.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()
        outFile
    }

    suspend fun exportBatchZip(
        context: Context,
        booksAndNodes: List<Pair<RepertoireBookEntity, List<ParsedPgnNode>>>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val zipFile = File(dir, "gambit-tree-repertoires.zip")
        ZipOutputStream(FileOutputStream(zipFile)).use { zip ->
            booksAndNodes.forEachIndexed { idx, (book, nodes) ->
                val perspective = runCatching { PieceColor.valueOf(book.perspective) }
                    .getOrDefault(PieceColor.WHITE)
                val pgn = PgnCodec.exportPgn(book.title, perspective, book.ecoCode, book.rootFen, nodes)
                val slug = book.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)
                zip.putNextEntry(ZipEntry("${idx + 1}-$slug.pgn"))
                zip.write(pgn.toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                val csv = ExportSanitizer.buildCsvReport(book.title, nodes)
                zip.putNextEntry(ZipEntry("${idx + 1}-$slug.csv"))
                zip.write(csv.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        zipFile
    }

    fun buildShareFileIntent(context: Context, file: File, mimeType: String, chooserTitle: String): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle)
    }
}
