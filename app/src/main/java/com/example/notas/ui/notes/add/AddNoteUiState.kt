package com.example.notas.ui.notes.add

import com.example.notas.domain.error.NoteError
import com.example.notas.domain.error.NoteException
import com.example.notas.ui.base.state.ProgressState

/**
 * ESTADO DE LA PANTALLA AÑADIR
 *
 * Data class con lo que escribe el usuario y los errores de cada campo.
 * El id se guarda como String porque es lo que devuelve el TextField;
 * el NoteValidator comprueba después que sea un número válido.
 *
 * @param saveError error del repositorio al guardar (sin conexión, duplicado...).
 * @param saved true cuando la nota se ha guardado. La pantalla lo observa y
 *              vuelve a Listar: así el ViewModel no necesita saber nada de navegación.
 */
data class AddNoteUiState(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val idError: NoteError = NoteError.None,
    val titleError: NoteError = NoteError.None,
    val progress: ProgressState = ProgressState.None,
    val saveError: NoteException? = null,
    val saved: Boolean = false
)
