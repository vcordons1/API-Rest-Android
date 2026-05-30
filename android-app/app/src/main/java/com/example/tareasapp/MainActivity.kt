package com.example.tareasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tareasapp.data.Tarea
import com.example.tareasapp.ui.ShimmerCard
import com.example.tareasapp.ui.SnackbarEvent
import com.example.tareasapp.ui.TareaViewModel
import kotlinx.coroutines.flow.collectLatest

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme()

private enum class WindowSize { Compact, Medium, Expanded }

private val gridCellSize = 400.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TareasApp() }
    }
}

@Composable
private fun rememberWindowSize(): WindowSize {
    val width = LocalConfiguration.current.screenWidthDp
    return remember(width) {
        when {
            width < 600 -> WindowSize.Compact
            width < 840 -> WindowSize.Medium
            else -> WindowSize.Expanded
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasApp(viewModel: TareaViewModel = viewModel()) {
    val tareas by viewModel.tareas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val editTarea by viewModel.editTarea.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val windowSize = rememberWindowSize()

    var showCreateDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collectLatest { event ->
            snackbarHostState.showSnackbar(
                when (event) {
                    is SnackbarEvent.Success -> event.message
                    is SnackbarEvent.Error -> event.message
                }
            )
        }
    }

    MaterialTheme(
        colorScheme = if (isDarkMode) DarkColors else LightColors
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                LargeTopAppBar(
                    title = { Text("Mis Tareas") },
                    actions = {
                        IconButton(onClick = { viewModel.toggleTema() }) {
                            Icon(
                                if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDarkMode) "Modo claro" else "Modo oscuro"
                            )
                        }
                        IconButton(onClick = { viewModel.cargarTareas() }) {
                            Icon(Icons.Default.Refresh, "Recargar")
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, "Agregar tarea")
                }
            }
        ) { padding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.cargarTareas() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when {
                    isLoading -> ShimmerLoading(windowSize)
                    tareas.isEmpty() -> EmptyState(windowSize, onRetry = { viewModel.cargarTareas() })
                    else -> TareasGrid(
                        tareas = tareas,
                        windowSize = windowSize,
                        onToggle = { viewModel.toggleTarea(it) },
                        onEdit = { viewModel.setEditTarea(it) },
                        onDelete = { viewModel.eliminarTarea(it.id) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        TareaFormDialog(
            tituloInicial = "",
            descripcionInicial = "",
            onDismiss = { showCreateDialog = false },
            onConfirm = { titulo, desc ->
                viewModel.crearTarea(titulo, desc)
                showCreateDialog = false
            }
        )
    }

    editTarea?.let { tarea ->
        TareaFormDialog(
            tituloInicial = tarea.titulo,
            descripcionInicial = tarea.descripcion.orEmpty(),
            onDismiss = { viewModel.setEditTarea(null) },
            onConfirm = { titulo, desc ->
                viewModel.actualizarTarea(tarea.id, titulo, desc, tarea.completada)
            }
        )
    }
}

@Composable
private fun TareasGrid(
    tareas: List<Tarea>,
    windowSize: WindowSize,
    onToggle: (Tarea) -> Unit,
    onEdit: (Tarea) -> Unit,
    onDelete: (Tarea) -> Unit
) {
    when (windowSize) {
        WindowSize.Compact -> LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(1),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalItemSpacing = 8.dp,
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(tareas, key = { it.id }) { tarea ->
                TareaItem(
                    tarea = tarea,
                    onToggle = { onToggle(tarea) },
                    onEdit = { onEdit(tarea) },
                    onDelete = { onDelete(tarea) }
                )
            }
        }
        WindowSize.Medium -> LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(gridCellSize),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalItemSpacing = 12.dp,
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(tareas, key = { it.id }) { tarea ->
                TareaItem(
                    tarea = tarea,
                    onToggle = { onToggle(tarea) },
                    onEdit = { onEdit(tarea) },
                    onDelete = { onDelete(tarea) }
                )
            }
        }
        WindowSize.Expanded -> LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(gridCellSize),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalItemSpacing = 16.dp,
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(tareas, key = { it.id }) { tarea ->
                TareaItem(
                    tarea = tarea,
                    onToggle = { onToggle(tarea) },
                    onEdit = { onEdit(tarea) },
                    onDelete = { onDelete(tarea) }
                )
            }
        }
    }
}

@Composable
fun TareaItem(
    tarea: Tarea,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val verticalPadding = 14.dp

    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = verticalPadding, bottom = verticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = tarea.completada, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tarea.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (tarea.completada) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (tarea.completada) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                tarea.descripcion?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ShimmerLoading(windowSize: WindowSize) {
    val columns: Int
    val hPadding: Dp
    val vSpacing: Dp
    val vPadding: Dp
    when (windowSize) {
        WindowSize.Compact -> {
            columns = 1; hPadding = 12.dp; vSpacing = 8.dp; vPadding = 8.dp
        }
        WindowSize.Medium -> {
            columns = 2; hPadding = 16.dp; vSpacing = 12.dp; vPadding = 8.dp
        }
        WindowSize.Expanded -> {
            columns = 3; hPadding = 32.dp; vSpacing = 16.dp; vPadding = 16.dp
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = hPadding),
        verticalArrangement = Arrangement.spacedBy(vSpacing),
        horizontalArrangement = Arrangement.spacedBy(vSpacing),
        contentPadding = PaddingValues(vertical = vPadding)
    ) {
        items(columns * 3) { ShimmerCard() }
    }
}

@Composable
private fun EmptyState(windowSize: WindowSize, onRetry: () -> Unit) {
    val (iconSize, titleStyle) = when (windowSize) {
        WindowSize.Compact -> 80.dp to MaterialTheme.typography.titleLarge
        WindowSize.Medium -> 120.dp to MaterialTheme.typography.headlineSmall
        WindowSize.Expanded -> 160.dp to MaterialTheme.typography.headlineMedium
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(if (windowSize == WindowSize.Compact) 16.dp else 24.dp))
            Text("No hay tareas", style = titleStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Presiona + para crear una nueva tarea",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(if (windowSize == WindowSize.Compact) 24.dp else 32.dp))
            Button(onClick = onRetry) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Recargar")
            }
        }
    }
}

@Composable
fun TareaFormDialog(
    tituloInicial: String,
    descripcionInicial: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String?) -> Unit
) {
    var titulo by remember { mutableStateOf(tituloInicial) }
    var descripcion by remember { mutableStateOf(descripcionInicial) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val isEditing = tituloInicial.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Editar tarea" else "Nueva tarea") },
        text = {
            Column {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it; errorMsg = null },
                    label = { Text("Título") },
                    singleLine = true,
                    isError = errorMsg != null,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (titulo.isBlank()) {
                    errorMsg = "El título es obligatorio"
                } else {
                    onConfirm(titulo.trim(), descripcion.trim().ifEmpty { null })
                }
            }) { Text(if (isEditing) "Guardar" else "Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
