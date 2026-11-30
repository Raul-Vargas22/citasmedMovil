package com.example.citasmed.Modelo

data class dataLogin(
    val id_usuario: Int,
    val nombre: String,
    val rol: String,
    val token: String,
    val exito: Boolean,
    val apellidos: String = "",
    val correo: String = "",
    val id_paciente: Int? = null,
    val id_medico: Int? = null
)
