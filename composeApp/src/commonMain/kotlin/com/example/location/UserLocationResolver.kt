package com.example.location

import androidx.compose.runtime.Composable

@Composable
expect fun rememberLocationResolver(): UserLocationResolver

interface UserLocationResolver {
    suspend fun resolveCurrentStop(fallbackHomeStop: String): UserLocationState
    fun hasLocationPermission(): Boolean
}
