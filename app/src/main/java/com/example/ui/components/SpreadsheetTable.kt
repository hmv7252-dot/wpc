package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalculatedSheetRow
import com.example.model.SheetField
import com.example.model.SheetWeightEngine
import com.example.ui.theme.ActiveRowBorder
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.IceBlueSubtle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MonoInputTextStyle
import com.example.ui.theme.MonoOutputTextStyle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SignalRedBorder
import com.example.ui.theme.SignalRedContainer
import com.example.ui.theme.SlateHint
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.TableGridBorder

private object TableColumnWidths {
    val SR_NO = 56.dp
    val LENGTH = 92.dp
    val WIDTH = 92.dp
    val THICKNESS = 96.dp
    val DENSITY = 92.dp
    val QUANTITY = 92.dp
    val SQFT_PER_SHEET = 96.dp
    val TOTAL_SQFT = 100.dp
    val WEIGHT_PER_SHEET = 104.dp
    val TOTAL_WEIGHT = 112.dp
    val ACTION = 60.dp

    val TOTAL: Dp = SR_NO + LENGTH + WIDTH + THICKNESS + DENSITY + QUANTITY +
        SQFT_PER_SHEET + TOTAL_SQFT + WEIGHT_PER_SHEET + TOTAL_WEIGHT + ACTION
}

/**
 * Spreadsheet-style horizontally scrollable calculator table with pinned column headers
 * and virtualized LazyColumn rows for 60fps performance even with hundreds of rows.
 */
@Composable
fun SheetSpreadsheetTable(
    rows: List<CalculatedSheetRow>,
    activeRowId: Long?,
    listState: LazyListState,
    onSelectRow: (Long) -> Unit,
    onFieldChange: (Long, SheetField, String) -> Unit,
    onDeleteRow: (Long) -> Unit,
    onAddRow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calculator_table_card"),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, TableGridBorder)
    ) {
        if (rows.isEmpty()) {
            EmptyTableState(
                onAddRow = onAddRow,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Mobile horizontal scroll hint bar
                if (horizontalScrollState.maxValue > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IceBlueSubtle)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.scroll_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    HorizontalDivider(color = TableGridBorder, thickness = 1.dp)
                }

                // Single synchronized horizontalScroll container wrapping pinned header + virtualized LazyColumn
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(horizontalScrollState)
                ) {
                    Column(
                        modifier = Modifier
                            .width(TableColumnWidths.TOTAL)
                            .fillMaxHeight()
                    ) {
                        SpreadsheetHeaderRow()

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(
                                items = rows,
                                key = { it.id }
                            ) { row ->
                                SpreadsheetDataRow(
                                    row = row,
                                    isActive = row.id == activeRowId,
                                    onSelect = { onSelectRow(row.id) },
                                    onFieldChange = { field, text -> onFieldChange(row.id, field, text) },
                                    onDelete = { onDeleteRow(row.id) },
                                    modifier = Modifier.animateItem()
                                )
                                HorizontalDivider(color = TableGridBorder, thickness = 0.8.dp)
                            }

                            item(key = "table_footer_add_row") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = onAddRow,
                                        modifier = Modifier.testTag("inline_add_row_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.action_add_row),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CobaltPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpreadsheetHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BlueprintNavy)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell(stringResource(R.string.col_sr_no), TableColumnWidths.SR_NO, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_length), TableColumnWidths.LENGTH, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_width), TableColumnWidths.WIDTH, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_thickness), TableColumnWidths.THICKNESS, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_density), TableColumnWidths.DENSITY, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_quantity), TableColumnWidths.QUANTITY, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_sqft_per_sheet), TableColumnWidths.SQFT_PER_SHEET, TextAlign.End, isCalculated = true)
        HeaderCell(stringResource(R.string.col_total_sqft), TableColumnWidths.TOTAL_SQFT, TextAlign.End, isCalculated = true)
        HeaderCell(stringResource(R.string.col_weight_per_sheet), TableColumnWidths.WEIGHT_PER_SHEET, TextAlign.End, isCalculated = true)
        HeaderCell(stringResource(R.string.col_total_weight), TableColumnWidths.TOTAL_WEIGHT, TextAlign.End, isCalculated = true)
        HeaderCell(stringResource(R.string.col_action), TableColumnWidths.ACTION, TextAlign.Center)
    }
}

@Composable
private fun HeaderCell(
    text: String,
    width: Dp,
    textAlign: TextAlign,
    isCalculated: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            lineHeight = 13.sp
        ),
        color = if (isCalculated) Color(0xFF93C5FD) else PureWhite,
        textAlign = textAlign,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp)
    )
}

@Composable
private fun SpreadsheetDataRow(
    row: CalculatedSheetRow,
    isActive: Boolean,
    onSelect: () -> Unit,
    onFieldChange: (SheetField, String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowBg = when {
        row.validation.hasErrors -> SignalRedContainer.copy(alpha = 0.35f)
        isActive -> IceBlueContainer.copy(alpha = 0.45f)
        row.serialNumber % 2 == 0 -> IceBlueSubtle.copy(alpha = 0.65f)
        else -> PureWhite
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onSelect)
            .padding(vertical = 6.dp)
            .testTag("sheet_row_${row.serialNumber}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Sr. No.
        Box(
            modifier = Modifier
                .width(TableColumnWidths.SR_NO)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isActive) CobaltPrimary else IceBlueContainer,
                modifier = Modifier.size(width = 36.dp, height = 30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = row.serialNumber.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) PureWhite else BlueprintNavy
                    )
                }
            }
        }

        // 2. Length (Inches)
        NumericCellInput(
            value = row.input.lengthText,
            placeholder = stringResource(R.string.hint_length),
            isError = row.validation.lengthError != null,
            keyboardType = KeyboardType.Decimal,
            width = TableColumnWidths.LENGTH,
            testTag = "input_length_${row.serialNumber}",
            onFocus = onSelect,
            onValueChange = { onFieldChange(SheetField.LENGTH, it) }
        )

        // 3. Width (Inches)
        NumericCellInput(
            value = row.input.widthText,
            placeholder = stringResource(R.string.hint_width),
            isError = row.validation.widthError != null,
            keyboardType = KeyboardType.Decimal,
            width = TableColumnWidths.WIDTH,
            testTag = "input_width_${row.serialNumber}",
            onFocus = onSelect,
            onValueChange = { onFieldChange(SheetField.WIDTH, it) }
        )

        // 4. Thickness (mm)
        NumericCellInput(
            value = row.input.thicknessText,
            placeholder = stringResource(R.string.hint_thickness),
            isError = row.validation.thicknessError != null,
            keyboardType = KeyboardType.Decimal,
            width = TableColumnWidths.THICKNESS,
            testTag = "input_thickness_${row.serialNumber}",
            onFocus = onSelect,
            onValueChange = { onFieldChange(SheetField.THICKNESS, it) }
        )

        // 5. Density
        NumericCellInput(
            value = row.input.densityText,
            placeholder = stringResource(R.string.hint_density),
            isError = row.validation.densityError != null,
            keyboardType = KeyboardType.Decimal,
            width = TableColumnWidths.DENSITY,
            testTag = "input_density_${row.serialNumber}",
            onFocus = onSelect,
            onValueChange = { onFieldChange(SheetField.DENSITY, it) }
        )

        // 6. Quantity (Sheets)
        NumericCellInput(
            value = row.input.quantityText,
            placeholder = stringResource(R.string.hint_quantity),
            isError = row.validation.quantityError != null,
            keyboardType = KeyboardType.Number,
            width = TableColumnWidths.QUANTITY,
            testTag = "input_quantity_${row.serialNumber}",
            onFocus = onSelect,
            onValueChange = { onFieldChange(SheetField.QUANTITY, it) }
        )

        // 7. Square Feet / Sheet
        CalculatedValueCell(
            text = SheetWeightEngine.formatDecimal(row.sqFtPerSheet, 2),
            width = TableColumnWidths.SQFT_PER_SHEET,
            isEmphasized = false,
            testTag = "calc_sqft_sheet_${row.serialNumber}"
        )

        // 8. Total Square Feet
        CalculatedValueCell(
            text = SheetWeightEngine.formatDecimal(row.totalSqFt, 2),
            width = TableColumnWidths.TOTAL_SQFT,
            isEmphasized = false,
            testTag = "calc_total_sqft_${row.serialNumber}"
        )

        // 9. Weight / Sheet (kg)
        CalculatedValueCell(
            text = SheetWeightEngine.formatDecimal(row.weightPerSheetKg, 2),
            width = TableColumnWidths.WEIGHT_PER_SHEET,
            isEmphasized = false,
            testTag = "calc_weight_sheet_${row.serialNumber}"
        )

        // 10. Total Weight (kg)
        CalculatedValueCell(
            text = SheetWeightEngine.formatDecimal(row.totalWeightKg, 2),
            width = TableColumnWidths.TOTAL_WEIGHT,
            isEmphasized = true,
            testTag = "calc_total_weight_${row.serialNumber}"
        )

        // 11. Action (Delete)
        Box(
            modifier = Modifier.width(TableColumnWidths.ACTION),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_row_${row.serialNumber}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_row, row.serialNumber),
                    tint = SignalRed,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun NumericCellInput(
    value: String,
    placeholder: String,
    isError: Boolean,
    keyboardType: KeyboardType,
    width: Dp,
    testTag: String,
    onFocus: () -> Unit,
    onValueChange: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> SignalRed
        isFocused -> ActiveRowBorder
        else -> TableGridBorder
    }
    val fillColor = when {
        isError -> SignalRedContainer
        isFocused -> PureWhite
        else -> PureWhite
    }

    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MonoInputTextStyle.copy(
                color = if (isError) SignalRed else SlateInk,
                textAlign = TextAlign.End
            ),
            cursorBrush = SolidColor(if (isError) SignalRed else CobaltPrimary),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(fillColor)
                .border(
                    width = if (isFocused || isError) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .onFocusChanged { state ->
                    isFocused = state.isFocused
                    if (state.isFocused) onFocus()
                }
                .testTag(testTag),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MonoInputTextStyle,
                            color = SlateHint,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun CalculatedValueCell(
    text: String,
    width: Dp,
    isEmphasized: Boolean,
    testTag: String
) {
    val isComputed = text != "—"
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.CenterEnd
    ) {
        if (isEmphasized) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isComputed) IceBlueContainer else IceBlueSubtle,
                border = if (isComputed) BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.25f)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = text,
                    style = MonoOutputTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (isComputed) CobaltPrimary else SlateHint,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                )
            }
        } else {
            Text(
                text = text,
                style = MonoOutputTextStyle,
                color = if (isComputed) BlueprintNavy else SlateHint,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun EmptyTableState(
    onAddRow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = IceBlueContainer,
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.TableRows,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = BlueprintNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = SlateSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAddRow,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CobaltPrimary,
                contentColor = PureWhite
            ),
            modifier = Modifier.testTag("empty_add_row_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_add_row))
        }
    }
}
