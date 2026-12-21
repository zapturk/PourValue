package com.example.viewmodel

import androidx.lifecycle.ViewModel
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
import com.example.model.MeasurementSystem
import com.example.model.PromoDeal
import com.example.model.StandardDrinkStandard
import com.example.model.StrengthUnit
import com.example.model.VolumePreset
import com.example.model.VolumeUnit
import com.example.platform.randomDealId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DealEditorState(
    val isOpen: Boolean = false,
    val editingDealId: String? = null,
    val name: String = "",
    val abvInput: String = "",
    val strengthUnit: StrengthUnit = StrengthUnit.ABV,
    val countInput: String = "6",
    val volumeInput: String = "12",
    val volumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val priceInput: String = "",
    val promoDeal: PromoDeal = PromoDeal.NONE,
    val category: BeverageCategory = BeverageCategory.BEER,
    val abvError: Boolean = false,
    val countError: Boolean = false,
    val volumeError: Boolean = false,
    val priceError: Boolean = false
) {
    fun withCategorySelected(
        newCategory: BeverageCategory,
        system: MeasurementSystem = MeasurementSystem.US
    ): DealEditorState {
        if (category == newCategory) return this
        if (editingDealId != null) {
            return copy(category = newCategory)
        }
        val defaults = CommonPresets.defaultsFor(newCategory, system)
        val nextStrengthUnit = if (newCategory != BeverageCategory.SPIRITS && abvInput.isBlank()) {
            StrengthUnit.ABV
        } else {
            strengthUnit
        }
        return copy(
            category = newCategory,
            strengthUnit = nextStrengthUnit,
            volumeUnit = defaults.defaultUnit,
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2),
            countError = false,
            volumeError = false
        )
    }

    fun withStrengthUnit(newUnit: StrengthUnit): DealEditorState {
        if (strengthUnit == newUnit) return this
        val parsed = abvInput.toDoubleOrNull()
        val converted = if (parsed != null && parsed > 0.0) {
            when (newUnit) {
                StrengthUnit.PROOF -> DealCalculator.formatNumber(parsed * 2.0, 1)
                StrengthUnit.ABV -> DealCalculator.formatNumber(parsed / 2.0, 2)
            }
        } else {
            abvInput
        }
        return copy(
            strengthUnit = newUnit,
            abvInput = converted,
            abvError = false
        )
    }

    fun effectiveAbvPercent(): Double? {
        val raw = abvInput.toDoubleOrNull() ?: return null
        return when (strengthUnit) {
            StrengthUnit.ABV -> if (raw <= 0.0 || raw > 100.0) null else raw
            StrengthUnit.PROOF -> if (raw <= 0.0 || raw > 200.0) null else raw / 2.0
        }
    }

    fun buildDraftDeal(): DrinkDeal? {
        val abv = effectiveAbvPercent() ?: return null
        val baseCount = countInput.toIntOrNull() ?: return null
        val vol = volumeInput.toDoubleOrNull() ?: return null
        val basePrice = priceInput.toDoubleOrNull() ?: return null
        if (baseCount < 1 || vol <= 0.0 || basePrice <= 0.0) return null
        val effectiveCount = promoDeal.effectiveCount(baseCount)
        val effectivePrice = promoDeal.effectivePrice(basePrice)
        if (effectiveCount < 1 || effectivePrice <= 0.0) return null
        return DrinkDeal(
            id = editingDealId ?: "draft",
            name = name.trim(),
            abvPercent = abv,
            containerCount = effectiveCount,
            volumePerContainer = vol,
            volumeUnit = volumeUnit,
            totalPrice = effectivePrice,
            category = category
        )
    }
}

data class QuickCalcState(
    val name: String = "",
    val abvInput: String = "",
    val strengthUnit: StrengthUnit = StrengthUnit.ABV,
    val countInput: String = "6",
    val volumeInput: String = "12",
    val volumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val priceInput: String = "",
    val promoDeal: PromoDeal = PromoDeal.NONE,
    val category: BeverageCategory = BeverageCategory.BEER
) {
    fun withCategorySelected(
        newCategory: BeverageCategory,
        system: MeasurementSystem = MeasurementSystem.US
    ): QuickCalcState {
        if (category == newCategory) return this
        val defaults = CommonPresets.defaultsFor(newCategory, system)
        val nextStrengthUnit = if (newCategory != BeverageCategory.SPIRITS && abvInput.isBlank()) {
            StrengthUnit.ABV
        } else {
            strengthUnit
        }
        return copy(
            category = newCategory,
            strengthUnit = nextStrengthUnit,
            volumeUnit = defaults.defaultUnit,
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2)
        )
    }

    fun withStrengthUnit(newUnit: StrengthUnit): QuickCalcState {
        if (strengthUnit == newUnit) return this
        val parsed = abvInput.toDoubleOrNull()
        val converted = if (parsed != null && parsed > 0.0) {
            when (newUnit) {
                StrengthUnit.PROOF -> DealCalculator.formatNumber(parsed * 2.0, 1)
                StrengthUnit.ABV -> DealCalculator.formatNumber(parsed / 2.0, 2)
            }
        } else {
            abvInput
        }
        return copy(
            strengthUnit = newUnit,
            abvInput = converted
        )
    }

    fun effectiveAbvPercent(): Double? {
        val raw = abvInput.toDoubleOrNull() ?: return null
        return when (strengthUnit) {
            StrengthUnit.ABV -> if (raw <= 0.0 || raw > 100.0) null else raw
            StrengthUnit.PROOF -> if (raw <= 0.0 || raw > 200.0) null else raw / 2.0
        }
    }

    fun buildDraftDeal(): DrinkDeal? {
        val abv = effectiveAbvPercent() ?: return null
        val baseCount = countInput.toIntOrNull() ?: return null
        val vol = volumeInput.toDoubleOrNull() ?: return null
        val basePrice = priceInput.toDoubleOrNull() ?: return null
        if (baseCount < 1 || vol <= 0.0 || basePrice <= 0.0) return null
        val effectiveCount = promoDeal.effectiveCount(baseCount)
        val effectivePrice = promoDeal.effectivePrice(basePrice)
        if (effectiveCount < 1 || effectivePrice <= 0.0) return null
        return DrinkDeal(
            id = "quick_calc",
            name = name.trim(),
            abvPercent = abv,
            containerCount = effectiveCount,
            volumePerContainer = vol,
            volumeUnit = volumeUnit,
            totalPrice = effectivePrice,
            category = category
        )
    }
}

data class PourValueUiState(
    val deals: List<DrinkDeal> = emptyList(),
    val savedDeals: List<DrinkDeal> = emptyList(),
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
) {
    fun isDealSaved(deal: DrinkDeal): Boolean =
        savedDeals.any { dealSignature(it) == dealSignature(deal) }
}

internal fun dealSignature(deal: DrinkDeal): String =
    listOf(
        deal.name.trim().lowercase(),
        DealCalculator.formatFixed(deal.abvPercent, 2),
        deal.containerCount.toString(),
        DealCalculator.formatFixed(deal.volumePerContainer, 2),
        deal.volumeUnit.name,
        DealCalculator.formatFixed(deal.totalPrice, 2),
        deal.category.name
    ).joinToString("|")

class PourValueViewModel(
    private val preferencesRepo: UserPreferencesRepository
) : ViewModel() {

    private val dealsFlow = MutableStateFlow<List<DrinkDeal>>(emptyList())
    private val savedDealsFlow = MutableStateFlow<List<DrinkDeal>>(emptyList())
    private val editorFlow = MutableStateFlow(DealEditorState())
    private val quickCalcFlow = MutableStateFlow(QuickCalcState())
    private val lastRemovedDealsFlow = MutableStateFlow<List<DrinkDeal>?>(null)

    private var hasUserEditedQuickCalc = false

    init {
        viewModelScope.launch {
            val persistedDeals = preferencesRepo.activeDealsFlow.first()
            if (persistedDeals.isNotEmpty() && dealsFlow.value.isEmpty()) {
                dealsFlow.value = persistedDeals
            }
            val persistedSaved = preferencesRepo.savedDealsFlow.first()
            if (persistedSaved.isNotEmpty() && savedDealsFlow.value.isEmpty()) {
                savedDealsFlow.value = persistedSaved
            }
            val prefs = preferencesRepo.preferencesFlow.first()
            if (!hasUserEditedQuickCalc) {
                val defaults = CommonPresets.defaultsFor(BeverageCategory.BEER, prefs.measurementSystem)
                quickCalcFlow.value = QuickCalcState(
                    countInput = defaults.defaultPackCount.toString(),
                    volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2),
                    volumeUnit = defaults.defaultUnit,
                    category = BeverageCategory.BEER
                )
            }
        }
    }

    private val dealsAndSavedFlow = combine(dealsFlow, savedDealsFlow) { deals, saved ->
        deals to saved
    }

    val uiState: StateFlow<PourValueUiState> = combine(
        dealsAndSavedFlow,
        preferencesRepo.preferencesFlow,
        editorFlow,
        quickCalcFlow,
        lastRemovedDealsFlow
    ) { (deals, savedDeals), prefs, editor, quickCalc, lastRemoved ->
        val comparison = DealCalculator.compare(deals, prefs.standardDrinkStandard)
        val editorPreview = editor.buildDraftDeal()?.let {
            DealCalculator.analyze(it, prefs.standardDrinkStandard)
        }
        val quickAnalysis = quickCalc.buildDraftDeal()?.let {
            DealCalculator.analyze(it, prefs.standardDrinkStandard)
        }
        PourValueUiState(
            deals = deals,
            savedDeals = savedDeals,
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

    private fun updateActiveDeals(transform: (List<DrinkDeal>) -> List<DrinkDeal>) {
        var updated: List<DrinkDeal> = emptyList()
        dealsFlow.update { current ->
            transform(current).also { updated = it }
        }
        viewModelScope.launch {
            preferencesRepo.saveActiveDeals(updated)
        }
    }

    private fun updateSavedDeals(transform: (List<DrinkDeal>) -> List<DrinkDeal>) {
        var updated: List<DrinkDeal> = emptyList()
        savedDealsFlow.update { current ->
            transform(current).also { updated = it }
        }
        viewModelScope.launch {
            preferencesRepo.saveFavoriteDeals(updated)
        }
    }

    fun openAddDealSheet(preset: VolumePreset? = null) {
        val system = uiState.value.preferences.measurementSystem
        val category = preset?.suggestedCategory ?: BeverageCategory.BEER
        val defaults = CommonPresets.defaultsFor(category, system)
        val defaultUnit = preset?.unit ?: defaults.defaultUnit
        val defaultVolume = preset?.let { DealCalculator.formatNumber(it.value, 2) }
            ?: DealCalculator.formatNumber(defaults.defaultVolume, 2)
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = null,
            name = "",
            abvInput = "",
            strengthUnit = StrengthUnit.ABV,
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = defaultVolume,
            volumeUnit = defaultUnit,
            priceInput = "",
            promoDeal = PromoDeal.NONE,
            category = category
        )
    }

    fun openEditDealSheet(deal: DrinkDeal) {
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = deal.id,
            name = deal.name,
            abvInput = DealCalculator.formatNumber(deal.abvPercent, 2),
            strengthUnit = StrengthUnit.ABV,
            countInput = deal.containerCount.toString(),
            volumeInput = DealCalculator.formatNumber(deal.volumePerContainer, 2),
            volumeUnit = deal.volumeUnit,
            priceInput = DealCalculator.formatNumber(deal.totalPrice, 2),
            promoDeal = PromoDeal.NONE,
            category = deal.category
        )
    }

    fun openDuplicateDealSheet(deal: DrinkDeal) {
        editorFlow.value = DealEditorState(
            isOpen = true,
            editingDealId = null,
            name = if (deal.name.isNotBlank()) "${deal.name} (Alt)" else "",
            abvInput = DealCalculator.formatNumber(deal.abvPercent, 2),
            strengthUnit = StrengthUnit.ABV,
            countInput = deal.containerCount.toString(),
            volumeInput = DealCalculator.formatNumber(deal.volumePerContainer, 2),
            volumeUnit = deal.volumeUnit,
            priceInput = DealCalculator.formatNumber(deal.totalPrice, 2),
            promoDeal = PromoDeal.NONE,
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

    fun updateEditorStrengthUnit(unit: StrengthUnit) {
        editorFlow.update { it.withStrengthUnit(unit) }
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

    fun updateEditorPromo(promo: PromoDeal) {
        editorFlow.update { it.copy(promoDeal = promo) }
    }

    fun updateEditorCategory(category: BeverageCategory) {
        val system = uiState.value.preferences.measurementSystem
        editorFlow.update { it.withCategorySelected(category, system) }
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
        val abv = current.effectiveAbvPercent()
        val baseCount = current.countInput.toIntOrNull()
        val volume = current.volumeInput.toDoubleOrNull()
        val basePrice = current.priceInput.toDoubleOrNull()

        val abvInvalid = abv == null
        val countInvalid = baseCount == null || baseCount < 1
        val volumeInvalid = volume == null || volume <= 0.0
        val priceInvalid = basePrice == null || basePrice <= 0.0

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
            id = current.editingDealId ?: randomDealId(),
            name = current.name.trim(),
            abvPercent = abv,
            containerCount = current.promoDeal.effectiveCount(baseCount),
            volumePerContainer = volume,
            volumeUnit = current.volumeUnit,
            totalPrice = current.promoDeal.effectivePrice(basePrice),
            category = current.category
        )

        updateActiveDeals { list ->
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
        updateActiveDeals { list -> list.filterNot { it.id == dealId } }
    }

    fun clearAllDeals() {
        val current = dealsFlow.value
        if (current.isEmpty()) return
        lastRemovedDealsFlow.value = current
        updateActiveDeals { emptyList() }
    }

    fun undoLastRemoval() {
        val previous = lastRemovedDealsFlow.value ?: return
        lastRemovedDealsFlow.value = null
        updateActiveDeals { previous }
    }

    // Saved Go-To Baseline actions
    fun toggleSaveFavoriteDeal(deal: DrinkDeal): Boolean {
        val sig = dealSignature(deal)
        val alreadySaved = savedDealsFlow.value.any { dealSignature(it) == sig }
        if (alreadySaved) {
            updateSavedDeals { list -> list.filterNot { dealSignature(it) == sig } }
            return false
        } else {
            val favoriteCopy = deal.copy(id = randomDealId())
            updateSavedDeals { list -> list + favoriteCopy }
            return true
        }
    }

    fun addSavedDealToCompare(savedDeal: DrinkDeal) {
        val activeCopy = savedDeal.copy(id = randomDealId())
        updateActiveDeals { list -> list + activeCopy }
        lastRemovedDealsFlow.value = null
    }

    fun deleteSavedDeal(savedDealId: String) {
        updateSavedDeals { list -> list.filterNot { it.id == savedDealId } }
    }

    // Quick Calculator actions
    fun updateQuickName(value: String) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(name = value.take(40)) }
    }

    fun updateQuickAbv(value: String) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(abvInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickStrengthUnit(unit: StrengthUnit) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.withStrengthUnit(unit) }
    }

    fun updateQuickCount(value: String) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(countInput = sanitizeIntegerInput(value)) }
    }

    fun updateQuickVolume(value: String) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(volumeInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickVolumeUnit(unit: VolumeUnit) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(volumeUnit = unit) }
    }

    fun updateQuickPrice(value: String) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(priceInput = sanitizeDecimalInput(value)) }
    }

    fun updateQuickPromo(promo: PromoDeal) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update { it.copy(promoDeal = promo) }
    }

    fun updateQuickCategory(category: BeverageCategory) {
        hasUserEditedQuickCalc = true
        val system = uiState.value.preferences.measurementSystem
        quickCalcFlow.update { it.withCategorySelected(category, system) }
    }

    fun applyQuickVolumePreset(preset: VolumePreset) {
        hasUserEditedQuickCalc = true
        quickCalcFlow.update {
            it.copy(
                volumeInput = DealCalculator.formatNumber(preset.value, 2),
                volumeUnit = preset.unit
            )
        }
    }

    fun resetQuickCalc() {
        hasUserEditedQuickCalc = false
        val system = uiState.value.preferences.measurementSystem
        val defaults = CommonPresets.defaultsFor(BeverageCategory.BEER, system)
        quickCalcFlow.value = QuickCalcState(
            countInput = defaults.defaultPackCount.toString(),
            volumeInput = DealCalculator.formatNumber(defaults.defaultVolume, 2),
            volumeUnit = defaults.defaultUnit,
            category = BeverageCategory.BEER
        )
    }

    fun addQuickCalcToCompare(): Boolean {
        val draft = quickCalcFlow.value.buildDraftDeal() ?: return false
        val newDeal = draft.copy(id = randomDealId())
        updateActiveDeals { it + newDeal }
        lastRemovedDealsFlow.value = null
        return true
    }

    // Preferences actions
    fun setMeasurementSystem(system: MeasurementSystem) {
        viewModelScope.launch {
            preferencesRepo.setMeasurementSystem(system)
        }
    }

    fun toggleMeasurementSystem() {
        val next = when (uiState.value.preferences.measurementSystem) {
            MeasurementSystem.US -> MeasurementSystem.METRIC
            MeasurementSystem.METRIC -> MeasurementSystem.US
        }
        setMeasurementSystem(next)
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
