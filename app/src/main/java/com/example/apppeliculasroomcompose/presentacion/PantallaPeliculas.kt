package com.example.apppeliculasroomcompose.presentacion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.apppeliculasroomcompose.data.Pelicula
import com.example.apppeliculasroomcompose.viewmodel.PeliculaViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Add

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPeliculas(
    navController: NavController,
    viewModel: PeliculaViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para los campos de entrada
    var titulo by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }

    // Estado para el diálogo de confirmación de eliminación
    var showDeleteDialog by remember { mutableStateOf(false) }
    var peliculaAEliminar by remember { mutableStateOf<Pelicula?>(null) }

    // Observar la lista de películas en tiempo real
    val peliculas by viewModel.listaPeliculas.collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Películas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Título del formulario
            Text(
                text = "Agregar Nueva Película",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Campos de entrada
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = genero,
                onValueChange = { genero = it },
                label = { Text("Género") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = anio,
                onValueChange = { anio = it },
                label = { Text("Año") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Botón Agregar
            Button(
                onClick = {
                    if (titulo.isBlank() || genero.isBlank() || anio.isBlank()) {
                        android.widget.Toast.makeText(
                            context,
                            "Todos los campos son obligatorios",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val anioInt = anio.toIntOrNull()
                        if (anioInt == null) {
                            android.widget.Toast.makeText(
                                context,
                                "Año no válido",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.agregarPelicula(titulo, genero, anioInt)
                            titulo = ""
                            genero = ""
                            anio = ""
                            android.widget.Toast.makeText(
                                context,
                                "Película agregada",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar Película")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Título de la lista
            Text(
                text = "Lista de Películas (${peliculas.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // LazyColumn para mostrar las películas
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(peliculas) { pelicula ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = pelicula.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Género: ${pelicula.genero} | Año: ${pelicula.anio}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "ID: ${pelicula.id}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row {
                                // Botón Editar
                                IconButton(
                                    onClick = {
                                        navController.navigate("editar/${pelicula.id}")
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Editar",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Botón Eliminar
                                IconButton(
                                    onClick = {
                                        peliculaAEliminar = pelicula
                                        showDeleteDialog = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    if (showDeleteDialog && peliculaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar la película '${peliculaAEliminar?.titulo}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        peliculaAEliminar?.let {
                            viewModel.eliminarPelicula(it)
                            android.widget.Toast.makeText(
                                context,
                                "Película eliminada",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                        showDeleteDialog = false
                        peliculaAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        peliculaAEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}