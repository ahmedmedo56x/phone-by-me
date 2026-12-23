package com.phoneby.me

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.app.role.RoleManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.navigation.PhoneNavHost

object AppActions {
    var requestDefaultDialer: (() -> Unit)? = null
    var requestPermissions: (() -> Unit)? = null
}

class MainActivity : ComponentActivity() {
    private val permissions = buildList {
        add(Manifest.permission.READ_CONTACTS)
        add(Manifest.permission.READ_CALL_LOG)
        add(Manifest.permission.CALL_PHONE)
        add(Manifest.permission.ANSWER_PHONE_CALLS)
        add(Manifest.permission.READ_PHONE_STATE)
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { PhoneRepository.notifyDataChanged() }

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppActions.requestPermissions = { permissionLauncher.launch(permissions) }
        PhoneRepository.requestPermissions = { AppActions.requestPermissions?.invoke() }
        PhoneRepository.requestDefaultDialer = { AppActions.requestDefaultDialer?.invoke() }
        AppActions.requestDefaultDialer = {
            if (Build.VERSION.SDK_INT >= 29) {
                val roleManager = getSystemService(RoleManager::class.java)
                if (!roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))
                }
            }
        }
        setContent { PhoneNavHost() }

        val missing = permissions.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())

        intent?.takeIf { it.action == Intent.ACTION_DIAL || it.action == Intent.ACTION_VIEW }
            ?.data?.schemeSpecificPart?.let { PhoneNavHost.pendingDialNumber = it; PhoneNavHost.navigateToKeypad?.invoke() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_DIAL || intent.action == Intent.ACTION_VIEW) {
            intent.data?.schemeSpecificPart?.let { PhoneNavHost.pendingDialNumber = it; PhoneNavHost.navigateToKeypad?.invoke() }
        }
    }

    override fun onDestroy() {
        AppActions.requestDefaultDialer = null
        AppActions.requestPermissions = null
        PhoneRepository.requestDefaultDialer = null
        PhoneRepository.requestPermissions = null
        super.onDestroy()
    }
}
