package com.example.notas.domain.repository

import com.example.notas.domain.model.Note
import com.example.notas.domain.result.BaseResult

/**
 * CONTRATO DEL REPOSITORIO
 *
 * El dominio dice QUÉ necesita, no CÓMO se consigue.
 * Lo implementan InMemoryRepository (memoria), NoteRepositoryRoom (Room)
 * y NoteRepositoryRemote (Retrofit).
 *
 * Todas las funciones devuelven un BaseResult: Success con el dato o Error con un NoteException.
 * Así el ViewModel no necesita try/catch: solo mira qué tipo de resultado ha llegado.
 */
interface NoteRepository {
    /** Todas las notas. */
    suspend fun getNotes(): BaseResult<List<Note>>

    /** La nota con ese id, o Error(NoteException.NotFound) si no existe. */
    suspend fun getNote(id: Int): BaseResult<Note>

    /** Guarda la nota y devuelve la nota guardada. */
    suspend fun insert(note: Note): BaseResult<Note>

    /** Borra la nota con ese id, o Error(NoteException.NotFound) si no existe. */
    suspend fun delete(id: Int): BaseResult<Unit>
}
