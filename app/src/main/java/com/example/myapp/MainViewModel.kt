package com.example.myapp

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings

/**
 * ViewModel principal que gestiona la lectura del feature flag
 * desde Firebase Remote Config para habilitar la nueva pantalla Home.
 */
class MainViewModel : ViewModel() {

    private val remoteConfig = Firebase.remoteConfig

    init {
        // Configuracion de intervalo minimo de fetch (1 hora en produccion)
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Valor por defecto: false (pantalla legacy)
        remoteConfig.setDefaultsAsync(
            mapOf(FLAG_NEW_HOME_SCREEN to false)
        )

        // Fetch y activacion del flag remoto
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Flag actualizado exitosamente desde Firebase
                }
            }
    }

    /**
     * Retorna true si el feature flag de la nueva pantalla esta activo.
     * Permite hacer rollout gradual sin publicar nueva version del APK.
     */
    val isNewHomeEnabled: Boolean
        get() = remoteConfig.getBoolean(FLAG_NEW_HOME_SCREEN)

    companion object {
        const val FLAG_NEW_HOME_SCREEN = "new_home_screen_enabled"
    }
}
