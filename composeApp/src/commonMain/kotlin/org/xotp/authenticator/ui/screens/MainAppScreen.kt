package org.xotp.authenticator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URI
import java.net.URLDecoder
import kotlinx.coroutines.launch

import org.xotp.authenticator.getPlatform
import org.xotp.authenticator.database.Database
import org.xotp.authenticator.database.OtpAccount
import org.xotp.authenticator.settings.UserSettings
import org.xotp.authenticator.ui.component.*
import org.xotp.authenticator.util.OtpGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(database: Database, userSettings: UserSettings, onThemeChange: () -> Unit) {

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun getAllAccounts(): List<OtpAccount> = database.otpAccountQueries.selectAll().executeAsList()

    var accounts by remember { mutableStateOf(getAllAccounts()) }
    var selectedAccount by remember { mutableStateOf<OtpAccount?>(null) }
    var scannedString by remember { mutableStateOf("") }

    var hideToken by remember { mutableStateOf(userSettings.hideToken) }
    var settingsDrawerOnRight by remember { mutableStateOf(userSettings.settingsDrawerOnRight) }
    var showAccountIcon by remember { mutableStateOf(userSettings.showAccountIcon) }
    var showAccountName by remember { mutableStateOf(userSettings.showAccountName) }
    var showNextOtp by remember { mutableStateOf(userSettings.showNextOtp) }

    var showAddOptionsBottomSheet by remember { mutableStateOf(false) }
    var showAddEntryBottomSheet by remember { mutableStateOf(false) }
    var showEditEntryBottomSheet by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(true) }
    var showInfo by remember { mutableStateOf(false) }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    val filteredAccounts = if (searchQuery.isBlank()) accounts
        else accounts.filter {
            it.issuer.contains(searchQuery, ignoreCase = true) ||
            it.accountName.contains(searchQuery, ignoreCase = true)
        }

    CompositionLocalProvider(LocalLayoutDirection provides if (settingsDrawerOnRight) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                    if (showSettings) {
                        SettingsContent(
                            userSettings = userSettings,
                            onUpdate = {
                                hideToken = userSettings.hideToken
                                settingsDrawerOnRight = userSettings.settingsDrawerOnRight
                                showAccountIcon = userSettings.showAccountIcon
                                showAccountName = userSettings.showAccountName
                                showNextOtp = userSettings.showNextOtp
                                onThemeChange()
                            }
                        )
                    } else if (showInfo) {
                        InfoContent()
                    }
                }
            }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                if (isSearchActive) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = { Text("Search accounts…") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        )
                                    )
                                } else {
                                    Text(
                                        "xOTP",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    isSearchActive = !isSearchActive
                                    if (!isSearchActive) searchQuery = ""
                                }) {
                                    Icon(
                                        if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                                        contentDescription = "Search"
                                    )
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        showSettings = false; showInfo = true
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }) {
                                    Icon(Icons.Filled.Info, contentDescription = "Info")
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        showSettings = true; showInfo = false
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }) {
                                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            scrollBehavior = scrollBehavior,
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            text = { Text("Add Account", fontWeight = FontWeight.Medium) },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            onClick = { showAddOptionsBottomSheet = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        )
                    },
                    modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
                ) { innerPadding ->

                    if (filteredAccounts.isEmpty()) {
                        // Empty state
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(72.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No accounts match \"$searchQuery\""
                                           else "No accounts yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                if (searchQuery.isBlank()) {
                                    Text(
                                        text = "Tap \"Add Account\" to add your first 2FA entry.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
                        ) {
                            item {
                                Text(
                                    text = "${filteredAccounts.size} account${if (filteredAccounts.size != 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                                )
                            }
                            items(filteredAccounts) { account ->
                                OtpAccountCard(
                                    account,
                                    openEditSheet = {
                                        selectedAccount = it
                                        showEditEntryBottomSheet = true
                                    },
                                    onDelete = {
                                        database.otpAccountQueries.deleteAccount(it.id)
                                        accounts = getAllAccounts()
                                        scope.launch { snackbarHostState.showSnackbar("Entry deleted") }
                                    },
                                    onCounterUpdate = {
                                        database.otpAccountQueries.updateCounter(it.id)
                                        accounts = getAllAccounts()
                                    },
                                    onCopy = {
                                        scope.launch { snackbarHostState.showSnackbar("Code copied to clipboard") }
                                    },
                                    hideToken = hideToken,
                                    showAccountIcon = showAccountIcon,
                                    showAccountName = showAccountName,
                                    showNextOtp = showNextOtp,
                                )
                            }
                        }
                    }
                }

                // Bottom sheets
                if (showAddOptionsBottomSheet || showAddEntryBottomSheet || showEditEntryBottomSheet) {
                    ModalBottomSheet(
                        onDismissRequest = {
                            showAddOptionsBottomSheet = false
                            showAddEntryBottomSheet = false
                            showEditEntryBottomSheet = false
                        },
                        sheetState = bottomSheetState,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        modifier = Modifier.imePadding()
                    ) {
                        val scrollState = rememberScrollState()

                        when {
                            showAddOptionsBottomSheet -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Add Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Choose how to add a new 2FA account",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))

                                    if (getPlatform().type == "android") {
                                        QrScanner(onScanned = {
                                            showAddOptionsBottomSheet = false
                                            scannedString = it
                                            showAddEntryBottomSheet = true
                                            true
                                        })
                                    }

                                    OutlinedButton(
                                        onClick = { showAddOptionsBottomSheet = false; showAddEntryBottomSheet = true },
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.Key, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Enter Manually")
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                            }

                            showAddEntryBottomSheet -> {
                                AccountForm(
                                    title = "Add Account",
                                    scannedString = scannedString.also { scannedString = "" },
                                    onSave = { name, issuer, note, secret, type, algo, period, counter, digits ->
                                        database.otpAccountQueries.insertAccount(
                                            accountName = name, issuer = issuer, note = note,
                                            sharedSecret = secret, type = type, hashFunction = algo,
                                            period = period, usageCount = counter, digits = digits,
                                        )
                                        showAddEntryBottomSheet = false
                                        accounts = getAllAccounts()
                                        scope.launch { snackbarHostState.showSnackbar("Account added") }
                                    },
                                    onDismiss = { showAddEntryBottomSheet = false }
                                )
                            }

                            showEditEntryBottomSheet -> {
                                val acc = selectedAccount
                                if (acc != null) {
                                    AccountForm(
                                        title = "Edit Account",
                                        initial = acc,
                                        onSave = { name, issuer, note, secret, type, algo, period, counter, digits ->
                                            database.otpAccountQueries.editAccount(
                                                accountName = name, issuer = issuer, note = note,
                                                sharedSecret = secret, type = type, hashFunction = algo,
                                                period = period, usageCount = counter, digits = digits,
                                                id = acc.id
                                            )
                                            showEditEntryBottomSheet = false
                                            accounts = getAllAccounts()
                                            scope.launch { snackbarHostState.showSnackbar("Account updated") }
                                        },
                                        onDismiss = { showEditEntryBottomSheet = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── Shared account form (add + edit) ───────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountForm(
    title: String,
    scannedString: String = "",
    initial: OtpAccount? = null,
    onSave: (name: String, issuer: String, note: String?, secret: String,
             type: String, algo: String, period: Long, counter: Long, digits: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var accountName by remember { mutableStateOf(initial?.accountName ?: "") }
    var issuer by remember { mutableStateOf(initial?.issuer ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var sharedSecret by remember { mutableStateOf(initial?.sharedSecret ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "TOTP") }
    var hashFunction by remember { mutableStateOf(initial?.hashFunction ?: "SHA1") }
    var periodInput by remember { mutableStateOf(initial?.period?.toString() ?: "30") }
    var usageCountInput by remember { mutableStateOf(initial?.usageCount?.toString() ?: "0") }
    var digits by remember { mutableStateOf(initial?.digits ?: 6L) }
    var secretVisible by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var secretError by remember { mutableStateOf(false) }
    var periodError by remember { mutableStateOf(false) }
    var counterError by remember { mutableStateOf(false) }

    // Pre-fill from QR scan
    if (scannedString.isNotEmpty()) {
        val p = parseOtpUrl(scannedString)
        accountName = p["accountName"] ?: accountName
        issuer = p["issuer"] ?: issuer
        sharedSecret = p["secret"] ?: sharedSecret
        hashFunction = p["algorithm"] ?: hashFunction
        periodInput = p["period"] ?: periodInput
        digits = p["digits"]?.toLongOrNull() ?: digits
    }

    val typeOptions = listOf("TOTP", "HOTP")
    val algoOptions = listOf("SHA1", "SHA256", "SHA512")
    val digitOptions = listOf(6L, 8L)

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        HorizontalDivider()

        // Account Name
        OutlinedTextField(
            value = accountName,
            onValueChange = { accountName = it; nameError = false },
            label = { Text("Account Name *") },
            leadingIcon = { Icon(Icons.Outlined.Person, null) },
            isError = nameError,
            supportingText = if (nameError) {{ Text("Required") }} else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        )

        // Issuer
        OutlinedTextField(
            value = issuer,
            onValueChange = { issuer = it },
            label = { Text("Issuer / Service") },
            leadingIcon = { Icon(Icons.Outlined.Place, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        )

        // Note
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            leadingIcon = { Icon(Icons.Outlined.List, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        )

        // Secret
        OutlinedTextField(
            value = sharedSecret,
            onValueChange = { sharedSecret = it.trim().uppercase(); secretError = false },
            label = { Text("Secret Key *") },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
            isError = secretError,
            supportingText = if (secretError) {{ Text("Required — paste your base32 secret") }} else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (!secretVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                IconButton(onClick = { secretVisible = !secretVisible }) {
                    Icon(
                        if (secretVisible) Icons.Outlined.VisibilityOff
                        else Icons.Outlined.Visibility,
                        null
                    )
                }
            },
        )

        // Type
        SectionLabel("Type")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            typeOptions.forEachIndexed { i, option ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(i, typeOptions.size),
                    onClick = { type = option },
                    selected = type == option,
                ) { Text(option) }
            }
        }

        // Hash function
        SectionLabel("Algorithm")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            algoOptions.forEachIndexed { i, option ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(i, algoOptions.size),
                    onClick = { hashFunction = option },
                    selected = hashFunction == option,
                ) { Text(option) }
            }
        }

        // Digits
        SectionLabel("Digits")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            digitOptions.forEachIndexed { i, d ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(i, digitOptions.size),
                    onClick = { digits = d },
                    selected = digits == d,
                ) { Text("$d digits") }
            }
        }

        // Period / Counter
        if (type == "TOTP") {
            OutlinedTextField(
                value = periodInput,
                onValueChange = {
                    periodInput = it.filter { char -> char.isDigit() }
                    periodError = false
                },
                label = { Text("Period (seconds) *") },
                isError = periodError,
                supportingText = if (periodError) {{ Text("Required") }} else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            )
        } else {
            OutlinedTextField(
                value = usageCountInput,
                onValueChange = {
                    usageCountInput = it.filter { char -> char.isDigit() }
                    counterError = false
                },
                label = { Text("Initial Counter *") },
                isError = counterError,
                supportingText = if (counterError) {{ Text("Required") }} else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Cancel") }

            Button(
                onClick = {
                    nameError = accountName.isBlank()
                    secretError = sharedSecret.isBlank()
                    periodError = type == "TOTP" && periodInput.isBlank()
                    counterError = type == "HOTP" && usageCountInput.isBlank()

                    if (!nameError && !secretError && !periodError && !counterError) {
                        onSave(
                            accountName.trim(),
                            issuer.trim(),
                            note.trim().takeIf { it.isNotBlank() },
                            sharedSecret.trim(),
                            type,
                            hashFunction,
                            if (type == "TOTP") periodInput.toLongOrNull() ?: 30L else 30L,
                            if (type == "HOTP") usageCountInput.toLongOrNull() ?: 0L else 0L,
                            digits
                        )
                    }
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(if (initial == null) "Add" else "Save", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 2.dp)
    )
}

// ─── URL parsing ────────────────────────────────────────────────────────────

fun parseOtpUrl(otpUrl: String): Map<String, String> {
    val otpParams = mutableMapOf<String, String>()
    try {
        val uri = URI(otpUrl)
        val path = uri.path.substringAfterLast("/")
        var accountName = URLDecoder.decode(path, "UTF-8")
        val query = uri.query ?: ""
        for (param in query.split("&")) {
            val eqIndex = param.indexOf('=')
            if (eqIndex > 0) {
                val key = URLDecoder.decode(param.substring(0, eqIndex), "UTF-8")
                val value = URLDecoder.decode(param.substring(eqIndex + 1), "UTF-8")
                otpParams[key] = value
            }
        }
        if (accountName.contains(":")) {
            val parts = accountName.split(":", limit = 2)
            val extractedIssuer = parts[0].trim()
            val extractedName = parts[1].trim()
            otpParams["issuer"] = extractedIssuer
            accountName = extractedName
        }
        otpParams["accountName"] = accountName
    } catch (e: Exception) {
        println("Error parsing OTP URL: ${e.message}")
    }
    return otpParams
}

fun determineOtpType(otpParams: Map<String, String>): String =
    if (otpParams.containsKey("period")) "TOTP" else "HOTP"
