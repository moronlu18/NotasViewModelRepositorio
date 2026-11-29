package com.example.notas.ui.notes.list

import com.example.notas.domain.model.Note

/**
 * ACCIONES DE LA PANTALLA LISTAR
 *
 * Lo que pasa al pulsar en la pantalla.
 *
 * Navegación (las pasa el NavHost):
 * - onNoteClick: se pulsa una nota -> ir a Detalle con su id.
 * - onAddClick: se pulsa el FAB -> ir a Añadir.
 *
 * Borrar (las resuelve el ViewModel):
 * - onNoteLongClick: pulsación larga sobre una nota -> se pide confirmación.
 * - onConfirmDelete: se pulsa "Borrar" en el cuadro de diálogo -> se borra la nota.
 * - onDismissDelete: se pulsa "Cancelar" o fuera del diálogo -> no se borra nada.
 */
data class ListNoteActions(
    val onNoteClick: (Int) -> Unit,
    val onAddClick: () -> Unit,
    val onNoteLongClick: (Note) -> Unit,
    val onConfirmDelete: () -> Unit,
    val onDismissDelete: () -> Unit
)
