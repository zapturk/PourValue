package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.cd_best_deal_trophy
import pourvalue.shared.generated.resources.cd_hero_illustration
import pourvalue.shared.generated.resources.compare_action_delete
import pourvalue.shared.generated.resources.compare_action_duplicate
import pourvalue.shared.generated.resources.compare_action_edit
import pourvalue.shared.generated.resources.compare_action_remove_favorite
import pourvalue.shared.generated.resources.compare_action_save_favorite
import pourvalue.shared.generated.resources.compare_add_another_hint
import pourvalue.shared.generated.resources.compare_add_first_deal
import pourvalue.shared.generated.resources.compare_clear_all
import pourvalue.shared.generated.resources.compare_empty_body
import pourvalue.shared.generated.resources.compare_empty_title
import pourvalue.shared.generated.resources.compare_quick_start
import pourvalue.shared.generated.resources.compare_ranked_header
import pourvalue.shared.generated.resources.compare_saved_header
import pourvalue.shared.generated.resources.compare_subtitle
import pourvalue.shared.generated.resources.compare_tied_badge
import pourvalue.shared.generated.resources.compare_title
import pourvalue.shared.generated.resources.compare_winner_badge
import pourvalue.shared.generated.resources.label_per_can
import pourvalue.shared.generated.resources.label_pure_alcohol
import pourvalue.shared.generated.resources.label_std_drinks
import pourvalue.shared.generated.resources.metric_efficiency
import pourvalue.shared.generated.resources.metric_per_pure_unit
import pourvalue.shared.generated.resources.metric_per_std_drink
import pourvalue.shared.generated.resources.img_hero_banner_1797797310767
import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.ComparisonSummary
import com.example.model.CurrencyOption
import com.example.model.DisplayMetric
import com.example.model.DrinkDeal
import com.example.model.MeasurementSystem
import com.example.model.RankedDeal
import com.example.model.StandardDrinkStandard
import com.example.model.VolumePreset
import com.example.model.VolumeUnit
import com.example.ui.components.ComparisonChartCard
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatPrimaryMetric
import com.example.ui.theme.MonoCardMetricStyle
import com.example.ui.theme.MonoDetailStyle
import com.example.ui.theme.MonoHeroMetricStyle
import com.example.viewmodel.PourValueUiState

@Composable
fun CompareScreen(
    uiState: PourValueUiState,
    onAddDeal: (VolumePreset?) -> Unit,
    onEditDeal: (DrinkDeal) -> Unit,
    onDuplicateDeal: (DrinkDeal) -> Unit,
    onDeleteDeal: (String) -> Unit,
    onClearAll: () -> Unit,
    onToggleSaveFavorite: (DrinkDeal) -> Unit,
    onAddSavedDeal: (DrinkDeal) -> Unit,
    onDeleteSavedDeal: (String) -> Unit,
    onToggleMeasurementSystem: () -> Unit,
    onSelectMetric: (DisplayMetric) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val summary = uiState.comparison

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial top header bar
        CompareTopHeader(
            hasDeals = summary.rankedDeals.isNotEmpty(),
            measurementSystem = prefs.measurementSystem,
            onToggleMeasurementSystem = onToggleMeasurementSystem,
            onClearAll = onClearAll
        )

        if (summary.rankedDeals.isEmpty()) {
            EmptyCompareState(
                measurementSystem = prefs.measurementSystem,
                savedDeals = uiState.savedDeals,
                currency = prefs.currency,
                standard = prefs.standardDrinkStandard,
                onAddDeal = onAddDeal,
                onAddSavedDeal = onAddSavedDeal,
                onDeleteSavedDeal = onDeleteSavedDeal,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp
                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            WinnerHeroCard(
                                summary = summary,
                                currency = prefs.currency,
                                preferredUnit = prefs.defaultVolumeUnit,
                                displayMetric = prefs.displayMetric,
                                onAddAnother = { onAddDeal(null) }
                            )
                            MetricSelectorRow(
                                selected = prefs.displayMetric,
                                onSelect = onSelectMetric
                            )
                            ComparisonChartCard(
                                rankedDeals = summary.rankedDeals,
                                currency = prefs.currency,
                                preferredUnit = prefs.defaultVolumeUnit,
                                displayMetric = prefs.displayMetric
                            )
                            Spacer(modifier = Modifier.height(80.dp))
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (uiState.savedDeals.isNotEmpty()) {
                                item(key = "saved_baselines_expanded") {
                                    SavedBaselinesSection(
                                        savedDeals = uiState.savedDeals,
                                        currency = prefs.currency,
                                        standard = prefs.standardDrinkStandard,
                                        onAddSavedDeal = onAddSavedDeal,
                                        onDeleteSavedDeal = onDeleteSavedDeal
                                    )
                                }
                            }
                            item {
                                Text(
                                    text = "${stringResource(Res.string.compare_ranked_header)} (${summary.rankedDeals.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(
                                items = summary.rankedDeals,
                                key = { it.analysis.deal.id }
                            ) { ranked ->
                                RankedDealCard(
                                    ranked = ranked,
                                    isSaved = uiState.isDealSaved(ranked.analysis.deal),
                                    bestDealLabel = summary.bestDeal
                                        ?.takeIf { !summary.isTopTied }
                                        ?.analysis
                                        ?.deal
                                        ?.let { DealCalculator.formatDisplayTitle(it) },
                                    currency = prefs.currency,
                                    preferredUnit = prefs.defaultVolumeUnit,
                                    displayMetric = prefs.displayMetric,
                                    onToggleSave = { onToggleSaveFavorite(ranked.analysis.deal) },
                                    onEdit = { onEditDeal(ranked.analysis.deal) },
                                    onDuplicate = { onDuplicateDeal(ranked.analysis.deal) },
                                    onDelete = { onDeleteDeal(ranked.analysis.deal.id) }
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item(key = "winner_hero") {
                                WinnerHeroCard(
                                    summary = summary,
                                    currency = prefs.currency,
                                    preferredUnit = prefs.defaultVolumeUnit,
                                    displayMetric = prefs.displayMetric,
                                    onAddAnother = { onAddDeal(null) }
                                )
                            }

                            item(key = "metric_selector") {
                                MetricSelectorRow(
                                    selected = prefs.displayMetric,
                                    onSelect = onSelectMetric
                                )
                            }

                            if (summary.rankedDeals.size >= 2) {
                                item(key = "comparison_chart") {
                                    ComparisonChartCard(
                                        rankedDeals = summary.rankedDeals,
                                        currency = prefs.currency,
                                        preferredUnit = prefs.defaultVolumeUnit,
                                        displayMetric = prefs.displayMetric
                                    )
                                }
                            }

                            if (uiState.savedDeals.isNotEmpty()) {
                                item(key = "saved_baselines") {
                                    SavedBaselinesSection(
                                        savedDeals = uiState.savedDeals,
                                        currency = prefs.currency,
                                        standard = prefs.standardDrinkStandard,
                                        onAddSavedDeal = onAddSavedDeal,
                                        onDeleteSavedDeal = onDeleteSavedDeal
                                    )
                                }
                            }

                            item(key = "ranked_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${stringResource(Res.string.compare_ranked_header)} (${summary.rankedDeals.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = prefs.standardDrinkStandard.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(
                                items = summary.rankedDeals,
                                key = { it.analysis.deal.id }
                            ) { ranked ->
                                RankedDealCard(
                                    ranked = ranked,
                                    isSaved = uiState.isDealSaved(ranked.analysis.deal),
                                    bestDealLabel = summary.bestDeal
                                        ?.takeIf { !summary.isTopTied }
                                        ?.analysis
                                        ?.deal
                                        ?.let { DealCalculator.formatDisplayTitle(it) },
                                    currency = prefs.currency,
                                    preferredUnit = prefs.defaultVolumeUnit,
                                    displayMetric = prefs.displayMetric,
                                    onToggleSave = { onToggleSaveFavorite(ranked.analysis.deal) },
                                    onEdit = { onEditDeal(ranked.analysis.deal) },
                                    onDuplicate = { onDuplicateDeal(ranked.analysis.deal) },
                                    onDelete = { onDeleteDeal(ranked.analysis.deal.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareTopHeader(
    hasDeals: Boolean,
    measurementSystem: MeasurementSystem,
    onToggleMeasurementSystem: () -> Unit,
    onClearAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(Res.string.compare_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(Res.string.compare_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleMeasurementSystem,
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("unit_cycle_button")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = measurementSystem.shortLabel,
                        style = MonoDetailStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (hasDeals) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_all_deals_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(Res.string.compare_clear_all),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedBaselinesSection(
    savedDeals: List<DrinkDeal>,
    currency: CurrencyOption,
    standard: StandardDrinkStandard,
    onAddSavedDeal: (DrinkDeal) -> Unit,
    onDeleteSavedDeal: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(Res.string.compare_saved_header),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            savedDeals.forEach { saved ->
                val analysis = DealCalculator.analyze(saved, standard)
                val costText = analysis?.let {
                    DealCalculator.formatMoney(it.pricePerStandardDrink, currency) + "/drink"
                }
                Surface(
                    onClick = { onAddSavedDeal(saved) },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("saved_deal_chip_${saved.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = DealCalculator.formatDisplayTitle(saved),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (costText != null) {
                                Text(
                                    text = costText,
                                    style = MonoDetailStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteSavedDeal(saved.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(Res.string.compare_action_remove_favorite),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCompareState(
    measurementSystem: MeasurementSystem,
    savedDeals: List<DrinkDeal>,
    currency: CurrencyOption,
    standard: StandardDrinkStandard,
    onAddDeal: (VolumePreset?) -> Unit,
    onAddSavedDeal: (DrinkDeal) -> Unit,
    onDeleteSavedDeal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Illustrated editorial hero card
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.img_hero_banner_1797797310767),
                            contentDescription = stringResource(Res.string.cd_hero_illustration),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
                                        ),
                                        startY = 200f
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.compare_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(Res.string.compare_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onAddDeal(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("empty_add_first_deal_button"),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.compare_add_first_deal),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            if (savedDeals.isNotEmpty()) {
                SavedBaselinesSection(
                    savedDeals = savedDeals,
                    currency = currency,
                    standard = standard,
                    onAddSavedDeal = onAddSavedDeal,
                    onDeleteSavedDeal = onDeleteSavedDeal
                )
            }

            // Quick-start container templates (pre-fills only container size, zero fake prices!)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.compare_quick_start),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val quickTemplates = if (measurementSystem == MeasurementSystem.METRIC) {
                    listOf(
                        VolumePreset("330 mL", 330.0, VolumeUnit.ML, BeverageCategory.BEER),
                        VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.BEER),
                        VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.WINE),
                        VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.SPIRITS)
                    )
                } else {
                    listOf(
                        CommonPresets.containerVolumes[0], // 12 fl oz
                        CommonPresets.containerVolumes[1], // 16 fl oz
                        CommonPresets.containerVolumes[5], // 750 mL
                        CommonPresets.containerVolumes[6]  // 1.75 L
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickTemplates.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { preset ->
                                Surface(
                                    onClick = { onAddDeal(preset) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_start_${preset.label.replace(" ", "_")}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 14.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIcon(preset.suggestedCategory),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = preset.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = preset.suggestedCategory.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun WinnerHeroCard(
    summary: ComparisonSummary,
    currency: CurrencyOption,
    preferredUnit: VolumeUnit,
    displayMetric: DisplayMetric,
    onAddAnother: () -> Unit
) {
    val winner = summary.bestDeal ?: return
    val deal = winner.analysis.deal

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("winner_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = stringResource(Res.string.cd_best_deal_trophy),
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (summary.isTopTied) {
                                stringResource(Res.string.compare_tied_badge)
                            } else {
                                stringResource(Res.string.compare_winner_badge)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                }

                if (summary.runnerUp != null && summary.savingsPercentVsRunnerUp >= 0.5) {
                    val runnerUpPillLabel = summary.runnerUp.analysis.deal.name
                        .trim()
                        .ifBlank { "#2" }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "Saves ${DealCalculator.formatFixed(summary.savingsPercentVsRunnerUp, 0)}% vs $runnerUpPillLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = DealCalculator.formatDisplayTitle(deal),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = formatPrimaryMetric(
                    ranked = winner,
                    currency = currency,
                    preferredUnit = preferredUnit,
                    displayMetric = displayMetric
                ),
                style = MonoHeroMetricStyle,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Text(
                text = DealCalculator.formatSpecLine(deal, currency),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
            )

            if (summary.runnerUp != null && summary.savingsPer12StdDrinksVsRunnerUp >= 0.05) {
                val runnerUpLabel = DealCalculator.formatDisplayTitle(summary.runnerUp.analysis.deal)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalOffer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Saves ${DealCalculator.formatMoney(summary.savingsPer12StdDrinksVsRunnerUp, currency)} per 12 std drinks compared to $runnerUpLabel",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else if (summary.rankedDeals.size == 1) {
                OutlinedButton(
                    onClick = onAddAnother,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_add_second_deal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.compare_add_another_hint),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricSelectorRow(
    selected: DisplayMetric,
    onSelect: (DisplayMetric) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DisplayMetric.entries.forEach { metric ->
            val isSelected = selected == metric
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(metric) },
                label = {
                    Text(
                        text = when (metric) {
                            DisplayMetric.PER_STANDARD_DRINK -> stringResource(Res.string.metric_per_std_drink)
                            DisplayMetric.PER_PURE_ALCOHOL -> stringResource(Res.string.metric_per_pure_unit)
                            DisplayMetric.PURE_ALCOHOL_PER_CURRENCY -> stringResource(Res.string.metric_efficiency)
                        }
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("metric_chip_${metric.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun RankedDealCard(
    ranked: RankedDeal,
    isSaved: Boolean,
    bestDealLabel: String?,
    currency: CurrencyOption,
    preferredUnit: VolumeUnit,
    displayMetric: DisplayMetric,
    onToggleSave: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val analysis = ranked.analysis
    val deal = analysis.deal
    val borderColor = if (ranked.isBestDeal) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(if (ranked.isBestDeal) 1.5.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ranked.isBestDeal) 2.dp else 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onEdit)
            .testTag("deal_card_${deal.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row: Rank pill + Title + Primary Metric
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ranked.isBestDeal) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Text(
                            text = "#${ranked.rank}",
                            style = MonoDetailStyle,
                            fontWeight = FontWeight.Bold,
                            color = if (ranked.isBestDeal) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(deal.category),
                                contentDescription = deal.category.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = DealCalculator.formatDisplayTitle(deal),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = DealCalculator.formatSpecLine(deal, currency),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatPrimaryMetric(
                            ranked = ranked,
                            currency = currency,
                            preferredUnit = preferredUnit,
                            displayMetric = displayMetric
                        ),
                        style = MonoCardMetricStyle,
                        color = if (ranked.isBestDeal) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    if (!ranked.isBestDeal && ranked.percentMoreExpensiveThanBest >= 0.5) {
                        Text(
                            text = "+${DealCalculator.formatFixed(ranked.percentMoreExpensiveThanBest, 0)}% costlier",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (ranked.isBestDeal) {
                        Text(
                            text = if (ranked.isTiedForBest) "Tied best value" else "Best value",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Break-even price callout for non-winners
            if (!ranked.isBestDeal && ranked.breakEvenTotalPrice < deal.totalPrice - 0.01) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Would need to be ${DealCalculator.formatMoney(ranked.breakEvenTotalPrice, currency)} total to match ${bestDealLabel ?: "#1 value"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Stats strip + action icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MiniStatColumn(
                        label = stringResource(Res.string.label_std_drinks),
                        value = DealCalculator.formatNumber(analysis.standardDrinks, 1)
                    )
                    MiniStatColumn(
                        label = stringResource(Res.string.label_pure_alcohol),
                        value = DealCalculator.formatPureAlcoholVolume(analysis, preferredUnit)
                    )
                    MiniStatColumn(
                        label = stringResource(Res.string.label_per_can),
                        value = DealCalculator.formatMoney(analysis.pricePerContainer, currency)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("save_favorite_deal_${deal.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = stringResource(
                                if (isSaved) Res.string.compare_action_remove_favorite
                                else Res.string.compare_action_save_favorite
                            ),
                            tint = if (isSaved) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("duplicate_deal_${deal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(Res.string.compare_action_duplicate),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_deal_${deal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(Res.string.compare_action_edit),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_deal_${deal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(Res.string.compare_action_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatColumn(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MonoDetailStyle,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
