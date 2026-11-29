package com.example.notas.infrastructure.local.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import com.example.notas.infrastructure.local.dao.NoteDao
import com.example.notas.infrastructure.local.mapper.toDomain
import com.example.notas.infrastructure.local.mapper.toEntity
import kotlinx.coroutines.CancellationException

/**
 * REPOSITORIO DE BASE DE DATOS (Room)
 *
 * Implementa la MISMA interfaz que InMemoryRepository (memoria) y NoteRepositoryRemote (Retrofit),
 * pero guarda las notas en la base de datos del móvil: siguen ahí aunque se cierre la app.
 *
 * Recibe el DAO por el constructor (lo crea AppContainer) y:
 * - convierte NoteEntity <-> Note con el mapper,
 * - devuelve siempre un BaseResult,
 * - traduce los errores de SQLite a errores del dominio (NoteException).
 */
class NoteRepositoryRoom(private val dao: NoteDao) : NoteRepository {

    override suspend fun getNotes(): BaseResult<List<Note>> = try {
        BaseResult.Success(dao.getAll().map { it.toDomain() })
    } catch (e: CancellationException) {
        throw e // la corrutina se ha cancelado: dejamos que se pare
    } catch (e: Exception) {
        BaseResult.Error(NoteException.Unknown(e.message ?: "Error en la base de datos"))
    }

    override suspend fun getNote(id: Int): BaseResult<Note> = try {
        val entity = dao.getById(id)
        if (entity != null) {
            BaseResult.Success(entity.toDomain())
        } else {
            BaseResult.Error(NoteException.NotFound(id))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        BaseResult.Error(NoteException.Unknown(e.message ?: "Error en la base de datos"))
    }

    override suspend fun insert(note: Note): BaseResult<Note> = try {
        dao.insert(note.toEntity())
        BaseResult.Success(note)
    } catch (e: CancellationException) {
        throw e
    } catch (e: SQLiteConstraintException) {
        // La clave primaria (id) o el índice único (title) ya existen
        BaseResult.Error(NoteException.Duplicate())
    } catch (e: Exception) {
        BaseResult.Error(NoteException.Unknown(e.message ?: "Error en la base de datos"))
    }

    override suspend fun delete(id: Int): BaseResult<Unit> = try {
        val deletedRows = dao.deleteById(id)
        if (deletedRows > 0) {
            BaseResult.Success(Unit) // Unit: no hay ningún dato que devolver, solo "ha ido bien"
        } else {
            BaseResult.Error(NoteException.NotFound(id))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        BaseResult.Error(NoteException.Unknown(e.message ?: "Error en la base de datos"))
    }
}
