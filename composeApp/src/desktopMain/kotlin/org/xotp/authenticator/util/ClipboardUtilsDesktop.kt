package org.xotp.authenticator.util

actual fun copyToClipboard(context: Any, text: String) {
    val stringSelection = java.awt.datatransfer.StringSelection(text)
    java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(stringSelection, null)
}
