package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.export.SheetExcelExporter
import com.example.export.SheetPdfExporter
import com.example.export.SheetPrintAndShareHelper
import com.example.ui.components.CalculatorActionToolbar
import com.example.ui.components.DensityPresetsCard
import com.example.ui.components.IndustrialTopHeader
import com.example.ui.components.LiveValidationBanner
import com.example.ui.components.SheetSpreadsheetTable
import com.example.ui.components.StickyGrandTotalsBar
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.ExcelGreen
import com.example.ui.theme.PdfCrimson
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.SheetCalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ExportFormat { PDF, EXCEL }

@Composable
fun SheetCalculatorScreen(
    viewModel: SheetCalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val tableListState = rememberLazyListState()

    var pendingExportFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val pdfSavedMessage = stringResource(R.string.export_pdf_saved)
    val excelSavedMessage = stringResource(R.string.export_excel_saved)
    val sharePdfTitle = stringResource(R.string.share_chooser_pdf)
    val shareExcelTitle = stringResource(R.string.share_chooser_excel)
    val emptyExportWarning = stringResource(R.string.export_empty_warning)

    // Zero-permission Storage Access Framework launchers for PDF and Excel (.xlsx)
    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val rowsSnapshot = uiState.rows
        val totalsSnapshot = uiState.totals
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        SheetPdfExporter.exportToStream(rowsSnapshot, totalsSnapshot, out)
                    } ?: error("Unable to open destination file.")
                }
            }.onSuccess {
                snackbarHostState.showSnackbar(pdfSavedMessage)
            }.onFailure { err ->
                snackbarHostState.showSnackbar(
                    context.getString(R.string.export_error_generic, err.localizedMessage ?: "Unknown error")
                )
            }
        }
    }

    val saveExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val rowsSnapshot = uiState.rows
        val totalsSnapshot = uiState.totals
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        SheetExcelExporter.exportToStream(rowsSnapshot, totalsSnapshot, out)
                    } ?: error("Unable to open destination file.")
                }
            }.onSuccess {
                snackbarHostState.showSnackbar(excelSavedMessage)
            }.onFailure { err ->
                snackbarHostState.showSnackbar(
                    context.getString(R.string.export_error_generic, err.localizedMessage ?: "Unknown error")
                )
            }
        }
    }

    Scaffold(
        containerColor = CanvasWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IndustrialTopHeader(rowCount = uiState.rows.size)
        },
        bottomBar = {
            StickyGrandTotalsBar(totals = uiState.totals)
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasWhite)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val horizontalPad = if (maxWidth >= 720.dp) 24.dp else 12.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1160.dp)
                    .padding(horizontal = horizontalPad, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick-select density presets card
                DensityPresetsCard(
                    activeRowSerial = uiState.activeRowSerialNumber,
                    activeRowDensityText = uiState.activeRowDensityText,
                    applyToAll = uiState.applyPresetToAll,
                    onToggleApplyToAll = viewModel::toggleApplyPresetToAll,
                    onSelectPreset = viewModel::applyDensityPreset
                )

                // Action toolbar: + Add Row, Clear All, Export PDF, Export Excel, Print
                CalculatorActionToolbar(
                    onAddRow = {
                        viewModel.addRow()
                        scope.launch {
                            val targetIndex = uiState.rows.size
                            if (targetIndex > 0) {
                                tableListState.animateScrollToItem(targetIndex)
                            }
                        }
                    },
                    onClearAll = viewModel::requestClearAll,
                    onExportPdf = {
                        if (!uiState.hasAnyEnteredData) {
                            scope.launch { snackbarHostState.showSnackbar(emptyExportWarning) }
                        } else {
                            pendingExportFormat = ExportFormat.PDF
                        }
                    },
                    onExportExcel = {
                        if (!uiState.hasAnyEnteredData) {
                            scope.launch { snackbarHostState.showSnackbar(emptyExportWarning) }
                        } else {
                            pendingExportFormat = ExportFormat.EXCEL
                        }
                    },
                    onPrint = {
                        if (!uiState.hasAnyEnteredData) {
                            scope.launch { snackbarHostState.showSnackbar(emptyExportWarning) }
                        } else {
                            SheetPrintAndShareHelper.printReport(
                                context = context,
                                rows = uiState.rows,
                                totals = uiState.totals
                            )
                        }
                    }
                )

                // Live validation alert banner
                LiveValidationBanner(
                    message = uiState.liveValidationMessage,
                    canDismiss = uiState.transientInputAlert != null,
                    onDismiss = viewModel::dismissValidationAlert
                )

                // Spreadsheet-style table filling remaining vertical viewport cleanly
                SheetSpreadsheetTable(
                    rows = uiState.rows,
                    activeRowId = uiState.activeRowId,
                    listState = tableListState,
                    onSelectRow = viewModel::selectRow,
                    onFieldChange = viewModel::updateField,
                    onDeleteRow = viewModel::deleteRow,
                    onAddRow = {
                        viewModel.addRow()
                        scope.launch {
                            val targetIndex = uiState.rows.size
                            if (targetIndex > 0) {
                                tableListState.animateScrollToItem(targetIndex)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Clear All Confirmation Dialog
    if (uiState.showClearConfirmation) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearConfirmation,
            containerColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = stringResource(R.string.dialog_clear_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = BlueprintNavy
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_clear_message, uiState.rows.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmClearAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("confirm_clear_all_button")
                ) {
                    Text(text = stringResource(R.string.dialog_confirm_clear))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissClearConfirmation,
                    modifier = Modifier.testTag("cancel_clear_all_button")
                ) {
                    Text(
                        text = stringResource(R.string.dialog_cancel),
                        color = SlateSecondary
                    )
                }
            }
        )
    }

    // Export Choice Dialog (Save via SAF or Share via FileProvider)
    val format = pendingExportFormat
    if (format != null) {
        val isPdf = format == ExportFormat.PDF
        AlertDialog(
            onDismissRequest = { pendingExportFormat = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = if (isPdf) Icons.Rounded.PictureAsPdf else Icons.Rounded.TableChart,
                    contentDescription = null,
                    tint = if (isPdf) PdfCrimson else ExcelGreen,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = if (isPdf) {
                        stringResource(R.string.action_export_pdf)
                    } else {
                        stringResource(R.string.action_export_excel)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = BlueprintNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPdf) {
                            "Choose how to export your formatted A4 WPC/PVC Sheet Weight PDF report (${uiState.rows.size} rows)."
                        } else {
                            "Choose how to export your Excel (.xlsx) spreadsheet with live area and weight formulas (${uiState.rows.size} rows)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = {
                            pendingExportFormat = null
                            if (isPdf) {
                                savePdfLauncher.launch(
                                    SheetPrintAndShareHelper.timestampedFileName("WPC_Sheet_Report", "pdf")
                                )
                            } else {
                                saveExcelLauncher.launch(
                                    SheetPrintAndShareHelper.timestampedFileName("WPC_Sheet_Report", "xlsx")
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_save_to_device_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = if (isPdf) "Save PDF to Device" else "Save Excel (.xlsx) to Device")
                    }
                    OutlinedButton(
                        onClick = {
                            pendingExportFormat = null
                            val rowsSnapshot = uiState.rows
                            val totalsSnapshot = uiState.totals
                            scope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        if (isPdf) {
                                            SheetPrintAndShareHelper.writeTempExportAndShare(
                                                context = context,
                                                fileName = SheetPrintAndShareHelper.timestampedFileName("WPC_Sheet_Report", "pdf"),
                                                mimeType = "application/pdf",
                                                chooserTitle = sharePdfTitle
                                            ) { fos ->
                                                SheetPdfExporter.exportToStream(rowsSnapshot, totalsSnapshot, fos)
                                            }
                                        } else {
                                            SheetPrintAndShareHelper.writeTempExportAndShare(
                                                context = context,
                                                fileName = SheetPrintAndShareHelper.timestampedFileName("WPC_Sheet_Report", "xlsx"),
                                                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                                chooserTitle = shareExcelTitle
                                            ) { fos ->
                                                SheetExcelExporter.exportToStream(rowsSnapshot, totalsSnapshot, fos)
                                            }
                                        }
                                    }
                                }.onFailure { err ->
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.export_error_generic, err.localizedMessage ?: "Share failed")
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPdf) "Share PDF File" else "Share Excel File",
                            color = BlueprintNavy
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingExportFormat = null }) {
                    Text(text = stringResource(R.string.dialog_cancel), color = SlateSecondary)
                }
            }
        )
    }
}
