package timetable

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.plus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TimetableViewTest {
    // 2026-11-30 is a Monday
    private fun at(dayOffset: Int, hour: Int, minute: Int = 0) =
        LocalDateTime(LocalDate(2026, 11, 30).plus(dayOffset, DateTimeUnit.DAY), LocalTime(hour, minute))

    private val lectures = listOf(
        Lecture("A", "Alpha", DayOfWeek.MONDAY, LocalTime(9, 0), LocalTime(11, 0), "R1"),
        Lecture("B", "Beta", DayOfWeek.MONDAY, LocalTime(13, 0), LocalTime(14, 0), "R2"),
        Lecture("C", "Gamma", DayOfWeek.TUESDAY, LocalTime(12, 0), LocalTime(13, 0), "R3"),
        Lecture("D", "Delta", DayOfWeek.THURSDAY, LocalTime(14, 0), LocalTime(15, 0), "R4")
    )

    @Test
    fun `opens on today while lectures are left`() {
        val view = buildTimetableView(lectures, at(0, 8))
        assertEquals("Today", view.dayLabel)
        assertEquals(listOf("A", "B"), view.lectures.map { it.moduleCode })
    }

    @Test
    fun `jumps to the next day with lectures when today is done`() {
        val view = buildTimetableView(lectures, at(0, 14))
        assertEquals("Tuesday", view.dayLabel)
        assertEquals(listOf("C"), view.lectures.map { it.moduleCode })
    }

    @Test
    fun `skips empty days and wraps past the weekend`() {
        val view = buildTimetableView(lectures, at(3, 16)) // Thursday after the last lecture
        assertEquals("Monday", view.dayLabel)
        assertEquals("Monday 09:00", view.nextUp?.whenText)
    }

    @Test
    fun `marks past current and upcoming lectures today`() {
        val view = buildTimetableView(lectures + Lecture("E", "Eps", DayOfWeek.MONDAY, LocalTime(8, 0), LocalTime(9, 0), "R5"), at(0, 10))
        assertEquals(listOf("past", "current", "upcoming"), view.lectures.map { it.status })
    }

    @Test
    fun `next up shows the live lecture with time left`() {
        val next = buildTimetableView(lectures, at(0, 10, 15)).nextUp!!
        assertTrue(next.live)
        assertEquals("A", next.lecture.moduleCode)
        assertEquals("Now · ends in 45 min", next.whenText)
    }

    @Test
    fun `next up counts down to a later lecture today`() {
        val next = buildTimetableView(lectures, at(0, 11, 30)).nextUp!!
        assertEquals("B", next.lecture.moduleCode)
        assertEquals("in 1 h 30 min", next.whenText)
    }

    @Test
    fun `next up says tomorrow`() {
        assertEquals("Tomorrow 12:00", buildTimetableView(lectures, at(0, 15)).nextUp?.whenText)
    }

    @Test
    fun `a requested day overrides the default`() {
        val view = buildTimetableView(lectures, at(0, 8), DayOfWeek.THURSDAY)
        assertEquals("Thursday", view.dayLabel)
        assertEquals(listOf("upcoming"), view.lectures.map { it.status })
    }

    @Test
    fun `each module keeps one colour`() {
        val view = buildTimetableView(lectures, at(0, 8))
        assertEquals(2, view.lectures.map { it.colour }.distinct().size)
    }

    @Test
    fun `no lectures at all`() {
        val view = buildTimetableView(emptyList(), at(0, 8))
        assertNull(view.nextUp)
        assertTrue(view.lectures.isEmpty())
    }
}
