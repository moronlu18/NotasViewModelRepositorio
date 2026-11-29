package com.example.notas.ui.notes.add

/**
 * ACCIONES DE LA PANTALLA AÑADIR
 *
 * Agrupa lo que pasa al pulsar los botones:
 * - onSaveClick: botón Guardar (valida y guarda; al quedar saved = true se vuelve a Listar).
 * - onBack: flecha de la barra superior (vuelve a Listar sin guardar).
 *
 * Se crea en AddNoteScreen, que es quien conoce el ViewModel y la navegación.
 */
data class AddNoteActions(
    val onSaveClick: () -> Unit,
    val onBack: () -> Unit
)
