package com.example.firstapp.data.repository

import android.util.Log
import com.example.firstapp.data.local.TareaDao
import com.example.firstapp.data.model.toDomain
import com.example.firstapp.data.model.toEntity
import com.example.firstapp.data.remote.RetrofitClient
import com.example.firstapp.domain.model.Tarea
import com.example.firstapp.domain.model.Responsable // <--- IMPORTANTE: AGREGA ESTA LÍNEA
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TareaRepository(private val tareaDao: TareaDao) {

    // 1. Obtener tareas de la base de datos local (Room)
    fun getTareas(): Flow<List<Tarea>> = tareaDao.getAllTareas().map { entities ->
        entities.map { it.toDomain() }
    }

    // 2. Traer tareas desde tu servidor Ktor y guardarlas en Room
    suspend fun fetchTareasDesdeKtor() {
        withContext(Dispatchers.IO) {
            try {
                val tareasRemotas = RetrofitClient.instancia.obtenerTareas()
                tareasRemotas.forEach { tarea ->
                    tareaDao.insertTarea(tarea.toEntity())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 3. Insertar una tarea
    suspend fun insertTarea(tarea: Tarea) {
        withContext(Dispatchers.IO) {
            try {
                val tareaConfirmada = RetrofitClient.instancia.insertarTarea(tarea)
                tareaDao.insertTarea(tareaConfirmada.toEntity())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 4. Actualizar tarea
    suspend fun updateTarea(tarea: Tarea) {
        withContext(Dispatchers.IO) {
            try {
                if (tarea.id != null && tarea.id > 0) {
                    val respuesta = RetrofitClient.instancia.actualizarTarea(tarea.id, tarea)
                    if (respuesta.isSuccessful) Log.d("TABLA_TAREAS", "¡SERVIDOR ACTUALIZADO!")
                }
                tareaDao.updateTarea(tarea.toEntity())
            } catch (e: Exception) {
                Log.e("TABLA_TAREAS", "ERROR: ${e.message}")
                tareaDao.updateTarea(tarea.toEntity())
            }
        }
    }

    // 5. Eliminar tarea
// 5. Eliminar tarea (CORREGIDO)
    suspend fun deleteTarea(tarea: Tarea) {
        withContext(Dispatchers.IO) {
            try {
                // 1. PRIMERO: Avisamos al servidor Ktor para que la borre de Postgres
                if (tarea.id != null && tarea.id > 0) {
                    Log.d("TABLA_TAREAS", "Eliminando del servidor ID: ${tarea.id}")
                    val respuesta = RetrofitClient.instancia.eliminarTarea(tarea.id)

                    if (respuesta.isSuccessful) {
                        Log.d("TABLA_TAREAS", "Servidor: Tarea eliminada")
                    } else {
                        Log.e("TABLA_TAREAS", "Servidor rechazó el borrado: ${respuesta.code()}")
                    }
                }

                // 2. SEGUNDO: La borramos de la base de datos local (Room)
                tareaDao.deleteTarea(tarea.toEntity())

            } catch (e: Exception) {
                Log.e("TABLA_TAREAS", "Error de conexión al borrar: ${e.message}")
                // Opcional: Borrar de Room aunque falle el internet para que el usuario vea el cambio
                tareaDao.deleteTarea(tarea.toEntity())
            }
        }
    }

    // --- NUEVAS FUNCIONES PARA RESPONSABLES ---

    // Obtener la lista de responsables desde Ktor
    suspend fun getResponsables(): List<Responsable> {
        return withContext(Dispatchers.IO) {
            try {
                RetrofitClient.instancia.obtenerResponsables()
            } catch (e: Exception) {
                Log.e("REPOSITORIO", "Error al obtener responsables: ${e.message}")
                emptyList()
            }
        }
    }

    // Insertar un nuevo responsable en Ktor
    suspend fun insertResponsable(responsable: Responsable): Responsable? {
        return withContext(Dispatchers.IO) {
            try {
                RetrofitClient.instancia.insertarResponsable(responsable)
            } catch (e: Exception) {
                Log.e("REPOSITORIO", "Error al insertar responsable: ${e.message}")
                null
            }
        }
    }

    suspend fun updateResponsable(res: Responsable) {
        withContext(Dispatchers.IO) {
            try {
                if (res.id != null && res.id > 0) {
                    val respuesta = RetrofitClient.instancia.actualizarResponsable(res.id, res)
                    if (respuesta.isSuccessful) {
                        Log.d("REPO", "Responsable actualizado en el servidor")
                    }
                }
            } catch (e: Exception) {
                Log.e("REPO", "Error al actualizar responsable: ${e.message}")
            }
        }
    }
}