package com.example.simple_gallery.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.inter_bold
import simple_gallery.sharedui.generated.resources.inter_medium
import simple_gallery.sharedui.generated.resources.inter_regular
import simple_gallery.sharedui.generated.resources.inter_semibold

private val ColorScheme = darkColorScheme(
    primary = GalleryColors.Primary,
    onPrimary = GalleryColors.OnPrimary,
    secondaryContainer = GalleryColors.NavIndicator,
    onSecondaryContainer = GalleryColors.PrimaryLight,
    background = GalleryColors.Background,
    onBackground = GalleryColors.Text,
    surface = GalleryColors.Background,
    onSurface = GalleryColors.Text,
    onSurfaceVariant = GalleryColors.TextMuted,
    surfaceContainer = GalleryColors.Surface,
    surfaceContainerHigh = GalleryColors.SurfaceRaised,
    surfaceContainerHighest = GalleryColors.SurfaceHover,
    outline = GalleryColors.OutlineButton,
    error = GalleryColors.Danger,
)

@Composable
fun GalleryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, typography = galleryTypography()) {
        CompositionLocalProvider(LocalContentColor provides GalleryColors.Text, content = content)
    }
}

@Composable
private fun galleryTypography(): Typography {
    val inter = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
        Font(Res.font.inter_bold, FontWeight.Bold),
    )

    fun style(size: Int, lineHeight: Int, weight: FontWeight) =
        TextStyle(fontFamily = inter, fontSize = size.sp, lineHeight = lineHeight.sp, fontWeight = weight)

    return Typography(
        headlineMedium = style(28, 36, FontWeight.SemiBold),
        headlineSmall = style(24, 32, FontWeight.SemiBold),
        titleLarge = style(20, 28, FontWeight.Bold),
        titleMedium = style(16, 22, FontWeight.SemiBold),
        titleSmall = style(14, 20, FontWeight.SemiBold),
        bodyLarge = style(16, 22, FontWeight.Normal),
        bodyMedium = style(14, 20, FontWeight.Normal),
        bodySmall = style(13, 18, FontWeight.Normal),
        labelLarge = style(14, 20, FontWeight.SemiBold),
        labelMedium = style(12, 15, FontWeight.Medium),
        labelSmall = style(12, 15, FontWeight.Normal),
    )
}
