
package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsLoginModelo
import com.example.citasmed.vista.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

class clsPresentadorLogin(private val vista: MainActivity) {

    private val modelo = clsLoginModelo()

    fun realizarLogin(
        correo: String,
        contrasena: String,
        perfilSeleccionado: String
    ) {
        if (correo.isBlank() || contrasena.isBlank()) {
            vista.mostrarMensaje("Por favor, ingresa correo y contraseña")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    modelo.autenticarUsuario(correo, contrasena)
                }

                if (!respuesta.isSuccessful) {
                    vista.mostrarMensaje("Error del servidor: ${respuesta.code()}")
                    return@launch
                }

                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    vista.mostrarMensaje("El servidor no devolvió información")
                    return@launch
                }

                val json = cuerpo as? JsonObject

                if (json == null) {
                    vista.mostrarMensaje("La respuesta del servidor no tiene el formato esperado")
                    return@launch
                }

                val exito = json["exito"]
                    ?.jsonPrimitive
                    ?.booleanOrNull
                    ?: false

                val mensaje = json["mensaje"]
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: "No se pudo iniciar sesión"

                if (!exito) {
                    vista.mostrarMensaje(mensaje)
                    return@launch
                }

                val rol = json["rol"]
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.lowercase()
                    ?: ""

                if (rol !in listOf(
                        "paciente",
                        "medico",
                        "administrador",
                        "personal_asistencia_medica"
                    )
                ) {
                    vista.mostrarMensaje("El perfil recibido no es válido")
                    return@launch
                }

                val idMedico = if (rol == "medico") {
                    json["id_medico"]
                        ?.jsonPrimitive
                        ?.intOrNull ?: 0
                } else {
                    0
                }

                if (rol == "medico" && idMedico <= 0) {
                    vista.mostrarMensaje("No se encontró el identificador del médico")
                    return@launch
                }

                vista.mostrarMensaje("Bienvenido")
                vista.abrirVentana(rol, idMedico)

            } catch (e: Exception) {
                vista.mostrarMensaje(
                    "No se pudo iniciar sesión: ${e.localizedMessage ?: "Error de conexión"}"
                )
            }
        }
    }
}
