package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneTypography

data class RowData(
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector? = null,
    val toggle: Boolean = false,
    val key: String? = null,
    val reset: Boolean = false
)

fun rowsFor(category: String): List<RowData> {
    return when (category) {
        "General" -> listOf(
            RowData("Application Language", "Choose the display language"),
            RowData("Name Sorting", "Sort contacts alphabetically", toggle = true, key = "nameSorting"),
            RowData("Name Display Order", "Custom ordering"),
            RowData("Number Formatting", "International / local format"),
            RowData("Confirm Before Calling", "Ask before starting a call", toggle = true, key = "confirmBeforeCall"),
            RowData("Default SIM", "Use the preferred SIM"),
            RowData("Reset Settings", "Restore default values", reset = true)
        )
        "Appearance" -> listOf(
            RowData("Accent Color", "Choose a color theme"),
            RowData("Font Size", "Scale text size"),
            RowData("Contact Photo Size", "Avatar dimensions"),
            RowData("Interface Density", "Adjust spacing density"),
            RowData("Animation Preferences", "Motion and transitions")
        )
        "Calls" -> listOf(
            RowData("Call History Preferences", "Sync call history", toggle = true, key = "callHistory"),
            RowData("Show Missed Calls", "Display missed calls", toggle = true, key = "showMissed"),
            RowData("Show Unknown Numbers", "Display unknown callers", toggle = true, key = "showUnknown"),
            RowData("Confirm Before Calling", "Ask before calling", toggle = true, key = "confirmCall"),
            RowData("Quick Call Behavior", "One-tap redial", toggle = true, key = "quickCall"),
            RowData("Default SIM", "Preferred SIM for calls"),
            RowData("Supported Call Preferences", "Telecom capabilities")
        )
        "Incoming Calls" -> listOf(
            RowData("Incoming Call Presentation", "Full-screen incoming call", toggle = true, key = "incomingPresentation"),
            RowData("Caller Information", "Show caller details", toggle = true, key = "callerInfo"),
            RowData("Unknown Caller Handling", "Screen unknown callers", toggle = true, key = "unknownCaller"),
            RowData("Notification Preferences", "Notify for incoming calls", toggle = true, key = "incomingNotifications"),
            RowData("Supported Call Screening Settings", "Android support")
        )
        "Contacts" -> listOf(
            RowData("Sync Contacts", "Import from device", toggle = true, key = "syncContacts"),
            RowData("Favorite Contacts", "Show favorites first", toggle = true, key = "favoriteContacts"),
            RowData("Contact Permissions", "Read access"),
            RowData("Blocked Contacts", "Manage blocked entries"),
            RowData("Import Contacts", "From vCard or CSV")
        )
        "Notifications" -> listOf(
            RowData("Notification Preferences", "System notification channels", toggle = true, key = "notifPrefs"),
            RowData("Call Notifications", "Ringtone for calls", toggle = true, key = "callNotifs"),
            RowData("Contact Notifications", "Contact sync alerts", toggle = true, key = "contactNotifs"),
            RowData("Notification Sound", "Play a sound", toggle = true, key = "notifSound"),
            RowData("Do Not Disturb", "Silence notifications", toggle = true, key = "dnd")
        )
        "Privacy & Permissions" -> listOf(
            RowData("Permissions", "Manage app permissions"),
            RowData("Data & Privacy", "Control data usage", toggle = true, key = "dataPrivacy"),
            RowData("Location Permissions", "Precise location"),
            RowData("Usage Access", "Allow usage stats")
        )
        "Blocked Contacts" -> listOf(
            RowData("Blocked Contacts", "Manage blocked numbers")
        )
        else -> listOf(
            RowData("About", "App information")
        )
    }
}

@Composable
fun SettingsScreen() {
    var selected by remember { mutableStateOf<String?>(null) }
    val current = selected
    if (current == null) {
        SettingsMain { selected = it }
    } else {
        SettingsDetailScreen(current) { selected = null }
    }
}

@Composable
private fun SettingsMain(onSelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = "Settings", style = PhoneTypography.mainTitle(), modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp))
        val categories = listOf(
            "General", "Appearance", "Calls", "Incoming Calls", "Contacts",
            "Notifications", "Privacy & Permissions", "Blocked Contacts", "About"
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            categories.forEach { key ->
                val title = when (key) {
                    "General" -> "General"
                    "Appearance" -> "Appearance"
                    "Calls" -> "Calls"
                    "Incoming Calls" -> "Incoming Calls"
                    "Contacts" -> "Contacts"
                    "Notifications" -> "Notifications"
                    "Privacy & Permissions" -> "Privacy & Permissions"
                    "Blocked Contacts" -> "Blocked Contacts"
                    else -> "About"
                }
                val subtitle = when (key) {
                    "General" -> "Language, sorting, and behavior"
                    "Appearance" -> "Theme, accent, and display"
                    "Calls" -> "History, screening, and behavior"
                    "Incoming Calls" -> "Presentation and screening"
                    "Contacts" -> "Directory and permissions"
                    "Notifications" -> "Channels and preferences"
                    "Privacy & Permissions" -> "Access and data"
                    "Blocked Contacts" -> "Manage blocked numbers"
                    else -> "App information"
                }
                SettingsCategoryRow(key, title, subtitle, onSelect)
            }
        }
    }
}

@Composable
private fun SettingsCategoryRow(key: String, title: String, subtitle: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(key) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(key)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CategoryIcon(key: String) {
    val icon: ImageVector = when (key) {
        "General" -> Icons.Filled.Settings
        "Appearance" -> Icons.Filled.WbSunny
        "Calls" -> Icons.Filled.Call
        "Incoming Calls" -> Icons.Filled.Notifications
        "Contacts" -> Icons.Filled.Person
        "Notifications" -> Icons.Filled.Notifications
        "Privacy & Permissions" -> Icons.Filled.Lock
        "Blocked Contacts" -> Icons.Filled.Block
        else -> Icons.Filled.Info
    }
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = key, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsDetailScreen(category: String, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = category,
                style = PhoneTypography.sectionTitleMedium(),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        if (category == "Appearance") {
            ThemeSelection()
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            rowsFor(category).forEach { row -> SettingRow(row) }
        }
    }
}

@Composable
private fun SettingRow(row: RowData) {
    val rowModifier = if (row.reset) {
        Modifier
            .fillMaxWidth()
            .clickable { SettingsStore.reset() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    }
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (row.icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(row.icon, contentDescription = row.title, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                fontSize = 16.sp,
                fontWeight = if (row.reset) FontWeight.Bold else FontWeight.Normal
            )
            if (row.subtitle != null) {
                Text(text = row.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        when {
            row.toggle -> Switch(
                checked = row.key?.let { SettingsStore.isOn(it) } ?: false,
                onCheckedChange = { v -> row.key?.let { k -> SettingsStore.setToggle(k, v) } }
            )
            row.reset -> Text(text = "Reset", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            else -> Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ThemeSelection() {
    val options = listOf("Light", "Dark", "System")
    val current = if (SettingsStore.darkTheme) "Dark" else "Light"
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        options.forEach { option ->
            val selected = option == current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .clickable {
                        when (option) {
                            "Dark" -> SettingsStore.darkTheme = true
                            else -> SettingsStore.darkTheme = false
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (option == "Dark") Color(0xFF000000) else if (option == "Light") Color(0xFFFFFFFF) else Color(0xFF1C1C1E))
                )
                Column {
                    Text(text = option, fontSize = 14.sp)
                }
                if (selected) {
                    Icon(Icons.Filled.Info, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
