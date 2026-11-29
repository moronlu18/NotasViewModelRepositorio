package com.example.notas.infrastructure.local.mapper

import com.example.notas.domain.model.Note
import com.example.notas.infrastructure.local.entity.NoteEntity

/**
 * MAPPER: traduce entre la tabla de Room (NoteEntity) y el modelo de dominio (Note).
 * Se usan como si fueran métodos:  entity.toDomain()  o  note.toEntity().
 */

/** De la base de datos a nuestra app. */
fun NoteEntity.toDomain(): Note = Note(id = id, title = title, content = content)

/** De nuestra app a la base de datos. */
fun Note.toEntity(): NoteEntity = NoteEntity(id = id, title = title, content = content)
