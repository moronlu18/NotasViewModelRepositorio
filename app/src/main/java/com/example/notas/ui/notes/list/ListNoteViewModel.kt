package com.example.notas.ui.notes.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.domain.model.Note
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import com.example.notas.ui.base.state.ProgressState
import kotlinx.coroutines.launch

/**
 * VIEWMODEL DE LA PANTALLA LISTAR
 *
 * Pide las notas al repositorio, recoge el BaseResult que devuelve
 * y lo convierte en un ListNoteUiState para la pantalla.
 * El estado vive aquí y no en el composable, así la pantalla solo se encarga de dibujar.
 */
class ListNoteViewModel(private val repository: NoteRepository) : ViewModel() {

    // Estado que observa la pantalla. "private set": solo el ViewModel puede cambiarlo
    var uiState by mutableStateOf(ListNoteUiState())
        private set

    /**
     * Pide las notas al repositorio.
     * Se llama cada vez que se muestra la pantalla, para ver las notas recién añadidas.
     */
    fun loadNotes() {
        viewModelScope.launch {
            // 1) Empezamos a cargar: copy cambia solo progress y error
            uiState = uiState.copy(progress = ProgressState.IsLoading, error = null)

            // 2) Recogemos el BaseResult y decidimos el nuevo estado según sea Success o Error
            uiState = when (val result = repository.getNotes()) {
                is BaseResult.Success -> uiState.copy(
                    progress = ProgressState.None,
                    notes = result.data,
                    noData = result.data.isEmpty() // lista vacía -> NoDataScreen
                )
                is BaseResult.Error -> uiState.copy(
                    progress = ProgressState.None,
                    error = result.exception // error del dominio (NoteException)
                )
            }
        }
    }

    /** Pulsación larga: guardamos la nota en el estado y la pantalla muestra el diálogo. */
    fun askDelete(note: Note) {
        uiState = uiState.copy(noteToDelete = note)
    }

    /** El usuario cancela: quitamos la nota del estado y el diálogo desaparece. */
    fun cancelDelete() {
        uiState = uiState.copy(noteToDelete = null)
    }

    /** El usuario confirma: borramos la nota y, si va bien, volvemos a cargar la lista. */
    fun confirmDelete() {
        val note = uiState.noteToDelete ?: return
        viewModelScope.launch {
            // Cerramos el diálogo y mostramos "Cargando" mientras se borra
            uiState = uiState.copy(noteToDelete = null, progress = ProgressState.IsLoading, error = null)

            when (val result = repository.delete(note.id)) {
                is BaseResult.Success -> loadNotes() // pedimos la lista ya sin la nota
                is BaseResult.Error -> uiState = uiState.copy(
                    progress = ProgressState.None,
                    error = result.exception
                )
            }
        }
    }
}
