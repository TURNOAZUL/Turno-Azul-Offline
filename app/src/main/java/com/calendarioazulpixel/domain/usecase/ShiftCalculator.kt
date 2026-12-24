package com.calendarioazulpixel.domain.usecase

import java.util.Calendar

enum class TipoTurno { DOCE_VEINTICUATRO, VEINTICUATRO_CUARENTA_OCHO, DIEZ_CINCO }
enum class TurnoType { DIA, NOCHE, TRABAJO, LIBRE, DESCANSO }
enum class Compania { AMARILLA, ROJA, AZUL, ORION, BRAVO }

fun safeParseTipoTurno(str: String?): TipoTurno {
    if (str.isNullOrBlank()) return TipoTurno.DOCE_VEINTICUATRO
    return try {
        TipoTurno.valueOf(str.uppercase())
    } catch (e: Exception) {
        when {
            str.contains("24") && str.contains("48") -> TipoTurno.VEINTICUATRO_CUARENTA_OCHO
            str.contains("10") || str.contains("5") -> TipoTurno.DIEZ_CINCO
            else -> TipoTurno.DOCE_VEINTICUATRO
        }
    }
}

fun safeParseCompania(str: String?, default: Compania = Compania.AMARILLA): Compania {
    if (str.isNullOrBlank()) return default
    return try {
        Compania.valueOf(str.uppercase())
    } catch (e: Exception) {
        when {
            str.contains("AMARILLA", ignoreCase = true) -> Compania.AMARILLA
            str.contains("ROJA", ignoreCase = true) -> Compania.ROJA
            str.contains("AZUL", ignoreCase = true) -> Compania.AZUL
            str.contains("ORION", ignoreCase = true) -> Compania.ORION
            str.contains("BRAVO", ignoreCase = true) -> Compania.BRAVO
            else -> default
        }
    }
}

object ShiftCalculator {

    /**
     * Calcula qué turno toca para el ciclo 12H x 24H.
     * Basado en la rotación oficial de 6 días: 1.º NOCHE -> LIBRE -> 2.º DÍA -> 4.º NOCHE -> LIBRE -> 3.er DÍA.
     */
    fun calcularTurno(targetTimeInMillis: Long, compania: Compania): TurnoType {
        val calTarget = Calendar.getInstance().apply { timeInMillis = targetTimeInMillis }
        
        // ANCLA ABSOLUTA 12H x 24H: 24 de Diciembre de 2026 es 1.er TURNO NOCHE para C. Amarilla (Posición 0).
        val calAnchor = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        fun zeroTime(c: Calendar) {
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
        }
        
        zeroTime(calTarget)
        zeroTime(calAnchor)
        
        val diffMillis = calTarget.timeInMillis - calAnchor.timeInMillis
        val diffDays = Math.round(diffMillis.toDouble() / (1000 * 60 * 60 * 24)).toLong()

        val companyOffset = when (compania) {
            Compania.AMARILLA -> 0
            Compania.AZUL -> 2
            Compania.ROJA -> 4
            else -> 0
        }

        val effectiveDiff = diffDays - companyOffset
        val modulo = ((effectiveDiff % 6) + 6) % 6

        return when (modulo.toInt()) {
            0 -> TurnoType.NOCHE
            1 -> TurnoType.LIBRE
            2 -> TurnoType.DIA
            3 -> TurnoType.NOCHE
            4 -> TurnoType.LIBRE
            5 -> TurnoType.DIA
            else -> TurnoType.LIBRE
        }
    }

    /**
     * Calcula qué turno toca para el ciclo 24H x 48H
     */
    fun calcularTurno24x48(targetTimeInMillis: Long, compania: Compania): TurnoType {
        val calTarget = Calendar.getInstance().apply { timeInMillis = targetTimeInMillis }
        
        // FECHA DE REFERENCIA 24H x 48H: Miércoles 14 de Octubre de 2026.
        // Ese día, C. Azul tiene turno de TRABAJO.
        val calAnchor = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 14, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        fun zeroTime(c: Calendar) {
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
        }
        
        zeroTime(calTarget)
        zeroTime(calAnchor)
        
        val diffMillis = calTarget.timeInMillis - calAnchor.timeInMillis
        val diffDays = Math.round(diffMillis.toDouble() / (1000 * 60 * 60 * 24)).toLong()

        val companyOffset = when (compania) {
            Compania.AZUL -> 0
            Compania.ROJA -> 1
            Compania.AMARILLA -> 2
            else -> 0
        }

        val effectiveDiff = diffDays - companyOffset
        val modulo = ((effectiveDiff % 3) + 3) % 3

        return if (modulo.toInt() == 0) TurnoType.TRABAJO else TurnoType.LIBRE
    }
    
    /**
     * Calcula el subturno para un día específico de 24H x 48H.
     * Solo válido si calcularTurno24x48(...) == TurnoType.TRABAJO.
     */
    fun calcularSubturno24(
        targetTimeInMillis: Long, 
        subturnoInicial: String, 
        refMillis: Long,
        compania: Compania
    ): String {
        // Si no hay referencia inicial guardada, devolvemos el valor por defecto seleccionado
        if (refMillis == 0L) return subturnoInicial
        
        val calAnchor = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 14, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        fun getCycleIndex(millis: Long): Long {
            if (millis == 0L) return 0L
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            
            val diffDays = Math.round((cal.timeInMillis - calAnchor.timeInMillis).toDouble() / (1000 * 60 * 60 * 24)).toLong()
            val companyOffset = when (compania) {
                Compania.AZUL -> 0
                Compania.ROJA -> 1
                Compania.AMARILLA -> 2
                else -> 0
            }
            val effectiveDiff = diffDays - companyOffset
            // Cada ciclo de 24Hx48H dura 3 días exactos.
            return Math.floorDiv(effectiveDiff, 3L)
        }

        val targetCycle = getCycleIndex(targetTimeInMillis)
        val recentCycle = getCycleIndex(refMillis)
        
        val deltaCycles = targetCycle - recentCycle
        val isSameSub = (deltaCycles % 2L == 0L)
        
        return if (isSameSub) {
            subturnoInicial // Mismo subturno que en el ciclo de referencia
        } else {
            // Alterna
            if (subturnoInicial == "2/4") "3/1" else "2/4"
        }
    }
    
    /**
     * Calcula qué turno toca para el ciclo 10D x 5D
     */
    fun calcularTurno10x5(targetTimeInMillis: Long, compania: Compania): TurnoType {
        val calTarget = Calendar.getInstance().apply { timeInMillis = targetTimeInMillis }
        
        // FECHA DE REFERENCIA 10D x 5D: 14 de Octubre de 2026.
        // Ese día, C. ORION es el día 0 de su ciclo de 15 días (10 trabajo, 5 descanso).
        // C. BRAVO está en su día 10 del ciclo, que corresponde al inicio de sus 5 días de descanso.
        val calAnchor = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 14, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        fun zeroTime(c: Calendar) {
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
        }
        
        zeroTime(calTarget)
        zeroTime(calAnchor)
        
        val diffMillis = calTarget.timeInMillis - calAnchor.timeInMillis
        val diffDays = Math.round(diffMillis.toDouble() / (1000 * 60 * 60 * 24)).toLong()

        // Desfases: Orion=0, Bravo=10 (Bravo lleva 10 días de diferencia)
        val companyOffset = when (compania) {
            Compania.ORION -> 0
            Compania.BRAVO -> 10
            else -> 0
        }

        val effectiveDiff = diffDays + companyOffset
        val modulo = ((effectiveDiff % 15) + 15) % 15

        // Los primeros 10 días (0 a 9) son DÍA LABORAL, los últimos 5 (10 a 14) son DESCANSO
        return if (modulo.toInt() < 10) TurnoType.TRABAJO else TurnoType.DESCANSO
    }
    
    /**
     * Calcula el subturno para un día específico de 12H x 24H.
     * Garantiza de forma estricta la secuencia: 1.º NOCHE -> LIBRE -> 2.º DÍA -> 4.º NOCHE -> LIBRE -> 3.er DÍA -> 1.er NOCHE.
     */
    fun calcularSubturno(
        targetTimeInMillis: Long, 
        tipo: TurnoType, 
        subDia: String, refDia: Long,
        subNoche: String, refNoche: Long,
        compania: Compania
    ): String {
        if (tipo != TurnoType.DIA && tipo != TurnoType.NOCHE) return ""
        
        val calTarget = Calendar.getInstance().apply { timeInMillis = targetTimeInMillis }
        val calAnchor = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        fun zeroTime(c: Calendar) {
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
        }
        
        zeroTime(calTarget)
        zeroTime(calAnchor)
        
        val diffMillis = calTarget.timeInMillis - calAnchor.timeInMillis
        val diffDays = Math.round(diffMillis.toDouble() / (1000 * 60 * 60 * 24)).toLong()

        val companyOffset = when (compania) {
            Compania.AMARILLA -> 0
            Compania.AZUL -> 2
            Compania.ROJA -> 4
            else -> 0
        }

        val effectiveDiff = diffDays - companyOffset
        val modulo = ((effectiveDiff % 6) + 6) % 6

        return when (modulo.toInt()) {
            0 -> "1" // 1.er TURNO NOCHE (24 de dic)
            2 -> "2" // 2.º TURNO DÍA (26 de dic)
            3 -> "4" // 4.º TURNO NOCHE (27 de dic)
            5 -> "3" // 3.er TURNO DÍA (29 de dic)
            else -> if (tipo == TurnoType.NOCHE) "1" else "2"
        }
    }
}