package com.calendarioazulpixel.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calendario_azul_prefs")

class PreferencesRepository(private val context: Context) {

    companion object {
        val ACCESOS_RAPIDOS_KEY = stringPreferencesKey("accesos_rapidos")
        const val DEFAULT_SHORTCUTS = "contactos_emergencia,compensatorios,alarmas,contactos,permutas"

        // Clave para ubicaciones verificadas GPS
        val UBICACIONES_VERIFICADAS_KEY = stringPreferencesKey("ubicaciones_verificadas_json")

        // Tipo de turno activo
        val TIPO_TURNO_ACTIVO_KEY = stringPreferencesKey("tipo_turno_activo")

        // Claves para el Horario 12H x 24H
        val COMPANIA_KEY = stringPreferencesKey("compania_seleccionada")
        val FECHA_INICIO_KEY = longPreferencesKey("fecha_inicio_ciclo")
        val DIA_ENTRADA_KEY = stringPreferencesKey("dia_entrada")
        val DIA_SALIDA_KEY = stringPreferencesKey("dia_salida")
        val NOCHE_ENTRADA_KEY = stringPreferencesKey("noche_entrada")
        val NOCHE_SALIDA_KEY = stringPreferencesKey("noche_salida")
        
        // Claves para Subturnos 12Hx24H
        val SUBTURNO_DIA_KEY = stringPreferencesKey("subturno_dia")
        val SUBTURNO_NOCHE_KEY = stringPreferencesKey("subturno_noche")
        val SUBTURNO_DIA_REF_KEY = longPreferencesKey("subturno_dia_ref")
        val SUBTURNO_NOCHE_REF_KEY = longPreferencesKey("subturno_noche_ref")
        
        // Claves para el Horario 24H x 48H
        val COMPANIA_24_KEY = stringPreferencesKey("compania_24_seleccionada")
        val ENTRADA_24_KEY = stringPreferencesKey("entrada_24")
        val SALIDA_24_KEY = stringPreferencesKey("salida_24")
        val SUBTURNO_24_KEY = stringPreferencesKey("subturno_24")
        val SUBTURNO_24_REF_KEY = longPreferencesKey("subturno_24_ref")
        
        // Claves para el Horario 10D x 5D
        val COMPANIA_10_KEY = stringPreferencesKey("compania_10_seleccionada")
        val ENTRADA_10_KEY = stringPreferencesKey("entrada_10")
        val SALIDA_10_KEY = stringPreferencesKey("salida_10")
        
        // Clave para tamaño de pantalla y fuentes por porcentaje
        val SCREEN_SIZE_KEY = stringPreferencesKey("screen_size_config")
        val SCREEN_SCALE_PERCENTAGE_KEY = intPreferencesKey("screen_scale_percentage")
        val TEXT_SCALE_PERCENTAGE_KEY = intPreferencesKey("text_scale_percentage")

        // Clave para tema de la aplicación
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode_config")
        val THEME_TYPE_KEY = stringPreferencesKey("theme_type_config")
        val PREDESIGNED_THEME_ID_KEY = stringPreferencesKey("predesigned_theme_id")
        val CUSTOM_THEME_COLORS_JSON_KEY = stringPreferencesKey("custom_theme_colors_json")
        val USER_SAVED_THEMES_JSON_KEY = stringPreferencesKey("user_saved_themes_json")
        val PREDESIGNED_OVERRIDES_JSON_KEY = stringPreferencesKey("predesigned_overrides_json")

        // Claves para el Perfil
        val PERFIL_NOMBRE_KEY = stringPreferencesKey("perfil_nombre")
        val PERFIL_GRADO_KEY = stringPreferencesKey("perfil_grado")
        val PERFIL_ESTABLECIMIENTO_KEY = stringPreferencesKey("perfil_establecimiento")
        val PERFIL_CELULAR_KEY = stringPreferencesKey("perfil_celular")
        val PERFIL_AVATAR_TIPO_KEY = stringPreferencesKey("perfil_avatar_tipo")
        val PERFIL_AVATAR_PATH_KEY = stringPreferencesKey("perfil_avatar_path")
        
        // Claves para Alarmas
        val TIME_FORMAT_24H_KEY = booleanPreferencesKey("time_format_24h")
        val SCHEDULED_ALARMS_REGISTRY_KEY = stringSetPreferencesKey("scheduled_alarms_registry")
        val ALARM_IDS_KEY = stringPreferencesKey("alarm_ids")
        val ALARM_IDS_24_KEY = stringPreferencesKey("alarm_ids_24")
        val SHOW_CHARACTER_KEY = booleanPreferencesKey("show_character_enabled")
        val SELECTED_CHARACTER_KEY = stringPreferencesKey("selected_character")
        val CONTACTOS_DATA_KEY = stringPreferencesKey("contactos_list_json")

        // Claves para ALERTA SOS
        val SOS_BUTTON_SCALE_KEY = intPreferencesKey("sos_button_scale_percentage")
        val SOS_ACTIVATION_HOLD_KEY = intPreferencesKey("sos_activation_hold_seconds")
        val SOS_COUNTDOWN_KEY = intPreferencesKey("sos_countdown_seconds")
        val SOS_GPS_ENABLED_KEY = booleanPreferencesKey("sos_gps_enabled")
        val SOS_VIBRATION_ENABLED_KEY = booleanPreferencesKey("sos_vibration_enabled")
        val SOS_SOUND_ENABLED_KEY = booleanPreferencesKey("sos_sound_enabled")
        val SOS_VISIBLE_COUNTDOWN_KEY = booleanPreferencesKey("sos_visible_countdown_enabled")
        val SOS_SEND_METHOD_KEY = stringPreferencesKey("sos_send_method")
        val SOS_CUSTOM_MESSAGE_KEY = stringPreferencesKey("sos_custom_message")
        val SOS_SELECTED_CONTACT_IDS_KEY = stringPreferencesKey("sos_selected_contact_ids_json")
        val SOS_DESTINATARIOS_RESPALDO_KEY = stringPreferencesKey("sos_destinatarios_respaldo_json")

        // Claves para ALERTA DE APOYO / CONTACTOS DE EMERGENCIA
        val APOYO_MODALIDAD_KEY = stringPreferencesKey("apoyo_modalidad")
        val APOYO_CONTACTO_NOMBRE_KEY = stringPreferencesKey("apoyo_contacto_nombre")
        val APOYO_CONTACTO_TELEFONO_KEY = stringPreferencesKey("apoyo_contacto_telefono")
        val APOYO_LINK_GRUPO_KEY = stringPreferencesKey("apoyo_link_grupo")
        val GRUPO_EMERGENCIA_1_LINK_KEY = stringPreferencesKey("grupo_emergencia_1_link")
        val GRUPO_EMERGENCIA_2_LINK_KEY = stringPreferencesKey("grupo_emergencia_2_link")
        val EMERGENCIA_CONTACTOS_KEY = stringPreferencesKey("emergencia_contactos_list_json")

        const val DEFAULT_SOS_MESSAGE = "NECESITO AYUDA URGENTE. ESTOY EN UNA SITUACIÓN DE PELIGRO. POR FAVOR, COMUNÍCATE CONMIGO O ENVÍA AYUDA"
        
        fun getAlarmNameKey(type: String) = stringPreferencesKey("${type}_alarm_name")
        fun getAlarmEnabledKey(type: String) = booleanPreferencesKey("${type}_alarm_enabled")
        fun getAlarmHourKey(type: String) = intPreferencesKey("${type}_alarm_hour")
        fun getAlarmMinuteKey(type: String) = intPreferencesKey("${type}_alarm_minute")
        fun getAlarmSoundUriKey(type: String) = stringPreferencesKey("${type}_alarm_sound_uri")
        fun getAlarmSoundNameKey(type: String) = stringPreferencesKey("${type}_alarm_sound_name")
        const val DEFAULT_SOUND_NAME = "Turno Azul Predeterminado"
        fun getAlarmVibrateKey(type: String) = booleanPreferencesKey("${type}_alarm_vibrate")
        fun getAlarmRepeatKey(type: String) = intPreferencesKey("${type}_alarm_repeat")
        fun getAlarmDurationKey(type: String) = intPreferencesKey("${type}_alarm_duration")
        fun getAlarmRepeatModeKey(type: String) = stringPreferencesKey("${type}_alarm_repeat_mode")
        fun getAlarmRepeatDaysKey(type: String) = stringPreferencesKey("${type}_alarm_repeat_days")
        fun getAlarmSnoozeEnabledKey(type: String) = booleanPreferencesKey("${type}_alarm_snooze_enabled")
        fun getAlarmSnoozeIntervalKey(type: String) = intPreferencesKey("${type}_alarm_snooze_interval")
        fun getAlarmSnoozeMaxCountKey(type: String) = intPreferencesKey("${type}_alarm_snooze_max_count")
    }

    val shortcuts: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            val shortcutsString = preferences[ACCESOS_RAPIDOS_KEY] ?: DEFAULT_SHORTCUTS
            shortcutsString.split(",").filter { it.isNotBlank() }
        }

    suspend fun saveShortcuts(shortcutsList: List<String>) {
        withContext(NonCancellable) {
            context.dataStore.edit { preferences ->
                preferences[ACCESOS_RAPIDOS_KEY] = shortcutsList.joinToString(",")
            }
        }
    }
    
    val tipoTurnoActivo: Flow<String> = context.dataStore.data.map { it[TIPO_TURNO_ACTIVO_KEY] ?: "DOCE_VEINTICUATRO" }

    // Leer la configuración del turno 12Hx24H
    val companiaSeleccionada: Flow<String> = context.dataStore.data.map { it[COMPANIA_KEY] ?: "AMARILLA" }
    val diaEntrada: Flow<String> = context.dataStore.data.map { it[DIA_ENTRADA_KEY] ?: "6:00 AM" }
    val diaSalida: Flow<String> = context.dataStore.data.map { it[DIA_SALIDA_KEY] ?: "6:00 PM" }
    val nocheEntrada: Flow<String> = context.dataStore.data.map { it[NOCHE_ENTRADA_KEY] ?: "6:00 PM" }
    val nocheSalida: Flow<String> = context.dataStore.data.map { it[NOCHE_SALIDA_KEY] ?: "6:00 AM" }
    
    // Leer subturnos
    val subturnoDia: Flow<String> = context.dataStore.data.map { it[SUBTURNO_DIA_KEY] ?: "2" }
    val subturnoNoche: Flow<String> = context.dataStore.data.map { it[SUBTURNO_NOCHE_KEY] ?: "4" }
    val fechaRefSubturnoDia: Flow<Long> = context.dataStore.data.map { it[SUBTURNO_DIA_REF_KEY] ?: 0L }
    val fechaRefSubturnoNoche: Flow<Long> = context.dataStore.data.map { it[SUBTURNO_NOCHE_REF_KEY] ?: 0L }

    // Leer configuración del turno 24Hx48H
    val compania24Seleccionada: Flow<String> = context.dataStore.data.map { it[COMPANIA_24_KEY] ?: "AZUL" }
    val entrada24: Flow<String> = context.dataStore.data.map { it[ENTRADA_24_KEY] ?: "6:00 AM" }
    val salida24: Flow<String> = context.dataStore.data.map { it[SALIDA_24_KEY] ?: "6:00 AM" }
    val subturno24: Flow<String> = context.dataStore.data.map { it[SUBTURNO_24_KEY] ?: "2/4" }
    val fechaRefSubturno24: Flow<Long> = context.dataStore.data.map { it[SUBTURNO_24_REF_KEY] ?: 0L }
    
    // Leer configuración del turno 10Dx5D
    val compania10Seleccionada: Flow<String> = context.dataStore.data.map { it[COMPANIA_10_KEY] ?: "ORION" }
    val entrada10: Flow<String> = context.dataStore.data.map { it[ENTRADA_10_KEY] ?: "7:00 AM" }
    val salida10: Flow<String> = context.dataStore.data.map { it[SALIDA_10_KEY] ?: "7:00 PM" }
    
    // Leer configuración de tamaño de pantalla y fuentes por porcentaje (Rango 50% - 150%, Predeterminados: 75% Pantalla / 115% Letras)
    val screenSize: Flow<String> = context.dataStore.data.map { it[SCREEN_SIZE_KEY] ?: "NORMAL" }
    val screenScalePercentage: Flow<Int> = context.dataStore.data.map { it[SCREEN_SCALE_PERCENTAGE_KEY] ?: 75 }
    val textScalePercentage: Flow<Int> = context.dataStore.data.map { it[TEXT_SCALE_PERCENTAGE_KEY] ?: 115 }

    // Guardar el tamaño de pantalla legacy
    suspend fun saveScreenSize(size: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SCREEN_SIZE_KEY] = size
            }
        }
    }

    // Guardar el tamaño de pantalla y de letras por porcentaje independiente
    suspend fun saveDisplayScale(screenScale: Int, textScale: Int) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SCREEN_SCALE_PERCENTAGE_KEY] = screenScale.coerceIn(50, 150)
                prefs[TEXT_SCALE_PERCENTAGE_KEY] = textScale.coerceIn(50, 150)
            }
        }
    }

    // Leer la configuración del tema de la app
    val themeMode: Flow<String> = context.dataStore.data.map { it[THEME_MODE_KEY] ?: "LIGHT" }
    val themeType: Flow<String> = context.dataStore.data.map { it[THEME_TYPE_KEY] ?: "PREDESIGNED" }
    val predesignedThemeId: Flow<String> = context.dataStore.data.map { it[PREDESIGNED_THEME_ID_KEY] ?: "DEFAULT" }
    val customThemeColorsJson: Flow<String> = context.dataStore.data.map { it[CUSTOM_THEME_COLORS_JSON_KEY] ?: "" }
    val userSavedThemesJson: Flow<String> = context.dataStore.data.map { it[USER_SAVED_THEMES_JSON_KEY] ?: "[]" }

    val predesignedOverridesJson: Flow<String> = context.dataStore.data.map { it[PREDESIGNED_OVERRIDES_JSON_KEY] ?: "{}" }

    // Guardar el tema de la app
    suspend fun saveThemeMode(mode: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[THEME_MODE_KEY] = mode
            }
        }
    }

    suspend fun savePredesignedTheme(themeId: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[THEME_TYPE_KEY] = "PREDESIGNED"
                prefs[PREDESIGNED_THEME_ID_KEY] = themeId
            }
        }
    }

    suspend fun savePredesignedThemeOverride(themeId: String, colorsJson: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val currentJsonStr = prefs[PREDESIGNED_OVERRIDES_JSON_KEY] ?: "{}"
                val jsonObj = try { org.json.JSONObject(currentJsonStr) } catch (e: Exception) { org.json.JSONObject() }
                jsonObj.put(themeId, colorsJson)
                prefs[PREDESIGNED_OVERRIDES_JSON_KEY] = jsonObj.toString()
            }
        }
    }

    suspend fun resetPredesignedThemeOverride(themeId: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val currentJsonStr = prefs[PREDESIGNED_OVERRIDES_JSON_KEY] ?: "{}"
                val jsonObj = try { org.json.JSONObject(currentJsonStr) } catch (e: Exception) { org.json.JSONObject() }
                jsonObj.remove(themeId)
                prefs[PREDESIGNED_OVERRIDES_JSON_KEY] = jsonObj.toString()
            }
        }
    }

    suspend fun saveCustomThemeColors(colorsJson: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[THEME_TYPE_KEY] = "CUSTOM"
                prefs[CUSTOM_THEME_COLORS_JSON_KEY] = colorsJson
            }
        }
    }

    suspend fun saveUserSavedThemes(themesJson: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[USER_SAVED_THEMES_JSON_KEY] = themesJson
            }
        }
    }

    // Leer datos del Perfil
    val perfilNombre: Flow<String> = context.dataStore.data.map { it[PERFIL_NOMBRE_KEY] ?: "" }
    val perfilGrado: Flow<String> = context.dataStore.data.map { it[PERFIL_GRADO_KEY] ?: "" }
    val perfilEstablecimiento: Flow<String> = context.dataStore.data.map { it[PERFIL_ESTABLECIMIENTO_KEY] ?: "" }
    val perfilCelular: Flow<String> = context.dataStore.data.map { it[PERFIL_CELULAR_KEY] ?: "" }
    val perfilAvatarTipo: Flow<String> = context.dataStore.data.map { it[PERFIL_AVATAR_TIPO_KEY] ?: "ESCUDO" }
    val perfilAvatarPath: Flow<String> = context.dataStore.data.map { it[PERFIL_AVATAR_PATH_KEY] ?: "" }

    // Guardar datos del Perfil
    suspend fun savePerfil(nombre: String, grado: String, establecimiento: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[PERFIL_NOMBRE_KEY] = nombre
                prefs[PERFIL_GRADO_KEY] = grado
                prefs[PERFIL_ESTABLECIMIENTO_KEY] = establecimiento
            }
        }
    }

    // Guardar celular del Perfil
    suspend fun savePerfilCelular(celular: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[PERFIL_CELULAR_KEY] = celular
            }
        }
    }

    // Guardar avatar del Perfil
    suspend fun savePerfilAvatar(tipo: String, path: String = "") {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[PERFIL_AVATAR_TIPO_KEY] = tipo
                prefs[PERFIL_AVATAR_PATH_KEY] = path
            }
        }
    }

    // Guardar la configuración del turno 12Hx24H
    suspend fun saveTurnoConfig(
        tipoTurno: String,
        compania: String,
        dEntrada: String,
        dSalida: String,
        nEntrada: String,
        nSalida: String,
        subDia: String,
        subNoche: String,
        refDia: Long,
        refNoche: Long
    ) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[TIPO_TURNO_ACTIVO_KEY] = tipoTurno
                prefs[COMPANIA_KEY] = compania
                prefs[DIA_ENTRADA_KEY] = dEntrada
                prefs[DIA_SALIDA_KEY] = dSalida
                prefs[NOCHE_ENTRADA_KEY] = nEntrada
                prefs[NOCHE_SALIDA_KEY] = nSalida
                prefs[SUBTURNO_DIA_KEY] = subDia
                prefs[SUBTURNO_NOCHE_KEY] = subNoche
                prefs[SUBTURNO_DIA_REF_KEY] = refDia
                prefs[SUBTURNO_NOCHE_REF_KEY] = refNoche
            }
        }
    }
    
    // Guardar la configuración del turno 24Hx48H
    suspend fun saveTurno24Config(
        tipoTurno: String,
        compania: String,
        entrada: String,
        salida: String,
        sub24: String,
        ref24: Long
    ) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[TIPO_TURNO_ACTIVO_KEY] = tipoTurno
                prefs[COMPANIA_24_KEY] = compania
                prefs[ENTRADA_24_KEY] = entrada
                prefs[SALIDA_24_KEY] = salida
                prefs[SUBTURNO_24_KEY] = sub24
                prefs[SUBTURNO_24_REF_KEY] = ref24
            }
        }
    }
    
    suspend fun savePermutas(permutas: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey("permutas_list")] = permutas.joinToString("||")
        }
    }

    val permutasGuardadas: Flow<List<String>> = context.dataStore.data.map {
        it[stringPreferencesKey("permutas_list")]?.split("||")?.filter { s -> s.isNotBlank() } ?: emptyList()
    }
    
    // Función para obtener los chats ocultos por usuario (UID)
    fun getHiddenChats(uid: String): Flow<List<String>> {
        val key = stringPreferencesKey("hidden_chats_$uid")
        return context.dataStore.data.map { prefs ->
            prefs[key]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        }
    }
    
    // Función para ocultar un chat de forma persistente y vinculada al usuario
    suspend fun hideChat(uid: String, chatId: String) {
        val key = stringPreferencesKey("hidden_chats_$uid")
        context.dataStore.edit { prefs ->
            val current = prefs[key]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            current.add(chatId)
            prefs[key] = current.joinToString(",")
        }
    }

    // Función para obtener las permutas ocultas por usuario (UID)
    fun getHiddenPermutas(uid: String): Flow<List<String>> {
        val key = stringPreferencesKey("hidden_permutas_$uid")
        return context.dataStore.data.map { prefs ->
            prefs[key]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        }
    }

    // Función para ocultar una permuta de forma persistente
    suspend fun hidePermuta(uid: String, permutaId: String) {
        val key = stringPreferencesKey("hidden_permutas_$uid")
        context.dataStore.edit { prefs ->
            val current = prefs[key]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            current.add(permutaId)
            prefs[key] = current.joinToString(",")
        }
    }

    suspend fun saveTurno10Config(
        tipoTurno: String,
        compania: String,
        entrada: String,
        salida: String
    ) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[TIPO_TURNO_ACTIVO_KEY] = tipoTurno
                prefs[COMPANIA_10_KEY] = compania
                prefs[ENTRADA_10_KEY] = entrada
                prefs[SALIDA_10_KEY] = salida
            }
        }
    }
    
    // Guardar lista de compensatorios
    suspend fun saveCompensatorios(compensatorios: List<String>) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[stringPreferencesKey("compensatorios_list")] = compensatorios.joinToString("||")
            }
        }
    }

    // Función auxiliar para obtener la lista de compensatorios fijos/predeterminados (limpios, sin utilizar)
    fun getDefaultCompensatorios(): List<com.calendarioazulpixel.domain.model.Compensatorio> {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return listOf(
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Navidad año anterior", "🎄", false, true, currentYear),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Semana Santa", "✝️", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Día del INPEC", "🏛️", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Día del Trabajo", "👷", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Familia 1.er semestre", "👨‍👩‍👧‍👦", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Familia 2.º semestre", "👨‍👩‍👧‍👦", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Día de las Mercedes", "⛪", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Cumpleaños", "🎂", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Día de la Mujer", "♀️", false, true),
            com.calendarioazulpixel.domain.model.Compensatorio(java.util.UUID.randomUUID().toString(), "Personaje del mes", "⭐", false, true)
        )
    }

    // Leer lista de compensatorios, inyectando la configuración por defecto si está vacía, y gestionando la regla de Navidad
    val compensatoriosFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val rawData = prefs[stringPreferencesKey("compensatorios_list")]
        
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        
        if (rawData == null || rawData.isBlank()) {
            // Primera vez: Crear la lista inicial
            getDefaultCompensatorios().map { it.toStringData() }
        } else {
            val list = rawData.split("||").filter { it.isNotBlank() }.toMutableList()
            
            // Regla de Navidad: Verificar si ya existe un registro de Navidad para el año en curso
            val parsedList = list.mapNotNull { com.calendarioazulpixel.domain.model.Compensatorio.fromStringData(it) }
            val hasCurrentYearNavidad = parsedList.any { it.nombre.contains("Navidad") && it.anioNavidad == currentYear }
            
            if (!hasCurrentYearNavidad) {
                // Agregar la nueva Navidad al principio
                val newNavidad = com.calendarioazulpixel.domain.model.Compensatorio(
                    id = java.util.UUID.randomUUID().toString(), 
                    nombre = "Navidad año anterior", 
                    icono = "🎄", 
                    isUtilizado = false, 
                    esFijo = true, 
                    anioNavidad = currentYear
                )
                list.add(0, newNavidad.toStringData())
            }
            list
        }
    }
    
    // Preferencia global de formato de hora
    val is24HourFormat: Flow<Boolean> = context.dataStore.data.map { it[TIME_FORMAT_24H_KEY] ?: false }
    
    suspend fun saveTimeFormat(is24h: Boolean) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[TIME_FORMAT_24H_KEY] = is24h
            }
        }
    }

    // Configuración individual de Alarmas y gestión de lista de alarmas (hasta 5)
    val alarmIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val str = prefs[ALARM_IDS_KEY] ?: "general"
        str.split(",").filter { it.isNotBlank() }
    }

    suspend fun addCustomAlarm(type: String): Boolean {
        var added = false
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val current = (prefs[ALARM_IDS_KEY] ?: "general").split(",").filter { it.isNotBlank() }.toMutableList()
                if (current.size < 5 && !current.contains(type)) {
                    current.add(type)
                    prefs[ALARM_IDS_KEY] = current.joinToString(",")
                    added = true
                }
            }
        }
        return added
    }

    suspend fun deleteAlarm(type: String) {
        if (type == "general") return
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val current = (prefs[ALARM_IDS_KEY] ?: "general").split(",").filter { it.isNotBlank() }.toMutableList()
                if (current.remove(type)) {
                    prefs[ALARM_IDS_KEY] = current.joinToString(",")
                }
            }
        }
    }

    val alarmIds24: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val str = prefs[ALARM_IDS_24_KEY] ?: "general_24"
        str.split(",").filter { it.isNotBlank() }
    }

    suspend fun addCustomAlarm24(type: String): Boolean {
        var added = false
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val current = (prefs[ALARM_IDS_24_KEY] ?: "general_24").split(",").filter { it.isNotBlank() }.toMutableList()
                if (current.size < 5 && !current.contains(type)) {
                    current.add(type)
                    prefs[ALARM_IDS_24_KEY] = current.joinToString(",")
                    added = true
                }
            }
        }
        return added
    }

    suspend fun deleteAlarm24(type: String) {
        if (type == "general_24") return
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val current = (prefs[ALARM_IDS_24_KEY] ?: "general_24").split(",").filter { it.isNotBlank() }.toMutableList()
                if (current.remove(type)) {
                    prefs[ALARM_IDS_24_KEY] = current.joinToString(",")
                }
            }
        }
    }

    val showCharacterEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_CHARACTER_KEY] ?: true
    }

    suspend fun saveShowCharacterEnabled(enabled: Boolean) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SHOW_CHARACTER_KEY] = enabled
            }
        }
    }

    val selectedCharacter: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_CHARACTER_KEY] ?: "el"
    }

    suspend fun saveSelectedCharacter(character: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SELECTED_CHARACTER_KEY] = character
            }
        }
    }

    val contactosList: Flow<List<com.calendarioazulpixel.domain.model.ContactoItem>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[CONTACTOS_DATA_KEY] ?: "[]"
        try {
            val jsonArray = org.json.JSONArray(jsonStr)
            val list = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
            for (i in 0 until jsonArray.length()) {
                list.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveContacto(contacto: com.calendarioazulpixel.domain.model.ContactoItem) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonStr = prefs[CONTACTOS_DATA_KEY] ?: "[]"
                val list = try {
                    val jsonArray = org.json.JSONArray(jsonStr)
                    val l = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
                    for (i in 0 until jsonArray.length()) {
                        l.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
                    }
                    l
                } catch (e: Exception) { mutableListOf() }

                val existingIdx = list.indexOfFirst { it.id == contacto.id }
                if (existingIdx >= 0) {
                    list[existingIdx] = contacto
                } else {
                    list.add(contacto)
                }

                val newArray = org.json.JSONArray()
                list.forEach { newArray.put(it.toJson()) }
                prefs[CONTACTOS_DATA_KEY] = newArray.toString()
            }
        }
    }

    suspend fun removeContactoFromCategory(id: String, categoria: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonStr = prefs[CONTACTOS_DATA_KEY] ?: "[]"
                val list = try {
                    val jsonArray = org.json.JSONArray(jsonStr)
                    val l = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
                    for (i in 0 until jsonArray.length()) {
                        l.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
                    }
                    l
                } catch (e: Exception) { mutableListOf() }

                val idx = list.indexOfFirst { it.id == id }
                if (idx >= 0) {
                    val current = list[idx]
                    val newCats = current.categorias - categoria
                    if (newCats.isEmpty()) {
                        list.removeAt(idx)
                    } else {
                        list[idx] = current.copy(categorias = newCats)
                    }
                    val newArray = org.json.JSONArray()
                    list.forEach { newArray.put(it.toJson()) }
                    prefs[CONTACTOS_DATA_KEY] = newArray.toString()
                }
            }
        }
    }

    suspend fun deleteContacto(id: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonStr = prefs[CONTACTOS_DATA_KEY] ?: "[]"
                val list = try {
                    val jsonArray = org.json.JSONArray(jsonStr)
                    val l = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
                    for (i in 0 until jsonArray.length()) {
                        l.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
                    }
                    l
                } catch (e: Exception) { mutableListOf() }

                list.removeAll { it.id == id }
                val newArray = org.json.JSONArray()
                list.forEach { newArray.put(it.toJson()) }
                prefs[CONTACTOS_DATA_KEY] = newArray.toString()
            }
        }
    }

    private fun normalizeAlarmType(type: String): String = when (type) {
        "laboral" -> "laboral_24"
        "primer_turno" -> "primer_turno_24"
        else -> type
    }

    fun getAlarmConfig(type: String): Flow<com.calendarioazulpixel.domain.model.AlarmConfig> = context.dataStore.data.map { prefs ->
        val normType = normalizeAlarmType(type)
        val defaultHour = when (normType) {
            "noche" -> 16 // 04:00 PM
            "dia" -> 4    // 04:30 AM
            "laboral_24" -> 4
            "primer_turno_24" -> 5
            else -> 5     // 05:00 AM
        }
        val defaultMin = when (normType) {
            "dia", "laboral_24" -> 30
            else -> 0
        }
        val defaultName = when (normType) {
            "general" -> "Alarma General"
            "dia" -> "Alarma Turno Día"
            "noche" -> "Alarma Turno Noche"
            "general_24" -> "Alarma General"
            "laboral_24" -> "Alarma Inicio Día Laboral"
            "primer_turno_24" -> "Alarma Primer Turno"
            "custom_1" -> "Alarma Personalizada 1"
            "custom_2" -> "Alarma Personalizada 2"
            "custom_3" -> "Alarma Personalizada 3"
            "custom_4" -> "Alarma Personalizada 4"
            "custom_24_1" -> "Alarma Personalizada 1"
            "custom_24_2" -> "Alarma Personalizada 2"
            "custom_24_3" -> "Alarma Personalizada 3"
            "custom_24_4" -> "Alarma Personalizada 4"
            else -> "Alarma"
        }
        
        val repeatDaysStr = prefs[getAlarmRepeatDaysKey(normType)] ?: ""
        val repeatDaysList = if (repeatDaysStr.isNotEmpty()) {
            repeatDaysStr.split(",").mapNotNull { it.toIntOrNull() }
        } else {
            emptyList()
        }
        
        val defaultSoundUri = "android.resource://${context.packageName}/${com.calendarioazulpixel.R.raw.turno_azul_default}"
        val rawSoundUri = prefs[getAlarmSoundUriKey(normType)]
        val rawSoundName = prefs[getAlarmSoundNameKey(normType)]

        val resolvedSoundUri = if (rawSoundUri == null) defaultSoundUri else rawSoundUri
        val resolvedSoundName = if (rawSoundName == null || rawSoundName == "Tono predeterminado") DEFAULT_SOUND_NAME else rawSoundName

        com.calendarioazulpixel.domain.model.AlarmConfig(
            type = type,
            enabled = prefs[getAlarmEnabledKey(normType)] ?: false,
            hour = prefs[getAlarmHourKey(normType)] ?: defaultHour,
            minute = prefs[getAlarmMinuteKey(normType)] ?: defaultMin,
            soundUri = resolvedSoundUri,
            soundName = resolvedSoundName,
            vibrate = prefs[getAlarmVibrateKey(normType)] ?: true,
            repeatInterval = prefs[getAlarmRepeatKey(normType)] ?: 0,
            durationMinutes = prefs[getAlarmDurationKey(normType)] ?: 5,
            name = prefs[getAlarmNameKey(normType)] ?: defaultName,
            repeatMode = prefs[getAlarmRepeatModeKey(normType)] ?: "once",
            repeatDays = repeatDaysList,
            snoozeEnabled = prefs[getAlarmSnoozeEnabledKey(normType)] ?: false,
            snoozeIntervalMinutes = prefs[getAlarmSnoozeIntervalKey(normType)] ?: 5,
            snoozeMaxCount = prefs[getAlarmSnoozeMaxCountKey(normType)] ?: 3
        )
    }

    suspend fun saveAlarmConfig(config: com.calendarioazulpixel.domain.model.AlarmConfig) {
        val normType = normalizeAlarmType(config.type)
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[getAlarmNameKey(normType)] = config.name
                prefs[getAlarmEnabledKey(normType)] = config.enabled
                prefs[getAlarmHourKey(normType)] = config.hour
                prefs[getAlarmMinuteKey(normType)] = config.minute
                prefs[getAlarmSoundUriKey(normType)] = config.soundUri
                prefs[getAlarmSoundNameKey(normType)] = config.soundName
                prefs[getAlarmVibrateKey(normType)] = config.vibrate
                prefs[getAlarmRepeatKey(normType)] = config.repeatInterval
                prefs[getAlarmDurationKey(normType)] = config.durationMinutes
                prefs[getAlarmRepeatModeKey(normType)] = config.repeatMode
                prefs[getAlarmRepeatDaysKey(normType)] = config.repeatDays.joinToString(",")
                prefs[getAlarmSnoozeEnabledKey(normType)] = config.snoozeEnabled
                prefs[getAlarmSnoozeIntervalKey(normType)] = config.snoozeIntervalMinutes
                prefs[getAlarmSnoozeMaxCountKey(normType)] = config.snoozeMaxCount
            }
        }
    }
    
    suspend fun toggleAlarmEnabled(type: String, enabled: Boolean) {
        val normType = normalizeAlarmType(type)
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[getAlarmEnabledKey(normType)] = enabled
            }
        }
    }

    // =========================================================================
    // REGISTRO PERSISTENTE DE ALARMAS PROGRAMADAS (SUBFASE 3.3B)
    // =========================================================================

    /**
     * Devuelve el conjunto (Set) completo de todas las firmas de alarmas programadas.
     * Formato de firma esperado: "modalidad|categoria|fecha" (Ej. "12x24|dia|25/12/2026")
     */
    val scheduledAlarmsRegistry: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[SCHEDULED_ALARMS_REGISTRY_KEY] ?: emptySet()
    }

    /**
     * Sobreescribe el conjunto completo de firmas en el DataStore.
     * Utilizar con precaución en la fase de reconciliación para guardar la nueva lista oficial.
     */
    suspend fun saveScheduledAlarmsRegistry(signatures: Set<String>) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SCHEDULED_ALARMS_REGISTRY_KEY] = signatures
            }
        }
    }

    /**
     * Reemplaza exclusivamente las firmas pertenecientes a una modalidad específica (Ej. "12x24"),
     * conservando intactas las firmas de otras modalidades (Ej. "24x48").
     * Es ideal para la sincronización inteligente por módulos.
     */
    suspend fun updateScheduledAlarmsForModality(modality: String, newSignatures: Set<String>) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val currentSet = prefs[SCHEDULED_ALARMS_REGISTRY_KEY] ?: emptySet()
                
                // Conservar las firmas de OTRAS modalidades
                val otherModalitiesSet = currentSet.filterNot { it.startsWith("$modality|") }.toSet()
                
                // Combinar con las NUEVAS firmas de ESTA modalidad
                val updatedSet = otherModalitiesSet + newSignatures
                
                prefs[SCHEDULED_ALARMS_REGISTRY_KEY] = updatedSet
            }
        }
    }

    /**
     * Limpia completamente el registro de alarmas de una modalidad específica,
     * útil si el usuario desactiva todas las alarmas de esa modalidad.
     */
    suspend fun clearScheduledAlarmsForModality(modality: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val currentSet = prefs[SCHEDULED_ALARMS_REGISTRY_KEY] ?: emptySet()
                val otherModalitiesSet = currentSet.filterNot { it.startsWith("$modality|") }.toSet()
                prefs[SCHEDULED_ALARMS_REGISTRY_KEY] = otherModalitiesSet
            }
        }
    }

    // =========================================================================
    // ADMINISTRACIÓN DE UBICACIONES GPS Y VERIFICACIÓN
    // =========================================================================

    val ubicacionesOverridesFlow: Flow<Map<String, UbicacionOverrideData>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[UBICACIONES_VERIFICADAS_KEY] ?: "{}"
        try {
            val json = org.json.JSONObject(jsonStr)
            val result = mutableMapOf<String, UbicacionOverrideData>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val eronId = keys.next()
                val item = json.optJSONObject(eronId)
                if (item != null) {
                    val lat = if (item.has("latitud") && !item.isNull("latitud")) item.getDouble("latitud") else null
                    val lng = if (item.has("longitud") && !item.isNull("longitud")) item.getDouble("longitud") else null
                    val dir = if (item.has("direccion") && !item.isNull("direccion")) item.getString("direccion") else null
                    val estado = item.optString("estadoUbicacion", "PENDIENTE_VERIFICACION")
                    val esVer = item.optBoolean("esUbicacionVerificada", estado == "VERIFICADA")
                    val fecha = if (item.has("fechaVerificacion") && !item.isNull("fechaVerificacion")) item.getString("fechaVerificacion") else null
                    val admin = if (item.has("adminVerificador") && !item.isNull("adminVerificador")) item.getString("adminVerificador") else null
                    result[eronId] = UbicacionOverrideData(lat, lng, dir, estado, esVer, fecha, admin)
                }
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun saveUbicacionEstablecimiento(
        eronId: String,
        latitud: Double?,
        longitud: Double?,
        estadoUbicacion: String,
        esUbicacionVerificada: Boolean,
        fechaVerificacion: String?,
        adminVerificador: String?,
        direccion: String? = null
    ) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val currentJsonStr = prefs[UBICACIONES_VERIFICADAS_KEY] ?: "{}"
                val json = try {
                    org.json.JSONObject(currentJsonStr)
                } catch (e: Exception) {
                    org.json.JSONObject()
                }

                val item = org.json.JSONObject()
                if (latitud != null) item.put("latitud", latitud) else item.put("latitud", org.json.JSONObject.NULL)
                if (longitud != null) item.put("longitud", longitud) else item.put("longitud", org.json.JSONObject.NULL)
                if (!direccion.isNullOrBlank()) item.put("direccion", direccion) else item.put("direccion", org.json.JSONObject.NULL)
                item.put("estadoUbicacion", estadoUbicacion)
                item.put("esUbicacionVerificada", esUbicacionVerificada)
                if (fechaVerificacion != null) item.put("fechaVerificacion", fechaVerificacion) else item.put("fechaVerificacion", org.json.JSONObject.NULL)
                if (adminVerificador != null) item.put("adminVerificador", adminVerificador) else item.put("adminVerificador", org.json.JSONObject.NULL)

                json.put(eronId, item)
                prefs[UBICACIONES_VERIFICADAS_KEY] = json.toString()
            }
        }
    }

    // ==================== ALERTA SOS FLOWS & MÉTODOS ====================
    val sosButtonScalePercentage: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[SOS_BUTTON_SCALE_KEY] ?: 100
    }

    val sosActivationHoldSeconds: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[SOS_ACTIVATION_HOLD_KEY] ?: 2
    }

    val sosCountdownSeconds: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[SOS_COUNTDOWN_KEY] ?: 5
    }

    val sosGpsLocationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOS_GPS_ENABLED_KEY] ?: true
    }

    val sosVibrationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOS_VIBRATION_ENABLED_KEY] ?: true
    }

    val sosSoundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOS_SOUND_ENABLED_KEY] ?: true
    }

    val sosVisibleCountdownEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOS_VISIBLE_COUNTDOWN_KEY] ?: true
    }

    val sosSendMethod: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SOS_SEND_METHOD_KEY] ?: "WHATSAPP_SMS"
    }

    val sosCustomMessage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SOS_CUSTOM_MESSAGE_KEY] ?: DEFAULT_SOS_MESSAGE
    }

    val sosSelectedContactIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[SOS_SELECTED_CONTACT_IDS_KEY] ?: "[]"
        try {
            val arr = org.json.JSONArray(jsonStr)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    val sosDestinatariosRespaldo: Flow<List<com.calendarioazulpixel.domain.model.DestinatarioRespaldo>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[SOS_DESTINATARIOS_RESPALDO_KEY] ?: "[]"
        try {
            val arr = org.json.JSONArray(jsonStr)
            val list = mutableListOf<com.calendarioazulpixel.domain.model.DestinatarioRespaldo>()
            for (i in 0 until arr.length()) {
                list.add(com.calendarioazulpixel.domain.model.DestinatarioRespaldo.fromJson(arr.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveSosDestinatariosRespaldo(destinatarios: List<com.calendarioazulpixel.domain.model.DestinatarioRespaldo>) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val arr = org.json.JSONArray()
                destinatarios.forEach { arr.put(it.toJson()) }
                prefs[SOS_DESTINATARIOS_RESPALDO_KEY] = arr.toString()
            }
        }
    }

    // ==================== ALERTA DE APOYO FLOWS & MÉTODOS ====================
    val apoyoModalidad: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[APOYO_MODALIDAD_KEY] ?: "WHATSAPP_DIRECTO"
    }

    val apoyoContactoNombre: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[APOYO_CONTACTO_NOMBRE_KEY] ?: ""
    }

    val apoyoContactoTelefono: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[APOYO_CONTACTO_TELEFONO_KEY] ?: ""
    }

    val apoyoLinkGrupo: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[APOYO_LINK_GRUPO_KEY] ?: ""
    }

    suspend fun saveApoyoModalidad(modalidad: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[APOYO_MODALIDAD_KEY] = modalidad
            }
        }
    }

    suspend fun saveApoyoContacto(nombre: String, telefono: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[APOYO_CONTACTO_NOMBRE_KEY] = nombre
                prefs[APOYO_CONTACTO_TELEFONO_KEY] = telefono
            }
        }
    }

    suspend fun saveApoyoLinkGrupo(link: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[APOYO_LINK_GRUPO_KEY] = link
                prefs[GRUPO_EMERGENCIA_1_LINK_KEY] = link
            }
        }
    }

    // ==================== CONTACTOS Y GRUPOS DE EMERGENCIA UNIFICADOS ====================
    val grupoEmergencia1Link: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[GRUPO_EMERGENCIA_1_LINK_KEY] ?: prefs[APOYO_LINK_GRUPO_KEY] ?: ""
    }

    val grupoEmergencia2Link: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[GRUPO_EMERGENCIA_2_LINK_KEY] ?: ""
    }

    suspend fun saveGrupoEmergencia1Link(link: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[GRUPO_EMERGENCIA_1_LINK_KEY] = link
                prefs[APOYO_LINK_GRUPO_KEY] = link
            }
        }
    }

    suspend fun saveGrupoEmergencia2Link(link: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[GRUPO_EMERGENCIA_2_LINK_KEY] = link
            }
        }
    }

    val emergenciaContactosList: Flow<List<com.calendarioazulpixel.domain.model.ContactoItem>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[EMERGENCIA_CONTACTOS_KEY] ?: "[]"
        try {
            val jsonArray = org.json.JSONArray(jsonStr)
            val list = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
            for (i in 0 until jsonArray.length()) {
                list.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveEmergenciaContacto(contacto: com.calendarioazulpixel.domain.model.ContactoItem) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonStr = prefs[EMERGENCIA_CONTACTOS_KEY] ?: "[]"
                val list = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
                try {
                    val jsonArray = org.json.JSONArray(jsonStr)
                    for (i in 0 until jsonArray.length()) {
                        list.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
                    }
                } catch (e: Exception) {}

                val existingIdx = list.indexOfFirst { it.id == contacto.id || (it.telefono.isNotBlank() && it.telefono == contacto.telefono) }
                if (existingIdx >= 0) {
                    list[existingIdx] = contacto
                } else {
                    if (list.size < 10) {
                        list.add(contacto)
                    }
                }

                val newArray = org.json.JSONArray()
                list.forEach { newArray.put(it.toJson()) }
                prefs[EMERGENCIA_CONTACTOS_KEY] = newArray.toString()
            }
        }
    }

    suspend fun saveEmergenciaContactosList(contactos: List<com.calendarioazulpixel.domain.model.ContactoItem>) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val limitedList = contactos.take(10)
                val newArray = org.json.JSONArray()
                limitedList.forEach { newArray.put(it.toJson()) }
                prefs[EMERGENCIA_CONTACTOS_KEY] = newArray.toString()
            }
        }
    }

    suspend fun deleteEmergenciaContacto(id: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonStr = prefs[EMERGENCIA_CONTACTOS_KEY] ?: "[]"
                val list = mutableListOf<com.calendarioazulpixel.domain.model.ContactoItem>()
                try {
                    val jsonArray = org.json.JSONArray(jsonStr)
                    for (i in 0 until jsonArray.length()) {
                        list.add(com.calendarioazulpixel.domain.model.ContactoItem.fromJson(jsonArray.getJSONObject(i)))
                    }
                } catch (e: Exception) {}

                list.removeAll { it.id == id }

                val newArray = org.json.JSONArray()
                list.forEach { newArray.put(it.toJson()) }
                prefs[EMERGENCIA_CONTACTOS_KEY] = newArray.toString()
            }
        }
    }

    suspend fun saveSosButtonScale(scale: Int) {
        val clamped = scale.coerceIn(64, 150)
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_BUTTON_SCALE_KEY] = clamped
            }
        }
    }

    suspend fun saveSosActivationHold(seconds: Int) {
        val clamped = seconds.coerceIn(1, 5)
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_ACTIVATION_HOLD_KEY] = clamped
            }
        }
    }

    suspend fun saveSosCountdown(seconds: Int) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_COUNTDOWN_KEY] = seconds
            }
        }
    }

    suspend fun saveSosToggles(
        gps: Boolean,
        vibration: Boolean,
        sound: Boolean,
        visibleCountdown: Boolean
    ) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_GPS_ENABLED_KEY] = gps
                prefs[SOS_VIBRATION_ENABLED_KEY] = vibration
                prefs[SOS_SOUND_ENABLED_KEY] = sound
                prefs[SOS_VISIBLE_COUNTDOWN_KEY] = visibleCountdown
            }
        }
    }

    suspend fun saveSosSendMethod(method: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_SEND_METHOD_KEY] = method
            }
        }
    }

    suspend fun saveSosCustomMessage(message: String) {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_CUSTOM_MESSAGE_KEY] = message
            }
        }
    }

    suspend fun saveSosSelectedContactIds(ids: List<String>) {
        val max15 = ids.take(15)
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                val jsonArr = org.json.JSONArray()
                max15.forEach { jsonArr.put(it) }
                prefs[SOS_SELECTED_CONTACT_IDS_KEY] = jsonArr.toString()
            }
        }
    }

    suspend fun resetSosVisualConfig() {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_BUTTON_SCALE_KEY] = 100
                prefs[SOS_ACTIVATION_HOLD_KEY] = 2
                prefs[SOS_COUNTDOWN_KEY] = 5
                prefs[SOS_GPS_ENABLED_KEY] = true
                prefs[SOS_VIBRATION_ENABLED_KEY] = true
                prefs[SOS_SOUND_ENABLED_KEY] = true
                prefs[SOS_VISIBLE_COUNTDOWN_KEY] = true
            }
        }
    }

    suspend fun resetAllSosConfig() {
        withContext(NonCancellable) {
            context.dataStore.edit { prefs ->
                prefs[SOS_BUTTON_SCALE_KEY] = 100
                prefs[SOS_ACTIVATION_HOLD_KEY] = 2
                prefs[SOS_COUNTDOWN_KEY] = 5
                prefs[SOS_GPS_ENABLED_KEY] = true
                prefs[SOS_VIBRATION_ENABLED_KEY] = true
                prefs[SOS_SOUND_ENABLED_KEY] = true
                prefs[SOS_VISIBLE_COUNTDOWN_KEY] = true
                prefs[SOS_SEND_METHOD_KEY] = "WHATSAPP_SMS"
                prefs[SOS_CUSTOM_MESSAGE_KEY] = DEFAULT_SOS_MESSAGE
                prefs.remove(SOS_SELECTED_CONTACT_IDS_KEY)
            }
        }
    }
}

data class UbicacionOverrideData(
    val latitud: Double?,
    val longitud: Double?,
    val direccion: String?,
    val estadoUbicacion: String,
    val esUbicacionVerificada: Boolean,
    val fechaVerificacion: String?,
    val adminVerificador: String?
)

fun EstablecimientoEron.applyOverride(override: UbicacionOverrideData?): EstablecimientoEron {
    if (override == null) return this
    return this.copy(
        direccion = override.direccion ?: this.direccion,
        latitud = override.latitud ?: this.latitud,
        longitud = override.longitud ?: this.longitud,
        estadoUbicacion = override.estadoUbicacion,
        esUbicacionVerificada = override.esUbicacionVerificada,
        fechaVerificacion = override.fechaVerificacion ?: this.fechaVerificacion,
        adminVerificador = override.adminVerificador ?: this.adminVerificador
    )
}

