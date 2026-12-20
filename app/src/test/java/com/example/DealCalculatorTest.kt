package com.example

import com.example.domain.DealCalculator
import com.example.model.DrinkDeal
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DealCalculatorTest {

    @Test
    fun standardUsBeerTwelvePack_calculatesExactStandardDrinksAndCost() {
        // Classic US standard drink: 12 fl oz at 5.0% ABV = 0.6 fl oz pure alcohol = 1.0 std drink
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
        assertEquals(144.0, analysis!!.totalVolumeFlOz, 0.01)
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
            totalPrice = 18.00 // $1.50 / std drink
        )
        val imperialIpaTallboys = DrinkDeal(
            id = "ipa",
            name = "6-Pack Tallboy IPA",
            abvPercent = 8.0,
            containerCount = 6,
            volumePerContainer = 16.0,
            volumeUnit = VolumeUnit.FL_OZ,
            totalPrice = 14.00 // 96 oz * 8% = 7.68 pure oz = 12.8 std drinks -> $1.09375 / std drink
        )
        val wineBottle = DrinkDeal(
            id = "wine",
            name = "750mL Red Wine",
            abvPercent = 13.5,
            containerCount = 1,
            volumePerContainer = 750.0,
            volumeUnit = VolumeUnit.ML,
            totalPrice = 12.00 // 101.25 mL pure alc / 17.7441 = 5.706 std drinks -> $2.10 / std drink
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

        // Break-even total price for lager to match IPA's cost per std drink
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
}
