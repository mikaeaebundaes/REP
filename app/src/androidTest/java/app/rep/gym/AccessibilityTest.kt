package app.rep.gym

import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.platform.app.InstrumentationRegistry
import app.rep.gym.core.design.RepTheme
import app.rep.gym.feature.routines.RoutineRoute
import app.rep.gym.feature.routines.RoutineViewModel
import app.rep.gym.feature.routines.SampleRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

/**
 * Runs the Accessibility Test Framework checks (touch targets, contrast, labels) on the queue and
 * the editor, and checks what accessibility services announce for rows and fields.
 */
class AccessibilityTest {
    @get:Rule val rule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val sample = SampleRoutine(context)
    private val squat = sample.items.first()

    private fun string(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

    private fun launch() {
        val model = RoutineViewModel(FakeRoutineDao(), sample)
        rule.setContent { RepTheme { RoutineRoute(model) } }
        rule.waitUntil(5_000) { model.state.value.items.isNotEmpty() }
    }

    /** Checks every window, including the bottom sheet and drop-down menus. */
    private fun checkAllWindows() {
        val roots = rule.onAllNodes(isRoot())
        repeat(roots.fetchSemanticsNodes().size) { roots[it].tryPerformAccessibilityChecks() }
    }

    private fun hasError(@StringRes id: Int) =
        SemanticsMatcher.expectValue(SemanticsProperties.Error, string(id))

    @Test fun queueAndEditorPassAccessibilityChecks() {
        rule.enableAccessibilityChecks()
        launch()
        checkAllWindows()

        rule.onNodeWithText(squat.name).performClick()
        checkAllWindows()

        rule.onNodeWithText(string(R.string.sets_label)).performTextReplacement("0")
        rule.onNodeWithText(string(R.string.reps_label)).performTextReplacement("1000")
        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        checkAllWindows()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()
        rule.onNodeWithText(string(R.string.machine_name_label)).performTextInput(" ")
        checkAllWindows()
    }

    @Test fun rowSeparatesEditAndMoveActions() {
        launch()
        val editLabel = string(R.string.edit_exercise, squat.name)
        val moveLabel = string(R.string.move_exercise, squat.name)
        assertNotEquals(editLabel, moveLabel)

        val row = rule.onNode(
            SemanticsMatcher("edit click label for ${squat.name}") {
                it.config.getOrNull(SemanticsActions.OnClick)?.label == editLabel
            }
        )
        row.assert(hasText(squat.name))
        row.assert(hasText(string(R.string.exercise_summary, squat.machine, squat.sets, squat.reps)))
        val handle = rule.onNodeWithContentDescription(moveLabel)
        assertNotEquals(
            "The handle must be a separate node from the edit area",
            row.fetchSemanticsNode().id,
            handle.fetchSemanticsNode().id
        )
    }

    @Test fun fieldsAnnounceLabelValueAndError() {
        launch()
        rule.onNodeWithText(squat.name).performClick()

        val sets = rule.onNodeWithText(string(R.string.sets_label))
        sets.assert(hasText(squat.sets.toString()))
        assertEquals(null, sets.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Error))
        sets.performTextReplacement("0")
        sets.assert(hasError(R.string.sets_out_of_range))
        sets.assert(hasText(string(R.string.sets_out_of_range)))

        val reps = rule.onNodeWithText(string(R.string.reps_label))
        reps.performTextReplacement("1000")
        reps.assert(hasError(R.string.reps_out_of_range))

        rule.onNodeWithText(string(R.string.machine_label)).performClick()
        rule.onNodeWithText(string(R.string.other_machine)).performClick()
        val name = rule.onNodeWithText(string(R.string.machine_name_label))
        name.performTextInput(" ")
        name.assert(hasError(R.string.machine_required))
    }
}
