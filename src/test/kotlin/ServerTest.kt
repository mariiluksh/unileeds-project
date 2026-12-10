package com.example

import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.parameters
import io.ktor.server.testing.testApplication
import timetable.TimetableStore
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.*

class ServerTest {

    private lateinit var tempDir: Path

    @BeforeTest
    fun setUp() {
        tempDir = Files.createTempDirectory("unileeds-test")
        TimetableStore.storagePath = tempDir.resolve("timetable.ics")
    }

    @AfterTest
    fun tearDown() {
        TimetableStore.clear()
        Files.deleteIfExists(tempDir)
    }

    @Test
    fun `test root endpoint`() = testApplication {
        configure()
        assertEquals(HttpStatusCode.OK, client.get("/").status)
    }

    @Test
    fun `timetable endpoint returns 200 and renders lectures with detail links`() = testApplication {
        configure()
        val response = client.get("/timetable?day=monday")
        assertEquals(HttpStatusCode.OK, response.status)

        val body = response.bodyAsText()
        assertTrue(body.contains("COMP2850"))
        assertTrue(body.contains("Software Engineering"))
        assertTrue(body.contains("COMP2860"))
        assertTrue(body.contains("/lecture/COMP2850"))
        assertTrue(body.contains("/import"))
    }

    @Test
    fun `lecture detail endpoint renders full details and weekly sessions`() = testApplication {
        configure()
        val response = client.get("/lecture/COMP2850")
        assertEquals(HttpStatusCode.OK, response.status)

        val body = response.bodyAsText()
        assertTrue(body.contains("Software Engineering"))
        assertTrue(body.contains("Dr. Sarah Mitchell"))
        assertTrue(body.contains("Bragg Teaching Lab (2.05)"))
        assertTrue(body.contains("All COMP2850 sessions this week"))
    }

    @Test
    fun `lecture detail endpoint matches case-insensitively and handles spaces`() = testApplication {
        configure()

        val lowercaseResponse = client.get("/lecture/comp2870")
        assertEquals(HttpStatusCode.OK, lowercaseResponse.status)
        assertTrue(lowercaseResponse.bodyAsText().contains("Theoretical Foundations"))

        val spaceResponse = client.get("/lecture/COMP%20Skills")
        assertEquals(HttpStatusCode.OK, spaceResponse.status)
        val spaceBody = spaceResponse.bodyAsText()
        assertTrue(spaceBody.contains("Interview Skills"))
        assertTrue(spaceBody.contains("Alex Turner"))
    }

    @Test
    fun `lecture detail endpoint selects specific session when day and start are provided`() = testApplication {
        configure()
        val response = client.get("/lecture/COMP2850?day=tuesday&start=15:00")
        assertEquals(HttpStatusCode.OK, response.status)

        val body = response.bodyAsText()
        assertTrue(body.contains("TUESDAY"))
        assertTrue(body.contains("15:00"))
        assertTrue(body.contains("Lecture"))
    }

    @Test
    fun `lecture detail endpoint returns 404 for unknown module`() = testApplication {
        configure()
        val response = client.get("/lecture/UNKNOWN")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `import page renders form and rejects invalid url`() = testApplication {
        configure()

        val getResponse = client.get("/import")
        assertEquals(HttpStatusCode.OK, getResponse.status)
        assertTrue(getResponse.bodyAsText().contains("Connect MyTimetable"))

        val postResponse = client.submitForm(
            url = "/import",
            formParameters = parameters { append("url", "not-a-valid-url") }
        )
        assertEquals(HttpStatusCode.OK, postResponse.status)
        assertTrue(postResponse.bodyAsText().contains("valid http://, https://, or webcal://"))
    }

    @Test
    fun `timetable and lecture details serve imported ics file and clear resets to sample`() = testApplication {
        configure()
        Files.writeString(
            TimetableStore.storagePath,
            """
            BEGIN:VCALENDAR
            VERSION:2.0
            X-WR-CALNAME:University of Leeds - Personal timetable: Test Student [ab12cd]
            BEGIN:VEVENT
            DTSTART;TZID=Europe/London:20260928T090000
            DTEND;TZID=Europe/London:20260928T100000
            SUMMARY:COMP999901 - COMP999901/LEC
            LOCATION:Roger Stevens LT 1
            DESCRIPTION:Activity/Session Type: Lecture\n\nModule code: COMP999901\n\nModule Name: Imported Module\n\nStaff member(s): Dr Import
            END:VEVENT
            END:VCALENDAR
            """.trimIndent()
        )

        val ttResponse = client.get("/timetable?day=monday")
        assertEquals(HttpStatusCode.OK, ttResponse.status)
        val ttBody = ttResponse.bodyAsText()
        assertTrue(ttBody.contains("Test Student"))
        assertTrue(ttBody.contains("Imported Module"))

        val detailResponse = client.get("/lecture/COMP999901")
        assertEquals(HttpStatusCode.OK, detailResponse.status)
        assertTrue(detailResponse.bodyAsText().contains("Dr Import"))

        val clearClient = createClient { followRedirects = false }
        val clearResponse = clearClient.post("/import/clear")
        assertEquals(HttpStatusCode.Found, clearResponse.status)
        assertFalse(TimetableStore.hasImportedCalendar())
    }

    @Test
    fun `manifest endpoint returns 200`() = testApplication {
        configure()
        val response = client.get("/manifest.webmanifest")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Unileeds"))
    }
}
