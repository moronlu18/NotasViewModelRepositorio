package com.example.notas.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notas.ui.notes.add.AddNoteScreen
import com.example.notas.ui.notes.detail.DetailNoteScreen
import com.example.notas.ui.notes.list.ListNoteScreen

/**
 * NAVHOST: EL "MAPA" DE LA APLICACIÓN
 *
 * - navController: es el "conductor". Sabe en qué pantalla estamos y nos lleva a otra
 *   con navigate(ruta) o nos devuelve a la anterior con popBackStack().
 * - NavHost: el contenedor donde se pinta la pantalla actual.
 * - composable(ruta) { ... }: asocia cada ruta con su pantalla.
 *
 * Cada pantalla pide su propio ViewModel con viewModel(factory = ...).
 * Al llamarse dentro de composable(ruta), ese ViewModel queda ligado a esa entrada
 * de la pila de navegación: sobrevive al girar el móvil y se destruye al salir de la pantalla.
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST // primera pantalla que se ve al abrir la app
    ) {

        // ---------- LISTAR ----------
        composable(Routes.LIST) {
            ListNoteScreen(
                // Al pulsar una nota vamos a Detalle pasando su id en la ruta: "detail/3"
                onNoteClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                // Al pulsar el FAB vamos a Añadir
                onAddClick = { navController.navigate(Routes.ADD) }
            )
        }

        // ---------- AÑADIR ----------
        composable(Routes.ADD) {
            AddNoteScreen(
                onNavigateBack = { navController.popBackStack() } // volver a Listar
            )
        }

        // ---------- DETALLE (con parámetro id) ----------
        composable(
            route = Routes.DETAIL,
            // Declaramos que la ruta lleva un argumento "id" de tipo entero
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            // Recuperamos el id que venía en la ruta
            val id = backStackEntry.arguments?.getInt(Routes.ARG_ID) ?: 0
            DetailNoteScreen(
                noteId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
