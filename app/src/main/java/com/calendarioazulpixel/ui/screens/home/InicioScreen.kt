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
import com.calendarioazulpixel.ui.components.ShiftUiData
import com.calendarioazulpixel.ui.components.getShiftUiData
import com.calendarioazulpixel.ui.components.parseTimeToMinutes
import com.calendarioazulpixel.ui.components.ProfileAvatarImage
import com.calendarioazulpixel.ui.navigation.Screen
import com.calendarioazulpixel.ui.theme.BackgroundLight
import com.calendarioazulpixel.ui.theme.BlueLight
import com.calendarioazulpixel.ui.theme.BluePrimary
import com.calendarioazulpixel.ui.theme.BlueSecondary
import com.calendarioazulpixel.ui.theme.DayShiftBg
import com.calendarioazulpixel.ui.theme.DayShiftText
import com.calendarioazulpixel.ui.theme.FreeShiftBg
import com.calendarioazulpixel.ui.theme.FreeShiftText
import com.calendarioazulpixel.ui.theme.Libre24Bg
import com.calendarioazulpixel.ui.theme.Libre24Text
import com.calendarioazulpixel.ui.theme.NightShiftBg1
import com.calendarioazulpixel.ui.theme.NightShiftBg2
import com.calendarioazulpixel.ui.theme.NightShiftBg3
import com.calendarioazulpixel.ui.theme.SurfaceWhite
import com.calendarioazulpixel.ui.theme.TextPrimary
import com.calendarioazulpixel.ui.theme.TextSecondary
import com.calendarioazulpixel.ui.theme.Trabajo24Bg1
import com.calendarioazulpixel.ui.theme.Trabajo24Bg3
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
    
    // Ticker en vivo para cuenta regresiva en tiempo real
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10000L) // Actualiza cada 10 segundos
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

    // Datos del turno de ayer (para identificar si viene saliendo de turno de noche)
    val ayerMillis = todayMillis - 86400000L
    val ayerUiData = getShiftUiData(
        ayerMillis, tipoTurno, compania,
        dEntrada, dSalida, nEntrada, nSalida,
        entrada24, salida24,
        entrada10, salida10,
        subDia, subNoche, refDia, refNoche,
        sub24, ref24
    )

    // Determinar los próximos días de la rotación cronológica real (incluyendo libres)
    val proximosDiasRotacion = remember(todayMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24) {
        val list = mutableListOf<Pair<String, ShiftUiData>>()
        val cal = todayCal.clone() as Calendar
        val format = SimpleDateFormat("EEE, d MMM", Locale("es", "ES"))
        for (offset in 1..4) {
            val checkMillis = todayMillis + (offset * 86400000L)
            val uiData = getShiftUiData(checkMillis, tipoTurno, compania, dEntrada, dSalida, nEntrada, nSalida, entrada24, salida24, entrada10, salida10, subDia, subNoche, refDia, refNoche, sub24, ref24)
            val dayName = if (offset == 1) "Mañana" else {
                val calCheck = cal.clone() as Calendar
                calCheck.add(Calendar.DAY_OF_YEAR, offset)
                format.format(calCheck.timeInMillis).replaceFirstChar { it.uppercase() }
            }
            list.add(Pair(dayName, uiData))
        }
        list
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
            Spacer(modifier = Modifier.height(12.dp)) 

            // TARJETA 1: TU ESTADO ACTUAL (TRABAJANDO / LIBRE)
            EstadoActualSection(
                todayUiData = todayUiData,
                ayerUiData = ayerUiData,
                nowMillis = currentTimeMillis,
                todayMillis = todayMillis
            )
            Spacer(modifier = Modifier.height(14.dp))

            // TARJETA 2: PRÓXIMO TURNO Y CUENTA REGRESIVA
            ProximoTurnoSection(
                todayUiData = todayUiData,
                proximosWorkShifts = proximosDiasRotacion,
                nowMillis = currentTimeMillis,
                todayMillis = todayMillis
            )
            Spacer(modifier = Modifier.height(20.dp))

            // SECCIÓN PRÓXIMOS TURNOS (2 TARJETAS HORIZONTALES CON SECUENCIA REAL)
            ProximosTurnosProcesadosSection(
                turnos = proximosDiasRotacion.drop(1).take(2),
                onVerTodosClick = { onNavigate(Screen.Calendario.route) }
            )
            Spacer(modifier = Modifier.height(24.dp)) 
            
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
// COMPONENTE TARJETA 1: TU ESTADO ACTUAL
// -----------------------------------------------------------------------------------------
@Composable
private fun EstadoActualSection(
    todayUiData: ShiftUiData,
    ayerUiData: ShiftUiData,
    nowMillis: Long,
    todayMillis: Long
) {
    val dateFormater = remember { SimpleDateFormat("EEE., d MMM.", Locale("es", "ES")) }
    val todayDateStr = remember(todayMillis) { dateFormater.format(todayMillis).uppercase() }

    // Evaluación de si el usuario está activamente en horario laboral
    val isWorkingNow = remember(nowMillis, todayUiData) {
        if (todayUiData.isLibre) false
        else {
            val startMin = parseTimeToMinutes(todayUiData.entradaHora)
            val endMin = parseTimeToMinutes(todayUiData.salidaHora)
            val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val nowMin = calNow.get(Calendar.HOUR_OF_DAY) * 60 + calNow.get(Calendar.MINUTE)

            if (startMin < endMin) {
                nowMin in startMin until endMin
            } else {
                // Cruza medianoche (ej. turno de noche 18:00 a 06:00)
                nowMin >= startMin || nowMin < endMin
            }
        }
    }

    val subturnoLegible = if (todayUiData.subturnoPrefix.isNotBlank()) {
        "${todayUiData.subturnoPrefix}${todayUiData.title}"
    } else todayUiData.title

    Column(modifier = Modifier.padding(horizontal = 30.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TU ESTADO ACTUAL",
                fontWeight = FontWeight.ExtraBold,
                color = BluePrimary,
                fontSize = 15.sp
            )
            Text(
                text = todayDateStr,
                fontWeight = FontWeight.Bold,
                color = BluePrimary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isWorkingNow) {
            // TARJETA TRABAJANDO (Tonalidad Azul Institucional con borde fino)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, BlueSecondary.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(BluePrimary, BlueSecondary)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(todayUiData.icon, fontSize = 26.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "TRABAJANDO",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = subturnoLegible,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = Color.White,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${todayUiData.entradaHora} - ${todayUiData.salidaHora}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.95f)
                            )
                            Text(
                                text = "En tu turno asignado",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        } else {
            // TARJETA LIBRE (Verde pastel exacto del calendario con borde verde fino)
            val ultimoTurnoCompletado = remember(ayerUiData, todayUiData) {
                if (!ayerUiData.isLibre) {
                    val pref = if (ayerUiData.subturnoPrefix.isNotBlank()) ayerUiData.subturnoPrefix else ""
                    "${pref}${ayerUiData.title}"
                } else if (!todayUiData.isLibre) {
                    val pref = if (todayUiData.subturnoPrefix.isNotBlank()) todayUiData.subturnoPrefix else ""
                    "${pref}${todayUiData.title}"
                } else {
                    "3.º TURNO DÍA"
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FreeShiftBg),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFA5D6A7)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🧍", fontSize = 26.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            // IGUALDAD TIPOGRÁFICA EXACTA CON PRÓXIMO TURNO: 20.sp, ExtraBold
                            Text(
                                text = "LIBRE",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = FreeShiftText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            // TEXTO SECUNDARIO SIN NEGRILLA
                            Text(
                                text = "Descanso por 24 horas",
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = FreeShiftText.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Turno finalizado: $ultimoTurnoCompletado",
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = FreeShiftText.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// COMPONENTE TARJETA 2: PRÓXIMO TURNO CON FRANJA AMARILLA DE CUENTA REGRESIVA
// -----------------------------------------------------------------------------------------
@Composable
private fun ProximoTurnoSection(
    todayUiData: ShiftUiData,
    proximosWorkShifts: List<Pair<String, ShiftUiData>>,
    nowMillis: Long,
    todayMillis: Long
) {
    val isWorkingNow = remember(nowMillis, todayUiData) {
        if (todayUiData.isLibre) false
        else {
            val startMin = parseTimeToMinutes(todayUiData.entradaHora)
            val endMin = parseTimeToMinutes(todayUiData.salidaHora)
            val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val nowMin = calNow.get(Calendar.HOUR_OF_DAY) * 60 + calNow.get(Calendar.MINUTE)

            if (startMin < endMin) {
                nowMin in startMin until endMin
            } else {
                nowMin >= startMin || nowMin < endMin
            }
        }
    }

    // Cálculo del tiempo para la cuenta regresiva en milisegundos
    val targetTimeMillis = remember(nowMillis, isWorkingNow, todayUiData, proximosWorkShifts) {
        if (isWorkingNow) {
            val calSalida = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val exitMin = parseTimeToMinutes(todayUiData.salidaHora)
            calSalida.set(Calendar.HOUR_OF_DAY, exitMin / 60)
            calSalida.set(Calendar.MINUTE, exitMin % 60)
            calSalida.set(Calendar.SECOND, 0)
            if (calSalida.timeInMillis <= nowMillis) {
                calSalida.add(Calendar.DAY_OF_YEAR, 1)
            }
            calSalida.timeInMillis
        } else {
            val nextShift = proximosWorkShifts.firstOrNull()?.second
            if (nextShift != null) {
                val startMin = parseTimeToMinutes(nextShift.entradaHora)
                val calEntrada = Calendar.getInstance().apply { timeInMillis = todayMillis }
                calEntrada.set(Calendar.HOUR_OF_DAY, startMin / 60)
                calEntrada.set(Calendar.MINUTE, startMin % 60)
                calEntrada.set(Calendar.SECOND, 0)
                if (calEntrada.timeInMillis <= nowMillis) {
                    calEntrada.add(Calendar.DAY_OF_YEAR, 1)
                }
                calEntrada.timeInMillis
            } else {
                nowMillis + 3600000L
            }
        }
    }

    val countdownText = remember(nowMillis, targetTimeMillis) {
        val diff = (targetTimeMillis - nowMillis).coerceAtLeast(0L)
        val minutes = (diff / (1000 * 60)) % 60
        val hours = (diff / (1000 * 60 * 60)) % 24
        val days = diff / (1000 * 60 * 60 * 24)

        if (days > 0) {
            "${days}d ${hours}h ${minutes}m"
        } else {
            "${hours}h ${minutes}m"
        }
    }

    Column(modifier = Modifier.padding(horizontal = 30.dp)) {
        Text(
            text = "PRÓXIMO TURNO",
            fontWeight = FontWeight.ExtraBold,
            color = BluePrimary,
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        val nextShift = proximosWorkShifts.firstOrNull()?.second
        val isNextDayShift = nextShift?.title?.contains("DÍA") == true || nextShift?.title == "DÍA LABORAL"
        val isNextNightShift = nextShift?.title?.contains("NOCHE") == true

        val cardBg = when {
            isWorkingNow -> FreeShiftBg
            isNextDayShift -> DayShiftBg
            isNextNightShift -> Color.Transparent // Usaremos gradient abajo
            else -> FreeShiftBg
        }

        val textColor = when {
            isWorkingNow -> FreeShiftText
            isNextDayShift -> DayShiftText
            isNextNightShift -> Color.White
            else -> FreeShiftText
        }

        val cardBorder = when {
            isWorkingNow -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFA5D6A7))
            isNextDayShift -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFFE082))
            isNextNightShift -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF0879BD).copy(alpha = 0.6f))
            else -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFA5D6A7))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = cardBorder,
            colors = CardDefaults.cardColors(containerColor = if (isNextNightShift && !isWorkingNow) Color.Transparent else cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNextNightShift && !isWorkingNow) {
                            Modifier.background(
                                Brush.horizontalGradient(
                                    colors = listOf(NightShiftBg1, NightShiftBg2, NightShiftBg3)
                                )
                            )
                        } else Modifier
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isWorkingNow) {
                        // SI ESTÁ TRABAJANDO: EL PRÓXIMO ESTADO ES LIBRE
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🧍", fontSize = 24.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LIBRE (DESCANSO)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = FreeShiftText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Comienza descanso por 24 horas al finalizar turno",
                                    fontSize = 12.sp,
                                    color = FreeShiftText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    } else {
                        // SI ESTÁ LIBRE: EL PRÓXIMO ESTADO ES EL SIGUIENTE TURNO LABORAL
                        val subturnoLegible = if (nextShift != null && nextShift.subturnoPrefix.isNotBlank()) {
                            "${nextShift.subturnoPrefix}${nextShift.title}"
                        } else nextShift?.title ?: "Siguiente turno"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(nextShift?.icon ?: "💼", fontSize = 24.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subturnoLegible,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${nextShift?.entradaFecha ?: "Mañana"} • ${nextShift?.entradaHora ?: ""} - ${nextShift?.salidaHora ?: ""}",
                                    fontSize = 12.sp,
                                    color = textColor.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // FRANJA AMARILLA DE CUENTA REGRESIVA
                    Surface(
                        color = Color(0xFFFFF8E1),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF5D4037),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isWorkingNow) "Empieza descanso en: " else "Comienza turno en: ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5D4037)
                            )
                            Text(
                                text = countdownText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF3E2723)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// COMPONENTE SECCIÓN: PRÓXIMOS TURNOS (2 TARJETAS HORIZONTALES CON SECUENCIA REAL)
// -----------------------------------------------------------------------------------------
@Composable
fun ProximosTurnosProcesadosSection(
    turnos: List<Pair<String, ShiftUiData>>,
    onVerTodosClick: () -> Unit = {}
) {
    Column(modifier = Modifier.padding(horizontal = 30.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "PRÓXIMOS TURNOS", fontWeight = FontWeight.ExtraBold, color = BluePrimary, fontSize = 15.sp)
            Text(
                text = "Ver todos >",
                color = BlueSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onVerTodosClick() }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            turnos.take(2).forEach { (nombreDia, uiData) ->
                val isNightShift = uiData.title.contains("NOCHE")
                val isDayShift = uiData.title.contains("DÍA") || uiData.title == "DÍA LABORAL"
                val isLibre = uiData.isLibre

                val cardBg = when {
                    isNightShift -> Color.Transparent
                    isDayShift -> DayShiftBg
                    isLibre -> FreeShiftBg
                    else -> FreeShiftBg
                }

                val textColor = when {
                    isNightShift -> Color.White
                    isDayShift -> DayShiftText
                    isLibre -> FreeShiftText
                    else -> FreeShiftText
                }

                val cardBorder = when {
                    isNightShift -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF0879BD).copy(alpha = 0.6f))
                    isDayShift -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFFE082))
                    else -> androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFA5D6A7))
                }

                val subturnoLegible = if (isLibre) "LIBRE" else if (uiData.subturnoPrefix.isNotBlank()) {
                    "${uiData.subturnoPrefix}${uiData.title}"
                } else uiData.title

                val horarioODescripcion = if (isLibre) "Descanso por 24 horas" else "${uiData.entradaHora} - ${uiData.salidaHora}"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVerTodosClick() },
                    shape = RoundedCornerShape(16.dp),
                    border = cardBorder,
                    colors = CardDefaults.cardColors(containerColor = if (isNightShift) Color.Transparent else cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isNightShift) {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            colors = listOf(NightShiftBg1, NightShiftBg2, NightShiftBg3)
                                        )
                                    )
                                } else Modifier
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // ZONA 1: FECHA CON ICONO DE CALENDARIO
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.width(95.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    tint = textColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val fechaCorta = if (nombreDia == "Mañana") "Mañana" else uiData.entradaFecha
                                Text(
                                    text = fechaCorta,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }

                            // ZONA 2: SEPARADOR VERTICAL
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(textColor.copy(alpha = 0.25f))
                            )
                            Spacer(modifier = Modifier.width(12.dp))

                            // ZONA 3: CONTENIDO (ICONO + TITULO Y HORARIO)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = uiData.icon, fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subturnoLegible,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = textColor,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = horarioODescripcion,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }

                            // FLECHA DISCRETA DE NAVEGACIÓN A LA DERECHA
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = textColor.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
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
            .background(Brush.verticalGradient(colors = listOf(NightShiftBg1, NightShiftBg2, NightShiftBg3)))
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
                    backgroundColor = Color.White.copy(alpha = 0.25f),
                    borderWidth = 2.5.dp,
                    borderColor = Color.White
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AssignmentInd, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Código de usuario: 104578", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Patio de Seguridad", color = Color.White.copy(alpha = 0.95f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            
            // Indicador de conexión (Offline First)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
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
                    color = Color.White,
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
fun AccesosRapidosSection(
    accesosConfigurados: List<AppFeature>,
    globalUnreadCount: Long = 0L,
    onNavigate: (String) -> Unit, 
    onShowMore: () -> Unit
) {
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
                                        Brush.horizontalGradient(
                                            colors = listOf(BluePrimary, BlueSecondary)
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
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = feature.icon,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feature.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary,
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
                                fontSize = (9.5f * scale).sp,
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

