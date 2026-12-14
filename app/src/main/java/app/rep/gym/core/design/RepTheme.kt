package app.rep.gym.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Surface = Color(0xFF1B1B1C)

/** Container of text fields and menus (REP UI 0.1: `#242426`). */
private val Field = Color(0xFF242426)

private val colors = darkColorScheme(
    primary = Color(0xFFBC99FF),
    onPrimary = Color(0xFF190D29),
    primaryContainer = Color(0xFF392B50),
    background = Color(0xFF060606),
    onBackground = Color(0xFFFAFAFA),
    surface = Surface,
    onSurface = Color(0xFFFAFAFA),
    onSurfaceVariant = Color(0xFFC6C2CC),
    surfaceContainerLow = Surface,
    surfaceContainer = Field,
    surfaceContainerHigh = Field,
    surfaceContainerHighest = Field
)

private val type = Typography().let {
    it.copy(
        // Routine title and exercise title in the editor.
        headlineLarge = it.headlineLarge.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold),
        // Exercise name in the queue and primary action label.
        titleMedium = it.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold),
        // Machine, sets and reps summary, hints and field errors.
        bodySmall = it.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        labelLarge = it.labelLarge.copy(fontWeight = FontWeight.Bold)
    )
}

private val shapes = Shapes(
    // Text fields.
    small = RoundedCornerShape(15.dp),
    // Queue rows.
    large = RoundedCornerShape(24.dp)
)

/** Two-digit position in the exercise queue: 15 sp, bold and monospaced. */
val Typography.queuePosition: TextStyle
    get() = labelLarge.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold
    )

@Composable
fun RepTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = type, shapes = shapes, content = content)
}
