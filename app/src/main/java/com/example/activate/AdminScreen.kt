package com.example.activate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onLogout: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }

    // Variables para el formulario de creación de actividades
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var plazas by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }

    var mensajeEstado by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Control (Admin)", fontSize = 24.sp, fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = {
                        auth.signOut()
                        onLogout()
                    }) {
                        Text("Salir", fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Crear Nuevo Taller o Actividad",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 20.dp),
                color = MaterialTheme.colorScheme.secondary
            )

            // Campo: Título de la actividad
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título del Taller", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
            )

            // Campo: Fecha y hora
            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                label = { Text("Fecha y Hora (Ej: 12/11/2026 17:00)", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
            )

            // Campo: Número de plazas disponibles
            OutlinedTextField(
                value = plazas,
                onValueChange = { plazas = it },
                label = { Text("Número de Plazas Libres", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Campo: Descripción larga
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción del Taller", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 20.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
            )

            // Mensajes de éxito o error
            if (mensajeEstado.isNotEmpty()) {
                Text(
                    text = mensajeEstado,
                    fontSize = 16.sp,
                    color = if (mensajeEstado.contains("éxito")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Botón para Guardar en la Nube
            Button(
                onClick = {
                    val plazasInt = plazas.toIntOrNull()
                    if (titulo.isNotEmpty() && descripcion.isNotEmpty() && fecha.isNotEmpty() && plazasInt != null) {
                        isLoading = true
                        mensajeEstado = ""

                        // Generamos un ID automático para el documento en Firebase
                        val idActividad = db.collection("actividades").document().id

                        val nuevaActividad = Actividad(
                            id_actividad = idActividad,
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim(),
                            plazas = plazasInt,
                            fecha = fecha.trim()
                        )

                        // Subimos los datos a la colección 'actividades' en Firestore
                        db.collection("actividades").document(idActividad).set(nuevaActividad)
                            .addOnSuccessListener {
                                isLoading = false
                                mensajeEstado = "¡Taller creado con éxito en la nube!"
                                // Limpiamos el formulario para poder añadir otro
                                titulo = ""
                                descripcion = ""
                                plazas = ""
                                fecha = ""
                            }
                            .addOnFailureListener {
                                isLoading = false
                                mensajeEstado = "Error al conectar con la base de datos."
                            }
                    } else {
                        mensajeEstado = "Por favor, rellena todos los campos correctamente."
                    }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Publicar Actividad", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
