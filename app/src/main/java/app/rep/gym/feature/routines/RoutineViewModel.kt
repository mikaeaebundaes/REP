package app.rep.gym.feature.routines

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rep.gym.core.data.RoutineDao
import app.rep.gym.core.data.RoutineItem
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * @property items confirmed rows, in queue order.
 * @property editor open exercise editor, or null when it is closed.
 * @property savedExercise name of the exercise whose changes were just saved.
 */
data class RoutineState(
    val items: List<RoutineItem> = emptyList(),
    val error: Boolean = false,
    val editor: ExerciseEditorState? = null,
    val savedExercise: String? = null
)

/** Editor of the row with [id]. [draft] stays apart from the confirmed row until it is saved. */
data class ExerciseEditorState(
    val id: Long,
    val name: String,
    val draft: ExerciseDraft,
    val saving: Boolean = false,
    val saveFailed: Boolean = false
)

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val dao: RoutineDao,
    sample: SampleRoutine
) : ViewModel() {
    private val mutable = MutableStateFlow(RoutineState())
    val state = mutable.asStateFlow()
    private val orderWrites = Channel<Unit>(Channel.CONFLATED)

    /**
     * Serializes Room writes. Each write reads the latest rows while holding the lock, so a
     * pending write never stores an older order over a newer one.
     */
    private val writeLock = Mutex()

    init {
        viewModelScope.launch {
            val stored = storageCall { dao.load(sample.title) }
            mutable.value = if (stored == null) RoutineState(error = true) else RoutineState(stored.ifEmpty { sample.items })
            for (request in orderWrites) {
                writeLock.withLock {
                    val saved = storageCall { dao.save(mutable.value.items) } != null
                    mutable.update { it.copy(error = !saved) }
                }
            }
        }
    }

    fun move(from: Int, to: Int) {
        mutable.update { it.copy(items = it.items.move(from, to), savedExercise = null) }
    }

    /** Persists the current order. Requests made while a write is running are merged. */
    fun save() {
        orderWrites.trySend(Unit)
    }

    fun edit(id: Long) {
        mutable.update { current ->
            val item = current.items.find { it.id == id }
            if (current.editor != null || item == null) return@update current
            val draft = ExerciseDraft(item.machine, item.sets.toString(), item.reps.toString())
            current.copy(editor = ExerciseEditorState(item.id, item.name, draft), savedExercise = null)
        }
    }

    fun changeDraft(draft: ExerciseDraft) {
        mutable.update { current ->
            val editor = current.editor
            if (editor == null || editor.saving) current else current.copy(editor = editor.copy(draft = draft))
        }
    }

    /** Discards the draft. Ignored while a save is running so its result is not lost. */
    fun cancelEdit() {
        mutable.update { current -> if (current.editor?.saving == true) current else current.copy(editor = null) }
    }

    /**
     * Writes the draft. The whole routine is upserted in one transaction so the in-memory sample
     * is persisted complete on the first edit. On failure the editor stays open with its draft.
     */
    fun saveEdit() {
        val editor = mutable.value.editor ?: return
        if (editor.saving) return
        val values = editor.draft.toValues() ?: return
        mutable.update { it.copy(editor = editor.copy(saving = true, saveFailed = false)) }
        viewModelScope.launch {
            writeLock.withLock {
                val saved = storageCall { dao.save(mutable.value.items.withExercise(editor.id, values)) } != null
                mutable.update { current ->
                    if (saved) {
                        current.copy(
                            items = current.items.withExercise(editor.id, values),
                            error = false,
                            editor = null,
                            savedExercise = editor.name
                        )
                    } else {
                        current.copy(editor = current.editor?.copy(saving = false, saveFailed = true))
                    }
                }
            }
        }
    }

    /**
     * Runs one DAO call and returns its result, or null after a storage failure that a retry can
     * fix: SQLite errors such as a full disk or a locked database, and I/O errors. Cancellation and
     * programming errors propagate.
     */
    private suspend fun <T : Any> storageCall(call: suspend () -> T): T? =
        try {
            call()
        } catch (_: SQLException) {
            null
        } catch (_: IOException) {
            null
        }
}
