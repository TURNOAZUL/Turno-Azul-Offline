package com.calendarioazulpixel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ModeNight
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.domain.model.AlarmConfig
import com.calendarioazulpixel.domain.model.FutureAlarmDates
import com.calendarioazulpixel.domain.usecase.Compania
import com.calendarioazulpixel.domain.usecase.TipoTurno
import com.calendarioazulpixel.ui.theme.BluePrimary
import com.calendarioazulpixel.util.AlarmSyncManager
import com.calendarioazulpixel.util.TurnoAlarmUtils
import kotlinx.coroutines.launch

data class NextAlarmResult(
    val name: String,
    val triggerTime: Long,
    val text: String
)

fun calculateAlarmNextTriggerTime(
    alarmId: String,
    config: AlarmConfig,
    is24x48: Boolean,
    futureAlarms12x24: FutureAlarmDates?,
    futureAlarms24x48: FutureAlarmDates?
): Long? {
    val now = System.currentTimeMillis()
    if (!config.enabled) return null

    if (alarmId == "dia" || alarmId == "noche") {
        val dates = if (alarmId == "dia") futureAlarms12x24?.diaAlarms else futureAlarms12x24?.nocheAlarms
        if (dates != null) {
            for (date in dates) {
                val ts = AlarmSyncManager.createTimestamp(date, config)
                if (ts > now) return ts
            }
        }
        return null
    }

    if (alarmId == "laboral_24") {
        val dates = futureAlarms24x48?.laboral24Alarms
        if (dates != null) {
            for (date in dates) {
                val ts = AlarmSyncManager.createTimestamp(date, config)
                if (ts > now) return ts
            }
        }
        return null
    }

    if (alarmId == "primer_turno_24") {
        val dates = futureAlarms24x48?.primerTurno24Alarms
        if (dates != null) {
            for (date in dates) {
                val ts = AlarmSyncManager.createTimestamp(date, config)
                if (ts > now) return ts
            }
        }
        return null
    }

    // General or custom alarms
    return AlarmSyncManager.calculateNextTriggerTime(config).let { if (it > now) it else null }
}

fun getNextActiveAlarmInfo(
    is24x48: Boolean,
    alarmIds: List<String>,
    alarmIds24: List<String>,
    generalConfig: AlarmConfig,
    shift2Config: AlarmConfig,
    shift3Config: AlarmConfig,
    customConfigs: Map<String, AlarmConfig>,
    futureAlarms12x24: FutureAlarmDates?,
    futureAlarms24x48: FutureAlarmDates?
): NextAlarmResult? {
    val now = System.currentTimeMillis()
    val candidates = mutableListOf<Pair<String, Long>>()

    val ids = if (is24x48) alarmIds24 else alarmIds
    val genKey = if (is24x48) "general_24" else "general"
    ids.forEach { id ->
        val config = if (id == genKey) generalConfig else (customConfigs[id] ?: return@forEach)
        val ts = calculateAlarmNextTriggerTime(id, config, is24x48, futureAlarms12x24, futureAlarms24x48)
        if (ts != null && ts > now) {
            candidates.add(Pair(config.name, ts))
        }
    }

    val shift2Ts = calculateAlarmNextTriggerTime(shift2Key(is24x48), shift2Config, is24x48, futureAlarms12x24, futureAlarms24x48)
    if (shift2Ts != null && shift2Ts > now) {
        candidates.add(Pair(shift2Config.name, shift2Ts))
    }

    val shift3Ts = calculateAlarmNextTriggerTime(shift3Key(is24x48), shift3Config, is24x48, futureAlarms12x24, futureAlarms24x48)
    if (shift3Ts != null && shift3Ts > now) {
        candidates.add(Pair(shift3Config.name, shift3Ts))
    }

    val next = candidates.minByOrNull { it.second } ?: return null
    val diff = next.second - now
    val totalMin = diff / (1000 * 60)
    val days = totalMin / (60 * 24)
    val hours = (totalMin % (60 * 24)) / 60
    val minutes = totalMin % 60

    val timeText = when {
        days > 0 -> if (hours > 0) "Siguiente alarma en $days día $hours horas" else "Siguiente alarma en $days día"
        hours > 0 -> if (minutes > 0) "Siguiente alarma en $hours horas $minutes minutos" else "Siguiente alarma en $hours horas"
        else -> "Siguiente alarma en $minutes minutos"
    }

    return NextAlarmResult(next.first, next.second, timeText)
}

fun shift2Key(is24: Boolean) = if (is24) "laboral_24" else "dia"
fun shift3Key(is24: Boolean) = if (is24) "primer_turno_24" else "noche"

@Composable
fun NextAlarmCard(nextAlarm: NextAlarmResult?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(BluePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "PRÓXIMA ALARMA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BluePrimary)
                Spacer(modifier = Modifier.height(2.dp))
                if (nextAlarm != null) {
                    Text(text = nextAlarm.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = nextAlarm.text, fontSize = 13.sp, color = Color.DarkGray)
                } else {
                    Text(text = "No tienes alarmas activas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                }
            }
        }
    }
}

fun formatTime(hour: Int, minute: Int, is24h: Boolean): String {
    if (is24h) {
        return String.format("%02d:%02d", hour, minute)
    } else {
        val amPm = if (hour >= 12) "PM" else "AM"
        var h12 = hour % 12
        if (h12 == 0) h12 = 12
        return String.format("%02d:%02d %s", h12, minute, amPm)
    }
}

fun formatRepeatSummary(config: AlarmConfig): String {
    if (config.type == "dia") return "Suena solo en los días que tengas segundo o tercer turno (día)."
    if (config.type == "noche") return "Suena solo en los días que tengas cuarto o primer turno (noche)."
    if (config.type == "laboral_24" || config.type == "laboral") return "Suena solo en los días que tengas turno laboral de 24 horas (24x48)."
    if (config.type == "primer_turno_24" || config.type == "primer_turno") return "Suena únicamente en los días de trabajo con subturno 3/1 (primer turno)."
    if (config.type == "general" || config.type == "general_24") return "Suena todos los días a la hora que configures, independientemente de tu rotación de turnos."
    
    return when (config.repeatMode) {
        "everyday" -> "Todos los días"
        "once" -> "Una sola vez"
        "custom" -> {
            if (config.repeatDays.isEmpty()) "Una sola vez"
            else if (config.repeatDays.size == 7) "Todos los días"
            else {
                val dayNames = mapOf(1 to "Dom", 2 to "Lun", 3 to "Mar", 4 to "Mié", 5 to "Jue", 6 to "Vie", 7 to "Sáb")
                val count = config.repeatDays.size
                val names = config.repeatDays.sorted().mapNotNull { dayNames[it] }.joinToString(", ")
                "Días específicos ($count días): $names"
            }
        }
        else -> "Una sola vez"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmasScreen(
    onNavigateBack: () -> Unit,
    onNavigateToConfig: (String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    val scope = rememberCoroutineScope()
    
    val is24HourFormat by repository.is24HourFormat.collectAsState(initial = false)
    val tipoTurnoActivo by repository.tipoTurnoActivo.collectAsState(initial = "DOCE_VEINTICUATRO")
    val is24x48 = tipoTurnoActivo == "VEINTICUATRO_CUARENTA_OCHO"

    val generalKey = if (is24x48) "general_24" else "general"
    val shift2KeyStr = shift2Key(is24x48)
    val shift3KeyStr = shift3Key(is24x48)
    
    // Configuraciones de las tarjetas principales de la pantalla principal
    val generalConfig by repository.getAlarmConfig(generalKey).collectAsState(initial = AlarmConfig(generalKey, false, 5, 0, "", "Tono predeterminado", true))
    val shift2Config by repository.getAlarmConfig(shift2KeyStr).collectAsState(initial = AlarmConfig(shift2KeyStr, false, 4, 30, "", if (is24x48) "Alarma Inicio Día Laboral" else "Alarma Turno Día", true))
    val shift3Config by repository.getAlarmConfig(shift3KeyStr).collectAsState(initial = AlarmConfig(shift3KeyStr, false, if (is24x48) 5 else 16, if (is24x48) 0 else 0, "", if (is24x48) "Alarma Primer Turno" else "Alarma Turno Noche", true))

    val alarmIds by repository.alarmIds.collectAsState(initial = listOf("general"))
    val alarmIds24 by repository.alarmIds24.collectAsState(initial = listOf("general_24"))

    val customConfigs = remember { mutableStateMapOf<String, AlarmConfig>() }
    val activeAlarmIds = if (is24x48) alarmIds24 else alarmIds
    val allCustomIds = activeAlarmIds.filter { it != generalKey }.distinct()
    allCustomIds.forEach { customId ->
        val cfg by repository.getAlarmConfig(customId).collectAsState(initial = AlarmConfig(customId, false, 6, 0, "", "Tono predeterminado", true))
        LaunchedEffect(cfg) {
            customConfigs[customId] = cfg
        }
    }

    val companiaSel by repository.companiaSeleccionada.collectAsState(initial = "AMARILLA")
    val dEntrada by repository.diaEntrada.collectAsState(initial = "6:00 AM")
    val dSalida by repository.diaSalida.collectAsState(initial = "6:00 PM")
    val nEntrada by repository.nocheEntrada.collectAsState(initial = "6:00 PM")
    val nSalida by repository.nocheSalida.collectAsState(initial = "6:00 AM")
    val subDia by repository.subturnoDia.collectAsState(initial = "2")
    val subNoche by repository.subturnoNoche.collectAsState(initial = "4")
    val refDia by repository.fechaRefSubturnoDia.collectAsState(initial = 0L)
    val refNoche by repository.fechaRefSubturnoNoche.collectAsState(initial = 0L)

    val compania24Sel by repository.compania24Seleccionada.collectAsState(initial = "AZUL")
    val entrada24 by repository.entrada24.collectAsState(initial = "6:00 AM")
    val salida24 by repository.salida24.collectAsState(initial = "6:00 AM")
    val sub24 by repository.subturno24.collectAsState(initial = "2/4")
    val ref24 by repository.fechaRefSubturno24.collectAsState(initial = 0L)

    var currentTimeTick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60000) // update every minute
            currentTimeTick = System.currentTimeMillis()
        }
    }

    val future12x24 = remember(companiaSel, dEntrada, dSalida, nEntrada, nSalida, subDia, subNoche, refDia, refNoche) {
        TurnoAlarmUtils.calculateFutureAlarms(
            tipoTurno = TipoTurno.DOCE_VEINTICUATRO,
            compania = try { Compania.valueOf(companiaSel) } catch(e: Exception) { Compania.AMARILLA },
            dEntrada = dEntrada, dSalida = dSalida, nEntrada = nEntrada, nSalida = nSalida,
            entrada24 = "", salida24 = "", entrada10 = "", salida10 = "",
            subDia = subDia, subNoche = subNoche,
            refDia = refDia, refNoche = refNoche,
            sub24 = "", ref24 = 0L
        )
    }

    val future24x48 = remember(compania24Sel, entrada24, salida24, sub24, ref24) {
        TurnoAlarmUtils.calculateFutureAlarms24x48(
            tipoTurno = TipoTurno.VEINTICUATRO_CUARENTA_OCHO,
            compania = try { Compania.valueOf(compania24Sel) } catch(e: Exception) { Compania.AZUL },
            entrada24 = entrada24,
            salida24 = salida24,
            sub24 = sub24,
            ref24 = ref24
        )
    }

    val nextAlarm = remember(currentTimeTick, is24x48, alarmIds, alarmIds24, generalConfig, shift2Config, shift3Config, customConfigs, future12x24, future24x48) {
        getNextActiveAlarmInfo(
            is24x48 = is24x48,
            alarmIds = alarmIds,
            alarmIds24 = alarmIds24,
            generalConfig = generalConfig,
            shift2Config = shift2Config,
            shift3Config = shift3Config,
            customConfigs = customConfigs,
            futureAlarms12x24 = future12x24,
            futureAlarms24x48 = future24x48
        )
    }

    Scaffold(
        containerColor = Color(0xFFF4F6FA),
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(if (is24x48) "Alarmas de Turno 24x48" else "Alarmas de Turno 12x24", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(if (is24x48) "Configura tus avisos según tu rotación 24x48" else "Configura tus avisos según tu rotación y horarios", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Alarm, contentDescription = "Alarmas", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimeFormatCard(
                        modifier = Modifier.weight(1f),
                        isSelected = !is24HourFormat,
                        icon = Icons.Default.WbSunny,
                        title = "12 horas",
                        example = "06:00 AM",
                        description = "Formato AM / PM",
                        onClick = { 
                            scope.launch { 
                                repository.saveTimeFormat(false) 
                                AlarmSyncManager.syncCurrentState(context)
                            } 
                        }
                    )
                    
                    TimeFormatCard(
                        modifier = Modifier.weight(1f),
                        isSelected = is24HourFormat,
                        icon = Icons.Default.Schedule,
                        title = "24 horas",
                        example = "24:00",
                        description = "Hora militar",
                        onClick = { 
                            scope.launch { 
                                repository.saveTimeFormat(true) 
                                AlarmSyncManager.syncCurrentState(context)
                            } 
                        }
                    )
                }
            }

            // Renderizar alarmas activas (General + Personalizadas + Turnos)
            activeAlarmIds.forEach { alarmId ->
                val config = if (alarmId == generalKey) generalConfig else (customConfigs[alarmId] ?: AlarmConfig(alarmId, false, 6, 0, "", "Tono predeterminado", true))
                val trigTime = calculateAlarmNextTriggerTime(alarmId, config, is24x48, future12x24, future24x48)
                
                item(key = alarmId) {
                    AlarmaCard(
                        title = config.name,
                        subtitle = formatRepeatSummary(config),
                        icon = Icons.Default.Alarm,
                        iconTint = BluePrimary,
                        iconBg = Color(0xFFE3F2FD),
                        isEnabled = config.enabled,
                        onToggle = { enabled ->
                            scope.launch {
                                repository.toggleAlarmEnabled(alarmId, enabled)
                                AlarmSyncManager.syncCurrentState(context)
                            }
                        },
                        time = formatTime(config.hour, config.minute, is24HourFormat),
                        onConfigClick = { onNavigateToConfig(alarmId) },
                        onDelete = if (alarmId != generalKey) {
                            {
                                scope.launch {
                                    repository.deleteAlarm(alarmId)
                                    AlarmSyncManager.syncCurrentState(context)
                                }
                            }
                        } else null,
                        nextTriggerTime = trigTime
                    )
                }
            }

            // Shift 2 (Dia / Laboral)
            item {
                val trigTime = calculateAlarmNextTriggerTime(shift2KeyStr, shift2Config, is24x48, future12x24, future24x48)
                AlarmaCard(
                    title = if (is24x48) "Alarma Inicio Día Laboral" else "Alarma Turno Día",
                    subtitle = if (is24x48) "Suena solo en los días que tengas turno laboral de 24 horas (24x48)." else "Suena solo en los días que tengas segundo o tercer turno (día).",
                    icon = Icons.Default.WbSunny,
                    iconTint = if (is24x48) BluePrimary else Color(0xFFF57F17),
                    iconBg = if (is24x48) Color(0xFFE3F2FD) else Color(0xFFFFF9C4),
                    isEnabled = shift2Config.enabled,
                    onToggle = { enabled ->
                        scope.launch {
                            repository.toggleAlarmEnabled(shift2KeyStr, enabled)
                            AlarmSyncManager.syncCurrentState(context)
                        }
                    },
                    time = formatTime(shift2Config.hour, shift2Config.minute, is24HourFormat),
                    onConfigClick = { onNavigateToConfig(shift2KeyStr) },
                    onDelete = null,
                    nextTriggerTime = trigTime
                )
            }

            // Shift 3 (Noche / Primer Turno)
            item {
                val trigTime = calculateAlarmNextTriggerTime(shift3KeyStr, shift3Config, is24x48, future12x24, future24x48)
                AlarmaCard(
                    title = if (is24x48) "Alarma Primer Turno" else "Alarma Turno Noche",
                    subtitle = if (is24x48) "Suena únicamente en los días de trabajo con subturno 3/1 (primer turno)." else "Suena solo en los días que tengas cuarto o primer turno (noche).",
                    icon = if (is24x48) Icons.Default.Alarm else Icons.Default.ModeNight,
                    iconTint = if (is24x48) BluePrimary else Color(0xFF4527A0),
                    iconBg = if (is24x48) Color(0xFFE3F2FD) else Color(0xFFEDE7F6),
                    isEnabled = shift3Config.enabled,
                    onToggle = { enabled ->
                        scope.launch {
                            repository.toggleAlarmEnabled(shift3KeyStr, enabled)
                            AlarmSyncManager.syncCurrentState(context)
                        }
                    },
                    time = formatTime(shift3Config.hour, shift3Config.minute, is24HourFormat),
                    onConfigClick = { onNavigateToConfig(shift3KeyStr) },
                    onDelete = null,
                    nextTriggerTime = trigTime
                )
            }

            // 4. Tarjeta Personaje para mis alarmas
            item {
                val showCharacter by repository.showCharacterEnabled.collectAsState(initial = true)
                val selectedChar by repository.selectedCharacter.collectAsState(initial = "el")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE3F2FD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Alarm, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "PERSONAJE PARA MIS ALARMAS", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Elige qué personaje de AZU te acompañará", fontSize = 12.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFFF4F6FA), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Switch principal
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mostrar personaje en mis alarmas", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BluePrimary)
                            Switch(
                                checked = showCharacter,
                                onCheckedChange = { enabled ->
                                    scope.launch {
                                        repository.saveShowCharacterEnabled(enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BluePrimary,
                                    uncheckedThumbColor = Color.LightGray,
                                    uncheckedTrackColor = Color(0xFFECEFF1)
                                )
                            )
                        }

                        // Opciones de personajes (si está activado) - Mostrar AZU - Él y AZU - Ella
                        if (showCharacter) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // AZU - Él
                                val isElSelected = selectedChar == "el"
                                CharacterOptionCard(
                                    modifier = Modifier.weight(1f),
                                    name = "AZU – Él",
                                    imageRes = com.calendarioazulpixel.R.drawable.azu_hombre,
                                    isSelected = isElSelected,
                                    onClick = {
                                        scope.launch {
                                            repository.saveSelectedCharacter("el")
                                        }
                                    }
                                )

                                // AZU - Ella
                                val isEllaSelected = selectedChar == "ella"
                                CharacterOptionCard(
                                    modifier = Modifier.weight(1f),
                                    name = "AZU – Ella",
                                    imageRes = com.calendarioazulpixel.R.drawable.azu_mujer,
                                    isSelected = isEllaSelected,
                                    onClick = {
                                        scope.launch {
                                            repository.saveSelectedCharacter("ella")
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Tarjeta informativa del personaje activo
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF43A047),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (selectedChar == "el") "Tu personaje activo es AZU – Él" else "Tu personaje activo es AZU – Ella",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F2FC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Información de Alarmas", fontWeight = FontWeight.Bold, color = BluePrimary, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (is24x48) {
                            Text("• Toca la tarjeta 'Alarma General' para configurarla y agregar hasta 4 alarmas personales adicionales (5 en total).", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• La 'Alarma Inicio Día Laboral' suena únicamente en los días que te corresponde trabajar tus 24 horas, según tu calendario 24x48.", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• La 'Alarma Primer Turno' suena únicamente cuando tu calendario 24x48 identifica la clasificación «tercero primero».", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                        } else {
                            Text("• Toca la tarjeta 'Alarma General' para configurarla y agregar hasta 4 alarmas personales adicionales (5 en total).", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Las alarmas de Turno Día y Turno Noche funcionan de forma independiente según tu calendario de rotación 12x24.", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CharacterOptionCard(
    modifier: Modifier = Modifier,
    name: String,
    imageRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Color(0xFFE5F2FC) else Color.White
    val borderColor = if (isSelected) BluePrimary else Color(0xFFE0E0E0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(width = if (isSelected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = imageRes),
                    contentDescription = name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isSelected) BluePrimary else Color.DarkGray
                )
            }

            if (isSelected) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF4CAF50), // Green tag
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "ACTIVO",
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

@Composable
fun TimeFormatCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    icon: ImageVector,
    title: String,
    example: String,
    description: String,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Color(0xFFE5F2FC) else Color.White
    val borderColor = if (isSelected) BluePrimary else Color(0xFFE0E0E0)
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(width = if (isSelected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BluePrimary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = example, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AlarmaCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    time: String,
    onConfigClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    nextTriggerTime: Long? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onConfigClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar alarma", tint = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color(0xFFF4F6FA), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE5F2FC), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = time, 
                        fontSize = 18.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = if (isEnabled) BluePrimary else Color.Gray
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BluePrimary,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = Color(0xFFECEFF1)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onConfigClick, 
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFF4F6FA), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Configurar", tint = BluePrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            if (isEnabled && nextTriggerTime != null && nextTriggerTime > System.currentTimeMillis()) {
                Spacer(modifier = Modifier.height(12.dp))
                val diff = nextTriggerTime - System.currentTimeMillis()
                val totalMin = diff / (1000 * 60)
                val days = totalMin / (60 * 24)
                val hours = (totalMin % (60 * 24)) / 60
                val minutes = totalMin % 60

                val timeRemainingText = when {
                    days > 0 -> if (hours > 0) "$days día ${hours} horas" else "$days día"
                    hours > 0 -> if (minutes > 0) "$hours horas $minutes minutos" else "$hours horas"
                    else -> "$minutes minutos"
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE5F2FC),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Siguiente alarma en",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary
                            )
                            Text(
                                text = timeRemainingText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}
