package com.phoneby.me

import android.app.Application
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.service.NotificationHelper
import com.phoneby.me.ui.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PhoneApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastMissedTime = 0L
    private var initialized = false

    override fun onCreate() {
        super.onCreate()
        SettingsStore.init(this)
        PhoneRepository.init(this)
        NotificationHelper.ensureChannel(this)
        scope.launch {
            PhoneRepository.dataChanges().collectLatest {
                val calls = PhoneRepository.callLogs()
                val newest = calls.filter { it.missed }.maxOfOrNull { it.timeMillis } ?: 0L
                if (!initialized) {
                    lastMissedTime = newest
                    initialized = true
                } else if (newest > lastMissedTime) {
                    lastMissedTime = newest
                    val call = calls.firstOrNull { it.missed && it.timeMillis == newest }
                    if (call != null) NotificationHelper.showMissedCall(this@PhoneApplication, call.contactName, call.phoneNumber)
                }
            }
        }
    }
}
