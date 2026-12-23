package com.phoneby.me.service

import android.content.Intent
import android.telecom.Call
import android.telecom.CallScreeningService
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.screens.IncomingCallActivity
import com.phoneby.me.ui.settings.SettingsStore

class PhoneCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart.orEmpty()
        val incoming = callDetails.callDirection == Call.Details.DIRECTION_INCOMING

        if (incoming && PhoneRepository.isBlocked(number)) {
            val response = CallResponse.Builder()
                .setRejectCall(true)
                .setSkipNotification(true)
                .build()
            respondToCall(callDetails, response)
            return
        }

        if (incoming && SettingsStore.isOn("incomingPresentation")) {
            try {
                val intent = Intent(this, IncomingCallActivity::class.java)
                    .putExtra(IncomingCallActivity.EXTRA_NUMBER, number)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } catch (_: Exception) { }
        }

        respondToCall(callDetails, CallResponse.Builder().build())
    }
}
