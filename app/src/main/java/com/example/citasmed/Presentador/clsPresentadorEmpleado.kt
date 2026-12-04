package com.example.citasmed.Presentador

import android.util.Patterns
import com.example.citasmed.Modelo.clsModeloEmpleado
import com.example.citasmed.Modelo.dataPacienteEmpleado
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CancellationException

class clsPresentadorEmpleado {
    private val modelo = clsModeloEmpleado()

    suspend fun buscarPacientes(texto: String): List<dataPacienteEmpleado> =
        modelo.buscarPacientes(texto)

    suspend fun guardarPaciente(
        paciente: dataPacienteEmpleado?, nombre: String,
        apellidoPaterno: String, apellidoMaterno: String,
        correo: String, telefono: String, fechaNacimiento: String,
        contrasena: String = ""
    ): String? {
        val nombreLimpio = nombre.trim()
        val paterno = apellidoPaterno.trim()
        val materno = apellidoMaterno.trim()
        if (nombreLimpio.length < 2) return "Escribe el nombre"
        val apellidos = if (paciente != null && paterno.isBlank() && materno.isBlank()) {
            paciente.apellidos.trim()
        } else {
            if (paterno.length < 2) return "Escribe el apellido paterno"
            if (materno.isBlank() && paciente != null && !paciente.apellidos.trim().contains(" ")) {
                paterno
            } else {
                if (materno.length < 2) return "Escribe el apellido materno"
                "$paterno $materno"
            }
        }
        if (apellidos.length < 2) return "Escribe los apellidos"
        if (paciente == null && (contrasena.length < 8 || contrasena.length > 72)) {
            return "La contraseña debe tener entre 8 y 72 caracteres"
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) return "Revisa el correo electrónico"
        if (telefono.length != 10 || !telefono.all { it.isDigit() }) return "El teléfono debe tener 10 dígitos"
        if (fechaNacimiento.isNotBlank()) {
            val fecha = try { LocalDate.parse(fechaNacimiento.trim()) }
                        catch (_: Exception) { return "Escribe una fecha válida (AAAA-MM-DD)" }
            if (fecha.isAfter(LocalDate.now(ZoneId.of("America/Mexico_City")))) return "La fecha de nacimiento no puede ser futura"
        }
        return try {
            modelo.guardarPaciente(paciente, mapOf(
                "nombre" to nombreLimpio,
                "apellidos" to apellidos,
                "correo" to correo.trim(),
                "telefono" to telefono.trim(),
                "curp" to paciente?.curp.orEmpty(),
                "fecha_nacimiento" to fechaNacimiento.trim(),
                "contrasena" to (if (paciente == null) contrasena else "")
            ))
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            com.example.citasmed.Modelo.RespuestaEmpleado.mensaje(e)
        }
    }
}
