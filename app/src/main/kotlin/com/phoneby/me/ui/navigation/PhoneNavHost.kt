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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phoneby.me.ui.settings.SettingsStore
import com.phoneby.me.ui.theme.PhoneTheme

object Routes {
    const val CALLS = "calls"
    const val CONTACTS = "contacts"
    const val KEYPAD = "keypad"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
}

@Composable
fun PhoneNavHost(navController: NavHostController = rememberNavController()) {
    PhoneTheme(darkTheme = SettingsStore.darkTheme) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(modifier = Modifier.fillMaxSize().padding(bottom = 88.dp)) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.CALLS
                ) {
                    composable(Routes.CALLS) { com.phoneby.me.ui.screens.CallsScreen(navController) }
                    composable(Routes.CONTACTS) { com.phoneby.me.ui.screens.ContactsScreen() }
                    composable(Routes.KEYPAD) { com.phoneby.me.ui.screens.KeypadScreen() }
                    composable(Routes.SEARCH) { com.phoneby.me.ui.screens.SearchScreen() }
                    composable(Routes.SETTINGS) { com.phoneby.me.ui.screens.SettingsScreen() }
                }
            }
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 10.dp)) {
                PhoneBottomNavigation(navController)
            }
        }
    }
}

private data class NavItem(val label: String, val route: String, val icon: ImageVector)

@Composable
fun PhoneBottomNavigation(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = listOf(
        NavItem("Calls", Routes.CALLS, Icons.Filled.Phone),
        NavItem("Contacts", Routes.CONTACTS, Icons.Filled.Person),
        NavItem("Keypad", Routes.KEYPAD, Icons.Filled.Dialpad),
        NavItem("Search", Routes.SEARCH, Icons.Filled.Search)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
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
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
