package com.example.notas.ui.notes.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.domain.error.NoteError
import com.example.notas.domain.error.NoteException
import com.example.notas.domain.model.Note
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.result.BaseResult
import com.example.notas.domain.validator.NoteValidator
import com.example.notas.ui.base.state.ProgressState
import kotlinx.coroutines.launch

/**
 * VIEWMODEL DE LA PANTALLA AÑADIR
 *
 * Guarda lo que escribe el usuario en un AddNoteUiState y, al pulsar Guardar:
 * 1. pide al repositorio las notas que ya existen,
 * 2. usa NoteValidator (dominio) para comprobar que el ID y el título no estén repetidos,
 * 3. si todo es correcto, inserta la nota y pone saved = true.
 *
 * El repositorio devuelve siempre un BaseResult, que se recoge con "when".
 * El ViewModel NO navega: solo cambia el estado. La pantalla ve saved = true y vuelve atrás.
 */
class AddNoteViewModel(
    private val repository: NoteRepository,
    private val validator: NoteValidator
) : ViewModel() {

    var uiState by mutableStateOf(AddNoteUiState())
        private set

    // Eventos que llegan desde la pantalla cuando el usuario escribe.
    // Al escribir en un campo borramos su error.
    fun onIdChange(newId: String) {
        uiState = uiState.copy(id = newId, idError = NoteError.None, saveError = null)
    }

    fun onTitleChange(newTitle: String) {
        uiState = uiState.copy(title = newTitle, titleError = NoteError.None, saveError = null)
    }

    fun onContentChange(newContent: String) {
        uiState = uiState.copy(content = newContent)
    }

    /** Valida y guarda la nota. Si todo va bien, el estado pasa a saved = true. */
    fun saveNote() {
        viewModelScope.launch {
            uiState = uiState.copy(progress = ProgressState.IsLoading, saveError = null)

            // 1) Notas que ya existen, para buscar duplicados
            val notes = when (val result = repository.getNotes()) {
                is BaseResult.Success -> result.data
                is BaseResult.Error -> {
                    showSaveError(result.exception)
                    return@launch // sin la lista no podemos validar
                }
            }

            // 2) Validamos con NoteValidator
            val idError = validator.validateId(uiState.id, notes)
            val titleError = validator.validateTitle(uiState.title, notes)

            if (idError.isError() || titleError.isError()) {
                // Hay errores: los guardamos en el estado y NO insertamos
                uiState = uiState.copy(
                    idError = idError,
                    titleError = titleError,
                    progress = ProgressState.None
                )
                return@launch
            }

            // 3) Insertamos y recogemos el BaseResult
            val note = Note(
                id = uiState.id.trim().toInt(), // el validador ya comprobó que es un número
                title = uiState.title.trim(),
                content = uiState.content.trim()
            )
            uiState = when (val result = repository.insert(note)) {
                is BaseResult.Success -> uiState.copy(progress = ProgressState.None, saved = true)
                is BaseResult.Error -> uiState.copy(progress = ProgressState.None, saveError = result.exception)
            }
        }
    }

    /** Nos quedamos en la pantalla y guardamos el error del BaseResult.Error. */
    private fun showSaveError(exception: NoteException) {
        uiState = uiState.copy(progress = ProgressState.None, saveError = exception)
    }
}
