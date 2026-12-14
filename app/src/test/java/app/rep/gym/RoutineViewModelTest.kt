package app.rep.gym

import android.database.sqlite.SQLiteFullException
import app.rep.gym.core.data.RoutineItem
import app.rep.gym.feature.routines.ExerciseDraft
import app.rep.gym.feature.routines.RoutineViewModel
import app.rep.gym.feature.routines.SampleRoutine
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val sample = SampleRoutine(
        "Legs",
        listOf(
            RoutineItem(1, "Legs", "Squat", "Smith", 3, 8, 0),
            RoutineItem(2, "Legs", "Romanian deadlift", "Barbell", 3, 10, 1),
            RoutineItem(3, "Legs", "Leg press", "Incline press", 3, 12, 2)
        )
    )

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.open(dao: FakeRoutineDao, routine: SampleRoutine = sample): RoutineViewModel =
        RoutineViewModel(dao, routine).also { advanceUntilIdle() }

    private fun RoutineViewModel.editSquat(machine: String, sets: String, reps: String, id: Long = 1) {
        edit(id)
        changeDraft(ExerciseDraft(machine, sets, reps, customMachine = true))
    }

    @Test fun firstEditPersistsWholeRoutineAndSurvivesRestart() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()

        val expected = listOf(sample.items[0].copy(machine = "Smith 02", sets = 4, reps = 6)) + sample.items.drop(1)
        assertEquals(expected, model.state.value.items)
        assertNull(model.state.value.editor)
        assertEquals("Squat", model.state.value.savedExercise)
        assertEquals(expected, open(dao).state.value.items)
    }

    @Test fun editAfterMovingKeepsNewPositionAfterRestart() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        model.move(0, 2)
        model.save()
        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()

        val restarted = open(dao).state.value.items
        assertEquals(listOf(2L, 3L, 1L), restarted.map { it.id })
        assertEquals(RoutineItem(1, "Legs", "Squat", "Smith 02", 4, 6, 2), restarted.last())
    }

    @Test fun orderSavedAfterEditKeepsEditedValues() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()
        model.move(0, 2)
        model.save()
        advanceUntilIdle()

        assertEquals(RoutineItem(1, "Legs", "Squat", "Smith 02", 4, 6, 2), open(dao).state.value.items.last())
    }

    @Test fun editsOnlyChosenRowWhenNamesRepeat() = runTest(dispatcher) {
        val twins = SampleRoutine(
            "Legs",
            listOf(
                RoutineItem(10, "Legs", "Squat", "Smith", 3, 8, 0),
                RoutineItem(20, "Legs", "Squat", "Smith", 3, 8, 1)
            )
        )
        val dao = FakeRoutineDao()
        val model = open(dao, twins)
        model.editSquat("Smith 02", "4", "6", id = 20)
        model.saveEdit()
        advanceUntilIdle()

        val rows = open(dao, twins).state.value.items
        assertEquals(twins.items[0], rows[0])
        assertEquals(RoutineItem(20, "Legs", "Squat", "Smith 02", 4, 6, 1), rows[1])
    }

    @Test fun cancelDiscardsDraftWithoutWriting() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        model.editSquat("Smith 02", "4", "6")
        model.cancelEdit()
        advanceUntilIdle()

        assertNull(model.state.value.editor)
        assertEquals(sample.items, model.state.value.items)
        assertEquals(0, dao.commits)
    }

    @Test fun invalidDraftIsNotWritten() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        listOf(ExerciseDraft(" ", "3", "8", true), ExerciseDraft("Smith", "0", "8"), ExerciseDraft("Smith", "3", "1000"))
            .forEach { draft ->
                model.edit(1)
                model.changeDraft(draft)
                model.saveEdit()
                advanceUntilIdle()
                assertEquals(draft, model.state.value.editor?.draft)
                assertFalse(model.state.value.editor!!.saving)
                model.cancelEdit()
            }
        assertEquals(0, dao.commits)
        assertEquals(sample.items, model.state.value.items)
    }

    /**
     * Fails the first write with [failure] while the write is held open, then checks that the
     * saving flag clears, the draft and the queue stay as they were, and a retry commits once.
     */
    private fun TestScope.assertRecoversFromSaveFailure(failure: Exception) {
        val gate = CompletableDeferred<Unit>()
        val dao = FakeRoutineDao()
        val model = open(dao)
        dao.gate = gate
        dao.saveFailures.add(failure)
        val draft = ExerciseDraft("Smith 02", "4", "6", customMachine = true, machineTouched = true)
        model.edit(1)
        model.changeDraft(draft)
        model.saveEdit()
        advanceUntilIdle()
        assertTrue(model.state.value.editor!!.saving)
        assertEquals("Queue changes only after a confirmed write", sample.items, model.state.value.items)

        gate.complete(Unit)
        advanceUntilIdle()
        val failed = model.state.value.editor
        assertNotNull(failed)
        assertFalse("The saving flag must clear after a failed write", failed!!.saving)
        assertTrue(failed.saveFailed)
        assertEquals(draft, failed.draft)
        assertEquals(sample.items, model.state.value.items)
        assertEquals(0, dao.commits)

        model.saveEdit()
        advanceUntilIdle()
        assertNull(model.state.value.editor)
        assertEquals(1, dao.commits)
        assertEquals(RoutineItem(1, "Legs", "Squat", "Smith 02", 4, 6, 0), open(dao).state.value.items.first())
    }

    @Test fun sqliteFailureKeepsDraftAndRetrySavesOnce() = runTest(dispatcher) {
        assertRecoversFromSaveFailure(SQLiteFullException("Simulated full disk"))
    }

    @Test fun ioFailureKeepsDraftAndRetrySavesOnce() = runTest(dispatcher) {
        assertRecoversFromSaveFailure(IOException("Simulated I/O failure"))
    }

    @Test fun failedOrderWriteDoesNotStopLaterWrites() = runTest(dispatcher) {
        val dao = FakeRoutineDao().apply { saveFailures.add(IOException("Simulated I/O failure")) }
        val model = open(dao)
        model.move(0, 2)
        model.save()
        advanceUntilIdle()
        assertTrue(model.state.value.error)
        assertEquals(0, dao.commits)

        model.move(0, 1)
        model.save()
        advanceUntilIdle()
        assertFalse(model.state.value.error)
        assertEquals(listOf(3L, 2L, 1L), open(dao).state.value.items.map { it.id })

        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()
        assertEquals(2, dao.commits)
        assertEquals("Smith 02", open(dao).state.value.items.last().machine)
    }

    @Test fun failedLoadShowsErrorInsteadOfCrashing() = runTest(dispatcher) {
        val dao = FakeRoutineDao().apply { loadFailure = IOException("Simulated I/O failure") }
        val state = open(dao).state.value
        assertTrue(state.error)
        assertEquals(emptyList<RoutineItem>(), state.items)
    }

    @Test fun programmingErrorsAreNotSwallowed() {
        val thrown = assertThrows(IllegalStateException::class.java) {
            runTest(dispatcher) {
                val dao = FakeRoutineDao().apply { saveFailures.add(IllegalStateException("Simulated bug")) }
                val model = open(dao)
                model.editSquat("Smith 02", "4", "6")
                model.saveEdit()
                advanceUntilIdle()
            }
        }
        assertEquals("Simulated bug", thrown.message)
    }

    @Test fun slowOrderWriteFollowedByEditKeepsBothChanges() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        val gate = CompletableDeferred<Unit>()
        dao.gate = gate
        model.move(0, 1)
        model.save()
        advanceUntilIdle()
        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()
        assertTrue("Edit waits for the pending order write", model.state.value.editor!!.saving)

        gate.complete(Unit)
        advanceUntilIdle()
        val saved = dao.load("Legs")
        assertEquals(listOf(2L, 1L, 3L), saved.map { it.id })
        assertEquals(RoutineItem(1, "Legs", "Squat", "Smith 02", 4, 6, 1), saved[1])
        assertEquals(2, dao.commits)
    }

    @Test fun repeatedSaveDuringSlowWriteCommitsOnce() = runTest(dispatcher) {
        val dao = FakeRoutineDao()
        val model = open(dao)
        val gate = CompletableDeferred<Unit>()
        dao.gate = gate
        model.editSquat("Smith 02", "4", "6")
        model.saveEdit()
        advanceUntilIdle()
        assertTrue(model.state.value.editor!!.saving)

        model.saveEdit()
        model.changeDraft(ExerciseDraft("Other", "1", "1"))
        model.cancelEdit()
        advanceUntilIdle()
        assertTrue("Editor stays open while saving", model.state.value.editor!!.saving)

        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, dao.commits)
        assertNull(model.state.value.editor)
        assertEquals(RoutineItem(1, "Legs", "Squat", "Smith 02", 4, 6, 0), open(dao).state.value.items.first())
    }

    @Test fun editorStartsFromConfirmedValues() = runTest(dispatcher) {
        val model = open(FakeRoutineDao())
        model.edit(2)
        val editor = model.state.value.editor!!
        assertEquals(2L, editor.id)
        assertEquals("Romanian deadlift", editor.name)
        assertEquals(ExerciseDraft("Barbell", "3", "10"), editor.draft)
    }
}
