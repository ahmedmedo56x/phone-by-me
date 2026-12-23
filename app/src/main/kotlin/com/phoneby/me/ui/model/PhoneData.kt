package com.phoneby.me.ui.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.phoneby.me.data.PhoneRepository

@Composable
fun rememberPhoneData(): PhoneData {
    val version by remember { PhoneRepository.dataChanges() }.collectAsState(initial = 0)
    return remember(version) {
        val contacts = PhoneRepository.contacts()
        PhoneData(contacts, PhoneRepository.callLogs(contacts))
    }
}
