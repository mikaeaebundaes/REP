package app.rep.gym

import android.view.KeyEvent
import androidx.annotation.StringRes
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.platform.app.InstrumentationRegistry
import app.rep.gym.core.design.RepTheme
import app.rep.gym.feature.routines.RoutineRoute
import app.rep.gym.feature.routines.RoutineScreen
import app.rep.gym.feature.routines.RoutineState
import app.rep.gym.feature.routines.RoutineViewModel
import app.rep.gym.feature.routines.SampleRoutine
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RoutineTest {
    @get:Rule val rule = createComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val sample = SampleRoutine(context)
    private val squat = sample.items.first()

    private fun string(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

    private fun summary(machine: String, sets: Int, reps: Int) = string(R.string.exercise_summary, machine, sets, reps)

    /** Matches the row area whose accessible click label is [R.string.edit_exercise] for [name]. */
    private fun editAction(name: String) = SemanticsMatcher("edit click label for $name") {
        it.config.getOrNull(SemanticsActions.OnClick)?.label == string(R.string.edit_exercise, name)
    }

    private fun launch(dao: FakeRoutineDao = FakeRoutineDao()): RoutineViewModel {
        val model = RoutineViewModel(dao, sample)
        rule.setContent { RepTheme { RoutineRoute(model) } }
        rule.waitUntil(5_000) { model.state.value.items.isNotEmpty() }
        return model
    }

    private fun openSquatEditor() {
        rule.onNode(editAction(squat.name)).performClick()
        rule.onNodeWithText(string(R.string.edit_exercise_title)).assertIsDisplayed()
    }

    private fun typeSmith02FourBySix() {
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()
        rule.onNodeWithText(string(R.string.machine_name_label)).performTextInput("Smith 02")
        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("4")
        rule.onNodeWithText(string(R.string.reps_label)).performTextReplacement("6")
    }

    private fun waitForEditorClosed(model: RoutineViewModel) {
        rule.waitUntil(5_000) { model.state.value.editor == null }
        rule.onNodeWithText(string(R.string.edit_exercise_title)).assertDoesNotExist()
    }

    @Test fun moveWithAccessibleMenu() {
        val rows = sample.items
        var moved: Pair<Int, Int>? = null
        rule.setContent { RepTheme { RoutineScreen(RoutineState(rows), { a, b -> moved = a to b }, {}) } }
        val moveLabel = string(R.string.move_exercise, rows.first().name)
        rule.onNodeWithContentDescription(moveLabel).performClick()
        rule.onNodeWithText(string(R.string.move_down)).performClick()
        rule.runOnIdle { assertEquals(0 to 1, moved) }
    }

    @Test fun editSquatShowsNewSummaryInSameRow() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        openSquatEditor()
        typeSmith02FourBySix()
        rule.onNodeWithText(string(R.string.save_changes)).performScrollTo().performClick()

        waitForEditorClosed(model)
        rule.onNode(editAction(squat.name)).assert(hasText(summary("Smith 02", 4, 6)))
        rule.onNodeWithText(string(R.string.exercise_saved, squat.name)).assertIsDisplayed()
        assertEquals(1, dao.commits)
        assertEquals(listOf(1L, 2L, 3L), model.state.value.items.map { it.id })
    }

    @Test fun cancelButtonKeepsOriginalValues() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        openSquatEditor()
        typeSmith02FourBySix()
        rule.onNodeWithText(string(R.string.cancel)).performScrollTo().performClick()

        waitForEditorClosed(model)
        rule.onNode(editAction(squat.name)).assert(hasText(summary(squat.machine, squat.sets, squat.reps)))
        assertEquals(0, dao.commits)
    }

    @Test fun closeButtonKeepsOriginalValues() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        openSquatEditor()
        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("5")
        rule.onNodeWithContentDescription(string(R.string.close)).performScrollTo().performClick()

        waitForEditorClosed(model)
        rule.onNode(editAction(squat.name)).assert(hasText(summary(squat.machine, squat.sets, squat.reps)))
        assertEquals(0, dao.commits)
    }

    @Test fun backKeepsOriginalValues() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        openSquatEditor()
        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("5")
        rule.waitForIdle()
        // The first Back may only hide the keyboard.
        repeat(2) {
            if (model.state.value.editor != null) {
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                rule.waitForIdle()
            }
        }

        waitForEditorClosed(model)
        rule.onNode(editAction(squat.name)).assert(hasText(summary(squat.machine, squat.sets, squat.reps)))
        assertEquals(0, dao.commits)
    }

    @Test fun invalidFieldsShowReasonAndBlockSaving() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        openSquatEditor()
        val save = rule.onNodeWithText(string(R.string.save_changes))
        save.assertIsEnabled()

        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("0")
        rule.onNodeWithText(string(R.string.sets_out_of_range)).assertIsDisplayed()
        save.assertIsNotEnabled()
        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("12")
        rule.onNodeWithText(string(R.string.reps_label)).performTextReplacement("1000")
        rule.onNodeWithText(string(R.string.reps_out_of_range)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.reps_label)).performTextReplacement("999")
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()
        // A blank name blocks saving at once; its error waits until the user touches the field.
        save.assertIsNotEnabled()
        rule.onNodeWithText(string(R.string.machine_required)).assertDoesNotExist()
        val name = rule.onNodeWithText(string(R.string.machine_name_label))
        name.performTextInput("S")
        name.performTextReplacement("")
        rule.onNodeWithText(string(R.string.machine_required)).assertIsDisplayed()
        save.assertIsNotEnabled()

        save.performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals(0, dao.commits)
        rule.onNodeWithText(string(R.string.edit_exercise_title)).assertIsDisplayed()
        assertEquals(sample.items, model.state.value.items)
    }

    @Test fun blankCustomMachineErrorAppearsAfterLeavingField() {
        val dao = FakeRoutineDao()
        launch(dao)
        openSquatEditor()
        val save = rule.onNodeWithText(string(R.string.save_changes))
        val error = rule.onNodeWithText(string(R.string.machine_required))
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()

        rule.onNodeWithText(string(R.string.machine_name_label)).performClick()
        error.assertDoesNotExist()
        save.assertIsNotEnabled()
        rule.onNodeWithText(string(R.string.sets_label)).performClick()
        error.assertIsDisplayed()
        save.assertIsNotEnabled()

        // A listed machine is valid again; choosing the other option again starts untouched.
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(squat.machine).performClick()
        error.assertDoesNotExist()
        save.assertIsEnabled()
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()
        error.assertDoesNotExist()
        save.assertIsNotEnabled()
        assertEquals(0, dao.commits)
    }

    @Test fun failedSaveKeepsDraftAndRetrySavesOnce() {
        val dao = FakeRoutineDao().apply { saveFailures.add(IOException("Simulated I/O failure")) }
        val model = launch(dao)
        openSquatEditor()
        typeSmith02FourBySix()
        rule.onNodeWithText(string(R.string.save_changes)).performScrollTo().performClick()

        rule.waitUntil(5_000) { model.state.value.editor?.saveFailed == true }
        rule.onNodeWithText(string(R.string.save_failed)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.machine_name_label)).assert(hasText("Smith 02"))
        rule.onNodeWithText(string(R.string.sets_label)).assert(hasText("4"))
        rule.onNodeWithText(string(R.string.reps_label)).assert(hasText("6"))
        assertEquals(0, dao.commits)

        rule.onNodeWithText(string(R.string.retry)).performScrollTo().performClick()
        waitForEditorClosed(model)
        assertEquals(1, dao.commits)
        rule.onNode(editAction(squat.name)).assert(hasText(summary("Smith 02", 4, 6)))
    }

    @Test fun repeatedSaveDuringSlowWriteCommitsOnce() {
        val gate = CompletableDeferred<Unit>()
        val dao = FakeRoutineDao().apply { this.gate = gate }
        val model = launch(dao)
        openSquatEditor()
        typeSmith02FourBySix()
        rule.onNodeWithText(string(R.string.save_changes)).performScrollTo().performClick()

        val saving = rule.onNodeWithText(string(R.string.saving))
        saving.assertIsDisplayed()
        saving.assertIsNotEnabled()
        saving.performScrollTo().performClick()
        rule.onNodeWithText(string(R.string.cancel)).assertIsNotEnabled()

        gate.complete(Unit)
        waitForEditorClosed(model)
        assertEquals(1, dao.commits)
    }

    @Test fun handleTapMovesWithoutOpeningEditor() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        rule.onNodeWithContentDescription(string(R.string.move_exercise, squat.name)).performClick()
        rule.onNodeWithText(string(R.string.move_down)).performClick()

        rule.waitUntil(5_000) { dao.commits == 1 }
        assertEquals(listOf(2L, 1L, 3L), model.state.value.items.map { it.id })
        assertNull(model.state.value.editor)
        rule.onNodeWithText(string(R.string.edit_exercise_title)).assertDoesNotExist()
    }

    @Test fun handleDragMovesWithoutOpeningEditor() {
        val dao = FakeRoutineDao()
        val model = launch(dao)
        rule.onNodeWithContentDescription(string(R.string.move_exercise, squat.name)).performTouchInput {
            down(center)
            repeat(30) {
                moveBy(Offset(0f, height * 0.25f))
                advanceEventTime(16)
            }
            up()
        }

        rule.waitUntil(5_000) { dao.commits >= 1 }
        assertEquals(1L, model.state.value.items.last().id)
        assertNull(model.state.value.editor)
        rule.onNodeWithText(string(R.string.edit_exercise_title)).assertDoesNotExist()
    }
}
