package com.example.platform

import androidx.compose.runtime.Composable
import platform.Foundation.NSUUID

actual fun randomDealId(): String = NSUUID().UUIDString

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS uses native tab selection / swipe gestures rather than a hardware back button.
}
