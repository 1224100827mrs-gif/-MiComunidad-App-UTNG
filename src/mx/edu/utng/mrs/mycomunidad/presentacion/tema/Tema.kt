package mx.edu.utng.mrs.mycomunidad.presentacion.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Color definitions - PALETA MODERNA
private val md_theme_light_primary = Color(0xFF6366F1)  // Índigo moderno
private val md_theme_light_onPrimary = Color(0xFFFFFFFF)
private val md_theme_light_primaryContainer = Color(0xFFE0E7FF)
private val md_theme_light_onPrimaryContainer = Color(0xFF1E1B4B)
private val md_theme_light_secondary = Color(0xFFEC4899)  // Rosa moderno
private val md_theme_light_onSecondary = Color(0xFFFFFFFF)
private val md_theme_light_secondaryContainer = Color(0xFFFCE7F3)
private val md_theme_light_onSecondaryContainer = Color(0xFF831843)
private val md_theme_light_tertiary = Color(0xFF8B5CF6)  // Violeta
private val md_theme_light_onTertiary = Color(0xFFFFFFFF)
private val md_theme_light_tertiaryContainer = Color(0xFFEDE9FE)
private val md_theme_light_onTertiaryContainer = Color(0xFF4C1D95)
private val md_theme_light_error = Color(0xFFEF4444)  // Rojo moderno
private val md_theme_light_onError = Color(0xFFFFFFFF)
private val md_theme_light_errorContainer = Color(0xFFFEE2E2)
private val md_theme_light_onErrorContainer = Color(0xFF7F1D1D)
private val md_theme_light_outline = Color(0xFF6B7280)
private val md_theme_light_background = Color(0xFFFAFAFA)  // Gris muy claro
private val md_theme_light_onBackground = Color(0xFF1F2937)  // Gris oscuro
private val md_theme_light_surface = Color(0xFFFFFFFF)
private val md_theme_light_onSurface = Color(0xFF1F2937)
private val md_theme_light_surfaceVariant = Color(0xFFF3F4F6)
private val md_theme_light_onSurfaceVariant = Color(0xFF6B7280)
private val md_theme_light_inverseSurface = Color(0xFF374151)
private val md_theme_light_inverseOnSurface = Color(0xFFF9FAFB)
private val md_theme_light_inversePrimary = Color(0xFFA5B4FC)
private val md_theme_light_shadow = Color(0xFF000000)
private val md_theme_light_surfaceTint = Color(0xFF6366F1)
private val md_theme_light_outlineVariant = Color(0xFFD1D5DB)
private val md_theme_light_scrim = Color(0xFF000000)

private val md_theme_dark_primary = Color(0xFFA5B4FC)
private val md_theme_dark_onPrimary = Color(0xFF3730A3)
private val md_theme_dark_primaryContainer = Color(0xFF4F46E5)
private val md_theme_dark_onPrimaryContainer = Color(0xFFE0E7FF)
private val md_theme_dark_secondary = Color(0xFFF472B6)
private val md_theme_dark_onSecondary = Color(0xFF831843)
private val md_theme_dark_secondaryContainer = Color(0xFFDB2777)
private val md_theme_dark_onSecondaryContainer = Color(0xFFFCE7F3)
private val md_theme_dark_tertiary = Color(0xFFA78BFA)
private val md_theme_dark_onTertiary = Color(0xFF4C1D95)
private val md_theme_dark_tertiaryContainer = Color(0xFF7C3AED)
private val md_theme_dark_onTertiaryContainer = Color(0xFFEDE9FE)
private val md_theme_dark_error = Color(0xFFFCA5A5)
private val md_theme_dark_onError = Color(0xFF7F1D1D)
private val md_theme_dark_errorContainer = Color(0xFFDC2626)
private val md_theme_dark_onErrorContainer = Color(0xFFFEE2E2)
private val md_theme_dark_outline = Color(0xFF9CA3AF)
private val md_theme_dark_background = Color(0xFF111827)
private val md_theme_dark_onBackground = Color(0xFFF9FAFB)
private val md_theme_dark_surface = Color(0xFF1F2937)
private val md_theme_dark_onSurface = Color(0xFFF9FAFB)
private val md_theme_dark_surfaceVariant = Color(0xFF374151)
private val md_theme_dark_onSurfaceVariant = Color(0xFFD1D5DB)
private val md_theme_dark_inverseSurface = Color(0xFFF9FAFB)
private val md_theme_dark_inverseOnSurface = Color(0xFF374151)
private val md_theme_dark_inversePrimary = Color(0xFF6366F1)
private val md_theme_dark_shadow = Color(0xFF000000)
private val md_theme_dark_surfaceTint = Color(0xFFA5B4FC)
private val md_theme_dark_outlineVariant = Color(0xFF4B5563)
private val md_theme_dark_scrim = Color(0xFF000000)

private val lightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    outline = md_theme_light_outline,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    inverseSurface = md_theme_light_inverseSurface,
    inverseOnSurface = md_theme_light_inverseOnSurface,
    inversePrimary = md_theme_light_inversePrimary,
    surfaceTint = md_theme_light_surfaceTint,
    outlineVariant = md_theme_light_outlineVariant,
    scrim = md_theme_light_scrim,
)

private val darkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    outline = md_theme_dark_outline,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    inverseSurface = md_theme_dark_inverseSurface,
    inverseOnSurface = md_theme_dark_inverseOnSurface,
    inversePrimary = md_theme_dark_inversePrimary,
    surfaceTint = md_theme_dark_surfaceTint,
    outlineVariant = md_theme_dark_outlineVariant,
    scrim = md_theme_dark_scrim,
)

@Composable
fun MyComunidadTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        useDarkTheme -> darkColorScheme
        else -> lightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Tipografia,
        content = content
    )
}

// Colores personalizados para la app
object AppCustomColors {
    // Estados de reportes
    val Pending = Color(0xFFFFA000)
    val Approved = Color(0xFF10B981)  // Verde éxito
    val Rejected = Color(0xFFEF4444)  // Rojo error
    val Resolved = Color(0xFF3B82F6)  // Azul info

    // Tipos de reportes
    val Bache = Color(0xFFEF4444)     // Rojo
    val Alumbrado = Color(0xFFF59E0B) // Amarillo/naranja
    val Basura = Color(0xFF10B981)    // Verde
    val Agua = Color(0xFF3B82F6)      // Azul
    val Otro = Color(0xFF8B5CF6)      // Violeta

    // Colores adicionales
    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)
    val Info = Color(0xFF3B82F6)
}

// Extensión para acceder a colores personalizados
val MaterialTheme.customColors: AppCustomColors
    @Composable
    get() = AppCustomColors