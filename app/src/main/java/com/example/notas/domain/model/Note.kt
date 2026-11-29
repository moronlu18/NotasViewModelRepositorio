package com.example.notas.domain.model

/**
 * Entidad del DOMINIO: es la información que se guarda o se obtiene
 * de la infraestructura pero no sabe nada de Room, ni de Jetpack Compose,
 * ni de Firebase.
 * NO PUEDE HABER imports de ninguna otra capa
 */
data class Note(
    val id: Int,
    val title: String,
    val content: String
)