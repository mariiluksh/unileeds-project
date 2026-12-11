package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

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

    @Test
    fun `Finds lecture by module code including spaces and case-insensitively`() {
        val timetable = sampleStudent().timetable

        val comp2850 = timetable.getLectureByModuleCode("comp2850")
        assertNotNull(comp2850)
        assertEquals("Software Engineering", comp2850.title)
        assertEquals("Dr. Sarah Mitchell", comp2850.lecturer)
        assertEquals("Lab", comp2850.sessionType)
        assertTrue(comp2850.description.isNotBlank())

        val skills = timetable.getLectureByModuleCode("COMP Skills")
        assertNotNull(skills)
        assertEquals("Interview Skills", skills.title)
        assertEquals("Alex Turner", skills.lecturer)
    }

    @Test
    fun `Returns null when module code does not exist or timetable is empty`() {
        val timetable = sampleStudent().timetable
        assertNull(timetable.getLectureByModuleCode("NONEXISTENT"))

        val empty = Timetable(1, emptyList())
        assertNull(empty.getLectureByModuleCode("COMP2850"))
    }

    @Test
    fun `Returns all sessions for a given module code`() {
        val timetable = sampleStudent().timetable

        assertEquals(3, timetable.getLecturesByModuleCode("COMP2850").size)
        assertEquals(2, timetable.getLecturesByModuleCode("comp2870").size)
        assertTrue(timetable.getLecturesByModuleCode("UNKNOWN").isEmpty())
    }
}