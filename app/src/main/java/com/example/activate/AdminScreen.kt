package com.example.activate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    var idActividadEdicion by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var plazas by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }

    var mensajeEstado by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var listaActividades by remember { mutableStateOf(listOf<Actividad>()) }

    LaunchedEffect(Unit) {
        db.collection("actividades").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                listaActividades = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Actividad::class.java)?.copy(id_actividad = doc.id)
                }
            }
        }
    }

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp) // <-- AQUÍ SE PONE EL SCROLL EXTRA
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (idActividadEdicion.isEmpty()) "Crear Nuevo Taller o Actividad" else "Modificar Taller Seleccionado",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título del Taller", fontSize = 16.sp) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                    )

                    OutlinedTextField(
                        value = fecha,
                        onValueChange = { fecha = it },
                        label = { Text("Fecha y Hora", fontSize = 16.sp) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                    )

                    OutlinedTextField(
                        value = plazas,
                        onValueChange = { plazas = it },
                        label = { Text("Número de Plazas Libres", fontSize = 16.sp) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción del Taller", fontSize = 16.sp) },
                        modifier = Modifier.fillMaxWidth().height(100.dp).padding(bottom = 16.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                    )

                    if (mensajeEstado.isNotEmpty()) {
                        Text(
                            text = mensajeEstado,
                            fontSize = 16.sp,
                            color = if (mensajeEstado.contains("éxito")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val plazasInt = plazas.toIntOrNull()
                            if (titulo.isNotEmpty() && descripcion.isNotEmpty() && fecha.isNotEmpty() && plazasInt != null) {
                                isLoading = true
                                mensajeEstado = ""

                                val id = if (idActividadEdicion.isEmpty()) db.collection("actividades").document().id else idActividadEdicion

                                val actividadData = Actividad(
                                    id_actividad = id,
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim(),
                                    plazas = plazasInt,
                                    fecha = fecha.trim()
                                )

                                db.collection("actividades").document(id).set(actividadData)
                                    .addOnSuccessListener {
                                        isLoading = false
                                        mensajeEstado = if (idActividadEdicion.isEmpty()) "¡Taller creado con éxito!" else "¡Taller modificado con éxito!"

                                        idActividadEdicion = ""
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
                            Text(if (idActividadEdicion.isEmpty()) "Publicar Actividad" else "Guardar Cambios", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (idActividadEdicion.isNotEmpty()) {
                        TextButton(onClick = {
                            idActividadEdicion = ""
                            titulo = ""
                            descripcion = ""
                            plazas = ""
                            fecha = ""
                            mensajeEstado = ""
                        }) {
                            Text("Cancelar edición y crear nuevo", fontSize = 16.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    Text(
                        text = "Talleres Publicados Actualmente",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
            }

            items(listaActividades) { actividad ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = actividad.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Fecha: ${actividad.fecha} | Plazas: ${actividad.plazas}", fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    idActividadEdicion = actividad.id_actividad
                                    titulo = actividad.titulo
                                    descripcion = actividad.descripcion
                                    plazas = actividad.plazas.toString()
                                    fecha = actividad.fecha
                                    mensajeEstado = ""
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Modificar", fontSize = 16.sp)
                            }
                            Button(
                                onClick = {
                                    db.collection("actividades").document(actividad.id_actividad).delete()
                                        .addOnSuccessListener {
                                            mensajeEstado = "Taller eliminado correctamente."
                                        }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Eliminar", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}