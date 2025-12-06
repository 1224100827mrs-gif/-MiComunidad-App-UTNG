package mx.edu.utng.mrs.mycomunidad.utilidades

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme

object GradientUtils {

    @Composable
    fun getPrimaryGradient(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primaryContainer
            )
        )
    }

    @Composable
    fun getSecondaryGradient(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.secondaryContainer
            )
        )
    }

    @Composable
    fun getSurfaceGradient(): Brush {
        return Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }

    @Composable
    fun getBackgroundGradient(): Brush {
        return Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    // Estos no necesitan @Composable porque no usan MaterialTheme
    fun getSuccessGradient(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF10B981),
                Color(0xFF059669)
            )
        )
    }

    fun getWarningGradient(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFF59E0B),
                Color(0xFFD97706)
            )
        )
    }

    fun getErrorGradient(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFEF4444),
                Color(0xFFDC2626)
            )
        )
    }
}