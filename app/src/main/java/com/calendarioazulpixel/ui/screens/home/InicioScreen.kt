package com.calendarioazulpixel.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.domain.model.AppFeature
import com.calendarioazulpixel.domain.model.FeatureCatalog
import com.calendarioazulpixel.domain.usecase.Compania
import com.calendarioazulpixel.domain.usecase.TipoTurno
import com.calendarioazulpixel.domain.model.ContactoItem
import com.calendarioazulpixel.ui.components.*
import com.calendarioazulpixel.ui.navigation.Screen
import com.calendarioazulpixel.ui.theme.*
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.input.pointer.pointerInput
import com.calendarioazulpixel.util.SosContactResult
import com.calendarioazulpixel.util.SosLocationResult
import com.calendarioazulpixel.util.SosManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(onNavigate: (String) -> Unit = {}) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    
    // Calcular mensajes sin leer globales
    var globalUnreadCount by remember { mutableStateOf(0L) }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    val db = remember { FirebaseFirestore.getInstance() }
    
    DisposableEffect(currentUid) {
        if (currentUid.isEmpty()) return@DisposableEffect onDispose {}
        val listener = db.collection("chats")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    var totalUnread = 0L
                    for (doc in snapshot.documents) {
                        val unreadCountsMap = doc.get("unreadCounts") as? Map<String, Long>
                        val myUnreadCount = unreadCountsMap?.get(currentUid) ?: 0L
                        totalUnread += myUnreadCount
                    }
                    globalUnreadCount = totalUnread
                }
            }
        onDispose { listener.remove() }
    }
    val preferencesRepository = remember { PreferencesRepository(context) }
    
    val perfilAvatarTipo by preferencesRepository.perfilAvatarTipo.collectAsState(initial = "ESCUDO")
    val perfilAvatarPath by preferencesRepository.perfilAvatarPath.collectAsState(initial = "")
    
    // Configuración de Accesos Rápidos
    val savedShortcutsIds by preferencesRepository.shortcuts.collectAsState(initial = emptyList())
    val quickAccessFeatures = remember(savedShortcutsIds) {
        if (savedShortcutsIds.isEmpty()) emptyList() else savedShortcutsIds.mapNotNull { FeatureCatalog.getById(it) }
    }

    val tipoTurnoActivoStr by preferencesRepository.tipoTurnoActivo.collectAsState(initial = "DOCE_VEINTICUATRO")
    val tipoTurno = TipoTurno.valueOf(tipoTurnoActivoStr)

    // Configuración 12Hx24H
    val compania12Str by preferencesRepository.companiaSeleccionada.collectAsState(initial = "AMARILLA")
    val compania12 = Compania.valueOf(compania12Str)
    val dEntrada by preferencesRepository.diaEntrada.collectAsState(initial = "6:00 AM")
    val dSalida by preferencesRepository.diaSalida.collectAsState(initial = "6:00 PM")
    val nEntrada by preferencesRepository.nocheEntrada.collectAsState(initial = "6:00 PM")
    val nSalida by preferencesRepository.nocheSalida.collectAsState(initial = "6:00 AM")
    
    val subDia by preferencesRepository.subturnoDia.collectAsState(initial = "2")
    val subNoche by preferencesRepository.subturnoNoche.collectAsState(initial = "4")
    val refDia by preferencesRepository.fechaRefSubturnoDia.collectAsState(initial = 0L)
    val refNoche by preferencesRepository.fechaRefSubturnoNoche.collectAsState(initial = 0L)
    
    // Configuración 24Hx48H
    val compania24Str by preferencesRepository.compania24Seleccionada.collectAsState(initial = "AZUL")
    val compania24 = Compania.valueOf(compania24Str)
    val entrada24 by preferencesRepository.entrada24.collectAsState(initial = "6:00 AM")
    val salida24 by preferencesRepository.salida24.collectAsState(initial = "6:00 AM")
    
    val sub24 by preferencesRepository.subturno24.collectAsState(initial = "2/4")
    val ref24 by preferencesRepository.fechaRefSubturno24.collectAsState(initial = 0L)
    
    // Configuración 10Dx5D
    val compania10Str by preferencesRepository.compania10Seleccionada.collectAsState(initial = "ORION")
    val compania10 = Compania.valueOf(compania10Str)
    val entrada10 by preferencesRepository.entrada10.collectAsState(initial = "7:00 AM")
    val salida10 by preferencesRepository.salida10.collectAsState(initial = "7:00 PM")
    
    // Compañía activa según el tipo de turno
    val compania = when (tipoTurno) {
        TipoTurno.DOCE_VEINTICUATRO -> compania12
        TipoTurno.VEINTICUATRO_CUARENTA_OCHO -> compania24
        TipoTurno.DIEZ_CINCO -> compania10
    }

    // Calcular el turno de hoy
    // Usamos el verdadero día "hoy" del calendario
    val todayCal = Calendar.getInstance()
    // Aseguramos de quitar horas para cálculo consistente de "hoy" independientemente de la hora actual
    todayCal.set(Calendar.HOUR_OF_DAY, 0)
    todayCal.set(Calendar.MINUTE, 0)
    todayCal.set(Calendar.SECOND, 0)
    todayCal.set(Calendar.MILLISECOND, 0)
    
    val todayMillis = todayCal.timeInMillis
    
    val todayUiData = getShiftUiData(
        todayMillis, tipoTurno, compania, 
        dEntrada, dSalida, nEntrada, nSalida, 
        entrada24, salida24,
        entrada10, salida10,
        subDia, subNoche, refDia, refNoche,
        sub24, ref24
    )
    
    // Calcular próximos 3 días
    val proximosTurnos = remember(todayMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24) {
        val list = mutableListOf<Pair<String, ShiftUiData>>()
        // Usamos clon de todayCal para que empiece exactamente "hoy"
        val cal = todayCal.clone() as Calendar
        val format = SimpleDateFormat("EEE, d MMM", Locale("es", "ES"))
        
        cal.add(Calendar.DAY_OF_YEAR, 1)
        list.add(Pair("Mañana", getShiftUiData(cal.timeInMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24)))
        
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val name2 = format.format(cal.timeInMillis).replaceFirstChar { it.uppercase() }
        list.add(Pair(name2, getShiftUiData(cal.timeInMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24)))
        
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val name3 = format.format(cal.timeInMillis).replaceFirstChar { it.uppercase() }
        list.add(Pair(name3, getShiftUiData(cal.timeInMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24)))
        
        list
    }

    val esAdministrador = false

    // ALERTA DE APOYO CONFIGURACIÓN Y ESTADOS
    val sosScalePct by preferencesRepository.sosButtonScalePercentage.collectAsState(initial = 100)
    val sosGpsEnabled by preferencesRepository.sosGpsLocationEnabled.collectAsState(initial = true)
    val sosVibrationEnabled by preferencesRepository.sosVibrationEnabled.collectAsState(initial = true)
    val userName by preferencesRepository.perfilNombre.collectAsState(initial = "")
    val userGrado by preferencesRepository.perfilGrado.collectAsState(initial = "")

    val apoyoModalidad by preferencesRepository.apoyoModalidad.collectAsState(initial = "WHATSAPP_DIRECTO")
    val apoyoContactoNombre by preferencesRepository.apoyoContactoNombre.collectAsState(initial = "")
    val apoyoContactoTelefono by preferencesRepository.apoyoContactoTelefono.collectAsState(initial = "")
    val apoyoLinkGrupo by preferencesRepository.apoyoLinkGrupo.collectAsState(initial = "")

    fun ejecutarDespachoApoyo() {
        if (sosVibrationEnabled) {
            try {
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                @Suppress("DEPRECATION")
                v?.vibrate(120)
            } catch (e: Exception) {}
        }

        Toast.makeText(context, "Obteniendo ubicación GPS...", Toast.LENGTH_SHORT).show()

        val dispatchAction: (SosLocationResult?) -> Unit = { locResult ->
            val fullMsg = SosManager.buildApoyoMessage(locResult, userName, userGrado)
            val mockContact = ContactoItem(nombre = apoyoContactoNombre.ifBlank { "Contacto" }, telefono = apoyoContactoTelefono)

            var waStatus = "No aplica"
            val smsStatus = "No aplica"

            when (apoyoModalidad) {
                "WHATSAPP_DIRECTO" -> {
                    if (apoyoContactoTelefono.isBlank()) {
                        Toast.makeText(context, "No tienes un contacto seleccionado. Configúralo en Contactos de Emergencia.", Toast.LENGTH_LONG).show()
                        onNavigate(Screen.ConfiguracionSos.route)
                    } else {
                        waStatus = SosManager.launchWhatsAppIntent(context, apoyoContactoTelefono, fullMsg)
                    }
                }
                "COMPARTIR_VARIOS" -> {
                    waStatus = SosManager.launchSystemShareChooser(context, fullMsg)
                }
                "LINK_GRUPO" -> {
                    if (apoyoLinkGrupo.isBlank()) {
                        Toast.makeText(context, "No tienes un enlace de grupo guardado. Configúralo en Contactos de Emergencia.", Toast.LENGTH_LONG).show()
                        onNavigate(Screen.ConfiguracionSos.route)
                    } else {
                        waStatus = SosManager.launchGroupLinkIntent(context, apoyoLinkGrupo, fullMsg)
                    }
                }
                else -> {
                    waStatus = SosManager.launchSystemShareChooser(context, fullMsg)
                }
            }

            SosManager.lastLocationResult = locResult
            SosManager.lastDispatchResults = listOf(SosContactResult(mockContact, waStatus, smsStatus, "Modalidad: $apoyoModalidad"))
            onNavigate(Screen.ResultadoEmergenciaSos.route)
        }

        if (sosGpsEnabled) {
            SosManager.getCurrentLocation(context) { locResult ->
                dispatchAction(locResult)
            }
        } else {
            dispatchAction(null)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp) 
        ) {
            HeaderSection(avatarTipo = perfilAvatarTipo, avatarPath = perfilAvatarPath)
            Spacer(modifier = Modifier.height(16.dp)) 
            CompaniaIndicador(compania = compania, tipoTurno = tipoTurno)
            Spacer(modifier = Modifier.height(8.dp)) 
            TuTurnoDeHoySection(
                uiData = todayUiData,
                todayMillis = todayMillis
            )
            Spacer(modifier = Modifier.height(24.dp)) 
            ProximosTurnosSection(
                turnos = proximosTurnos,
                onVerTodosClick = { onNavigate(Screen.Calendario.route) }
            )
            Spacer(modifier = Modifier.height(24.dp)) 
            
            // Pasamos la lista dinámica de accesos rápidos
            if (quickAccessFeatures.isNotEmpty()) {
                AccesosRapidosSection(
                    accesosConfigurados = quickAccessFeatures,
                    globalUnreadCount = globalUnreadCount,
                    onNavigate = onNavigate,
                    onShowMore = { onNavigate(com.calendarioazulpixel.ui.navigation.Screen.MasOpciones.route) }
                )
            }
        }
    }
}

@Composable
fun HeaderSection(avatarTipo: String, avatarPath: String) {
    val context = LocalContext.current
    val connectivityObserver = remember { com.calendarioazulpixel.util.NetworkConnectivityObserver(context) }
    val status by connectivityObserver.observe().collectAsState(initial = com.calendarioazulpixel.util.ConnectivityStatus.Available)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF81D4FA), Color(0xFFE3F2FD))))
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatarImage(
                    avatarTipo = avatarTipo,
                    avatarPath = avatarPath,
                    modifier = Modifier.size(72.dp),
                    backgroundColor = BlueLight,
                    borderWidth = 2.5.dp,
                    borderColor = Color.White
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AssignmentInd, contentDescription = null, modifier = Modifier.size(16.dp), tint = BluePrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Código de usuario: 104578", color = BluePrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = BluePrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Patio de Seguridad", color = BluePrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            
            // Indicador de conexión (Offline First)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                val isConnected = status == com.calendarioazulpixel.util.ConnectivityStatus.Available
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isConnected) Color(0xFF4CAF50) else Color.Red)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isConnected) "Conectado" else "Sin conexión",
                    fontSize = 10.sp,
                    color = BluePrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CompaniaIndicador(compania: Compania, tipoTurno: TipoTurno) {
    val color = when (compania) {
        Compania.AMARILLA -> Color(0xFFFFD54F)
        Compania.ROJA -> Color(0xFFEF5350)
        Compania.AZUL -> Color(0xFF42A5F5)
        Compania.ORION -> Color(0xFF9575CD)
        Compania.BRAVO -> Color(0xFF4DB6AC)
    }
    val nombre = "C. ${compania.name.lowercase().replaceFirstChar { it.uppercase() }}"

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("COMPAÑÍA CONFIGURADA:", fontSize = 12.sp, color = BluePrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(4.dp))
            Text(nombre, fontSize = 14.sp, color = BluePrimary, fontWeight = FontWeight.Bold)
        }
        TipoTurnoIndicador(tipoTurno = tipoTurno)
    }
}

@Composable
fun TipoTurnoIndicador(tipoTurno: TipoTurno) {
    val nombre = when (tipoTurno) {
        TipoTurno.DOCE_VEINTICUATRO -> "12H × 24H"
        TipoTurno.VEINTICUATRO_CUARENTA_OCHO -> "24H × 48H"
        TipoTurno.DIEZ_CINCO -> "10D × 5D"
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BlueSecondary)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = nombre, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ContactoEmergenciaSosControl(
    scalePercentage: Int = 100,
    onNavigateToConfig: () -> Unit = {},
    onActivationComplete: () -> Unit = {}
) {
    val scale = (scalePercentage / 100f).coerceIn(0.64f, 1.50f)
    val baseHeight = (54 * scale).dp

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val animatedOffset by animateFloatAsState(
        targetValue = if (isDragging) dragOffset else 0f,
        label = "sosDragOffset"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ENGRANAJE PEQUEÑO AZUL POR FUERA Y A LA IZQUIERDA
        Box(
            modifier = Modifier
                .size((42 * scale).dp)
                .clip(CircleShape)
                .background(BluePrimary)
                .clickable { onNavigateToConfig() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Configurar ACTIVAR RESPALDO",
                tint = Color.White,
                modifier = Modifier.size((22 * scale).dp)
            )
        }

        Spacer(modifier = Modifier.width((8 * scale).dp))

        // CONTROL ROJO HORIZONTAL ALARGADO (BOTÓN ACTIVAR RESPALDO)
        Card(
            modifier = Modifier
                .weight(1f)
                .height(baseHeight),
            shape = RoundedCornerShape((27 * scale).dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = androidx.compose.foundation.BorderStroke((1.5 * scale).dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFF3333), Color(0xFFD32F2F), Color(0xFFB71C1C))
                        )
                    )
                    .padding(horizontal = (8 * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                // Relleno de resplandor blanco al deslizar a la derecha
                if (animatedOffset > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(kotlin.math.abs(animatedOffset / 240f).coerceIn(0f, 1f))
                            .align(Alignment.CenterStart)
                            .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape((27 * scale).dp))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { isDragging = true },
                                onDragEnd = {
                                    if (dragOffset > 140f) {
                                        onActivationComplete()
                                    }
                                    isDragging = false
                                    dragOffset = 0f
                                },
                                onDragCancel = {
                                    isDragging = false
                                    dragOffset = 0f
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    val newOffset = dragOffset + dragAmount
                                    dragOffset = newOffset.coerceIn(0f, 240f)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = animatedOffset.dp)
                            .padding(horizontal = (4 * scale).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // IZQUIERDA: CÍRCULO CON SIRENA BLANCA
                        Box(
                            modifier = Modifier
                                .size((34 * scale).dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size((20 * scale).dp)
                            )
                        }

                        Spacer(modifier = Modifier.width((4 * scale).dp))

                        // CENTRO: TEXTO PRINCIPAL Y SECUNDARIOS EN CURSIVA
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "AZUL REQUIERE APOYO",
                                color = Color.White,
                                fontSize = (13.5f * scale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                letterSpacing = 0.3.sp
                            )
                            Text(
                                text = "compartir ubicación",
                                color = Color.White.copy(alpha = 0.95f),
                                fontSize = (11f * scale).sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Desliza a la derecha >>",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = (9.5f * scale).sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.width((4 * scale).dp))

                        // DERECHA: DOS FLECHAS >> EN UN CÍRCULO ROJO LUMINOSO
                        Box(
                            modifier = Modifier
                                .size((34 * scale).dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Deslizar a la derecha",
                                    tint = Color.White,
                                    modifier = Modifier.size((18 * scale).dp)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size((18 * scale).dp)
                                        .offset(x = (-10 * scale).dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TuTurnoDeHoySection(
    uiData: ShiftUiData,
    todayMillis: Long
) {
    val todayStr = remember(todayMillis) {
        SimpleDateFormat("EEE., d MMM.", Locale("es", "ES")).format(todayMillis).uppercase()
    }

    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TU TURNO DE HOY", 
                fontWeight = FontWeight.ExtraBold, 
                color = BluePrimary, 
                fontSize = 15.sp,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = todayStr, 
                fontWeight = FontWeight.Bold, 
                color = BluePrimary, 
                fontSize = 13.sp,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        when {
                            uiData.title.contains("NOCHE") -> Brush.horizontalGradient(colors = listOf(NightShiftBg1, NightShiftBg2, NightShiftBg3))
                            uiData.title.contains("LABORAL 24H") -> Brush.horizontalGradient(colors = listOf(Trabajo24Bg1, Trabajo24Bg3))
                            uiData.title.contains("PRIMER TURNO") || uiData.title == "DISPONIBLE" -> Brush.horizontalGradient(colors = listOf(Color(0xFF5B9BE8), BlueSecondary))
                            else -> Brush.horizontalGradient(colors = listOf(uiData.bgColor, uiData.bgColor))
                        }
                    )
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) { Text(uiData.icon, fontSize = 36.sp) }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val isLaboral24 = uiData.title == "LABORAL 24H" || uiData.title == "DÍA LABORAL"
                        
                        if (isLaboral24) {
                            val fontSizeTitle = if (uiData.title == "DÍA LABORAL") 26.sp else 32.sp 
                            Text(text = "LABORAL 24H", fontWeight = FontWeight.ExtraBold, color = uiData.textColor, fontSize = fontSizeTitle)
                            Spacer(modifier = Modifier.height(4.dp))
                            if (uiData.subturnoPrefix.isNotEmpty()) {
                                Text(text = uiData.subturnoPrefix, fontWeight = FontWeight.Bold, color = uiData.textColor, fontSize = 20.sp)
                            }
                        } else {
                            val is12H = uiData.title == "DÍA" || uiData.title == "NOCHE"
                            val isPrimerTurno = uiData.title.contains("PRIMER TURNO") || uiData.title == "DISPONIBLE"
                            val displayTitle = if (is12H && uiData.subturnoPrefix.isNotEmpty()) "${uiData.subturnoPrefix}${uiData.title}" else if (uiData.subturnoPrefix.isNotEmpty()) "${uiData.subturnoPrefix}\n${uiData.title}" else uiData.title
                            
                            val fs = when {
                                isPrimerTurno -> 22.sp
                                is12H -> 20.sp
                                else -> 32.sp
                            }
                            
                            Text(
                                text = displayTitle, 
                                fontWeight = FontWeight.ExtraBold, 
                                color = uiData.textColor, 
                                fontSize = fs, 
                                maxLines = if (isPrimerTurno) 2 else 1,
                                lineHeight = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        if (uiData.isLibre) {
                            Text(text = "Día de descanso", color = uiData.textColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "${uiData.entradaHora} - ${uiData.salidaHora}", color = uiData.textColor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = uiData.textColor.copy(alpha = 0.8f))
                            }
                            if (uiData.entradaFecha != uiData.salidaFecha) {
                                Text(text = "(${uiData.salidaFecha})", color = uiData.textColor.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProximosTurnosSection(
    turnos: List<Pair<String, ShiftUiData>>,
    onVerTodosClick: () -> Unit = {}
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "PRÓXIMOS TURNOS", fontWeight = FontWeight.ExtraBold, color = BluePrimary, fontSize = 16.sp)
            Text(
                text = "Ver todos >",
                color = BlueSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onVerTodosClick() }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            turnos.forEach { (nombreDia, uiData) ->
                val isDark = uiData.title.contains("NOCHE") || uiData.title.contains("LABORAL 24H") || uiData.title.contains("PRIMER TURNO") || uiData.title == "DISPONIBLE"
                val cardBg = if (isDark) {
                    val colors = when {
                        uiData.title.contains("NOCHE") -> listOf(NightShiftBg1, NightShiftBg2, NightShiftBg3)
                        uiData.title.contains("LABORAL 24H") -> listOf(Trabajo24Bg1, Trabajo24Bg3)
                        else -> listOf(uiData.bgColor, uiData.bgColor)
                    }
                    Brush.verticalGradient(colors)
                } else {
                    Brush.verticalGradient(listOf(uiData.bgColor, uiData.bgColor))
                }

                val titleTextColor = if (isDark) Color.White else uiData.textColor

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(cardBg)
                            .padding(vertical = 16.dp, horizontal = 8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = nombreDia, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = titleTextColor)
                            val fechaCorta = uiData.entradaFecha.substringBefore(",").plus(", ").plus(uiData.entradaFecha.substringAfter(" ").substringBefore(" "))
                            Text(text = fechaCorta, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = titleTextColor.copy(alpha = 0.95f))
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(if (isDark) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                                Text(text = uiData.icon, fontSize = 28.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (uiData.title == "LABORAL 24H" || uiData.title == "DÍA LABORAL") {
                                Text(text = "LABORAL 24H", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = titleTextColor, textAlign = TextAlign.Center)
                                if (uiData.subturnoPrefix.isNotEmpty()) {
                                    Text(text = uiData.subturnoPrefix, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = titleTextColor, textAlign = TextAlign.Center)
                                }
                            } else {
                                val is12H = uiData.title == "DÍA" || uiData.title == "NOCHE"
                                val displayTitle = if (is12H && uiData.subturnoPrefix.isNotEmpty()) "${uiData.subturnoPrefix}${uiData.title}" else if (uiData.subturnoPrefix.isNotEmpty()) "${uiData.subturnoPrefix}\n${uiData.title}" else uiData.title
                                val fs = if (is12H) 12.sp else 14.sp
                                Text(text = displayTitle, fontWeight = FontWeight.ExtraBold, fontSize = fs, color = titleTextColor, textAlign = TextAlign.Center, maxLines = 1)
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            val horaStr = if (uiData.isLibre) "Sin turno" else "${uiData.entradaHora} - ${uiData.salidaHora}"
                            Text(text = horaStr, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = titleTextColor, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun AccesosRapidosSection(
    accesosConfigurados: List<AppFeature>,
    globalUnreadCount: Long = 0L,
    onNavigate: (String) -> Unit, 
    onShowMore: () -> Unit
) {
    // Tomamos los primeros 5 para tener un total de 6 con el botón "Más"
    val safeAccesos = accesosConfigurados.take(5)
    
    val itemsMostrar = mutableListOf<AppFeature>().apply {
        addAll(safeAccesos)
        add(AppFeature("more_action", "Más", Icons.Default.Add, "more_action"))
    }

    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        itemsMostrar.chunked(2).forEach { fila ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fila.forEach { feature ->
                    val isMoreAction = feature.id == "more_action"
                    val isEmergencia = feature.id == "contactos_emergencia"

                    if (isMoreAction) {
                        // BOTÓN "+ MÁS" CON DEGRADADO AZUL Y ELEMENTOS CENTRADOS
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onShowMore() },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            shadowElevation = 2.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF083474), Color(0xFF25BCE5))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Más",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else if (isEmergencia) {
                        // BOTÓN DESTACADO DE CONTACTOS DE EMERGENCIA CON DOBLE BORDE ROJO
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .border(1.2.dp, Color(0xFFEF5350), RoundedCornerShape(18.dp))
                                .padding(2.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { onNavigate(feature.route) },
                                shape = RoundedCornerShape(15.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFEF5350)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = Color(0xFFEF5350),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Contactos de Emergencia",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BluePrimary,
                                            maxLines = 2,
                                            lineHeight = 13.sp,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFEF5350),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(1.dp))
                                        Text(
                                            text = "GPS",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFEF5350)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // BOTÓN ESTÁNDAR DE ACCESO RÁPIDO CON ICONO A LA IZQUIERDA Y TEXTO ALINEADO
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clickable { onNavigate(feature.route) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = feature.icon,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = feature.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary,
                                    maxLines = 2,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )

                                if (feature.id == "permutas" && globalUnreadCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(Color.Red, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (globalUnreadCount > 99) "99+" else globalUnreadCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (fila.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class BottomSheetOption(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

@Composable
fun OpcionesBottomSheet(esAdministrador: Boolean, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val opciones = mutableListOf(
        BottomSheetOption("Contactos de emergencia 📍 GPS", "Respaldo, grupos y avisos directos.", Icons.Default.NotificationsActive, Screen.ConfiguracionSos.route),
        BottomSheetOption("Permutas", "Solicita o busca permutas disponibles.", Icons.Default.SyncAlt, Screen.Permutas.route),
        BottomSheetOption("Mi calendario", "Consultar fechas y turnos.", Icons.Default.CalendarMonth, Screen.Calendario.route),
        BottomSheetOption("Compensatorios", "Permisos, solicitudes y estados.", Icons.Default.Assignment, Screen.Compensatorios.route),
        BottomSheetOption("Novedades", "Avisos y novedades laborales.", Icons.Default.Notifications, Screen.Novedades.route),
        BottomSheetOption("Mis turnos", "Configurar ciclos y horarios.", Icons.Default.FormatListBulleted, Screen.Turnos.route),
        BottomSheetOption("Mis servicios", "Hospitales, garitas y otros puestos.", Icons.Default.Security, Screen.Servicios.route),
        BottomSheetOption("Contactos", "Jefes y compañeros.", Icons.Default.Group, Screen.Contactos.route),
        BottomSheetOption("Chats", "Conversaciones entre usuarios autorizados.", Icons.Default.Chat, Screen.Chats.route),
        BottomSheetOption("Alarmas y recordatorios", "Recordar turnos, firmas y permisos.", Icons.Default.Alarm, Screen.Alarmas.route),
        BottomSheetOption("Clima", "Consultar el pronóstico de la ubicación elegida.", Icons.Default.Cloud, Screen.Clima.route),
        BottomSheetOption("Ayuda", "Consultar asistencia y enviar alertas.", Icons.Default.HelpOutline, Screen.Ayuda.route),
        BottomSheetOption("Configuración", "Preferencias, notificaciones y privacidad.", Icons.Default.Settings, Screen.Configuracion.route),
        // Botón especial para personalizar accesos rápidos
        BottomSheetOption("Personalizar accesos rápidos", "Elige las 5 opciones de Inicio.", Icons.Default.Tune, Screen.PersonalizarAccesos.route)
    )

    if (esAdministrador) {
        opciones.add(BottomSheetOption("Administración", "Gestionar usuarios y accesos.", Icons.Default.AdminPanelSettings, Screen.Administracion.route))
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Más opciones",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = BluePrimary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp) // Espacio al final
        ) {
            // Sección independiente al inicio: ACCESOS INSTITUCIONALES
            item {
                Text(
                    text = "ACCESOS INSTITUCIONALES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BluePrimary,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
            }

            // 1. Gestión Institucional
            item {
                BottomSheetItemRow(
                    BottomSheetOption(
                        title = "Gestión Institucional",
                        subtitle = "Consulta de documentos institucionales",
                        icon = Icons.Default.AccountBalance,
                        route = Screen.GestionInstitucional.route
                    )
                ) {
                    onNavigate(Screen.GestionInstitucional.route)
                }
            }

            // 2. Desprendible de Pago
            item {
                BottomSheetItemRow(
                    BottomSheetOption(
                        title = "Desprendible de Pago",
                        subtitle = "Consulta tu nómina y descarga tus comprobantes de pago",
                        icon = Icons.Default.Receipt,
                        route = Screen.DesprendiblePago.route
                    )
                ) {
                    onNavigate(Screen.DesprendiblePago.route)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(opciones) { opcion ->
                BottomSheetItemRow(opcion) {
                    onNavigate(opcion.route)
                }
            }
        }
    }
}

@Composable
fun BottomSheetItemRow(opcion: BottomSheetOption, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = opcion.icon, contentDescription = null, tint = BluePrimary)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = opcion.title, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = opcion.subtitle, color = TextSecondary, fontSize = 14.sp)
        }
    }
}
