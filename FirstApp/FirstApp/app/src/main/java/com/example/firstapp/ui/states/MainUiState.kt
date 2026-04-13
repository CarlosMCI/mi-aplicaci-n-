package com.example.firstapp.ui.states

import com.example.firstapp.domain.model.Tarea
import com.example.firstapp.domain.model.Responsable

data class MainUiState(
    val tareas: List<Tarea> = emptyList(),
    val description: String = "",
    val responsableIdSeleccionado: Int? = null,
    val marca: Boolean = false,
    val editarTarea: Tarea? = null,

    // Datos de Responsables
    val listaResponsables: List<Responsable> = emptyList(),
    val responsableAEditar: Responsable? = null,
    val queryBusqueda: String = "", // <--- PARA EL BUSCADOR

    // Campos del formulario Lila
    val resNombre: String = "",
    val resApPaterno: String = "",
    val resApMaterno: String = "",
    val resEdad: String = "",
    val resTelefono: String = "",
    val resEmail: String = "",
    val queryBusquedaTarea: String = ""
)