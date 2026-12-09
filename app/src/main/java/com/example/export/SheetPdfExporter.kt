package com.example.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.model.CalculatedSheetRow
import com.example.model.GrandTotals
import com.example.model.SheetWeightEngine
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renders a multi-page industrial landscape A4 PDF report for WPC/PVC sheet calculations.
 * Handles hundreds of rows cleanly with automatic page breaks and repeated column headers.
 */
object SheetPdfExporter {

    private const val PAGE_WIDTH = 842  // A4 Landscape in PostScript points (72 dpi)
    private const val PAGE_HEIGHT = 595
    private const val MARGIN_X = 32f
    private const val MARGIN_TOP = 32f
    private const val MARGIN_BOTTOM = 36f
    private const val ROW_HEIGHT = 22f
    private const val HEADER_ROW_HEIGHT = 28f

    private val COLUMN_WEIGHTS = floatArrayOf(
        0.55f, // Sr. No.
        0.95f, // Length (in)
        0.95f, // Width (in)
        1.00f, // Thickness (mm)
        0.90f, // Density
        0.85f, // Qty
        1.10f, // Sq.Ft / Sheet
        1.15f, // Total Sq.Ft
        1.20f, // Weight / Sheet (kg)
        1.35f  // Total Weight (kg)
    )

    private val COLUMN_TITLES = arrayOf(
        "Sr.",
        "Length (in)",
        "Width (in)",
        "Thick (mm)",
        "Density",
        "Qty",
        "Sq.Ft/Sht",
        "Total Sq.Ft",
        "Wt/Sht (kg)",
        "Total Wt (kg)"
    )

    /**
     * Builds the PDF document and writes it to [outputStream].
     */
    fun exportToStream(
        rows: List<CalculatedSheetRow>,
        totals: GrandTotals,
        outputStream: OutputStream
    ) {
        val document = buildPdfDocument(rows, totals)
        try {
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    /**
     * Builds an in-memory [PdfDocument] suitable for saving or Android [android.print.PrintManager].
     */
    fun buildPdfDocument(
        rows: List<CalculatedSheetRow>,
        totals: GrandTotals
    ): PdfDocument {
        val document = PdfDocument()
        val usableWidth = PAGE_WIDTH - (MARGIN_X * 2)
        val totalWeight = COLUMN_WEIGHTS.sum()
        val colWidths = FloatArray(COLUMN_WEIGHTS.size) { i ->
            usableWidth * (COLUMN_WEIGHTS[i] / totalWeight)
        }

        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0A2540") }
        val cobaltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B5ED7") }
        val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F8FF") }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val highlightCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EBF3FF") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D6E2F0")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBE0FF")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val boldCellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B5ED7")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val footerNotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val firstPageTopOffset = MARGIN_TOP + 60f
        val continuationTopOffset = MARGIN_TOP + 22f
        val summaryBlockHeight = 76f

        var rowIndex = 0
        var pageNumber = 1

        while (rowIndex < rows.size || pageNumber == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            var cursorY = MARGIN_TOP

            if (pageNumber == 1) {
                // Report Header Banner
                val bannerRect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 48f)
                canvas.drawRoundRect(bannerRect, 8f, 8f, navyPaint)
                canvas.drawText("WPC/PVC SHEET WEIGHT CALCULATION REPORT", MARGIN_X + 16f, cursorY + 21f, titlePaint)
                canvas.drawText(
                    "Generated: $timestamp   •   Rows: ${rows.size}   •   Formula: L(in) × W(in) × T(mm) × Density × 0.00064516",
                    MARGIN_X + 16f,
                    cursorY + 37f,
                    subtitlePaint
                )
                cursorY = firstPageTopOffset
            } else {
                canvas.drawText(
                    "WPC/PVC Sheet Weight Calculation Report (Continued — Page $pageNumber)",
                    MARGIN_X,
                    cursorY + 12f,
                    footerNotePaint
                )
                cursorY = continuationTopOffset
            }

            // Draw table header
            drawTableHeader(canvas, cursorY, colWidths, cobaltPaint, headerTextPaint)
            cursorY += HEADER_ROW_HEIGHT

            val maxRowsBottomY = PAGE_HEIGHT - MARGIN_BOTTOM - 22f

            while (rowIndex < rows.size && cursorY + ROW_HEIGHT <= maxRowsBottomY) {
                val row = rows[rowIndex]
                val bgPaint = if (rowIndex % 2 == 0) whitePaint else zebraPaint
                drawDataRow(
                    canvas = canvas,
                    y = cursorY,
                    row = row,
                    colWidths = colWidths,
                    bgPaint = bgPaint,
                    highlightPaint = highlightCellPaint,
                    borderPaint = borderPaint,
                    textPaint = cellTextPaint,
                    boldTextPaint = boldCellTextPaint
                )
                cursorY += ROW_HEIGHT
                rowIndex++
            }

            val isLastDataPage = rowIndex >= rows.size
            if (isLastDataPage && cursorY + summaryBlockHeight + 12f <= PAGE_HEIGHT - MARGIN_BOTTOM) {
                drawSummaryBox(
                    canvas = canvas,
                    y = cursorY + 14f,
                    totals = totals,
                    navyPaint = navyPaint,
                    cobaltPaint = cobaltPaint,
                    subtitlePaint = subtitlePaint,
                    titlePaint = titlePaint
                )
                drawPageFooter(canvas, pageNumber, footerNotePaint)
                document.finishPage(page)
                break
            } else {
                drawPageFooter(canvas, pageNumber, footerNotePaint)
                document.finishPage(page)
                pageNumber++

                // If all rows finished but summary didn't fit on current page, place summary on a dedicated trailing page
                if (isLastDataPage) {
                    val summaryPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    val summaryPage = document.startPage(summaryPageInfo)
                    drawSummaryBox(
                        canvas = summaryPage.canvas,
                        y = MARGIN_TOP + 12f,
                        totals = totals,
                        navyPaint = navyPaint,
                        cobaltPaint = cobaltPaint,
                        subtitlePaint = subtitlePaint,
                        titlePaint = titlePaint
                    )
                    drawPageFooter(summaryPage.canvas, pageNumber, footerNotePaint)
                    document.finishPage(summaryPage)
                    break
                }
            }
        }

        return document
    }

    private fun drawTableHeader(
        canvas: Canvas,
        y: Float,
        colWidths: FloatArray,
        bgPaint: Paint,
        textPaint: Paint
    ) {
        val headerRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + HEADER_ROW_HEIGHT)
        canvas.drawRect(headerRect, bgPaint)

        var x = MARGIN_X
        for (i in COLUMN_TITLES.indices) {
            val cellWidth = colWidths[i]
            val title = COLUMN_TITLES[i]
            val textWidth = textPaint.measureText(title)
            val drawX = if (i == 0) {
                x + (cellWidth - textWidth) / 2f
            } else {
                x + cellWidth - textWidth - 6f
            }
            canvas.drawText(title, drawX, y + 17.5f, textPaint)
            x += cellWidth
        }
    }

    private fun drawDataRow(
        canvas: Canvas,
        y: Float,
        row: CalculatedSheetRow,
        colWidths: FloatArray,
        bgPaint: Paint,
        highlightPaint: Paint,
        borderPaint: Paint,
        textPaint: Paint,
        boldTextPaint: Paint
    ) {
        val rowRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + ROW_HEIGHT)
        canvas.drawRect(rowRect, bgPaint)

        val values = arrayOf(
            row.serialNumber.toString(),
            row.input.lengthText.ifBlank { "—" },
            row.input.widthText.ifBlank { "—" },
            row.input.thicknessText.ifBlank { "—" },
            row.input.densityText.ifBlank { "—" },
            row.input.quantityText.ifBlank { "—" },
            SheetWeightEngine.formatDecimal(row.sqFtPerSheet, 2),
            SheetWeightEngine.formatDecimal(row.totalSqFt, 2),
            SheetWeightEngine.formatDecimal(row.weightPerSheetKg, 2),
            SheetWeightEngine.formatDecimal(row.totalWeightKg, 2)
        )

        var x = MARGIN_X
        for (i in values.indices) {
            val cellWidth = colWidths[i]
            if (i == 9) {
                canvas.drawRect(x, y, x + cellWidth, y + ROW_HEIGHT, highlightPaint)
            }
            val paint = if (i == 9) boldTextPaint else textPaint
            val text = values[i]
            val textWidth = paint.measureText(text)
            val drawX = if (i == 0) {
                x + (cellWidth - textWidth) / 2f
            } else {
                x + cellWidth - textWidth - 6f
            }
            canvas.drawText(text, drawX, y + 14.5f, paint)
            canvas.drawRect(x, y, x + cellWidth, y + ROW_HEIGHT, borderPaint)
            x += cellWidth
        }
    }

    private fun drawSummaryBox(
        canvas: Canvas,
        y: Float,
        totals: GrandTotals,
        navyPaint: Paint,
        cobaltPaint: Paint,
        subtitlePaint: Paint,
        titlePaint: Paint
    ) {
        val boxRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 64f)
        canvas.drawRoundRect(boxRect, 8f, 8f, navyPaint)

        val accentRect = RectF(MARGIN_X, y, MARGIN_X + 6f, y + 64f)
        canvas.drawRoundRect(accentRect, 3f, 3f, cobaltPaint)

        val usableWidth = (PAGE_WIDTH - MARGIN_X * 2) - 24f
        val colWidth = usableWidth / 4f
        val startX = MARGIN_X + 20f

        val metrics = listOf(
            "TOTAL SHEETS" to SheetWeightEngine.formatInteger(totals.totalSheets),
            "TOTAL SQUARE FEET" to "${SheetWeightEngine.formatDecimal(totals.totalSqFt, 2)} sq.ft",
            "TOTAL WEIGHT" to "${SheetWeightEngine.formatDecimal(totals.totalWeightKg, 2)} kg",
            "AVERAGE DENSITY" to (totals.averageDensity?.let { "${SheetWeightEngine.formatDecimal(it, 3)} g/cm³" } ?: "—")
        )

        metrics.forEachIndexed { index, (label, value) ->
            val mx = startX + index * colWidth
            canvas.drawText(label, mx, y + 23f, subtitlePaint)
            canvas.drawText(value, mx, y + 46f, titlePaint)
        }
    }

    private fun drawPageFooter(canvas: Canvas, pageNumber: Int, footerPaint: Paint) {
        val text = "WPC Sheet Calc  •  Page $pageNumber"
        val textWidth = footerPaint.measureText(text)
        canvas.drawText(text, PAGE_WIDTH - MARGIN_X - textWidth, PAGE_HEIGHT - 14f, footerPaint)
    }
}
