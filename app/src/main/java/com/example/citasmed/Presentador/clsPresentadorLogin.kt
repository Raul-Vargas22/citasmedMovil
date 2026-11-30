package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsLoginModelo
import com.example.citasmed.vista.LoginActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull

class clsPresentadorLogin(private val view: LoginActivity) {

    private val modelo = clsLoginModelo()

    fun realizarLogin(correo: String, contrasena: String) {

        if (correo.isEmpty() || contrasena.isEmpty()) {
            view.mostrarError("Por favor, ingresa correo y contraseña")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    modelo.autenticarUsuario(correo, contrasena)
                }

                if (respuesta.isSuccessful) {
                    val datos = respuesta.body()?.jsonObject

                    if (datos?.get("exito")?.jsonPrimitive?.booleanOrNull == true) {
                        val nombre = datos["nombre"]?.jsonPrimitive?.content ?: ""
                        val mensaje = datos["mensaje"]?.jsonPrimitive?.content ?: "Inicio de sesión exitoso"
                        view.loginExitoso(mensaje, nombre)
                    } else {
                        val mensaje = datos?.get("mensaje")?.jsonPrimitive?.content ?: "Correo o contraseña incorrectos"

                        view.mostrarError(mensaje)
                    }
                } else {
                    view.mostrarError("Error del servidor: ${respuesta.code()}")
                }

            } catch (e: Exception) {
                view.mostrarError(
                    "Error de conexión: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }
}