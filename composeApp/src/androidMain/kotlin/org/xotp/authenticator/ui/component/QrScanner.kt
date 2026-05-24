package org.xotp.authenticator.ui.component

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp

import org.publicvalue.multiplatform.qrcode.CameraPosition
import org.publicvalue.multiplatform.qrcode.CodeType
import org.publicvalue.multiplatform.qrcode.ScannerWithPermissions

@Composable
actual fun QrScanner(onScanned: (String) -> Boolean) {
    Box(modifier = Modifier.size(300.dp).padding(top = 12.dp)) {
        ScannerWithPermissions(
            onScanned = onScanned,
            types = listOf(CodeType.QR),
            modifier = Modifier.clip(RoundedCornerShape(16.dp))
        )
    }
}
