package com.example.notas.infrastructure.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.notas.infrastructure.local.dao.NoteDao
import com.example.notas.infrastructure.local.entity.NoteEntity

/**
 * BASE DE DATOS ROOM
 *
 * - entities: las tablas que tiene (solo "notes").
 * - version: hay que subirla si se cambia la estructura de una tabla.
 * - exportSchema = false: no guardamos el esquema en un fichero (no lo necesitamos aquí).
 *
 * Es abstracta: Room crea la clase real al compilar.
 */
@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {

    /** Room implementa esta función y nos da el DAO. */
    abstract fun noteDao(): NoteDao

    companion object {
        private const val DATABASE_NAME = "notes.db"

        /**
         * Crea la base de datos (el fichero notes.db dentro de la app).
         * Se llama UNA sola vez, desde AppContainer.
         */
        fun create(context: Context): NoteDatabase =
            Room.databaseBuilder(context, NoteDatabase::class.java, DATABASE_NAME).build()
    }
}
