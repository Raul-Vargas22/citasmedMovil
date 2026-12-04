package com.example.citasmed.Modelo

import com.example.citasmed.Red.Retrofit

class clsModeloAgendaEmpleado {

    suspend fun consultarCitas(buscar: String = ""): List<dataCitaEmpleado> {
        val respuesta = Retrofit.apiService.obtenerCitasEmpleadoJson()
        return RespuestaEmpleado.lista(respuesta, "consultar citas").mapNotNull { datos ->
            val id = RespuestaEmpleado.campo(datos, "id_cita").toIntOrNull()
                ?: return@mapNotNull null
            val idPaciente = RespuestaEmpleado.campo(datos, "id_paciente").toIntOrNull() ?: 0
            val idMedico = RespuestaEmpleado.campo(datos, "id_medico").toIntOrNull() ?: 0
            dataCitaEmpleado(
                id = id,
                idPaciente = idPaciente,
                idMedico = idMedico,
                paciente = RespuestaEmpleado.campo(datos, "nombre_paciente"),
                medico = RespuestaEmpleado.campo(datos, "nombre_medico"),
                especialidad = RespuestaEmpleado.campo(datos, "especialidad"),
                fecha = RespuestaEmpleado.campo(datos, "fecha"),
                hora = RespuestaEmpleado.campo(datos, "hora"),
                motivo = RespuestaEmpleado.campo(datos, "motivo"),
                estado = RespuestaEmpleado.campo(datos, "estado")
            )
        }.filter { cita ->
            buscar.isBlank() || (cita.paciente + " " + cita.medico)
                .contains(buscar.trim(), ignoreCase = true)
        }
    }

    suspend fun consultarMedicos(): List<dataMedicoEmpleado> {
        val respuesta = Retrofit.apiService.obtenerMedicosEmpleadoJson()
        return RespuestaEmpleado.lista(respuesta, "consultar médicos").mapNotNull { datos ->
            val id = RespuestaEmpleado.campo(datos, "id_medico").toIntOrNull()
                ?: return@mapNotNull null
            dataMedicoEmpleado(
                id = id,
                nombre = RespuestaEmpleado.campo(datos, "nombre"),
                apellidos = RespuestaEmpleado.campo(datos, "apellidos"),
                especialidad = RespuestaEmpleado.campo(datos, "especialidad"),
                consultorio = RespuestaEmpleado.campo(datos, "consultorio")
            )
        }
    }

    suspend fun consultarHorarios(idMedico: Int): List<dataHorarioEmpleado> {
        val respuesta = Retrofit.apiService.obtenerHorariosEmpleadoJson(idMedico)
        return RespuestaEmpleado.lista(respuesta, "consultar horarios").mapNotNull { datos ->
            val id = RespuestaEmpleado.campo(datos, "id_horario").toIntOrNull()
                ?: return@mapNotNull null
            val fecha = RespuestaEmpleado.campo(datos, "fecha")
            val hora = RespuestaEmpleado.campo(datos, "hora")
            val estado = RespuestaEmpleado.campo(datos, "estado").toIntOrNull() ?: 0
            val disponible = RespuestaEmpleado.campo(datos, "disponible").toIntOrNull() ?: 0
            if (estado != 1 || disponible != 1 || !FechasCitas.esFutura(fecha, hora)) {
                return@mapNotNull null
            }
            dataHorarioEmpleado(id, fecha, hora)
        }
    }

    suspend fun contarEspecialidades(): Int {
        val respuesta = Retrofit.apiService.obtenerEspecialidadesEmpleadoJson()
        return RespuestaEmpleado.lista(respuesta, "consultar especialidades").size
    }

    suspend fun registrar(idPaciente: Int, idMedico: Int, horario: dataHorarioEmpleado, motivo: String) {
        val respuesta = Retrofit.apiService.registrarCitaEmpleado(mapOf(
            "id_paciente" to idPaciente.toString(),
            "id_medico" to idMedico.toString(),
            "fecha" to horario.fecha,
            "hora" to horario.hora,
            "motivo" to motivo
        ))
        RespuestaEmpleado.confirmar(respuesta, "registrar la cita")
    }

    suspend fun reprogramar(idCita: Int, horario: dataHorarioEmpleado) {
        val respuesta = Retrofit.apiService.modificarCita(idCita, horario.fecha, horario.hora)
        RespuestaEmpleado.confirmar(respuesta, "reprogramar la cita")
    }

    suspend fun cancelar(idCita: Int) {
        val respuesta = Retrofit.apiService.cancelarCita(idCita)
        RespuestaEmpleado.confirmar(respuesta, "cancelar la cita")
    }
}
