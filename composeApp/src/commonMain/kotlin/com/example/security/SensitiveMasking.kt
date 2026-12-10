package com.example.security

object SensitiveMasking {

    fun maskZarBalance(amount: Double, isVisible: Boolean): String {
        return if (isVisible) {
            // Note: In KMP common code, we'd typically use a multiplatform formatting library 
            // or expect/actual. For now, a simple manual format for the migration.
            val integerPart = amount.toLong()
            val fractionalPart = ((amount - integerPart) * 100).toLong()
            "R $integerPart.${fractionalPart.toString().padStart(2, '0')}"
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
