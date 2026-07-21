package com.example.trenpagodigital.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary            = VerdeClaro,
    onPrimary          = VerdeOscuro,
    primaryContainer   = VerdeOscuro,
    onPrimaryContainer = VerdeClaro,
    secondary          = VerdeHover,
    onSecondary        = Blanco,
    background         = Color(0xFF121212),
    onBackground       = Blanco,
    surface            = Color(0xFF1E1E1E),
    onSurface          = Blanco,
    error              = Error,
    onError            = Blanco
)

private val LightColorScheme = lightColorScheme(
    primary            = VerdePrimario,
    onPrimary          = Blanco,
    primaryContainer   = VerdeClaro,
    onPrimaryContainer = VerdeOscuro,
    secondary          = VerdeHover,
    onSecondary        = Blanco,
    background         = FondoApp,
    onBackground       = VerdeOscuro,
    surface            = Blanco,
    onSurface          = VerdeOscuro,
    error              = Error,
    onError            = Blanco
)

@Composable
fun TrenPagoDigitalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
