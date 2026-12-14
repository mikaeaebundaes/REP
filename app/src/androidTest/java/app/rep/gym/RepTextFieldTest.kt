package app.rep.gym

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import app.rep.gym.core.design.RepTextField
import app.rep.gym.core.design.RepTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RepTextFieldTest {
    @get:Rule val rule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * With the keyboard open, the visible part of a sheet can end just below the focused field.
     * An error that appears there must scroll into view instead of staying hidden.
     */
    @Test fun errorBelowFocusedFieldScrollsIntoView() {
        val label = context.getString(R.string.reps_label)
        val message = context.getString(R.string.reps_out_of_range)
        rule.setContent {
            RepTheme {
                var value by remember { mutableStateOf("10") }
                Column(Modifier.height(200.dp).testTag(VIEWPORT).verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(110.dp))
                    RepTextField(
                        value = value,
                        onValueChange = { value = it },
                        label = label,
                        error = if (value == "0") message else null
                    )
                    Spacer(Modifier.height(400.dp))
                }
            }
        }
        rule.onNodeWithText("10").performSemanticsAction(SemanticsActions.RequestFocus)
        rule.onNodeWithText("10").performTextReplacement("0")
        rule.waitForIdle()

        // boundsInRoot is clipped by the viewport, so measure the error's full, unclipped box.
        val viewport = rule.onNodeWithTag(VIEWPORT).fetchSemanticsNode().boundsInRoot
        val error = rule.onNodeWithText(message, useUnmergedTree = true).fetchSemanticsNode()
        val top = error.positionInRoot.y
        val bottom = top + error.size.height
        assertTrue("error ends at $bottom, viewport at ${viewport.bottom}", bottom <= viewport.bottom)
        assertTrue("error starts at $top, viewport at ${viewport.top}", top >= viewport.top)
    }

    private companion object {
        const val VIEWPORT = "viewport"
    }
}
