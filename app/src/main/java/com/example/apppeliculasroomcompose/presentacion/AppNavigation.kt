package com.example.apppeliculasroomcompose.presentacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.apppeliculasroomcompose.data.PeliculaDatabase
import com.example.apppeliculasroomcompose.viewmodel.PeliculaViewModel
import com.example.apppeliculasroomcompose.viewmodel.PeliculaViewModelFactory

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Crear el DAO y el ViewModel
    val dao = PeliculaDatabase.getDatabase(context).peliculaDao()
    val viewModel: PeliculaViewModel = viewModel(
        factory = PeliculaViewModelFactory(dao)
    )

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {
        composable("inicio") {
            PantallaPeliculas(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(
            route = "editar/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            PantallaEditarPelicula(
                idPelicula = id,
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}