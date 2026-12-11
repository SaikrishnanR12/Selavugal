package com.sai.selavugal.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Renders Selavugal's branded "expense report" receipt PDF using Android's built-in
 * [PdfDocument] (no external library). One builder is shared by every report period (day / week
 * / month / year, from both the Today tab and the History tab): each item is numbered, shows its
 * per-unit price and line total, and -- crucially -- every individual timestamped purchase that
 * rolled into that total is listed indented underneath it. That's the piece that was previously
 * missing from the Today tab's report: ordering the same item multiple times in a day used to
 * collapse into one line with no way to see the separate purchases, even though that breakdown
 * was always available from the History tab.
 */
object PdfExport {

    private const val PAGE_WIDTH = 595   // A4 at 72dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private val NavyDark = 0xFF1B2559.toInt()
    private val VioletBrand = 0xFF5B4FE0.toInt()
    private val BandBg = 0xFFE8EAF9.toInt()
    private val RuleGray = 0xFFC7CCEA.toInt()
    private val SubGray = 0xFF565C74.toInt()
    private val SoftGray = 0xFF8A8FA3.toInt()

    private val timeFmt = DateTimeFormatter.ofPattern("h:mm a")
    private val dateTimeFmt = DateTimeFormatter.ofPattern("d MMM, h:mm a")

    private fun ampmFix(s: String) = s.replace("AM", "am").replace("PM", "pm")

    /**
     * @param reportLabel big title under the header rule, e.g. "EXPENSE REPORT".
     * @param dateChip the value shown in the top-right "DATE" chip (report generation date).
     * @param periodLabel human period description, shown as "For <periodLabel>".
     * @param groups items with their individual timestamped purchases.
     * @param showFullDate when true (week/month/year reports, which span multiple days) each
     * purchase's indented line shows its date as well as its time; for a single-day report only
     * the time is shown, matching the reference design.
     */
    fun renderReportPdfBytes(
        reportLabel: String,
        dateChip: String,
        periodLabel: String,
        groups: List<GroupedEntry>,
        showFullDate: Boolean
    ): ByteArray {
        val document = PdfDocument()

        val logoPaint = Paint().apply {
            isAntiAlias = true; textSize = 27f; color = NavyDark; isFakeBoldText = true
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        val logoRupeePaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = VioletBrand; isFakeBoldText = true }
        val dateLabelPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = SoftGray; isFakeBoldText = true; letterSpacing = 0.08f; textAlign = Paint.Align.RIGHT }
        val dateValuePaint = Paint().apply { isAntiAlias = true; textSize = 12.5f; color = NavyDark; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 23f; color = NavyDark; isFakeBoldText = true }
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = SubGray }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10.5f; color = NavyDark; isFakeBoldText = true; letterSpacing = 0.04f }
        val headerRightPaint = Paint(headerPaint).apply { textAlign = Paint.Align.RIGHT }
        val itemNamePaint = Paint().apply { isAntiAlias = true; textSize = 13.5f; color = NavyDark; isFakeBoldText = true }
        val itemUnitPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = SoftGray }
        val itemAmountPaint = Paint().apply { isAntiAlias = true; textSize = 13.5f; color = NavyDark; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val subLinePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = SubGray }
        val subAmountPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = SubGray; textAlign = Paint.Align.RIGHT }
        val rulePaint = Paint().apply { color = RuleGray; strokeWidth = 1f }
        val borderPaint = Paint().apply { color = VioletBrand; strokeWidth = 1.4f; style = Paint.Style.STROKE }
        val bandPaint = Paint().apply { color = BandBg }
        val totalLabelPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = NavyDark; isFakeBoldText = true; letterSpacing = 0.05f }
        val totalAmountPaint = Paint().apply { isAntiAlias = true; textSize = 21f; color = VioletBrand; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val thankYouPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = NavyDark; isFakeBoldText = true; letterSpacing = 0.14f; textAlign = Paint.Align.CENTER }
        val footerSubPaint = Paint().apply { isAntiAlias = true; textSize = 10.5f; color = SoftGray; textAlign = Paint.Align.CENTER }
        val emptyPaint = Paint().apply { isAntiAlias = true; textSize = 12.5f; color = SubGray }

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y: Float

        fun drawBorder() {
            canvas.drawRoundRect(RectF(14f, 14f, PAGE_WIDTH - 14f, PAGE_HEIGHT - 14f), 18f, 18f, borderPaint)
        }

        fun drawTableHeaderBand(topY: Float): Float {
            canvas.drawRoundRect(RectF(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + 26f), 6f, 6f, bandPaint)
            canvas.drawText("ITEM NAME", MARGIN + 12f, topY + 17f, headerPaint)
            canvas.drawText("AMOUNT", PAGE_WIDTH - MARGIN - 12f, topY + 17f, headerRightPaint)
            return topY + 26f + 16f
        }

        fun newPage(): Float {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            drawBorder()
            return drawTableHeaderBand(MARGIN + 14f)
        }

        fun ensureSpace(curY: Float, next: Float): Float =
            if (curY + next > PAGE_HEIGHT - MARGIN - 30f) newPage() else curY

        drawBorder()
        y = MARGIN + 14f

        // Header: wordmark + date chip
        canvas.drawText("Selavugal", MARGIN, y + 20f, logoPaint)
        canvas.drawText("\u20B9", MARGIN + logoPaint.measureText("Selavugal") + 10f, y + 20f, logoRupeePaint)
        canvas.drawText("DATE", PAGE_WIDTH - MARGIN, y + 4f, dateLabelPaint)
        canvas.drawText(dateChip, PAGE_WIDTH - MARGIN, y + 23f, dateValuePaint)

        y += 42f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
        y += 30f

        canvas.drawText(reportLabel, MARGIN, y, titlePaint)
        y += 20f
        canvas.drawText("For $periodLabel", MARGIN, y, subtitlePaint)
        y += 26f

        y = drawTableHeaderBand(y)

        val grandTotal = groups.sumOf { it.totalCost }

        if (groups.isEmpty()) {
            canvas.drawText("No entries in this period.", MARGIN, y, emptyPaint)
            y += 20f
        } else {
            groups.forEachIndexed { index, group ->
                y = ensureSpace(y, 22f)
                val numberedName = "${index + 1}.  ${group.item}"
                canvas.drawText(numberedName, MARGIN, y, itemNamePaint)
                canvas.drawText(
                    "  ${formatRupee(group.unitCost)} (per unit)",
                    MARGIN + itemNamePaint.measureText(numberedName), y, itemUnitPaint
                )
                canvas.drawText(formatRupee(group.totalCost), PAGE_WIDTH - MARGIN - 12f, y, itemAmountPaint)
                y += 20f

                group.entries.sortedBy { it.createdAt }.forEach { e ->
                    y = ensureSpace(y, 17f)
                    val zoned = Instant.ofEpochMilli(e.createdAt).atZone(ZoneId.systemDefault())
                    val timeLabel = ampmFix(zoned.format(if (showFullDate) dateTimeFmt else timeFmt))
                    canvas.drawText("Qty ${e.qty}  |  $timeLabel", MARGIN + 20f, y, subLinePaint)
                    canvas.drawText(formatRupee(e.qty * e.cost), PAGE_WIDTH - MARGIN - 12f, y, subAmountPaint)
                    y += 16f
                }
                y += 8f
                if (index != groups.lastIndex) {
                    y = ensureSpace(y, 14f)
                    canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
                    y += 14f
                }
            }
        }

        y = ensureSpace(y, 96f)
        y += 8f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
        y += 16f
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 40f), 8f, 8f, bandPaint)
        canvas.drawText("TOTAL", MARGIN + 12f, y + 25f, totalLabelPaint)
        canvas.drawText(formatRupee(grandTotal), PAGE_WIDTH - MARGIN - 12f, y + 27f, totalAmountPaint)
        y += 40f + 34f

        canvas.drawText("\u2500\u2500\u2500\u2500\u2500  THANK YOU  \u2500\u2500\u2500\u2500\u2500", PAGE_WIDTH / 2f, y, thankYouPaint)
        y += 16f
        canvas.drawText("For choosing Selavugal", PAGE_WIDTH / 2f, y, footerSubPaint)

        document.finishPage(page)

        val output = ByteArrayOutputStream()
        document.writeTo(output)
        document.close()
        return output.toByteArray()
    }

    fun sanitizeFileName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "").trim().ifBlank { "report" }

    /** Writes [bytes] into the app cache (for FileProvider sharing) and returns a content Uri. */
    fun shareableUri(context: Context, bytes: ByteArray, fileBaseName: String): Uri {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "${sanitizeFileName(fileBaseName)}.pdf")
        FileOutputStream(file).use { it.write(bytes) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
