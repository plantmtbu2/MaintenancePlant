package com.pama.plant2.mechanics.domain.usecase

import com.pama.plant2.mechanics.domain.model.AppSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeAndFilterUseCases {

    private val isoDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    private val displayDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)
    private val timeHHMMFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val timeHHMMSSFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US)

    fun todayIso(): String = LocalDate.now().format(isoDateFormatter)

    fun nowHHMM(): String = LocalTime.now().format(timeHHMMFormatter)

    fun nowHHMMSS(): String = LocalTime.now().format(timeHHMMSSFormatter)

    fun formatDateDDMMYYYY(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return LocalDate.now().format(displayDateFormatter)
        val clean = dateStr.trim()
        if (Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(clean)) return clean
        val iso = formatDateForInput(clean)
        return runCatching {
            LocalDate.parse(iso.take(10), isoDateFormatter).format(displayDateFormatter)
        }.getOrElse { dateStr }
    }

    fun formatTimeHHMM(timeStr: String?): String {
        if (timeStr.isNullOrBlank()) return ""
        val clean = timeStr.trim()
        if (Regex("^\\d{2}:\\d{2}$").matches(clean)) return clean
        if (Regex("^\\d{2}:\\d{2}:\\d{2}$").matches(clean)) return clean.take(5)
        if (Regex("^\\d{1,2}:\\d{2}$").matches(clean)) {
            val parts = clean.split(":")
            return "${parts[0].padStart(2, '0')}:${parts[1]}"
        }
        return clean
    }

    fun formatDateForInput(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return todayIso()
        val clean = dateStr.trim()
        if (Regex("^\\d{1,2}/\\d{1,2}/\\d{4}$").matches(clean)) {
            val parts = clean.split("/")
            val d = parts[0].padStart(2, '0')
            val m = parts[1].padStart(2, '0')
            val y = parts[2]
            return "$y-$m-$d"
        }
        if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(clean)) return clean
        if (Regex("^\\d{4}-\\d{2}-\\d{2}T.*").matches(clean)) return clean.take(10)
        return runCatching {
            java.time.Instant.parse(clean)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
                .format(isoDateFormatter)
        }.getOrElse { todayIso() }
    }

    fun calculateDurationLabel(startTime: String?, finishTime: String?): String {
        val start = formatTimeHHMM(startTime)
        val finish = formatTimeHHMM(finishTime)
        if (!Regex("^\\d{2}:\\d{2}$").matches(start) || !Regex("^\\d{2}:\\d{2}$").matches(finish)) {
            return "1.0 Jam"
        }
        val sParts = start.split(":")
        val fParts = finish.split(":")
        val sMin = (sParts[0].toIntOrNull() ?: 0) * 60 + (sParts[1].toIntOrNull() ?: 0)
        var fMin = (fParts[0].toIntOrNull() ?: 0) * 60 + (fParts[1].toIntOrNull() ?: 0)
        if (fMin < sMin) fMin += 24 * 60
        val diffHours = (fMin - sMin) / 60.0
        return String.format(Locale.US, "%.1f Jam", maxOf(0.1, diffHours))
    }

    fun isRigidUnitCode(codeUnit: String?, settings: AppSettings): Boolean {
        val clean = codeUnit?.trim()?.uppercase().orEmpty()
        if (clean.isEmpty()) return false
        val prefixes = settings.unit.rigidPrefixes.ifEmpty { listOf("DT", "RD") }
        return prefixes.any { pref ->
            val p = pref.trim().uppercase()
            p.isNotEmpty() && clean.startsWith(p)
        }
    }

    fun isArticUnitCode(codeUnit: String?, settings: AppSettings): Boolean {
        val clean = codeUnit?.trim()?.uppercase().orEmpty()
        if (clean.isEmpty()) return false
        val prefixes = settings.unit.articPrefixes.ifEmpty { listOf("AD", "MG", "AT", "GR", "CP", "WL") }
        return prefixes.any { pref ->
            val p = pref.trim().uppercase()
            p.isNotEmpty() && clean.startsWith(p)
        }
    }
}
