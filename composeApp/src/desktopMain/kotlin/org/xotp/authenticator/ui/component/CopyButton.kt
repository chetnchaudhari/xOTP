package org.xotp.authenticator.ui.component

import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import org.jetbrains.compose.resources.painterResource
import xotp.composeapp.generated.resources.Res
import xotp.composeapp.generated.resources.ic_copy
import org.xotp.authenticator.util.copyToClipboard
import androidx.compose.material3.Icon

@Composable
actual fun CopyButton(text: String, onCopy: () -> Unit) {
    IconButton(
        onClick = {
            copyToClipboard("", text)
            onCopy()
        },
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_copy),
            contentDescription = "Copy"
        )
    }
}
