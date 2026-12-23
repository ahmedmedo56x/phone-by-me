package com.phoneby.me.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.data.AppDatabase
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.data.RecentSearchEntity
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.components.SearchBar
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.CallRecord
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.rememberPhoneData
import com.phoneby.me.ui.navigation.Routes
import com.phoneby.me.ui.settings.SettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun SearchScreen(navController: NavController) {
    val context = LocalContext.current
    val s = currentStrings()
    val data = rememberPhoneData()
    val dao = remember { AppDatabase.get(context).recentSearchDao() }
    val recent by dao.recentSearches().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var confirmNumber by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (query.trim().length >= 3) {
            delay(900)
            dao.insert(RecentSearchEntity(query.trim(), System.currentTimeMillis()))
        }
    }

    fun call(number: String) {
        if (number.isBlank()) return
        if (SettingsStore.isOn("confirmCall")) confirmNumber = number
        else PhoneRepository.placeCall(number)
    }

    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(s.search, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))
            SearchBar(query, s.searchHint, { query = it }, Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            if (query.isBlank()) {
                if (recent.isNotEmpty()) {
                    SectionLabel(s.recentSearches)
                    recent.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { query = entry.query }
                                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(entry.query, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp).clickable { scope.launch { dao.delete(entry.query) } }
                            )
                        }
                        SectionDivider(startPadding = 16.dp)
                    }
                }
                SectionLabel(s.suggestedContacts)
                data.contacts.take(4).forEach { c ->
                    ResultRow(c.name, c.primaryNumber, c.company, s) { call(c.primaryNumber) }
                    SectionDivider(startPadding = 74.dp)
                }
                SectionLabel(s.searchGuidance)
                Text(
                    s.searchGuidanceBody,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            } else {
                val q = query.trim()
                val contacts = data.contacts.filter { PhoneRepository.matchesQuery(it, q) }
                val calls = data.calls.filter { c ->
                    c.contactName.contains(q, ignoreCase = true) || c.phoneNumber.contains(q)
                }.take(8)
                val digits = q.filter { it.isDigit() }
                val numbers = (contacts.flatMap { it.phoneNumbers } + calls.map { it.phoneNumber })
                    .filter { it.contains(q, ignoreCase = true) || (digits.length >= 3 && it.filter { ch -> ch.isDigit() }.contains(digits)) }
                    .distinct().take(8)

                if (contacts.isEmpty() && calls.isEmpty() && numbers.isEmpty()) {
                    Text(s.noResults, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
                } else {
                    if (contacts.isNotEmpty()) {
                        SectionLabel(s.contacts)
                        contacts.forEach { c ->
                            ResultRow(c.name, c.primaryNumber, c.company, s, onClick = { navController.navigate("${Routes.CONTACT_DETAIL}/${c.id}") }) { call(c.primaryNumber) }
                            SectionDivider(startPadding = 74.dp)
                        }
                    }
                    if (calls.isNotEmpty()) {
                        SectionLabel(s.recentCalls)
                        calls.forEach { c ->
                            ResultRow(c.contactName, c.phoneNumber, c.date, s, onClick = { navController.navigate("${Routes.CALL_DETAIL}/${c.id}") }) { call(c.phoneNumber) }
                            SectionDivider(startPadding = 74.dp)
                        }
                    }
                    if (numbers.isNotEmpty()) {
                        SectionLabel(s.phoneNumbers)
                        numbers.forEach { n ->
                            ResultRow(n, s.phoneNumbers, "", s) { call(n) }
                            SectionDivider(startPadding = 74.dp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    confirmNumber?.let { number ->
        val s = currentStrings()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmNumber = null },
            title = { Text(s.confirmCallTitle) },
            text = { Text("${s.confirmCallBody}\n$number") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { PhoneRepository.placeCall(number); confirmNumber = null }) { Text(s.call) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmNumber = null }) { Text(s.cancel) } }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun ResultRow(
    title: String,
    subtitle: String,
    metadata: String,
    s: Strings,
    onClick: () -> Unit = {},
    onCall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(title, size = 48.dp)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val second = subtitle.ifBlank { metadata }
            if (second.isNotBlank()) {
                Text(second, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(
            Icons.Filled.Call,
            contentDescription = "${s.call} $title",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp).clickable { onCall() }
        )
    }
}
