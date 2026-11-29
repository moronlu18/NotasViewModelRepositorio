package com.example.notas.infrastructure.remote.mapper

import com.example.notas.domain.model.Note
import com.example.notas.infrastructure.remote.data.NoteDto

/**
 * MAPPER: traduce entre el DTO de la API y el modelo de dominio.
 *
 * Son "funciones de extensión": se usan como si fueran métodos de la clase,
 * por ejemplo  dto.toDomain()  o  note.toDto().
 */

/** De la API a nuestra app. */
fun NoteDto.toDomain(): Note = Note(
    id = id ?: 0,
    title = title,
    content = content
)

/** De nuestra app a la API. */
fun Note.toDto(): NoteDto = NoteDto(
    id = if (id == 0) null else id, // una nota nueva no lleva id
    title = title,
    content = content
)
