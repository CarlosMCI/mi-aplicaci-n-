package com.example.firstapp.data.remote

import com.example.firstapp.domain.model.Tarea
import com.example.firstapp.domain.model.Responsable // <--- ASEGÚRATE DE CREAR ESTE MODELO
import retrofit2.Response
import retrofit2.http.*

interface TareaApiService {

    // --- RUTAS DE TAREAS ---
    @GET("tareas")
    suspend fun obtenerTareas(): List<Tarea>

    @POST("tareas")
    suspend fun insertarTarea(@Body tarea: Tarea): Tarea

    @PUT("tareas/{id}")
    suspend fun actualizarTarea(
        @Path("id") id: Int,
        @Body tarea: Tarea
    ): Response<Unit>

    @DELETE("tareas/{id}")
    suspend fun eliminarTarea(
        @Path("id") id: Int
    ): Response<Unit>

    // --- NUEVAS RUTAS DE RESPONSABLES ---
    @GET("responsables")
    suspend fun obtenerResponsables(): List<Responsable>

    @POST("responsables")
    suspend fun insertarResponsable(@Body responsable: Responsable): Responsable

    // Agrega esto a tu TareaApiService.kt
    @PUT("responsables/{id}")
    suspend fun actualizarResponsable(
        @Path("id") id: Int,
        @Body responsable: Responsable
    ): Response<Unit>
}
