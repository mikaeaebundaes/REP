package app.rep.gym.feature.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rep.gym.R
import app.rep.gym.core.design.RepTheme
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun RoutineScreen(state: RoutineState, move: (Int, Int) -> Unit, save: () -> Unit) {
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
        LazyColumn(state = scroll, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(state.items, key = { _, item -> item.id }) { index, item ->
                ReorderableItem(reorder, key = item.id) { dragging ->
                    var menu by remember { mutableStateOf(false) }
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (dragging) palette.primaryContainer else palette.surface, RoundedCornerShape(24.dp))
                            .padding(start = 16.dp, end = 6.dp, top = 16.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text((index + 1).toString().padStart(2, '0'), color = palette.primary, style = type.labelLarge)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, color = palette.onSurface, style = type.titleMedium)
                            Text(
                                stringResource(R.string.exercise_summary, item.machine, item.sets, item.reps),
                                color = palette.onSurfaceVariant
                            )
                        }
                        Box {
                            val moveLabel = stringResource(R.string.move_exercise, item.name)
                            IconButton(
                                onClick = { menu = true },
                                modifier = Modifier.draggableHandle(onDragStopped = { save() })
                                    .semantics { contentDescription = moveLabel }
                            ) {
                                Text("≡", color = palette.primary, fontSize = 28.sp)
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                listOf(-1 to R.string.move_up, 1 to R.string.move_down).forEach { (delta, label) ->
                                    DropdownMenuItem(
                                        text = { Text(stringResource(label)) },
                                        enabled = index + delta in state.items.indices,
                                        onClick = {
                                            menu = false
                                            move(index, index + delta)
                                            save()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun RoutinePreview() {
    val sample = SampleRoutine(LocalContext.current)
    RepTheme { RoutineScreen(RoutineState(sample.items), { _, _ -> }, {}) }
}
