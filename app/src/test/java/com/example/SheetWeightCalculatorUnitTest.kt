package com.example

import com.example.export.SheetExcelExporter
import com.example.model.SheetField
import com.example.model.SheetRowInput
import com.example.model.SheetWeightEngine
import com.example.viewmodel.SheetCalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.zip.ZipInputStream

class SheetWeightCalculatorUnitTest {

    @Test
    fun calculatesStandard8x4Foot18mmSheetAccurately() {
        // 8ft x 4ft = 96" x 48" = 32.00 sq ft
        // 18 mm thickness, 0.550 g/cm³ density, 10 sheets
        // Weight/sheet = 96 * 48 * 18 * 0.55 * 0.00064516 = 29.431683072 kg
        val input = SheetRowInput(
            id = 1L,
            lengthText = "96",
            widthText = "48",
            thicknessText = "18",
            densityText = "0.550",
            quantityText = "10"
        )
        val result = SheetWeightEngine.calculateRow(1, input)

        assertFalse(result.validation.hasErrors)
        assertEquals(BigDecimal("32.00"), result.sqFtPerSheet?.setScale(2, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("320.00"), result.totalSqFt?.setScale(2, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("29.43"), result.weightPerSheetKg?.setScale(2, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("294.32"), result.totalWeightKg?.setScale(2, RoundingMode.HALF_UP))
    }

    @Test
    fun blocksNegativeAndNonNumericInputsWithLiveReason() {
        val negResult = SheetWeightEngine.sanitizeInput("-48", SheetField.WIDTH)
        assertEquals("48", negResult.sanitized)
        assertNotNull(negResult.rejectedReason)

        val alphaResult = SheetWeightEngine.sanitizeInput("12abc.5", SheetField.THICKNESS)
        assertEquals("12.5", alphaResult.sanitized)
        assertNotNull(alphaResult.rejectedReason)

        val qtyDecimal = SheetWeightEngine.sanitizeInput("10.5", SheetField.QUANTITY)
        assertEquals("105", qtyDecimal.sanitized)
        assertNotNull(qtyDecimal.rejectedReason)
    }

    @Test
    fun highlightsZeroAndMalformedValuesAsInvalid() {
        val zeroRow = SheetWeightEngine.calculateRow(
            1,
            SheetRowInput(id = 1L, lengthText = "0", widthText = "48", thicknessText = ".", densityText = "0.500", quantityText = "0")
        )
        assertTrue(zeroRow.validation.hasErrors)
        assertNotNull(zeroRow.validation.lengthError)
        assertNotNull(zeroRow.validation.thicknessError)
        assertNotNull(zeroRow.validation.quantityError)
        assertNull(zeroRow.sqFtPerSheet)
        assertNull(zeroRow.weightPerSheetKg)
    }

    @Test
    fun scalesAccuratelyAcrossFiveHundredRows() {
        val rows = (1..500).map { index ->
            SheetWeightEngine.calculateRow(
                serialNumber = index,
                input = SheetRowInput(
                    id = index.toLong(),
                    lengthText = "96",
                    widthText = "48",
                    thicknessText = "12",
                    densityText = "0.600",
                    quantityText = "2"
                )
            )
        }
        val totals = SheetWeightEngine.calculateGrandTotals(rows)
        // Per sheet = 32 sq ft; 2 sheets/row * 500 rows = 1,000 sheets = 32,000 sq ft
        // Weight per sheet = 96 * 48 * 12 * 0.6 * 0.00064516 = 21.404860416 kg
        // 1000 sheets = 21404.860416 kg
        assertEquals(BigDecimal("1000"), totals.totalSheets.setScale(0, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("32000.00"), totals.totalSqFt.setScale(2, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("21404.86"), totals.totalWeightKg.setScale(2, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("0.600"), totals.averageDensity?.setScale(3, RoundingMode.HALF_UP))
    }

    @Test
    fun viewModelAddDeleteAndPresetsRenumberAndUpdateTotalsInstantly() {
        val vm = SheetCalculatorViewModel()
        assertEquals(1, vm.uiState.value.rows.size)

        val row1Id = vm.uiState.value.rows.first().id
        vm.updateField(row1Id, SheetField.LENGTH, "96")
        vm.updateField(row1Id, SheetField.WIDTH, "48")
        vm.updateField(row1Id, SheetField.THICKNESS, "18")
        vm.applyDensityPreset("0.500")
        vm.updateField(row1Id, SheetField.QUANTITY, "5")

        val row2Id = vm.addRow()
        assertEquals(2, vm.uiState.value.rows.size)
        vm.updateField(row2Id, SheetField.LENGTH, "96")
        vm.updateField(row2Id, SheetField.WIDTH, "48")
        vm.updateField(row2Id, SheetField.THICKNESS, "18")
        vm.applyDensityPreset("0.700")
        vm.updateField(row2Id, SheetField.QUANTITY, "5")

        assertEquals(BigDecimal("10"), vm.uiState.value.totals.totalSheets.setScale(0, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("0.600"), vm.uiState.value.totals.averageDensity?.setScale(3, RoundingMode.HALF_UP))

        // Delete row 1 and ensure remaining row is renumbered to 1 and average density updates to 0.700
        vm.deleteRow(row1Id)
        assertEquals(1, vm.uiState.value.rows.size)
        assertEquals(1, vm.uiState.value.rows.first().serialNumber)
        assertEquals(BigDecimal("5"), vm.uiState.value.totals.totalSheets.setScale(0, RoundingMode.HALF_UP))
        assertEquals(BigDecimal("0.700"), vm.uiState.value.totals.averageDensity?.setScale(3, RoundingMode.HALF_UP))
    }

    @Test
    fun excelExporterProducesValidXlsxArchiveWithFormulas() {
        val row = SheetWeightEngine.calculateRow(
            1,
            SheetRowInput(1L, "96", "48", "18", "0.550", "4")
        )
        val totals = SheetWeightEngine.calculateGrandTotals(listOf(row))
        val out = ByteArrayOutputStream()
        SheetExcelExporter.exportToStream(listOf(row), totals, out)

        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.bufferedReader().readText()
                entry = zis.nextEntry
            }
        }

        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("xl/workbook.xml"))
        assertTrue(entries.containsKey("xl/styles.xml"))
        val sheetXml = entries["xl/worksheets/sheet1.xml"]
        assertNotNull(sheetXml)
        assertTrue(sheetXml!!.contains("0.00064516"))
        assertTrue(sheetXml.contains("SUM(J2:J2)"))
    }
}
