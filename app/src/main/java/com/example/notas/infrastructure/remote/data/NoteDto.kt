package com.example.notas.infrastructure.remote.data

import com.google.gson.annotations.SerializedName

/**
 * DTO (Data Transfer Object)
 *
 * Es la forma EXACTA que tiene una nota en el JSON que envía la API:
 *   { "id": 1, "title": "Compra", "content": "Leche y pan" }
 *
 * Gson convierte automáticamente ese JSON en un objeto NoteDto (y al revés).
 * @SerializedName indica el nombre del campo en el JSON.
 *
 * ¿Por qué no usar directamente Note? Porque si mañana la API cambia el nombre
 * de un campo, solo tocamos el DTO y el mapper; el resto de la app no se entera.
 */
data class NoteDto(
    @SerializedName("id") val id: Int? = null, // null al crear: el id lo pone el servidor
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String
)
