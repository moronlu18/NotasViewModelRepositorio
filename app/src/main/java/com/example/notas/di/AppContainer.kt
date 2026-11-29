package com.example.notas.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.notas.domain.repository.NoteRepository
import com.example.notas.domain.validator.NoteValidator
import com.example.notas.infrastructure.local.NoteDatabase
import com.example.notas.infrastructure.local.repository.NoteRepositoryRoom
import com.example.notas.infrastructure.memory.repository.InMemoryRepository
import com.example.notas.infrastructure.remote.repository.NoteRepositoryRemote
import com.example.notas.infrastructure.remote.service.NoteApiService
import com.example.notas.infrastructure.remote.service.RetrofitClient
import com.example.notas.ui.notes.add.AddNoteViewModel
import com.example.notas.ui.notes.detail.DetailNoteViewModel
import com.example.notas.ui.notes.list.ListNoteViewModel

/**
 * CONTENEDOR DE DEPENDENCIAS "A MANO"
 *
 * Es el único sitio de la app donde se crean Retrofit, la base de datos,
 * el repositorio, el validador y las factorías de los ViewModels, y donde se conectan entre sí:
 *   Retrofit  -> NoteApiService -> NoteRepositoryRemote
 *   Room      -> NoteDao        -> NoteRepositoryRoom
 *   repositorio + validador     -> factorías -> ViewModels
 *
 * Cada pantalla pide su ViewModel con viewModel(factory = AppContainer.xxxFactory).
 * Es lo que más adelante hará Hilt por nosotros.
 */
object AppContainer {

    // De dónde pueden salir las notas
    enum class DataSource { MEMORY, DATABASE, REMOTE }

    // Cambia esta constante para elegir el origen de datos:
    //    MEMORY   -> lista en memoria (InMemoryRepository)
    //    DATABASE -> base de datos Room del móvil (NoteRepositoryRoom)
    //    REMOTE   -> API publicada en Render (NoteRepositoryRemote)
    private val DATA_SOURCE = DataSource.MEMORY

    // Room necesita un Context para crear el fichero de la base de datos.
    // Nos lo da NotasApplication al arrancar la app, llamando a init().
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // "by lazy": cada objeto se crea la primera vez que se necesita, y solo una vez
    private val noteApi: NoteApiService by lazy { RetrofitClient.createApi() }

    private val database: NoteDatabase by lazy { NoteDatabase.create(appContext) }

    val repository: NoteRepository by lazy {
        when (DATA_SOURCE) {
            DataSource.MEMORY -> InMemoryRepository()
            DataSource.DATABASE -> NoteRepositoryRoom(database.noteDao())
            DataSource.REMOTE -> NoteRepositoryRemote(noteApi)
        }
    }

    val validator: NoteValidator by lazy { NoteValidator() }

    // ---------- FACTORÍAS DE LOS VIEWMODELS ----------
    // Nuestros ViewModels reciben parámetros (el repositorio, el validador...), así que
    // Android no sabe crearlos solo: la factoría le dice CÓMO hacerlo.
    //
    // Las pantallas las usan con viewModel(factory = ...). Así Android crea el ViewModel
    // una sola vez y lo GUARDA: al girar el móvil devuelve el mismo, con su estado intacto.
    // (Si lo creáramos con ListNoteViewModel(...) se crearía uno nuevo y se perdería el estado.)

    val listNoteViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { ListNoteViewModel(repository) }
    }

    val addNoteViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AddNoteViewModel(repository, validator) }
    }

    val detailNoteViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { DetailNoteViewModel(repository) }
    }
}
