package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DensityPreset
import com.example.model.STANDARD_DENSITY_PRESETS
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.ExcelGreen
import com.example.ui.theme.ExcelGreenContainer
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PdfCrimson
import com.example.ui.theme.PdfCrimsonContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SignalRedBorder
import com.example.ui.theme.SignalRedContainer
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.TableGridBorder

/**
 * Top industrial header banner with blueprint drafting grid texture and live row badge.
 */
@Composable
fun IndustrialTopHeader(
    rowCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(BlueprintNavy, CobaltDark, CobaltPrimary)
                )
            )
            .drawBehind {
                // Subtle architectural blueprint grid texture
                val step = 28.dp.toPx()
                val lineColor = Color.White.copy(alpha = 0.06f)
                var x = 0f
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.header_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
            ) {
                Text(
                    text = stringResource(R.string.rows_count_badge, rowCount),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Quick-select density presets card supporting all 9 industrial WPC/PVC values.
 */
@Composable
fun DensityPresetsCard(
    activeRowSerial: Int?,
    activeRowDensityText: String?,
    applyToAll: Boolean,
    onToggleApplyToAll: () -> Unit,
    onSelectPreset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, TableGridBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.density_presets_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = BlueprintNavy
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = IceBlueContainer
                    ) {
                        Text(
                            text = if (applyToAll) {
                                stringResource(R.string.density_target_all)
                            } else {
                                stringResource(R.string.density_target_row, activeRowSerial ?: 1)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CobaltPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Touch-friendly "Apply to all" toggle pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (applyToAll) CobaltPrimary else IceBlueContainer,
                    border = BorderStroke(1.dp, if (applyToAll) CobaltPrimary else TableGridBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onToggleApplyToAll)
                        .testTag("toggle_apply_all_density")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = if (applyToAll) PureWhite else CobaltPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.density_apply_all_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (applyToAll) PureWhite else BlueprintNavy
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                STANDARD_DENSITY_PRESETS.forEach { preset ->
                    val isSelected = !applyToAll && matchesDensity(activeRowDensityText, preset.valueText)
                    DensityPresetChip(
                        preset = preset,
                        isSelected = isSelected,
                        onClick = { onSelectPreset(preset.valueText) }
                    )
                }
            }
        }
    }
}

private fun matchesDensity(currentText: String?, presetText: String): Boolean {
    val current = currentText?.toBigDecimalOrNull() ?: return false
    val preset = presetText.toBigDecimalOrNull() ?: return false
    return current.compareTo(preset) == 0
}

@Composable
private fun DensityPresetChip(
    preset: DensityPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) CobaltPrimary else PureWhite,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) CobaltPrimary else TableGridBorder
        ),
        shadowElevation = if (isSelected) 2.dp else 0.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("density_preset_${preset.valueText.replace('.', '_')}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = preset.valueText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isSelected) PureWhite else SlateInk
            )
            Text(
                text = preset.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else SlateSecondary
            )
        }
    }
}

/**
 * Primary action bar featuring the large "+ Add Row" CTA alongside Export PDF, Export Excel, Print, and Clear All.
 */
@Composable
fun CalculatorActionToolbar(
    onAddRow: () -> Unit,
    onClearAll: () -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onPrint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Large, high-visibility "+ Add Row" button
            Button(
                onClick = onAddRow,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = PureWhite
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1.35f)
                    .heightIn(min = 50.dp)
                    .testTag("add_row_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_row),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_add_row),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = onClearAll,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SignalRedBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = SignalRed
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(0.95f)
                    .heightIn(min = 50.dp)
                    .testTag("clear_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = stringResource(R.string.cd_clear_all),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_clear_all),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Secondary Export & Print bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExportUtilityButton(
                label = stringResource(R.string.action_export_pdf),
                contentDescription = stringResource(R.string.cd_export_pdf),
                icon = Icons.Rounded.PictureAsPdf,
                iconTint = PdfCrimson,
                iconBg = PdfCrimsonContainer,
                testTag = "export_pdf_button",
                onClick = onExportPdf,
                modifier = Modifier.weight(1f)
            )
            ExportUtilityButton(
                label = stringResource(R.string.action_export_excel),
                contentDescription = stringResource(R.string.cd_export_excel),
                icon = Icons.Rounded.TableChart,
                iconTint = ExcelGreen,
                iconBg = ExcelGreenContainer,
                testTag = "export_excel_button",
                onClick = onExportExcel,
                modifier = Modifier.weight(1f)
            )
            ExportUtilityButton(
                label = stringResource(R.string.action_print),
                contentDescription = stringResource(R.string.cd_print),
                icon = Icons.Rounded.Print,
                iconTint = CobaltPrimary,
                iconBg = IceBlueContainer,
                testTag = "print_button",
                onClick = onPrint,
                modifier = Modifier.weight(0.82f)
            )
        }
    }
}

@Composable
private fun ExportUtilityButton(
    label: String,
    contentDescription: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, TableGridBorder),
        shadowElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = BlueprintNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Live validation feedback bar that slides smoothly into view when invalid/negative input occurs.
 */
@Composable
fun LiveValidationBanner(
    message: String?,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("live_validation_banner"),
            shape = RoundedCornerShape(12.dp),
            color = SignalRedContainer,
            border = BorderStroke(1.dp, SignalRedBorder)
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = stringResource(R.string.cd_validation_warning),
                    tint = SignalRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SignalRed,
                    modifier = Modifier.weight(1f)
                )
                if (canDismiss) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_dismiss_alert),
                            tint = SignalRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
