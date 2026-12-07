package com.calendarioazulpixel.ui.screens.profile

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.ui.components.AvatarSelectionDialog
import com.calendarioazulpixel.ui.components.ProfileAvatarCropDialog
import com.calendarioazulpixel.ui.components.ProfileAvatarImage
import com.calendarioazulpixel.ui.components.loadBitmapFromUri
import com.calendarioazulpixel.ui.theme.BlueLight
import com.calendarioazulpixel.ui.theme.BluePrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onNavigateToMiCuenta: () -> Unit = {},
    onNavigateToMisPreferencias: () -> Unit = {},
    onNavigateToSeguridad: () -> Unit = {},
    onNavigateToAcercaDe: () -> Unit = {}
) {
    val context = LocalContext.current
    val preferencesRepository = remember { PreferencesRepository(context) }
    val scope = rememberCoroutineScope()

    // Datos persistentes del perfil
    val savedNombre by preferencesRepository.perfilNombre.collectAsState(initial = null)
    val savedGrado by preferencesRepository.perfilGrado.collectAsState(initial = null)
    val savedEstablecimiento by preferencesRepository.perfilEstablecimiento.collectAsState(initial = null)
    
    val perfilAvatarTipo by preferencesRepository.perfilAvatarTipo.collectAsState(initial = "ESCUDO")
    val perfilAvatarPath by preferencesRepository.perfilAvatarPath.collectAsState(initial = "")

    var nombre by remember { mutableStateOf("") }
    var grado by remember { mutableStateOf("") }
    var establecimiento by remember { mutableStateOf("") }
    var dataInitialized by remember { mutableStateOf(false) }

    // Hojas y diálogos de foto
    var showPhotoOptionsMenu by remember { mutableStateOf(false) }
    var showAvatarSelectionDialog by remember { mutableStateOf(false) }
    var showConfirmDeletePhotoDialog by remember { mutableStateOf(false) }

    var selectedBitmapForCrop by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = loadBitmapFromUri(context, it)
            if (bitmap != null) {
                selectedBitmapForCrop = bitmap
            } else {
                Toast.makeText(context, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(savedNombre, savedGrado, savedEstablecimiento) {
        if (!dataInitialized && savedNombre != null && savedGrado != null && savedEstablecimiento != null) {
            nombre = savedNombre ?: ""
            grado = savedGrado ?: ""
            establecimiento = savedEstablecimiento ?: ""
            dataInitialized = true
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = BluePrimary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        focusedBorderColor = BluePrimary,
        unfocusedBorderColor = Color(0xFFBDBDBD),
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Fotografía / Avatar de Perfil con Icono de Cámara
            Box(
                modifier = Modifier.padding(vertical = 8.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                ProfileAvatarImage(
                    avatarTipo = perfilAvatarTipo,
                    avatarPath = perfilAvatarPath,
                    modifier = Modifier
                        .size(120.dp)
                        .shadow(4.dp, CircleShape),
                    backgroundColor = BlueLight,
                    borderWidth = 3.5.dp,
                    borderColor = Color.White
                )

                // Botón con icono de cámara
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BluePrimary)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { showPhotoOptionsMenu = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Opciones de foto de perfil",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campos Editables de Datos Personales
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BluePrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre completo", fontWeight = FontWeight.Medium) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = textFieldColors
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.KeyboardDoubleArrowUp, contentDescription = null, tint = BluePrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = grado,
                            onValueChange = { grado = it },
                            label = { Text("Grado y rango", fontWeight = FontWeight.Medium) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = textFieldColors
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = BluePrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = establecimiento,
                            onValueChange = { establecimiento = it },
                            label = { Text("Establecimiento", fontWeight = FontWeight.Medium) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = textFieldColors
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                preferencesRepository.savePerfil(nombre, grado, establecimiento)
                                Toast.makeText(context, "Cambios guardados exitosamente", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar cambios", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SECCIÓN AJUSTES: ÚNICAMENTE LOS 4 BOTONES PRINCIPALES INDEPENDIENTES
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text(
                    text = "Ajustes",
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        // 1. Mi cuenta
                        MainNavigationItem(
                            icon = Icons.Default.AccountCircle,
                            title = "Mi cuenta",
                            description = "Correo, celular, eliminar cuenta y cerrar sesión",
                            onClick = onNavigateToMiCuenta
                        )
                        MainItemDivider()

                        // 2. Mis preferencias
                        MainNavigationItem(
                            icon = Icons.Default.Tune,
                            title = "Mis preferencias",
                            description = "Temas y personalización de pantalla",
                            onClick = onNavigateToMisPreferencias
                        )
                        MainItemDivider()

                        // 3. Seguridad
                        MainNavigationItem(
                            icon = Icons.Default.Lock,
                            title = "Seguridad",
                            description = "Cambiar contraseña",
                            onClick = onNavigateToSeguridad
                        )
                        MainItemDivider()

                        // 4. Acerca de Turno Azul
                        MainNavigationItem(
                            icon = Icons.Default.Info,
                            title = "Acerca de Turno Azul",
                            description = "Información, manual, políticas y soporte",
                            onClick = onNavigateToAcercaDe
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // ==================== DIÁLOGOS DE FOTO DE PERFIL ====================
        if (showPhotoOptionsMenu) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoOptionsMenu = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "Foto de perfil",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BluePrimary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showPhotoOptionsMenu = false
                                galleryLauncher.launch("image/*")
                            }
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = BluePrimary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("EDITAR FOTO", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("Seleccionar de la galería y recortar", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showPhotoOptionsMenu = false
                                showAvatarSelectionDialog = true
                            }
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Face, contentDescription = null, tint = BluePrimary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("ELEGIR AVATAR", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("Seleccionar entre los 5 avatares oficiales", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showPhotoOptionsMenu = false
                                showConfirmDeletePhotoDialog = true
                            }
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFEBEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("ELIMINAR FOTO", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFD32F2F))
                            Text("Restaurar el escudo azul predeterminado", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        selectedBitmapForCrop?.let { bitmap ->
            ProfileAvatarCropDialog(
                bitmap = bitmap,
                onCropSuccess = { savedPath ->
                    scope.launch {
                        preferencesRepository.savePerfilAvatar("PERSONAL", savedPath)
                        selectedBitmapForCrop = null
                        Toast.makeText(context, "Fotografía de perfil actualizada", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { selectedBitmapForCrop = null }
            )
        }

        if (showAvatarSelectionDialog) {
            AvatarSelectionDialog(
                currentTipo = perfilAvatarTipo,
                onSelectAvatar = { selectedAvatar ->
                    scope.launch {
                        preferencesRepository.savePerfilAvatar(selectedAvatar.id, "")
                        showAvatarSelectionDialog = false
                        Toast.makeText(context, "Avatar actualizado: ${selectedAvatar.title}", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { showAvatarSelectionDialog = false }
            )
        }

        if (showConfirmDeletePhotoDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDeletePhotoDialog = false },
                title = { Text("Eliminar foto de perfil", fontWeight = FontWeight.Bold) },
                text = { Text("¿Deseas eliminar tu foto actual? Se restaurará el escudo oficial de Turno Azul como avatar predeterminado.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                preferencesRepository.savePerfilAvatar("ESCUDO", "")
                                showConfirmDeletePhotoDialog = false
                                Toast.makeText(context, "Foto eliminada. Escudo de Turno Azul restablecido.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                    ) {
                        Text("Eliminar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDeletePhotoDialog = false }) {
                        Text("Cancelar", color = BluePrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun MainNavigationItem(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(BlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun MainItemDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
