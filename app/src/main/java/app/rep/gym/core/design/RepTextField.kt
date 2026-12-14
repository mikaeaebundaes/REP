package app.rep.gym.core.design

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.rep.gym.R

/**
 * REP text field with a persistent label above the input and the error message below it.
 *
 * The label and the error are drawn inside the field's decoration, so accessibility services
 * announce them together with the value. Pass [KeyboardType.Number] in [keyboardOptions] for
 * numeric input. A non-null [error] marks the field as invalid. The field fills the width that
 * [modifier] allows.
 */
@Composable
fun RepTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val palette = MaterialTheme.colorScheme
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isError = error != null
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surfaceContainerHighest,
        unfocusedContainerColor = palette.surfaceContainerHighest,
        disabledContainerColor = palette.surfaceContainerHighest,
        errorContainerColor = palette.surfaceContainerHighest,
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = palette.error,
        cursorColor = palette.primary,
        errorCursorColor = palette.error
    )
    val textColor = if (enabled) palette.onSurface else palette.onSurface.copy(alpha = 0.38f)
    // The text field only scrolls its cursor into view. When an error appears below a focused
    // field, scroll the whole field so the message is not left under the keyboard.
    val bringIntoView = remember { BringIntoViewRequester() }
    val focused by source.collectIsFocusedAsState()
    LaunchedEffect(focused, error) {
        if (focused && error != null) bringIntoView.bringIntoView()
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .bringIntoViewRequester(bringIntoView)
            .semantics { if (error != null) error(error) },
        enabled = enabled,
        readOnly = readOnly,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        interactionSource = source,
        cursorBrush = SolidColor(if (isError) palette.error else palette.primary),
        decorationBox = { innerTextField ->
            Column(Modifier.fillMaxWidth()) {
                Text(label, color = palette.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                // Column relaxes the minimum width; propagate it so the container fills the field.
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) {
                    OutlinedTextFieldDefaults.DecorationBox(
                        value = value,
                        innerTextField = innerTextField,
                        enabled = enabled,
                        singleLine = true,
                        visualTransformation = VisualTransformation.None,
                        interactionSource = source,
                        isError = isError,
                        trailingIcon = trailingIcon,
                        colors = colors,
                        // 14 dp + 24 sp line + 14 dp keeps the 52 dp minimum height of REP UI 0.1.
                        contentPadding = OutlinedTextFieldDefaults.contentPadding(top = 14.dp, bottom = 14.dp),
                        container = {
                            OutlinedTextFieldDefaults.Container(
                                enabled = enabled,
                                isError = isError,
                                interactionSource = source,
                                colors = colors,
                                shape = MaterialTheme.shapes.small
                            )
                        }
                    )
                }
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = palette.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    )
}

@Preview(name = "RepTextField states", widthDp = 320)
@Composable
private fun RepTextFieldPreview() {
    RepTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                RepTextField(
                    value = stringResource(R.string.smith_machine),
                    onValueChange = {},
                    label = stringResource(R.string.machine_name_label),
                    modifier = Modifier.fillMaxWidth()
                )
                Row {
                    RepTextField(
                        value = "4",
                        onValueChange = {},
                        label = stringResource(R.string.sets_label),
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                    )
                    Spacer(Modifier.width(12.dp))
                    RepTextField(
                        value = "0",
                        onValueChange = {},
                        label = stringResource(R.string.reps_label),
                        modifier = Modifier.weight(1f),
                        error = stringResource(R.string.reps_out_of_range),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                RepTextField(
                    value = "",
                    onValueChange = {},
                    label = stringResource(R.string.machine_name_label),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                )
            }
        }
    }
}
