package id.imani.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmIvory,
    primaryContainer = PaleGreen,
    onPrimaryContainer = ForestGreen,
    secondary = SoftSage,
    onSecondary = Charcoal,
    tertiary = MutedGold,
    background = WarmIvory,
    onBackground = Charcoal,
    surface = CardWhite,
    onSurface = Charcoal,
    surfaceVariant = PaleGreen,
    onSurfaceVariant = MutedText
)

private val DarkColors = darkColorScheme(
    primary = SoftSage,
    onPrimary = DarkBackground,
    primaryContainer = ForestGreen,
    onPrimaryContainer = WarmIvory,
    secondary = MutedGold,
    onSecondary = DarkBackground,
    tertiary = MutedGold,
    background = DarkBackground,
    onBackground = WarmIvory,
    surface = DarkSurface,
    onSurface = WarmIvory,
    surfaceVariant = ForestGreen,
    onSurfaceVariant = SoftSage
)

@Composable
fun ImaniTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ImaniTypography,
        content = content
    )
}
