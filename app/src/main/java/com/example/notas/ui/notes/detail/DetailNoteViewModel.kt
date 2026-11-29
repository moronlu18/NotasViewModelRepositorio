package com.example.notas.ui.notes.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import com.example.notas.ui.base.state.ProgressState
import kotlinx.coroutines.launch

/**
 * VIEWMODEL DE LA PANTALLA DETALLE
 *
 * Carga una nota por su id (llega por la ruta "detail/{id}") para mostrarla.
 * Es de SOLO LECTURA: no tiene funciones para modificar la nota.
 */
class DetailNoteViewModel(private val repository: NoteRepository) : ViewModel() {

    // Todo el estado en un único objeto. "private set": solo el ViewModel lo cambia
    var uiState by mutableStateOf(DetailNoteUiState())
        private set

    /** Pide al repositorio la nota con ese id y recoge el BaseResult. */
    fun loadNote(id: Int) {
        viewModelScope.launch {
            // copy: creamos un estado nuevo cambiando solo lo que nos interesa
            uiState = uiState.copy(progress = ProgressState.IsLoading, note = null, error = null)

            uiState = when (val result = repository.getNote(id)) {
                is BaseResult.Success -> uiState.copy(
                    progress = ProgressState.None,
                    note = result.data
                )
                is BaseResult.Error -> uiState.copy(
                    progress = ProgressState.None,
                    error = result.exception // NotFound, Network...
                )
            }
        }
    }
}
