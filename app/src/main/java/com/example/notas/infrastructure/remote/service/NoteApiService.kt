package com.example.notas.infrastructure.remote.service

import com.example.notas.infrastructure.remote.data.NoteDto

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * SERVICIO DE LA API (Retrofit)
 *
 * Describe las peticiones HTTP que podemos hacer a la API de notas de Render.
 * Solo es una interfaz: Retrofit escribe el código que hace las peticiones por nosotros.
 *
 *   GET    /notes        -> lista de notas
 *   GET    /notes/{id}   -> una nota
 *   POST   /notes        -> crear una nota
 *   DELETE /notes/{id}   -> borrar una nota
 */
interface NoteApiService {

    @GET("notes")
    suspend fun getNotes(): List<NoteDto>

    // Response<> nos deja comprobar el código HTTP (por ejemplo 404 si la nota no existe)
    @GET("notes/{id}")
    suspend fun getNoteById(@Path("id") id: Int): Response<NoteDto>

    // @Body: el objeto se envía como JSON en el cuerpo de la petición.
    // Response<> para poder leer el error 409 (ID o título repetido) que envía el servidor
    @POST("notes")
    suspend fun addNote(@Body note: NoteDto): Response<NoteDto>

    // El servidor responde 204 (sin cuerpo) si la borra, o 404 si no existe.
    // Response<Unit>: no esperamos ningún dato, solo el código HTTP
    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Int): Response<Unit>
}
