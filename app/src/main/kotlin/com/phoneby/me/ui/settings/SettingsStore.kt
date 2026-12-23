package com.phoneby.me.ui.settings

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object SettingsStore {
    var darkTheme by mutableStateOf(false)
    var fontScale by mutableStateOf(1f)
    val toggles = mutableStateMapOf<String, Boolean>()

    fun isOn(key: String): Boolean = toggles[key] ?: false

    fun setToggle(key: String, value: Boolean) {
        toggles[key] = value
    }

    fun reset() {
        darkTheme = false
        fontScale = 1f
        toggles.clear()
    }
}
