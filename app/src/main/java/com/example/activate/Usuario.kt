package com.example.activate

data class Usuario(
    val id_usuario: String = "",
    val nombre: String = "",
    val apellidos: String = "",
    val rol: String = "" // Aquí guardaremos "mayor" o "admin"
)
