package org.xotp.authenticator.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GroupChip(groupName: String) {
    var selected by remember { mutableStateOf(false) }
    FilterChip(
        label = {
            Text(groupName)
        },
        onClick = { selected = !selected },
        selected = selected,
        modifier = Modifier.padding(end = 5.dp)
    )
}

