package com.example

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PreferencesStorage
import com.example.data.UserPreferencesRepository
import com.example.platform.PlatformBackHandler
import com.example.ui.components.DealEditorSheet
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.QuickCalcScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PourValueTheme
import com.example.viewmodel.PourValueViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import pourvalue.shared.generated.resources.Res
import pourvalue.shared.generated.resources.compare_add_deal
import pourvalue.shared.generated.resources.compare_snackbar_added
import pourvalue.shared.generated.resources.compare_snackbar_added_saved
import pourvalue.shared.generated.resources.compare_snackbar_cleared
import pourvalue.shared.generated.resources.compare_snackbar_deleted
import pourvalue.shared.generated.resources.compare_snackbar_saved
import pourvalue.shared.generated.resources.compare_snackbar_undo
import pourvalue.shared.generated.resources.compare_snackbar_unsaved
import pourvalue.shared.generated.resources.nav_calculator
import pourvalue.shared.generated.resources.nav_compare
import pourvalue.shared.generated.resources.nav_settings

private enum class AppDestination(
    val routeKey: String,
    val labelRes: StringResource,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    COMPARE(
        routeKey = "compare",
        labelRes = Res.string.nav_compare,
        selectedIcon = Icons.AutoMirrored.Filled.CompareArrows,
        unselectedIcon = Icons.AutoMirrored.Outlined.CompareArrows
    ),
    CALCULATOR(
        routeKey = "calculator",
        labelRes = Res.string.nav_calculator,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    ),
    SETTINGS(
        routeKey = "settings",
        labelRes = Res.string.nav_settings,
        selectedIcon = Icons.Filled.Tune,
        unselectedIcon = Icons.Outlined.Tune
    )
}

@Composable
fun PourValueRoot(preferencesStorage: PreferencesStorage) {
    val repository = remember(preferencesStorage) { UserPreferencesRepository(preferencesStorage) }
    val viewModel: PourValueViewModel = viewModel { PourValueViewModel(repository) }
    PourValueTheme {
        PourValueApp(viewModel = viewModel)
    }
}

@Composable
fun PourValueApp(viewModel: PourValueViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppDestination.COMPARE) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    PlatformBackHandler(enabled = currentTab != AppDestination.COMPARE) {
        currentTab = AppDestination.COMPARE
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 2.dp
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_${dest.routeKey}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentTab == AppDestination.COMPARE && uiState.deals.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openAddDealSheet() },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null
                            )
                        },
                        text = { Text(stringResource(Res.string.compare_add_deal)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_deal")
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.routeKey}")
                            )
                        }
                    }
                }

                when (currentTab) {
                    AppDestination.COMPARE -> CompareScreen(
                        uiState = uiState,
                        onAddDeal = { preset -> viewModel.openAddDealSheet(preset) },
                        onEditDeal = { deal -> viewModel.openEditDealSheet(deal) },
                        onDuplicateDeal = { deal -> viewModel.openDuplicateDealSheet(deal) },
                        onDeleteDeal = { dealId ->
                            viewModel.deleteDeal(dealId)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = getString(Res.string.compare_snackbar_deleted),
                                    actionLabel = getString(Res.string.compare_snackbar_undo),
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoLastRemoval()
                                }
                            }
                        },
                        onClearAll = {
                            viewModel.clearAllDeals()
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = getString(Res.string.compare_snackbar_cleared),
                                    actionLabel = getString(Res.string.compare_snackbar_undo),
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoLastRemoval()
                                }
                            }
                        },
                        onToggleSaveFavorite = { deal ->
                            val saved = viewModel.toggleSaveFavoriteDeal(deal)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = getString(
                                        if (saved) Res.string.compare_snackbar_saved
                                        else Res.string.compare_snackbar_unsaved
                                    ),
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        onAddSavedDeal = { savedDeal ->
                            viewModel.addSavedDealToCompare(savedDeal)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = getString(Res.string.compare_snackbar_added_saved),
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        onDeleteSavedDeal = viewModel::deleteSavedDeal,
                        onToggleMeasurementSystem = { viewModel.toggleMeasurementSystem() },
                        onSelectMetric = { metric -> viewModel.setDisplayMetric(metric) },
                        modifier = Modifier.weight(1f)
                    )

                    AppDestination.CALCULATOR -> QuickCalcScreen(
                        uiState = uiState,
                        onNameChange = viewModel::updateQuickName,
                        onAbvChange = viewModel::updateQuickAbv,
                        onStrengthUnitChange = viewModel::updateQuickStrengthUnit,
                        onCountChange = viewModel::updateQuickCount,
                        onVolumeChange = viewModel::updateQuickVolume,
                        onUnitChange = viewModel::updateQuickVolumeUnit,
                        onPriceChange = viewModel::updateQuickPrice,
                        onPromoChange = viewModel::updateQuickPromo,
                        onCategoryChange = viewModel::updateQuickCategory,
                        onApplyPreset = viewModel::applyQuickVolumePreset,
                        onAddToCompare = {
                            if (viewModel.addQuickCalcToCompare()) {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        message = getString(Res.string.compare_snackbar_added),
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                currentTab = AppDestination.COMPARE
                            }
                        },
                        onReset = viewModel::resetQuickCalc,
                        modifier = Modifier.weight(1f)
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        preferences = uiState.preferences,
                        onSelectMeasurementSystem = viewModel::setMeasurementSystem,
                        onSelectCurrency = viewModel::setCurrency,
                        onSelectStandardDrink = viewModel::setStandardDrinkStandard,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (uiState.editorState.isOpen) {
        DealEditorSheet(
            state = uiState.editorState,
            previewAnalysis = uiState.editorPreviewAnalysis,
            currency = uiState.preferences.currency,
            onDismiss = viewModel::closeDealSheet,
            onNameChange = viewModel::updateEditorName,
            onAbvChange = viewModel::updateEditorAbv,
            onStrengthUnitChange = viewModel::updateEditorStrengthUnit,
            onCountChange = viewModel::updateEditorCount,
            onVolumeChange = viewModel::updateEditorVolume,
            onUnitChange = viewModel::updateEditorVolumeUnit,
            onPriceChange = viewModel::updateEditorPrice,
            onPromoChange = viewModel::updateEditorPromo,
            onCategoryChange = viewModel::updateEditorCategory,
            onApplyVolumePreset = viewModel::applyEditorVolumePreset,
            onSave = { viewModel.saveEditorDeal() }
        )
    }
}
