package com.example

import com.example.domain.DealCalculator
import com.example.model.DrinkDeal
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DealCalculatorTest {

    @Test
    fun standardUsBeerTwelvePack_calculatesExactStandardDrinksAndCost() {
        val deal = DrinkDeal(
            id = "1",
            name = "12-Pack Lager",
            abvPercent = 5.0,
            containerCount = 12,
            volumePerContainer = 12.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 18.00
        )

        val analysis = DealCalculator.analyze(deal, StandardDrinkStandard.US)
        assertNotNull(analysis)
        assertEquals(144.0, analysis.totalVolumeFlOz, 0.01)
        assertEquals(7.2, analysis.pureAlcoholFlOz, 0.01)
        assertEquals(12.0, analysis.standardDrinks, 0.05)
        assertEquals(1.50, analysis.pricePerStandardDrink, 0.01)
        assertEquals(2.50, analysis.pricePerPureFlOz, 0.01)
        assertEquals(1.50, analysis.pricePerContainer, 0.001)
    }

    @Test
    fun compareAcrossDifferentUnits_ranksHigherValueWinnerCorrectly() {
        val lager12Pack = DrinkDeal(
            id = "lager",
            name = "12-Pack Lager",
            abvPercent = 5.0,
            containerCount = 12,
            volumePerContainer = 12.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 18.00
        )
        val imperialIpaTallboys = DrinkDeal(
            id = "ipa",
            name = "6-Pack Tallboy IPA",
            abvPercent = 8.0,
            containerCount = 6,
            volumePerContainer = 16.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 14.00
        )
        val wineBottle = DrinkDeal(
            id = "wine",
            name = "750mL Red Wine",
            abvPercent = 13.5,
            containerCount = 1,
            volumePerContainer = 750.0,
            volumeUnit = VolumeUnit.ML,
            totalPrice = 12.00
        )

        val summary = DealCalculator.compare(
            listOf(lager12Pack, wineBottle, imperialIpaTallboys),
            StandardDrinkStandard.US
        )

        assertEquals(3, summary.rankedDeals.size)
        assertEquals("ipa", summary.bestDeal?.analysis?.deal?.id)
        assertEquals(1, summary.rankedDeals[0].rank)
        assertTrue(summary.rankedDeals[0].isBestDeal)
        assertEquals("lager", summary.rankedDeals[1].analysis.deal.id)
        assertEquals(2, summary.rankedDeals[1].rank)
        assertFalse(summary.rankedDeals[1].isBestDeal)
        assertEquals("wine", summary.rankedDeals[2].analysis.deal.id)
        assertEquals(3, summary.rankedDeals[2].rank)

        val expectedBreakEven = summary.rankedDeals[0].analysis.pricePerStandardDrink *
            summary.rankedDeals[1].analysis.standardDrinks
        assertEquals(expectedBreakEven, summary.rankedDeals[1].breakEvenTotalPrice, 0.01)
    }

    @Test
    fun tiedDeals_bothMarkedAsRankOneAndTied() {
        val dealA = DrinkDeal(
            id = "a",
            name = "6-Pack",
            abvPercent = 5.0,
            containerCount = 6,
            volumePerContainer = 12.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 10.00
        )
        val dealB = DrinkDeal(
            id = "b",
            name = "12-Pack",
            abvPercent = 5.0,
            containerCount = 12,
            volumePerContainer = 12.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 20.00
        )

        val summary = DealCalculator.compare(listOf(dealA, dealB), StandardDrinkStandard.US)
        assertTrue(summary.isTopTied)
        assertEquals(1, summary.rankedDeals[0].rank)
        assertEquals(1, summary.rankedDeals[1].rank)
        assertTrue(summary.rankedDeals[0].isTiedForBest)
        assertTrue(summary.rankedDeals[1].isTiedForBest)
    }

    @Test
    fun invalidInputs_returnNull() {
        val zeroAbv = DrinkDeal("x", "", 0.0, 6, 12.0, VolumeUnit.FL_OZ, 10.0)
        val zeroCount = DrinkDeal("x", "", 5.0, 0, 12.0, VolumeUnit.FL_OZ, 10.0)
        val zeroPrice = DrinkDeal("x", "", 5.0, 6, 12.0, VolumeUnit.FL_OZ, 0.0)
        val overAbv = DrinkDeal("x", "", 105.0, 6, 12.0, VolumeUnit.FL_OZ, 10.0)

        assertNull(DealCalculator.analyze(zeroAbv))
        assertNull(DealCalculator.analyze(zeroCount))
        assertNull(DealCalculator.analyze(zeroPrice))
        assertNull(DealCalculator.analyze(overAbv))
    }

    @Test
    fun formatFixedAndFormatNumber_handlePaddingRoundingAndWholeNumbers() {
        assertEquals("0.00", DealCalculator.formatFixed(0.0, 2))
        assertEquals("1.05", DealCalculator.formatFixed(1.05, 2))
        assertEquals("12.35", DealCalculator.formatFixed(12.346, 2))
        assertEquals("12", DealCalculator.formatFixed(12.4, 0))
        assertEquals("13", DealCalculator.formatFixed(12.6, 0))
        assertEquals("-0.05", DealCalculator.formatFixed(-0.05, 2))
        assertEquals("12", DealCalculator.formatNumber(12.0, 2))
        assertEquals("1.75", DealCalculator.formatNumber(1.75, 2))
    }

    @Test
    fun formatStandardUnitIn_matchesSelectedVolumeUnit() {
        assertEquals("0.60 fl oz", DealCalculator.formatStandardUnitIn(StandardDrinkStandard.US, VolumeUnit.FL_OZ))
        assertEquals("17.7 mL", DealCalculator.formatStandardUnitIn(StandardDrinkStandard.US, VolumeUnit.ML))
        assertEquals("0.0177 L", DealCalculator.formatStandardUnitIn(StandardDrinkStandard.US, VolumeUnit.L))
        assertEquals("10.0 mL", DealCalculator.formatStandardUnitIn(StandardDrinkStandard.UK, VolumeUnit.ML))
    }
}
