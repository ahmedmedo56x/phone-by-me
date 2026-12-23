package com.phoneby.me.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.ConfirmDialog
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.rememberPhoneData
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneColors

private val keypadRows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("*", "0", "#")
)

private val keyLetters = mapOf(
    "1" to "", "2" to "ABC", "3" to "DEF", "4" to "GHI", "5" to "JKL", "6" to "MNO",
    "7" to "PQRS", "8" to "TUV", "9" to "WXYZ", "*" to "", "0" to "+", "#" to ""
)

@Composable
fun KeypadScreen(initialNumber: String? = null) {
    val context = LocalContext.current
    val s = currentStrings()
    val data = rememberPhoneData()
    var digits by remember { mutableStateOf(initialNumber.orEmpty().filter { it.isDigit() || it == '+' || it == '*' || it == '#' }.take(20)) }
    var confirmCall by remember { mutableStateOf(false) }
    var actionsOpen by remember { mutableStateOf(false) }

    val suggestion: Contact? = remember(digits, data.contacts) {
        if (digits.filter { it.isDigit() }.length < 2) null
        else data.contacts.firstOrNull { PhoneRepository.matchesQuery(it, digits) }
    }

    CenterColumn {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onLongPress = { actionsOpen = true })
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val display = digits.ifEmpty { s.keypadLabels.enterNumber }
                val fontSize = when {
                    display.length > 16 -> 22.sp
                    display.length > 12 -> 28.sp
                    else -> 34.sp
                }
                Text(
                    text = display,
                    fontSize = fontSize,
                    color = if (digits.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (suggestion != null) {
                    Text(
                        suggestion.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            KeypadKey(key) { digits = (digits + key).take(20) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { digits = digits.dropLast(1) },
                                onLongPress = { digits = "" }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Backspace,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(36.dp))
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(PhoneColors.Light.callGreen)
                        .clickable(enabled = digits.isNotBlank()) {
                            if (SettingsStore.isOn("confirmCall")) confirmCall = true
                            else PhoneRepository.placeCall(digits)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Call, contentDescription = s.call, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (confirmCall) {
        ConfirmDialog(
            title = s.confirmCallTitle,
            body = "${s.confirmCallBody}\n$digits",
            confirmLabel = s.call,
            onConfirm = { PhoneRepository.placeCall(digits); confirmCall = false },
            onDismiss = { confirmCall = false }
        )
    }
    if (actionsOpen) {
        AlertDialog(
            onDismissRequest = { actionsOpen = false },
            title = { Text(digits) },
            text = {
                Column {
                    TextButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Phone number", digits))
                        actionsOpen = false
                    }) { Icon(Icons.Filled.ContentCopy, contentDescription = null); Text(s.keypadLabels.copy) }
                    TextButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val pasted = cm.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
                        if (pasted.isNotBlank()) digits = pasted.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }.take(20)
                        actionsOpen = false
                    }) { Icon(Icons.Filled.ContentPaste, contentDescription = null); Text(s.keypadLabels.paste) }
                }
            },
            confirmButton = { TextButton(onClick = { actionsOpen = false }) { Text(s.done) } }
        )
    }
}

@Composable
private fun KeypadKey(key: String, onPress: () -> Unit) {
    val letters = keyLetters[key].orEmpty()
    Column(
        modifier = Modifier
            .size(70.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onPress() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(key, fontSize = 32.sp, color = MaterialTheme.colorScheme.onBackground)
        if (letters.isNotEmpty()) {
            Text(letters, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
