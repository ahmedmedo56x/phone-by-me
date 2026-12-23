package com.phoneby.me.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.phoneby.me.ui.settings.SettingsStore
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Colors ----------

data class AppColors(
    val mainBackground: Color,
    val secondaryBackground: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val separators: Color,
    val primaryBlue: Color,
    val callGreen: Color,
    val destructiveRed: Color,
    val inputBackground: Color,
    val selectedBackground: Color,
    val disabled: Color
)

object PhoneColors {
    val Light = AppColors(
        mainBackground = Color(0xFFFFFFFF),
        secondaryBackground = Color(0xFFF5F5F7),
        primaryText = Color(0xFF111111),
        secondaryText = Color(0xFF8E8E93),
        separators = Color(0xFFE5E5EA),
        primaryBlue = Color(0xFF007AFF),
        callGreen = Color(0xFF34C759),
        destructiveRed = Color(0xFFFF3B30),
        inputBackground = Color(0xFFF2F2F7),
        selectedBackground = Color(0xFFE9E9EE),
        disabled = Color(0xFFC7C7CC)
    )
    val Dark = AppColors(
        mainBackground = Color(0xFF000000),
        secondaryBackground = Color(0xFF1C1C1E),
        primaryText = Color(0xFFFFFFFF),
        secondaryText = Color(0xFF98989F),
        separators = Color(0xFF38383A),
        primaryBlue = Color(0xFF0A84FF),
        callGreen = Color(0xFF30D158),
        destructiveRed = Color(0xFFFF453A),
        inputBackground = Color(0xFF2C2C2E),
        selectedBackground = Color(0xFF38383A),
        disabled = Color(0xFFC7C7CC)
    )
}

// ---------- Typography ----------

object PhoneTypography {
    fun mainTitle(): TextStyle = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold)
    fun sectionTitle(): TextStyle = TextStyle(fontSize = 27.sp, fontWeight = FontWeight.Bold)
    fun sectionTitleMedium(): TextStyle = TextStyle(fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
    fun contactName(): TextStyle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    fun body(): TextStyle = TextStyle(fontSize = 16.sp)
    fun secondaryLabel(): TextStyle = TextStyle(fontSize = 14.sp)
    fun smallMetadata(): TextStyle = TextStyle(fontSize = 12.sp)
    fun keypadNumber(): TextStyle = TextStyle(fontSize = 32.sp)
    fun largePhoneNumber(): TextStyle = TextStyle(fontSize = 34.sp)
}

// ---------- Shapes ----------

object PhoneShapes {
    fun standardButton(): RoundedCornerShape = RoundedCornerShape(12.dp)
    fun card(): RoundedCornerShape = RoundedCornerShape(16.dp)
}

// ---------- Theme ----------

@Composable
fun PhoneTheme(
    darkTheme: Boolean = SettingsStore.isDark,
    content: @Composable () -> Unit
) {
    val c = if (darkTheme) PhoneColors.Dark else PhoneColors.Light
    val accent = when (SettingsStore.accent) {
        "Green" -> c.callGreen
        "Red" -> c.destructiveRed
        "Purple" -> Color(0xFFAF52DE)
        else -> c.primaryBlue
    }
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            secondary = c.primaryBlue,
            background = c.mainBackground,
            surface = c.mainBackground,
            surfaceVariant = c.secondaryBackground,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = c.primaryText,
            onSurface = c.primaryText,
            onSurfaceVariant = c.secondaryText,
            error = c.destructiveRed,
            onError = Color.White,
            outline = c.separators
        )
    } else {
        lightColorScheme(
            primary = accent,
            secondary = c.primaryBlue,
            background = c.mainBackground,
            surface = c.mainBackground,
            surfaceVariant = c.secondaryBackground,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = c.primaryText,
            onSurface = c.primaryText,
            onSurfaceVariant = c.secondaryText,
            error = c.destructiveRed,
            onError = Color.White,
            outline = c.separators
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            titleLarge = PhoneTypography.mainTitle(),
            headlineSmall = PhoneTypography.sectionTitle(),
            titleMedium = PhoneTypography.sectionTitleMedium(),
            bodyLarge = PhoneTypography.body(),
            labelLarge = PhoneTypography.secondaryLabel(),
            labelSmall = PhoneTypography.smallMetadata()
        ),
        content = content
    )
}
