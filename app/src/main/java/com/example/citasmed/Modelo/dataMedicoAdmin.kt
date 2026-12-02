package com.example.citasmed.Modelo

data class dataMedicoAdmin(
    val id: Int,
    val nombre: String,
    val apellidos: String,
    val especialidad: String,
    val horario: String
){
    val nombreCompleto: String get() = "$nombre $apellidos".trim()
}

