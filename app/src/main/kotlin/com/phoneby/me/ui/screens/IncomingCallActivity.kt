package com.phoneby.me.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.i18n.resolveStrings
import com.phoneby.me.ui.theme.PhoneColors
import com.phoneby.me.ui.theme.PhoneTheme

class IncomingCallActivity : ComponentActivity() {
    companion object {
        const val EXTRA_NUMBER = "incoming_number"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val number = intent.getStringExtra(EXTRA_NUMBER).orEmpty()
        val contact = PhoneRepository.contacts().firstOrNull { c ->
            c.phoneNumbers.any { PhoneRepository.digitsOf(it) == PhoneRepository.digitsOf(number) }
        }
        val name = contact?.name ?: number.ifBlank { "Unknown caller" }
        val s = resolveStrings()
        setContent {
            PhoneTheme {
                IncomingCallScreen(name, number, s.incomingCall, s.accept, s.decline,
                    onAccept = { acceptCall() }, onDecline = { declineCall() })
            }
        }
    }

    private fun hasAnswerPermission(): Boolean =
        Build.VERSION.SDK_INT >= 26 &&
            checkCallingOrSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED

    private fun acceptCall() {
        if (hasAnswerPermission()) {
            @Suppress("MissingPermission")
            getSystemService(TelecomManager::class.java)?.acceptRingingCall()
        }
        finish()
    }

    private fun declineCall() {
        if (hasAnswerPermission()) {
            @Suppress("MissingPermission")
            getSystemService(TelecomManager::class.java)?.endCall()
        }
        finish()
    }
}

@Composable
private fun IncomingCallScreen(name: String, number: String, status: String, accept: String, decline: String,
                               onAccept: () -> Unit, onDecline: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0D)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(64.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Phone by me", color = Color(0xFF98989F), fontSize = 14.sp)
            Spacer(Modifier.height(36.dp))
            Avatar(name, size = 120.dp, corner = 60.dp)
            Spacer(Modifier.height(24.dp))
            Text(name, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.SemiBold)
            if (number.isNotBlank() && name != number) {
                Text(PhoneRepository.formatNumber(number), color = Color(0xFF98989F), fontSize = 16.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(status, color = Color(0xFF98989F), fontSize = 14.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionCircle(Color(0xFFFF3B30), Icons.Filled.CallEnd, decline, onDecline)
            ActionCircle(PhoneColors.Light.callGreen, Icons.Filled.Call, accept, onAccept)
        }
    }
}

@Composable
private fun ActionCircle(bg: Color, icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(bg)
                .clickable { onClick() },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = Color(0xFF98989F), fontSize = 13.sp)
    }
}
