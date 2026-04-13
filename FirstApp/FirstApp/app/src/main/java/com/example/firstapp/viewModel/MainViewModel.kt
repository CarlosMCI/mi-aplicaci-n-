package com.example.firstapp.viewModel

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.*
import com.example.firstapp.domain.model.*
import com.example.firstapp.data.repository.TareaRepository
import com.example.firstapp.ui.states.MainUiState
import kotlinx.coroutines.launch

class MainViewModel(private val repository: TareaRepository) : ViewModel() {

    var uiState by mutableStateOf(MainUiState())
        private set

    var tabIndex by mutableIntStateOf(0)
        private set

    fun onTabChange(index: Int) { tabIndex = index }

    init {
        viewModelScope.launch {
            repository.getTareas().collect { lista: List<Tarea> ->
                uiState = uiState.copy(tareas = lista)
            }
        }
        sincronizarConNube()
        cargarResponsables()
    }

    // --- SECCIÓN TAREAS ---
    fun sincronizarConNube() {
        viewModelScope.launch {
            try { repository.fetchTareasDesdeKtor() } catch (e: Exception) { Log.e("VM", "Error sync") }
        }
    }

    fun onDescripcionChange(v: String) { uiState = uiState.copy(description = v) }
    fun onResponsableChange(id: Int) { uiState = uiState.copy(responsableIdSeleccionado = id) }
    fun marcador(v: Boolean) { uiState = uiState.copy(marca = v) }

    // Función para el buscador de tareas
    fun onQueryTareaChange(nuevaQuery: String) {
        uiState = uiState.copy(queryBusquedaTarea = nuevaQuery)
    }

    fun agregarTarea() {
        val idResp = uiState.responsableIdSeleccionado ?: return
        viewModelScope.launch {
            if (uiState.editarTarea != null) {
                repository.updateTarea(uiState.editarTarea!!.copy(nombre = uiState.description, responsableId = idResp, esCompletada = uiState.marca))
            } else {
                repository.insertTarea(Tarea(nombre = uiState.description, responsableId = idResp, esCompletada = uiState.marca))
            }
            cancelarEdicion()
            sincronizarConNube()
        }
    }

    fun seleccionarParaEditar(tarea: Tarea) {
        uiState = uiState.copy(
            editarTarea = tarea,
            description = tarea.nombre,
            responsableIdSeleccionado = tarea.responsableId,
            marca = tarea.esCompletada
        )
    }

    fun eliminarTarea(tarea: Tarea) {
        viewModelScope.launch { repository.deleteTarea(tarea); sincronizarConNube() }
    }

    // Función unificada para limpiar edición de tareas
    fun cancelarEdicion() {
        uiState = uiState.copy(
            editarTarea = null,
            description = "",
            responsableIdSeleccionado = null,
            marca = false,
            queryBusquedaTarea = ""
        )
    }

    // --- SECCIÓN RESPONSABLES ---
    fun cargarResponsables() {
        viewModelScope.launch {
            try {
                val lista = repository.getResponsables()
                uiState = uiState.copy(listaResponsables = lista)
            } catch (e: Exception) { Log.e("VM", "Error resp") }
        }
    }

    fun onQueryChange(q: String) { uiState = uiState.copy(queryBusqueda = q) }
    fun onResNombreChange(v: String) { uiState = uiState.copy(resNombre = v) }
    fun onResApPaternoChange(v: String) { uiState = uiState.copy(resApPaterno = v) }
    fun onResApMaternoChange(v: String) { uiState = uiState.copy(resApMaterno = v) }
    fun onResEdadChange(v: String) { uiState = uiState.copy(resEdad = v) }
    fun onResTelefonoChange(v: String) { uiState = uiState.copy(resTelefono = v) }
    fun onResEmailChange(v: String) { uiState = uiState.copy(resEmail = v) }

    fun guardarResponsable() {
        val res = Responsable(
            nombre = uiState.resNombre,
            apellido_paterno = uiState.resApPaterno,
            apellido_materno = uiState.resApMaterno,
            edad = uiState.resEdad.toIntOrNull() ?: 0,
            telefono = uiState.resTelefono,
            email = uiState.resEmail
        )
        viewModelScope.launch {
            if (uiState.responsableAEditar != null) {
                repository.updateResponsable(res.copy(id = uiState.responsableAEditar!!.id))
            } else {
                repository.insertResponsable(res)
            }
            limpiarFormularioRes()
            cargarResponsables()
        }
    }

    fun prepararEdicionRes(res: Responsable) {
        uiState = uiState.copy(
            responsableAEditar = res,
            resNombre = res.nombre,
            resApPaterno = res.apellido_paterno,
            resApMaterno = res.apellido_materno,
            resEdad = res.edad.toString(),
            resTelefono = res.telefono,
            resEmail = res.email
        )
    }

    fun limpiarFormularioRes() {
        uiState = uiState.copy(
            responsableAEditar = null,
            resNombre = "",
            resApPaterno = "",
            resApMaterno = "",
            resEdad = "",
            resTelefono = "",
            resEmail = "",
            queryBusqueda = ""
        )
    }
}