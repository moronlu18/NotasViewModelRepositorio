package com.example.notas.infrastructure.remote.repository

import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import com.example.notas.infrastructure.remote.mapper.toDomain
import com.example.notas.infrastructure.remote.mapper.toDto
import com.example.notas.infrastructure.remote.service.NoteApiService
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/**
 * REPOSITORIO REMOTO (Retrofit)
 *
 * Implementa la MISMA interfaz que InMemoryRepository, pero pide los datos a la API de Render.
 *
 * Cada función devuelve BaseResult.Success con el dato o BaseResult.Error con un
 * error del DOMINIO (NoteException). Los detalles de Retrofit y HTTP (IOException,
 * códigos 404, 409...) se quedan aquí dentro: el resto de la app no los ve.
 *
 * OJO: CancellationException se vuelve a lanzar. Es la forma en que Kotlin cancela
 * una corrutina (por ejemplo, al salir de la pantalla a mitad de una petición);
 * si la capturásemos, la corrutina seguiría y devolvería un error que no es real.
 */
class NoteRepositoryRemote(private val api: NoteApiService) : NoteRepository {

    override suspend fun getNotes(): BaseResult<List<Note>> = try {
        BaseResult.Success(api.getNotes().map { it.toDomain() }) // cada DTO -> Note
    } catch (e: CancellationException) {
        throw e // la corrutina se ha cancelado: dejamos que se pare
    } catch (e: Exception) {
        BaseResult.Error(e.toNoteException())
    }

    override suspend fun getNote(id: Int): BaseResult<Note> = try {
        val response = api.getNoteById(id)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            BaseResult.Success(body.toDomain())
        } else {
            BaseResult.Error(response.toNoteException(id))
        }
    } catch (e: CancellationException) {
        throw e // la corrutina se ha cancelado: dejamos que se pare
    } catch (e: Exception) {
        BaseResult.Error(e.toNoteException())
    }

    override suspend fun insert(note: Note): BaseResult<Note> = try {
        val response = api.addNote(note.toDto())
        val body = response.body()
        if (response.isSuccessful && body != null) {
            BaseResult.Success(body.toDomain()) // la nota tal y como la ha guardado el servidor
        } else {
            BaseResult.Error(response.toNoteException(note.id))
        }
    } catch (e: CancellationException) {
        throw e // la corrutina se ha cancelado: dejamos que se pare
    } catch (e: Exception) {
        BaseResult.Error(e.toNoteException())
    }

    override suspend fun delete(id: Int): BaseResult<Unit> = try {
        val response = api.deleteNote(id)
        if (response.isSuccessful) {
            BaseResult.Success(Unit) // Unit: no hay ningún dato que devolver, solo "ha ido bien"
        } else {
            BaseResult.Error(response.toNoteException(id)) // 404 -> NotFound
        }
    } catch (e: CancellationException) {
        throw e // la corrutina se ha cancelado: dejamos que se pare
    } catch (e: Exception) {
        BaseResult.Error(e.toNoteException())
    }

    /** Traduce el código HTTP de una respuesta fallida a un error del dominio. */
    private fun Response<*>.toNoteException(id: Int): NoteException = when (code()) {
        404 -> NoteException.NotFound(id)
        409 -> NoteException.Duplicate()
        else -> NoteException.Unknown("Error HTTP ${code()}")
    }

    /** Traduce una excepción de Retrofit/red a un error del dominio. */
    private fun Exception.toNoteException(): NoteException = when (this) {
        is IOException -> NoteException.Network() // sin Internet, timeout...
        else -> NoteException.Unknown(message ?: "Error desconocido")
    }
}
