package br.com.pratodasemana.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta própria (verde + laranja); os pares texto/fundo têm contraste de pelo menos 4,5:1.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E37),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC4EBD0),
    onPrimaryContainer = Color(0xFF00210F),
    secondary = Color(0xFF8A4B00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCBE),
    onSecondaryContainer = Color(0xFF2C1600),
    background = Color(0xFFF7FBF5),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF7FBF5),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDCE5DB),
    onSurfaceVariant = Color(0xFF404941),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ED7AF),
    onPrimary = Color(0xFF00391E),
    primaryContainer = Color(0xFF00522D),
    onPrimaryContainer = Color(0xFFC4EBD0),
    secondary = Color(0xFFFFB870),
    onSecondary = Color(0xFF492900),
    secondaryContainer = Color(0xFF693800),
    onSecondaryContainer = Color(0xFFFFDCBE),
    background = Color(0xFF101511),
    onBackground = Color(0xFFDFE4DD),
    surface = Color(0xFF101511),
    onSurface = Color(0xFFDFE4DD),
    surfaceVariant = Color(0xFF404941),
    onSurfaceVariant = Color(0xFFC0C9BF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun PratoDaSemanaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
