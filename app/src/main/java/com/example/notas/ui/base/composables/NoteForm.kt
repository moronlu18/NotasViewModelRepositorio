package com.example.notas.ui.base.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.notas.R
import com.example.notas.domain.error.NoteError
import com.example.notas.ui.base.mapper.toStringRes

/**
 * FORMULARIO DE NOTA (stateless)
 *
 * Lo usa la pantalla Añadir: campos ID, Título y Contenido y un botón Guardar.
 * No guarda nada: todo le llega por parámetros.
 * Si idError o titleError son un error (isError()), se pinta el campo en rojo
 * y debajo el texto del error (stringResource(error.toStringRes())).
 */
@Composable
fun NoteForm(
    id: String,
    title: String,
    content: String,
    idError: NoteError,
    titleError: NoteError,
    onIdChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null // error al guardar (por ejemplo, sin conexión)
) {
    Column(modifier.padding(16.dp)) {
        OutlinedTextField(
            value = id,
            onValueChange = onIdChange,
            label = { Text(stringResource(R.string.id)) },
            isError = idError.isError(),
            singleLine = true,
            // Teclado numérico, porque el ID es un número
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        ErrorText(idError)

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.title)) },
            isError = titleError.isError(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        ErrorText(titleError)

        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            label = { Text(stringResource(R.string.content)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(top = 8.dp)
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Button(
            onClick = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

/** Muestra el texto del error solo si hay error. */
@Composable
private fun ErrorText(error: NoteError) {
    if (error.isError()) {
        Text(
            text = stringResource(error.toStringRes()),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NoteFormPreview() {
    MaterialTheme {
        NoteForm(
            id = "4",
            title = "Compra",
            content = "Leche y pan",
            idError = NoteError.None,
            titleError = NoteError.TitleDuplicate,
            onIdChange = {},
            onTitleChange = {},
            onContentChange = {},
            onSaveClick = {}
        )
    }
}
