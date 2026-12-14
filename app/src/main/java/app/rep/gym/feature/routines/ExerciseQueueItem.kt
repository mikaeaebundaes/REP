package app.rep.gym.feature.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.rep.gym.R
import app.rep.gym.core.design.RepTheme
import app.rep.gym.core.design.queuePosition

/**
 * One exercise in the routine queue.
 *
 * Tapping the position, name or summary calls [onEdit]. The handle on the right is separate: a
 * tap opens the accessible move up/move down menu and [handleModifier] lets the caller attach
 * the drag gesture. Neither handle action opens the editor.
 *
 * @param position 1-based position shown with two digits.
 */
@Composable
fun ExerciseQueueItem(
    position: Int,
    name: String,
    machine: String,
    sets: Int,
    reps: Int,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
    canMoveUp: Boolean = true,
    canMoveDown: Boolean = true,
    dragging: Boolean = false,
    handleModifier: Modifier = Modifier
) {
    val palette = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 78.dp)
            .clip(MaterialTheme.shapes.large)
            .background(if (dragging) palette.primaryContainer else palette.surface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    onClickLabel = stringResource(R.string.edit_exercise, name),
                    role = Role.Button,
                    onClick = onEdit
                )
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(position.toString().padStart(2, '0'), color = palette.primary, style = type.queuePosition)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(name, color = palette.onSurface, style = type.titleMedium)
                Text(
                    stringResource(R.string.exercise_summary, machine, sets, reps),
                    color = palette.onSurfaceVariant,
                    style = type.bodySmall
                )
            }
        }
        Box(Modifier.padding(end = 6.dp)) {
            var menu by remember { mutableStateOf(false) }
            IconButton(
                onClick = { menu = true },
                modifier = handleModifier.size(width = 48.dp, height = 60.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_drag_handle),
                    contentDescription = stringResource(R.string.move_exercise, name),
                    tint = palette.primary
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.move_up)) },
                    enabled = canMoveUp,
                    onClick = {
                        menu = false
                        onMoveUp()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.move_down)) },
                    enabled = canMoveDown,
                    onClick = {
                        menu = false
                        onMoveDown()
                    }
                )
            }
        }
    }
}

@Preview(name = "Queue item · 390 dp", widthDp = 390)
@Preview(name = "Queue item · 320 dp, 150 % text", widthDp = 320, fontScale = 1.5f)
@Composable
private fun ExerciseQueueItemPreview() {
    RepTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExerciseQueueItem(
                    position = 1,
                    name = stringResource(R.string.squat),
                    machine = stringResource(R.string.smith_machine),
                    sets = 3,
                    reps = 8,
                    onEdit = {},
                    onMoveUp = {},
                    onMoveDown = {},
                    canMoveUp = false
                )
                ExerciseQueueItem(
                    position = 2,
                    name = stringResource(R.string.romanian_deadlift),
                    machine = stringResource(R.string.free_barbell),
                    sets = 3,
                    reps = 10,
                    onEdit = {},
                    onMoveUp = {},
                    onMoveDown = {},
                    dragging = true
                )
                ExerciseQueueItem(
                    position = 12,
                    name = stringResource(R.string.leg_press),
                    machine = stringResource(R.string.incline_leg_press),
                    sets = 12,
                    reps = 999,
                    onEdit = {},
                    onMoveUp = {},
                    onMoveDown = {},
                    canMoveDown = false
                )
            }
        }
    }
}
