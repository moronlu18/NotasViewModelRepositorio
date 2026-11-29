package com.example.notas.ui.notes.detail

import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.ui.base.state.ProgressState

/**
 * ESTADO DE LA PANTALLA DETALLE
 *
 * Es una data class: todo el estado de la pantalla está junto en un solo objeto.
 * El ViewModel nunca lo modifica "por partes": crea uno nuevo con copy(...).
 *
 * @param progress si se está cargando la nota o no.
 * @param note la nota que se muestra (null mientras no se ha cargado).
 * @param error error del dominio del BaseResult.Error (NotFound, Network...).
 */
data class DetailNoteUiState(
    val progress: ProgressState = ProgressState.None,
    val note: Note? = null,
    val error: NoteException? = null
)
