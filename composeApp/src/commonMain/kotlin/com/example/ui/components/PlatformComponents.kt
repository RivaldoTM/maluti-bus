package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.PendingTopUpCheckout

@Composable
expect fun MalutiLottieAnimation(
    resName: String,
    modifier: Modifier = Modifier,
    iterations: Int = 1
)

@Composable
expect fun PaystackWebView(
    checkout: PendingTopUpCheckout,
    onCallbackDetected: () -> Unit,
    onPageLoading: (Boolean) -> Unit,
    modifier: Modifier = Modifier
)
