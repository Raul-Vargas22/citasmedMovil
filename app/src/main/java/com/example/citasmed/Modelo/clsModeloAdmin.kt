package com.example.citasmed.Modelo

class clsModeloAdmin {
    private val modelo = clsModeloAdmin()

    private val medicosAdm = mutableListOf(
        dataMedicoAdmin(1, "Elena Ramirez", "Medicina generaL","Lun a Vie- 9:00-14:00"),
        dataMedicoAdmin(2,  "Dr. Luis Mendez", "Cardiologia", "Lun a Vie- 9:00-14:00"),
        dataMedicoAdmin(3, "Dr. Carlos Sanchez", "Pediatra", "Lun a Vie- 9:00-14:00")
    )

    fun buscarMedicos_admin(texto: String): List<dataMedicoAdmin>{
        val busqueda = texto.trim()
        return medicosAdm.filter{
            it.nombre.contains(busqueda, ignoreCase = true ) || it.especialidad.contains(busqueda)
        }
    }
    fun registrarMedico(nombre: String, especilidad: String, horario: String){
        val nuevoId = (medicosAdm.maxOfOrNull { it.id }?: 0)+1
        medicosAdm.add(dataMedicoAdmin(nuevoId, nombre, especilidad, horario))
    }
    fun editarMedico(id: Int, especilidad: String, horario: String): Boolean{
        val indice = medicosAdm.indexOfFirst{ it.id == id}
        if (indice == -1)return false

        val actual = medicosAdm[indice]
        medicosAdm[indice] = dataMedicoAdmin(
            id = actual.id,
            nombre = actual.nombre,
            especialidad = actual.especialidad.trim(),
            horario = actual.horario.trim()
        )
        return true
    }
}