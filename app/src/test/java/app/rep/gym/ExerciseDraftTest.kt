package app.rep.gym

import app.rep.gym.core.data.RoutineItem
import app.rep.gym.feature.routines.ExerciseDraft
import app.rep.gym.feature.routines.ExerciseValues
import app.rep.gym.feature.routines.machineOptions
import app.rep.gym.feature.routines.withExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseDraftTest {
    @Test fun acceptsLimits() {
        assertEquals(ExerciseValues("Smith", 1, 1), ExerciseDraft("Smith", "1", "1").toValues())
        assertEquals(ExerciseValues("Smith", 12, 999), ExerciseDraft("Smith", "12", "999").toValues())
    }

    @Test fun rejectsSetsOutsideRangeOrNotWhole() {
        listOf("0", "13", "", " ", "1.5", "-1", "abc", "99999999999").forEach { sets ->
            val draft = ExerciseDraft("Smith", sets, "8")
            assertTrue("sets=$sets", draft.setsInvalid)
            assertFalse(draft.repsInvalid)
            assertNull(draft.toValues())
        }
    }

    @Test fun rejectsRepsOutsideRangeOrNotWhole() {
        listOf("0", "1000", "", "8,5").forEach { reps ->
            val draft = ExerciseDraft("Smith", "3", reps)
            assertTrue("reps=$reps", draft.repsInvalid)
            assertFalse(draft.setsInvalid)
            assertNull(draft.toValues())
        }
    }

    @Test fun rejectsBlankMachine() {
        listOf("", "   ").forEach { machine ->
            val draft = ExerciseDraft(machine, "3", "8", customMachine = true)
            assertTrue(draft.machineInvalid)
            assertNull(draft.toValues())
        }
    }

    @Test fun keepsCustomMachineNameWithoutOuterSpaces() {
        assertEquals("Smith 02", ExerciseDraft("  Smith 02 ", "4", "6", customMachine = true).toValues()?.machine)
    }

    @Test fun machineOptionsKeepOrderWithoutDuplicatesOrBlanks() {
        val options = machineOptions(
            listOf("Smith", "Barbell", "Smith", " ", "Smith 02"),
            listOf("Dumbbells", "Low cable", "Bodyweight", "Smith")
        )
        assertEquals(listOf("Smith", "Barbell", "Smith 02", "Dumbbells", "Low cable", "Bodyweight"), options)
    }

    @Test fun editChangesOnlyTheRowWithTheGivenId() {
        val rows = listOf(
            RoutineItem(7, "Legs", "Squat", "Smith", 3, 8, 0),
            RoutineItem(9, "Legs", "Squat", "Smith", 3, 8, 1)
        )
        val edited = rows.withExercise(9, ExerciseValues("Smith 02", 4, 6))
        assertEquals(rows[0], edited[0])
        assertEquals(RoutineItem(9, "Legs", "Squat", "Smith 02", 4, 6, 1), edited[1])
    }
}
