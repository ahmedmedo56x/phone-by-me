package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.widget.Toast
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.ConfirmDialog
import com.phoneby.me.ui.components.CircleIconButton
import com.phoneby.me.ui.components.GroupedRow
import com.phoneby.me.ui.components.GroupedSection
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.rememberPhoneData
import com.phoneby.me.ui.navigation.Routes
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneColors

@Composable
fun ContactDetailScreen(navController: NavController, contactId: String) {
    val context = LocalContext.current
    val s = currentStrings()
    val data = rememberPhoneData()
    val contact = data.contacts.firstOrNull { it.id == contactId }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }

    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, s.back) { navController.popBackStack() }
                Spacer(Modifier.weight(1f))
                Box {
                    CircleIconButton(Icons.Filled.MoreVert, "More") { menuOpen = true }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(if (contact?.favorite == true) s.profile.removeFavorite else s.profile.addFavorite) },
                            onClick = {
                                menuOpen = false
                                contact?.let {
                                    val ok = PhoneRepository.setFavorite(it.id, !it.favorite)
                                    if (!ok) Toast.makeText(context, s.permissionNeeded, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(s.profile.shareContact) },
                            onClick = {
                                menuOpen = false
                                contact?.let { PhoneRepository.shareText("${it.name}\n${it.phoneNumbers.joinToString("\n")}") }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(s.profile.editContact) },
                            onClick = { menuOpen = false; navController.navigate("${Routes.CONTACT_EDIT}/${contactId}") }
                        )
                        DropdownMenuItem(
                            text = { Text(if (contact?.primaryNumber?.let { PhoneRepository.isBlocked(it) } == true) s.profile.unblockContact else s.profile.blockContact) },
                            onClick = { menuOpen = false; if (contact != null) confirmBlock = true }
                        )
                        DropdownMenuItem(
                            text = { Text(s.profile.deleteContact, color = MaterialTheme.colorScheme.error) },
                            onClick = { menuOpen = false; confirmDelete = true }
                        )
                    }
                }
            }
            if (contact == null) {
                Text(
                    s.noResults,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    textAlign = TextAlign.Center
                )
                return@Column
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Avatar(contact.name, contact.photoUri, 120.dp, 60.dp)
                Spacer(Modifier.height(16.dp))
                Text(contact.name, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (contact.company.isNotBlank()) {
                    Text(contact.company, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileAction(Icons.Filled.Call, s.profile.call) {
                        if (SettingsStore.isOn("confirmCall")) PhoneRepository.placeCall(contact.primaryNumber)
                        else PhoneRepository.placeCall(contact.primaryNumber)
                    }
                    ProfileAction(Icons.Filled.Message, s.profile.message) {
                        PhoneRepository.sendSms(contact.primaryNumber)
                    }
                    ProfileAction(Icons.Filled.Share, s.profile.share) {
                        PhoneRepository.shareText("${contact.name}\n${contact.phoneNumbers.joinToString("\n")}")
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            if (contact.phoneNumbers.isNotEmpty()) {
                InfoSection(s.phoneNumbers) {
                    contact.phoneNumbers.forEachIndexed { idx, number ->
                        GroupedRow(
                            title = PhoneRepository.formatNumber(number),
                            subtitle = if (idx == 0) s.profile.call else null,
                            trailing = {
                                Icon(Icons.Filled.Call, contentDescription = s.call, modifier = Modifier
                                    .size(24.dp)
                                    .clickable { PhoneRepository.placeCall(number) })
                            }
                        ) { PhoneRepository.placeCall(number) }
                        if (idx < contact.phoneNumbers.lastIndex) SectionDivider(startPadding = 16.dp)
                    }
                }
            }
            if (contact.emails.isNotEmpty()) {
                InfoSection(s.emailAddresses) {
                    contact.emails.forEach { email ->
                        GroupedRow(title = email, subtitle = s.emailAddresses, onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:$email"))
                            try { context.startActivity(intent) } catch (_: Exception) { }
                        })
                    }
                }
            }
            if (contact.address.isNotBlank()) InfoSection(s.address) { GroupedRow(title = contact.address) }
            if (contact.birthday.isNotBlank()) InfoSection(s.birthday) { GroupedRow(title = contact.birthday) }
            if (contact.company.isNotBlank()) InfoSection(s.organization) { GroupedRow(title = contact.company) }
            if (contact.notes.isNotBlank()) InfoSection(s.notes) { GroupedRow(title = contact.notes) }

            GroupedSection {
                GroupedRow(
                    icon = Icons.Filled.Star,
                    title = if (contact.favorite) s.profile.removeFavorite else s.profile.addFavorite,
                    onClick = { PhoneRepository.setFavorite(contact.id, !contact.favorite) }
                )
                SectionDivider()
                GroupedRow(icon = Icons.Filled.Edit, title = s.profile.editContact) {
                    navController.navigate("${Routes.CONTACT_EDIT}/${contactId}")
                }
                SectionDivider()
                GroupedRow(icon = Icons.Filled.Call, title = s.createContact) {
                    navController.navigate(Routes.CONTACT_NEW)
                }
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.Delete,
                    title = s.profile.deleteContact,
                    onClick = { confirmDelete = true }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = s.profile.deleteContact,
            body = s.profile.deleteConfirm,
            confirmLabel = s.delete,
            destructive = true,
            onConfirm = {
                val ok = PhoneRepository.deleteContact(contactId)
                if (ok) navController.popBackStack()
                else Toast.makeText(context, s.permissionNeeded, Toast.LENGTH_SHORT).show()
                confirmDelete = false
            },
            onDismiss = { confirmDelete = false }
        )
    }
    if (confirmBlock && contact != null) {
        val blocked = PhoneRepository.isBlocked(contact.primaryNumber)
        ConfirmDialog(
            title = if (blocked) s.profile.unblockContact else s.profile.blockContact,
            body = contact.name,
            confirmLabel = if (blocked) s.unblock else s.blockNumber,
            destructive = !blocked,
            onConfirm = {
                if (blocked) PhoneRepository.unblockNumber(contact.primaryNumber)
                else PhoneRepository.blockNumber(contact.primaryNumber)
                confirmBlock = false
            },
            onDismiss = { confirmBlock = false }
        )
    }
}

@Composable
private fun InfoSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        GroupedSection { content() }
    }
}

@Composable
private fun ProfileAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        }
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
    }
}
