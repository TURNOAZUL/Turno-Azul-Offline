package com.calendarioazulpixel.ui.screens.home

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.domain.model.AppFeature
import com.calendarioazulpixel.domain.model.ContactoItem
import com.calendarioazulpixel.domain.model.FeatureCatalog
import com.calendarioazulpixel.domain.usecase.Compania
import com.calendarioazulpixel.domain.usecase.ShiftCalculator
import com.calendarioazulpixel.domain.usecase.TipoTurno
import com.calendarioazulpixel.domain.usecase.TurnoType
import com.calendarioazulpixel.domain.usecase.safeParseTipoTurno
import com.calendarioazulpixel.domain.usecase.safeParseCompania
import com.calendarioazulpixel.ui.components.ShiftUiData
import com.calendarioazulpixel.ui.components.getShiftUiData
import com.calendarioazulpixel.ui.components.parseTimeToMinutes
import com.calendarioazulpixel.ui.components.formatTo24HourFormat
import com.calendarioazulpixel.ui.components.ProfileAvatarImage
import com.calendarioazulpixel.ui.theme.BackgroundLight
import com.calendarioazulpixel.ui.theme.BlueLight
import com.calendarioazulpixel.ui.theme.BluePrimary
import com.calendarioazulpixel.ui.theme.BlueSecondary
import com.calendarioazulpixel.ui.theme.DayShiftBg
import com.calendarioazulpixel.ui.theme.DayShiftText
import com.calendarioazulpixel.ui.theme.FreeShiftBg
import com.calendarioazulpixel.ui.theme.FreeShiftText
import com.calendarioazulpixel.ui.theme.NightShiftBg1
import com.calendarioazulpixel.ui.theme.NightShiftBg2
import com.calendarioazulpixel.ui.theme.NightShiftBg3
import com.calendarioazulpixel.ui.theme.SurfaceWhite
import com.calendarioazulpixel.ui.theme.TextPrimary
import com.calendarioazulpixel.ui.theme.TextSecondary
import com.calendarioazulpixel.ui.theme.Trabajo24Bg1
import com.calendarioazulpixel.ui.theme.Trabajo24Bg3
import java.util.Date
import com.calendarioazulpixel.ui.navigation.Screen
import com.calendarioazulpixel.util.SosContactResult
import com.calendarioazulpixel.util.SosLocationResult
import com.calendarioazulpixel.util.SosManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    
    // Ticker en vivo para reloj y contadores en tiempo real (America/Bogota / Reloj Android)
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    
    // Actualización automática al enfocar/reanudar la pantalla o desbloquear el teléfono
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                currentTimeMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(10000L) // Recalcula cada 10 segundos
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    // Unread count de chats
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
    val tipoTurno = safeParseTipoTurno(tipoTurnoActivoStr)

    // Configuración 12Hx24H
    val compania12Str by preferencesRepository.companiaSeleccionada.collectAsState(initial = "AMARILLA")
    val compania12 = safeParseCompania(compania12Str, Compania.AMARILLA)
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
    val compania24 = safeParseCompania(compania24Str, Compania.AZUL)
    val entrada24 by preferencesRepository.entrada24.collectAsState(initial = "6:00 AM")
    val salida24 by preferencesRepository.salida24.collectAsState(initial = "6:00 AM")
    
    val sub24 by preferencesRepository.subturno24.collectAsState(initial = "2/4")
    val ref24 by preferencesRepository.fechaRefSubturno24.collectAsState(initial = 0L)
    
    // Configuración 10Dx5D
    val compania10Str by preferencesRepository.compania10Seleccionada.collectAsState(initial = "ORION")
    val compania10 = safeParseCompania(compania10Str, Compania.ORION)
    val entrada10 by preferencesRepository.entrada10.collectAsState(initial = "7:00 AM")
    val salida10 by preferencesRepository.salida10.collectAsState(initial = "7:00 PM")
    
    // Compañía activa según el tipo de turno
    val compania = when (tipoTurno) {
        TipoTurno.DOCE_VEINTICUATRO -> compania12
        TipoTurno.VEINTICUATRO_CUARENTA_OCHO -> compania24
        TipoTurno.DIEZ_CINCO -> compania10
    }

    // Día base de hoy
    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayMillis = todayCal.timeInMillis

    // Datos del turno de hoy
    val todayUiData = getShiftUiData(
        todayMillis, tipoTurno, compania, 
        dEntrada, dSalida, nEntrada, nSalida, 
        entrada24, salida24,
        entrada10, salida10,
        subDia, subNoche, refDia, refNoche,
        sub24, ref24
    )

    // Datos del turno de ayer y anteayer (para calcular la ventana exacta de 24h de descanso)
    val ayerMillis = todayMillis - 86400000L
    val ayerUiData = getShiftUiData(
        ayerMillis, tipoTurno, compania,
        dEntrada, dSalida, nEntrada, nSalida,
        entrada24, salida24,
        entrada10, salida10,
        subDia, subNoche, refDia, refNoche,
        sub24, ref24
    )

    val anteAyerMillis = todayMillis - (2 * 86400000L)
    val anteAyerUiData = getShiftUiData(
        anteAyerMillis, tipoTurno, compania,
        dEntrada, dSalida, nEntrada, nSalida,
        entrada24, salida24,
        entrada10, salida10,
        subDia, subNoche, refDia, refNoche,
        sub24, ref24
    )

    // Determinar los próximos días de la rotación cronológica real (incluyendo hoy)
    val proximosDiasRotacion = remember(todayMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24) {
        val list = mutableListOf<Pair<String, ShiftUiData>>()
        val cal = todayCal.clone() as Calendar
        val format = SimpleDateFormat("EEE, d MMM", Locale("es", "ES"))
        for (offset in 0..4) {
            val checkMillis = todayMillis + (offset * 86400000L)
            val uiData = getShiftUiData(checkMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24)
            val dayName = if (offset == 0) "Hoy" else if (offset == 1) "Mañana" else {
                val calCheck = cal.clone() as Calendar
                calCheck.add(Calendar.DAY_OF_YEAR, offset)
                format.format(calCheck.timeInMillis).replaceFirstChar { it.uppercase() }
            }
            list.add(Pair(dayName, uiData))
        }
        list
    }

    val appColorsMain = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(appColorsMain.background)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp) 
        ) {
            HeaderSection(
                avatarTipo = perfilAvatarTipo,
                avatarPath = perfilAvatarPath,
                onProfileClick = { onNavigate(Screen.Perfil.route) }
            )
            Spacer(modifier = Modifier.height(16.dp)) 
            CompaniaIndicador(compania = compania, tipoTurno = tipoTurno)
            Spacer(modifier = Modifier.height(12.dp)) 

            // TARJETA PRINCIPAL: TURNO DE HOY (FECHA OFICIAL DEL CALENDARIO + FOTO DEL FUNCIONARIO)
            TurnoHoyCard(
                todayUiData = todayUiData,
                nowMillis = currentTimeMillis,
                todayMillis = todayMillis,
                avatarTipo = perfilAvatarTipo,
                avatarPath = perfilAvatarPath,
                onProfileClick = { onNavigate(Screen.Perfil.route) }
            )
            Spacer(modifier = Modifier.height(16.dp))

            // SECCIÓN DE 3 TARJETAS: PRÓXIMOS TURNOS
            ProximosTurnosSection(
                proximosWorkShifts = proximosDiasRotacion
            )
            Spacer(modifier = Modifier.height(16.dp))

            // ACCESOS RÁPIDOS
            if (quickAccessFeatures.isNotEmpty()) {
                AccesosRapidosSection(
                    accesosConfigurados = quickAccessFeatures,
                    globalUnreadCount = globalUnreadCount,
                    onNavigate = onNavigate,
                    onShowMore = { onNavigate(Screen.MasOpciones.route) }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// COMPONENTE TARJETA PRINCIPAL: TURNO DE HOY (CON ENCABEZADO TRIPLE: SECCIÓN | FECHA | HORA 24H)
// -----------------------------------------------------------------------------------------
@Composable
private fun TurnoHoyCard(
    todayUiData: ShiftUiData,
    nowMillis: Long,
    todayMillis: Long,
    avatarTipo: String = "ESCUDO",
    avatarPath: String = "",
    onProfileClick: () -> Unit = {}
) {
    val appColors = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    val isLibre = todayUiData.isLibre
    val isNoche = todayUiData.title.contains("NOCHE")

    val cardBorder = if (isLibre) appColors.freeShiftBg else if (isNoche) appColors.nightShiftBg2 else appColors.borderAccent
    val textColor = if (isLibre) appColors.freeShiftText else if (isNoche) appColors.nightShiftText else appColors.dayShiftText

    val cardBrush = if (isNoche) {
        Brush.horizontalGradient(listOf(appColors.nightShiftBg1, appColors.nightShiftBg2, appColors.nightShiftBg3))
    } else if (isLibre) {
        Brush.horizontalGradient(listOf(appColors.freeShiftBg, appColors.freeShiftBg))
    } else {
        Brush.horizontalGradient(listOf(appColors.dayShiftBg, appColors.dayShiftBg))
    }

    val displayTitle = if (isLibre) {
        "LIBRE"
    } else if (todayUiData.subturnoPrefix.isNotBlank()) {
        "${todayUiData.subturnoPrefix}${todayUiData.title}"
    } else todayUiData.title

    // HORA LOCAL DEL DISPOSITIVO EN TIEMPO REAL (RECALCULA CADA 10 SEGUNDOS OFFLINE)
    var currentClockTime by remember { mutableStateOf(getFormattedCurrentTime24h()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentClockTime = getFormattedCurrentTime24h()
            kotlinx.coroutines.delay(10000L)
        }
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        // Pestaña de Encabezado Superior con 3 Secciones (SECCIÓN | FECHA | HORA 24H)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(cardBrush)
                .border(1.dp, cardBorder, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // IZQUIERDA: ICONO + TURNO DE HOY
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "TURNO DE HOY",
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    fontSize = 12.sp
                )
            }

            Text("|", color = textColor.copy(alpha = 0.5f), fontSize = 12.sp)

            // CENTRO: ICONO + FECHA ABREVIADA
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = todayUiData.entradaFecha,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    fontSize = 12.sp
                )
            }

            Text("|", color = textColor.copy(alpha = 0.5f), fontSize = 12.sp)

            // DERECHA: ICONO RELOJ + HORA EN TIEMPO REAL 24H
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = currentClockTime,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    fontSize = 13.sp
                )
            }
        }

        // Cuerpo de Tarjeta Principal
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(1.2.dp, cardBorder),
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBrush, RoundedCornerShape(topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatarImage(
                        avatarTipo = avatarTipo,
                        avatarPath = avatarPath,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable { onProfileClick() },
                        backgroundColor = Color.White.copy(alpha = 0.95f),
                        borderWidth = 2.5.dp,
                        borderColor = Color.White
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

private data class ProximoEventoUi(
    val title: String,
    val isNoche: Boolean,
    val isLibre: Boolean,
    val icon: String,
    val tag: String,
    val entFecha: String,
    val entHora: String,
    val salHora: String,
    val salFecha: String
)

// -----------------------------------------------------------------------------------------
// COMPONENTE SECCIÓN PRÓXIMOS TURNOS: EN UN MARCO CONTENEDOR AZUL SEGÚN REFERENCIA IMAGEN 2
// -----------------------------------------------------------------------------------------
@Composable
private fun ProximosTurnosSection(
    proximosWorkShifts: List<Pair<String, ShiftUiData>>
) {
    val appColors = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    // Tomar los 3 eventos siguientes DESPUÉS de hoy (drop(1).take(3))
    val tresProximosEventos = remember(proximosWorkShifts) {
        proximosWorkShifts.drop(1).take(3).map { (_, shift) ->
            val title = if (shift.isLibre) "LIBRE" else if (shift.subturnoPrefix.isNotBlank()) "${shift.subturnoPrefix}${shift.title}" else shift.title
            val isNoche = shift.title.contains("NOCHE")
            val isLibreEvent = shift.isLibre
            val tagStr = if (isLibreEvent) "Descanso" else if (isNoche) "Turno Noche" else "Turno Día"

            ProximoEventoUi(
                title = title,
                isNoche = isNoche,
                isLibre = isLibreEvent,
                icon = shift.icon,
                tag = tagStr,
                entFecha = shift.entradaFecha,
                entHora = shift.entradaHora,
                salHora = shift.salidaHora,
                salFecha = shift.salidaFecha
            )
        }
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        // Pestaña de Encabezado Azul Suave
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(Color(0xFFE3F2FD))
                .border(1.dp, Color(0xFF90CAF9), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = Color(0xFF1565C0),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "PRÓXIMOS TURNOS",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1565C0),
                fontSize = 13.sp
            )
        }

        // MARCO CONTENEDOR EXTERIOR DE LAS 3 TARJETAS (Imagen 2)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF3FA)),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF90CAF9)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tresProximosEventos.forEach { evento ->
                    val isNoche = evento.isNoche
                    val isLibre = evento.isLibre

                    val cardBorder = if (isLibre) appColors.freeShiftBg else if (isNoche) appColors.nightShiftBg2 else appColors.borderAccent
                    
                    val textColor = if (isLibre) appColors.freeShiftText else if (isNoche) appColors.nightShiftText else appColors.dayShiftText
                    val iconTint = textColor

                    val cardBrush = if (isNoche) {
                        Brush.horizontalGradient(listOf(appColors.nightShiftBg1, appColors.nightShiftBg2, appColors.nightShiftBg3))
                    } else if (isLibre) {
                        Brush.horizontalGradient(listOf(appColors.freeShiftBg, appColors.freeShiftBg))
                    } else {
                        Brush.horizontalGradient(listOf(appColors.dayShiftBg, appColors.dayShiftBg))
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBrush, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // COLUMNA IZQUIERDA: ICONO + SUBTURNO (Sin subtítulos ni badges inferiores)
                                Row(
                                    modifier = Modifier.weight(1.35f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.9f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(evento.icon, fontSize = 22.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    if (isLibre) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "LIBRE ",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                color = textColor
                                            )
                                            Text(
                                                text = "(descanso)",
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp,
                                                color = textColor.copy(alpha = 0.9f)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = evento.title,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.5.sp,
                                            color = textColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                // SEPARADOR VERTICAL
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(36.dp)
                                        .background(Color.White.copy(alpha = 0.6f))
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                // COLUMNA DERECHA: FECHA
                                Row(
                                    modifier = Modifier.weight(0.65f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = evento.entFecha,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = textColor,
                                        maxLines = 1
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

// -----------------------------------------------------------------------------------------
// COMPONENTE TARJETA 3: SECUENCIA DE SUBTURNOS (CHIPS INTERACTIVOS Y FLECHAS)
// -----------------------------------------------------------------------------------------
@Composable
private fun SecuenciaSubturnosSection(
    subDia: String,
    subNoche: String,
    todayUiData: ShiftUiData
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        // Pestaña de Encabezado Violeta Suave
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(Color(0xF3E5F5))
                .border(1.dp, Color(0xFFCE93D8), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Autorenew,
                contentDescription = null,
                tint = Color(0xFF6A1B9A),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "SECUENCIA DE SUBTURNOS",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF6A1B9A),
                fontSize = 13.sp
            )
        }

        // Cuerpo de Tarjeta Violeta / Blanco
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF7FC)),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFCE93D8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeSubPrefix = todayUiData.subturnoPrefix.trim()

                // Chip 1: 1.º Noche
                SubturnoChip(
                    label = "1.º Noche",
                    isActive = activeSubPrefix.contains("1"),
                    bgColor = Color(0xFFE3F2FD),
                    activeColor = Color(0xFFC8E6C9)
                )

                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))

                // Chip 2: 2.º Día
                SubturnoChip(
                    label = "2.º Día",
                    isActive = activeSubPrefix.contains("2"),
                    bgColor = Color(0xFFC8E6C9),
                    activeColor = Color(0xFFC8E6C9)
                )

                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))

                // Chip 3: 4.º Noche
                SubturnoChip(
                    label = "4.º Noche",
                    isActive = activeSubPrefix.contains("4"),
                    bgColor = Color(0xFFE3F2FD),
                    activeColor = Color(0xFFC8E6C9)
                )

                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))

                // Chip 4: 3.º Día
                SubturnoChip(
                    label = "3.º Día",
                    isActive = activeSubPrefix.contains("3"),
                    bgColor = Color(0xFFFFF9C4),
                    activeColor = Color(0xFFC8E6C9)
                )
            }
        }
    }
}

@Composable
private fun SubturnoChip(
    label: String,
    isActive: Boolean,
    bgColor: Color,
    activeColor: Color
) {
    Surface(
        color = if (isActive) activeColor else bgColor,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isActive) Color(0xFF2E7D32) else Color.Transparent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) Color(0xFF1B5E20) else TextPrimary
            )
            if (isActive) {
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun HeaderSection(avatarTipo: String, avatarPath: String, onProfileClick: () -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    val perfilEstablecimiento by repository.perfilEstablecimiento.collectAsState(initial = "cali")
    val connectivityObserver = remember { com.calendarioazulpixel.util.NetworkConnectivityObserver(context) }
    val status by connectivityObserver.observe().collectAsState(initial = com.calendarioazulpixel.util.ConnectivityStatus.Available)
    
    val appColorsHeader = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF041126),
                        Color(0xFF0A2B5E),
                        appColorsHeader.primary,
                        Color(0xFFE65100).copy(alpha = 0.25f)
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // NOMBRE DEL SISTEMA CENTRADO (SIN IMÁGENES A LOS LADOS)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Turno Azul",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // FILA INFERIOR: DATOS REALES DEL USUARIO Y CONEXIÓN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AssignmentInd,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Código de usuario: 104578",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (perfilEstablecimiento.isNotBlank()) perfilEstablecimiento else "cali",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // INDICADOR DE CONEXIÓN (CÁPSULA CON BORDE CIAN Y PUNTO VERDE)
                Surface(
                    color = Color.Black.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.45f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        val isConnected = status == com.calendarioazulpixel.util.ConnectivityStatus.Available
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) Color(0xFF00E676) else Color.Red)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isConnected) "Conectado" else "Sin conexión",
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompaniaIndicador(compania: Compania, tipoTurno: TipoTurno) {
    val appColorsComp = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    val color = when (compania) {
        Compania.AMARILLA -> Color(0xFFFFD54F)
        Compania.ROJA -> Color(0xFFEF5350)
        Compania.AZUL -> Color(0xFF42A5F5)
        Compania.ORION -> Color(0xFF9575CD)
        Compania.BRAVO -> Color(0xFF4DB6AC)
    }
    val nombre = "C. ${compania.name.lowercase().replaceFirstChar { it.uppercase() }}"

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("COMPAÑÍA CONFIGURADA:", fontSize = 12.sp, color = appColorsComp.textPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(4.dp))
            Text(nombre, fontSize = 14.sp, color = appColorsComp.textPrimary, fontWeight = FontWeight.Bold)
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
fun AccesosRapidosSection(
    accesosConfigurados: List<AppFeature>,
    globalUnreadCount: Long = 0L,
    onNavigate: (String) -> Unit, 
    onShowMore: () -> Unit
) {
    val appColors = com.calendarioazulpixel.ui.theme.LocalAppColors.current
    val safeAccesos = accesosConfigurados.take(5)
    
    val itemsMostrar = mutableListOf<AppFeature>().apply {
        addAll(safeAccesos)
        add(AppFeature("more_action", "Más", Icons.Default.Add, "more_action"))
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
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
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onShowMore() },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, appColors.borderAccent),
                            shadowElevation = 2.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(appColors.btnMasBg, appColors.secondary)
                                        )
                                    )
                                    .padding(horizontal = 12.dp),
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
                                colors = CardDefaults.cardColors(containerColor = appColors.btnEmergenciaBg),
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
                                            color = appColors.textPrimary,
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
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clickable { onNavigate(feature.route) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = appColors.btnCompensatoriosBg),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, appColors.borderAccent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = feature.icon,
                                    contentDescription = null,
                                    tint = appColors.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feature.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = appColors.textPrimary,
                                    maxLines = 2,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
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

data class BottomSheetOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun BottomSheetItemRow(
    option: BottomSheetOption,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                if (option.subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = option.subtitle,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary.copy(alpha = 0.5f)
            )
        }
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
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.width((4 * scale).dp))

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

private fun getFormattedCurrentTime24h(): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date())
}
