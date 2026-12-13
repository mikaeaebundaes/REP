package app.rep.gym

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.rep.gym.core.data.RoutineItem
import app.rep.gym.core.design.RepTheme
import app.rep.gym.feature.routines.RoutineScreen
import app.rep.gym.feature.routines.RoutineState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoutineTest {
    @get:Rule val rule = createComposeRule()

    @Test fun moveWithAccessibleMenu() {
        val rows = listOf(
            RoutineItem(1,"A","Sentadilla","Smith",3,8,0),
            RoutineItem(2,"A","Prensa","Prensa",3,12,1)
        )
        var moved: Pair<Int, Int>? = null
        rule.setContent { RepTheme { RoutineScreen(RoutineState(rows), { a,b -> moved = a to b }, {}) } }
        rule.onNodeWithContentDescription("Mover Sentadilla").performClick()
        rule.onNodeWithText("Bajar").performClick()
        rule.runOnIdle { assertEquals(0 to 1, moved) }
    }
}
