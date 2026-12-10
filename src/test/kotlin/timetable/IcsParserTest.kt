package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IcsParserTest {

    private val leedsSampleIcs = """
        BEGIN:VCALENDAR
        VERSION:2.0
        X-WR-CALNAME:University of Leeds - Personal timetable: Alex Student [sc22a
         s]
        BEGIN:VEVENT
        DTSTART;TZID=Europe/London:20260928T140000
        DTEND;TZID=Europe/London:20260928T160000
        SUMMARY:COMP287001 - COMP287001/LEC 2/01 <08-10>
        LOCATION:Chemistry LT A (2.15)
        DESCRIPTION:Activity/Session Type: Lecture\n\nModule code: COMP287001\n\n
         Module Name: Theoret Found of Comp Sci II\n\nStaff member(s): Prof Krist
         ina Vuskovic\n\nRecording status (applies to on-campus teaching only): R
         ecording
        END:VEVENT
        BEGIN:VEVENT
        DTSTART;TZID=Europe/London:20260929T110000
        DTEND;TZID=Europe/London:20260929T130000
        SUMMARY:COMP285001 - COMP285001/LEC 1/03
        LOCATION:William Bragg Computing UG teaching lab (2.05)
        DESCRIPTION:Activity/Session Type: Lab\n\nModule code: COMP285001\n\nModu
         le Name: Software Engineering\n\nStaff member(s): Ping Lu
        END:VEVENT
        BEGIN:VEVENT
        DTSTART;TZID=Europe/London:20261012T090000
        DTEND;TZID=Europe/London:20261012T100000
        SUMMARY:COMP286001 - COMP286001/LEC 1/01
        LOCATION:Roger Stevens LT 20
        DESCRIPTION:Activity/Session Type: Lecture\n\nModule code: COMP286001\n\n
         Module Name: Beyond the Core\n\nStaff member(s): Dr Mantas Mikaitis
        END:VEVENT
        END:VCALENDAR
    """.trimIndent()

    @Test
    fun `parses Leeds VEVENTs with folded lines and filters to requested week`() {
        val result = IcsParser.parseForWeek(leedsSampleIcs, LocalDate.of(2026, 9, 28))

        assertEquals("Alex Student", result.studentName)
        assertEquals(2, result.lectures.size)

        val first = result.lectures[0]
        assertEquals("COMP287001", first.moduleCode)
        assertEquals("Theoret Found of Comp Sci II", first.title)
        assertEquals(DayOfWeek.MONDAY, first.day)
        assertEquals(LocalTime(14, 0), first.start)
        assertEquals(LocalTime(16, 0), first.end)
        assertEquals("Chemistry LT A (2.15)", first.room)
        assertEquals("Prof Kristina Vuskovic", first.lecturer)
        assertEquals("Lecture", first.sessionType)
        assertEquals("Recording: Recording", first.description)

        val second = result.lectures[1]
        assertEquals("COMP285001", second.moduleCode)
        assertEquals("Software Engineering", second.title)
        assertEquals(DayOfWeek.TUESDAY, second.day)
        assertEquals("Ping Lu", second.lecturer)
        assertEquals("Lab", second.sessionType)
    }

    @Test
    fun `falls back to next upcoming week when reference week has no lectures`() {
        // 2026-10-05 week has no events; next upcoming week is 2026-10-12
        val result = IcsParser.parseForWeek(leedsSampleIcs, LocalDate.of(2026, 10, 5))

        assertEquals(1, result.lectures.size)
        assertEquals("COMP286001", result.lectures[0].moduleCode)
        assertEquals("Beyond the Core", result.lectures[0].title)
    }

    @Test
    fun `converts UTC Z timestamps to Europe London time`() {
        // 2026-06-01 is in BST (UTC+1), so 08:00Z -> 09:00 London
        val utcIcs = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            DTSTART:20260601T080000Z
            DTEND:20260601T093000Z
            SUMMARY:COMP1234 - Summer Workshop
            LOCATION:Bragg 2.05
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val result = IcsParser.parseForWeek(utcIcs, LocalDate.of(2026, 6, 1))
        assertEquals(1, result.lectures.size)
        assertEquals(LocalTime(9, 0), result.lectures[0].start)
        assertEquals(LocalTime(10, 30), result.lectures[0].end)
        assertEquals("COMP1234", result.lectures[0].moduleCode)
        assertEquals("Summer Workshop", result.lectures[0].title)
    }

    @Test
    fun `returns empty lectures for calendar without events`() {
        val result = IcsParser.parseForWeek("BEGIN:VCALENDAR\nVERSION:2.0\nEND:VCALENDAR")
        assertEquals("Leeds Student", result.studentName)
        assertTrue(result.lectures.isEmpty())
    }
}
