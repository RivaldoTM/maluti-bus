package com.example.security

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

class SecurityPreferences(
    context: Context,
    userId: String
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "maluti_security_$userId",
        Context.MODE_PRIVATE
    )

    fun isCardFrozen(): Boolean = prefs.getBoolean(KEY_CARD_FROZEN, false)

    fun setCardFrozen(frozen: Boolean) {
        prefs.edit().putBoolean(KEY_CARD_FROZEN, frozen).apply()
    }

    fun isCharcoalCyanTheme(): Boolean = prefs.getBoolean(KEY_CHARCOAL_CYAN_THEME, false)

    fun setCharcoalCyanTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CHARCOAL_CYAN_THEME, enabled).apply()
    }

    fun isSimpleMode(): Boolean = prefs.getBoolean(KEY_SIMPLE_MODE, false)

    fun setSimpleMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SIMPLE_MODE, enabled).apply()
    }

    private companion object {
        const val KEY_CARD_FROZEN = "card_frozen"
        const val KEY_CHARCOAL_CYAN_THEME = "charcoal_cyan_theme"
        const val KEY_SIMPLE_MODE = "simple_mode"
    }
}

object SensitiveMasking {

    fun maskZarBalance(amount: Double, isVisible: Boolean): String {
        return if (isVisible) {
            String.format(Locale.US, "R %.2f", amount)
        } else {
            "R ••••"
        }
    }

    fun maskCardNumber(cardNumber: String, isVisible: Boolean): String {
        val cleaned = cardNumber.trim()
        if (isVisible) return cleaned
        val lastFour = cleaned.takeLast(4).ifBlank { "0000" }
        return "•••• •••• •••• $lastFour"
    }

    fun maskPassSuffix(cardNumber: String, isVisible: Boolean): String {
        val cleaned = cardNumber.trim()
        val lastFour = cleaned.takeLast(4).ifBlank { "0000" }
        return if (isVisible) cleaned else "PASS •••$lastFour"
    }
}
