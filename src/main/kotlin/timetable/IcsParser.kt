package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

object IcsParser {
    private val LONDON = ZoneId.of("Europe/London")
    private val BASIC_UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
    private val BASIC_LOCAL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
    private val MODULE_REGEX = Regex("""\b[A-Z]{4}\d\b""")

    fun parseForWeek(icsText: String, referenceDate: LocalDate = LocalDate.now(LONDON)): List<Lecture> {
        val weekStart = referenceDate.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        
        val unfolded = icsText.replace(Regex("\r?\n[ \t]"), "")
        val events = unfolded.split("BEGIN:VEVENT").drop(1)

        return events.mapNotNull { raw -> 
        val block = raw.substringBefore("END:VEVENT")
        val field = parseFields(block)

        val start = parseDateTime(fields["DTSTART"] ?: return@mapNotNull null) ?: return@mapNotNull null
        val end = parseDateTime(fields["DTEND"] ?: return@mapNotNull null) ?: return@mapNotNull null

        val date = start.toLocalDate()
        if (date.isBefore(weekStart) || date.isAfter(weekEnd)) return@mapNotNull null


        val summary = unescape(fields["SUMMARY"] ?: "Untitled")         
        val room = unescape(fields["LOCATION"] ?: "TBA")
        val description = unescape(fields["DESCRIPTION"] ?: "")
        val moduleCode = MODULE_REGEX.find(summary)?.value ?: summary.substringBefore(" ")
        val title = summary.removePrefix(moduleCode).trim(' ', '-',':','/')
            .ifBlank { summary }

        Lecture(
            moduleCode = moduleCode,
            title = title,
            day = DayOfWeek.valueOf(start.DayOfWeek.name),
            start = LocalTime(start.hour, start.minute),
            end = LocalTime(end.hour, end.minute),
            room = room,
            description = description
        )
        }.sortedWith(compareBy({ it.day.ordinal }, { it.start }))
    }

    private fun parseFilds(block: String) : Map<String, String> = 
        block.lines().mapNotNull { line ->
            val idx = line.indexOf(':')
            if (idx == -1) return@mapNotNull null
            val key = line.substring(0, idx).substringBefore(';').uppercase()
            key to line.substring(idx + 1).trim()
        }.toMap()

    private fun parseDateTime(raw: String) : ZonedDateTime? = runCatching {
        when {
            raw.endsWith("Z") -> LocalDateTime.parse(raw, BAISC_UTC).atZone(ZoneOffset.UTC).withZoneSameInstant(LONDON)
            raw.endsWith("T") -> LocalDateTime.parse(raw, BAISC_LOCAL).atZone(LONDON)
        }
    }.getOrNull()

    private fun unescape(s: String) = s 
        .replace("\\n", "\n")
        .replace("\\,", ",")
        .replace("\\;", ";")
        .replace("\\\\", "\\")


}