package app.rep.gym.feature.routines

/**
 * Unsaved values of the exercise editor. Numbers stay as typed text so the editor can show
 * why an entry is invalid instead of discarding it.
 *
 * @property customMachine true when the user chose the "other machine" option and types [machine].
 * @property machineTouched true once the user typed in the custom machine field or left it.
 * The editor shows the blank-name error only after that, but saving stays disabled either way.
 */
data class ExerciseDraft(
    val machine: String,
    val sets: String,
    val reps: String,
    val customMachine: Boolean = false,
    val machineTouched: Boolean = false
) {
    val machineInvalid: Boolean get() = machine.isBlank()
    val setsInvalid: Boolean get() = sets.toIntOrNull()?.let { it in SETS_RANGE } != true
    val repsInvalid: Boolean get() = reps.toIntOrNull()?.let { it in REPS_RANGE } != true
    val isValid: Boolean get() = !machineInvalid && !setsInvalid && !repsInvalid

    /** Returns the values to persist, or null when any field is invalid. */
    fun toValues(): ExerciseValues? =
        if (isValid) ExerciseValues(machine.trim(), sets.toInt(), reps.toInt()) else null

    companion object {
        val SETS_RANGE = 1..12
        val REPS_RANGE = 1..999
    }
}

/** Validated exercise values ready to be written. */
data class ExerciseValues(val machine: String, val sets: Int, val reps: Int)

/**
 * Machine choices for the editor: the routine's machines first, then [defaults], without
 * blanks or duplicates.
 */
fun machineOptions(routineMachines: List<String>, defaults: List<String>): List<String> =
    (routineMachines + defaults).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
