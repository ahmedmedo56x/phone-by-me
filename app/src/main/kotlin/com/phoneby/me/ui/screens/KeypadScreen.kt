package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.ui.model.Contact
import com.phoneby.me.ui.model.sampleContacts
import com.phoneby.me.ui.theme.PhoneColors

private val keypadRows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("*", "0", "#")
)

private val keyLetters = mapOf("*" to "None", "#" to "Done")

@Composable
fun KeypadScreen() {
    var digits by remember { mutableStateOf("") }
    val keyBackground = MaterialTheme.colorScheme.surfaceVariant
    val keyContentColor = MaterialTheme.colorScheme.onBackground

    val suggestion = sampleContacts.firstOrNull { contact ->
        digits.isNotEmpty() && contact.phoneNumbers.joinToString("").contains(digits)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NumberDisplay(digits = digits, suggestion = suggestion)
        Keypad(
            digits = digits,
            onDigit = { d -> digits = (digits + d).take(15) },
            keyBackground = keyBackground,
            keyContentColor = keyContentColor
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeleteAction(onBackspace = { digits = digits.dropLast(1) }, onClear = { digits = "" })
            CallAction(onClick = { })
        }
    }
}

@Composable
private fun NumberDisplay(digits: String, suggestion: Contact?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digits.ifEmpty { "Enter a number" },
                fontSize = 34.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (suggestion != null) {
                Text(
                    text = suggestion.name,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Keypad(
    digits: String,
    onDigit: (String) -> Unit,
    keyBackground: Color,
    keyContentColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        keypadRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { key ->
                    Key(key = key, onPress = { onDigit(key) }, keyBackground = keyBackground, keyContentColor = keyContentColor)
                }
            }
        }
    }
}

@Composable
private fun Key(key: String, onPress: () -> Unit, keyBackground: Color, keyContentColor: Color) {
    Column(
        modifier = Modifier
            .size(70.dp)
            .clip(CircleShape)
            .background(keyBackground)
            .clickable { onPress() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = key,
            fontSize = 32.sp,
            color = keyContentColor
        )
        Text(
            text = keyLetters[key] ?: "",
            fontSize = 9.sp,
            color = keyContentColor
        )
    }
}

@Composable
private fun DeleteAction(onBackspace: () -> Unit, onClear: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onBackspace() },
                    onLongPress = { onClear() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Delete, contentDescription = "Delete / Clear all", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CallAction(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(PhoneColors.Light.callGreen)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Call, contentDescription = "Call", tint = Color.White)
    }
}
