package com.example.tareasapp.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tareasapp.data.Tarea
import com.example.tareasapp.data.TareaRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SnackbarEvent {
    data class Success(val message: String) : SnackbarEvent()
    data class Error(val message: String) : SnackbarEvent()
}

class TareaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TareaRepository()

    private val prefs = application.getSharedPreferences("tareas_prefs", Context.MODE_PRIVATE)

    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val tareas: StateFlow<List<Tarea>> = _tareas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _snackbarEvent = MutableSharedFlow<SnackbarEvent>()
    val snackbarEvent: SharedFlow<SnackbarEvent> = _snackbarEvent.asSharedFlow()

    private val _editTarea = MutableStateFlow<Tarea?>(null)
    val editTarea: StateFlow<Tarea?> = _editTarea.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    init {
        cargarTareas()
    }

    fun cargarTareas() {
        viewModelScope.launch {
            _isLoading.value = _tareas.value.isEmpty()
            _isRefreshing.value = _tareas.value.isNotEmpty()
            try {
                _tareas.value = repository.getTareas()
            } catch (e: Exception) {
                _snackbarEvent.emit(SnackbarEvent.Error("Error al cargar: ${e.message}"))
            } finally {
                _isLoading.value = false
                _isRefreshing.value = false
            }
        }
    }

    fun toggleTema() {
        val nuevo = !_isDarkMode.value
        _isDarkMode.value = nuevo
        prefs.edit().putBoolean("dark_mode", nuevo).apply()
    }

    fun crearTarea(titulo: String, descripcion: String?) {
        viewModelScope.launch {
            try {
                repository.createTarea(titulo, descripcion)
                _snackbarEvent.emit(SnackbarEvent.Success("Tarea creada"))
                cargarTareas()
            } catch (e: Exception) {
                _snackbarEvent.emit(SnackbarEvent.Error("Error al crear: ${e.message}"))
            }
        }
    }

    fun toggleTarea(tarea: Tarea) {
        viewModelScope.launch {
            try {
                repository.updateTarea(tarea.id, tarea.titulo, tarea.descripcion, !tarea.completada)
                cargarTareas()
            } catch (e: Exception) {
                _snackbarEvent.emit(SnackbarEvent.Error("Error al actualizar: ${e.message}"))
            }
        }
    }

    fun actualizarTarea(id: Int, titulo: String, descripcion: String?, completada: Boolean) {
        viewModelScope.launch {
            try {
                repository.updateTarea(id, titulo, descripcion, completada)
                _snackbarEvent.emit(SnackbarEvent.Success("Tarea actualizada"))
                _editTarea.value = null
                cargarTareas()
            } catch (e: Exception) {
                _snackbarEvent.emit(SnackbarEvent.Error("Error al actualizar: ${e.message}"))
            }
        }
    }

    fun eliminarTarea(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteTarea(id)
                _snackbarEvent.emit(SnackbarEvent.Success("Tarea eliminada"))
                cargarTareas()
            } catch (e: Exception) {
                _snackbarEvent.emit(SnackbarEvent.Error("Error al eliminar: ${e.message}"))
            }
        }
    }

    fun setEditTarea(tarea: Tarea?) {
        _editTarea.value = tarea
    }
}
