package org.xotp.authenticator.ui.component

import androidx.compose.runtime.*

@Composable
expect fun QrScanner(onScanned: (String) -> Boolean)
