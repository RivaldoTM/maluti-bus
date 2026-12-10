package com.example.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

interface AuthManager {
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun registerNewAccount(email: String, password: String, fullName: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun signOut(onComplete: () -> Unit)
}

@Composable
expect fun rememberAuthManager(): AuthManager

@Composable
expect fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color
)
