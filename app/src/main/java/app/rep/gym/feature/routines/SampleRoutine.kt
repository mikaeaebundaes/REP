package app.rep.gym.feature.routines

import android.content.Context
import app.rep.gym.R
import app.rep.gym.core.data.RoutineItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SampleRoutine @Inject constructor(@ApplicationContext context: Context) {
    val title = context.getString(R.string.leg_routine)
    val items = with(context) {
        listOf(
            RoutineItem(1, title, getString(R.string.squat), getString(R.string.smith_machine), 3, 8, 0),
            RoutineItem(2, title, getString(R.string.romanian_deadlift), getString(R.string.free_barbell), 3, 10, 1),
            RoutineItem(3, title, getString(R.string.leg_press), getString(R.string.incline_leg_press), 3, 12, 2)
        )
    }
}
