package com.phoneby.me.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.components.CapsuleButton
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.CircleIconButton
import com.phoneby.me.ui.components.ConfirmDialog
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.CallRecord
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.rememberPhoneData
import com.phoneby.me.ui.navigation.Routes
import com.phoneby.me.ui.settings.SettingsStore

@Composable
fun CallsScreen(navController: NavController) {
    val context = LocalContext.current
    val s = currentStrings()
    val data = rememberPhoneData()
    var filter by remember { mutableStateOf("All") }
    var editMode by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(true) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CallRecord?>(null) }
    var pendingCall by remember { mutableStateOf<String?>(null) }

    val hasCallLog = context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
    val hasContacts = context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    CenterColumn {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapsuleButton(
                    text = if (editMode) s.done else s.edit,
                    width = 76.dp,
                    active = editMode
                ) { editMode = !editMode }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(s.calls, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                }
                CircleIconButton(Icons.Filled.FilterList, s.filter, 44.dp, showFilterSheet) { showFilterSheet = true }
            }

            if (!hasCallLog || !hasContacts) {
                PermissionNotice(s) { PhoneRepository.requestPermissions?.invoke() }
            }

            val favorites = data.contacts.filter { it.favorite }
            if (showFavorites && favorites.isNotEmpty() && SettingsStore.isOn("favoriteContacts")) {
                Text(
                    s.favorites,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 4.dp)
                )
                FavoritesGrid(favorites) { contact ->
                    if (editMode) navController.navigate("${Routes.CONTACT_DETAIL}/${contact.id}")
                    else if (SettingsStore.isOn("confirmCall")) pendingCall = contact.primaryNumber
                    else PhoneRepository.placeCall(contact.primaryNumber)
                }
            }

            Text(
                s.recentCalls,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 4.dp)
            )
            var calls = data.calls
            if (!SettingsStore.isOn("showMissed")) calls = calls.filterNot { it.missed }
            if (!SettingsStore.isOn("showUnknown")) calls = calls.filterNot { it.isUnknown }
            val filtered = calls.filter { call ->
                when (filter) {
                    "Missed" -> call.missed
                    "Incoming" -> call.type == "Incoming"
                    "Outgoing" -> call.type == "Outgoing"
                    "Unknown" -> call.isUnknown
                    else -> true
                }
            }
            if (filtered.isEmpty()) {
                Text(
                    s.noCalls,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                )
            } else {
                Column {
                    filtered.forEachIndexed { index, call ->
                        CallRow(
                            call = call,
                            editMode = editMode,
                            s = s,
                            onRowClick = { navController.navigate("${Routes.CALL_DETAIL}/${call.id}") },
                            onQuickCall = {
                                if (SettingsStore.isOn("confirmCall")) pendingCall = call.phoneNumber
                                else PhoneRepository.placeCall(call.phoneNumber)
                            },
                            onDelete = { pendingDelete = call }
                        )
                        if (index < filtered.lastIndex) SectionDivider(startPadding = 76.dp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            SegmentedFilter(selected = filter, s = s, onSelect = { filter = it })
        }
    }

    if (showFilterSheet) {
        FilterSheet(
            s = s,
            currentFilter = filter,
            showFavorites = showFavorites,
            onSelectFilter = { filter = it; showFilterSheet = false },
            onToggleFavorites = { showFavorites = it },
            onOpenSettings = { showFilterSheet = false; navController.navigate(Routes.SETTINGS) },
            onDismiss = { showFilterSheet = false }
        )
    }
    pendingDelete?.let { record ->
        ConfirmDialog(
            title = s.delete,
            body = "${record.contactName} · ${record.phoneNumber}",
            confirmLabel = s.delete,
            destructive = true,
            onConfirm = { PhoneRepository.deleteCallRecord(record.id); pendingDelete = null },
            onDismiss = { pendingDelete = null }
        )
    }
    pendingCall?.let { number ->
        ConfirmDialog(
            title = s.confirmCallTitle,
            body = "${s.confirmCallBody}\n$number",
            confirmLabel = s.call,
            onConfirm = { PhoneRepository.placeCall(number); pendingCall = null },
            onDismiss = { pendingCall = null }
        )
    }
}

@Composable
private fun PermissionNotice(s: Strings, onGrant: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(s.permissionNeeded, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(
            s.grantPermissions,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onGrant() }
        )
    }
}

@Composable
private fun FavoritesGrid(favorites: List<Contact>, onClick: (Contact) -> Unit) {
    val rows = favorites.take(8).chunked(4)
    Column(modifier = Modifier.fillMaxWidth()) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { contact ->
                    FavoriteTile(contact, onClick)
                }
            }
        }
    }
}

@Composable
private fun FavoriteTile(contact: Contact, onClick: (Contact) -> Unit) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .height(112.dp)
            .clickable { onClick(contact) }
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Avatar(contact.name, contact.photoUri, 68.dp, 20.dp)
        Text(
            contact.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
        if (contact.primaryNumber.isNotBlank()) {
            Icon(
                Icons.Filled.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
private fun CallRow(
    call: CallRecord,
    editMode: Boolean,
    s: Strings,
    onRowClick: () -> Unit,
    onQuickCall: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onRowClick() }.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(call.contactName, size = 48.dp, missed = call.missed)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
            Text(
                call.contactName,
                fontSize = 17.sp,
                fontWeight = if (call.missed) FontWeight.Bold else FontWeight.SemiBold,
                color = if (call.missed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val label = if (call.type == "Missed") s.missed else if (call.type == "Incoming") s.incoming else s.outgoing
            Text(
                "$label · ${call.date}${if (call.durationSeconds > 0) " · ${call.duration}" else ""}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (editMode) {
            CircleIconButton(Icons.Filled.Delete, s.delete, 48.dp) { onDelete() }
        } else {
            CircleIconButton(Icons.Filled.Call, "${s.call} ${call.contactName}", 48.dp) { onQuickCall() }
        }
    }
}

@Composable
private fun SegmentedFilter(selected: String, s: Strings, onSelect: (String) -> Unit) {
    val labels = listOf(s.all, s.missed, s.incoming, s.outgoing, s.unknown)
    val keys = listOf("All", "Missed", "Incoming", "Outgoing", "Unknown")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        keys.forEachIndexed { idx, key ->
            val active = key == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (active) MaterialTheme.colorScheme.background else Color.Transparent)
                    .clickable { onSelect(key) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    labels[idx],
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(
    s: Strings,
    currentFilter: String,
    showFavorites: Boolean,
    onSelectFilter: (String) -> Unit,
    onToggleFavorites: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberModalBottomSheetState()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(s.filter, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            val keys = listOf("All", "Missed", "Incoming", "Outgoing", "Unknown")
            val labels = listOf(s.all, s.missed, s.incoming, s.outgoing, s.unknown)
            keys.forEachIndexed { idx, key ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFilter(key) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        labels[idx],
                        fontSize = 16.sp,
                        color = if (key == currentFilter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    if (key == currentFilter) Icon(Icons.Filled.Call, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.favorites, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Switch(checked = showFavorites, onCheckedChange = onToggleFavorites)
            }
            SectionDivider(startPadding = 0.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSettings() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Text(s.settings, fontSize = 16.sp, modifier = Modifier.padding(start = 10.dp))
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
        }
    }
}
