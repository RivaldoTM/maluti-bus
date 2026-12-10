package com.example.ui.haptics

import androidx.compose.runtime.Composable

interface MalutiHaptics {
    fun tap()
    fun confirm()
    fun reject()
    fun lockToggle()
    fun cardFlip()
}

@Composable
expect fun rememberMalutiHaptics(): MalutiHaptics
