package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

data class ImportedTimetable(
    val studentName: String,
    val lectures: List<Lecture>
)

object IcsParser {
    private val LONDON = ZoneId.of("Europe/London")
    private val BASIC_UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
    private val BASIC_LOCAL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
    private val MODULE_REGEX = Regex("""\b[A-Z]{4}\d{4,6}\b""")

    private data class DatedLecture(val date: LocalDate, val lecture: Lecture)

    fun parseForWeek(
        icsText: String,
        referenceDate: LocalDate = LocalDate.now(LONDON)
    ): ImportedTimetable {
        val unfolded = icsText.replace(Regex("\r?\n[ \t]"), "")
        val studentName = extractStudentName(unfolded)

        val allDated = unfolded.split("BEGIN:VEVENT")
            .drop(1)
            .mapNotNull { parseEvent(it.substringBefore("END:VEVENT")) }

        if (allDated.isEmpty()) {
            return ImportedTimetable(studentName, emptyList())
        }

        val currentWeek = filterWeek(allDated, referenceDate)
        val lectures = if (currentWeek.isNotEmpty()) {
            currentWeek
        } else {
            val fallbackDate = allDated
                .map { it.date }
                .filter { !it.isBefore(referenceDate) }
                .minOrNull()
                ?: allDated.maxOf { it.date }
            filterWeek(allDated, fallbackDate)
        }

        return ImportedTimetable(studentName, lectures)
    }

    private fun filterWeek(events: List<DatedLecture>, anchor: LocalDate): List<Lecture> {
        val weekStart = anchor.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        return events
            .filter { !it.date.isBefore(weekStart) && !it.date.isAfter(weekEnd) }
            .map { it.lecture }
            .sortedWith(compareBy({ it.day.ordinal }, { it.start }))
    }

    private fun extractStudentName(unfolded: String): String =
        unfolded.lineSequence()
            .firstOrNull { it.startsWith("X-WR-CALNAME:", ignoreCase = true) }
            ?.substringAfter("Personal timetable:", missingDelimiterValue = "")
            ?.substringBefore("[")
            ?.trim()
            ?.ifBlank { null }
            ?: "Leeds Student"

    private fun parseEvent(block: String): DatedLecture? {
        val fields = parseFields(block)
        val start = parseDateTime(fields["DTSTART"] ?: return null) ?: return null
        val end = parseDateTime(fields["DTEND"] ?: return null) ?: return null

        val summary = unescape(fields["SUMMARY"] ?: "Untitled")
        val room = unescape(fields["LOCATION"] ?: "TBA")
        val rawDesc = unescape(fields["DESCRIPTION"] ?: "")

        fun descField(prefix: String): String? =
            rawDesc.lineSequence()
                .firstOrNull { it.startsWith(prefix, ignoreCase = true) }
                ?.substringAfter(":")
                ?.trim()
                ?.ifBlank { null }

        val moduleCode = descField("Module code:")
            ?: MODULE_REGEX.find(summary)?.value
            ?: summary.substringBefore(" -").substringBefore(" ").ifBlank { summary }
        val title = descField("Module Name:")
            ?: summary.removePrefix(moduleCode).trim(' ', '-', ':', '/').ifBlank { summary }
        val sessionType = descField("Activity/Session Type:") ?: "Lecture"
        val lecturer = descField("Staff member(s):") ?: ""
        val recording = descField("Recording status")
        val description = when {
            recording != null -> "Recording: $recording"
            descField("Module Name:") != null -> ""
            else -> rawDesc
        }

        val lecture = Lecture(
            moduleCode = moduleCode,
            title = title,
            day = DayOfWeek.valueOf(start.dayOfWeek.name),
            start = LocalTime(start.hour, start.minute),
            end = LocalTime(end.hour, end.minute),
            room = room,
            lecturer = lecturer,
            sessionType = sessionType,
            description = description
        )
        return DatedLecture(start.toLocalDate(), lecture)
    }

    private fun parseFields(block: String): Map<String, String> =
        block.lines().mapNotNull { line ->
            val idx = line.indexOf(':')
            if (idx == -1) return@mapNotNull null
            val key = line.substring(0, idx).substringBefore(';').uppercase()
            key to line.substring(idx + 1).trim()
        }.toMap()

    private fun parseDateTime(raw: String): ZonedDateTime? = runCatching {
        when {
            raw.endsWith("Z") -> LocalDateTime.parse(raw, BASIC_UTC)
                .atZone(ZoneOffset.UTC)
                .withZoneSameInstant(LONDON)
            raw.contains("T") -> LocalDateTime.parse(raw, BASIC_LOCAL)
                .atZone(LONDON)
            else -> null
        }
    }.getOrNull()

    private fun unescape(s: String): String = s
        .replace("\\n", "\n")
        .replace("\\,", ",")
        .replace("\\;", ";")
        .replace("\\\\", "\\")
}
