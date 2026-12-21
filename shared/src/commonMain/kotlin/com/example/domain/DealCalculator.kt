package com.example.domain

import com.example.model.ComparisonSummary
import com.example.model.CurrencyOption
import com.example.model.DealAnalysis
import com.example.model.DrinkDeal
import com.example.model.RankedDeal
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

object DealCalculator {

    private const val ETHANOL_DENSITY_G_PER_ML = 0.789
    private const val TIE_EPSILON = 0.0005

    fun analyze(
        deal: DrinkDeal,
        standard: StandardDrinkStandard = StandardDrinkStandard.US
    ): DealAnalysis? {
        if (deal.abvPercent <= 0.0 || deal.abvPercent > 100.0) return null
        if (deal.containerCount < 1) return null
        if (deal.volumePerContainer <= 0.0) return null
        if (deal.totalPrice <= 0.0) return null

        val totalVolumeMl = deal.containerCount * deal.volumePerContainer * deal.volumeUnit.toMlFactor
        val totalVolumeFlOz = totalVolumeMl / VolumeUnit.FL_OZ.toMlFactor
        val pureAlcoholMl = totalVolumeMl * (deal.abvPercent / 100.0)
        val pureAlcoholFlOz = pureAlcoholMl / VolumeUnit.FL_OZ.toMlFactor
        val pureAlcoholGrams = pureAlcoholMl * ETHANOL_DENSITY_G_PER_ML
        val standardDrinks = pureAlcoholMl / standard.pureEthanolMl

        if (pureAlcoholMl <= 0.0 || standardDrinks <= 0.0) return null

        return DealAnalysis(
            deal = deal,
            totalVolumeMl = totalVolumeMl,
            totalVolumeFlOz = totalVolumeFlOz,
            pureAlcoholMl = pureAlcoholMl,
            pureAlcoholFlOz = pureAlcoholFlOz,
            pureAlcoholGrams = pureAlcoholGrams,
            standardDrinks = standardDrinks,
            pricePerStandardDrink = deal.totalPrice / standardDrinks,
            pricePerPureFlOz = deal.totalPrice / pureAlcoholFlOz,
            pricePer100MlPureAlcohol = deal.totalPrice / (pureAlcoholMl / 100.0),
            pricePerContainer = deal.totalPrice / deal.containerCount,
            pureAlcoholMlPerCurrency = pureAlcoholMl / deal.totalPrice,
            pureAlcoholFlOzPerCurrency = pureAlcoholFlOz / deal.totalPrice
        )
    }

    fun compare(
        deals: List<DrinkDeal>,
        standard: StandardDrinkStandard = StandardDrinkStandard.US
    ): ComparisonSummary {
        val analyses = deals.mapNotNull { analyze(it, standard) }
            .sortedWith(
                compareBy<DealAnalysis> { it.pricePerStandardDrink }
                    .thenBy { it.deal.totalPrice }
            )

        if (analyses.isEmpty()) {
            return ComparisonSummary(
                rankedDeals = emptyList(),
                bestDeal = null,
                runnerUp = null,
                savingsPercentVsRunnerUp = 0.0,
                savingsPer12StdDrinksVsRunnerUp = 0.0,
                isTopTied = false
            )
        }

        val bestPricePerStd = analyses.first().pricePerStandardDrink
        val topTiedCount = analyses.count {
            abs(it.pricePerStandardDrink - bestPricePerStd) <= TIE_EPSILON
        }
        val isTopTied = topTiedCount > 1

        var currentRank = 1
        val ranked = analyses.mapIndexed { index, analysis ->
            if (index > 0) {
                val prev = analyses[index - 1]
                if (abs(analysis.pricePerStandardDrink - prev.pricePerStandardDrink) > TIE_EPSILON) {
                    currentRank = index + 1
                }
            }
            val isBest = abs(analysis.pricePerStandardDrink - bestPricePerStd) <= TIE_EPSILON
            val percentMore = if (isBest || bestPricePerStd <= 0.0) {
                0.0
            } else {
                ((analysis.pricePerStandardDrink - bestPricePerStd) / bestPricePerStd) * 100.0
            }
            val valueRatio = if (analysis.pricePerStandardDrink > 0.0) {
                (bestPricePerStd / analysis.pricePerStandardDrink).coerceIn(0.05, 1.0)
            } else {
                1.0
            }
            val breakEvenPrice = bestPricePerStd * analysis.standardDrinks

            RankedDeal(
                rank = currentRank,
                isBestDeal = isBest,
                isTiedForBest = isBest && isTopTied,
                analysis = analysis,
                percentMoreExpensiveThanBest = percentMore,
                valueRatio = valueRatio,
                breakEvenTotalPrice = breakEvenPrice
            )
        }

        val best = ranked.first()
        val firstNonTiedRunnerUp = ranked.firstOrNull { !it.isBestDeal } ?: ranked.getOrNull(1)

        val savingsPct = if (firstNonTiedRunnerUp != null && firstNonTiedRunnerUp.analysis.pricePerStandardDrink > 0.0) {
            ((firstNonTiedRunnerUp.analysis.pricePerStandardDrink - best.analysis.pricePerStandardDrink) /
                firstNonTiedRunnerUp.analysis.pricePerStandardDrink) * 100.0
        } else {
            0.0
        }

        val savingsPer12 = if (firstNonTiedRunnerUp != null) {
            (firstNonTiedRunnerUp.analysis.pricePerStandardDrink - best.analysis.pricePerStandardDrink) * 12.0
        } else {
            0.0
        }

        return ComparisonSummary(
            rankedDeals = ranked,
            bestDeal = best,
            runnerUp = firstNonTiedRunnerUp,
            savingsPercentVsRunnerUp = savingsPct.coerceAtLeast(0.0),
            savingsPer12StdDrinksVsRunnerUp = savingsPer12.coerceAtLeast(0.0),
            isTopTied = isTopTied
        )
    }

    fun formatFixed(value: Double, decimals: Int): String {
        if (!value.isFinite()) return "0"
        val safeDecimals = decimals.coerceAtLeast(0)
        if (safeDecimals == 0) {
            val rounded = value.roundToLong()
            return if (rounded == 0L) "0" else rounded.toString()
        }
        val factor = 10.0.pow(safeDecimals)
        val scaled = (value * factor).roundToLong()
        val sign = if (scaled < 0L) "-" else ""
        val absScaled = abs(scaled)
        val factorLong = factor.roundToLong()
        val whole = absScaled / factorLong
        val frac = (absScaled % factorLong).toString().padStart(safeDecimals, '0')
        return "$sign$whole.$frac"
    }

    fun formatMoney(amount: Double, currency: CurrencyOption): String {
        return "${currency.symbol}${formatFixed(amount, 2)}"
    }

    fun formatNumber(value: Double, decimals: Int = 1): String {
        val formatted = formatFixed(value, decimals)
        return if (decimals > 0 && formatted.endsWith(".0".padEnd(decimals + 1, '0'))) {
            formatted.substringBefore('.')
        } else {
            formatted
        }
    }

    fun formatDisplayTitle(deal: DrinkDeal): String {
        if (deal.name.isNotBlank()) return deal.name.trim()
        val volText = formatNumber(deal.volumePerContainer, 1)
        val abvText = formatNumber(deal.abvPercent, 1)
        return "${deal.containerCount}× $volText ${deal.volumeUnit.shortLabel} • $abvText%"
    }

    fun formatSpecLine(deal: DrinkDeal, currency: CurrencyOption): String {
        val volText = formatNumber(deal.volumePerContainer, 1)
        val abvText = formatNumber(deal.abvPercent, 1)
        val priceText = formatMoney(deal.totalPrice, currency)
        return "${deal.containerCount}× $volText ${deal.volumeUnit.shortLabel}  •  $abvText% ABV  •  $priceText"
    }

    fun formatPureAlcoholVolume(analysis: DealAnalysis, preferredUnit: VolumeUnit): String {
        return when (preferredUnit) {
            VolumeUnit.FL_OZ -> "${formatFixed(analysis.pureAlcoholFlOz, 2)} fl oz"
            VolumeUnit.ML, VolumeUnit.L -> "${formatFixed(analysis.pureAlcoholMl, 0)} mL"
        }
    }

    fun formatTotalVolume(analysis: DealAnalysis, preferredUnit: VolumeUnit): String {
        return when (preferredUnit) {
            VolumeUnit.FL_OZ -> "${formatNumber(analysis.totalVolumeFlOz, 1)} fl oz"
            VolumeUnit.ML -> "${formatFixed(analysis.totalVolumeMl, 0)} mL"
            VolumeUnit.L -> "${formatFixed(analysis.totalVolumeMl / 1000.0, 2)} L"
        }
    }

    fun formatStandardUnitIn(standard: StandardDrinkStandard, unit: VolumeUnit): String {
        return when (unit) {
            VolumeUnit.FL_OZ -> "${formatFixed(standard.pureEthanolMl / VolumeUnit.FL_OZ.toMlFactor, 2)} fl oz"
            VolumeUnit.ML -> "${formatFixed(standard.pureEthanolMl, 1)} mL"
            VolumeUnit.L -> "${formatFixed(standard.pureEthanolMl / 1000.0, 4)} L"
        }
    }
}
