package com.example.firstapp.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Tarea(
    val id: Int? = 0,
    val nombre: String,

    // CAMBIO CLAVE: Coincidir con el nombre de la columna en Ktor y ser Int
    @SerialName("responsable_id")
    val responsableId: Int,

    @SerialName("es_completada")
    val esCompletada: Boolean = false,

    @Transient
    val editarTarea: Tarea? = null
)