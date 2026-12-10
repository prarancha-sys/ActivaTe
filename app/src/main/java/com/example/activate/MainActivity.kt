package com.example.activate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.activate.ui.theme.ActivaTeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ActivaTeTheme {
                // Definimos un degradado suave y elegante (Azul pastel muy claro a Blanco)
                val fondoDegradado = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE3F2FD), // Azul de fondo muy suave
                        Color(0xFFFFFFFF)  // Blanco puro abajo
                    )
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent // Permitimos que se vea el degradado de debajo
                ) {
                    // Contenedor principal que aplica el fondo a todas las pantallas
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(fondoDegradado)
                    ) {
                        var currentScreen by remember { mutableStateOf("login") }

                        when (currentScreen) {
                            "login" -> {
                                LoginScreen(
                                    onLoginSuccess = { rol ->
                                        if (rol == "admin") {
                                            currentScreen = "admin"
                                        } else {
                                            currentScreen = "mayor"
                                        }
                                    },
                                    onNavigateToRegister = {
                                        currentScreen = "register"
                                    }
                                )
                            }
                            "register" -> {
                                RegisterScreen(
                                    onRegisterSuccess = {
                                        currentScreen = "login"
                                    },
                                    onNavigateToLogin = {
                                        currentScreen = "login"
                                    }
                                )
                            }
                            "mayor" -> {
                                MayorScreen(
                                    onLogout = {
                                        currentScreen = "login"
                                    }
                                )
                            }
                            "admin" -> {
                                AdminScreen(
                                    onLogout = {
                                        currentScreen = "login"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}