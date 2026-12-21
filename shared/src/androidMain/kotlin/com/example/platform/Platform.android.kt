package com.example.platform

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import java.util.UUID

actual fun randomDealId(): String = UUID.randomUUID().toString()

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
