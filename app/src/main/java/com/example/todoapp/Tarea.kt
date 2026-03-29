package com.example.todoapp

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Tarea(
    val id: String? = null,
    val titulo: String? = null,
    val descripcion: String? = null,
    val estado: String? = "pendiente",
    val fechaCreacion: Long? = null
) {
    // Constructor vacío requerido por Firebase
}