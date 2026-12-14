package app.rep.gym.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.rep.gym.R

enum class RepButtonKind {
    /** Pill-shaped violet button for the main action of a screen or panel. */
    Primary,

    /** Text-only button for secondary actions such as Cancel. */
    Text
}

/**
 * REP button. While [loading] is true it shows a progress indicator next to [text] and ignores
 * clicks, so a pending action cannot be submitted twice. The caller supplies the progress label.
 */
@Composable
fun RepButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: RepButtonKind = RepButtonKind.Primary,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val clickable = enabled && !loading
    when (kind) {
        RepButtonKind.Primary -> {
            val palette = MaterialTheme.colorScheme
            val colors = if (loading) {
                // Keep the active colors while saving: the action is in progress, not unavailable.
                ButtonDefaults.buttonColors(
                    disabledContainerColor = palette.primary,
                    disabledContentColor = palette.onPrimary
                )
            } else {
                ButtonDefaults.buttonColors()
            }
            Button(
                onClick = onClick,
                modifier = modifier.heightIn(min = 54.dp),
                enabled = clickable,
                shape = CircleShape,
                colors = colors
            ) {
                ButtonContent(text, loading)
            }
        }
        RepButtonKind.Text -> TextButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 48.dp),
            enabled = clickable,
            shape = CircleShape
        ) {
            ButtonContent(text, loading)
        }
    }
}

@Composable
private fun ButtonContent(text: String, loading: Boolean) {
    if (loading) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = LocalContentColor.current,
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(10.dp))
    }
    Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
}

@Preview(name = "RepButton states", widthDp = 320)
@Composable
private fun RepButtonPreview() {
    RepTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val save = stringResource(R.string.save_changes)
                RepButton(save, {}, Modifier.fillMaxWidth())
                RepButton(stringResource(R.string.saving), {}, Modifier.fillMaxWidth(), loading = true)
                RepButton(save, {}, Modifier.fillMaxWidth(), enabled = false)
                RepButton(stringResource(R.string.cancel), {}, Modifier.fillMaxWidth(), kind = RepButtonKind.Text)
            }
        }
    }
}
