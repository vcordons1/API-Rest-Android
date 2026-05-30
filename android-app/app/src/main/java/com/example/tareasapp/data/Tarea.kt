package com.example.tareasapp.data

import com.google.gson.annotations.SerializedName

data class Tarea(
    @SerializedName("id")
    val id: Int,

    @SerializedName("titulo")
    val titulo: String,

    @SerializedName("descripcion")
    val descripcion: String?,

    @SerializedName("completada")
    val completada: Boolean
)

data class TareaRequest(
    val titulo: String,
    val descripcion: String?
)

data class TareaUpdateRequest(
    val titulo: String,
    val descripcion: String?,
    val completada: Boolean
)

data class CreateResponse(
    val mensaje: String,
    val id: Int
)

data class MessageResponse(
    val mensaje: String
)
