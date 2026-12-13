package app.rep.gym.feature.routines

import app.rep.gym.core.data.RoutineItem

fun List<RoutineItem>.move(from: Int, to: Int): List<RoutineItem> {
    if (from !in indices || to !in indices || from == to) return this
    val items = toMutableList()
    items.add(to, items.removeAt(from))
    return items.mapIndexed { index, item -> item.copy(position = index) }
}

internal val sampleRoutine = listOf(
    RoutineItem(1, "Pierna", "Sentadilla", "Smith", 3, 8, 0),
    RoutineItem(2, "Pierna", "Peso muerto rumano", "Barra libre", 3, 10, 1),
    RoutineItem(3, "Pierna", "Prensa de pierna", "Prensa 45°", 3, 12, 2)
)
