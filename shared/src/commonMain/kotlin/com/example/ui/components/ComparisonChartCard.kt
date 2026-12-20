package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.compare_breakdown_title
import com.example.domain.DealCalculator
import com.example.model.CurrencyOption
import com.example.model.DisplayMetric
import com.example.model.RankedDeal
import com.example.model.VolumeUnit
import com.example.ui.theme.MonoDetailStyle

@Composable
fun ComparisonChartCard(
    rankedDeals: List<RankedDeal>,
    currency: CurrencyOption,
    preferredUnit: VolumeUnit,
    displayMetric: DisplayMetric,
    modifier: Modifier = Modifier
) {
    if (rankedDeals.size < 2) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.compare_breakdown_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Higher bar = better value",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            rankedDeals.forEach { ranked ->
                val animatedRatio by animateFloatAsState(
                    targetValue = ranked.valueRatio.toFloat().coerceIn(0.08f, 1f),
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                    label = "value_bar_${ranked.analysis.deal.id}"
                )

                val metricValueText = formatPrimaryMetric(
                    ranked = ranked,
                    currency = currency,
                    preferredUnit = preferredUnit,
                    displayMetric = displayMetric
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${ranked.rank}  ${DealCalculator.formatDisplayTitle(ranked.analysis.deal)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (ranked.isBestDeal) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = metricValueText,
                            style = MonoDetailStyle,
                            color = if (ranked.isBestDeal) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedRatio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (ranked.isBestDeal) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

fun formatPrimaryMetric(
    ranked: RankedDeal,
    currency: CurrencyOption,
    preferredUnit: VolumeUnit,
    displayMetric: DisplayMetric
): String {
    val analysis = ranked.analysis
    return when (displayMetric) {
        DisplayMetric.PER_STANDARD_DRINK ->
            "${DealCalculator.formatMoney(analysis.pricePerStandardDrink, currency)} / drink"
        DisplayMetric.PER_PURE_ALCOHOL -> when (preferredUnit) {
            VolumeUnit.FL_OZ ->
                "${DealCalculator.formatMoney(analysis.pricePerPureFlOz, currency)} / pure oz"
            VolumeUnit.ML, VolumeUnit.L ->
                "${DealCalculator.formatMoney(analysis.pricePer100MlPureAlcohol, currency)} / 100mL alc"
        }
        DisplayMetric.PURE_ALCOHOL_PER_CURRENCY -> when (preferredUnit) {
            VolumeUnit.FL_OZ ->
                "${DealCalculator.formatFixed(analysis.pureAlcoholFlOzPerCurrency, 2)} oz / ${currency.symbol}"
            VolumeUnit.ML, VolumeUnit.L ->
                "${DealCalculator.formatFixed(analysis.pureAlcoholMlPerCurrency, 1)} mL / ${currency.symbol}"
        }
    }
}
