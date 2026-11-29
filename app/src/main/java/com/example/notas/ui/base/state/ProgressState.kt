package com.example.notas.ui.base.state

/**
 * ESTADO DE PROGRESO
 *
 * Indica si la pantalla está esperando datos (IsLoading) o no (None).
 * Es una "sealed class": solo existen estos dos valores posibles,
 * así el "when" de la pantalla sabe que no se le escapa ningún caso.
 */
sealed class ProgressState {
    data object IsLoading : ProgressState()
    data object None : ProgressState()
}
