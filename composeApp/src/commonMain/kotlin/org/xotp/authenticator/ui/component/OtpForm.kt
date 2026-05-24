// package org.xotp.authenticator.ui.component
//
// import androidx.compose.foundation.layout.Column
// import androidx.compose.foundation.layout.Row
// import androidx.compose.foundation.layout.fillMaxWidth
// import androidx.compose.foundation.layout.imePadding
// import androidx.compose.foundation.layout.imePadding
// import androidx.compose.foundation.layout.padding
// import androidx.compose.foundation.text.KeyboardOptions
// import androidx.compose.material3.Button
// import androidx.compose.material3.OutlinedTextField
// import androidx.compose.material3.SegmentedButton
// import androidx.compose.material3.SegmentedButtonDefaults
// import androidx.compose.material3.SingleChoiceSegmentedButtonRow
// import androidx.compose.material3.Text
// import androidx.compose.runtime.*
// import androidx.compose.ui.Alignment
// import androidx.compose.ui.Modifier
// import androidx.compose.ui.text.input.ImeAction
// import androidx.compose.ui.text.input.KeyboardCapitalization
// import androidx.compose.ui.text.input.KeyboardType
// import androidx.compose.ui.unit.dp
// import androidx.compose.ui.unit.sp
//
// import kotlinx.coroutines.CoroutineScope
// import kotlinx.coroutines.launch
//
// import org.xotp.authenticator.database.OtpAccount
// import org.xotp.authenticator.database.OtpAccountQueries
//
// @Composable
// fun OtpForm(otpAccount: OtpAccount?, queries: OtpAccountQueries, scope: CoroutineScope) {
//     var accountName by remember { mutableStateOf(otpAccount?.accountName ?: "") }
//     var issuer by remember { mutableStateOf(otpAccount?.issuer ?: "") }
//     var note by remember { mutableStateOf(otpAccount?.note ?: "") }
//     var sharedSecret by remember { mutableStateOf(otpAccount?.sharedSecret ?: "") }
//     var type by remember { mutableStateOf(otpAccount?.type ?: "TOTP") }
//     var hashFunction by remember { mutableStateOf(otpAccount?.hashFunction ?: "SHA1") }
//     var period by remember { mutableStateOf(otpAccount?.period ?: 30L) }
//     var usageCount by remember { mutableStateOf(otpAccount?.usageCount ?: 0L) }
//     var digits by remember { mutableStateOf(otpAccount?.digits ?: 6L) }
//
//     var selectedTypeIndex by remember { mutableStateOf(if (type == "HOTP") 1 else 0) }
//     val typeOptions = listOf("TOTP", "HOTP")
//
//     var selectedHashFunctionIndex by remember { mutableStateOf(
//         if (hashFunction == "SHA1") 
//             0
//         else if (hashFunction == "SHA256") 
//             1
//         else
//             2
//         ) }
//         val hashFunctionOptions = listOf("SHA1", "SHA256", "SHA512")
//
//         Column(
//             modifier = Modifier
//             .fillMaxWidth()
//             .imePadding(),
//             horizontalAlignment = Alignment.CenterHorizontally,
//         ) {
//             Text("Add New Entry", fontSize = 24.sp)
//             OutlinedTextField(
//                 label = { Text("Account Name") },
//                 value = accountName,
//                 onValueChange = { accountName = it },
//                 keyboardOptions = KeyboardOptions(
//                     capitalization = KeyboardCapitalization.Sentences,
//                     imeAction = ImeAction.Next,
//                 ),
//                 singleLine = true,
//                 modifier = Modifier
//                 .fillMaxWidth()
//                 .padding(horizontal = 24.dp)
//             )
//             OutlinedTextField(
//                 label = { Text("Issuer") },
//                 value = issuer,
//                 onValueChange = { issuer = it },
//                 keyboardOptions = KeyboardOptions(
//                     capitalization = KeyboardCapitalization.Sentences,
//                     imeAction = ImeAction.Next,
//                 ),
//                 singleLine = true,
//                 modifier = Modifier
//                 .fillMaxWidth()
//                 .padding(horizontal = 24.dp)
//             )
//             OutlinedTextField(
//                 label = { Text("Note") },
//                 value = note,
//                 onValueChange = { note = it },
//                 keyboardOptions = KeyboardOptions(
//                     capitalization = KeyboardCapitalization.Sentences,
//                     imeAction = ImeAction.Next,
//                 ),
//                 singleLine = true,
//                 modifier = Modifier
//                 .fillMaxWidth()
//                 .padding(horizontal = 24.dp)
//             )
//             OutlinedTextField(
//                 label = { Text("Secret") },
//                 value = sharedSecret,
//                 onValueChange = { sharedSecret = it },
//                 keyboardOptions = KeyboardOptions(
//                     imeAction = ImeAction.Next,
//                 ),
//                 singleLine = true,
//                 modifier = Modifier
//                 .fillMaxWidth()
//                 .padding(horizontal = 24.dp)
//             )
//             Column(
//                 modifier = Modifier.padding(horizontal = 24.dp),
//             ) {
//                 Text("Type")
//                 SingleChoiceSegmentedButtonRow(
//                     modifier = Modifier
//                     .fillMaxWidth()
//                 ) {
//                     typeOptions.forEachIndexed { index, option ->
//                         SegmentedButton(
//                             shape = SegmentedButtonDefaults.itemShape(index = index, count = typeOptions.size),
//                             onClick = {
//                                 type = option
//                                 selectedTypeIndex = index
//                             },
//                             selected = index == selectedTypeIndex
//                         ) {
//                             Text(option)
//                         }
//                     }
//                 }
//             }
//             Column(
//                 modifier = Modifier.padding(horizontal = 24.dp),
//             ) {
//                 Text("Hash Function")
//                 SingleChoiceSegmentedButtonRow(
//                     modifier = Modifier
//                     .fillMaxWidth()
//                 ) {
//                     hashFunctionOptions.forEachIndexed { index, option ->
//                         SegmentedButton(
//                             shape = SegmentedButtonDefaults.itemShape(index = index, count = hashFunctionOptions.size),
//                             onClick = {
//                                 hashFunction = option
//                                 selectedHashFunctionIndex = index
//                             },
//                             selected = index == selectedHashFunctionIndex
//                         ) {
//                             Text(option)
//                         }
//                     }
//                 }
//             }
//             Row (
//                 modifier = Modifier.padding(horizontal = 24.dp)
//             ) {
//                 OutlinedTextField(
//                     label = { Text(
//                         if (type == "TOTP") {
//                             "Period"
//                         } else {
//                             "Usage Count"
//                         }
//                     ) },
//                     value = if (type == "TOTP") {
//                         period.toString()
//                     } else {
//                         usageCount.toString()
//                     },
//                     onValueChange = { 
//                         if (type == "TOTP") {
//                             period = it.toLongOrNull() ?: 30L
//                         } else {
//                             usageCount = it.toLongOrNull() ?: 0L
//                         }
//                     },
//                     keyboardOptions = KeyboardOptions(
//                         keyboardType = KeyboardType.Decimal,
//                         imeAction = ImeAction.Next,
//                     ),
//                     singleLine = true,
//                     modifier = Modifier
//                     .weight(1f)
//                     .padding(end = 6.dp)
//                 )
//                 OutlinedTextField(
//                     label = { Text("Digits") },
//                     value = digits.toString(),
//                     onValueChange = { digits = it.toLongOrNull() ?: 6L },
//                     keyboardOptions = KeyboardOptions(
//                         keyboardType = KeyboardType.Decimal,
//                         imeAction = ImeAction.Next,
//                     ),
//                     singleLine = true,
//                     modifier = Modifier
//                     .weight(1f)
//                     .padding(end = 6.dp)
//                 )
//             }
//             Button(
//                 onClick = {
//                     scope.launch {
//                         database.otpAccountQueries.insertAccount(
//                             accountName = accountName,
//                             issuer = issuer,
//                             note = note,
//                             sharedSecret = sharedSecret, 
//                             type = type,
//                             hashFunction = hashFunction,
//                             period = period,
//                             usageCount = usageCount,
//                             digits = digits,
//                         )
//                         showAddEntryBottomSheet = false
//                         accounts = getAllAccounts()
//                         snackbarHostState.showSnackbar("Added New Entry")
//                     }
//                 }
//             ) {
//                 Text("Add Entry")
//             }
//         }
//     }
