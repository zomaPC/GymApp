package com.example.gymprogress

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.launch
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.gymprogress.ui.theme.GymProgressTheme
import com.example.gymprogress.navigation.Navigation
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
class MainActivity : ComponentActivity() {

    // En MainActivity.kt
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // ViewModel para manejar el estado de carga (ejemplo)
        // val viewModel: MainViewModel by viewModels()
        // splashScreen.setKeepOnScreenCondition { viewModel.isInitializing.value }

        // O, si es solo un delay para que se vea la splash del XML y luego Compose toma el control:
        var keepSplashOnScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }

        lifecycleScope.launch { // Necesitas importar androidx.lifecycle.lifecycleScope y kotlinx.coroutines.launch
            delay(700) // Mantén la splash del XML visible por 700ms (ajusta según necesites)
            keepSplashOnScreen = false
        }

        enableEdgeToEdge()
        setContent {
            GymProgressTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Navigation()
                }
            }
        }
    }
}

