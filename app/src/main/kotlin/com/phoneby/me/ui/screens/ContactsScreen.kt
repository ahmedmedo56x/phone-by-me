package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.CircleIconButton
import com.phoneby.me.ui.components.SearchBar
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.rememberPhoneData
import com.phoneby.me.ui.navigation.Routes
import com.phoneby.me.ui.settings.SettingsStore
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(navController: NavController) {
    val s = currentStrings()
    val data = rememberPhoneData()
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val contacts = data.contacts.filter { SettingsStore.isOn("syncContacts") || query.isNotEmpty() }
        .filter { PhoneRepositoryCompat.matches(it, query) }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

    val groups = contacts.groupBy { c ->
        val ch = c.name.trim().take(1).uppercase()
        if (ch.isNotEmpty() && ch[0] in 'A'..'Z') ch else "#"
    }.toSortedMap(compareBy<String> { it == "#" }.thenBy { it })

    CenterColumn {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.contacts, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircleIconButton(Icons.Filled.Settings, s.settings, 44.dp) { navController.navigate(Routes.SETTINGS) }
                        CircleIconButton(Icons.Filled.Add, s.newContact, 48.dp) { navController.navigate(Routes.CONTACT_NEW) }
                    }
                }
                SearchBar(
                    query = query,
                    placeholder = s.searchContacts,
                    onQueryChange = { query = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                if (contacts.isEmpty()) {
                    Text(
                        if (query.isBlank()) s.permissionNeeded else s.noResults,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 22.dp, bottom = 8.dp)
                    ) {
                        groups.forEach { (letter, items) ->
                            stickyHeader {
                                Text(
                                    letter,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                                )
                            }
                            items(items, key = { it.id }) { contact ->
                                ContactRow(contact, s) { navController.navigate("${Routes.CONTACT_DETAIL}/${contact.id}") }
                                SectionDivider(startPadding = 74.dp)
                            }
                        }
                    }
                }
            }
            if (groups.size > 1) {
                val index = (('A'..'Z') + '#').map { it.toString() }
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 3.dp, top = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    index.forEach { letter ->
                        val available = groups.containsKey(letter)
                        Text(
                            letter,
                            fontSize = 9.sp,
                            fontWeight = if (available) FontWeight.Bold else FontWeight.Normal,
                            color = if (available) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier
                                .clickable(enabled = available) {
                                    val key = groups.keys.indexOf(letter)
                                    if (key >= 0) {
                                        val offset = groups.values.take(key).sumOf { it.size + 1 }
                                        scope.launch { listState.animateScrollToItem(offset) }
                                    }
                                }
                                .padding(start = 3.dp, end = 3.dp, top = 1.dp, bottom = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRow(contact: Contact, s: com.phoneby.me.ui.i18n.Strings, onClick: () -> Unit) {
    val size = when (SettingsStore.contactPhotoSize) {
        "Small" -> 42.dp
        "Large" -> 54.dp
        else -> 48.dp
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(contact.name, contact.photoUri, size, size / 2)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                contact.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val secondary = contact.primaryNumber.ifBlank { contact.company.ifBlank { contact.emails.firstOrNull().orEmpty() } }
            if (secondary.isNotBlank()) {
                Text(
                    secondary,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (contact.favorite) {
            Icon(
                Icons.Filled.Star,
                contentDescription = s.favorites,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private object PhoneRepositoryCompat {
    fun matches(contact: Contact, query: String): Boolean =
        com.phoneby.me.data.PhoneRepository.matchesQuery(contact, query)
}
