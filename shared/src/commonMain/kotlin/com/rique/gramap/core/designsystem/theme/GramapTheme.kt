package com.rique.gramap.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// The bright brand orange is reserved for fills. Ink orange is used for text and progress.
internal val GramapOrange = Color(0xFFFF7A45)
internal val GramapInk = Color(0xFF2B2420)

private val GramapColors = lightColorScheme(
    primary = Color(0xFFA43F1B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2D4),
    onPrimaryContainer = Color(0xFF722C15),
    secondary = Color(0xFF79522E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEFC5),
    onSecondaryContainer = Color(0xFF573708),
    tertiary = Color(0xFF11655F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F5F2),
    onTertiaryContainer = Color(0xFF114E48),
    background = Color(0xFFFFF8F0),
    onBackground = GramapInk,
    surface = Color(0xFFFFF8F0),
    onSurface = GramapInk,
    surfaceVariant = Color(0xFFF5EAE0),
    onSurfaceVariant = Color(0xFF665950),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF2E9),
    surfaceContainer = Color(0xFFF5EAE0),
    surfaceContainerHigh = Color(0xFFF0E4D8),
    surfaceContainerHighest = Color(0xFFEADBCF),
    outline = Color(0xFF887569),
    outlineVariant = Color(0xFFE6D7CA),
    error = Color(0xFF9B3033),
    onError = Color.White,
    errorContainer = Color(0xFFFCEBE9),
    onErrorContainer = Color(0xFF742326),
)

private val BaseTypography = Typography()
private val GramapTypography = BaseTypography.copy(
    headlineLarge = BaseTypography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = BaseTypography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = BaseTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
)

@Composable
internal fun GramapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GramapColors,
        typography = GramapTypography,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
        ),
        content = content,
    )
}
