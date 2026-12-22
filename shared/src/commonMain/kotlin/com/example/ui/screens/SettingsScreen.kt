package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.settings_currency
import pourvalue.shared.generated.resources.settings_formula_title
import pourvalue.shared.generated.resources.settings_measurement_system
import pourvalue.shared.generated.resources.settings_measurement_system_hint
import pourvalue.shared.generated.resources.settings_responsible_note
import pourvalue.shared.generated.resources.settings_std_drink
import pourvalue.shared.generated.resources.settings_title
import com.example.data.UserPreferences
import com.example.domain.DealCalculator
import com.example.model.CurrencyOption
import com.example.model.MeasurementSystem
import com.example.model.StandardDrinkStandard
import com.example.ui.theme.MonoDetailStyle

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSelectMeasurementSystem: (MeasurementSystem) -> Unit,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onSelectStandardDrink: (StandardDrinkStandard) -> Unit,
    modifier: Modifier = Modifier
) {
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
            Text(
                text = stringResource(Res.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Measurement System
            SettingsCard(title = stringResource(Res.string.settings_measurement_system)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MeasurementSystem.entries.forEach { system ->
                        FilterChip(
                            selected = preferences.measurementSystem == system,
                            onClick = { onSelectMeasurementSystem(system) },
                            label = { Text(system.displayName) },
                            modifier = Modifier.testTag("settings_system_${system.name.lowercase()}")
                        )
                    }
                }
                Text(
                    text = stringResource(Res.string.settings_measurement_system_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Currency Symbol
            @OptIn(ExperimentalLayoutApi::class)
            SettingsCard(title = stringResource(Res.string.settings_currency)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyOption.entries.forEach { option ->
                        FilterChip(
                            selected = preferences.currency == option,
                            onClick = { onSelectCurrency(option) },
                            label = {
                                Text(
                                    text = "${option.symbol} ${option.code}",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.testTag("settings_currency_${option.code.lowercase()}")
                        )
                    }
                }
            }

            // Standard Drink Definition
            SettingsCard(title = stringResource(Res.string.settings_std_drink)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StandardDrinkStandard.entries.forEach { standard ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStandardDrink(standard) }
                                .padding(vertical = 6.dp)
                                .testTag("settings_standard_${standard.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = preferences.standardDrinkStandard == standard,
                                onClick = { onSelectStandardDrink(standard) }
                            )
                            Column {
                                Text(
                                    text = standard.shortLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = standard.fullLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Formula Transparency Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Functions,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(Res.string.settings_formula_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    val unitLabel = preferences.defaultVolumeUnit.shortLabel
                    val standardUnitText = DealCalculator.formatStandardUnitIn(
                        standard = preferences.standardDrinkStandard,
                        unit = preferences.defaultVolumeUnit
                    )
                    val formulaText = buildString {
                        appendLine("Total Volume = Count × Container Volume ($unitLabel)")
                        appendLine("Pure Alcohol = Total Volume × (ABV ÷ 100)")
                        appendLine("Standard Drinks = Pure Alcohol ($unitLabel) ÷ $standardUnitText")
                        appendLine("Cost per Std Drink = Total Price ÷ Standard Drinks")
                        appendLine()
                        append("Deals are always ranked by lowest cost per unit of pure alcohol, regardless of container size or packaging.")
                    }

                    Text(
                        text = formulaText,
                        style = MonoDetailStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Responsible note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(Res.string.settings_responsible_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}
