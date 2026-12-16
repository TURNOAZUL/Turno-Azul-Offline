package com.calendarioazulpixel.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.NotificationHelper
import com.calendarioazulpixel.ui.theme.BackgroundLight
import com.calendarioazulpixel.ui.theme.BluePrimary
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    var isLogin by remember { mutableStateOf(true) } // true para Login, false para Registro
    var loginMethod by remember { mutableIntStateOf(0) } // 0 = Correo electrónico, 1 = Número de celular
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val activityContext = LocalContext.current as? Activity
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val auth = remember { FirebaseAuth.getInstance() }
    
    val context = LocalContext.current
    val connectivityObserver = remember { com.calendarioazulpixel.util.NetworkConnectivityObserver(context) }
    val networkStatus by connectivityObserver.observe().collectAsState(initial = com.calendarioazulpixel.util.ConnectivityStatus.Available)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Título o Logo
        Text(
            text = "Turno Azul",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isLogin) "Inicia sesión para continuar" else "Crea una cuenta nueva",
            fontSize = 16.sp,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(28.dp))

        // Tarjeta de Formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Selector de modo (Ingresar vs Registrar Datos)
                TabRow(
                    selectedTabIndex = if (isLogin) 0 else 1,
                    containerColor = Color.Transparent,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[if (isLogin) 0 else 1]),
                            color = BluePrimary
                        )
                    }
                ) {
                    Tab(
                        selected = isLogin,
                        onClick = { 
                            isLogin = true
                            errorMessage = null 
                        },
                        text = { Text("Ingresar", color = if (isLogin) BluePrimary else Color.DarkGray, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = !isLogin,
                        onClick = { 
                            isLogin = false
                            errorMessage = null 
                        },
                        text = { Text("Registrar Datos", color = if (!isLogin) BluePrimary else Color.DarkGray, fontWeight = FontWeight.Bold) }
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Selector de Método de Ingreso (Correo vs Celular en Modo Login)
                if (isLogin) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            onClick = {
                                loginMethod = 0
                                errorMessage = null
                            },
                            selected = loginMethod == 0
                        ) {
                            Text("Correo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            onClick = {
                                loginMethod = 1
                                errorMessage = null
                            },
                            selected = loginMethod == 1
                        ) {
                            Text("Celular", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Campo Correo o Celular según selección
                if (isLogin && loginMethod == 1) {
                    // CAMPO NÚMERO DE CELULAR
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Número de celular (ej. 3001234567)", color = Color.DarkGray) },
                        textStyle = LocalTextStyle.current.copy(color = Color.Black),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = BluePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                } else {
                    // CAMPO CORREO ELECTRÓNICO (HABITUAL Y REGISTRO)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo electrónico", color = Color.DarkGray) },
                        textStyle = LocalTextStyle.current.copy(color = Color.Black),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = BluePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true
                    )
                }

                // Campo Celular Opcional al Registrar
                if (!isLogin) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Celular (opcional para ingreso por teléfono)", color = Color.DarkGray) },
                        textStyle = LocalTextStyle.current.copy(color = Color.Black),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = BluePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Contraseña
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña", color = Color.DarkGray) },
                    textStyle = LocalTextStyle.current.copy(color = Color.Black),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = BluePrimary) },
                    trailingIcon = {
                        val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(icon, contentDescription = "Ver contraseña", tint = Color.Gray)
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )

                // Confirmar contraseña (sólo registro)
                if (!isLogin) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirmar contraseña", color = Color.DarkGray) },
                        textStyle = LocalTextStyle.current.copy(color = Color.Black),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = BluePrimary) },
                        trailingIcon = {
                            val icon = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(icon, contentDescription = "Ver contraseña", tint = Color.Gray)
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Mensaje de Error
                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = Color.Red, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Botón Acción
                Button(
                    onClick = {
                        errorMessage = null
                        if (networkStatus != com.calendarioazulpixel.util.ConnectivityStatus.Available) {
                            errorMessage = "Esta función necesita conexión a internet. Tus demás funciones siguen disponibles si ya habías iniciado sesión."
                            return@Button
                        }

                        val cleanPhone = phone.trim().replace(Regex("[^0-9+]"), "")

                        if (isLogin) {
                            if (loginMethod == 0 && email.isBlank()) {
                                errorMessage = "Por favor, ingresa tu correo electrónico."
                                return@Button
                            }
                            if (loginMethod == 1 && cleanPhone.isBlank()) {
                                errorMessage = "Por favor, ingresa tu número de celular."
                                return@Button
                            }
                            if (password.isBlank()) {
                                errorMessage = "Por favor, ingresa tu contraseña."
                                return@Button
                            }
                        } else {
                            if (email.isBlank() && cleanPhone.isBlank()) {
                                errorMessage = "Por favor, ingresa tu correo electrónico o celular."
                                return@Button
                            }
                            if (password.isBlank()) {
                                errorMessage = "Por favor, ingresa una contraseña."
                                return@Button
                            }
                            if (password != confirmPassword) {
                                errorMessage = "Las contraseñas no coinciden."
                                return@Button
                            }
                            if (password.length < 6) {
                                errorMessage = "La contraseña debe tener al menos 6 caracteres."
                                return@Button
                            }
                        }

                        isLoading = true

                        if (isLogin) {
                            if (loginMethod == 0) {
                                // INGRESO CON CORREO TRADICIONAL (100% INTACTO)
                                auth.signInWithEmailAndPassword(email.trim(), password)
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            try {
                                                activityContext?.let { NotificationHelper.askForNotificationPermission(it) }
                                            } catch (e: Exception) {}
                                            onLoginSuccess()
                                        } else {
                                            errorMessage = task.exception?.localizedMessage ?: "Error al iniciar sesión."
                                        }
                                    }
                            } else {
                                // INGRESO CON NÚMERO DE CELULAR
                                val syntheticEmail = "${cleanPhone}@celular.turnoazul.app"
                                FirebaseFirestore.getInstance().collection("users")
                                    .whereEqualTo("celular", cleanPhone)
                                    .limit(1)
                                    .get()
                                    .addOnSuccessListener { querySnapshot ->
                                        val resolvedEmail = if (!querySnapshot.isEmpty) {
                                            querySnapshot.documents[0].getString("email") ?: syntheticEmail
                                        } else {
                                            syntheticEmail
                                        }

                                        auth.signInWithEmailAndPassword(resolvedEmail, password)
                                            .addOnCompleteListener { task ->
                                                isLoading = false
                                                if (task.isSuccessful) {
                                                    try {
                                                        activityContext?.let { NotificationHelper.askForNotificationPermission(it) }
                                                    } catch (e: Exception) {}
                                                    onLoginSuccess()
                                                } else {
                                                    errorMessage = task.exception?.localizedMessage ?: "Error al iniciar sesión con celular."
                                                }
                                            }
                                    }
                                    .addOnFailureListener {
                                        auth.signInWithEmailAndPassword(syntheticEmail, password)
                                            .addOnCompleteListener { task ->
                                                isLoading = false
                                                if (task.isSuccessful) {
                                                    try {
                                                        activityContext?.let { NotificationHelper.askForNotificationPermission(it) }
                                                    } catch (e: Exception) {}
                                                    onLoginSuccess()
                                                } else {
                                                    errorMessage = task.exception?.localizedMessage ?: "Error al iniciar sesión con celular."
                                                }
                                            }
                                    }
                            }
                        } else {
                            // REGISTRO DE DATOS
                            val finalRegEmail = if (email.isNotBlank()) email.trim() else "${cleanPhone}@celular.turnoazul.app"
                            auth.createUserWithEmailAndPassword(finalRegEmail, password)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        val uid = auth.currentUser?.uid
                                        if (uid != null) {
                                            val userMap = mutableMapOf<String, Any>(
                                                "email" to finalRegEmail
                                            )
                                            if (cleanPhone.isNotBlank()) {
                                                userMap["celular"] = cleanPhone
                                            }
                                            FirebaseFirestore.getInstance().collection("users")
                                                .document(uid)
                                                .set(userMap, SetOptions.merge())
                                        }

                                        try {
                                            activityContext?.let { NotificationHelper.askForNotificationPermission(it) }
                                        } catch (e: Exception) {}
                                        onLoginSuccess()
                                    } else {
                                        errorMessage = task.exception?.localizedMessage ?: "Error al crear cuenta."
                                    }
                                }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (isLogin) "Ingresar" else "Registrar Datos", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
