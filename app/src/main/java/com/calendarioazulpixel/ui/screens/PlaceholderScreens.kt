package com.calendarioazulpixel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.ui.theme.BackgroundLight
import com.calendarioazulpixel.ui.theme.BluePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderBaseScreen(title: String, message: String, onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(message, color = Color.DarkGray, fontSize = 16.sp)
        }
    }
}

@Composable
fun NovedadesScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Novedades", "Pantalla de Novedades en construcción...", onNavigateBack)
}

@Composable
fun ServiciosScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Mis servicios", "Pantalla de Servicios en construcción...", onNavigateBack)
}

@Composable
fun ContactosScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Contactos", "Pantalla de Contactos en construcción...", onNavigateBack)
}

@Composable
fun ChatsScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Chats", "Pantalla de Chats en construcción...", onNavigateBack)
}

@Composable
fun ClimaScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Clima", "Pantalla de Clima en construcción...", onNavigateBack)
}

@Composable
fun AyudaScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Ayuda", "Pantalla de Ayuda en construcción...", onNavigateBack)
}

@Composable
fun AdministracionScreen(onNavigateBack: () -> Unit = {}) {
    PlaceholderBaseScreen("Administración", "Pantalla de Administración en construcción...", onNavigateBack)
}
