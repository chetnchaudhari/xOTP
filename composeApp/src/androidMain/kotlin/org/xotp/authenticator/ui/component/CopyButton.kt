package org.xotp.authenticator.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.painterResource
import org.xotp.authenticator.util.copyToClipboard
import xotp.composeapp.generated.resources.Res
import xotp.composeapp.generated.resources.ic_copy

@Composable
actual fun CopyButton(text: String, onCopy: () -> Unit) {
    val context = LocalContext.current
    IconButton(
        onClick = {
            copyToClipboard(context, text)
            onCopy()
        },
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_copy),
            contentDescription = "Copy"
        )
    }
}
