package com.example.tareasapp.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TareaApi {

    @GET("tareas")
    suspend fun getTareas(): List<Tarea>

    @GET("tareas/{id}")
    suspend fun getTarea(@Path("id") id: Int): Tarea

    @POST("tareas")
    suspend fun createTarea(@Body body: TareaRequest): CreateResponse

    @PUT("tareas/{id}")
    suspend fun updateTarea(
        @Path("id") id: Int,
        @Body body: TareaUpdateRequest
    ): MessageResponse

    @DELETE("tareas/{id}")
    suspend fun deleteTarea(@Path("id") id: Int): MessageResponse
}
