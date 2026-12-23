package com.phoneby.me.service

import android.content.Intent
import android.telecom.Call
import android.telecom.InCallService
import com.phoneby.me.ui.screens.ActiveCallActivity

class PhoneInCallService : InCallService() {
    companion object {
        var currentCall: Call? = null
        var onCallChanged: (() -> Unit)? = null
    }

    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            onCallChanged?.invoke()
            if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                currentCall = null
                onCallChanged?.invoke()
                ActiveCallActivity.finishIfOpen()
            }
        }

        override fun onDetailsChanged(call: Call, details: Call.Details) {
            onCallChanged?.invoke()
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        currentCall?.unregisterCallback(callback)
        currentCall = call
        call.registerCallback(callback)
        onCallChanged?.invoke()
        val intent = Intent(this, ActiveCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { startActivity(intent) } catch (_: Exception) { }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callback)
        if (currentCall == call) {
            currentCall = null
            onCallChanged?.invoke()
            ActiveCallActivity.finishIfOpen()
        }
    }
}
