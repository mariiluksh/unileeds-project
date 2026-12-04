package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimetableTest {
    @Test
    fun `Student has the sample timetable`() {
        val student = sampleStudent()

        assertEquals(201711789, student.studentId)
        assertEquals("Polina Guhman", student.name)
        assertEquals("MEng Computer Science (Artificial Intelligence)", student.course)
        assertEquals(1, student.timetable.week)
    }

    @Test
    fun `Timetable returns all lectures`() {
        val lectures = sampleStudent().timetable.getLectures()

        assertEquals(9, lectures.size)
        assertEquals("COMP2850", lectures[0].moduleCode)
        assertEquals("Software Engineering", lectures[0].title)
        assertEquals(DayOfWeek.MONDAY, lectures[0].day)
        assertEquals("Bragg Teaching Lab (2.05)", lectures[0].room)
        assertEquals(LocalTime(9, 0), lectures[0].start)
        assertEquals(LocalTime(11, 0), lectures[0].end)
    }

    @Test
    fun `Lectures stored are ordered by day of week`() {
        val lectures = sampleStudent().timetable.getLectures()

        assertEquals(DayOfWeek.MONDAY, lectures.first().day)
        assertEquals(DayOfWeek.FRIDAY, lectures.last().day)
        assertEquals(lectures.sortedBy { it.day }, lectures)
    }

    @Test
    fun `Every module has more than one session`() {
        val perModule = sampleStudent().timetable.getLectures().groupingBy { it.moduleCode }.eachCount()

        assertEquals(4, perModule.size)
        perModule.forEach { (code, count) -> assert(count >= 2) { "$code only has $count session" } }
    }
}