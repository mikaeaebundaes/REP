package app.rep.gym

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rep.gym.core.design.RepTheme
import app.rep.gym.feature.routines.RoutineScreen
import app.rep.gym.feature.routines.RoutineViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val model by viewModels<RoutineViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepTheme {
                val state by model.state.collectAsStateWithLifecycle()
                RoutineScreen(state, model::move, model::save)
            }
        }
    }
}
