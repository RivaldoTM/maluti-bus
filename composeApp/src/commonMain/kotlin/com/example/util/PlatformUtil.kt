package com.example.util

import androidx.compose.runtime.Composable

interface PlatformManager {
    fun openNfcSettings()
}

@Composable
expect fun rememberPlatformManager(): PlatformManager

interface NfcScanner {
    fun startScanning(onTagScanned: (String) -> Unit)
    fun stopScanning()
}

@Composable
expect fun rememberNfcScanner(): NfcScanner
