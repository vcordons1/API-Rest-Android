package com.example.tareasapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TareaRepository {
    private val api = RetrofitClient.tareaApi

    suspend fun getTareas(): List<Tarea> = withContext(Dispatchers.IO) {
        api.getTareas()
    }

    suspend fun getTarea(id: Int): Tarea = withContext(Dispatchers.IO) {
        api.getTarea(id)
    }

    suspend fun createTarea(titulo: String, descripcion: String?) = withContext(Dispatchers.IO) {
        api.createTarea(TareaRequest(titulo, descripcion))
    }

    suspend fun updateTarea(id: Int, titulo: String, descripcion: String?, completada: Boolean) = withContext(Dispatchers.IO) {
        api.updateTarea(id, TareaUpdateRequest(titulo, descripcion, completada))
    }

    suspend fun deleteTarea(id: Int) = withContext(Dispatchers.IO) {
        api.deleteTarea(id)
    }
}
