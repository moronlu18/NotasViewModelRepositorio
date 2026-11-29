package com.example.notas.infrastructure.memory.repository

import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import kotlinx.coroutines.delay

/**
 * REPOSITORIO LOCAL (en memoria)
 *
 * Guarda las notas en una lista de la RAM.
 * Igual que el remoto, envuelve cada respuesta en un BaseResult y traduce
 * sus fallos a errores del dominio (NoteException).
 *
 * Cada operación espera SIMULATED_DELAY milisegundos para simular que los datos
 * vienen de un servidor o de una base de datos: así se ve el estado de "Cargando".
 * delay() solo se puede usar dentro de una función suspend, y no bloquea la app.
 *
 * Se crea una sola vez en AppContainer para que todas las pantallas compartan la lista.
 */
class InMemoryRepository : NoteRepository {

    private companion object {
        const val SIMULATED_DELAY = 2000L // 2 segundos
    }

    private val notes = mutableListOf(
        Note(id = 1, title = "Bienvenida", content = "Esta nota está guardada en memoria"),
        Note(id = 2, title = "Compra", content = "Leche, pan y huevos")
    )

    override suspend fun getNotes(): BaseResult<List<Note>> {
        delay(SIMULATED_DELAY)
        return BaseResult.Success(notes.toList()) // devolvemos una copia
    }

    override suspend fun getNote(id: Int): BaseResult<Note> {
        delay(SIMULATED_DELAY)
        val note = notes.find { it.id == id }
        return if (note != null) {
            BaseResult.Success(note)
        } else {
            BaseResult.Error(NoteException.NotFound(id))
        }
    }

    override suspend fun insert(note: Note): BaseResult<Note> {
        delay(SIMULATED_DELAY)
        // El NoteValidator ya lo comprueba, pero el repositorio también se protege
        val duplicate = notes.any {
            it.id == note.id || it.title.equals(note.title, ignoreCase = true)
        }
        if (duplicate) return BaseResult.Error(NoteException.Duplicate())

        notes.add(note)
        return BaseResult.Success(note)
    }

    override suspend fun delete(id: Int): BaseResult<Unit> {
        delay(SIMULATED_DELAY)
        // removeAll devuelve true si ha borrado alguna nota
        val deleted = notes.removeAll { it.id == id }
        return if (deleted) {
            BaseResult.Success(Unit) // Unit: no hay ningún dato que devolver, solo "ha ido bien"
        } else {
            BaseResult.Error(NoteException.NotFound(id))
        }
    }
}
