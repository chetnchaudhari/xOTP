package org.xotp.authenticator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary           = Indigo40,
    onPrimary         = Color.White,
    primaryContainer  = Indigo90,
    onPrimaryContainer= Indigo10,

    secondary         = Teal40,
    onSecondary       = Color.White,
    secondaryContainer= Teal90,
    onSecondaryContainer = Color(0xFF001F24),

    background        = Neutral99,
    onBackground      = Neutral10,

    surface           = Neutral99,
    onSurface         = Neutral10,
    surfaceVariant    = NeutralVar90,
    onSurfaceVariant  = NeutralVar30,
    surfaceContainer  = Color(0xFFEEEEF4),
    surfaceContainerHigh = Color(0xFFE4E4ED),

    outline           = NeutralVar50,
    outlineVariant    = NeutralVar80,

    error             = Error40,
    onError           = Color.White,
    errorContainer    = Error90,
    onErrorContainer  = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary           = Indigo80,
    onPrimary         = Indigo20,
    primaryContainer  = Indigo10,
    onPrimaryContainer= Indigo90,

    secondary         = Teal80,
    onSecondary       = Color(0xFF00363D),
    secondaryContainer= Color(0xFF004F58),
    onSecondaryContainer = Teal90,

    background        = Neutral10,
    onBackground      = Neutral90,

    surface           = Neutral10,
    onSurface         = Neutral90,
    surfaceVariant    = NeutralVar30,
    onSurfaceVariant  = NeutralVar80,
    surfaceContainer  = Color(0xFF26272B),
    surfaceContainerHigh = Color(0xFF313236),

    outline           = NeutralVar50,
    outlineVariant    = NeutralVar30,

    error             = Error80,
    onError           = Color(0xFF690005),
    errorContainer    = Color(0xFF93000A),
    onErrorContainer  = Error90,
)

@Composable
fun AppTheme(
    theme: String,
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        "DARK"  -> DarkColorScheme
        "LIGHT" -> LightColorScheme
        else    -> if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
