package com.example.notas.ui.navigation

/**
 * RUTAS DE NAVEGACIÓN
 *
 * Cada pantalla tiene un nombre (una "ruta"), igual que las páginas de una web.
 * El NavHost usa estos nombres para saber qué pantalla mostrar.
 */
object Routes {
    // Nombre del parámetro que viaja en la ruta de Detalle
    const val ARG_ID = "id"

    const val LIST = "list"                  // Pantalla Listar (la inicial)
    const val ADD = "add"                    // Pantalla Añadir
    const val DETAIL = "detail/{$ARG_ID}"    // Pantalla Detalle: {id} se rellena con el id de la nota

    /** Construye la ruta real para ver una nota concreta. Ej: detailRoute(3) -> "detail/3" */
    fun detailRoute(id: Int): String = "detail/$id"
}
