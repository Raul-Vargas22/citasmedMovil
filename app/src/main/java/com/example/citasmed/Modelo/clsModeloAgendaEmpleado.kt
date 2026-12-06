package com.example.citasmed.Modelo

import com.example.citasmed.Red.Retrofit

class clsModeloAgendaEmpleado {

    suspend fun obtenerCitas(): List<dataCita> {
        return Retrofit.apiService.obtenerCitas()
    }

    suspend fun obtenerCitas(idDoctor: Int): List<dataCita> {
        return Retrofit.apiService.obtenerCitasDoctor(idDoctor)
    }

    suspend fun obtenerMedicos(idEspecialidad: Int): List<dataMedicoEmpleado> {
        return Retrofit.apiService.obtenerMedico(idEspecialidad).map {
            dataMedicoEmpleado(
                it.id,
                it.nombre,
                it.apellidos,
                it.especialidad,
                it.consultorio
            )
        }
    }

    suspend fun obtenerHorarios(idMedico: Int): List<dataHorarioEmpleado> {
        return Retrofit.apiService.obtenerHorarios(idMedico).map {
            dataHorarioEmpleado(
                it.id,
                it.fecha,
                it.hora
            )
        }
    }

    suspend fun registrarCita(
        idMedico: Int,
        fecha: String,
        hora: String,
        motivo: String
    ) {
        Retrofit.apiService.registrarCita(
            idMedico,
            fecha,
            hora,
            motivo
        )
    }

    suspend fun modificarCita(
        idCita: Int,
        fecha: String,
        hora: String
    ) {
        Retrofit.apiService.modificarCita(
            idCita,
            fecha,
            hora
        )
    }

    suspend fun cancelarCita(idCita: Int) {
        Retrofit.apiService.cancelarCita(idCita)
    }
}