package app.rep.gym.feature.routines

import app.rep.gym.core.data.RoutineItem

fun List<RoutineItem>.move(from: Int, to: Int): List<RoutineItem> {
    if (from !in indices || to !in indices || from == to) return this
    val items = toMutableList()
    items.add(to, items.removeAt(from))
    return items.mapIndexed { index, item -> item.copy(position = index) }
}
