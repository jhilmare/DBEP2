package com.perutravel.app.feature.planner.domain

data class ItineraryItem(
    val id: String,
    val tripId: String,
    val dayNumber: Int,
    val timeLabel: String,
    val title: String,
    val destinationId: String? = null,
    val notes: String = ""
)

data class Trip(
    val id: String,
    val title: String,
    val startDateIso: String,
    val endDateIso: String,
    val daysCount: Int,
    val notes: String,
    val items: List<ItineraryItem> = emptyList()
)

object TripValidator {
    private val isoDateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")

    fun validateTripInput(title: String, startDateIso: String, daysCount: Int): String? {
        if (title.trim().isEmpty()) return "Ingresa un nombre para el viaje."
        if (!isoDateRegex.matches(startDateIso.trim())) return "Usa el formato de fecha AAAA-MM-DD."
        if (daysCount !in 1..30) return "La duración debe estar entre 1 y 30 días."
        return null
    }

    fun validateActivityInput(title: String, dayNumber: Int, maxDays: Int): String? {
        if (title.trim().isEmpty()) return "Ingresa un nombre para la actividad."
        if (dayNumber !in 1..maxDays) return "Selecciona un día válido entre 1 y $maxDays."
        return null
    }

    /**
     * Calcula una fecha final aproximada AAAA-MM-DD sin depender de java.time (minSdk 24).
     */
    fun computeEndDateIso(startDateIso: String, daysCount: Int): String {
        val parts = startDateIso.trim().split("-")
        if (parts.size != 3 || daysCount <= 1) return startDateIso.trim()
        val year = parts[0].toIntOrNull() ?: return startDateIso.trim()
        val month = parts[1].toIntOrNull() ?: return startDateIso.trim()
        val day = parts[2].toIntOrNull() ?: return startDateIso.trim()
        if (month !in 1..12 || day !in 1..31) return startDateIso.trim()

        val calendar = java.util.Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day)
            add(java.util.Calendar.DAY_OF_MONTH, daysCount - 1)
        }
        val y = calendar.get(java.util.Calendar.YEAR)
        val m = calendar.get(java.util.Calendar.MONTH) + 1
        val d = calendar.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }
}
