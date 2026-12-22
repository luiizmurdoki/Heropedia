package br.com.heropedia.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.WorkType

object HeroColors {
    val Night = Color(0xFF0B0D17)
    val Surface = Color(0xFF171A2B)
    val SurfaceHigh = Color(0xFF2B3050)
    val Outline = Color(0xFF454B70)
    val Text = Color(0xFFF4F5FB)
    val TextMuted = Color(0xFFC3C7DA)
    val Cyan = Color(0xFF4FD1FF)
    val Pink = Color(0xFFFF4D7D)
    val PinkText = Color(0xFFFF7FA0)
    val Amber = Color(0xFFFFC857)
    val Violet = Color(0xFFB79CFF)
}

val Alignment.color: Color
    get() = when (this) {
        Alignment.HERO -> HeroColors.Cyan
        Alignment.VILLAIN -> HeroColors.PinkText
        Alignment.NEUTRAL -> HeroColors.Amber
    }

val WorkType.color: Color
    get() = when (this) {
        WorkType.FILM -> HeroColors.Cyan
        WorkType.SERIES -> HeroColors.Violet
        WorkType.GAME -> HeroColors.Amber
        WorkType.COMIC -> HeroColors.PinkText
    }

private val Sora = FontFamily(
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_extrabold, FontWeight.ExtraBold),
)

private fun sora(size: Int, line: Int, weight: FontWeight, spacing: Float = 0f) =
    TextStyle(fontFamily = Sora, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp)

private val HeroTypography = Typography(
    displaySmall = sora(38, 42, FontWeight.ExtraBold, -1f),
    headlineSmall = sora(24, 30, FontWeight.ExtraBold),
    titleLarge = sora(20, 26, FontWeight.ExtraBold),
    titleMedium = sora(16, 22, FontWeight.SemiBold),
    titleSmall = sora(14, 20, FontWeight.SemiBold),
    bodyLarge = sora(15, 23, FontWeight.Normal),
    bodyMedium = sora(13, 20, FontWeight.Normal),
    bodySmall = sora(12, 17, FontWeight.Normal),
    labelLarge = sora(14, 20, FontWeight.SemiBold),
    labelMedium = sora(12, 16, FontWeight.SemiBold),
    labelSmall = sora(11, 15, FontWeight.SemiBold),
)

/** O Heropedia é escuro de propósito, como uma sala de cinema: não segue o tema do sistema. */
@Composable
fun HeropediaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = HeroColors.Cyan,
            onPrimary = HeroColors.Night,
            secondary = HeroColors.Pink,
            onSecondary = HeroColors.Night,
            tertiary = HeroColors.Amber,
            background = HeroColors.Night,
            onBackground = HeroColors.Text,
            surface = HeroColors.Night,
            onSurface = HeroColors.Text,
            surfaceVariant = HeroColors.Surface,
            onSurfaceVariant = HeroColors.TextMuted,
            surfaceContainerLow = HeroColors.Surface,
            surfaceContainer = HeroColors.Surface,
            surfaceContainerHigh = HeroColors.SurfaceHigh,
            outline = HeroColors.Outline,
        ),
        typography = HeroTypography,
        content = content,
    )
}
