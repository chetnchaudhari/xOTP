package org.xotp.authenticator.util

import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context

actual fun copyToClipboard(context: Any, text: String) {
    val androidContext = context as? Context ?: return
    val clipboardManager = androidContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("label", text)
    clipboardManager.setPrimaryClip(clip)
}
