package com.example.citasmed.Modelo

import com.example.citasmed.Red.Retrofit

class clsModeloEmpleado {

    suspend fun buscarPacientes(texto: String): List<dataPacienteEmpleado> {
        val respuesta = Retrofit.apiService.buscarPaciente(mapOf("buscar" to texto.trim()))
        return RespuestaEmpleado.lista(respuesta, "consultar pacientes").mapNotNull { datos ->
            val id = RespuestaEmpleado.campo(datos, "id_paciente").toIntOrNull()
                ?: return@mapNotNull null
            dataPacienteEmpleado(
                id = id,
                nombre = RespuestaEmpleado.campo(datos, "nombre"),
                telefono = RespuestaEmpleado.campo(datos, "telefono"),
                apellidos = RespuestaEmpleado.campo(datos, "apellidos"),
                correo = RespuestaEmpleado.campo(datos, "correo"),
                curp = RespuestaEmpleado.campo(datos, "curp"),
                fechaNacimiento = RespuestaEmpleado.campo(datos, "fecha_nacimiento")
            )
        }
    }

    suspend fun guardarPaciente(paciente: dataPacienteEmpleado?, datos: Map<String, String>) {
        val respuesta = if (paciente == null) {
            Retrofit.apiService.registrarPaciente(datos)
        } else {
            Retrofit.apiService.actualizarPaciente(datos + ("id_paciente" to paciente.id.toString()))
        }
        RespuestaEmpleado.confirmar(respuesta, "guardar el paciente")
    }
}
