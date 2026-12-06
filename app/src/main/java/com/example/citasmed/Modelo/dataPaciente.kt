package com.example.citasmed.Modelo

import kotlinx.serialization.Serializable

@Serializable
data class dataPaciente(
    val id_paciente: Int,
    val id_usuario: Int,
    val nombre: String,
    val apellidos: String,
    val correo: String,
    val telefono: String
)
