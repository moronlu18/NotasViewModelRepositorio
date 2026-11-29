package com.example.notas.ui.notes.list

import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.ui.base.state.ProgressState

/**
 * ESTADO DE LA PANTALLA LISTAR
 *
 * Data class con todo lo que necesita la pantalla para dibujarse.
 * El ViewModel crea estados nuevos con copy(...).
 *
 * @param progress IsLoading mientras se piden las notas, None cuando ya han llegado.
 * @param notes las notas que se muestran.
 * @param noData true si el repositorio no tiene ninguna nota -> se muestra NoDataScreen.
 * @param error error del dominio si ha fallado la carga o el borrado (null = sin error).
 *              La pantalla lo convierte en texto con error.toStringRes().
 * @param noteToDelete nota que el usuario quiere borrar (pulsación larga).
 *              Si no es null se muestra el cuadro de diálogo de confirmación.
 */
data class ListNoteUiState(
    val progress: ProgressState = ProgressState.None,
    val notes: List<Note> = emptyList(),
    val noData: Boolean = false,
    val error: NoteException? = null,
    val noteToDelete: Note? = null
)
