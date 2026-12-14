package app.rep.gym

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import app.rep.gym.core.data.RepDatabase
import app.rep.gym.core.data.RoutineItem
import app.rep.gym.feature.routines.ExerciseDraft
import app.rep.gym.feature.routines.RoutineState
import app.rep.gym.feature.routines.RoutineViewModel
import app.rep.gym.feature.routines.SampleRoutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Runs the editor against Room. The in-memory tests recreate the ViewModel over the same open
 * database; [reopenedDiskDatabaseKeepsOrderAndEdit] closes and reopens a database file on disk.
 */
class RoutinePersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val sample = SampleRoutine(context)
    private lateinit var db: RepDatabase

    @Before fun openDatabase() {
        db = Room.inMemoryDatabaseBuilder(context, RepDatabase::class.java).build()
    }

    @After fun closeDatabase() = db.close()

    private suspend fun RoutineViewModel.awaitState(predicate: (RoutineState) -> Boolean): RoutineState =
        withTimeout(5_000) { state.first(predicate) }

    private suspend fun restart(): List<RoutineItem> =
        RoutineViewModel(db.routines(), sample).awaitState { it.items.isNotEmpty() }.items

    private suspend fun RoutineViewModel.editSquatToSmith02() {
        withContext(Dispatchers.Main) {
            edit(1)
            changeDraft(ExerciseDraft("Smith 02", "4", "6", customMachine = true))
            saveEdit()
        }
        awaitState { it.savedExercise != null }
    }

    @Test fun inMemoryFirstEditStoresWholeRoutineAndOnlyChangesSquat() = runBlocking {
        val model = RoutineViewModel(db.routines(), sample)
        model.awaitState { it.items.isNotEmpty() }
        assertEquals(emptyList<RoutineItem>(), db.routines().load(sample.title))

        model.editSquatToSmith02()

        val expected = listOf(sample.items[0].copy(machine = "Smith 02", sets = 4, reps = 6)) + sample.items.drop(1)
        assertEquals(expected, db.routines().load(sample.title))
        assertEquals(expected, restart())
    }

    @Test fun inMemorySquatMovedToEndKeepsPositionAndEditAfterRecreation() = runBlocking {
        val model = RoutineViewModel(db.routines(), sample)
        model.awaitState { it.items.isNotEmpty() }
        withContext(Dispatchers.Main) {
            model.move(0, 2)
            model.save()
        }

        model.editSquatToSmith02()

        val rows = restart()
        assertEquals(listOf(2L, 3L, 1L), rows.map { it.id })
        assertEquals(sample.items[0].copy(machine = "Smith 02", sets = 4, reps = 6, position = 2), rows.last())
    }

    @Test fun reopenedDiskDatabaseKeepsOrderAndEdit() = runBlocking {
        val file = "rep-persistence-test.db"
        context.deleteDatabase(file)
        try {
            val first = Room.databaseBuilder(context, RepDatabase::class.java, file).build()
            val model = RoutineViewModel(first.routines(), sample)
            model.awaitState { it.items.isNotEmpty() }
            withContext(Dispatchers.Main) {
                model.move(0, 2)
                model.save()
            }
            model.editSquatToSmith02()
            first.close()

            val reopened = Room.databaseBuilder(context, RepDatabase::class.java, file).build()
            try {
                val rows = RoutineViewModel(reopened.routines(), sample).awaitState { it.items.isNotEmpty() }.items
                assertEquals(listOf(2L, 3L, 1L), rows.map { it.id })
                assertEquals(sample.items[0].copy(machine = "Smith 02", sets = 4, reps = 6, position = 2), rows.last())
                assertEquals(sample.items.drop(1).map { it.machine }, rows.take(2).map { it.machine })
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(file)
        }
    }
}
