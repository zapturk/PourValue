package com.example

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.data.DesktopPreferencesStorage
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "PourValue",
        state = rememberWindowState(width = 460.dp, height = 840.dp)
    ) {
        LaunchedEffect(window) {
            window.minimumSize = Dimension(420, 640)
        }
        PourValueRoot(preferencesStorage = DesktopPreferencesStorage())
    }
}
