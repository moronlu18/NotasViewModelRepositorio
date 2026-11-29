package com.example.notas.domain.result

import com.example.notas.domain.error.NoteException

/**
 * RESULTADO DE UNA OPERACIÓN DEL REPOSITORIO
 *
 * Está en el DOMINIO porque la interfaz NoteRepository lo usa: las capas de fuera
 * (infraestructura y UI) dependen del dominio, nunca al revés.
 *
 * - Success(data): todo ha ido bien y "data" es el resultado (una lista, una nota...).
 * - Error(exception): algo ha fallado. La excepción es siempre un NoteException
 *   (error del dominio), así la UI sabe exactamente qué ha pasado.
 *
 * El ViewModel lo recoge con un "when":
 *
 *   when (val result = repository.getNotes()) {
 *       is BaseResult.Success -> ... result.data ...
 *       is BaseResult.Error   -> ... result.exception ...
 *   }
 *
 * <out T>: T es el tipo del dato (List<Note>, Note...). Error usa Nothing porque
 * no lleva dato, y gracias a "out" sirve como BaseResult de cualquier tipo.
 *
 * Las propiedades son "val": un resultado no se modifica después de crearlo.
 */
sealed class BaseResult<out T> {
    data class Success<T>(val data: T) : BaseResult<T>()
    data class Error(val exception: NoteException) : BaseResult<Nothing>()
}
