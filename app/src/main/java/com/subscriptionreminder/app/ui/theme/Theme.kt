package com.subscriptionreminder.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF083F43)
val Mint = Color(0xFF22A99D)
val MintSoft = Color(0xFFE9F6F2)
val Coral = Color(0xFFF46952)
val Paper = Color(0xFFFAF9F5)
val Muted = Color(0xFF6D7B7C)

val ServiceColors = listOf(
    Mint,
    Coral,
    Color(0xFF347AE5),
    Color(0xFF2DA16A),
    Color(0xFF294C4F)
)

private val AppColors = lightColorScheme(
    primary = Mint,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = Ink,
    secondary = Ink,
    error = Coral,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = MintSoft,
    onSurfaceVariant = Muted
)

@Composable
fun SubscriptionReminderTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
