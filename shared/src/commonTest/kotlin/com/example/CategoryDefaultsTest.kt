package com.example

import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.MeasurementSystem
import com.example.model.PromoDeal
import com.example.model.StrengthUnit
import com.example.model.VolumeUnit
import com.example.viewmodel.DealEditorState
import com.example.viewmodel.QuickCalcState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CategoryDefaultsTest {

    @Test
    fun everyCategoryHasConsistentDefaultsAndPresets() {
        BeverageCategory.entries.forEach { category ->
            val defaults = CommonPresets.defaultsFor(category)
            assertTrue(defaults.packCounts.isNotEmpty(), "Expected non-empty packCounts for $category")
            assertTrue(defaults.typicalAbvPlaceholder.isNotBlank(), "Expected non-blank typicalAbvPlaceholder for $category")
            assertTrue(defaults.typicalProofPlaceholder.isNotBlank(), "Expected non-blank typicalProofPlaceholder for $category")
            assertTrue(defaults.defaultPackCount in defaults.packCounts, "Expected defaultPackCount in packCounts for $category")
            assertTrue(defaults.commonSizes.isNotEmpty(), "Expected non-empty commonSizes for $category")
            assertTrue(
                defaults.commonSizes.any { it.unit == defaults.defaultUnit && it.value == defaults.defaultVolume },
                "Expected defaultVolume (${defaults.defaultVolume} ${defaults.defaultUnit}) in commonSizes for $category"
            )
            assertTrue(
                defaults.commonSizes.all { it.suggestedCategory == category },
                "Expected all commonSizes for $category to reference $category"
            )

            VolumeUnit.entries.forEach { unit ->
                val sizesForUnit = CommonPresets.commonSizesFor(category, unit)
                assertTrue(sizesForUnit.isNotEmpty(), "Expected non-empty sizes for $category in $unit")
                assertTrue(
                    sizesForUnit.zipWithNext().all { (a, b) -> a.value < b.value },
                    "Expected sizes for $category in $unit to be sorted smallest to largest"
                )
                sizesForUnit.forEach { preset ->
                    assertEquals(unit, preset.unit, "Preset unit mismatch for $category/$unit")
                    assertEquals(category, preset.suggestedCategory, "Preset category mismatch for $category/$unit")
                    assertEquals(
                        preset.value,
                        DealCalculator.formatNumber(preset.value, 2).toDouble(),
                        0.0001,
                        "Preset ${preset.label} should round-trip through formatNumber"
                    )
                }
            }
        }
    }

    @Test
    fun addDealCategorySwitch_defaultsUnitPackAndVolume() {
        val initial = DealEditorState(
            isOpen = true,
            editingDealId = null,
            category = BeverageCategory.BEER,
            countInput = "6",
            volumeInput = "12",
            volumeUnit = VolumeUnit.FL_OZ,
            countError = true,
            volumeError = true
        )

        val wine = initial.withCategorySelected(BeverageCategory.WINE)
        assertEquals(BeverageCategory.WINE, wine.category)
        assertEquals(VolumeUnit.ML, wine.volumeUnit)
        assertEquals("1", wine.countInput)
        assertEquals("750", wine.volumeInput)
        assertFalse(wine.countError)
        assertFalse(wine.volumeError)

        val seltzer = wine.withCategorySelected(BeverageCategory.SELTZER)
        assertEquals(BeverageCategory.SELTZER, seltzer.category)
        assertEquals(VolumeUnit.FL_OZ, seltzer.volumeUnit)
        assertEquals("12", seltzer.countInput)
        assertEquals("12", seltzer.volumeInput)

        val spirits = seltzer.withCategorySelected(BeverageCategory.SPIRITS)
        assertEquals(BeverageCategory.SPIRITS, spirits.category)
        assertEquals(VolumeUnit.ML, spirits.volumeUnit)
        assertEquals("1", spirits.countInput)
        assertEquals("750", spirits.volumeInput)

        val beer = spirits.withCategorySelected(BeverageCategory.BEER)
        assertEquals(BeverageCategory.BEER, beer.category)
        assertEquals(VolumeUnit.FL_OZ, beer.volumeUnit)
        assertEquals("6", beer.countInput)
        assertEquals("12", beer.volumeInput)
    }

    @Test
    fun selectingSameCategory_preservesCustomInputs() {
        val customized = DealEditorState(
            isOpen = true,
            editingDealId = null,
            category = BeverageCategory.BEER,
            countInput = "24",
            volumeInput = "16",
            volumeUnit = VolumeUnit.FL_OZ
        )

        val unchanged = customized.withCategorySelected(BeverageCategory.BEER)
        assertEquals("24", unchanged.countInput)
        assertEquals("16", unchanged.volumeInput)
        assertEquals(VolumeUnit.FL_OZ, unchanged.volumeUnit)
    }

    @Test
    fun editingExistingDeal_preservesUnitPackAndVolumeWhenCategoryChanges() {
        val editing = DealEditorState(
            isOpen = true,
            editingDealId = "deal-123",
            category = BeverageCategory.BEER,
            countInput = "12",
            volumeInput = "16",
            volumeUnit = VolumeUnit.FL_OZ
        )

        val updated = editing.withCategorySelected(BeverageCategory.WINE)
        assertEquals(BeverageCategory.WINE, updated.category)
        assertEquals("12", updated.countInput)
        assertEquals("16", updated.volumeInput)
        assertEquals(VolumeUnit.FL_OZ, updated.volumeUnit)
    }

    @Test
    fun quickCalcCategorySwitch_defaultsUnitPackAndVolume() {
        val initial = QuickCalcState(category = BeverageCategory.BEER)
        val wine = initial.withCategorySelected(BeverageCategory.WINE)
        assertEquals(BeverageCategory.WINE, wine.category)
        assertEquals(VolumeUnit.ML, wine.volumeUnit)
        assertEquals("1", wine.countInput)
        assertEquals("750", wine.volumeInput)
    }

    @Test
    fun metricSystem_defaultsBeerAndSeltzerToMilliliters() {
        val beerMetric = CommonPresets.defaultsFor(BeverageCategory.BEER, MeasurementSystem.METRIC)
        assertEquals(VolumeUnit.ML, beerMetric.defaultUnit)
        assertEquals(330.0, beerMetric.defaultVolume, 0.0001)

        val seltzerMetric = CommonPresets.defaultsFor(BeverageCategory.SELTZER, MeasurementSystem.METRIC)
        assertEquals(VolumeUnit.ML, seltzerMetric.defaultUnit)
        assertEquals(355.0, seltzerMetric.defaultVolume, 0.0001)

        val editor = DealEditorState(category = BeverageCategory.WINE)
            .withCategorySelected(BeverageCategory.BEER, MeasurementSystem.METRIC)
        assertEquals(VolumeUnit.ML, editor.volumeUnit)
        assertEquals("330", editor.volumeInput)

        assertEquals(MeasurementSystem.METRIC, MeasurementSystem.fromNameOrLegacy(null, VolumeUnit.ML.name))
        assertEquals(MeasurementSystem.METRIC, MeasurementSystem.fromNameOrLegacy(null, VolumeUnit.L.name))
        assertEquals(MeasurementSystem.US, MeasurementSystem.fromNameOrLegacy(null, VolumeUnit.FL_OZ.name))
    }

    @Test
    fun proofAndAbvToggle_convertsAndComputesCorrectAbv() {
        val abvState = DealEditorState(
            category = BeverageCategory.SPIRITS,
            abvInput = "40",
            countInput = "1",
            volumeInput = "750",
            volumeUnit = VolumeUnit.ML,
            priceInput = "25"
        )
        val proofState = abvState.withStrengthUnit(StrengthUnit.PROOF)
        assertEquals(StrengthUnit.PROOF, proofState.strengthUnit)
        assertEquals("80", proofState.abvInput)
        assertEquals(40.0, proofState.effectiveAbvPercent()!!, 0.0001)

        val bourbon101 = proofState.copy(abvInput = "101")
        assertEquals(50.5, bourbon101.effectiveAbvPercent()!!, 0.0001)
        assertEquals(50.5, bourbon101.buildDraftDeal()!!.abvPercent, 0.0001)

        val backToAbv = bourbon101.withStrengthUnit(StrengthUnit.ABV)
        assertEquals("50.50", backToAbv.abvInput)

        val tooHighProof = proofState.copy(abvInput = "205")
        assertEquals(null, tooHighProof.effectiveAbvPercent())
    }

    @Test
    fun promoDeals_adjustEffectiveCountAndTotalPrice() {
        val base = DealEditorState(
            abvInput = "5",
            countInput = "6",
            volumeInput = "12",
            volumeUnit = VolumeUnit.FL_OZ,
            priceInput = "10"
        )

        val off20 = base.copy(promoDeal = PromoDeal.PERCENT_20).buildDraftDeal()!!
        assertEquals(6, off20.containerCount)
        assertEquals(8.0, off20.totalPrice, 0.001)

        val bogo50 = base.copy(promoDeal = PromoDeal.BOGO_50).buildDraftDeal()!!
        assertEquals(12, bogo50.containerCount)
        assertEquals(15.0, bogo50.totalPrice, 0.001)

        val bogoFree = base.copy(promoDeal = PromoDeal.BOGO_FREE).buildDraftDeal()!!
        assertEquals(12, bogoFree.containerCount)
        assertEquals(10.0, bogoFree.totalPrice, 0.001)
    }
}
