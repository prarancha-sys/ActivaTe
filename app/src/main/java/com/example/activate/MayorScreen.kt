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

    var listaActividades by remember { mutableStateOf(listOf<Actividad>()) }
    var mapaInscripciones by remember { mutableStateOf(mapOf<String, String>()) } // id_actividad -> id_inscripcion
    var mensajeCarga by remember { mutableStateOf("Cargando talleres disponibles...") }

    LaunchedEffect(Unit) {
        // 1. Escuchar actividades en tiempo real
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

        // 2. Escuchar inscripciones del usuario en tiempo real
        db.collection("inscripciones")
            .whereEqualTo("id_usuario", idUsuario)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    mapaInscripciones = snapshot.documents.mapNotNull { doc ->
                        val idAct = doc.getString("id_actividad")
                        val idIns = doc.id
                        if (idAct != null) idAct to idIns else null
                    }.toMap()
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
                modifier = Modifier.fillMaxSize().padding(paddingValues),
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
                contentPadding = PaddingValues(bottom = 80.dp) // <-- AQUÍ SE PONE EL SCROLL EXTRA
            ) {
                items(listaActividades) { actividad ->
                    val idInscripcionExistente = mapaInscripciones[actividad.id_actividad]
                    val yaInscrito = idInscripcionExistente != null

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

                            if (!yaInscrito) {
                                Button(
                                    onClick = {
                                        if (actividad.plazas > 0) {
                                            val idInscripcion = db.collection("inscripciones").document().id
                                            val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                                            val nuevaInscripcion = Inscripcion(
                                                id_inscripcion = idInscripcion,
                                                id_usuario = idUsuario,
                                                id_actividad = actividad.id_actividad,
                                                fecha_registro = fechaHoy
                                            )

                                            db.collection("inscripciones").document(idInscripcion).set(nuevaInscripcion)
                                            db.collection("actividades").document(actividad.id_actividad)
                                                .update("plazas", actividad.plazas - 1)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(55.dp),
                                    enabled = actividad.plazas > 0
                                ) {
                                    Text(
                                        text = if (actividad.plazas > 0) "Inscribirme en este taller" else "Taller Completo",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (idInscripcionExistente != null) {
                                            db.collection("inscripciones").document(idInscripcionExistente).delete()
                                                .addOnSuccessListener {
                                                    db.collection("actividades").document(actividad.id_actividad)
                                                        .update("plazas", actividad.plazas + 1)
                                                }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(55.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text(
                                        text = "Anular mi inscripción",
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
}