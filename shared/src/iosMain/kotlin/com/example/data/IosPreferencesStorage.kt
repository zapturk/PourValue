package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import platform.Foundation.NSUserDefaults

class IosPreferencesStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults
) : PreferencesStorage {

    private val knownKeys = listOf(
        "measurement_system",
        "default_volume_unit",
        "currency",
        "standard_drink",
        "display_metric",
        "active_deals",
        "saved_deals"
    )

    private val state = MutableStateFlow(readAll())

    override val valuesFlow: Flow<Map<String, String>> = state.asStateFlow()

    override suspend fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
        state.update { it + (key to value) }
    }

    private fun readAll(): Map<String, String> = buildMap {
        knownKeys.forEach { key ->
            val value = defaults.stringForKey(key)
            if (value != null) {
                put(key, value)
            }
        }
    }
}
