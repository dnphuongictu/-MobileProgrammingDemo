package vn.ictu.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandBlue = Color(0xFF2563B8)
val BrandBlueDark = Color(0xFF123A66)
val BrandTeal = Color(0xFF087F8C)
val ScreenBackground = Color(0xFFF4F8FD)
val PanelBackground = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF13263D)
val TextSecondary = Color(0xFF516171)
val BorderSoft = Color(0xFFC9D9EA)
val SuccessBackground = Color(0xFFE7F5EA)
val SuccessText = Color(0xFF176B36)
val WarningBackground = Color(0xFFFFF2D8)
val WarningText = Color(0xFF8A4B00)
val ErrorBackground = Color(0xFFFDEBEC)
val ErrorText = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    secondary = BrandTeal,
    background = ScreenBackground,
    onBackground = TextPrimary,
    surface = PanelBackground,
    onSurface = TextPrimary,
    outline = BorderSoft,
    error = ErrorText,
    onError = Color.White
)

@Composable
fun MobileProgrammingDemoTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Giáo trình chuẩn hóa ảnh ở light mode; không dùng dynamic color để ảnh tái lập được.
    MaterialTheme(colorScheme = LightColors, typography = Typography(), content = content)
}
