package org.xotp.authenticator.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp

import org.xotp.authenticator.ui.component.GroupChip

@Composable
fun GroupFilterRow() {
    Row (
        modifier = Modifier
        .padding(start = 10.dp, end = 10.dp)
        .horizontalScroll(rememberScrollState())
    ) {
        GroupChip(groupName = "All")
        GroupChip(groupName = "Group1")
        GroupChip(groupName = "Group2")
        GroupChip(groupName = "Group3")
        GroupChip(groupName = "Group4")
        GroupChip(groupName = "Group5")
    }
}
