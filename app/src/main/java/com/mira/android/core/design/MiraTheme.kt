package com.mira.android.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.mira.android.R

val KanitFamily = FontFamily(
    Font(R.font.kanit_regular, FontWeight.Normal),
    Font(R.font.kanit_medium, FontWeight.Medium),
    Font(R.font.kanit_semibold, FontWeight.SemiBold),
)

val MiraCodeStyle = TextStyle(fontFamily = FontFamily.Monospace)

private val MiraColors = lightColorScheme(
    primary = MiraTokens.Accent,
    onPrimary = MiraTokens.Surface,
    background = MiraTokens.Surface,
    onBackground = MiraTokens.Ink,
    surface = MiraTokens.Surface,
    onSurface = MiraTokens.Ink,
    outline = MiraTokens.Hairline,
)

@Composable
fun MiraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MiraColors,
        typography = Typography().run {
            copy(
                displayLarge = displayLarge.copy(fontFamily = KanitFamily),
                headlineLarge = headlineLarge.copy(fontFamily = KanitFamily),
                headlineMedium = headlineMedium.copy(fontFamily = KanitFamily),
                titleLarge = titleLarge.copy(fontFamily = KanitFamily),
                titleMedium = titleMedium.copy(fontFamily = KanitFamily),
                bodyLarge = bodyLarge.copy(fontFamily = KanitFamily),
                bodyMedium = bodyMedium.copy(fontFamily = KanitFamily),
                labelLarge = labelLarge.copy(fontFamily = KanitFamily),
            )
        },
        content = content,
    )
}

