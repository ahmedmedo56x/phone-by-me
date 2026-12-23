package com.phoneby.me.ui.settings

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "phone_by_me_settings")

object SettingsStore {
    const val DARK_LIGHT = "Light"
    const val DARK_DARK = "Dark"
    const val DARK_SYSTEM = "System"

    val TOGGLE_KEYS = listOf(
        "nameSorting", "confirmBeforeCall", "callHistory", "showMissed", "showUnknown",
        "confirmCall", "quickCall", "incomingPresentation", "callerInfo", "unknownCaller",
        "incomingNotifications", "missedNotifications", "notifPrefs", "callNotifs",
        "contactNotifs", "notifSound", "vibration", "dnd", "syncContacts",
        "favoriteContacts", "dataPrivacy", "animations"
    )

    private lateinit var store: DataStore<Preferences>
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var systemDark = false

    private val _darkMode = mutableStateOf(DARK_LIGHT)
    var darkMode: String
        get() = _darkMode.value
        set(value) { _darkMode.value = value; write(stringPreferencesKey("darkMode"), value) }

    val isDark: Boolean get() = darkMode == DARK_DARK || (darkMode == DARK_SYSTEM && systemDark)

    private val _accent = mutableStateOf("Blue")
    var accent: String
        get() = _accent.value
        set(value) { _accent.value = value; write(stringPreferencesKey("accent"), value) }

    private val _fontScale = mutableStateOf(1f)
    var fontScale: Float
        get() = _fontScale.value
        set(value) { _fontScale.value = value; write(floatPreferencesKey("fontScale"), value) }

    private val _language = mutableStateOf("System")
    var language: String
        get() = _language.value
        set(value) { _language.value = value; write(stringPreferencesKey("language"), value) }

    private val _numberFormat = mutableStateOf("National")
    var numberFormat: String
        get() = _numberFormat.value
        set(value) { _numberFormat.value = value; write(stringPreferencesKey("numberFormat"), value) }

    private val _nameDisplay = mutableStateOf("First Last")
    var nameDisplay: String
        get() = _nameDisplay.value
        set(value) { _nameDisplay.value = value; write(stringPreferencesKey("nameDisplay"), value) }

    private val _contactPhotoSize = mutableStateOf("Medium")
    var contactPhotoSize: String
        get() = _contactPhotoSize.value
        set(value) { _contactPhotoSize.value = value; write(stringPreferencesKey("contactPhotoSize"), value) }

    private val _density = mutableStateOf("Comfortable")
    var density: String
        get() = _density.value
        set(value) { _density.value = value; write(stringPreferencesKey("density"), value) }

    private val _defaultAccount = mutableStateOf("Device")
    var defaultAccount: String
        get() = _defaultAccount.value
        set(value) { _defaultAccount.value = value; write(stringPreferencesKey("defaultAccount"), value) }

    private val _toggles = mutableStateMapOf<String, Boolean>()

    fun init(context: Context) {
        store = context.applicationContext.settingsDataStore
        updateSystemDark(context)
        scope.launch {
            store.data.collectLatest { prefs ->
                _darkMode.value = prefs[stringPreferencesKey("darkMode")] ?: DARK_LIGHT
                _accent.value = prefs[stringPreferencesKey("accent")] ?: "Blue"
                _fontScale.value = prefs[floatPreferencesKey("fontScale")] ?: 1f
                _language.value = prefs[stringPreferencesKey("language")] ?: "System"
                _numberFormat.value = prefs[stringPreferencesKey("numberFormat")] ?: "National"
                _nameDisplay.value = prefs[stringPreferencesKey("nameDisplay")] ?: "First Last"
                _contactPhotoSize.value = prefs[stringPreferencesKey("contactPhotoSize")] ?: "Medium"
                _density.value = prefs[stringPreferencesKey("density")] ?: "Comfortable"
                _defaultAccount.value = prefs[stringPreferencesKey("defaultAccount")] ?: "Device"
                TOGGLE_KEYS.forEach { key ->
                    _toggles[key] = prefs[booleanPreferencesKey("toggle_$key")] ?: defaultFor(key)
                }
            }
        }
    }

    fun updateSystemDark(context: Context) {
        systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }

    private fun defaultFor(key: String): Boolean = when (key) {
        "callHistory", "showMissed", "showUnknown", "quickCall", "callerInfo",
        "incomingNotifications", "missedNotifications", "syncContacts", "favoriteContacts", "animations" -> true
        else -> false
    }

    fun isOn(key: String): Boolean = _toggles[key] ?: defaultFor(key)

    fun setToggle(key: String, value: Boolean) {
        _toggles[key] = value
        write(booleanPreferencesKey("toggle_$key"), value)
    }

    fun reset() {
        _darkMode.value = DARK_LIGHT
        _accent.value = "Blue"
        _fontScale.value = 1f
        _language.value = "System"
        _numberFormat.value = "National"
        _nameDisplay.value = "First Last"
        _contactPhotoSize.value = "Medium"
        _density.value = "Comfortable"
        _defaultAccount.value = "Device"
        TOGGLE_KEYS.forEach { _toggles[it] = defaultFor(it) }
        scope.launch {
            store.edit { it.clear() }
        }
    }

    private fun <T> write(key: Preferences.Key<T>, value: T) {
        if (!::store.isInitialized) return
        scope.launch { store.edit { it[key] = value } }
    }
}
