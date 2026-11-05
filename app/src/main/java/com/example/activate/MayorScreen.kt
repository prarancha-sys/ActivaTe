package com.example.activate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayorScreen(
    onLogout: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val idUsuario = auth.currentUser?.uid ?: ""

    // Listas para almacenar los datos de la nube
    var listaActividades by remember { mutableStateOf(listOf<Actividad>()) }
    var listaInscripciones by remember { mutableStateOf(listOf<String>()) } // Guardará los IDs de los talleres ya apuntados
    var mensajeCarga by remember { mutableStateOf("Cargando talleres disponibles...") }

    // Escuchar los datos de Firebase en tiempo real
    LaunchedEffect(Unit) {
        // 1. Traer actividades disponibles
        db.collection("actividades").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                val actividades = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Actividad::class.java)?.copy(id_actividad = doc.id)
                }
                listaActividades = actividades
                if (actividades.isEmpty()) {
                    mensajeCarga = "No hay talleres programados en este momento."
                }
            }
        }

        // 2. Traer las inscripciones del usuario actual para saber a cuáles ya está apuntado
        db.collection("inscripciones")
            .whereEqualTo("id_usuario", idUsuario)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    listaInscripciones = snapshot.documents.mapNotNull { doc ->
                        doc.getString("id_actividad")
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Talleres Disponibles", fontSize = 24.sp, fontWeight = FontWeight.Bold) },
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
        if (listaActividades.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(text = mensajeCarga, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(listaActividades) { actividad ->
                    val yaInscrito = listaInscripciones.contains(actividad.id_actividad)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = actividad.titulo,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Fecha: ${actividad.fecha}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Plazas libres: ${actividad.plazas}",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = actividad.descripcion,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Botón de Inscripción adaptado (Grande y accesible)
                            Button(
                                onClick = {
                                    if (!yaInscrito && actividad.plazas > 0) {
                                        val idInscripcion = db.collection("inscripciones").document().id
                                        val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                                        val nuevaInscripcion = Inscripcion(
                                            id_inscripcion = idInscripcion,
                                            id_usuario = idUsuario,
                                            id_actividad = actividad.id_actividad,
                                            fecha_registro = fechaHoy
                                        )

                                        // Guardar inscripción y restar plaza en lote (Atómico)
                                        db.collection("inscripciones").document(idInscripcion).set(nuevaInscripcion)
                                        db.collection("actividades").document(actividad.id_actividad)
                                            .update("plazas", actividad.plazas - 1)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(55.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (yaInscrito) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                ),
                                enabled = !yaInscrito && actividad.plazas > 0
                            ) {
                                Text(
                                    text = if (yaInscrito) "¡Ya estás apuntado!" else "Inscribirme en este taller",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}