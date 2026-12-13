package app.rep.gym.core.design

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

private val colors = darkColorScheme(
    primary = Color(0xFFBC99FF),
    onPrimary = Color(0xFF190D29),
    primaryContainer = Color(0xFF392B50),
    background = Color(0xFF060606),
    surface = Color(0xFF1B1B1C),
    onSurface = Color(0xFFFAFAFA),
    onSurfaceVariant = Color(0xFFC6C2CC)
)

private val type = Typography().let {
    it.copy(
        headlineLarge = it.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.Bold),
        labelLarge = it.labelLarge.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
fun RepTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
