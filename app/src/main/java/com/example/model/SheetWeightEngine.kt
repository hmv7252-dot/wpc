package com.example.model

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * High-precision WPC/PVC sheet calculation and live validation engine.
 *
 * Formulas:
 * - Square Feet / Sheet = (Length_in * Width_in) / 144
 * - Total Square Feet   = (Square Feet / Sheet) * Quantity
 * - Weight / Sheet (kg) = (Length_in * 2.54) * (Width_in * 2.54) * (Thickness_mm / 10) * Density_g_cm3 / 1000
 *                       = Length_in * Width_in * Thickness_mm * Density * 0.00064516
 * - Total Weight (kg)   = Weight / Sheet (kg) * Quantity
 */
object SheetWeightEngine {

    private val MATH_CTX = MathContext(16, RoundingMode.HALF_UP)
    private val SQFT_DIVISOR = BigDecimal("144")

    /**
     * Exact conversion factor: (2.54 cm/in * 2.54 cm/in) / (10 mm/cm * 1000 g/kg) = 0.00064516.
     */
    val WEIGHT_CONVERSION_FACTOR = BigDecimal("0.00064516")

    private val US_SYMBOLS = DecimalFormatSymbols(Locale.US)

    data class SanitizeResult(
        val sanitized: String,
        val rejectedReason: String? = null
    )

    /**
     * Sanitizes user input in real time so negative numbers and non-numeric text are blocked,
     * while returning an immediate explanation if invalid characters were rejected.
     */
    fun sanitizeInput(rawValue: String, field: SheetField): SanitizeResult {
        if (rawValue.isEmpty()) return SanitizeResult("")

        val isQuantity = field == SheetField.QUANTITY
        var rejectedReason: String? = null
        var hasDecimalPoint = false
        val builder = StringBuilder(rawValue.length)

        for (ch in rawValue) {
            when {
                ch == '-' -> {
                    rejectedReason = "Negative numbers are not allowed."
                }
                ch in '0'..'9' -> {
                    builder.append(ch)
                }
                ch == '.' && !isQuantity && !hasDecimalPoint -> {
                    hasDecimalPoint = true
                    builder.append(ch)
                }
                ch == '.' && isQuantity -> {
                    rejectedReason = "Quantity must be a whole number of sheets."
                }
                ch == '.' && hasDecimalPoint -> {
                    rejectedReason = "Only one decimal point is allowed."
                }
                else -> {
                    if (rejectedReason == null) {
                        rejectedReason = "Only numeric values are allowed."
                    }
                }
            }
        }

        // Prevent excessively long strings from degrading layout or overflow
        val limited = builder.toString().take(12)
        return SanitizeResult(sanitized = limited, rejectedReason = rejectedReason)
    }

    /**
     * Parses a positive numeric field and produces a live validation error if malformed or <= 0.
     */
    private fun parsePositiveDecimal(text: String, isIntegerOnly: Boolean = false): Pair<BigDecimal?, String?> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null to null

        if (trimmed.startsWith("-")) {
            return null to "Negative values are not allowed."
        }
        if (trimmed == ".") {
            return null to "Enter a valid positive number."
        }
        if (isIntegerOnly && trimmed.contains('.')) {
            return null to "Quantity must be a whole number."
        }

        val parsed = trimmed.toBigDecimalOrNull()
            ?: return null to "Only numeric values are allowed."

        if (parsed.compareTo(BigDecimal.ZERO) <= 0) {
            return null to "Must be greater than 0."
        }
        return parsed to null
    }

    /**
     * Evaluates a single input row into its full calculated and validated state.
     */
    fun calculateRow(serialNumber: Int, input: SheetRowInput): CalculatedSheetRow {
        val (length, lengthErr) = parsePositiveDecimal(input.lengthText)
        val (width, widthErr) = parsePositiveDecimal(input.widthText)
        val (thickness, thicknessErr) = parsePositiveDecimal(input.thicknessText)
        val (density, densityErr) = parsePositiveDecimal(input.densityText)
        val (quantity, quantityErr) = parsePositiveDecimal(input.quantityText, isIntegerOnly = true)

        val validation = RowValidation(
            lengthError = lengthErr,
            widthError = widthErr,
            thicknessError = thicknessErr,
            densityError = densityErr,
            quantityError = quantityErr
        )

        val sqFtPerSheet = if (length != null && width != null) {
            length.multiply(width, MATH_CTX).divide(SQFT_DIVISOR, MATH_CTX)
        } else {
            null
        }

        val totalSqFt = if (sqFtPerSheet != null && quantity != null) {
            sqFtPerSheet.multiply(quantity, MATH_CTX)
        } else {
            null
        }

        val weightPerSheetKg = if (length != null && width != null && thickness != null && density != null) {
            length
                .multiply(width, MATH_CTX)
                .multiply(thickness, MATH_CTX)
                .multiply(density, MATH_CTX)
                .multiply(WEIGHT_CONVERSION_FACTOR, MATH_CTX)
        } else {
            null
        }

        val totalWeightKg = if (weightPerSheetKg != null && quantity != null) {
            weightPerSheetKg.multiply(quantity, MATH_CTX)
        } else {
            null
        }

        return CalculatedSheetRow(
            id = input.id,
            serialNumber = serialNumber,
            input = input,
            sqFtPerSheet = sqFtPerSheet,
            totalSqFt = totalSqFt,
            weightPerSheetKg = weightPerSheetKg,
            totalWeightKg = totalWeightKg,
            parsedDensity = density,
            parsedQuantity = quantity,
            validation = validation
        )
    }

    /**
     * Computes exact grand totals across any number of rows (accurate even with hundreds of rows).
     */
    fun calculateGrandTotals(rows: List<CalculatedSheetRow>): GrandTotals {
        var totalSheets = BigDecimal.ZERO
        var totalSqFt = BigDecimal.ZERO
        var totalWeightKg = BigDecimal.ZERO
        var densitySum = BigDecimal.ZERO
        var densityCount = 0
        var invalidRows = 0

        for (row in rows) {
            if (row.validation.hasErrors) {
                invalidRows++
            }
            if (row.parsedQuantity != null) {
                totalSheets = totalSheets.add(row.parsedQuantity, MATH_CTX)
            }
            if (row.totalSqFt != null) {
                totalSqFt = totalSqFt.add(row.totalSqFt, MATH_CTX)
            }
            if (row.totalWeightKg != null) {
                totalWeightKg = totalWeightKg.add(row.totalWeightKg, MATH_CTX)
            }
            if (row.parsedDensity != null) {
                densitySum = densitySum.add(row.parsedDensity, MATH_CTX)
                densityCount++
            }
        }

        val averageDensity = if (densityCount > 0) {
            densitySum.divide(BigDecimal(densityCount), MATH_CTX)
        } else {
            null
        }

        return GrandTotals(
            totalSheets = totalSheets,
            totalSqFt = totalSqFt,
            totalWeightKg = totalWeightKg,
            averageDensity = averageDensity,
            totalRowCount = rows.size,
            invalidRowCount = invalidRows
        )
    }

    fun formatDecimal(value: BigDecimal?, decimals: Int = 2, emptyPlaceholder: String = "—"): String {
        if (value == null) return emptyPlaceholder
        val pattern = if (decimals <= 0) "#,##0" else "#,##0." + "0".repeat(decimals)
        val df = DecimalFormat(pattern, US_SYMBOLS).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        return df.format(value)
    }

    fun formatInteger(value: BigDecimal): String {
        val df = DecimalFormat("#,##0", US_SYMBOLS).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        return df.format(value)
    }
}
