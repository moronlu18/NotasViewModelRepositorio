package com.example.notas.ui.notes.list

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.notas.ui.base.state.ProgressState
import com.example.notas.ui.base.mapper.toStringRes
import com.example.notas.ui.base.screen.LoadingUi
import com.example.notas.ui.base.screen.NoDataScreen

/**
 * PANTALLA LISTAR (stateful)
 *
 * Conecta el ViewModel con la parte visual:
 * - lee el estado del ViewModel,
 * - recibe dos lambdas de navegación que le pasa el NavHost,
 * - y conecta las acciones de borrar con las funciones del ViewModel.
 *
 * @param onNoteClick se llama con el id de la nota pulsada (para ir a Detalle).
 * @param onAddClick se llama al pulsar el botón FAB (para ir a Añadir).
 */
@Composable
fun ListNoteScreen(
    onNoteClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    // viewModel(): Android crea el ViewModel con la factoría la primera vez
    // y después devuelve siempre el mismo (también al girar el móvil)
    viewModel: ListNoteViewModel = viewModel(factory = AppContainer.listNoteViewModelFactory)
) {
    // Se ejecuta al entrar en la pantalla (también al volver de Añadir/Detalle)
    LaunchedEffect(Unit) {
        viewModel.loadNotes()
    }

    // ACCIONES: navegación que nos pasa el NavHost y borrado que hace el ViewModel
    val uiActions = ListNoteActions(
        onNoteClick = onNoteClick,
        onAddClick = onAddClick,
        onNoteLongClick = viewModel::askDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onDismissDelete = viewModel::cancelDelete
    )

    ListNoteContent(
        uiState = viewModel.uiState,
        uiActions = uiActions
    )
}

/**
 * PANTALLA LISTAR (stateless)
 *
 * Solo dibuja: recibe el estado (uiState) y las acciones (uiActions).
 * Al no depender del ViewModel se puede ver en la Preview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListNoteContent(
    uiState: ListNoteUiState,
    uiActions: ListNoteActions
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.list_title)) }) },
        // Botón flotante (FAB) para ir a la pantalla Añadir
        floatingActionButton = {
            FloatingActionButton(onClick = uiActions.onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_note))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Según el estado se dibuja una cosa u otra
            when {
                uiState.progress == ProgressState.IsLoading -> LoadingUi()
                // Error del repositorio: lo traducimos a un texto de strings.xml
                uiState.error != null -> Text(
                    text = stringResource(uiState.error.toStringRes()),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
                uiState.noData -> NoDataScreen()
                else -> LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                    // "key" ayuda a Compose a identificar cada fila por el id de la nota
                    items(uiState.notes, key = { it.id }) { note ->
                        NoteItem(
                            note = note,
                            onClick = { uiActions.onNoteClick(note.id) },
                            onLongClick = { uiActions.onNoteLongClick(note) }
                        )
                    }
                }
            }
        }
    }

    // Si hay una nota pendiente de borrar, pedimos confirmación
    uiState.noteToDelete?.let { note ->
        DeleteNoteDialog(
            note = note,
            onConfirm = uiActions.onConfirmDelete,
            onDismiss = uiActions.onDismissDelete
        )
    }
}

/**
 * CUADRO DE DIÁLOGO para confirmar el borrado.
 *
 * No decide nada: solo avisa con onConfirm (Borrar) u onDismiss
 * (Cancelar, botón atrás o pulsar fuera del diálogo).
 */
@Composable
fun DeleteNoteDialog(note: Note, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Text(stringResource(R.string.delete_message, note.title)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/**
 * Una fila de la lista: una tarjeta con el título y el contenido de la nota.
 * combinedClickable distingue la pulsación normal (onClick) de la larga (onLongClick).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteItem(note: Note, onClick: () -> Unit, onLongClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .combinedClickable(
                onClick = onClick,         // pulsación normal -> ir a Detalle
                onLongClick = onLongClick  // pulsación larga -> preguntar si borrar
            )
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleMedium)
            Text(note.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// Acciones vacías para las Preview (en la Preview no se navega ni se borra)
private val previewActions = ListNoteActions(
    onNoteClick = {}, onAddClick = {},
    onNoteLongClick = {}, onConfirmDelete = {}, onDismissDelete = {}
)

@Preview(showBackground = true)
@Composable
fun ListNoteContentPreview() {
    MaterialTheme {
        ListNoteContent(
            uiState = ListNoteUiState(
                notes = listOf(
                    Note(1, "Primera nota", "Hola"),
                    Note(2, "Compra", "Leche y pan")
                )
            ),
            uiActions = previewActions
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListNoteNoDataPreview() {
    MaterialTheme {
        ListNoteContent(
            uiState = ListNoteUiState(noData = true),
            uiActions = previewActions
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListNoteDeleteDialogPreview() {
    MaterialTheme {
        val note = Note(1, "Primera nota", "Hola")
        ListNoteContent(
            uiState = ListNoteUiState(notes = listOf(note), noteToDelete = note),
            uiActions = previewActions
        )
    }
}
