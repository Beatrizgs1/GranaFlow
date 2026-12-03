package br.edu.unasp.granaflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

object GranaTheme {
    val colors: GranaColors
        @Composable get() = LocalGranaColors.current
}

@Composable
fun GranaFlowTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val grana = if (darkTheme) DarkGranaColors else LightGranaColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = grana.primary,
            onPrimary = grana.onPrimary,
            secondary = grana.mint,
            background = grana.background,
            surface = grana.surface,
            surfaceContainerLow = grana.surface,
            surfaceContainerHigh = grana.surface,
            onBackground = grana.ink,
            onSurface = grana.ink,
            onSurfaceVariant = grana.muted,
            error = grana.expense,
            outline = grana.line
        )
    } else {
        lightColorScheme(
            primary = grana.primary,
            onPrimary = grana.onPrimary,
            secondary = grana.mint,
            background = grana.background,
            surface = grana.surface,
            surfaceContainerLow = grana.surface,
            surfaceContainerHigh = grana.surface,
            onBackground = grana.ink,
            onSurface = grana.ink,
            onSurfaceVariant = grana.muted,
            error = grana.expense,
            outline = grana.line
        )
    }
    CompositionLocalProvider(LocalGranaColors provides grana) {
        MaterialTheme(
            colorScheme = scheme,
            typography = GranaTypography,
            shapes = GranaShapes,
            content = content
        )
    }
}
