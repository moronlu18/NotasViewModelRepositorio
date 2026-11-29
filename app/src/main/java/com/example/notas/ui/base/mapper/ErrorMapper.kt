package com.example.notas.ui.base.mapper

import androidx.annotation.StringRes
import com.example.notas.R
import com.example.notas.domain.error.NoteError
import com.example.notas.domain.error.NoteException

/**
 * TRADUCCIÓN DE ERRORES DEL DOMINIO A TEXTOS DE PANTALLA
 *
 * El dominio no conoce R.string (es Kotlin puro). Es la UI quien decide
 * qué texto mostrar para cada error. En la pantalla se usa así:
 *
 *   Text(stringResource(error.toStringRes()))
 */

/** Errores de validación (debajo de cada campo del formulario). */
@StringRes
fun NoteError.toStringRes(): Int = when (this) {
    NoteError.None -> R.string.error_unknown // no se llega a mostrar: solo se pinta si isError()
    NoteError.IdEmpty -> R.string.error_id_empty
    NoteError.IdNotValid -> R.string.error_id_not_valid
    NoteError.IdDuplicate -> R.string.error_id_duplicate
    NoteError.TitleEmpty -> R.string.error_title_empty
    NoteError.TitleDuplicate -> R.string.error_title_duplicate
}

/** Errores que devuelven los repositorios dentro de BaseResult.Error. */
@StringRes
fun NoteException.toStringRes(): Int = when (this) {
    is NoteException.NotFound -> R.string.note_not_found
    is NoteException.Duplicate -> R.string.error_duplicate
    is NoteException.Network -> R.string.error_network
    is NoteException.Unknown -> R.string.error_unknown
}
