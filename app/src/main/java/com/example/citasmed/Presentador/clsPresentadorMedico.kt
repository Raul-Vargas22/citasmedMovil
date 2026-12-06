
package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.modeloDoctor
import com.example.citasmed.vista.menuDoctor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsPresentadorMedico(private val vista: menuDoctor) {

    private val modelo = modeloDoctor()

    fun cargarDoctor(idDoctor: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val doctor = withContext(Dispatchers.IO) {
                    modelo.obtenerDoctor(idDoctor)
                }

                if (doctor.isNotEmpty()) {
                    vista.mostrarDoctor(doctor)
                } else {
                    vista.mostrarError("No se encontró el médico")
                }

            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar médico: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }

    fun cargarPaciente(idPaciente: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val paciente = withContext(Dispatchers.IO) {
                    modelo.obtenerPaciente(idPaciente)
                }

                if (paciente.isEmpty()) {
                    vista.mostrarError("No se encontró el paciente")
                }

            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar paciente: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }

    fun cargarCitas(idDoctor: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val citas = withContext(Dispatchers.IO) {
                    modelo.obtenerCitas(idDoctor)
                }

                vista.mostrarCitas(citas)

                if (citas.isEmpty()) {
                    vista.mostrarError("No hay citas registradas")
                }

            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar citas: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }

    fun cargarHorarios(idDoctor: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val horarios = withContext(Dispatchers.IO) {
                    modelo.obtenerHorarios(idDoctor)
                }

                if (horarios.isEmpty()) {
                    vista.mostrarError("No hay horarios disponibles")
                } else {
                    vista.mostrarHorarios(horarios)
                }

            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar horarios: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }
}
