package com.example.model

enum class VolumeUnit(
    val shortLabel: String,
    val displayName: String,
    val toMlFactor: Double
) {
    FL_OZ("fl oz", "Fluid Ounces (US)", 29.5735295625),
    ML("mL", "Milliliters", 1.0),
    L("L", "Liters", 1000.0);

    companion object {
        fun fromNameOrDefault(name: String?): VolumeUnit =
            entries.firstOrNull { it.name == name } ?: FL_OZ
    }
}

enum class MeasurementSystem(
    val shortLabel: String,
    val displayName: String,
    val defaultDisplayUnit: VolumeUnit
) {
    US("US", "US (fl oz)", VolumeUnit.FL_OZ),
    METRIC("Metric", "Metric (mL / L)", VolumeUnit.ML);

    companion object {
        fun fromNameOrLegacy(systemName: String?, legacyUnitName: String? = null): MeasurementSystem {
            entries.firstOrNull { it.name == systemName }?.let { return it }
            return when (legacyUnitName) {
                VolumeUnit.ML.name, VolumeUnit.L.name -> METRIC
                else -> US
            }
        }
    }
}

enum class StrengthUnit(val label: String) {
    ABV("ABV %"),
    PROOF("Proof")
}

enum class PromoDeal(val label: String) {
    NONE("None"),
    PERCENT_10("10% off"),
    PERCENT_15("15% off"),
    PERCENT_20("20% off"),
    BOGO_50("BOGO 50%"),
    BOGO_FREE("BOGO Free");

    fun effectiveCount(baseCount: Int): Int = when (this) {
        BOGO_50, BOGO_FREE -> baseCount * 2
        NONE, PERCENT_10, PERCENT_15, PERCENT_20 -> baseCount
    }

    fun effectivePrice(basePrice: Double): Double = when (this) {
        NONE -> basePrice
        PERCENT_10 -> basePrice * 0.90
        PERCENT_15 -> basePrice * 0.85
        PERCENT_20 -> basePrice * 0.80
        BOGO_50 -> basePrice * 1.50
        BOGO_FREE -> basePrice
    }
}

enum class StandardDrinkStandard(
    val shortLabel: String,
    val fullLabel: String,
    val gramsPureEthanol: Double,
    val pureEthanolMl: Double
) {
    US("US (14g)", "US Standard — 14g (0.6 fl oz / 17.7 mL)", 14.0, 17.7441),
    UK("UK (8g)", "UK Unit — 8g (10 mL)", 8.0, 10.0),
    AU_NZ("AU/NZ (10g)", "Australia & NZ — 10g (12.7 mL)", 10.0, 12.6743),
    CANADA("CA (13.6g)", "Canada — 13.6g (17.2 mL)", 13.6, 17.2370);

    companion object {
        fun fromNameOrDefault(name: String?): StandardDrinkStandard =
            entries.firstOrNull { it.name == name } ?: US
    }
}

enum class CurrencyOption(val symbol: String, val code: String) {
    USD("$", "USD"),
    EUR("€", "EUR"),
    GBP("£", "GBP"),
    CAD("C$", "CAD"),
    AUD("A$", "AUD");

    companion object {
        fun fromNameOrDefault(name: String?): CurrencyOption =
            entries.firstOrNull { it.name == name } ?: USD
    }
}

enum class BeverageCategory(val label: String) {
    BEER("Beer"),
    SELTZER("Seltzer"),
    WINE("Wine"),
    SPIRITS("Spirits"),
    OTHER("Other")
}

enum class DisplayMetric(val label: String) {
    PER_STANDARD_DRINK("$/Std Drink"),
    PER_PURE_ALCOHOL("$/Pure Alc"),
    PURE_ALCOHOL_PER_CURRENCY("Pure Alc/$");

    companion object {
        fun fromNameOrDefault(name: String?): DisplayMetric =
            entries.firstOrNull { it.name == name } ?: PER_STANDARD_DRINK
    }
}

data class DrinkDeal(
    val id: String,
    val name: String,
    val abvPercent: Double,
    val containerCount: Int,
    val volumePerContainer: Double,
    val volumeUnit: VolumeUnit,
    val totalPrice: Double,
    val category: BeverageCategory = BeverageCategory.BEER
)

data class DealAnalysis(
    val deal: DrinkDeal,
    val totalVolumeMl: Double,
    val totalVolumeFlOz: Double,
    val pureAlcoholMl: Double,
    val pureAlcoholFlOz: Double,
    val pureAlcoholGrams: Double,
    val standardDrinks: Double,
    val pricePerStandardDrink: Double,
    val pricePerPureFlOz: Double,
    val pricePer100MlPureAlcohol: Double,
    val pricePerContainer: Double,
    val pureAlcoholMlPerCurrency: Double,
    val pureAlcoholFlOzPerCurrency: Double
)

data class RankedDeal(
    val rank: Int,
    val isBestDeal: Boolean,
    val isTiedForBest: Boolean,
    val analysis: DealAnalysis,
    val percentMoreExpensiveThanBest: Double,
    val valueRatio: Double,
    val breakEvenTotalPrice: Double
)

data class ComparisonSummary(
    val rankedDeals: List<RankedDeal>,
    val bestDeal: RankedDeal?,
    val runnerUp: RankedDeal?,
    val savingsPercentVsRunnerUp: Double,
    val savingsPer12StdDrinksVsRunnerUp: Double,
    val isTopTied: Boolean
)

data class VolumePreset(
    val label: String,
    val value: Double,
    val unit: VolumeUnit,
    val suggestedCategory: BeverageCategory
)

data class CategoryDefaults(
    val defaultUnit: VolumeUnit,
    val defaultPackCount: Int,
    val defaultVolume: Double,
    val typicalAbvPlaceholder: String,
    val typicalProofPlaceholder: String,
    val packCounts: List<Int>,
    val commonSizesByUnit: Map<VolumeUnit, List<VolumePreset>>
) {
    val commonSizes: List<VolumePreset>
        get() = commonSizesByUnit.getValue(defaultUnit)

    fun commonSizesFor(unit: VolumeUnit): List<VolumePreset> =
        commonSizesByUnit.getValue(unit)
}

object CommonPresets {
    val packCounts: List<Int> = listOf(1, 4, 6, 8, 12, 15, 18, 24, 30)

    val containerVolumes: List<VolumePreset> = listOf(
        VolumePreset("12 fl oz", 12.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
        VolumePreset("16 fl oz", 16.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
        VolumePreset("19.2 fl oz", 19.2, VolumeUnit.FL_OZ, BeverageCategory.BEER),
        VolumePreset("330 mL", 330.0, VolumeUnit.ML, BeverageCategory.BEER),
        VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.BEER),
        VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.WINE),
        VolumePreset("1.75 L", 1.75, VolumeUnit.L, BeverageCategory.SPIRITS)
    )

    private val categoryDefaults: Map<BeverageCategory, CategoryDefaults> = mapOf(
        BeverageCategory.BEER to CategoryDefaults(
            defaultUnit = VolumeUnit.FL_OZ,
            defaultPackCount = 6,
            defaultVolume = 12.0,
            typicalAbvPlaceholder = "e.g. 5.0",
            typicalProofPlaceholder = "e.g. 10",
            packCounts = listOf(1, 4, 6, 12, 15, 18, 24, 30),
            commonSizesByUnit = mapOf(
                VolumeUnit.FL_OZ to listOf(
                    VolumePreset("12 fl oz", 12.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
                    VolumePreset("16 fl oz", 16.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
                    VolumePreset("19.2 fl oz", 19.2, VolumeUnit.FL_OZ, BeverageCategory.BEER),
                    VolumePreset("22 fl oz", 22.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
                    VolumePreset("24 fl oz", 24.0, VolumeUnit.FL_OZ, BeverageCategory.BEER),
                    VolumePreset("40 fl oz", 40.0, VolumeUnit.FL_OZ, BeverageCategory.BEER)
                ),
                VolumeUnit.ML to listOf(
                    VolumePreset("330 mL", 330.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("355 mL", 355.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("440 mL", 440.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("473 mL", 473.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("650 mL", 650.0, VolumeUnit.ML, BeverageCategory.BEER),
                    VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.BEER)
                ),
                VolumeUnit.L to listOf(
                    VolumePreset("0.33 L", 0.33, VolumeUnit.L, BeverageCategory.BEER),
                    VolumePreset("0.5 L", 0.5, VolumeUnit.L, BeverageCategory.BEER),
                    VolumePreset("0.75 L", 0.75, VolumeUnit.L, BeverageCategory.BEER),
                    VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.BEER),
                    VolumePreset("1.89 L", 1.89, VolumeUnit.L, BeverageCategory.BEER),
                    VolumePreset("2 L", 2.0, VolumeUnit.L, BeverageCategory.BEER)
                )
            )
        ),
        BeverageCategory.SELTZER to CategoryDefaults(
            defaultUnit = VolumeUnit.FL_OZ,
            defaultPackCount = 12,
            defaultVolume = 12.0,
            typicalAbvPlaceholder = "e.g. 5.0",
            typicalProofPlaceholder = "e.g. 10",
            packCounts = listOf(1, 4, 6, 8, 12, 24),
            commonSizesByUnit = mapOf(
                VolumeUnit.FL_OZ to listOf(
                    VolumePreset("8.4 fl oz", 8.4, VolumeUnit.FL_OZ, BeverageCategory.SELTZER),
                    VolumePreset("12 fl oz", 12.0, VolumeUnit.FL_OZ, BeverageCategory.SELTZER),
                    VolumePreset("16 fl oz", 16.0, VolumeUnit.FL_OZ, BeverageCategory.SELTZER),
                    VolumePreset("19.2 fl oz", 19.2, VolumeUnit.FL_OZ, BeverageCategory.SELTZER),
                    VolumePreset("24 fl oz", 24.0, VolumeUnit.FL_OZ, BeverageCategory.SELTZER)
                ),
                VolumeUnit.ML to listOf(
                    VolumePreset("250 mL", 250.0, VolumeUnit.ML, BeverageCategory.SELTZER),
                    VolumePreset("330 mL", 330.0, VolumeUnit.ML, BeverageCategory.SELTZER),
                    VolumePreset("355 mL", 355.0, VolumeUnit.ML, BeverageCategory.SELTZER),
                    VolumePreset("473 mL", 473.0, VolumeUnit.ML, BeverageCategory.SELTZER),
                    VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.SELTZER),
                    VolumePreset("710 mL", 710.0, VolumeUnit.ML, BeverageCategory.SELTZER)
                ),
                VolumeUnit.L to listOf(
                    VolumePreset("0.5 L", 0.5, VolumeUnit.L, BeverageCategory.SELTZER),
                    VolumePreset("0.75 L", 0.75, VolumeUnit.L, BeverageCategory.SELTZER),
                    VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.SELTZER),
                    VolumePreset("1.5 L", 1.5, VolumeUnit.L, BeverageCategory.SELTZER)
                )
            )
        ),
        BeverageCategory.WINE to CategoryDefaults(
            defaultUnit = VolumeUnit.ML,
            defaultPackCount = 1,
            defaultVolume = 750.0,
            typicalAbvPlaceholder = "e.g. 12.0",
            typicalProofPlaceholder = "e.g. 24",
            packCounts = listOf(1, 2, 3, 4, 6, 12),
            commonSizesByUnit = mapOf(
                VolumeUnit.ML to listOf(
                    VolumePreset("187 mL", 187.0, VolumeUnit.ML, BeverageCategory.WINE),
                    VolumePreset("250 mL", 250.0, VolumeUnit.ML, BeverageCategory.WINE),
                    VolumePreset("375 mL", 375.0, VolumeUnit.ML, BeverageCategory.WINE),
                    VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.WINE),
                    VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.WINE),
                    VolumePreset("1500 mL", 1500.0, VolumeUnit.ML, BeverageCategory.WINE)
                ),
                VolumeUnit.L to listOf(
                    VolumePreset("0.75 L", 0.75, VolumeUnit.L, BeverageCategory.WINE),
                    VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.WINE),
                    VolumePreset("1.5 L", 1.5, VolumeUnit.L, BeverageCategory.WINE),
                    VolumePreset("3 L", 3.0, VolumeUnit.L, BeverageCategory.WINE),
                    VolumePreset("5 L", 5.0, VolumeUnit.L, BeverageCategory.WINE)
                ),
                VolumeUnit.FL_OZ to listOf(
                    VolumePreset("6.3 fl oz", 6.3, VolumeUnit.FL_OZ, BeverageCategory.WINE),
                    VolumePreset("8.4 fl oz", 8.4, VolumeUnit.FL_OZ, BeverageCategory.WINE),
                    VolumePreset("12 fl oz", 12.0, VolumeUnit.FL_OZ, BeverageCategory.WINE),
                    VolumePreset("12.7 fl oz", 12.7, VolumeUnit.FL_OZ, BeverageCategory.WINE),
                    VolumePreset("25.4 fl oz", 25.4, VolumeUnit.FL_OZ, BeverageCategory.WINE),
                    VolumePreset("50.7 fl oz", 50.7, VolumeUnit.FL_OZ, BeverageCategory.WINE)
                )
            )
        ),
        BeverageCategory.SPIRITS to CategoryDefaults(
            defaultUnit = VolumeUnit.ML,
            defaultPackCount = 1,
            defaultVolume = 750.0,
            typicalAbvPlaceholder = "e.g. 40.0",
            typicalProofPlaceholder = "e.g. 80",
            packCounts = listOf(1, 2, 4, 6, 10, 12),
            commonSizesByUnit = mapOf(
                VolumeUnit.ML to listOf(
                    VolumePreset("50 mL", 50.0, VolumeUnit.ML, BeverageCategory.SPIRITS),
                    VolumePreset("100 mL", 100.0, VolumeUnit.ML, BeverageCategory.SPIRITS),
                    VolumePreset("200 mL", 200.0, VolumeUnit.ML, BeverageCategory.SPIRITS),
                    VolumePreset("375 mL", 375.0, VolumeUnit.ML, BeverageCategory.SPIRITS),
                    VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.SPIRITS),
                    VolumePreset("1000 mL", 1000.0, VolumeUnit.ML, BeverageCategory.SPIRITS)
                ),
                VolumeUnit.L to listOf(
                    VolumePreset("0.5 L", 0.5, VolumeUnit.L, BeverageCategory.SPIRITS),
                    VolumePreset("0.75 L", 0.75, VolumeUnit.L, BeverageCategory.SPIRITS),
                    VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.SPIRITS),
                    VolumePreset("1.75 L", 1.75, VolumeUnit.L, BeverageCategory.SPIRITS)
                ),
                VolumeUnit.FL_OZ to listOf(
                    VolumePreset("1.7 fl oz", 1.7, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS),
                    VolumePreset("6.8 fl oz", 6.8, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS),
                    VolumePreset("12.7 fl oz", 12.7, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS),
                    VolumePreset("25.4 fl oz", 25.4, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS),
                    VolumePreset("33.8 fl oz", 33.8, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS),
                    VolumePreset("59.2 fl oz", 59.2, VolumeUnit.FL_OZ, BeverageCategory.SPIRITS)
                )
            )
        ),
        BeverageCategory.OTHER to CategoryDefaults(
            defaultUnit = VolumeUnit.FL_OZ,
            defaultPackCount = 1,
            defaultVolume = 12.0,
            typicalAbvPlaceholder = "e.g. 8.0",
            typicalProofPlaceholder = "e.g. 16",
            packCounts = listOf(1, 4, 6, 8, 12, 24),
            commonSizesByUnit = mapOf(
                VolumeUnit.FL_OZ to listOf(
                    VolumePreset("8.4 fl oz", 8.4, VolumeUnit.FL_OZ, BeverageCategory.OTHER),
                    VolumePreset("12 fl oz", 12.0, VolumeUnit.FL_OZ, BeverageCategory.OTHER),
                    VolumePreset("16 fl oz", 16.0, VolumeUnit.FL_OZ, BeverageCategory.OTHER),
                    VolumePreset("19.2 fl oz", 19.2, VolumeUnit.FL_OZ, BeverageCategory.OTHER),
                    VolumePreset("24 fl oz", 24.0, VolumeUnit.FL_OZ, BeverageCategory.OTHER),
                    VolumePreset("25.4 fl oz", 25.4, VolumeUnit.FL_OZ, BeverageCategory.OTHER)
                ),
                VolumeUnit.ML to listOf(
                    VolumePreset("250 mL", 250.0, VolumeUnit.ML, BeverageCategory.OTHER),
                    VolumePreset("330 mL", 330.0, VolumeUnit.ML, BeverageCategory.OTHER),
                    VolumePreset("355 mL", 355.0, VolumeUnit.ML, BeverageCategory.OTHER),
                    VolumePreset("500 mL", 500.0, VolumeUnit.ML, BeverageCategory.OTHER),
                    VolumePreset("750 mL", 750.0, VolumeUnit.ML, BeverageCategory.OTHER),
                    VolumePreset("1000 mL", 1000.0, VolumeUnit.ML, BeverageCategory.OTHER)
                ),
                VolumeUnit.L to listOf(
                    VolumePreset("0.75 L", 0.75, VolumeUnit.L, BeverageCategory.OTHER),
                    VolumePreset("1 L", 1.0, VolumeUnit.L, BeverageCategory.OTHER),
                    VolumePreset("1.5 L", 1.5, VolumeUnit.L, BeverageCategory.OTHER),
                    VolumePreset("1.75 L", 1.75, VolumeUnit.L, BeverageCategory.OTHER),
                    VolumePreset("2 L", 2.0, VolumeUnit.L, BeverageCategory.OTHER),
                    VolumePreset("3 L", 3.0, VolumeUnit.L, BeverageCategory.OTHER)
                )
            )
        )
    )

    fun defaultsFor(
        category: BeverageCategory,
        system: MeasurementSystem = MeasurementSystem.US
    ): CategoryDefaults {
        val base = categoryDefaults.getValue(category)
        if (system == MeasurementSystem.US) return base
        return when (category) {
            BeverageCategory.BEER -> base.copy(defaultUnit = VolumeUnit.ML, defaultVolume = 330.0)
            BeverageCategory.SELTZER -> base.copy(defaultUnit = VolumeUnit.ML, defaultVolume = 355.0)
            BeverageCategory.WINE -> base.copy(defaultUnit = VolumeUnit.ML, defaultVolume = 750.0)
            BeverageCategory.SPIRITS -> base.copy(defaultUnit = VolumeUnit.ML, defaultVolume = 750.0)
            BeverageCategory.OTHER -> base.copy(defaultUnit = VolumeUnit.ML, defaultVolume = 330.0)
        }
    }

    fun commonSizesFor(category: BeverageCategory, unit: VolumeUnit): List<VolumePreset> =
        defaultsFor(category).commonSizesFor(unit)
}
