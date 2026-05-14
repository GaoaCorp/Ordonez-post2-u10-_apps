package com.example.myapp

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

/**
 * Activity principal que decide que pantalla mostrar segun el valor
 * del feature flag obtenido desde Firebase Remote Config.
 */
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Decision basada en feature flag remoto
        if (viewModel.isNewHomeEnabled) {
            setContentView(R.layout.activity_main_new)
        } else {
            setContentView(R.layout.activity_main)
        }
    }
}
