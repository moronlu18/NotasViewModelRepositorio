package com.example.notas.infrastructure.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.notas.infrastructure.local.entity.NoteEntity

/**
 * DAO (Data Access Object): las CONSULTAS a la tabla "notes".
 *
 * Solo es una interfaz: Room genera el código SQL por nosotros al compilar (con KSP).
 * Las funciones son "suspend": Room las ejecuta fuera del hilo principal.
 */
@Dao
interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY id")
    suspend fun getAll(): List<NoteEntity>

    // Devuelve null si no hay ninguna nota con ese id
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Int): NoteEntity?

    // ABORT: si el id o el título ya existen, Room lanza SQLiteConstraintException
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: NoteEntity)

    // Devuelve cuántas filas se han borrado: 0 si no había ninguna nota con ese id
    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Int): Int
}
