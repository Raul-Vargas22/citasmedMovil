package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsModeloAdmin
import com.example.citasmed.Modelo.dataDoctor
import com.example.citasmed.Modelo.dataEspecialidadHorariosAdmin

class clsPresentadorAdmin {
    private val modeloAdmin = clsModeloAdmin()

    suspend fun buscarMedicos(texto: String): List<dataDoctor> =
        modeloAdmin.buscarMedicos(texto)

    suspend fun guardarMedico(
        medico: dataDoctor?,
        nombre: String,
        apellidos: String = "",
        especialidad: String,
        consultorio: String
    ): String? {
        val nombreLimpio = nombre.trim()
        val apellidosLimpios = apellidos.trim()
        val especialidadLimpia = especialidad.trim()
        val consultorioLimpio = consultorio.trim()

        if (nombreLimpio.length < 2) return "Escribe un nombre válido"
        if (medico == null && apellidosLimpios.length < 2) return "Escribe los apellidos"
        if (especialidadLimpia.length < 3) return "Escribe una especialidad válida"
        if (consultorioLimpio.length < 3) return "Escribe un consultorio válido"

        return try {
            modeloAdmin.guardarMedico(
                medico,
                mapOf(
                    "nombre" to nombreLimpio,
                    "apellidos" to apellidosLimpios,
                    "especialidad" to especialidadLimpia,
                    "consultorio" to consultorioLimpio
                )
            )
            null
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            e.message ?: "No se pudo guardar"
        }
    }
    private val especialidadesHorarios = mutableListOf(
        dataEspecialidadHorariosAdmin(1, "Cardiología", "Lun - Vie · 08:00 - 14:00"),
        dataEspecialidadHorariosAdmin(2, "Pediatría", "Mar - Jue · 10:00 - 16:00")
    )

    fun guardarEspecHorarios(id: Int?, nombre: String, descripcion: String): String {
        val nombreLimpio = nombre.trim()
        val descripcionLimpia = descripcion.trim()

        if (nombreLimpio.length < 3) {
            return "Escriba un nombre valido"
        }
        if (descripcionLimpia.length < 3) {
            return "Escriba una descripcion valida"
        }
        if (id == null) {
            agregarEspecialidad(nombreLimpio, descripcionLimpia)
        } else {
            actualizarEspecialidad(id, nombreLimpio, descripcionLimpia)
        }
        return "Guardado correctamente"
    }

    fun obtenerEspecialidades(): List<dataEspecialidadHorariosAdmin> {
        return especialidadesHorarios.toList()
    }

    fun agregarEspecialidad(nombre: String, descripcion: String) {
        val nuevoId = (especialidadesHorarios.maxOfOrNull { it.id } ?: 0) + 1
        especialidadesHorarios.add(dataEspecialidadHorariosAdmin(nuevoId, nombre, descripcion))
    }

    fun actualizarEspecialidad(id: Int, nombre: String, descripcion: String) {
        val index = especialidadesHorarios.indexOfFirst { it.id == id }
        if (index != -1) {
            especialidadesHorarios[index] = dataEspecialidadHorariosAdmin(id, nombre, descripcion)
        }
    }
}