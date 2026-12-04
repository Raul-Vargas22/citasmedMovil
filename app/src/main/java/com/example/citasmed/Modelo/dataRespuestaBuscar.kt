package com.example.citasmed.Modelo

data class dataRespuestaBuscar(
    val exito: Boolean= false,
    val id_medico: Int? = null,
    val nombre: String? = null,
    val especilidad: String? = null
)
