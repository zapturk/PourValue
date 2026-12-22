package com.example.data

import java.io.File
import java.util.Properties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * File-backed [PreferencesStorage] for Desktop using a Java [Properties] file.
 */
class DesktopPreferencesStorage(
    private val storageFile: File = defaultStorageFile()
) : PreferencesStorage {

    private val lock = Any()
    private val properties = Properties()
    private val state = MutableStateFlow(loadInitial())

    override val valuesFlow: Flow<Map<String, String>> = state.asStateFlow()

    override suspend fun putString(key: String, value: String) {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                properties.setProperty(key, value)
                storageFile.parentFile?.mkdirs()
                storageFile.outputStream().use { out ->
                    properties.store(out, "PourValue preferences")
                }
            }
        }
        state.update { it + (key to value) }
    }

    private fun loadInitial(): Map<String, String> = synchronized(lock) {
        if (storageFile.exists()) {
            runCatching {
                storageFile.inputStream().use { input ->
                    properties.load(input)
                }
            }
        }
        buildMap {
            for (name in properties.stringPropertyNames()) {
                properties.getProperty(name)?.let { put(name, it) }
            }
        }
    }

    companion object {
        private fun defaultStorageFile(): File {
            val home = System.getProperty("user.home")
            val osName = System.getProperty("os.name").orEmpty()
            val dir = if (osName.contains("Mac", ignoreCase = true)) {
                File(home, "Library/Application Support/PourValue")
            } else {
                File(home, ".pourvalue")
            }
            return File(dir, "preferences.properties")
        }
    }
}
