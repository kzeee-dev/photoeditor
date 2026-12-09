package com.example.photoeditor.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Role warna (nilai placeholder; replica-brand mengganti nilainya)
object Tokens {
    val Bg = Color(0xFF121212)
    val Surface = Color(0xFF1C1C1E)
    val Surface2 = Color(0xFF262628)
    val Border = Color(0xFF38383C)
    val BorderInput = Color(0xFF8A8A90)
    val Text = Color(0xFFECECEE)
    val TextMuted = Color(0xFFA4A4AB)
    val Accent = Color(0xFF2BB5A0)
    val OnAccent = Color(0xFF07201C)
    val Danger = Color(0xFFFF6B6B)
    val Success = Color(0xFF4CC38A)
    val Warning = Color(0xFFF0B429)
}

object Spacing { val s0 = 0.dp; val s1 = 4.dp; val s2 = 8.dp; val s3 = 12.dp; val s4 = 16.dp; val s5 = 24.dp; val s6 = 32.dp; val s7 = 48.dp }

private val Dark = darkColorScheme(
    background = Tokens.Bg, surface = Tokens.Surface, surfaceVariant = Tokens.Surface2,
    outline = Tokens.BorderInput, outlineVariant = Tokens.Border,
    onBackground = Tokens.Text, onSurface = Tokens.Text, onSurfaceVariant = Tokens.TextMuted,
    primary = Tokens.Accent, onPrimary = Tokens.OnAccent, error = Tokens.Danger,
)

private val AppTypography = Typography(
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    titleMedium = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(6.dp), medium = RoundedCornerShape(10.dp), large = RoundedCornerShape(16.dp),
)

@Composable
fun PhotoEditorTheme(content: @Composable () -> Unit) {
    // Editor foto: selalu gelap agar penilaian warna foto tidak bias.
    MaterialTheme(colorScheme = Dark, typography = AppTypography, shapes = AppShapes, content = content)
}
