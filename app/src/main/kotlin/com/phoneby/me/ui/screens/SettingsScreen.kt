package com.phoneby.me.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.CircleIconButton
import com.phoneby.me.ui.components.GroupedRow
import com.phoneby.me.ui.components.GroupedSection
import com.phoneby.me.ui.components.SectionDivider
import com.phoneby.me.ui.i18n.Strings
import com.phoneby.me.ui.i18n.currentStrings
import com.phoneby.me.ui.navigation.Routes

private data class Category(val icon: ImageVector, val title: String, val subtitle: String)

@Composable
private fun categories(s: Strings): List<Category> = listOf(
    Category(Icons.Filled.Settings, s.settingsMain.general, s.settingsMain.generalSub),
    Category(Icons.Filled.WbSunny, s.settingsMain.appearance, s.settingsMain.appearanceSub),
    Category(Icons.Filled.Call, s.settingsMain.calls, s.settingsMain.callsSub),
    Category(Icons.Filled.Notifications, s.settingsMain.incoming, s.settingsMain.incomingSub),
    Category(Icons.Filled.Person, s.settingsMain.contacts, s.settingsMain.contactsSub),
    Category(Icons.Filled.Notifications, s.settingsMain.notifications, s.settingsMain.notificationsSub),
    Category(Icons.Filled.Lock, s.settingsMain.privacy, s.settingsMain.privacySub),
    Category(Icons.Filled.Block, s.settingsMain.blocked, s.settingsMain.blockedSub),
    Category(Icons.Filled.Info, s.settingsMain.about, s.settingsMain.aboutSub)
)

@Composable
fun SettingsScreen(navController: NavController) {
    val s = currentStrings()
    val items = categories(s)
    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, s.back, 44.dp) { navController.popBackStack() }
                Text(
                    s.settings,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            GroupedSection {
                items.take(4).forEachIndexed { index, item ->
                    GroupedRow(icon = item.icon, title = item.title, subtitle = item.subtitle) {
                        navController.navigate("${Routes.SETTINGS_DETAIL}/$index")
                    }
                    if (index < 3) SectionDivider()
                }
            }
            GroupedSection {
                items.drop(4).forEachIndexed { offset, item ->
                    val index = offset + 4
                    GroupedRow(icon = item.icon, title = item.title, subtitle = item.subtitle) {
                        navController.navigate("${Routes.SETTINGS_DETAIL}/$index")
                    }
                    if (offset < 4) SectionDivider()
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
