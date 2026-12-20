package com.example

import com.example.domain.DealCalculator
import com.example.model.BeverageCategory
import com.example.model.CommonPresets
import com.example.model.VolumeUnit
import com.example.viewmodel.DealEditorState
import com.example.viewmodel.QuickCalcState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryDefaultsTest {

    @Test
    fun everyCategoryHasConsistentDefaultsAndPresets() {
        BeverageCategory.entries.forEach { category ->
            val defaults = CommonPresets.defaultsFor(category)
            assertTrue("Expected non-empty packCounts for $category", defaults.packCounts.isNotEmpty())
            assertTrue("Expected defaultPackCount in packCounts for $category", defaults.defaultPackCount in defaults.packCounts)
            assertTrue("Expected non-empty commonSizes for $category", defaults.commonSizes.isNotEmpty())
            assertTrue(
                "Expected defaultVolume (${defaults.defaultVolume} ${defaults.defaultUnit}) in commonSizes for $category",
                defaults.commonSizes.any { it.unit == defaults.defaultUnit && it.value == defaults.defaultVolume }
            )
            assertTrue(
                "Expected all commonSizes for $category to reference $category",
                defaults.commonSizes.all { it.suggestedCategory == category }
            )

            VolumeUnit.entries.forEach { unit ->
                val sizesForUnit = CommonPresets.commonSizesFor(category, unit)
                assertTrue("Expected non-empty sizes for $category in $unit", sizesForUnit.isNotEmpty())
                assertTrue(
                    "Expected sizes for $category in $unit to be sorted smallest to largest",
                    sizesForUnit.zipWithNext().all { (a, b) -> a.value < b.value }
                )
                sizesForUnit.forEach { preset ->
                    assertEquals("Preset unit mismatch for $category/$unit", unit, preset.unit)
                    assertEquals("Preset category mismatch for $category/$unit", category, preset.suggestedCategory)
                    assertEquals(
                        "Preset ${preset.label} should round-trip through formatNumber",
                        preset.value,
                        DealCalculator.formatNumber(preset.value, 2).toDouble(),
                        0.0001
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
}
