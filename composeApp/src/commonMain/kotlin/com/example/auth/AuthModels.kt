package com.example.auth

data class PendingRegistrationProfile(
    val holderName: String,
    val homeStop: String,
    val workStop: String,
    val alertsEnabled: Boolean
)
