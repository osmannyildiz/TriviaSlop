package cc.osmannyildiz.triviaslop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Aqua,
    onPrimary = Charcoal,
    secondary = NeonPink,
    onSecondary = White,
    tertiary = CitrusYellow,
    onTertiary = Charcoal,
    background = Charcoal,
    onBackground = White,
    surface = Slate,
    onSurface = White,
)

private val LightColorScheme = lightColorScheme(
    primary = NeonBlue,
    onPrimary = White,
    secondary = NeonPink,
    onSecondary = White,
    tertiary = CitrusYellow,
    onTertiary = Charcoal,
    background = White,
    onBackground = Charcoal,
    surface = White,
    onSurface = Charcoal,
)

@Composable
fun TriviaSlopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
