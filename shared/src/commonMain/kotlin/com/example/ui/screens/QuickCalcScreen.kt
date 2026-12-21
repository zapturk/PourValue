package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.action_add_to_compare
import pourvalue.shared.generated.resources.action_reset_fields
import pourvalue.shared.generated.resources.calc_empty_result
import pourvalue.shared.generated.resources.calc_subtitle
import pourvalue.shared.generated.resources.calc_title
import pourvalue.shared.generated.resources.field_abv
import pourvalue.shared.generated.resources.field_deal_name
import pourvalue.shared.generated.resources.field_deal_name_placeholder
import pourvalue.shared.generated.resources.field_pack_count
import pourvalue.shared.generated.resources.field_proof
import pourvalue.shared.generated.resources.field_strength_unit
import pourvalue.shared.generated.resources.field_total_price
import pourvalue.shared.generated.resources.field_unit
import pourvalue.shared.generated.resources.field_volume_each
import pourvalue.shared.generated.resources.label_cost_per_std_drink
import pourvalue.shared.generated.resources.label_per_can
import pourvalue.shared.generated.resources.label_pure_alcohol
import pourvalue.shared.generated.resources.label_std_drinks
import pourvalue.shared.generated.resources.label_total_volume
import pourvalue.shared.generated.resources.section_promo
import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.CurrencyOption
import com.example.model.DealAnalysis
import com.example.model.PromoDeal
import com.example.model.StrengthUnit
import com.example.model.VolumePreset
import com.example.model.VolumeUnit
import com.example.ui.components.categoryIcon
import com.example.ui.theme.MonoDetailStyle
import com.example.ui.theme.MonoHeroMetricStyle
import com.example.viewmodel.PourValueUiState

@Composable
fun QuickCalcScreen(
    uiState: PourValueUiState,
    onNameChange: (String) -> Unit,
    onAbvChange: (String) -> Unit,
    onStrengthUnitChange: (StrengthUnit) -> Unit,
    onCountChange: (String) -> Unit,
    onVolumeChange: (String) -> Unit,
    onUnitChange: (VolumeUnit) -> Unit,
    onPriceChange: (String) -> Unit,
    onPromoChange: (PromoDeal) -> Unit,
    onCategoryChange: (BeverageCategory) -> Unit,
    onApplyPreset: (VolumePreset) -> Unit,
    onAddToCompare: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = uiState.quickCalcState
    val analysis = uiState.quickCalcAnalysis
    val prefs = uiState.preferences
    val categoryDefaults = CommonPresets.defaultsFor(state.category)
    val commonSizes = categoryDefaults.commonSizesFor(state.volumeUnit)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 660.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.calc_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(Res.string.calc_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Live Breakdown Result Card
            LiveBreakdownCard(
                analysis = analysis,
                currency = prefs.currency,
                preferredUnit = state.volumeUnit,
                standardLabel = prefs.standardDrinkStandard.shortLabel
            )

            // Input Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BeverageCategory.entries.forEach { category ->
                            FilterChip(
                                selected = state.category == category,
                                onClick = { onCategoryChange(category) },
                                label = { Text(category.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(Res.string.field_deal_name)) },
                        placeholder = { Text(stringResource(Res.string.field_deal_name_placeholder)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isProof = state.strengthUnit == StrengthUnit.PROOF
                        OutlinedTextField(
                            value = state.abvInput,
                            onValueChange = onAbvChange,
                            label = {
                                Text(
                                    stringResource(
                                        if (isProof) Res.string.field_proof else Res.string.field_abv
                                    )
                                )
                            },
                            placeholder = {
                                Text(
                                    if (isProof) categoryDefaults.typicalProofPlaceholder
                                    else categoryDefaults.typicalAbvPlaceholder
                                )
                            },
                            suffix = { Text(if (isProof) "pf" else "%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_abv_input")
                        )

                        OutlinedTextField(
                            value = state.priceInput,
                            onValueChange = onPriceChange,
                            label = { Text(stringResource(Res.string.field_total_price)) },
                            prefix = { Text(prefs.currency.symbol) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_price_input")
                        )
                    }

                    // Strength unit toggle (ABV % vs Proof)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.field_strength_unit),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StrengthUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.strengthUnit == unit,
                                onClick = { onStrengthUnitChange(unit) },
                                label = { Text(unit.label) },
                                modifier = Modifier.testTag("quick_strength_${unit.name.lowercase()}")
                            )
                        }
                    }

                    // Sale / Promo chips
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(Res.string.section_promo),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PromoDeal.entries.forEach { promo ->
                                FilterChip(
                                    selected = state.promoDeal == promo,
                                    onClick = { onPromoChange(promo) },
                                    label = { Text(promo.label) },
                                    modifier = Modifier.testTag("quick_promo_${promo.name.lowercase()}")
                                )
                            }
                        }
                        if (state.promoDeal != PromoDeal.NONE) {
                            val baseCount = state.countInput.toIntOrNull()
                            val basePrice = state.priceInput.toDoubleOrNull()
                            if (baseCount != null && baseCount >= 1 && basePrice != null && basePrice > 0.0) {
                                val effCount = state.promoDeal.effectiveCount(baseCount)
                                val effPrice = state.promoDeal.effectivePrice(basePrice)
                                Text(
                                    text = "${state.promoDeal.label} → $effCount containers for ${DealCalculator.formatMoney(effPrice, prefs.currency)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = state.countInput,
                            onValueChange = onCountChange,
                            label = { Text(stringResource(Res.string.field_pack_count)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("quick_count_input")
                        )

                        OutlinedTextField(
                            value = state.volumeInput,
                            onValueChange = onVolumeChange,
                            label = { Text(stringResource(Res.string.field_volume_each)) },
                            suffix = { Text(state.volumeUnit.shortLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("quick_volume_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.field_unit),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        VolumeUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.volumeUnit == unit,
                                onClick = { onUnitChange(unit) },
                                label = { Text(unit.shortLabel) },
                                modifier = Modifier.testTag("quick_unit_${unit.name.lowercase()}")
                            )
                        }
                    }

                    // Quick Pack Counts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryDefaults.packCounts.forEach { count ->
                            FilterChip(
                                selected = state.countInput == count.toString(),
                                onClick = { onCountChange(count.toString()) },
                                label = { Text("${count}pk") }
                            )
                        }
                    }

                    // Common Sizes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        commonSizes.forEach { preset ->
                            val isSelected = state.volumeUnit == preset.unit &&
                                state.volumeInput.toDoubleOrNull() == preset.value
                            FilterChip(
                                selected = isSelected,
                                onClick = { onApplyPreset(preset) },
                                label = { Text(preset.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReset,
                            modifier = Modifier
                                .weight(0.38f)
                                .testTag("quick_reset_button"),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(Res.string.action_reset_fields))
                        }

                        Button(
                            onClick = onAddToCompare,
                            enabled = analysis != null,
                            modifier = Modifier
                                .weight(0.62f)
                                .testTag("quick_add_to_compare_button"),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(Res.string.action_add_to_compare))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LiveBreakdownCard(
    analysis: DealAnalysis?,
    currency: CurrencyOption,
    preferredUnit: VolumeUnit,
    standardLabel: String
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (analysis != null) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            1.dp,
            if (analysis != null) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_calc_result_card")
    ) {
        if (analysis == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Calculate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = stringResource(Res.string.calc_empty_result),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "${stringResource(Res.string.label_cost_per_std_drink)} ($standardLabel)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = DealCalculator.formatMoney(analysis.pricePerStandardDrink, currency),
                            style = MonoHeroMetricStyle,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(Res.string.label_std_drinks),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                        Text(
                            text = DealCalculator.formatNumber(analysis.standardDrinks, 1),
                            style = MonoHeroMetricStyle,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BreakdownCell(
                        label = stringResource(Res.string.label_pure_alcohol),
                        value = DealCalculator.formatPureAlcoholVolume(analysis, preferredUnit)
                    )
                    BreakdownCell(
                        label = stringResource(Res.string.label_total_volume),
                        value = DealCalculator.formatTotalVolume(analysis, preferredUnit)
                    )
                    BreakdownCell(
                        label = stringResource(Res.string.label_per_can),
                        value = DealCalculator.formatMoney(analysis.pricePerContainer, currency)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BreakdownCell(
                        label = "Per Pure fl oz",
                        value = DealCalculator.formatMoney(analysis.pricePerPureFlOz, currency)
                    )
                    BreakdownCell(
                        label = "Per 100 mL Alc",
                        value = DealCalculator.formatMoney(analysis.pricePer100MlPureAlcohol, currency)
                    )
                    BreakdownCell(
                        label = "Pure Ethanol",
                        value = "${DealCalculator.formatNumber(analysis.pureAlcoholGrams, 0)} g"
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownCell(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            style = MonoDetailStyle,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
