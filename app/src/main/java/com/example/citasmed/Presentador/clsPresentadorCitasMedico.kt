package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.modeloDoctor
import com.example.citasmed.vista.citasMedico
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsPresentadorCitasMedico(private val vista: citasMedico) {

    private val modelo = modeloDoctor()

    fun cargarCitas(idDoctor: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val listaCitas = withContext(Dispatchers.IO) {
                    modelo.obtenerCitas(idDoctor)
                }

                vista.mostrarCitas(listaCitas)

            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar citas: ${e.localizedMessage ?: "Error desconocido"}"
                )
            }
        }
    }
}