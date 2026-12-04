package com.example.citasmed.Modelo

import java.time.LocalDateTime
import java.time.ZoneId

object FechasCitas {
    private val zona = ZoneId.of("America/Mexico_City")

    fun esFutura(fecha: String, hora: String): Boolean = try {
        val fechaHora = LocalDateTime.parse("${fecha}T${hora.take(5)}:00")
        fechaHora.isAfter(LocalDateTime.now(zona))
    } catch (_: Exception) {
        false
    }
}
