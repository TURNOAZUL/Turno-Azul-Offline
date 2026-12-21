package com.calendarioazulpixel.ui.screens.shifts

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.domain.usecase.Compania
import com.calendarioazulpixel.domain.usecase.ShiftCalculator
import com.calendarioazulpixel.domain.usecase.TipoTurno
import com.calendarioazulpixel.domain.usecase.TurnoType
import com.calendarioazulpixel.ui.components.ShiftUiData
import com.calendarioazulpixel.ui.components.formatTo24HourFormat
import com.calendarioazulpixel.ui.components.getShiftUiData
import com.calendarioazulpixel.ui.navigation.Screen
import com.calendarioazulpixel.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisTurnosScreen(onNavigateToCalendar: () -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    val scope = rememberCoroutineScope()

    // Estado del Asistente de Registro (Pasos 1 a 9)
    var currentStep by remember { mutableIntStateOf(1) }

    // Paso 2: Método de Registro (0 = Fecha Conocida, 1 = Situación Actual)
    var regMethod by remember { mutableIntStateOf(0) }
    var situacionActualEstado by remember { mutableStateOf("LIBRE") } // LIBRE, DISPONIBLE, TRABAJANDO

    // Paso 3: Modalidad Laboral
    var selectedTipoTurno by remember { mutableStateOf(TipoTurno.DOCE_VEINTICUATRO) }

    // Paso 4: Compañía Seleccionada
    var selectedCompania by remember { mutableStateOf(Compania.AMARILLA) }

    // Paso 5: Subturno Seleccionado
    var selectedSubturnoCode by remember { mutableStateOf("1") } // "1" (1.er Noche), "2" (2.º Día), "4" (4.º Noche), "3" (3.er Día)

    // Paso 6: Fecha y Hora de Inicio
    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var selectedDateMillis by remember { mutableLongStateOf(todayCal.timeInMillis) }
    var selectedHoraIngreso by remember { mutableStateOf("18:00") }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    // Cargar la configuración guardada por defecto al abrir la pantalla
    LaunchedEffect(Unit) {
        val companiaStr = repository.companiaSeleccionada.first()
        selectedCompania = Compania.valueOf(companiaStr)
        val subNoche = repository.subturnoNoche.first()
        if (subNoche.isNotBlank()) selectedSubturnoCode = subNoche
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mis turnos", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Registro de Compañía (Paso $currentStep de 9)", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                navigationIcon = {
                    if (currentStep in 2..7) {
                        IconButton(onClick = { currentStep-- }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(innerPadding)
        ) {
            // Barra de Progreso Superior
            LinearProgressIndicator(
                progress = { currentStep / 9f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = BlueSecondary,
                trackColor = Color.LightGray.copy(alpha = 0.4f)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                when (currentStep) {
                    1 -> Paso1Introduccion(
                        onStart = { currentStep = 2 }
                    )
                    2 -> Paso2MetodoConfiguracion(
                        regMethod = regMethod,
                        onRegMethodSelected = { regMethod = it },
                        situacionActualEstado = situacionActualEstado,
                        onSituacionActualSelected = { situacionActualEstado = it },
                        onNext = { currentStep = 3 }
                    )
                    3 -> Paso3ModalidadLaboral(
                        selectedTipoTurno = selectedTipoTurno,
                        onTipoTurnoSelected = { selectedTipoTurno = it },
                        onNext = { currentStep = 4 }
                    )
                    4 -> Paso4SeleccionarCompania(
                        selectedCompania = selectedCompania,
                        onCompaniaSelected = { selectedCompania = it },
                        onNext = { currentStep = 5 }
                    )
                    5 -> Paso5SeleccionarSubturno(
                        selectedSubturnoCode = selectedSubturnoCode,
                        onSubturnoSelected = { selectedSubturnoCode = it },
                        onNext = { currentStep = 6 }
                    )
                    6 -> Paso6FechaHoraInicio(
                        selectedDateMillis = selectedDateMillis,
                        selectedHoraIngreso = selectedHoraIngreso,
                        onOpenDatePicker = { showDatePickerDialog = true },
                        onHoraIngresoChanged = { selectedHoraIngreso = it },
                        onNext = { currentStep = 7 }
                    )
                    7 -> Paso7ResumenRegistro(
                        selectedCompania = selectedCompania,
                        selectedSubturnoCode = selectedSubturnoCode,
                        selectedDateMillis = selectedDateMillis,
                        selectedHoraIngreso = selectedHoraIngreso,
                        onConfirmGenerate = { currentStep = 8 }
                    )
                    8 -> Paso8GenerandoProgramacion(
                        selectedCompania = selectedCompania,
                        selectedSubturnoCode = selectedSubturnoCode,
                        selectedDateMillis = selectedDateMillis,
                        selectedHoraIngreso = selectedHoraIngreso,
                        onCompleted = { currentStep = 9 }
                    )
                    9 -> Paso9RegistroAplicado(
                        selectedCompania = selectedCompania,
                        selectedSubturnoCode = selectedSubturnoCode,
                        onFinish = onNavigateToCalendar
                    )
                }
            }
        }

        // Diálogo DatePicker para el Paso 6
        if (showDatePickerDialog) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDateMillis
            )
            DatePickerDialog(
                onDismissRequest = { showDatePickerDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDateMillis = it
                        }
                        showDatePickerDialog = false
                    }) { Text("Aceptar", color = BluePrimary) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePickerDialog = false }) { Text("Cancelar", color = BluePrimary) }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 1: INTRODUCCIÓN AL REGISTRO
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso1Introduccion(onStart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(BlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = BluePrimary,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Configura tu programación laboral",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = BluePrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Este asistente te guiará paso a paso para establecer tu compañía, subturno asignado y fecha de referencia. Toda la aplicación (Inicio, Calendario y Alarmas) utilizará esta única configuración.",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FreeShiftBg),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFA5D6A7))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = FreeShiftText, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Aviso: Al confirmar tu nuevo registro, se actualizará y reemplazará la programación laboral activa anterior.",
                    fontSize = 12.5.sp,
                    color = FreeShiftText,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Comenzar Registro", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 2: MÉTODO DE CONFIGURACIÓN
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso2MetodoConfiguracion(
    regMethod: Int,
    onRegMethodSelected: (Int) -> Unit,
    situacionActualEstado: String,
    onSituacionActualSelected: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "¿Cómo deseas configurar tu horario?",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Selecciona el método que prefieres para establecer tu punto de partida laboral.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta A: Por Fecha Conocida
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRegMethodSelected(0) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (regMethod == 0) BlueLight else Color.White
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = if (regMethod == 0) 2.dp else 1.dp,
                color = if (regMethod == 0) BluePrimary else Color.LightGray
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = regMethod == 0,
                    onClick = { onRegMethodSelected(0) },
                    colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Por fecha conocida", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Selecciona una fecha específica en la que conozcas el subturno que realizaste o te fue asignado.",
                        fontSize = 12.5.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tarjeta B: Por Mi Situación Actual
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRegMethodSelected(1) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (regMethod == 1) FreeShiftBg else Color.White
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = if (regMethod == 1) 2.dp else 1.dp,
                color = if (regMethod == 1) Color(0xFF2E7D32) else Color.LightGray
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = regMethod == 1,
                        onClick = { onRegMethodSelected(1) },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2E7D32))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Por mi situación actual", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FreeShiftText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Indica si te encuentras LIBRE, DISPONIBLE o TRABAJANDO para deducir de forma transparente tu programación.",
                            fontSize = 12.5.sp,
                            color = TextSecondary
                        )
                    }
                }

                if (regMethod == 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LIBRE", "DISPONIBLE", "TRABAJANDO").forEach { estado ->
                            val isSel = situacionActualEstado == estado
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSituacionActualSelected(estado) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) Color(0xFF2E7D32) else Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E7D32))
                            ) {
                                Text(
                                    text = estado,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else Color(0xFF2E7D32),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Badge informativo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFE082))
        ) {
            Text(
                text = "ℹ️ Esta etapa inicial está optimizada y activa para la modalidad 12H × 24H.",
                fontSize = 12.sp,
                color = Color(0xFF5D4037),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 3: SELECCIONAR MODALIDAD LABORAL
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso3ModalidadLaboral(
    selectedTipoTurno: TipoTurno,
    onTipoTurnoSelected: (TipoTurno) -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Selecciona tu modalidad laboral",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Elige la jornada de rotación en la que prestas tu servicio.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Opción 1: 12H x 24H (Habilitada y Activa)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTipoTurnoSelected(TipoTurno.DOCE_VEINTICUATRO) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BlueLight),
            border = androidx.compose.foundation.BorderStroke(2.dp, BluePrimary)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = true,
                    onClick = { onTipoTurnoSelected(TipoTurno.DOCE_VEINTICUATRO) },
                    colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("12H × 24H", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = BluePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFF4CAF50),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Activo", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("12 horas de trabajo por 24 horas de descanso rotativo.", fontSize = 12.5.sp, color = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Opción 2: 24H x 48H (Deshabilitada / Próximamente)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = false, onClick = {}, enabled = false)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("24H × 48H", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Próximamente", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("24 horas de trabajo por 48 horas de descanso.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Opción 3: 10D x 5D (Deshabilitada / Próximamente)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = false, onClick = {}, enabled = false)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("10D × 5D", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Próximamente", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("10 días de trabajo por 5 días de descanso.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 4: SELECCIONAR COMPAÑÍA
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso4SeleccionarCompania(
    selectedCompania: Compania,
    onCompaniaSelected: (Compania) -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Selecciona tu compañía",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cada compañía establece la regla de relevo y desfasamiento de rotación.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        val companias = listOf(
            Triple(Compania.AMARILLA, "Compañía Amarilla", Color(0xFFFFD54F)),
            Triple(Compania.ROJA, "Compañía Roja", Color(0xFFEF5350)),
            Triple(Compania.AZUL, "Compañía Azul", Color(0xFF42A5F5))
        )

        companias.forEach { (comp, name, dotColor) ->
            val isSel = selectedCompania == comp
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onCompaniaSelected(comp) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isSel) BlueLight else Color.White),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSel) 2.dp else 1.dp,
                    color = if (isSel) BluePrimary else Color.LightGray
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(dotColor))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary, modifier = Modifier.weight(1f))
                    if (isSel) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 5: SELECCIONAR SUBTURNO
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso5SeleccionarSubturno(
    selectedSubturnoCode: String,
    onSubturnoSelected: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Selecciona tu subturno asignado",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Elige el subturno que realizaste o te corresponde en la secuencia.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        val subturnos = listOf(
            Triple("1", "1.º Turno Noche", "00:00 – 06:00 (Disponibilidad previa 18:00–00:00)"),
            Triple("2", "2.º Turno Día", "06:00 – 12:00 (Disponibilidad posterior 12:00–18:00)"),
            Triple("4", "4.º Turno Noche", "18:00 – 00:00 (Disponibilidad posterior 00:00–06:00)"),
            Triple("3", "3.er Turno Día", "12:00 – 18:00 (Disponibilidad previa 06:00–12:00)")
        )

        subturnos.forEach { (code, name, detail) ->
            val isSel = selectedSubturnoCode == code
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onSubturnoSelected(code) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isSel) FreeShiftBg else Color.White),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSel) 2.dp else 1.dp,
                    color = if (isSel) Color(0xFF2E7D32) else Color.LightGray
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSel,
                        onClick = { onSubturnoSelected(code) },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2E7D32))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(detail, fontSize = 11.5.sp, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 6: FECHA Y HORA DE INICIO DE REFERENCIA
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso6FechaHoraInicio(
    selectedDateMillis: Long,
    selectedHoraIngreso: String,
    onOpenDatePicker: () -> Unit,
    onHoraIngresoChanged: (String) -> Unit,
    onNext: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("EEE, d 'de' MMM. 'de' yyyy", Locale("es", "ES")) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Fecha y hora de referencia",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Esta fecha y hora servirán de ancla para calcular las 12h de jornada y las 24h de descanso.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Selector de Fecha
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Fecha de referencia:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BluePrimary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dateFormat.format(Date(selectedDateMillis)),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = onOpenDatePicker) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Cambiar fecha", tint = BluePrimary)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDatePicker() },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = Color.LightGray
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selector de Hora de Ingreso Real
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Hora de ingreso a la jornada de 12h:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BluePrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("06:00", "18:00").forEach { hora ->
                        val isSel = selectedHoraIngreso == hora
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onHoraIngresoChanged(hora) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) BluePrimary else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary)
                        ) {
                            Text(
                                text = "$hora (Ingreso)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else BluePrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 7: RESUMEN Y VISTA PREVIA DEL REGISTRO
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso7ResumenRegistro(
    selectedCompania: Compania,
    selectedSubturnoCode: String,
    selectedDateMillis: Long,
    selectedHoraIngreso: String,
    onConfirmGenerate: () -> Unit
) {
    val companiaColor = when (selectedCompania) {
        Compania.AMARILLA -> Color(0xFFFFD54F)
        Compania.ROJA -> Color(0xFFEF5350)
        Compania.AZUL -> Color(0xFF42A5F5)
        else -> Color(0xFFFFD54F)
    }

    val subturnoTitle = when (selectedSubturnoCode) {
        "1" -> "1.º Turno Noche (00:00–06:00)"
        "2" -> "2.º Turno Día (06:00–12:00)"
        "3" -> "3.er Turno Día (12:00–18:00)"
        "4" -> "4.º Turno Noche (18:00–00:00)"
        else -> "Subturno asignado"
    }

    val calFormat = remember { SimpleDateFormat("EEE., d 'de' MMM. 'de' yyyy", Locale("es", "ES")) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Resumen de tu Registro",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Revisa tu configuración antes de generar la programación en la aplicación.",
            fontSize = 13.5.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(18.dp))

        // Ficha de Resumen
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, BlueSecondary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(companiaColor))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "C. ${selectedCompania.name.lowercase().replaceFirstChar { it.uppercase() }}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = BluePrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Text("• Modalidad Laboral: 12H × 24H", fontSize = 13.sp)
                Text("• Subturno Asignado: $subturnoTitle", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("• Fecha de Referencia: ${calFormat.format(Date(selectedDateMillis))}", fontSize = 13.sp)
                Text("• Hora de Ingreso: $selectedHoraIngreso", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFE082))
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Aviso: Al confirmar, la nueva programación reemplazará la configuración laboral activa en la aplicación.",
                    fontSize = 12.sp,
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onConfirmGenerate,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Generar Programación", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 8: GENERANDO PROGRAMACIÓN (CARGA ANIMADA)
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso8GenerandoProgramacion(
    selectedCompania: Compania,
    selectedSubturnoCode: String,
    selectedDateMillis: Long,
    selectedHoraIngreso: String,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    var stepProgress by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        stepProgress = 1
        delay(500)
        stepProgress = 2
        delay(500)
        stepProgress = 3
        
        // Guardado real en DataStore
        val subDia = if (selectedSubturnoCode == "3") "3" else "2"
        val subNoche = if (selectedSubturnoCode == "1") "1" else "4"
        repository.saveTurnoConfig(
            tipoTurno = TipoTurno.DOCE_VEINTICUATRO.name,
            compania = selectedCompania.name,
            dEntrada = "6:00 AM",
            dSalida = "6:00 PM",
            nEntrada = "6:00 PM",
            nSalida = "6:00 AM",
            subDia = subDia,
            subNoche = subNoche,
            refDia = selectedDateMillis,
            refNoche = selectedDateMillis
        )
        
        stepProgress = 4
        com.calendarioazulpixel.util.AlarmSyncManager.syncCurrentState(context)
        delay(500)
        stepProgress = 5
        delay(400)
        onCompleted()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        CircularProgressIndicator(
            color = BluePrimary,
            modifier = Modifier.size(60.dp),
            strokeWidth = 4.dp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Generando tu programación...",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = BluePrimary
        )
        Spacer(modifier = Modifier.height(20.dp))

        val tasks = listOf(
            "Aplicando modalidad laboral 12H × 24H",
            "Configurando ${selectedCompania.name}",
            "Programando turnos y descansos de 24h",
            "Sincronizando alarmas y recordatorios",
            "Finalizando configuración local"
        )

        tasks.forEachIndexed { idx, task ->
            val isDone = stepProgress > idx
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isDone) Color(0xFF4CAF50) else Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = task,
                    fontSize = 13.5.sp,
                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                    color = if (isDone) BluePrimary else TextSecondary
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// PASO 9: REGISTRO APLICADO (CONFIRMACIÓN DE ÉXITO)
// -----------------------------------------------------------------------------------------
@Composable
private fun Paso9RegistroAplicado(
    selectedCompania: Compania,
    selectedSubturnoCode: String,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(FreeShiftBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "¡Programación Generada con Éxito!",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = BluePrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Tu compañía y subturno están totalmente configurados. Todas las pantallas de Turno Azul (Inicio, Calendario y Alarmas) reflejan ya tu horario oficial.",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Ir a Mi calendario", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun RowScope.SubturnoCard(title: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.weight(1f).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) BluePrimary else Color.White),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isSelected) Color.White else BluePrimary)
        }
    }
}
