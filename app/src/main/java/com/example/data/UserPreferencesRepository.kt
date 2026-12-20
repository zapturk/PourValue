package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CurrencyOption
import com.example.model.DisplayMetric
import com.example.model.StandardDrinkStandard
import com.example.model.VolumeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pour_value_prefs")

data class UserPreferences(
    val defaultVolumeUnit: VolumeUnit = VolumeUnit.FL_OZ,
    val currency: CurrencyOption = CurrencyOption.USD,
    val standardDrinkStandard: StandardDrinkStandard = StandardDrinkStandard.US,
    val displayMetric: DisplayMetric = DisplayMetric.PER_STANDARD_DRINK
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_VOLUME_UNIT = stringPreferencesKey("default_volume_unit")
        val CURRENCY = stringPreferencesKey("currency")
        val STANDARD_DRINK = stringPreferencesKey("standard_drink")
        val DISPLAY_METRIC = stringPreferencesKey("display_metric")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            defaultVolumeUnit = VolumeUnit.fromNameOrDefault(prefs[Keys.DEFAULT_VOLUME_UNIT]),
            currency = CurrencyOption.fromNameOrDefault(prefs[Keys.CURRENCY]),
            standardDrinkStandard = StandardDrinkStandard.fromNameOrDefault(prefs[Keys.STANDARD_DRINK]),
            displayMetric = DisplayMetric.fromNameOrDefault(prefs[Keys.DISPLAY_METRIC])
        )
    }

    suspend fun setDefaultVolumeUnit(unit: VolumeUnit) {
        context.dataStore.edit { it[Keys.DEFAULT_VOLUME_UNIT] = unit.name }
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency.name }
    }

    suspend fun setStandardDrinkStandard(standard: StandardDrinkStandard) {
        context.dataStore.edit { it[Keys.STANDARD_DRINK] = standard.name }
    }

    suspend fun setDisplayMetric(metric: DisplayMetric) {
        context.dataStore.edit { it[Keys.DISPLAY_METRIC] = metric.name }
    }
}
