package com.example.citasmed.Presentador

import androidx.lifecycle.lifecycleScope
import com.example.citasmed.Modelo.clsModelo
import com.example.citasmed.vista.MainActivity
import kotlinx.coroutines.launch

class clsPresentador(private val vista: MainActivity) {

    private val modelo = clsModelo()

    fun inicioSesion(usuario: String, contra: String, perfil: String) {

        vista.lifecycleScope.launch {
            try {
                clsModelo.sesion = null

                val resultado = modelo.validarInicioSesion(usuario, contra)

                val rol = when (perfil) {
                    "Administrador" -> "administrador"
                    "Doctor" -> "medico"
                    "Empleado" -> "personal_asistencia_medica"
                    "Paciente" -> "paciente"
                    else -> ""
                }

            } catch (e: Exception) {
                android.widget.Toast.makeText(vista, e.message ?: "Error al iniciar sesión", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}