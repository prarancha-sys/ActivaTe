package com.example.activate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.activate.ui.theme.ActivaTeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ActivaTeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Controla de forma dinámica la navegación entre las 4 pantallas
                    var currentScreen by remember { mutableStateOf("login") }

                    when (currentScreen) {
                        "login" -> {
                            LoginScreen(
                                onLoginSuccess = { rol ->
                                    if (rol == "admin") {
                                        currentScreen = "admin" // Desvía al panel de gestión
                                    } else {
                                        currentScreen = "mayor" // Desvía al catálogo del abuelo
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