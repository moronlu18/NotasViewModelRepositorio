package com.example.notas.domain.error

/**
 * ERRORES DE VALIDACIÓN DE UNA NOTA
 *
 * Los devuelve NoteValidator. Están en el DOMINIO, así que son Kotlin puro:
 * no llevan el texto (R.string) que se muestra en pantalla.
 * Esa traducción la hace la UI en ui/base/mapper/ErrorMapper.kt.
 *
 * None significa "no hay error".
 */
sealed class NoteError {

    data object None : NoteError()

    // Errores del campo ID
    data object IdEmpty : NoteError()
    data object IdNotValid : NoteError()
    data object IdDuplicate : NoteError()

    // Errores del campo Título
    data object TitleEmpty : NoteError()
    data object TitleDuplicate : NoteError()

    /** true si es un error de verdad (cualquier cosa menos None). */
    fun isError() = this != None
}
