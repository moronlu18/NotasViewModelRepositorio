package com.example.notas

import android.app.Application
import com.example.notas.di.AppContainer

/**
 * CLASE APPLICATION
 *
 * Android la crea UNA vez al arrancar la app, ANTES que cualquier Activity.
 * La usamos para darle a AppContainer el Context que necesita Room.
 *
 * Para que Android la use hay que declararla en el AndroidManifest:
 *   <application android:name=".NotasApplication" ...>
 */
class NotasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
