package com.example

import androidx.compose.ui.window.ComposeUIViewController
import com.example.data.IosPreferencesStorage

fun MainViewController() = ComposeUIViewController {
    PourValueRoot(preferencesStorage = IosPreferencesStorage())
}
