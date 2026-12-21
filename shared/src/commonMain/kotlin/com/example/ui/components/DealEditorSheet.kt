package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Liquor
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.SportsBar
import androidx.compose.material.icons.outlined.WineBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.action_save_deal
import pourvalue.shared.generated.resources.action_update_deal
import pourvalue.shared.generated.resources.editor_close
import pourvalue.shared.generated.resources.editor_title_add
import pourvalue.shared.generated.resources.editor_title_edit
import pourvalue.shared.generated.resources.error_invalid_abv
import pourvalue.shared.generated.resources.error_invalid_count
import pourvalue.shared.generated.resources.error_invalid_price
import pourvalue.shared.generated.resources.error_invalid_proof
import pourvalue.shared.generated.resources.error_invalid_volume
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
import pourvalue.shared.generated.resources.section_promo
import pourvalue.shared.generated.resources.section_quick_count
import pourvalue.shared.generated.resources.section_quick_volume
import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.CurrencyOption
import com.example.model.DealAnalysis
import com.example.model.PromoDeal
import com.example.model.StrengthUnit
import com.example.model.VolumePreset
import com.example.model.VolumeUnit
import com.example.ui.theme.MonoCardMetricStyle
import com.example.ui.theme.MonoDetailStyle
import com.example.viewmodel.DealEditorState

fun categoryIcon(category: BeverageCategory): ImageVector = when (category) {
    BeverageCategory.BEER -> Icons.Outlined.SportsBar
    BeverageCategory.SELTZER -> Icons.Outlined.LocalDrink
    BeverageCategory.WINE -> Icons.Outlined.WineBar
    BeverageCategory.SPIRITS -> Icons.Outlined.Liquor
    BeverageCategory.OTHER -> Icons.Outlined.LocalBar
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealEditorSheet(
    state: DealEditorState,
    previewAnalysis: DealAnalysis?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onAbvChange: (String) -> Unit,
    onStrengthUnitChange: (StrengthUnit) -> Unit,
    onCountChange: (String) -> Unit,
    onVolumeChange: (String) -> Unit,
    onUnitChange: (VolumeUnit) -> Unit,
    onPriceChange: (String) -> Unit,
    onPromoChange: (PromoDeal) -> Unit,
    onCategoryChange: (BeverageCategory) -> Unit,
    onApplyVolumePreset: (VolumePreset) -> Unit,
    onSave: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categoryDefaults = CommonPresets.defaultsFor(state.category)
    val commonSizes = categoryDefaults.commonSizesFor(state.volumeUnit)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.editingDealId != null) {
                        stringResource(Res.string.editor_title_edit)
                    } else {
                        stringResource(Res.string.editor_title_add)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("editor_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(Res.string.editor_close)
                    )
                }
            }

            // Live math preview strip inside editor
            AnimatedVisibility(visible = previewAnalysis != null) {
                if (previewAnalysis != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(Res.string.label_cost_per_std_drink),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = DealCalculator.formatMoney(
                                        previewAnalysis.pricePerStandardDrink,
                                        currency
                                    ),
                                    style = MonoCardMetricStyle,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${DealCalculator.formatNumber(previewAnalysis.standardDrinks, 1)} std drinks",
                                    style = MonoDetailStyle,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${DealCalculator.formatPureAlcoholVolume(previewAnalysis, state.volumeUnit)} pure alc",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Drink category selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BeverageCategory.entries.forEach { category ->
                    val selected = state.category == category
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                    )
                }
            }

            // Optional label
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
                    .testTag("deal_name_input")
            )

            // ABV + Total Price row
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
                    isError = state.abvError,
                    supportingText = if (state.abvError) {
                        {
                            Text(
                                stringResource(
                                    if (isProof) Res.string.error_invalid_proof
                                    else Res.string.error_invalid_abv
                                )
                            )
                        }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deal_abv_input")
                )

                OutlinedTextField(
                    value = state.priceInput,
                    onValueChange = onPriceChange,
                    label = { Text(stringResource(Res.string.field_total_price)) },
                    prefix = { Text(currency.symbol) },
                    isError = state.priceError,
                    supportingText = if (state.priceError) {
                        { Text(stringResource(Res.string.error_invalid_price)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deal_price_input")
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
                        modifier = Modifier.testTag("editor_strength_${unit.name.lowercase()}")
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
                            modifier = Modifier.testTag("editor_promo_${promo.name.lowercase()}")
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
                            text = "${state.promoDeal.label} → $effCount containers for ${DealCalculator.formatMoney(effPrice, currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Pack Count + Volume Each row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.countInput,
                    onValueChange = onCountChange,
                    label = { Text(stringResource(Res.string.field_pack_count)) },
                    isError = state.countError,
                    supportingText = if (state.countError) {
                        { Text(stringResource(Res.string.error_invalid_count)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("deal_count_input")
                )

                OutlinedTextField(
                    value = state.volumeInput,
                    onValueChange = onVolumeChange,
                    label = { Text(stringResource(Res.string.field_volume_each)) },
                    suffix = { Text(state.volumeUnit.shortLabel) },
                    isError = state.volumeError,
                    supportingText = if (state.volumeError) {
                        { Text(stringResource(Res.string.error_invalid_volume)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("deal_volume_input")
                )
            }

            // Unit selector row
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
                        modifier = Modifier.testTag("editor_unit_${unit.name.lowercase()}")
                    )
                }
            }

            // Quick Pack Count chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(Res.string.section_quick_count),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryDefaults.packCounts.forEach { pack ->
                        FilterChip(
                            selected = state.countInput == pack.toString(),
                            onClick = { onCountChange(pack.toString()) },
                            label = { Text("${pack}pk") },
                            modifier = Modifier.testTag("editor_pack_$pack")
                        )
                    }
                }
            }

            // Quick Container Size presets
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(Res.string.section_quick_volume),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                            onClick = { onApplyVolumePreset(preset) },
                            label = { Text(preset.label) },
                            modifier = Modifier.testTag("editor_preset_${preset.label.replace(" ", "_")}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_deal_button"),
                contentPadding = PaddingValues(vertical = 15.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.editingDealId != null) {
                        stringResource(Res.string.action_update_deal)
                    } else {
                        stringResource(Res.string.action_save_deal)
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
