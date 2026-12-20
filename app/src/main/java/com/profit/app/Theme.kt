package com.profit.app

import android.graphics.Typeface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

val DisplayFont = FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))

class Pal(
    val bg: Color, val surface: Color, val surface2: Color, val line: Color, val fg: Color, val mute: Color,
    val accent: Color, val amber: Color, val good: Color, val water: Color, val dark: Boolean
)

val DarkPal = Pal(
    Color(0xFF141214), Color(0xFF1E1B1F), Color(0xFF29252B), Color(0xFF37323A), Color(0xFFF5F1F3), Color(0xFFA69FA5),
    Color(0xFFF0434F), Color(0xFFFFB02E), Color(0xFF3ECF8E), Color(0xFF4AA8FF), true
)
val LightPal = Pal(
    Color(0xFFF6F2F4), Color(0xFFFFFFFF), Color(0xFFEFE9EC), Color(0xFFDDD4D8), Color(0xFF1D181B), Color(0xFF6A6065),
    Color(0xFFD62839), Color(0xFFB56A00), Color(0xFF14845A), Color(0xFF1A6FC4), false
)
val LocalPal = staticCompositionLocalOf { DarkPal }

@Composable
fun pal(): Pal = LocalPal.current

@Composable
fun ProFitTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) DarkPal else LightPal
    val scheme = if (dark) darkColorScheme(
        primary = p.accent, onPrimary = Color.White, background = p.bg, onBackground = p.fg,
        surface = p.surface, onSurface = p.fg, surfaceVariant = p.surface2, onSurfaceVariant = p.mute, outline = p.line
    ) else lightColorScheme(
        primary = p.accent, onPrimary = Color.White, background = p.bg, onBackground = p.fg,
        surface = p.surface, onSurface = p.fg, surfaceVariant = p.surface2, onSurfaceVariant = p.mute, outline = p.line
    )
    CompositionLocalProvider(LocalPal provides p) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}
