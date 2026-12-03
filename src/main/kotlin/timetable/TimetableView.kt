package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

/** One lecture as the page shows it. [status] is "past", "current" or "upcoming". */
data class LectureCard(
    val moduleCode: String,
    val title: String,
    val room: String,
    val startText: String,
    val endText: String,
    val startMinute: Int,
    val endMinute: Int,
    val status: String,
    val colour: String
)

data class DayTab(val name: String, val label: String, val selected: Boolean, val today: Boolean)

/** The "next up" card: the lecture on now ([live]) or the next one to start. */
data class NextUp(val lecture: LectureCard, val whenText: String, val live: Boolean, val sameDay: Boolean)

data class TimetableView(
    val dayLabel: String,
    val showingToday: Boolean,
    val days: List<DayTab>,
    val lectures: List<LectureCard>,
    val nextUp: NextUp?
)

private val PALETTE = listOf("#e5487a", "#3b82f6", "#10b981", "#f59e0b", "#8b5cf6", "#06b6d4", "#ef4444", "#84cc16")
private val WEEKDAYS = listOf(
    DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
)

private fun LocalTime.minuteOfDay() = hour * 60 + minute
private fun LocalTime.text() = "%02d:%02d".format(hour, minute)
private fun DayOfWeek.label() = name.lowercase().replaceFirstChar { it.uppercase() }

/** Days from [from] until [to], 0..6. */
private fun daysUntil(from: DayOfWeek, to: DayOfWeek) = (to.ordinal - from.ordinal + 7) % 7

private fun duration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "$m min"
        m == 0 -> "$h h"
        else -> "$h h $m min"
    }
}

/**
 * Builds what the timetable page shows at [now].
 * With no [requestedDay] it opens on today, or on the next day that has lectures if nothing is left today.
 */
fun buildTimetableView(lectures: List<Lecture>, now: LocalDateTime, requestedDay: DayOfWeek? = null): TimetableView {
    val today = now.dayOfWeek
    val nowMinute = now.time.minuteOfDay()
    val colours = lectures.map { it.moduleCode }.distinct()
        .withIndex().associate { (i, code) -> code to PALETTE[i % PALETTE.size] }

    fun status(l: Lecture) = when {
        l.day != today -> "upcoming"
        l.end.minuteOfDay() <= nowMinute -> "past"
        l.start.minuteOfDay() <= nowMinute -> "current"
        else -> "upcoming"
    }

    fun card(l: Lecture) = LectureCard(
        l.moduleCode, l.title, l.room, l.start.text(), l.end.text(),
        l.start.minuteOfDay(), l.end.minuteOfDay(), status(l), colours.getValue(l.moduleCode)
    )

    val leftToday = lectures.any { it.day == today && it.end.minuteOfDay() > nowMinute }
    val defaultDay = when {
        leftToday -> today
        else -> (1..7).map { DayOfWeek.entries[(today.ordinal + it) % 7] }
            .firstOrNull { d -> lectures.any { it.day == d } } ?: today
    }
    val selected = requestedDay ?: defaultDay

    val tabDays = (WEEKDAYS + lectures.map { it.day }).distinct().sortedBy { it.ordinal }
    val days = tabDays.map { DayTab(it.name, it.label().take(3), it == selected, it == today) }

    val dayCards = lectures.filter { it.day == selected }.sortedBy { it.start.minuteOfDay() }.map(::card)

    // Next up: the lecture on right now, else the soonest start from now (wrapping to next week).
    val live = lectures.filter { status(it) == "current" }.minByOrNull { it.start.minuteOfDay() }
    val nextUp = if (live != null) {
        NextUp(card(live), "Now · ends in ${duration(live.end.minuteOfDay() - nowMinute)}", live = true, sameDay = true)
    } else {
        lectures.minByOrNull { l ->
            val d = daysUntil(today, l.day)
            val offset = if (d == 0 && l.start.minuteOfDay() <= nowMinute) 7 else d
            offset * 24 * 60 + l.start.minuteOfDay()
        }?.let { l ->
            val d = daysUntil(today, l.day)
            val startsLaterToday = d == 0 && l.start.minuteOfDay() > nowMinute
            val text = when {
                startsLaterToday -> "in ${duration(l.start.minuteOfDay() - nowMinute)}"
                d == 1 -> "Tomorrow ${l.start.text()}"
                d == 0 -> "Next ${l.day.label()} ${l.start.text()}"
                else -> "${l.day.label()} ${l.start.text()}"
            }
            NextUp(card(l), text, live = false, sameDay = startsLaterToday)
        }
    }

    return TimetableView(
        dayLabel = if (selected == today) "Today" else selected.label(),
        showingToday = selected == today,
        days = days,
        lectures = dayCards,
        nextUp = nextUp
    )
}
