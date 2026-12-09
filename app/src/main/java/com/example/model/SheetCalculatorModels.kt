package com.example.model

import java.math.BigDecimal

/**
 * Standard industrial WPC and PVC sheet density presets in g/cm³.
 * Covers low-density PVC foam boards (0.425–0.550), high-density WPC boards (0.600–0.700),
 * and rigid solid PVC sheets (1.400).
 */
data class DensityPreset(
    val valueText: String,
    val label: String
)

val STANDARD_DENSITY_PRESETS: List<DensityPreset> = listOf(
    DensityPreset("0.425", "Ultra Light"),
    DensityPreset("0.450", "Light Foam"),
    DensityPreset("0.475", "Soft Foam"),
    DensityPreset("0.500", "Standard"),
    DensityPreset("0.525", "Std Plus"),
    DensityPreset("0.550", "WPC Std"),
    DensityPreset("0.600", "High Density"),
    DensityPreset("0.700", "Heavy WPC"),
    DensityPreset("1.400", "Rigid PVC")
)

/**
 * Editable input columns for each calculator row.
 */
enum class SheetField(val displayName: String) {
    LENGTH("Length"),
    WIDTH("Width"),
    THICKNESS("Thickness"),
    DENSITY("Density"),
    QUANTITY("Quantity")
}

/**
 * Raw text state entered by the user for a single calculator row.
 */
data class SheetRowInput(
    val id: Long,
    val lengthText: String = "",
    val widthText: String = "",
    val thicknessText: String = "",
    val densityText: String = "",
    val quantityText: String = ""
) {
    fun valueFor(field: SheetField): String = when (field) {
        SheetField.LENGTH -> lengthText
        SheetField.WIDTH -> widthText
        SheetField.THICKNESS -> thicknessText
        SheetField.DENSITY -> densityText
        SheetField.QUANTITY -> quantityText
    }

    fun withField(field: SheetField, value: String): SheetRowInput = when (field) {
        SheetField.LENGTH -> copy(lengthText = value)
        SheetField.WIDTH -> copy(widthText = value)
        SheetField.THICKNESS -> copy(thicknessText = value)
        SheetField.DENSITY -> copy(densityText = value)
        SheetField.QUANTITY -> copy(quantityText = value)
    }

    val hasAnyInput: Boolean
        get() = lengthText.isNotBlank() ||
            widthText.isNotBlank() ||
            thicknessText.isNotBlank() ||
            densityText.isNotBlank() ||
            quantityText.isNotBlank()
}

/**
 * Per-field live validation errors for a row.
 * Null means the field is valid or empty.
 */
data class RowValidation(
    val lengthError: String? = null,
    val widthError: String? = null,
    val thicknessError: String? = null,
    val densityError: String? = null,
    val quantityError: String? = null
) {
    val hasErrors: Boolean
        get() = lengthError != null ||
            widthError != null ||
            thicknessError != null ||
            densityError != null ||
            quantityError != null

    fun errorFor(field: SheetField): String? = when (field) {
        SheetField.LENGTH -> lengthError
        SheetField.WIDTH -> widthError
        SheetField.THICKNESS -> thicknessError
        SheetField.DENSITY -> densityError
        SheetField.QUANTITY -> quantityError
    }

    fun firstErrorMessage(): String? = when {
        lengthError != null -> "Length: $lengthError"
        widthError != null -> "Width: $widthError"
        thicknessError != null -> "Thickness: $thicknessError"
        densityError != null -> "Density: $densityError"
        quantityError != null -> "Quantity: $quantityError"
        else -> null
    }
}

/**
 * Calculated row output paired with its source input and validation state.
 */
data class CalculatedSheetRow(
    val id: Long,
    val serialNumber: Int,
    val input: SheetRowInput,
    val sqFtPerSheet: BigDecimal? = null,
    val totalSqFt: BigDecimal? = null,
    val weightPerSheetKg: BigDecimal? = null,
    val totalWeightKg: BigDecimal? = null,
    val parsedDensity: BigDecimal? = null,
    val parsedQuantity: BigDecimal? = null,
    val validation: RowValidation = RowValidation()
)

/**
 * Aggregated totals displayed in the sticky footer summary and included in exports.
 */
data class GrandTotals(
    val totalSheets: BigDecimal = BigDecimal.ZERO,
    val totalSqFt: BigDecimal = BigDecimal.ZERO,
    val totalWeightKg: BigDecimal = BigDecimal.ZERO,
    val averageDensity: BigDecimal? = null,
    val totalRowCount: Int = 0,
    val invalidRowCount: Int = 0
)

/**
 * Immutable UI state for the WPC/PVC Sheet Weight Calculator screen.
 */
data class CalculatorUiState(
    val rows: List<CalculatedSheetRow> = emptyList(),
    val activeRowId: Long? = null,
    val applyPresetToAll: Boolean = false,
    val totals: GrandTotals = GrandTotals(),
    val transientInputAlert: String? = null,
    val showClearConfirmation: Boolean = false
) {
    val activeRowSerialNumber: Int?
        get() = rows.firstOrNull { it.id == activeRowId }?.serialNumber

    val activeRowDensityText: String?
        get() = rows.firstOrNull { it.id == activeRowId }?.input?.densityText

    val liveValidationMessage: String?
        get() {
            if (!transientInputAlert.isNullOrBlank()) return transientInputAlert
            val firstInvalid = rows.firstOrNull { it.validation.hasErrors } ?: return null
            val fieldMsg = firstInvalid.validation.firstErrorMessage() ?: return null
            return "Row #${firstInvalid.serialNumber} • $fieldMsg"
        }

    val hasAnyEnteredData: Boolean
        get() = rows.any { it.input.hasAnyInput }
}
