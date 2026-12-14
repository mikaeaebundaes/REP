package app.rep.gym.feature.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rep.gym.R
import app.rep.gym.core.design.RepButton
import app.rep.gym.core.design.RepButtonKind
import app.rep.gym.core.design.RepTextField
import app.rep.gym.core.design.RepTheme
import kotlinx.coroutines.launch

/**
 * Material 3 bottom sheet that hosts [ExerciseEditor]. Closing it in any way (close icon, Cancel
 * button, swipe down, Back or a tap outside) calls [onCancel]. While a save is running the sheet
 * cannot be dismissed, so the result always reaches an open editor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseEditorSheet(
    state: ExerciseEditorState,
    machineOptions: List<String>,
    onDraftChange: (ExerciseDraft) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val saving by rememberUpdatedState(state.saving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !saving }
    )
    val scope = rememberCoroutineScope()
    val hideAndCancel: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) onCancel()
        }
    }
    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState = sheetState,
        sheetGesturesEnabled = !state.saving,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            // The default handle is clickable but only 32 dp wide. Keep its look and give it a
            // 48 dp touch target.
            Box(
                Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                BottomSheetDefaults.DragHandle()
            }
        },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = !state.saving,
            shouldDismissOnClickOutside = !state.saving
        )
    ) {
        ExerciseEditor(state, machineOptions, onDraftChange, onSave, hideAndCancel)
    }
}

/**
 * Form to change the machine, sets and reps of one exercise. Errors appear next to each field
 * and disable saving. [onSave] is ignored while [ExerciseEditorState.saving] is true.
 */
@Composable
fun ExerciseEditor(
    state: ExerciseEditorState,
    machineOptions: List<String>,
    onDraftChange: (ExerciseDraft) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val draft = state.draft
    val editable = !state.saving
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 12.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.edit_exercise_title),
                modifier = Modifier.weight(1f),
                color = palette.primary,
                style = type.labelLarge,
                letterSpacing = 2.sp
            )
            IconButton(onClick = onCancel, enabled = editable) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.close))
            }
        }
        Column(Modifier.padding(end = 12.dp)) {
            Text(
                state.name,
                modifier = Modifier.semantics { heading() },
                color = palette.onSurface,
                style = type.headlineLarge
            )
            Spacer(Modifier.height(24.dp))
            MachinePicker(draft, machineOptions, editable, onDraftChange)
            if (draft.customMachine) {
                Spacer(Modifier.height(16.dp))
                // onFocusChanged also reports the initial state; only a focused-to-unfocused
                // change counts as leaving the field.
                var focused by remember { mutableStateOf(false) }
                RepTextField(
                    value = draft.machine,
                    onValueChange = { onDraftChange(draft.copy(machine = it, machineTouched = true)) },
                    label = stringResource(R.string.machine_name_label),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focus ->
                            if (focused && !focus.isFocused && !draft.machineTouched) {
                                onDraftChange(draft.copy(machineTouched = true))
                            }
                            focused = focus.isFocused
                        },
                    error = if (draft.machineInvalid && draft.machineTouched) {
                        stringResource(R.string.machine_required)
                    } else {
                        null
                    },
                    enabled = editable,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    )
                )
            }
            Spacer(Modifier.height(16.dp))
            Row {
                RepTextField(
                    value = draft.sets,
                    onValueChange = { onDraftChange(draft.copy(sets = it)) },
                    label = stringResource(R.string.sets_label),
                    modifier = Modifier.weight(1f),
                    error = if (draft.setsInvalid) stringResource(R.string.sets_out_of_range) else null,
                    enabled = editable,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                )
                Spacer(Modifier.width(12.dp))
                RepTextField(
                    value = draft.reps,
                    onValueChange = { onDraftChange(draft.copy(reps = it)) },
                    label = stringResource(R.string.reps_label),
                    modifier = Modifier.weight(1f),
                    error = if (draft.repsInvalid) stringResource(R.string.reps_out_of_range) else null,
                    enabled = editable,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.exercise_limits), color = palette.onSurfaceVariant, style = type.bodySmall)
            if (state.saveFailed) {
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.save_failed),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = palette.error,
                    style = type.bodySmall
                )
            }
            Spacer(Modifier.height(24.dp))
            RepButton(
                text = stringResource(
                    when {
                        state.saving -> R.string.saving
                        state.saveFailed -> R.string.retry
                        else -> R.string.save_changes
                    }
                ),
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = draft.isValid,
                loading = state.saving
            )
            Spacer(Modifier.height(4.dp))
            RepButton(
                text = stringResource(R.string.cancel),
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                kind = RepButtonKind.Text,
                enabled = editable
            )
        }
    }
}

/** Drop-down with the known machines plus an "other machine" option that reveals a name field. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MachinePicker(
    draft: ExerciseDraft,
    options: List<String>,
    enabled: Boolean,
    onDraftChange: (ExerciseDraft) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val other = stringResource(R.string.other_machine)
    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { expanded = it && enabled }
    ) {
        RepTextField(
            value = if (draft.customMachine) other else draft.machine,
            onValueChange = {},
            label = stringResource(R.string.machine_label),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
            error = if (!draft.customMachine && draft.machineInvalid) stringResource(R.string.machine_required) else null,
            enabled = enabled,
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                val selected = !draft.customMachine && option == draft.machine.trim()
                DropdownMenuItem(
                    text = {
                        Text(option, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    },
                    modifier = Modifier.semantics { this.selected = selected },
                    onClick = {
                        onDraftChange(draft.copy(machine = option, customMachine = false))
                        expanded = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(other) },
                modifier = Modifier.semantics { this.selected = draft.customMachine },
                onClick = {
                    if (!draft.customMachine) {
                        onDraftChange(draft.copy(machine = "", customMachine = true, machineTouched = false))
                    }
                    expanded = false
                }
            )
        }
    }
}

@Composable
private fun EditorPreview(draft: ExerciseDraft, saving: Boolean = false, saveFailed: Boolean = false) {
    RepTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            val options = machineOptions(
                listOf(
                    stringResource(R.string.smith_machine),
                    stringResource(R.string.free_barbell),
                    stringResource(R.string.incline_leg_press)
                ),
                stringArrayResource(R.array.default_machines).toList()
            )
            val state = ExerciseEditorState(1, stringResource(R.string.squat), draft, saving, saveFailed)
            ExerciseEditor(state, options, {}, {}, {}, Modifier.padding(top = 8.dp))
        }
    }
}

@Preview(name = "Editor · valid · 390 dp", widthDp = 390)
@Preview(name = "Editor · valid · 320 dp", widthDp = 320)
@Composable
private fun ExerciseEditorValidPreview() {
    EditorPreview(ExerciseDraft(stringResource(R.string.smith_machine), "3", "8"))
}

@Preview(name = "Editor · errors · 390 dp", widthDp = 390)
@Preview(name = "Editor · errors · 320 dp, 150 % text", widthDp = 320, fontScale = 1.5f)
@Composable
private fun ExerciseEditorErrorPreview() {
    EditorPreview(ExerciseDraft("", "0", "1000", customMachine = true, machineTouched = true))
}

@Preview(name = "Editor · saving", widthDp = 390)
@Composable
private fun ExerciseEditorSavingPreview() {
    EditorPreview(ExerciseDraft(stringResource(R.string.free_barbell), "4", "6"), saving = true)
}

@Preview(name = "Editor · save failed", widthDp = 390)
@Composable
private fun ExerciseEditorFailedPreview() {
    EditorPreview(ExerciseDraft(stringResource(R.string.free_barbell), "4", "6"), saveFailed = true)
}
