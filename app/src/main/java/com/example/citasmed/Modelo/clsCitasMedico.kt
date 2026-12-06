
package com.example.citasmed.Modelo

import com.example.citasmed.Red.Retrofit

class clsCitasMedico {

    suspend fun obtenerCitasMedico(idMedico: Int): List<dataCita> {
        return Retrofit.apiService.obtenerCitasDoctor(idMedico)
    }

    suspend fun obtenerPacientesAtendidos(idMedico: Int): List<dataPaciente> {
        val citas = obtenerCitasMedico(idMedico)

        return citas
            .map { it.idPaciente }
            .distinct()
            .flatMap { idPaciente ->
                Retrofit.apiService.obtenerPaciente(idPaciente)
            }
            .distinctBy { it.id_paciente }
    }

    suspend fun obtenerDetalleCita(idCita: Int): List<dataCita> {
        return Retrofit.apiService.detalleCita(idCita)
    }
}
