package br.com.heropedia.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ícones de traço do app. A cor vem do Icon que os usa. */
object HeroIcons {
    val Search = line("search", "M10.5 3.5a7 7 0 1 0 0 14a7 7 0 1 0 0-14M15.8 15.8L21 21")
    val Back = line("back", "M20 12H5M11 5.5L4.5 12L11 18.5")
    val Close = line("close", "M6 6L18 18M18 6L6 18")
    val Check = line("check", "M5 12.5L10 17.5L19.5 7")
    val Share = line("share", "M12 15V3.5M7.5 7.5L12 3L16.5 7.5M5 12.5V20.5H19V12.5")
    val Shuffle = line("shuffle", "M3 7H7L16 17H21M3 17H7L9.5 14.2M13.5 9.8L16 7H21M18.5 4.5L21 7L18.5 9.5M18.5 14.5L21 17L18.5 19.5")
    val Home = line("home", "M4 11L12 4L20 11V20H14.5V14.5H9.5V20H4Z")
    val Arena = line("arena", "M4 4L15.5 15.5M20 4L8.5 15.5M13 18L18 13M11 18L6 13M16.5 16.5L20 20M7.5 16.5L4 20")
    private const val HEART = "M12 20.5C5 15.5 3 12 3 8.8C3 6 5.2 4 7.7 4C9.5 4 11.1 5 12 6.6C12.9 5 14.5 4 16.3 4C18.8 4 21 6 21 8.8C21 12 19 15.5 12 20.5Z"
    val Heart = line("heart", HEART)
    val HeartFilled = line("heart_filled", HEART, filled = true)

    private fun line(name: String, path: String, filled: Boolean = false): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
            pathData = addPathNodes(path),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
}
