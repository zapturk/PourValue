package com.example.platform

import androidx.compose.runtime.Composable

expect fun randomDealId(): String

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
