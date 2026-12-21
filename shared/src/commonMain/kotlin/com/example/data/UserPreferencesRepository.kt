package com.example.data

import com.example.model.CurrencyOption
import com.example.model.DisplayMetric
import com.example.model.DrinkDeal
import com.example.model.MeasurementSystem
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class UserPreferences(
    val measurementSystem: MeasurementSystem = MeasurementSystem.US,
    val currency: CurrencyOption = CurrencyOption.USD,
    val standardDrinkStandard: StandardDrinkStandard = StandardDrinkStandard.US,
    val displayMetric: DisplayMetric = DisplayMetric.PER_STANDARD_DRINK
) {
    val defaultVolumeUnit: VolumeUnit
        get() = measurementSystem.defaultDisplayUnit
}

interface PreferencesStorage {
    val valuesFlow: Flow<Map<String, String>>
    suspend fun putString(key: String, value: String)
}

class UserPreferencesRepository(private val storage: PreferencesStorage) {

    private object Keys {
        const val MEASUREMENT_SYSTEM = "measurement_system"
        const val DEFAULT_VOLUME_UNIT = "default_volume_unit"
        const val CURRENCY = "currency"
        const val STANDARD_DRINK = "standard_drink"
        const val DISPLAY_METRIC = "display_metric"
        const val ACTIVE_DEALS = "active_deals"
        const val SAVED_DEALS = "saved_deals"
    }

    val preferencesFlow: Flow<UserPreferences> = storage.valuesFlow.map { prefs ->
        UserPreferences(
            measurementSystem = MeasurementSystem.fromNameOrLegacy(
                systemName = prefs[Keys.MEASUREMENT_SYSTEM],
                legacyUnitName = prefs[Keys.DEFAULT_VOLUME_UNIT]
            ),
            currency = CurrencyOption.fromNameOrDefault(prefs[Keys.CURRENCY]),
            standardDrinkStandard = StandardDrinkStandard.fromNameOrDefault(prefs[Keys.STANDARD_DRINK]),
            displayMetric = DisplayMetric.fromNameOrDefault(prefs[Keys.DISPLAY_METRIC])
        )
    }

    val activeDealsFlow: Flow<List<DrinkDeal>> = storage.valuesFlow.map { prefs ->
        DealCodec.decode(prefs[Keys.ACTIVE_DEALS])
    }

    val savedDealsFlow: Flow<List<DrinkDeal>> = storage.valuesFlow.map { prefs ->
        DealCodec.decode(prefs[Keys.SAVED_DEALS])
    }

    suspend fun setMeasurementSystem(system: MeasurementSystem) {
        storage.putString(Keys.MEASUREMENT_SYSTEM, system.name)
        storage.putString(Keys.DEFAULT_VOLUME_UNIT, system.defaultDisplayUnit.name)
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        storage.putString(Keys.CURRENCY, currency.name)
    }

    suspend fun setStandardDrinkStandard(standard: StandardDrinkStandard) {
        storage.putString(Keys.STANDARD_DRINK, standard.name)
    }

    suspend fun setDisplayMetric(metric: DisplayMetric) {
        storage.putString(Keys.DISPLAY_METRIC, metric.name)
    }

    suspend fun saveActiveDeals(deals: List<DrinkDeal>) {
        storage.putString(Keys.ACTIVE_DEALS, DealCodec.encode(deals))
    }

    suspend fun saveFavoriteDeals(deals: List<DrinkDeal>) {
        storage.putString(Keys.SAVED_DEALS, DealCodec.encode(deals))
    }
}
