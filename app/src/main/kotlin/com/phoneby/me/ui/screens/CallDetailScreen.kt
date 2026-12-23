package com.phoneby.me.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Block
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.components.BackHeader
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.ConfirmDialog
import com.phoneby.me.ui.components.GroupedRow
import com.phoneby.me.ui.components.GroupedSection
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.rememberPhoneData

@Composable
fun CallDetailScreen(navController: NavController, callId: String) {
    val context = LocalContext.current
    val s = currentStrings()
    val data = rememberPhoneData()
    val record = data.calls.firstOrNull { it.id == callId }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }

    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            BackHeader(record?.contactName ?: s.recentCalls, onBack = { navController.popBackStack() }, s = s)
            if (record == null) return@Column
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Avatar(record.contactName, size = 96.dp, corner = 48.dp)
                androidx.compose.material3.Text(record.contactName, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                androidx.compose.material3.Text(PhoneRepository.formatNumber(record.phoneNumber), fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
            GroupedSection {
                GroupedRow(
                    icon = Icons.Filled.Call,
                    title = s.callBack,
                    onClick = { PhoneRepository.placeCall(record.phoneNumber) }
                )
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.PersonAdd,
                    title = s.createContact,
                    onClick = { navController.navigate(com.phoneby.me.ui.navigation.Routes.CONTACT_NEW) }
                )
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.ContentCopy,
                    title = s.copy,
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Phone number", record.phoneNumber))
                        Toast.makeText(context, s.copied, Toast.LENGTH_SHORT).show()
                    }
                )
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.Share,
                    title = s.share,
                    onClick = { PhoneRepository.shareText(record.phoneNumber) }
                )
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.Block,
                    title = if (PhoneRepository.isBlocked(record.phoneNumber)) s.unblock else s.blockNumber,
                    onClick = { confirmBlock = true }
                )
                SectionDivider()
                GroupedRow(
                    icon = Icons.Filled.Delete,
                    title = s.delete,
                    onClick = { confirmDelete = true }
                )
            }
            Spacer(Modifier.height(8.dp))
            GroupedSection {
                val type = if (record.type == "Missed") s.missed else if (record.type == "Incoming") s.incoming else s.outgoing
                GroupedRow(title = s.type, subtitle = type)
                SectionDivider(startPadding = 16.dp)
                GroupedRow(title = s.date, subtitle = record.date)
                SectionDivider(startPadding = 16.dp)
                GroupedRow(title = s.duration, subtitle = record.duration)
                if (record.simSlot >= 0) {
                    SectionDivider(startPadding = 16.dp)
                    GroupedRow(title = s.sim, subtitle = "${record.simSlot + 1}")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (confirmDelete) {
        ConfirmDialog(s.delete, "${record?.contactName} · ${record?.phoneNumber}", s.delete, true,
            onConfirm = { record?.let { PhoneRepository.deleteCallRecord(it.id) }; navController.popBackStack() },
            onDismiss = { confirmDelete = false })
    }
    if (confirmBlock && record != null) {
        val blocked = PhoneRepository.isBlocked(record.phoneNumber)
        ConfirmDialog(
            if (blocked) s.unblock else s.blockNumber,
            record.phoneNumber,
            if (blocked) s.unblock else s.blockNumber,
            !blocked,
            onConfirm = {
                if (blocked) PhoneRepository.unblockNumber(record.phoneNumber)
                else PhoneRepository.blockNumber(record.phoneNumber)
                confirmBlock = false
            },
            onDismiss = { confirmBlock = false }
        )
    }
}
