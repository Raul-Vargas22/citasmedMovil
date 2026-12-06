package com.example.citasmed.Modelo

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.booleanOrNull
import retrofit2.Response

class clsModelo {

    companion object {
        var sesion: dataLogin? = null
    }

    suspend fun validarInicioSesion(correo: String, contra: String): dataLogin? {

        val respuesta = com.example.citasmed.Red.Retrofit.apiService.iniciarSesion(correo, contra)

        if (!respuesta.isSuccessful) return null

        val datos = respuesta.body() ?: return null
        val objeto = datos.jsonObject

        if (objeto["exito"]?.jsonPrimitive?.booleanOrNull != true) return null

        return dataLogin(
            id_usuario = objeto.getValue("id_usuario").jsonPrimitive.int,
            nombre = objeto.getValue("nombre").jsonPrimitive.content,
            rol = objeto.getValue("rol").jsonPrimitive.content,
           // token = objeto.getValue("token").jsonPrimitive.content,
            exito = true,
            apellidos = objeto["apellidos"]?.jsonPrimitive?.content ?: "",
            correo = objeto["correo"]?.jsonPrimitive?.content ?: "",
            id_paciente = objeto["id_paciente"]?.jsonPrimitive?.intOrNull,
            id_medico = objeto["id_medico"]?.jsonPrimitive?.intOrNull
        )
    }

    suspend fun consultarEspecialidades(): List<dataEspecialidad> {
        return com.example.citasmed.Red.Retrofit.apiService.obtenerEspecialidades()
    }

    suspend fun consultarMedicos(idEspecialidad: String): List<dataDoctor> {
        return com.example.citasmed.Red.Retrofit.apiService.obtenerMedico(
            idEspecialidad.toInt()
        )
    }

    suspend fun consultarHorarios(idMedico: String, fecha: String): List<dataHorario> {
        return com.example.citasmed.Red.Retrofit.apiService.obtenerHorarios(
            idMedico.toInt(),
            fecha
        )
    }

    suspend fun registrarCita(idMedico: String, fecha: String, hora: String, motivo: String): Response<dataRespuesta> {
        return com.example.citasmed.Red.Retrofit.apiService.registrarCita(idMedico.toInt(),fecha, hora, motivo)
    }

}
