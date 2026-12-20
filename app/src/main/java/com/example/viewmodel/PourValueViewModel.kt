package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.ComparisonSummary
import com.example.model.CurrencyOption
import com.example.model.DealAnalysis
import com.example.model.DisplayMetric
import com.example.model.DrinkDeal
import com.example.model.StandardDrinkStandard
import com.example.model.VolumePreset
import com.example.model.VolumeUnit
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DealEditorState(
    val isOpen: Boolean = false,
    val editingDealId: String? = null,
    val name: String = "",
    val abvInput: String = "",
    val countInput: String = "6",
    val volumeInput: String = "12",
    val volumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val priceInput: String = "",
    val category: BeverageCategory = BeverageCategory.BEER,
    val abvError: Boolean = false,
    val countError: Boolean = false,
    val volumeError: Boolean = false,
    val priceError: Boolean = false
) {
    fun withCategorySelected(newCategory: BeverageCategory): DealEditorState {
        if (category == newCategory) return this
        if (editingDealId != null) {
            return copy(category = newCategory)
        }
        val defaults = CommonPresets.defaultsFor(newCategory)
        return copy(
            category = newCategory,
            volumeUnit = defaults.defaultUnit,
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2),
            countError = false,
            volumeError = false
        )
    }

    fun buildDraftDeal(): DrinkDeal? {
        val abv = abvInput.toDoubleOrNull() ?: return null
        val count = countInput.toIntOrNull() ?: return null
        val vol = volumeInput.toDoubleOrNull() ?: return null
        val price = priceInput.toDoubleOrNull() ?: return null
        if (abv <= 0.0 || abv > 100.0 || count < 1 || vol <= 0.0 || price <= 0.0) return null
        return DrinkDeal(
            id = editingDealId ?: "draft",
            name = name.trim(),
            abvPercent = abv,
            containerCount = count,
            volumePerContainer = vol,
            volumeUnit = volumeUnit,
            totalPrice = price,
            category = category
        )
    }
}

data class QuickCalcState(
    val name: String = "",
    val abvInput: String = "",
    val countInput: String = "6",
    val volumeInput: String = "12",
    val volumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val priceInput: String = "",
    val category: BeverageCategory = BeverageCategory.BEER
) {
    fun withCategorySelected(newCategory: BeverageCategory): QuickCalcState {
        if (category == newCategory) return this
        val defaults = CommonPresets.defaultsFor(newCategory)
        return copy(
            category = newCategory,
            volumeUnit = defaults.defaultUnit,
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2)
        )
    }

    fun buildDraftDeal(): DrinkDeal? {
        val abv = abvInput.toDoubleOrNull() ?: return null
        val count = countInput.toIntOrNull() ?: return null
        val vol = volumeInput.toDoubleOrNull() ?: return null
        val price = priceInput.toDoubleOrNull() ?: return null
        if (abv <= 0.0 || abv > 100.0 || count < 1 || vol <= 0.0 || price <= 0.0) return null
        return DrinkDeal(
            id = "quick_calc",
            name = name.trim(),
            abvPercent = abv,
            containerCount = count,
            volumePerContainer = vol,
            volumeUnit = volumeUnit,
            totalPrice = price,
            category = category
        )
    }
}

data class PourValueUiState(
    val deals: List<DrinkDeal> = emptyList(),
    val comparison: ComparisonSummary = ComparisonSummary(
        rankedDeals = emptyList(),
        bestDeal = null,
        runnerUp = null,
        savingsPercentVsRunnerUp = 0.0,
        savingsPer12StdDrinksVsRunnerUp = 0.0,
        isTopTied = false
    ),
    val preferences: UserPreferences = UserPreferences(),
    val editorState: DealEditorState = DealEditorState(),
    val editorPreviewAnalysis: DealAnalysis? = null,
    val quickCalcState: QuickCalcState = QuickCalcState(),
    val quickCalcAnalysis: DealAnalysis? = null,
    val canUndo: Boolean = false
)

class PourValueViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepo = UserPreferencesRepository(application.applicationContext)

    private val dealsFlow = MutableStateFlow<List<DrinkDeal>>(emptyList())
    private val editorFlow = MutableStateFlow(DealEditorState())
    private val quickCalcFlow = MutableStateFlow(QuickCalcState())
    private val lastRemovedDealsFlow = MutableStateFlow<List<DrinkDeal>?>(null)

    val uiState: StateFlow<PourValueUiState> = combine(
        dealsFlow,
        preferencesRepo.preferencesFlow,
        editorFlow,
        quickCalcFlow,
        lastRemovedDealsFlow
    ) { deals, prefs, editor, quickCalc, lastRemoved ->
        val comparison = DealCalculator.compare(deals, prefs.standardDrinkStandard)
        val editorPreview = editor.buildDraftDeal()?.let {
            DealCalculator.analyze(it, prefs.standardDrinkStandard)
        }
        val quickAnalysis = quickCalc.buildDraftDeal()?.let {
            DealCalculator.analyze(it, prefs.standardDrinkStandard)
        }
        PourValueUiState(
            deals = deals,
            comparison = comparison,
            preferences = prefs,
            editorState = editor,
            editorPreviewAnalysis = editorPreview,
            quickCalcState = quickCalc,
            quickCalcAnalysis = quickAnalysis,
            canUndo = lastRemoved != null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PourValueUiState()
    )

    fun openAddDealSheet(preset: VolumePreset? = null) {
        val prefs = uiState.value.preferences
        val category = preset?.suggestedCategory ?: BeverageCategory.BEER
        val defaults = CommonPresets.defaultsFor(category)
        val defaultUnit = preset?.unit ?: prefs.defaultVolumeUnit
        val defaultVolume = preset?.let { DealCalculator.formatNumber(it.value, 2) }
            ?: when (defaultUnit) {
                defaults.defaultUnit -> DealCalculator.formatNumber(defaults.defaultVolume, 2)
                VolumeUnit.FL_OZ -> "12"
                VolumeUnit.ML -> "355"
                VolumeUnit.L -> "0.75"
            }
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = null,
            name = "",
            abvInput = "",
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = defaultVolume,
            volumeUnit = defaultUnit,
            priceInput = "",
            category = category
        )
    }

    fun openEditDealSheet(deal: DrinkDeal) {
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = deal.id,
            name = deal.name,
            abvInput = DealCalculator.formatNumber(deal.abvPercent, 2),
            countInput = deal.containerCount.toString(),
            volumeInput = DealCalculator.formatNumber(deal.volumePerContainer, 2),
            volumeUnit = deal.volumeUnit,
            priceInput = DealCalculator.formatNumber(deal.totalPrice, 2),
            category = deal.category
        )
    }

    fun openDuplicateDealSheet(deal: DrinkDeal) {
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = null,
            name = if (deal.name.isNotBlank()) "${deal.name} (Alt)" else "",
            abvInput = DealCalculator.formatNumber(deal.abvPercent, 2),
            countInput = deal.containerCount.toString(),
            volumeInput = DealCalculator.formatNumber(deal.volumePerContainer, 2),
            volumeUnit = deal.volumeUnit,
            priceInput = DealCalculator.formatNumber(deal.totalPrice, 2),
            category = deal.category
        )
    }

    fun closeDealSheet() {
        editorFlow.update { it.copy(isOpen = false) }
    }

    fun updateEditorName(value: String) {
        editorFlow.update { it.copy(name = value.take(40)) }
    }

    fun updateEditorAbv(value: String) {
        editorFlow.update {
            it.copy(abvInput = sanitizeDecimalInput(value), abvError = false)
        }
    }

    fun updateEditorCount(value: String) {
        editorFlow.update {
            it.copy(countInput = sanitizeIntegerInput(value), countError = false)
        }
    }

    fun updateEditorVolume(value: String) {
        editorFlow.update {
            it.copy(volumeInput = sanitizeDecimalInput(value), volumeError = false)
        }
    }

    fun updateEditorVolumeUnit(unit: VolumeUnit) {
        editorFlow.update { it.copy(volumeUnit = unit) }
    }

    fun updateEditorPrice(value: String) {
        editorFlow.update {
            it.copy(priceInput = sanitizeDecimalInput(value), priceError = false)
        }
    }

    fun updateEditorCategory(category: BeverageCategory) {
        editorFlow.update { it.withCategorySelected(category) }
    }

    fun applyEditorVolumePreset(preset: VolumePreset) {
        editorFlow.update {
            it.copy(
                volumeInput = DealCalculator.formatNumber(preset.value, 2),
                volumeUnit = preset.unit,
                volumeError = false
            )
        }
    }

    fun saveEditorDeal(): Boolean {
        val current = editorFlow.value
        val abv = current.abvInput.toDoubleOrNull()
        val count = current.countInput.toIntOrNull()
        val volume = current.volumeInput.toDoubleOrNull()
        val price = current.priceInput.toDoubleOrNull()

        val abvInvalid = abv == null || abv <= 0.0 || abv > 100.0
        val countInvalid = count == null || count < 1
        val volumeInvalid = volume == null || volume <= 0.0
        val priceInvalid = price == null || price <= 0.0

        if (abvInvalid || countInvalid || volumeInvalid || priceInvalid) {
            editorFlow.update {
                it.copy(
                    abvError = abvInvalid,
                    countError = countInvalid,
                    volumeError = volumeInvalid,
                    priceError = priceInvalid
                )
            }
            return false
        }

        val deal = DrinkDeal(
            id = current.editingDealId ?: UUID.randomUUID().toString(),
            name = current.name.trim(),
            abvPercent = abv!!,
            containerCount = count!!,
            volumePerContainer = volume!!,
            volumeUnit = current.volumeUnit,
            totalPrice = price!!,
            category = current.category
        )

        dealsFlow.update { list ->
            if (current.editingDealId != null) {
                list.map { if (it.id == current.editingDealId) deal else it }
            } else {
                list + deal
            }
        }
        lastRemovedDealsFlow.value = null
        editorFlow.update { it.copy(isOpen = false) }
        return true
    }

    fun deleteDeal(dealId: String) {
        val current = dealsFlow.value
        if (current.none { it.id == dealId }) return
        lastRemovedDealsFlow.value = current
        dealsFlow.value = current.filterNot { it.id == dealId }
    }

    fun clearAllDeals() {
        val current = dealsFlow.value
        if (current.isEmpty()) return
        lastRemovedDealsFlow.value = current
        dealsFlow.value = emptyList()
    }

    fun undoLastRemoval() {
        val previous = lastRemovedDealsFlow.value ?: return
        dealsFlow.value = previous
        lastRemovedDealsFlow.value = null
    }

    // Quick Calculator actions
    fun updateQuickName(value: String) {
        quickCalcFlow.update { it.copy(name = value.take(40)) }
    }

    fun updateQuickAbv(value: String) {
        quickCalcFlow.update { it.copy(abvInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickCount(value: String) {
        quickCalcFlow.update { it.copy(countInput = sanitizeIntegerInput(value)) }
    }

    fun updateQuickVolume(value: String) {
        quickCalcFlow.update { it.copy(volumeInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickVolumeUnit(unit: VolumeUnit) {
        quickCalcFlow.update { it.copy(volumeUnit = unit) }
    }

    fun updateQuickPrice(value: String) {
        quickCalcFlow.update { it.copy(priceInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickCategory(category: BeverageCategory) {
        quickCalcFlow.update { it.withCategorySelected(category) }
    }

    fun applyQuickVolumePreset(preset: VolumePreset) {
        quickCalcFlow.update {
            it.copy(
                volumeInput = DealCalculator.formatNumber(preset.value, 2),
                volumeUnit = preset.unit
            )
        }
    }

    fun resetQuickCalc() {
        val defaultUnit = uiState.value.preferences.defaultVolumeUnit
        val defaultVol = when (defaultUnit) {
            VolumeUnit.FL_OZ -> "12"
            VolumeUnit.ML -> "355"
            VolumeUnit.L -> "0.75"
        }
        quickCalcFlow.value = QuickCalcState(
            volumeInput = defaultVol,
            volumeUnit = defaultUnit
        )
    }

    fun addQuickCalcToCompare(): Boolean {
        val draft = quickCalcFlow.value.buildDraftDeal() ?: return false
        val newDeal = draft.copy(id = UUID.randomUUID().toString())
        dealsFlow.update { it + newDeal }
        lastRemovedDealsFlow.value = null
        return true
    }

    // Preferences actions
    fun setDefaultVolumeUnit(unit: VolumeUnit) {
        viewModelScope.launch {
            preferencesRepo.setDefaultVolumeUnit(unit)
        }
    }

    fun cycleDefaultVolumeUnit() {
        val current = uiState.value.preferences.defaultVolumeUnit
        val next = when (current) {
            VolumeUnit.FL_OZ -> VolumeUnit.ML
            VolumeUnit.ML -> VolumeUnit.L
            VolumeUnit.L -> VolumeUnit.FL_OZ
        }
        setDefaultVolumeUnit(next)
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            preferencesRepo.setCurrency(currency)
        }
    }

    fun setStandardDrinkStandard(standard: StandardDrinkStandard) {
        viewModelScope.launch {
            preferencesRepo.setStandardDrinkStandard(standard)
        }
    }

    fun setDisplayMetric(metric: DisplayMetric) {
        viewModelScope.launch {
            preferencesRepo.setDisplayMetric(metric)
        }
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val cleaned = raw.filter { it.isDigit() || it == '.' }
        val firstDot = cleaned.indexOf('.')
        val singleDot = if (firstDot >= 0) {
            cleaned.substring(0, firstDot + 1) +
                cleaned.substring(firstDot + 1).replace(".", "")
        } else {
            cleaned
        }
        return singleDot.take(8)
    }

    private fun sanitizeIntegerInput(raw: String): String {
        return raw.filter { it.isDigit() }.take(4)
    }
}
