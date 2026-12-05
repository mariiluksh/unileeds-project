package com.example

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.*

class ServerTest {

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
    fun `manifest endpoint returns 200`() = testApplication {
        configure()
        val response = client.get("/manifest.webmanifest")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Unileeds"))
    }
}
