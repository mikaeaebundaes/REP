package app.rep.gym.feature.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rep.gym.R
import app.rep.gym.core.design.RepTheme
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Connects [RoutineScreen] to [RoutineViewModel]. */
@Composable
fun RoutineRoute(model: RoutineViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    RoutineScreen(
        state = state,
        move = model::move,
        save = model::save,
        edit = model::edit,
        changeDraft = model::changeDraft,
        saveEdit = model::saveEdit,
        cancelEdit = model::cancelEdit
    )
}

@Composable
fun RoutineScreen(
    state: RoutineState,
    move: (Int, Int) -> Unit,
    save: () -> Unit,
    edit: (Long) -> Unit = {},
    changeDraft: (ExerciseDraft) -> Unit = {},
    saveEdit: () -> Unit = {},
    cancelEdit: () -> Unit = {}
) {
    val palette = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val scroll = rememberLazyListState()
    val reorder = rememberReorderableLazyListState(scroll) { from, to ->
        move(from.index, to.index)
    }
    Column(
        Modifier.fillMaxSize().background(palette.background).safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.brand_name), color = palette.onSurface, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text(stringResource(R.string.brand_dot), color = palette.primary, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.my_routine), color = palette.primary, style = type.labelLarge, letterSpacing = 2.sp)
        }
        Spacer(Modifier.height(36.dp))
        Text(stringResource(R.string.leg_routine), style = type.headlineLarge, color = palette.onSurface)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.reorder_hint), color = palette.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        if (state.error) Text(stringResource(R.string.routine_access_error), color = palette.error)
        state.savedExercise?.let { name ->
            Text(
                stringResource(R.string.exercise_saved, name),
                modifier = Modifier.padding(bottom = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                color = palette.primary,
                style = type.bodySmall
            )
        }
        LazyColumn(state = scroll, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(state.items, key = { _, item -> item.id }) { index, item ->
                ReorderableItem(reorder, key = item.id) { dragging ->
                    ExerciseQueueItem(
                        position = index + 1,
                        name = item.name,
                        machine = item.machine,
                        sets = item.sets,
                        reps = item.reps,
                        onEdit = { edit(item.id) },
                        onMoveUp = {
                            move(index, index - 1)
                            save()
                        },
                        onMoveDown = {
                            move(index, index + 1)
                            save()
                        },
                        canMoveUp = index > 0,
                        canMoveDown = index < state.items.lastIndex,
                        dragging = dragging,
                        handleModifier = Modifier.draggableHandle(onDragStopped = { save() })
                    )
                }
            }
        }
    }
    state.editor?.let { editor ->
        ExerciseEditorSheet(
            state = editor,
            machineOptions = machineOptions(
                state.items.map { it.machine },
                stringArrayResource(R.array.default_machines).toList()
            ),
            onDraftChange = changeDraft,
            onSave = saveEdit,
            onCancel = cancelEdit
        )
    }
}

@Preview
@Composable
private fun RoutinePreview() {
    val sample = SampleRoutine(LocalContext.current)
    RepTheme { RoutineScreen(RoutineState(sample.items), { _, _ -> }, {}) }
}
