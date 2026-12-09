package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.CalculatorUiState
import com.example.model.SheetField
import com.example.model.SheetRowInput
import com.example.model.SheetWeightEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel managing live spreadsheet rows, active row selection, density presets,
 * real-time numeric validation, and instant grand totals.
 */
class SheetCalculatorViewModel : ViewModel() {

    private var nextRowId = 1L
    private val rawInputs = mutableListOf<SheetRowInput>()

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        val initialRow = createBlankRow()
        rawInputs.add(initialRow)
        rebuildState(activeRowId = initialRow.id, transientAlert = null)
    }

    private fun createBlankRow(): SheetRowInput {
        val id = nextRowId++
        return SheetRowInput(id = id)
    }

    fun selectRow(rowId: Long) {
        if (_uiState.value.activeRowId == rowId) return
        _uiState.update { it.copy(activeRowId = rowId) }
    }

    fun updateField(rowId: Long, field: SheetField, rawValue: String) {
        val index = rawInputs.indexOfFirst { it.id == rowId }
        if (index == -1) return

        val sanitizeResult = SheetWeightEngine.sanitizeInput(rawValue, field)
        val current = rawInputs[index]
        val updated = current.withField(field, sanitizeResult.sanitized)

        // If input didn't change and only an invalid character was rejected, surface the live alert
        if (updated == current && sanitizeResult.rejectedReason != null) {
            _uiState.update { state ->
                state.copy(
                    activeRowId = rowId,
                    transientInputAlert = "Row #${index + 1} (${field.displayName}): ${sanitizeResult.rejectedReason}"
                )
            }
            return
        }

        rawInputs[index] = updated
        val alert = sanitizeResult.rejectedReason?.let {
            "Row #${index + 1} (${field.displayName}): $it"
        }
        rebuildState(activeRowId = rowId, transientAlert = alert)
    }

    fun toggleApplyPresetToAll() {
        _uiState.update { it.copy(applyPresetToAll = !it.applyPresetToAll) }
    }

    fun applyDensityPreset(presetValueText: String) {
        if (rawInputs.isEmpty()) {
            val newRow = createBlankRow().copy(densityText = presetValueText)
            rawInputs.add(newRow)
            rebuildState(activeRowId = newRow.id, transientAlert = null)
            return
        }

        val currentState = _uiState.value
        if (currentState.applyPresetToAll) {
            for (i in rawInputs.indices) {
                rawInputs[i] = rawInputs[i].copy(densityText = presetValueText)
            }
            rebuildState(activeRowId = currentState.activeRowId ?: rawInputs.first().id, transientAlert = null)
        } else {
            val targetId = currentState.activeRowId ?: rawInputs.last().id
            val index = rawInputs.indexOfFirst { it.id == targetId }.takeIf { it >= 0 } ?: rawInputs.lastIndex
            rawInputs[index] = rawInputs[index].copy(densityText = presetValueText)
            rebuildState(activeRowId = rawInputs[index].id, transientAlert = null)
        }
    }

    fun addRow(): Long {
        val newRow = createBlankRow()
        rawInputs.add(newRow)
        rebuildState(activeRowId = newRow.id, transientAlert = null)
        return newRow.id
    }

    fun deleteRow(rowId: Long) {
        val index = rawInputs.indexOfFirst { it.id == rowId }
        if (index == -1) return
        rawInputs.removeAt(index)

        val nextActiveId = when {
            rawInputs.isEmpty() -> null
            _uiState.value.activeRowId != rowId -> _uiState.value.activeRowId
            index < rawInputs.size -> rawInputs[index].id
            else -> rawInputs.last().id
        }
        rebuildState(activeRowId = nextActiveId, transientAlert = null)
    }

    fun requestClearAll() {
        if (!_uiState.value.hasAnyEnteredData && rawInputs.size <= 1) {
            confirmClearAll()
        } else {
            _uiState.update { it.copy(showClearConfirmation = true) }
        }
    }

    fun dismissClearConfirmation() {
        _uiState.update { it.copy(showClearConfirmation = false) }
    }

    fun confirmClearAll() {
        rawInputs.clear()
        val freshRow = createBlankRow()
        rawInputs.add(freshRow)
        rebuildState(activeRowId = freshRow.id, transientAlert = null, showClearDialog = false)
    }

    fun dismissValidationAlert() {
        _uiState.update { it.copy(transientInputAlert = null) }
    }

    private fun rebuildState(
        activeRowId: Long?,
        transientAlert: String?,
        showClearDialog: Boolean = _uiState.value.showClearConfirmation
    ) {
        val calculatedRows = rawInputs.mapIndexed { idx, input ->
            SheetWeightEngine.calculateRow(serialNumber = idx + 1, input = input)
        }
        val totals = SheetWeightEngine.calculateGrandTotals(calculatedRows)
        _uiState.update { prev ->
            prev.copy(
                rows = calculatedRows,
                activeRowId = activeRowId,
                totals = totals,
                transientInputAlert = transientAlert,
                showClearConfirmation = showClearDialog
            )
        }
    }
}
