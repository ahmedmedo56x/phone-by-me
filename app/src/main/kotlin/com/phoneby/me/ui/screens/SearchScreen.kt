package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.ui.model.CallRecord
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.sampleCalls
import com.phoneby.me.ui.model.sampleContacts

private val recentSearches = listOf("Alice Johnson", "+1 555-0101", "Bob Smith", "555-0102")

@Composable
fun SearchScreen() {
    var query by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize()) {
        SearchHeader()
        SearchField(query = query, onQueryChange = { query = it })
        if (query.isEmpty()) {
            InitialState()
        } else {
            SearchResults(query = query)
        }
    }
}

@Composable
private fun SearchHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        placeholder = { Text("Search contacts, calls, numbers") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.ClearAll,
                    contentDescription = "Clear search",
                    modifier = Modifier.clickable { onQueryChange("") }
                )
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun InitialState() {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionLabel("Recent Searches")
        recentSearches.forEach { s ->
            Text(
                text = s,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        SectionLabel("Suggested Contacts")
        sampleContacts.take(3).forEach { c ->
            Text(
                text = c.name,
                fontSize = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        SectionLabel("Search Guidance")
        Text(
            text = "Search across contacts, recent calls, and phone numbers.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SearchResults(query: String) {
    val contacts = sampleContacts.filter { it.name.contains(query, ignoreCase = true) || it.phoneNumbers.any { n -> n.contains(query, ignoreCase = true) } }
    val calls = sampleCalls.filter { it.contactName.contains(query, ignoreCase = true) || it.phoneNumber.contains(query, ignoreCase = true) }
    val numbers = sampleContacts.flatMap { it.phoneNumbers }.filter { it.contains(query, ignoreCase = true) }.distinct()

    if (contacts.isEmpty() && calls.isEmpty() && numbers.isEmpty()) {
        Text(
            text = "No results for \"$query\"",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(32.dp)
        )
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (contacts.isNotEmpty()) {
                SectionLabel("Contacts")
                contacts.forEach { c -> ResultRow(c.name, c.phonesSummary(), c.secondaryMetadata()) }
            }
            if (calls.isNotEmpty()) {
                SectionLabel("Recent Calls")
                calls.forEach { c -> ResultRow(c.contactName, c.phoneNumber, c.date) }
            }
            if (numbers.isNotEmpty()) {
                SectionLabel("Phone Numbers")
                numbers.forEach { n -> ResultRow(n, n, "Phone number") }
            }
        }
    }
}

private fun Contact.phonesSummary(): String = phoneNumbers.firstOrNull().orEmpty()
private fun Contact.secondaryMetadata(): String = emails.firstOrNull().orEmpty()

@Composable
private fun ResultRow(title: String, subtitle: String, secondary: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = title.take(1), fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = subtitle.ifEmpty { secondary }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            Icons.Filled.Call,
            contentDescription = "Quick call $title",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}
