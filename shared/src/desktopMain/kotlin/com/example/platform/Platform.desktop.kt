package com.example.platform

import androidx.compose.runtime.Composable
import java.util.UUID

actual fun randomDealId(): String = UUID.randomUUID().toString()

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop has no system back button; navigation is handled by UI controls.
}
