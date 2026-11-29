package com.example.notas.ui.notes.add

/**
 * EVENTOS DE LA PANTALLA AÑADIR
 *
 * Agrupa en un solo objeto las funciones del ViewModel que se llaman cuando
 * el usuario escribe en el formulario. Así AddNoteContent recibe un único
 * parámetro (uiEvents) en lugar de una lambda por cada campo.
 *
 * Se crea en AddNoteScreen a partir del AddNoteViewModel.
 */
data class AddNoteEvents(
    val onIdChange: (String) -> Unit,
    val onTitleChange: (String) -> Unit,
    val onContentChange: (String) -> Unit
)
