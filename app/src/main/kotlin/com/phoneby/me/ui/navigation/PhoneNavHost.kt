package com.phoneby.me.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phoneby.me.ui.i18n.LocalStrings
import com.phoneby.me.ui.i18n.isArabic
import com.phoneby.me.ui.i18n.resolveStrings
import com.phoneby.me.ui.screens.CallDetailScreen
import com.phoneby.me.ui.screens.CallsScreen
import com.phoneby.me.ui.screens.ContactDetailScreen
import com.phoneby.me.ui.screens.ContactFormScreen
import com.phoneby.me.ui.screens.ContactsScreen
import com.phoneby.me.ui.screens.KeypadScreen
import com.phoneby.me.ui.screens.SearchScreen
import com.phoneby.me.ui.screens.SettingsDetailScreen
import com.phoneby.me.ui.screens.SettingsScreen
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneTheme
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

object PhoneNavHost {
    var pendingDialNumber: String? = null
    var navigateToKeypad: (() -> Unit)? = null
}

object Routes {
    const val CALLS = "calls"
    const val CONTACTS = "contacts"
    const val KEYPAD = "keypad"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val CONTACT_DETAIL = "contact_detail/{id}"
    const val CONTACT_NEW = "contact_new"
    const val CONTACT_EDIT = "contact_edit/{id}"
    const val CALL_DETAIL = "call_detail/{id}"
    const val SETTINGS_DETAIL = "settings_detail/{index}"
}

private val MAIN_ROUTES = setOf(Routes.CALLS, Routes.CONTACTS, Routes.KEYPAD, Routes.SEARCH)

@Composable
fun PhoneNavHost(navController: NavHostController = rememberNavController()) {
    val density = LocalDensity.current
    val arabic = isArabic()
    val strings = resolveStrings()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val showBottomBar = backStackEntry?.destination?.route in MAIN_ROUTES
    androidx.compose.runtime.DisposableEffect(navController) {
        PhoneNavHost.navigateToKeypad = { navController.navigate(Routes.KEYPAD) }
        onDispose { PhoneNavHost.navigateToKeypad = null }
    }

    CompositionLocalProvider(
        LocalDensity provides Density(density.density * (if (SettingsStore.density == "Compact") 0.92f else 1f), SettingsStore.fontScale),
        LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalStrings provides strings
    ) {
        PhoneTheme {
            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (showBottomBar) 88.dp else 0.dp)
                ) {
                    NavHost(navController = navController, startDestination = Routes.CALLS) {
                        composable(Routes.CALLS) { CallsScreen(navController) }
                        composable(Routes.CONTACTS) { ContactsScreen(navController) }
                        composable(Routes.KEYPAD) {
                            val initial = PhoneNavHost.pendingDialNumber
                            PhoneNavHost.pendingDialNumber = null
                            KeypadScreen(initialNumber = initial)
                        }
                        composable(Routes.SEARCH) { SearchScreen(navController) }
                        composable(Routes.SETTINGS) { SettingsScreen(navController) }
                        composable(Routes.CONTACT_DETAIL) { backStackEntry ->
                            ContactDetailScreen(navController, backStackEntry.arguments?.getString("id").orEmpty())
                        }
                        composable(Routes.CONTACT_NEW) { ContactFormScreen(navController, null) }
                        composable(Routes.CONTACT_EDIT) { backStackEntry ->
                            ContactFormScreen(navController, backStackEntry.arguments?.getString("id"))
                        }
                        composable(Routes.CALL_DETAIL) { backStackEntry ->
                            CallDetailScreen(navController, backStackEntry.arguments?.getString("id").orEmpty())
                        }
                        composable(Routes.SETTINGS_DETAIL) { backStackEntry ->
                            val index = backStackEntry.arguments?.getString("index")?.toIntOrNull() ?: 0
                            SettingsDetailScreen(navController, index)
                        }
                    }
                }
                if (showBottomBar) {
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        PhoneBottomNavigation(navController)
                    }
                }
            }
        }
    }
}

private data class NavItem(val label: String, val route: String, val icon: ImageVector)

@Composable
fun PhoneBottomNavigation(navController: NavHostController) {
    val strings = com.phoneby.me.ui.i18n.currentStrings()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = listOf(
        NavItem(strings.calls, Routes.CALLS, Icons.Filled.Phone),
        NavItem(strings.contacts, Routes.CONTACTS, Icons.Filled.Person),
        NavItem(strings.keypad, Routes.KEYPAD, Icons.Filled.Dialpad),
        NavItem(strings.search, Routes.SEARCH, Icons.Filled.Search)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        navController.navigate(item.route) {
                            popUpTo(Routes.CALLS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = item.label,
                    fontSize = 11.sp,
                    maxLines = 1,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
