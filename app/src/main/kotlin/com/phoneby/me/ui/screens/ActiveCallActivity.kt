package com.phoneby.me.ui.screens

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telecom.Call
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SpeakerPhone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.service.PhoneInCallService
import com.phoneby.me.ui.components.Avatar
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.resolveStrings
import com.phoneby.me.ui.theme.PhoneTheme

class ActiveCallActivity : ComponentActivity() {
    companion object {
        var instance: ActiveCallActivity? = null
        fun finishIfOpen() { instance?.finish() }
    }

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            PhoneInCallService.onCallChanged?.invoke()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        val s = resolveStrings()
        setContent { PhoneTheme { ActiveCallScreen(s) } }
        handler.post(ticker)
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        if (instance == this) instance = null
        super.onDestroy()
    }
}

@Composable
private fun ActiveCallScreen(s: Strings) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }
    var call by remember { mutableStateOf(PhoneInCallService.currentCall) }
    var tick by remember { mutableStateOf(0) }
    var keypadOpen by remember { mutableStateOf(false) }
    var dtmf by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val cb: () -> Unit = { call = PhoneInCallService.currentCall; tick++ }
        PhoneInCallService.onCallChanged = cb
        onDispose { PhoneInCallService.onCallChanged = null }
    }

    val details = call?.details
    val number = details?.handle?.schemeSpecificPart.orEmpty()
    val contact = remember(number) {
        PhoneRepository.contacts().firstOrNull { c ->
            c.phoneNumbers.any { PhoneRepository.digitsOf(it) == PhoneRepository.digitsOf(number) }
        }
    }
    val name = contact?.name ?: details?.callerDisplayName ?: number.ifBlank { "Unknown" }
    val state = call?.state ?: Call.STATE_DISCONNECTED
    val status = when (state) {
        Call.STATE_DIALING -> "Dialing"
        Call.STATE_RINGING -> s.incomingCall
        Call.STATE_ACTIVE -> s.activeCall
        Call.STATE_HOLDING -> s.hold
        else -> ""
    }
    val connectTime = details?.connectTimeMillis ?: 0L
    val totalSec = if (state == Call.STATE_ACTIVE && connectTime > 0) (System.currentTimeMillis() - connectTime) / 1000 else 0L
    @Suppress("UNUSED_VARIABLE") val unusedTick = tick
    val duration = "%02d:%02d".format(totalSec / 60, totalSec % 60)
    val muted = call?.let { callIsMuted(context, it) } ?: false
    val holding = state == Call.STATE_HOLDING
    val speaker = audioManager(context).isSpeakerphoneOn

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0B0D)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(56.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(name, contact?.photoUri, 112.dp, 56.dp)
            Spacer(Modifier.height(20.dp))
            Text(name, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            if (name != number && number.isNotBlank()) {
                Text(PhoneRepository.formatNumber(number), color = Color(0xFF98989F), fontSize = 16.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(if (state == Call.STATE_ACTIVE) duration else status, color = Color(0xFF98989F), fontSize = 14.sp)
            if (state == Call.STATE_ACTIVE && status.isNotBlank()) {
                Text(status, color = Color(0xFF30D158), fontSize = 12.sp)
            }
        }

        if (keypadOpen) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(dtmf, color = Color.White, fontSize = 22.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                listOf("123", "456", "789", "*0#").forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2C2C2E))
                                    .clickable {
                                        dtmf += key
                                        call?.playDtmfTone(key)
                                        handler.postDelayed({ call?.stopDtmfTone() }, 120)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(key.toString(), color = Color.White, fontSize = 26.sp)
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ControlButton(
                        if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        if (muted) s.unmute else s.mute,
                        active = muted
                    ) { call?.let { callSetMuted(context, it, !muted) } }
                    ControlButton(Icons.Filled.Dialpad, s.keypadAction) { keypadOpen = true }
                    ControlButton(Icons.Filled.SpeakerPhone, s.speaker, active = speaker) {
                        audioManager(context).isSpeakerphoneOn = !speaker
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ControlButton(Icons.Filled.CallMerge, s.addCall) {
                        try {
                            context.startActivity(
                                android.content.Intent(android.content.Intent.ACTION_DIAL)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) { }
                    }
                    ControlButton(
                        if (holding) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        if (holding) s.resume else s.hold,
                        active = holding
                    ) { if (holding) call?.unhold() else call?.hold() }
                    Box(Modifier.size(76.dp))
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .clickable { call?.disconnect() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CallEnd, contentDescription = s.endCall, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(s.endCall, color = Color(0xFF98989F), fontSize = 13.sp)
        }
    }
}

private fun audioManager(context: Context): AudioManager =
    context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

private fun callSetMuted(context: Context, call: Call, muted: Boolean) {
    try {
        Call::class.java.getMethod("setMuted", java.lang.Boolean.TYPE).invoke(call, muted)
    } catch (_: Exception) {
        audioManager(context).isMicrophoneMute = muted
    }
}

private fun callIsMuted(context: Context, call: Call): Boolean {
    return try {
        Call::class.java.getMethod("isMuted").invoke(call) as? Boolean ?: audioManager(context).isMicrophoneMute
    } catch (_: Exception) {
        audioManager(context).isMicrophoneMute
    }
}

@Composable
private fun ControlButton(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color(0xFF2C2C2E))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) Color(0xFF0B0B0D) else Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color(0xFF98989F), fontSize = 12.sp)
    }
}
