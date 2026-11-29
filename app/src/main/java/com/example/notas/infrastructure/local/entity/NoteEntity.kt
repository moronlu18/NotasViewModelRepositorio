package com.example.notas.infrastructure.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * ENTIDAD DE ROOM: la TABLA "notes" de la base de datos
 *
 * Es distinta de Note (dominio) para que el dominio no dependa de Room.
 * El NoteEntityMapper convierte una en otra.
 *
 * - @PrimaryKey: el id es la clave primaria -> no puede haber dos notas con el mismo id.
 *   No es autoGenerate porque el id lo escribe el usuario en la pantalla Añadir.
 * - Index(unique = true) sobre title: tampoco puede haber dos notas con el mismo título.
 * - collate = NOCASE: al comparar títulos no se distinguen mayúsculas ("Compra" = "compra").
 */
@Entity(
    tableName = "notes",
    indices = [Index(value = ["title"], unique = true)]
)
data class NoteEntity(
    @PrimaryKey
    val id: Int,

    @ColumnInfo(name = "title", collate = ColumnInfo.NOCASE)
    val title: String,

    @ColumnInfo(name = "content")
    val content: String
)
