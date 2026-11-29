package com.example.notas.domain.validator

import com.example.notas.domain.error.NoteError
import com.example.notas.domain.model.Note

/**
 * VALIDADOR DE NOTAS (regla de negocio -> capa de DOMINIO)
 *
 * Contiene las reglas para poder añadir una nota:
 * - el ID es obligatorio, debe ser un número mayor que 0 y no puede repetirse,
 * - el título es obligatorio y no puede repetirse (sin distinguir mayúsculas).
 *
 * Recibe la lista de notas que ya existen para comprobar los duplicados.
 * No sabe nada de pantallas ni de repositorios: solo devuelve un NoteError.
 */
class NoteValidator {

    fun validateId(id: String, notes: List<Note>): NoteError {
        if (id.isBlank()) return NoteError.IdEmpty
        // toIntOrNull devuelve null si el texto no es un número
        val number = id.trim().toIntOrNull()
        if (number == null || number <= 0) return NoteError.IdNotValid
        if (notes.any { it.id == number }) return NoteError.IdDuplicate
        return NoteError.None
    }

    fun validateTitle(title: String, notes: List<Note>): NoteError {
        if (title.isBlank()) return NoteError.TitleEmpty
        val repeated = notes.any { it.title.trim().equals(title.trim(), ignoreCase = true) }
        if (repeated) return NoteError.TitleDuplicate
        return NoteError.None
    }
}
