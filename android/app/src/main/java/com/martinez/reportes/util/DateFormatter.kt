package com.martinez.reportes.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatea las fechas ISO-8601 que devuelve el backend a texto legible en español. */
object DateFormatter {

    private val formatter = DateTimeFormatter
        .ofPattern("d 'de' MMMM yyyy, HH:mm", Locale("es"))

    fun format(isoDate: String): String = try {
        Instant.parse(isoDate)
            .atZone(ZoneId.systemDefault())
            .format(formatter)
    } catch (_: Exception) {
        isoDate
    }
}
