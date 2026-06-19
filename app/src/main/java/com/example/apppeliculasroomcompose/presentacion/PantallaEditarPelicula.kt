package com.example.apppeliculasroomcompose.presentacion

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.apppeliculasroomcompose.viewmodel.PeliculaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEditarPelicula(
    idPelicula: Int,
    navController: NavController,
    viewModel: PeliculaViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para los campos
    var titulo by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }

    // Cargar los datos de la película al entrar a la pantalla
    LaunchedEffect(Unit) {
        try {
            val pelicula = viewModel.obtenerPelicula(idPelicula)
            titulo = pelicula.titulo
            genero = pelicula.genero
            anio = pelicula.anio.toString()
            cargando = false
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context,
                "Error al cargar la película",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Película") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (cargando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Campos de entrada
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = genero,
                    onValueChange = { genero = it },
                    label = { Text("Género") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = anio,
                    onValueChange = { anio = it },
                    label = { Text("Año") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Botón Actualizar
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
                                scope.launch {
                                    viewModel.actualizarPelicula(idPelicula, titulo, genero, anioInt)
                                    android.widget.Toast.makeText(
                                        context,
                                        "Película actualizada",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar Película")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón Cancelar
                OutlinedButton(
                    onClick = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}