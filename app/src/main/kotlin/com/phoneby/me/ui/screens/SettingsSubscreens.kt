package com.phoneby.me.ui.screens

import android.Manifest
import android.accounts.AccountManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.BuildConfig
import com.phoneby.me.data.AppDatabase
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.service.NotificationHelper
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.ChoiceDialog
import com.phoneby.me.ui.components.ConfirmDialog
import com.phoneby.me.ui.components.GroupedRow
import com.phoneby.me.ui.components.GroupedSection
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneColors
import kotlinx.coroutines.launch

@Composable
fun SettingsDetailScreen(navController: NavController, categoryIndex: Int) {
    val s = currentStrings()
    val context = LocalContext.current
    val title = when (categoryIndex) {
        0 -> s.settingsMain.general
        1 -> s.settingsMain.appearance
        2 -> s.settingsMain.calls
        3 -> s.settingsMain.incoming
        4 -> s.settingsMain.contacts
        5 -> s.settingsMain.notifications
        6 -> s.settingsMain.privacy
        7 -> s.settingsMain.blocked
        else -> s.settingsMain.about
    }
    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.phoneby.me.ui.components.CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, s.back) { navController.popBackStack() }
                Text(title, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp))
            }
            when (categoryIndex) {
                0 -> GeneralSettings(s)
                1 -> AppearanceSettings(s)
                2 -> CallsSettings(s, context)
                3 -> IncomingSettings(s, context)
                4 -> ContactsSettings(s, context)
                5 -> NotificationsSettings(s, context)
                6 -> PrivacySettings(s, context)
                7 -> BlockedNumbersContent(s)
                else -> AboutScreen(s, context)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String?, key: String) {
    GroupedRow(
        title = title,
        subtitle = subtitle,
        trailing = {
            Switch(
                checked = SettingsStore.isOn(key),
                onCheckedChange = { SettingsStore.setToggle(key, it) }
            )
        }
    )
}

@Composable
private fun ChoiceRow(title: String, subtitle: String?, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    GroupedRow(title = title, subtitle = subtitle) { open = true }
    if (open) ChoiceDialog(title, options, selected, onSelect) { open = false }
}

@Composable
private fun GeneralSettings(s: Strings) {
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    val l = s.general

    GroupedSection {
        ChoiceRow(l.language, l.languageSub, listOf("System", "English", "Arabic"), SettingsStore.language) { SettingsStore.language = it }
        SectionDivider()
        ToggleRow(l.nameSorting, l.nameSortingSub, "nameSorting")
        SectionDivider()
        ChoiceRow(l.nameDisplay, l.nameDisplaySub, listOf("First Last", "Last First"), SettingsStore.nameDisplay) { SettingsStore.nameDisplay = it }
        SectionDivider()
        ChoiceRow(l.numberFormat, l.numberFormatSub, listOf("National", "International"), SettingsStore.numberFormat) { SettingsStore.numberFormat = it }
        SectionDivider()
        ToggleRow(l.confirmBeforeCall, l.confirmBeforeCallSub, "confirmBeforeCall")
        SectionDivider()
        GroupedRow(icon = Icons.Filled.SimCard, title = l.defaultSim, subtitle = l.defaultSimSub) { openSimSettings(context) }
        SectionDivider()
        GroupedRow(
            title = l.defaultDialer,
            subtitle = if (PhoneRepository.isDefaultDialer()) s.defaultDialerActive else l.defaultDialerSub,
            trailing = {
                if (!PhoneRepository.isDefaultDialer()) {
                    Text(s.setDefaultDialer, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                } else Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        ) {
            if (!PhoneRepository.isDefaultDialer()) PhoneRepository.requestDefaultDialer?.invoke()
        }
    }
    GroupedSection {
        GroupedRow(title = l.resetSettings, subtitle = l.resetSettingsSub) { confirmReset = true }
    }
    if (confirmReset) {
        ConfirmDialog(l.resetSettings, s.confirmBody, s.done, true,
            onConfirm = {
                SettingsStore.reset()
                Toast.makeText(context, s.resetDone, Toast.LENGTH_SHORT).show()
                confirmReset = false
            },
            onDismiss = { confirmReset = false })
    }
}

@Composable
private fun AppearanceSettings(s: Strings) {
    val l = s.appearance
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(l.theme, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        val options = listOf(l.light, l.dark, l.system)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEachIndexed { index, label ->
                val mode = when (index) { 0 -> SettingsStore.DARK_LIGHT; 1 -> SettingsStore.DARK_DARK; else -> SettingsStore.DARK_SYSTEM }
                val selected = SettingsStore.darkMode == mode
                val previewBg = when (index) { 0 -> Color(0xFFFFFFFF); 1 -> Color(0xFF101014); else -> Color(0xFFE5E5EA) }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .clickable { SettingsStore.darkMode = mode }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(previewBg)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            Box(Modifier.size(28.dp, 6.dp).clip(RoundedCornerShape(3.dp)).background(if (index == 1) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)))
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(if (index == 1) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
    GroupedSection {
        ChoiceRow(l.accent, null, listOf("Blue", "Green", "Red", "Purple"), SettingsStore.accent) { SettingsStore.accent = it }
        SectionDivider()
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(l.fontSize, fontSize = 16.sp)
        Slider(
            value = SettingsStore.fontScale,
            onValueChange = { SettingsStore.fontScale = it },
            valueRange = 0.85f..1.3f,
            steps = 8
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("A", fontSize = 12.sp)
            Text("A", fontSize = 20.sp)
        }
    }
    GroupedSection {
        ChoiceRow(l.photoSize, null, listOf("Small", "Medium", "Large"), SettingsStore.contactPhotoSize) { SettingsStore.contactPhotoSize = it }
        SectionDivider()
        ChoiceRow(l.density, null, listOf("Comfortable", "Compact"), SettingsStore.density) { SettingsStore.density = it }
        SectionDivider()
        ToggleRow(l.animations, null, "animations")
    }
}

@Composable
private fun CallsSettings(s: Strings, context: android.content.Context) {
    val l = s.callsSettings
    GroupedSection {
        ToggleRow(l.history, l.historySub, "callHistory")
        SectionDivider()
        ToggleRow(l.showMissed, l.showMissedSub, "showMissed")
        SectionDivider()
        ToggleRow(l.showUnknown, l.showUnknownSub, "showUnknown")
    }
    GroupedSection {
        ToggleRow(l.confirmCall, l.confirmCallSub, "confirmCall")
        SectionDivider()
        ToggleRow(l.quickCall, l.quickCallSub, "quickCall")
        SectionDivider()
        GroupedRow(icon = Icons.Filled.SimCard, title = l.defaultSim, subtitle = l.defaultSimSub) { openSimSettings(context) }
    }
}

@Composable
private fun IncomingSettings(s: Strings, context: android.content.Context) {
    val l = s.incomingSettings
    GroupedSection {
        ToggleRow(l.presentation, l.presentationSub, "incomingPresentation")
        SectionDivider()
        ToggleRow(l.callerInfo, l.callerInfoSub, "callerInfo")
        SectionDivider()
        ToggleRow(l.unknownHandling, l.unknownHandlingSub, "unknownCaller")
        SectionDivider()
        ToggleRow(l.notifications, l.notificationsSub, "incomingNotifications")
    }
    GroupedSection {
        GroupedRow(
            icon = Icons.Filled.Info,
            title = l.screening,
            subtitle = if (PhoneRepository.isDefaultDialer()) l.screeningSub
            else "${l.screeningSub} · ${s.setDefaultDialer}"
        ) {
            if (!PhoneRepository.isDefaultDialer()) PhoneRepository.requestDefaultDialer?.invoke()
            else openAppSettings(context)
        }
    }
}

@Composable
private fun ContactsSettings(s: Strings, context: android.content.Context) {
    val l = s.contactsSettings
    val accounts = remember {
        try {
            AccountManager.get(context).accounts.map { "${it.type} · ${it.name}" }.distinct()
        } catch (_: Exception) { emptyList() }
    }
    GroupedSection {
        ToggleRow(l.sort, s.general.nameSortingSub, "nameSorting")
        SectionDivider()
        ChoiceRow(l.displayOrder, null, listOf("First Last", "Last First"), SettingsStore.nameDisplay) { SettingsStore.nameDisplay = it }
        SectionDivider()
        val accountOptions = listOf("Device") + accounts
        ChoiceRow(l.defaultAccount, null, accountOptions, SettingsStore.defaultAccount) { SettingsStore.defaultAccount = it }
    }
    GroupedSection {
        ChoiceRow(l.photoDisplay, null, listOf("Small", "Medium", "Large"), SettingsStore.contactPhotoSize) { SettingsStore.contactPhotoSize = it }
        SectionDivider()
        ToggleRow(l.favoritesFirst, null, "favoriteContacts")
        SectionDivider()
        GroupedRow(title = l.importContacts, subtitle = l.importAction) {
            val intent = Intent(Intent.ACTION_INSERT, android.provider.ContactsContract.Contacts.CONTENT_URI)
            try { context.startActivity(intent) } catch (_: Exception) { }
        }
    }
}

@Composable
private fun NotificationsSettings(s: Strings, context: android.content.Context) {
    val l = s.notificationsSettings
    var visibility by remember { mutableStateOf(if (Build.VERSION.SDK_INT >= 26) {
        val channel = context.getSystemService(android.app.NotificationManager::class.java)
            ?.getNotificationChannel("phone_by_me_calls")
        when (channel?.lockscreenVisibility) {
            android.app.Notification.VISIBILITY_PUBLIC -> "Public"
            android.app.Notification.VISIBILITY_PRIVATE -> "Private"
            else -> "Hidden"
        }
    } else "Public") }
    GroupedSection {
        ToggleRow(l.incoming, l.incomingSub, "incomingNotifications")
        SectionDivider()
        ToggleRow(l.missed, l.missedSub, "missedNotifications")
        SectionDivider()
        ChoiceRow(l.visibility, null, listOf("Public", "Private", "Hidden"), visibility) { chosen ->
            visibility = chosen
            if (Build.VERSION.SDK_INT >= 26) {
                val manager = context.getSystemService(android.app.NotificationManager::class.java)
                val channel = manager?.getNotificationChannel("phone_by_me_calls")
                channel?.lockscreenVisibility = when (chosen) {
                    "Public" -> android.app.Notification.VISIBILITY_PUBLIC
                    "Private" -> android.app.Notification.VISIBILITY_PRIVATE
                    else -> android.app.Notification.VISIBILITY_SECRET
                }
                if (channel != null) manager?.createNotificationChannel(channel)
            }
        }
    }
    GroupedSection {
        ToggleRow(l.vibration, l.vibrationSub, "vibration")
        SectionDivider()
        ToggleRow(l.sound, null, "notifSound")
        SectionDivider()
        ToggleRow(l.dnd, null, "dnd")
        SectionDivider()
        GroupedRow(icon = Icons.Filled.Notifications, title = s.privacy.notifications,
            subtitle = if (NotificationHelper.hasNotificationsEnabled(context)) s.privacy.granted else s.privacy.notGranted) {
            openAppSettings(context)
        }
    }
}

@Composable
private fun PrivacySettings(s: Strings, context: android.content.Context) {
    val l = s.privacy
    var confirmClear by remember { mutableStateOf(false) }
    val permissions = listOf(
        Quad(Icons.Filled.Phone, l.phone, Manifest.permission.CALL_PHONE, "Phone"),
        Quad(Icons.Filled.Person, l.contacts, Manifest.permission.READ_CONTACTS, "Contacts"),
        Quad(Icons.Filled.Call, l.callLog, Manifest.permission.READ_CALL_LOG, "Call log"),
        Quad(Icons.Filled.Notifications, l.notifications, Manifest.permission.POST_NOTIFICATIONS, "Notifications")
    )
    GroupedSection {
        permissions.forEachIndexed { idx, p ->
            val granted = if (p.permission == Manifest.permission.POST_NOTIFICATIONS && Build.VERSION.SDK_INT < 33) true
            else context.checkSelfPermission(p.permission) == PackageManager.PERMISSION_GRANTED
            GroupedRow(
                icon = p.icon,
                title = p.title,
                subtitle = "${p.description} · ${if (granted) l.granted else l.notGranted}",
                trailing = {
                    Text(if (granted) l.granted else l.openSettings, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
            ) {
                if (!granted) PhoneRepository.requestPermissions?.invoke() else openAppSettings(context)
            }
            if (idx < permissions.lastIndex) SectionDivider()
        }
    }
    GroupedSection {
        GroupedRow(icon = Icons.Filled.Lock, title = l.localData, subtitle = l.privacyInfo)
        SectionDivider()
        GroupedRow(title = l.clearLocalData) { confirmClear = true }
    }
    if (confirmClear) {
        ConfirmDialog(l.clearLocalData, s.confirmBody, s.delete, true,
            onConfirm = {
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    AppDatabase.get(context).recentSearchDao().clear()
                }
                PhoneRepository.blockedNumbers().forEach { PhoneRepository.unblockNumber(it) }
                SettingsStore.reset()
                confirmClear = false
            },
            onDismiss = { confirmClear = false })
    }
}

@Composable
fun BlockedNumbersContent(s: Strings) {
    val context = LocalContext.current
    var numbers by remember { mutableStateOf(PhoneRepository.blockedNumbers().toList()) }
    var showAdd by remember { mutableStateOf(false) }
    var newNumber by remember { mutableStateOf("") }

    GroupedSection {
        com.phoneby.me.ui.components.CapsuleButton(
            text = "+ ${s.addNumber}",
            width = 160.dp,
            height = 40.dp
        ) { showAdd = true }
    }
    if (numbers.isEmpty()) {
        Text(s.noBlocked, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
    } else {
        GroupedSection {
            numbers.forEachIndexed { idx, number ->
                val contact = PhoneRepository.contacts().firstOrNull { c ->
                    c.phoneNumbers.any { PhoneRepository.digitsOf(it) == PhoneRepository.digitsOf(number) }
                }
                GroupedRow(
                    icon = Icons.Filled.Block,
                    title = contact?.name ?: number,
                    subtitle = if (contact != null) number else null,
                    trailing = {
                        Text(s.unblock, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                PhoneRepository.unblockNumber(number)
                                numbers = PhoneRepository.blockedNumbers().toList()
                            })
                    }
                )
                if (idx < numbers.lastIndex) SectionDivider()
            }
        }
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(s.blockNumber) },
            text = {
                com.phoneby.me.ui.components.ThinTextField(
                    value = newNumber,
                    label = s.enterNumber,
                    onValueChange = { newNumber = it },
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val valid = newNumber.filter { it.isDigit() }
                    if (valid.length >= 7) {
                        PhoneRepository.blockNumber(newNumber.trim())
                        numbers = PhoneRepository.blockedNumbers().toList()
                        newNumber = ""
                        showAdd = false
                    } else Toast.makeText(context, s.enterNumber, Toast.LENGTH_SHORT).show()
                }) { Text(s.blockNumber) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancel) } }
        )
    }
}

@Composable
private fun AboutScreen(s: Strings, context: android.content.Context) {
    val l = s.about
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Text("Phone by me", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
        Text("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    GroupedSection {
        GroupedRow(icon = Icons.Filled.Person, title = l.developer, subtitle = "ahmedmedo56x")
        SectionDivider()
        GroupedRow(icon = Icons.Filled.Info, title = l.privacyPolicy, onClick = {
            openUrl(context, "https://github.com/ahmedmedo56x/phone-by-me#privacy")
        })
        SectionDivider()
        GroupedRow(icon = Icons.Filled.Info, title = l.terms, onClick = {
            openUrl(context, "https://github.com/ahmedmedo56x/phone-by-me#terms")
        })
        SectionDivider()
        GroupedRow(icon = Icons.Filled.Info, title = l.licenses, onClick = {
            openUrl(context, "https://github.com/ahmedmedo56x/phone-by-me#licenses")
        })
        SectionDivider()
        GroupedRow(icon = Icons.AutoMirrored.Filled.ContactSupport, title = l.feedback, onClick = {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:ahmed.medo56x@gmail.com"))
                .putExtra(Intent.EXTRA_SUBJECT, "Phone by me feedback")
            try { context.startActivity(intent) } catch (_: Exception) { }
        })
    }
}

private data class Quad(val icon: ImageVector, val title: String, val permission: String, val description: String)

private fun openAppSettings(context: android.content.Context) {
    val intent = Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    try { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
}

private fun openSimSettings(context: android.content.Context) {
    val intent = Intent("android.settings.TELEPHONY_SETTINGS")
    try { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: Exception) {
        try { context.startActivity(Intent(AndroidSettings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
}
