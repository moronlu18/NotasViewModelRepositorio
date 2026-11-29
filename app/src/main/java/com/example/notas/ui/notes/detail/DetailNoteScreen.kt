package com.example.notas.ui.notes.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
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
import com.example.notas.domain.error.NoteException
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
 * Recibe solo uiState y uiActions (y un modifier, como todo composable sin estado).
 */
@Composable
fun DetailNoteContent(
    uiState: DetailNoteUiState,
    uiActions: DetailNoteActions,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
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
                // (si la nota no existe, llega aquí como NoteException.NotFound)
                uiState.error != null -> Text(
                    text = stringResource(uiState.error.toStringRes()),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
                // Protección: con el ViewModel actual no se llega aquí, porque al terminar
                // de cargar siempre hay nota o error. Solo pasaría con un estado mal construido.
                uiState.note == null -> Text(
                    text = stringResource(R.string.note_not_found),
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> NoteDetail(
                    note = uiState.note,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

/**
 * Los datos de la nota en modo lectura.
 *
 * @param scrollState posición del scroll. Es estado visual elevado (state hoisting):
 *        por defecto lo crea el propio composable con rememberScrollState(), pero quien
 *        lo llama puede pasar el suyo (por ejemplo, para volver arriba desde fuera).
 */
@Composable
fun NoteDetail(
    note: Note,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState()
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier
                .padding(16.dp)
                .verticalScroll(scrollState) // por si el contenido es largo
        ) {
            Text(
                // Texto con formato en strings.xml: "ID: %1$d" (se puede traducir entero)
                text = stringResource(R.string.note_id, note.id),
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

// Al ser DetailNoteContent un composable sin estado, se puede previsualizar
// cualquier situación sin ViewModel: nota cargada, cargando y error.

@Preview(showBackground = true, name = "Nota cargada")
@Composable
fun DetailNoteContentPreview() {
    MaterialTheme {
        DetailNoteContent(
            uiState = DetailNoteUiState(note = Note(2, "Compra", "Leche, pan y huevos")),
            uiActions = DetailNoteActions(onBack = {})
        )
    }
}

@Preview(showBackground = true, name = "Cargando")
@Composable
fun DetailNoteContentLoadingPreview() {
    MaterialTheme {
        DetailNoteContent(
            uiState = DetailNoteUiState(progress = ProgressState.IsLoading),
            uiActions = DetailNoteActions(onBack = {})
        )
    }
}

@Preview(showBackground = true, name = "Error: la nota no existe")
@Composable
fun DetailNoteContentErrorPreview() {
    MaterialTheme {
        DetailNoteContent(
            uiState = DetailNoteUiState(error = NoteException.NotFound(7)),
            uiActions = DetailNoteActions(onBack = {})
        )
    }
}
