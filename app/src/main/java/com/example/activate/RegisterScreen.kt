package com.example.activate

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("mayor") } // "mayor" o "admin"
    var pinAdmin by remember { mutableStateOf("") } // Guardará el PIN que escriba el usuario
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    // El PIN secreto que exigiremos para poder ser Administrador
    val pinSecretoValido = "1234"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Crear Cuenta",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre", fontSize = 18.sp) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
        )

        OutlinedTextField(
            value = apellidos,
            onValueChange = { apellidos = it },
            label = { Text("Apellidos", fontSize = 18.sp) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo Electrónico", fontSize = 18.sp) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña", fontSize = 18.sp) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        // Selector de Rol (Accesible y claro)
        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            OutlinedTextField(
                value = if (rol == "mayor") "Usuario" else "Personal del Centro (Admin)",
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de Usuario", fontSize = 18.sp) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                DropdownMenuItem(
                    text = { Text("Usuario", fontSize = 18.sp) },
                    onClick = { rol = "mayor"; expanded = false; errorMessage = "" }
                )
                DropdownMenuItem(
                    text = { Text("Personal del Centro (Admin)", fontSize = 18.sp) },
                    onClick = { rol = "admin"; expanded = false; errorMessage = "" }
                )
            }
        }

        // CAMPO CLAVE: Si selecciona "admin", aparece mágicamente el campo del PIN de seguridad
        if (rol == "admin") {
            OutlinedTextField(
                value = pinAdmin,
                onValueChange = { pinAdmin = it },
                label = { Text("PIN de Seguridad del Centro", fontSize = 18.sp) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 20.sp),
                visualTransformation = PasswordVisualTransformation(), // Oculta el PIN con puntitos
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Teclado numérico rápido
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = {
                if (nombre.isNotEmpty() && apellidos.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {

                    // VALIDACIÓN DEL PIN: Si quiere ser admin y el PIN es incorrecto, lo frenamos en seco
                    if (rol == "admin" && pinAdmin != pinSecretoValido) {
                        errorMessage = "El PIN de seguridad del centro es incorrecto."
                    } else {
                        isLoading = true
                        errorMessage = ""

                        // 1. Crear el usuario en Firebase Auth
                        auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val userId = auth.currentUser?.uid ?: ""
                                    val nuevoUsuario = Usuario(
                                        id_usuario = userId,
                                        nombre = nombre.trim(),
                                        apellidos = apellidos.trim(),
                                        rol = rol
                                    )

                                    // 2. Guardar el perfil en Cloud Firestore
                                    db.collection("usuarios").document(userId).set(nuevoUsuario)
                                        .addOnSuccessListener {
                                            isLoading = false
                                            onRegisterSuccess()
                                        }
                                        .addOnFailureListener {
                                            isLoading = false
                                            errorMessage = "Error al registrar el perfil en la base de datos."
                                        }
                                } else {
                                    isLoading = false
                                    errorMessage = task.exception?.localizedMessage ?: "Error al registrarse."
                                }
                            }
                    }
                } else {
                    errorMessage = "Por favor, completa todos los campos."
                }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Registrarse", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text("¿Ya tienes cuenta? Inicia sesión", fontSize = 18.sp)
        }
    }
}