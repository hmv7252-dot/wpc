package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GrandTotals
import com.example.model.SheetWeightEngine
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.BlueprintNavyElevated
import com.example.ui.theme.CobaltLight
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.MonoSummaryValueStyle
import com.example.ui.theme.PureWhite

/**
 * Sticky bottom grand totals dashboard that stays anchored above system navigation bars
 * and updates instantaneously on every input change.
 */
@Composable
fun StickyGrandTotalsBar(
    totals: GrandTotals,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sticky_grand_totals_bar"),
        color = BlueprintNavy,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Crisp industrial cobalt accent strip along top edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(CobaltPrimary)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryMetricTile(
                    label = stringResource(R.string.summary_total_sheets),
                    value = SheetWeightEngine.formatInteger(totals.totalSheets),
                    isPrimaryHighlight = false,
                    testTag = "total_sheets_value",
                    modifier = Modifier.weight(0.85f)
                )
                SummaryMetricTile(
                    label = stringResource(R.string.summary_total_sqft),
                    value = SheetWeightEngine.formatDecimal(totals.totalSqFt, 2),
                    isPrimaryHighlight = false,
                    testTag = "total_sqft_value",
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = stringResource(R.string.summary_total_weight),
                    value = SheetWeightEngine.formatDecimal(totals.totalWeightKg, 2),
                    isPrimaryHighlight = true,
                    testTag = "total_weight_value",
                    modifier = Modifier.weight(1.15f)
                )
                SummaryMetricTile(
                    label = stringResource(R.string.summary_avg_density),
                    value = SheetWeightEngine.formatDecimal(totals.averageDensity, 3, "0.000"),
                    isPrimaryHighlight = false,
                    testTag = "avg_density_value",
                    modifier = Modifier.weight(0.95f)
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    isPrimaryHighlight: Boolean,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (isPrimaryHighlight) CobaltPrimary else BlueprintNavyElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPrimaryHighlight) CobaltLight else Color.White.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (isPrimaryHighlight) Color.White.copy(alpha = 0.90f) else Color(0xFF94B8E0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MonoSummaryValueStyle,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
