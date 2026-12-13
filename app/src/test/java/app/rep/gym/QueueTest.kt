package app.rep.gym

import app.rep.gym.feature.routines.move
import app.rep.gym.feature.routines.sampleRoutine
import org.junit.Assert.*
import org.junit.Test

class QueueTest {
    @Test fun movingDownKeepsMachineAndReps() {
        val moved = sampleRoutine.move(0, 2)
        assertEquals(listOf(2L, 3L, 1L), moved.map { it.id })
        assertEquals(sampleRoutine.first().copy(position = 2), moved.last())
        assertEquals(listOf(0, 1, 2), moved.map { it.position })
    }

    @Test fun roundTripPreservesAllFields() {
        assertEquals(sampleRoutine, sampleRoutine.move(2, 0).move(0, 2))
    }

    @Test fun invalidMovesAreIgnored() {
        assertSame(sampleRoutine, sampleRoutine.move(-1, 1))
        assertSame(sampleRoutine, sampleRoutine.move(2, 3))
        assertSame(sampleRoutine, sampleRoutine.move(0, 0))
    }
}
