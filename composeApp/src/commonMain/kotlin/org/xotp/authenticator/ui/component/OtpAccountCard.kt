package org.xotp.authenticator.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.xotp.authenticator.database.OtpAccount
import org.xotp.authenticator.ui.theme.TokenBlue
import org.xotp.authenticator.ui.theme.TokenRed
import org.xotp.authenticator.util.OtpGenerator
import org.xotp.authenticator.util.copyToClipboard
import qrgenerator.qrkitpainter.rememberQrKitPainter
import xotp.composeapp.generated.resources.Res
import xotp.composeapp.generated.resources.ic_qr_code
import java.time.Instant

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OtpAccountCard(
    otpAccount: OtpAccount,
    openEditSheet: (OtpAccount) -> Unit,
    onDelete: (OtpAccount) -> Unit,
    onCounterUpdate: (OtpAccount) -> Unit,
    onCopy: () -> Unit,
    hideToken: Boolean,
    showAccountIcon: Boolean,
    showAccountName: Boolean,
    showNextOtp: Boolean,
) {
    val period = otpAccount.period?.toInt() ?: 30

    fun genTotp() = OtpGenerator.generateTotpCode(
        otpAccount.sharedSecret, "Hmac${otpAccount.hashFunction}", otpAccount.period, otpAccount.digits
    )
    fun genHotp(c: Long) = OtpGenerator.generateHotpCode(
        otpAccount.sharedSecret, c, "Hmac${otpAccount.hashFunction}", otpAccount.digits
    )
    fun genNextTotp() = OtpGenerator.generateNextTOTP(
        otpAccount.sharedSecret, "Hmac${otpAccount.hashFunction}", otpAccount.period, otpAccount.digits
    )
    fun genNextHotp(c: Long) = OtpGenerator.generateNextHOTP(
        otpAccount.sharedSecret, c, "Hmac${otpAccount.hashFunction}", otpAccount.digits
    )

    var otpCode by remember(otpAccount.sharedSecret, otpAccount.hashFunction, otpAccount.period, otpAccount.digits, otpAccount.usageCount) {
        mutableStateOf(if (otpAccount.type == "TOTP") genTotp() else genHotp(otpAccount.usageCount ?: 0L))
    }
    var nextOtpCode by remember(otpAccount.sharedSecret, otpAccount.hashFunction, otpAccount.period, otpAccount.digits, otpAccount.usageCount) {
        mutableStateOf(if (otpAccount.type == "TOTP") genNextTotp() else genNextHotp(otpAccount.usageCount ?: 0L))
    }
    var countdown by remember(otpAccount.period) { mutableStateOf(period - (Instant.now().epochSecond % period).toInt()) }
    var countdownProgress by remember(otpAccount.period) { mutableStateOf(countdown.toFloat() / period) }

    if (otpAccount.type == "TOTP") {
        LaunchedEffect(otpAccount.sharedSecret, otpAccount.hashFunction, otpAccount.period, otpAccount.digits) {
            while (true) {
                delay(10)
                countdown = period - (Instant.now().epochSecond % period).toInt()
                if (countdown == period) {
                    otpCode = genTotp()
                    nextOtpCode = genNextTotp()
                }
                countdownProgress = countdown.toFloat() / period
            }
        }
    }

    var masked by remember { mutableStateOf(hideToken) }
    if (hideToken) {
        LaunchedEffect(masked) {
            if (!masked) { delay(5000); masked = true }
        }
    }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val isExpiring = countdown <= 5 && otpAccount.type == "TOTP"
    val tokenColor = if (isExpiring) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    // Avatar color from issuer name hash
    val avatarColors = listOf(
        Color(0xFF5C6BC0), Color(0xFF26A69A), Color(0xFF42A5F5),
        Color(0xFFAB47BC), Color(0xFF66BB6A), Color(0xFFEC407A),
        Color(0xFFFF7043), Color(0xFF8D6E63)
    )
    val avatarColor = avatarColors[(otpAccount.issuer.hashCode().and(0x7FFFFFFF)) % avatarColors.size]

    val animatedProgress by animateFloatAsState(
        targetValue = countdownProgress,
        animationSpec = tween(durationMillis = 900, easing = LinearEasing)
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(
                onClick = { if (hideToken) masked = !masked },
                onLongClick = { dropdownExpanded = true }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 10.dp)
            ) {
                // Avatar
                if (showAccountIcon) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(avatarColor)
                    ) {
                        Text(
                            text = otpAccount.issuer.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                }

                // Labels + code
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = otpAccount.issuer,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (showAccountName && otpAccount.accountName.isNotBlank()) {
                        Text(
                            text = otpAccount.accountName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    val displayCode = if (masked && hideToken)
                        otpCode.chunked(3).joinToString(" ") { "• • •" }
                    else
                        otpCode.chunked(3).joinToString("  ")

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayCode,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Monospace,
                            color = tokenColor,
                            letterSpacing = 1.sp,
                        )
                        if (hideToken) {
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = { masked = !masked },
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = if (masked) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (showNextOtp) {
                        val nextDisplay = if (masked && hideToken)
                            nextOtpCode.chunked(3).joinToString(" ") { "• • •" }
                        else
                            nextOtpCode.chunked(3).joinToString("  ")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Next: ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = nextDisplay,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Action buttons
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Countdown badge (TOTP only)
                    if (otpAccount.type == "TOTP") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isExpiring) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.primaryContainer
                                )
                        ) {
                            Text(
                                text = countdown.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isExpiring) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (otpAccount.type == "HOTP") {
                        IconButton(onClick = {
                            onCounterUpdate(otpAccount)
                            otpCode = genHotp((otpAccount.usageCount ?: 0L) + 1)
                        }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Next HOTP",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    CopyButton(otpCode, onCopy)
                    Box {
                        IconButton(onClick = { dropdownExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Share QR Code") },
                                leadingIcon = { Icon(painterResource(Res.drawable.ic_qr_code), null) },
                                onClick = { showQrDialog = true; dropdownExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                                onClick = { openEditSheet(otpAccount); dropdownExpanded = false }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { showDeleteDialog = true; dropdownExpanded = false }
                            )
                        }
                    }
                }
            }

            // Progress bar (TOTP)
            if (otpAccount.type == "TOTP") {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = if (isExpiring) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }
        }
    }

    // Delete dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Entry?") },
            text = { Text("\"${otpAccount.issuer}\" will be permanently removed. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(otpAccount); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    // QR dialog
    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Share via QR Code") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Scan to import ${otpAccount.issuer} into another authenticator",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)
                    ) {
                        val painter = rememberQrKitPainter(data = generateOtpString(otpAccount))
                        Image(painter = painter, contentDescription = null, modifier = Modifier.size(180.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showQrDialog = false }) { Text("Done") }
            }
        )
    }
}

fun generateOtpString(otpAccount: OtpAccount): String {
    val type = otpAccount.type.lowercase()
    return "otpauth://$type/${otpAccount.accountName}" +
        "?secret=${otpAccount.sharedSecret}" +
        "&issuer=${otpAccount.issuer}" +
        "&algorithm=${otpAccount.hashFunction}" +
        "&digits=${otpAccount.digits}" +
        "&period=${otpAccount.period}"
}
