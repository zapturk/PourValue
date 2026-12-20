package com.example.data

import com.example.model.CurrencyOption
import com.example.model.DisplayMetric
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class UserPreferences(
    val defaultVolumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val currency: CurrencyOption = CurrencyOption.USD,
    val standardDrinkStandard: StandardDrinkStandard = StandardDrinkStandard.US,
    val displayMetric: DisplayMetric = DisplayMetric.PER_STANDARD_DRINK
)

interface PreferencesStorage {
    val valuesFlow: Flow<Map<String, String>>
    suspend fun putString(key: String, value: String)
}

class UserPreferencesRepository(private val storage: PreferencesStorage) {

    private object Keys {
        const val DEFAULT_VOLUME_UNIT = "default_volume_unit"
        const val CURRENCY = "currency"
        const val STANDARD_DRINK = "standard_drink"
        const val DISPLAY_METRIC = "display_metric"
    }

    val preferencesFlow: Flow<UserPreferences> = storage.valuesFlow.map { prefs ->
        UserPreferences(
            defaultVolumeUnit = VolumeUnit.fromNameOrDefault(prefs[Keys.DEFAULT_VOLUME_UNIT]),
            currency = CurrencyOption.fromNameOrDefault(prefs[Keys.CURRENCY]),
            standardDrinkStandard = StandardDrinkStandard.fromNameOrDefault(prefs[Keys.STANDARD_DRINK]),
            displayMetric = DisplayMetric.fromNameOrDefault(prefs[Keys.DISPLAY_METRIC])
        )
    }

    suspend fun setDefaultVolumeUnit(unit: VolumeUnit) {
        storage.putString(Keys.DEFAULT_VOLUME_UNIT, unit.name)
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
}
