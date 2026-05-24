package org.xotp.authenticator.ui.component

import androidx.compose.runtime.*

@Composable
expect fun CopyButton(text: String, onCopy: () -> Unit)
