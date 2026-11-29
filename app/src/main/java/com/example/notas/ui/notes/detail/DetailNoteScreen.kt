package com.example.notas.ui.notes.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.unit.dp
import com.example.notas.R
import com.example.notas.di.AppContainer
import com.example.notas.domain.model.Note
import com.example.notas.ui.base.composables.BackTopBar
import com.example.notas.ui.base.state.ProgressState
import com.example.notas.ui.base.mapper.toStringRes
import com.example.notas.ui.base.screen.LoadingUi

/**
 * PANTALLA DETALLE (stateful)
 *
 * Muestra una nota SIN poder modificarla: usa Text en lugar de OutlinedTextField
 * y no tiene botón Guardar.
 *
 * @param noteId id de la nota. Llega desde el NavHost (ruta "detail/{id}").
 * @param onNavigateBack vuelve a la pantalla Listar.
 */
@Composable
fun DetailNoteScreen(
    noteId: Int,
    onNavigateBack: () -> Unit,
    // viewModel(): Android crea el ViewModel con la factoría la primera vez
    // y después devuelve siempre el mismo (también al girar el móvil)
    viewModel: DetailNoteViewModel = viewModel(factory = AppContainer.detailNoteViewModelFactory)
) {
    // Al entrar en la pantalla (o si cambia el id) pedimos la nota
    LaunchedEffect(noteId) {
        viewModel.loadNote(noteId)
    }

    // ACCIONES: navegación que nos pasa el NavHost
    val uiActions = DetailNoteActions(onBack = onNavigateBack)

    DetailNoteContent(
        uiState = viewModel.uiState,
        uiActions = uiActions
    )
}

/**
 * PANTALLA DETALLE (stateless): decide qué dibujar según el estado.
 * Recibe solo uiState y uiActions.
 */
@Composable
fun DetailNoteContent(
    uiState: DetailNoteUiState,
    uiActions: DetailNoteActions
) {
    Scaffold(
        topBar = { BackTopBar(stringResource(R.string.detail_title), uiActions.onBack) }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.progress == ProgressState.IsLoading -> LoadingUi()
                // Si el repositorio devolvió BaseResult.Error mostramos su texto
                uiState.error != null -> Text(
                    text = stringResource(uiState.error.toStringRes()),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
                uiState.note == null -> Text(
                    text = stringResource(R.string.note_not_found),
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> NoteDetail(uiState.note)
            }
        }
    }
}

/** Los datos de la nota en modo lectura. */
@Composable
fun NoteDetail(note: Note) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()) // por si el contenido es largo
        ) {
            Text(
                text = "${stringResource(R.string.id)}: ${note.id}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = note.title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailNoteContentPreview() {
    MaterialTheme {
        DetailNoteContent(
            uiState = DetailNoteUiState(note = Note(2, "Compra", "Leche, pan y huevos")),
            uiActions = DetailNoteActions(onBack = {})
        )
    }
}
