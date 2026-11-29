package com.example.notas.domain.error

/**
 * ERRORES DEL DOMINIO AL TRABAJAR CON NOTAS
 *
 * Cada repositorio traduce SUS errores a uno de estos:
 * - el remoto convierte "sin Internet", 404, 409... de Retrofit,
 * - el local convierte "no está en la lista", "id repetido"...
 *
 * Así el ViewModel y la UI no saben nada de Retrofit ni de HTTP:
 * solo ven un NoteException y deciden qué texto mostrar.
 *
 * Es Kotlin puro: no usa nada de Android (ni R.string).
 */
sealed class NoteException(message: String) : Exception(message) {

    /** No existe ninguna nota con ese id. */
    class NotFound(val id: Int) : NoteException("No existe la nota $id")

    /** Ya hay una nota con ese id o ese título. */
    class Duplicate : NoteException("Nota duplicada")

    /** No se ha podido conectar (sin Internet, servidor dormido, timeout...). */
    class Network : NoteException("Error de conexión")

    /** Cualquier otro fallo inesperado. */
    class Unknown(message: String) : NoteException(message)
}
