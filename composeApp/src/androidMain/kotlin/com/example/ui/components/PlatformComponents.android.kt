package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.model.PendingTopUpCheckout

@Composable
actual fun MalutiLottieAnimation(
    resName: String,
    modifier: Modifier,
    iterations: Int
) {
    // resName is something like "lottie_nfc_tap"
    // We assume the caller provides a valid raw resource name matching Android conventions
    val context = androidx.compose.ui.platform.LocalContext.current
    val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId))
    
    LottieAnimation(
        composition = composition,
        iterations = if (iterations == LottieConstants.IterateForever) LottieConstants.IterateForever else iterations,
        isPlaying = true,
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun PaystackWebView(
    checkout: PendingTopUpCheckout,
    onCallbackDetected: () -> Unit,
    onPageLoading: (Boolean) -> Unit,
    modifier: Modifier
) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        onPageLoading(true)
                        if (url != null && url.startsWith("https://standard.paystack.co/close")) {
                            onCallbackDetected()
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        onPageLoading(false)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val targetUrl = request?.url?.toString() ?: return false
                        if (targetUrl.startsWith("https://standard.paystack.co/close")) {
                            onCallbackDetected()
                            return true
                        }
                        return !targetUrl.contains("paystack")
                    }
                }
                loadUrl(checkout.authorizationUrl)
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
