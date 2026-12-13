package app.rep.gym

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import app.rep.gym.core.design.RepTheme
import app.rep.gym.feature.routines.RoutineScreen
import app.rep.gym.feature.routines.RoutineState
import app.rep.gym.feature.routines.SampleRoutine
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoutineTest {
    @get:Rule val rule = createComposeRule()

    @Test fun moveWithAccessibleMenu() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val rows = SampleRoutine(context).items
        var moved: Pair<Int, Int>? = null
        rule.setContent { RepTheme { RoutineScreen(RoutineState(rows), { a,b -> moved = a to b }, {}) } }
        val moveLabel = context.getString(R.string.move_exercise, rows.first().name)
        rule.onNodeWithContentDescription(moveLabel).performClick()
        rule.onNodeWithText(context.getString(R.string.move_down)).performClick()
        rule.runOnIdle { assertEquals(0 to 1, moved) }
    }
}
