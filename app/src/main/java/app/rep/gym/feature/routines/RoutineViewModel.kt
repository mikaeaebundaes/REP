package app.rep.gym.feature.routines

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rep.gym.core.data.RoutineDao
import app.rep.gym.core.data.RoutineItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RoutineState(
    val items: List<RoutineItem> = emptyList(),
    val error: Boolean = false
)

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val dao: RoutineDao,
    sample: SampleRoutine
) : ViewModel() {
    private val mutable = MutableStateFlow(RoutineState())
    val state = mutable.asStateFlow()
    private val writes = Channel<List<RoutineItem>>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            try {
                mutable.value = RoutineState(dao.load(sample.title).ifEmpty { sample.items })
            } catch (_: SQLiteException) {
                mutable.value = RoutineState(error = true)
            }
            for (snapshot in writes) {
                try {
                    dao.save(snapshot)
                    mutable.value = mutable.value.copy(error = false)
                } catch (_: SQLiteException) {
                    mutable.value = mutable.value.copy(error = true)
                }
            }
        }
    }

    fun move(from: Int, to: Int) {
        val current = mutable.value
        mutable.value = current.copy(items = current.items.move(from, to))
    }

    fun save() {
        writes.trySend(mutable.value.items)
    }
}
