package com.example.util

import android.app.Activity
import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidPlatformManager(private val activity: Activity) : PlatformManager {
    override fun openNfcSettings() {
        try {
            activity.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
        } catch (_: Exception) {}
    }
}

@Composable
actual fun rememberPlatformManager(): PlatformManager {
    val context = LocalContext.current
    return remember(context) { AndroidPlatformManager(context as Activity) }
}

class AndroidNfcScanner(
    private val activity: Activity,
    private val nfcAdapter: NfcAdapter?
) : NfcScanner {
    override fun startScanning(onTagScanned: (String) -> Unit) {
        if (nfcAdapter == null || !nfcAdapter.isEnabled) return
        
        val callback = NfcAdapter.ReaderCallback { tag ->
            val hexId = tag.id?.joinToString("") { "%02X".format(it) } ?: "MALUTI-TAG"
            activity.runOnUiThread { onTagScanned(hexId) }
        }
        
        val flags = NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V
        
        nfcAdapter.enableReaderMode(activity, callback, flags, Bundle())
    }

    override fun stopScanning() {
        try {
            nfcAdapter?.disableReaderMode(activity)
        } catch (_: Exception) {}
    }
}

@Composable
actual fun rememberNfcScanner(): NfcScanner {
    val context = LocalContext.current
    val activity = context as Activity
    val adapter = remember(context) { NfcAdapter.getDefaultAdapter(context) }
    return remember(activity, adapter) { AndroidNfcScanner(activity, adapter) }
}
