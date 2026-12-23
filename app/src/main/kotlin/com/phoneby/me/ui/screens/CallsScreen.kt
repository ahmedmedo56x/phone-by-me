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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.ui.model.CallRecord
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.sampleContacts
import com.phoneby.me.ui.model.sampleCalls
import com.phoneby.me.ui.theme.PhoneShapes
import com.phoneby.me.ui.theme.PhoneTypography

@Composable
fun CallsScreen(navController: NavController) {
    var filter by remember { mutableStateOf("All") }
    Column(modifier = Modifier.fillMaxSize()) {
        CallsHeader()
        FavoritesSection()
        RecentCallsSection(filter)
        SegmentedFilter(selected = filter, onSelect = { filter = it })
    }
}

@Composable
private fun CallsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EditButton()
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(text = "Calls", style = PhoneTypography.sectionTitleMedium())
        }
        FilterButton(onClick = { })
    }
}

@Composable
private fun EditButton() {
    Box(
        modifier = Modifier
            .size(76.dp, 44.dp)
            .clip(PhoneShapes.standardButton()),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun FilterButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Filter, contentDescription = "Filter", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FavoritesSection() {
    Text(
        text = "Favorites",
        style = PhoneTypography.sectionTitle(),
        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
    )
    val favorites = sampleContacts.filter { it.favorite }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            favorites.chunked(4).forEach { row ->
                row.forEach { contact -> FavoriteItem(contact) }
            }
        }
    }
}

@Composable
private fun FavoriteItem(contact: Contact) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF8E8E93)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.take(1),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Text(
            text = contact.name,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecentCallsSection(filter: String) {
    Text(
        text = "Recent Calls",
        style = PhoneTypography.sectionTitle(),
        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
    )
    val calls = sampleCalls.filter { call ->
        when (filter) {
            "Missed" -> call.type == "Missed"
            "Incoming" -> call.type == "Incoming"
            "Outgoing" -> call.type == "Outgoing"
            else -> true
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        calls.forEach { call -> CallRow(call) }
    }
}

@Composable
private fun CallRow(call: CallRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = call.contactName.take(1),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (call.missed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = call.contactName,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = call.date, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.Filled.Call,
            contentDescription = "Quick call ${call.contactName}",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SegmentedFilter(selected: String, onSelect: (String) -> Unit) {
    val options = listOf("All", "Missed", "Incoming", "Outgoing", "Unknown")
    val dark = false
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (dark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
    ) {
        options.forEach { opt ->
            val isSelected = opt == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(opt) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opt,
                    fontSize = 14.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
