package app.rep.gym

import app.rep.gym.core.data.RoutineDao
import app.rep.gym.core.data.RoutineItem
import kotlinx.coroutines.CompletableDeferred

/** In-memory [RoutineDao] that behaves like the Room upsert and can delay or fail calls. */
class FakeRoutineDao(initial: List<RoutineItem> = emptyList()) : RoutineDao {
    private val rows = linkedMapOf<Long, RoutineItem>().apply { initial.forEach { put(it.id, it) } }

    /** Number of writes that were committed. */
    var commits = 0
        private set

    /** Exceptions thrown by the next writes, one per write, before writes succeed again. */
    val saveFailures = ArrayDeque<Exception>()

    /** Exception thrown by every load while set. */
    var loadFailure: Exception? = null

    /** When set, every write waits for it before committing. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun load(routine: String): List<RoutineItem> {
        loadFailure?.let { throw it }
        return rows.values.filter { it.routine == routine }.sortedWith(compareBy({ it.position }, { it.id }))
    }

    override suspend fun save(items: List<RoutineItem>) {
        gate?.await()
        saveFailures.removeFirstOrNull()?.let { throw it }
        items.forEach { rows[it.id] = it }
        commits++
    }
}
