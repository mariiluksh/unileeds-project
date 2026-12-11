package com.example

import io.ktor.http.ContentType
import io.ktor.server.application.*
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import timetable.Lecture
import timetable.Student
import timetable.TimetableStore
import timetable.sampleStudent
import timetable.buildTimetableView
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

@OptIn(kotlin.time.ExperimentalTime::class)
fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, World!")
        }
        get("/pebble-index") {
            val sampleUser = PebbleUser(1, "John")
            call.respond(PebbleContent("pebble-index.html", mapOf("user" to sampleUser)))
        }
        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }
        get("/manifest.webmanifest") {
            call.respondText(
                """{"name":"Unileeds","short_name":"Unileeds","start_url":"/timetable","display":"standalone",""" +
                    """"background_color":"#faf8f5","theme_color":"#faf8f5"}""",
                ContentType.parse("application/manifest+json")
            )
        }
        get("/timetable") {
            val student: Student = TimetableStore.loadStudent()
            val requestedDay = call.request.queryParameters["day"]
                ?.let { day -> DayOfWeek.entries.firstOrNull { it.name.equals(day, ignoreCase = true) } }
            val now = Clock.System.now().toLocalDateTime(TimeZone.of("Europe/London"))
            val view = buildTimetableView(student.timetable.getLectures(), now, requestedDay)
            call.respondTemplate("timetable.peb", mapOf("view" to view, "student" to student))
        }
        get("/import") {
            call.respondTemplate(
                "import.peb",
                mapOf(
                    "error" to "",
                    "url" to "",
                    "hasImported" to TimetableStore.hasImportedCalendar()
                )
            )
        }
        post("/import") {
            val url = call.receiveParameters()["url"].orEmpty()
            try {
                TimetableStore.importFromUrl(url)
                call.respondRedirect("/timetable")
            } catch (e: Exception) {
                call.respondTemplate(
                    "import.peb",
                    mapOf(
                        "error" to (e.message ?: "Import failed"),
                        "url" to url,
                        "hasImported" to TimetableStore.hasImportedCalendar()
                    )
                )
            }
        }
        post("/import/clear") {
            TimetableStore.clear()
            call.respondRedirect("/timetable")
        }
        get("/lecture/{moduleCode}") {
            val moduleCode = call.parameters["moduleCode"]
            val student = TimetableStore.loadStudent()
            val sessions = moduleCode?.let {
                student.timetable.getLecturesByModuleCode(it)
            }.orEmpty()

            if (sessions.isEmpty()) {
                call.respond(HttpStatusCode.NotFound, "Lecture not found")
            } else {
                val requestedDay = call.request.queryParameters["day"]
                val requestedStart = call.request.queryParameters["start"]
                val lecture = sessions.firstOrNull { s ->
                    (requestedDay == null || s.day.name.equals(requestedDay, ignoreCase = true)) &&
                        (requestedStart == null || "%02d:%02d".format(s.start.hour, s.start.minute) == requestedStart)
                } ?: sessions.first()

                call.respondTemplate(
                    "lecture.peb",
                    mapOf(
                        "lecture" to lecture,
                        "sessions" to sessions,
                        "week" to student.timetable.week,
                        "student" to student
                    )
                )
            }
        }
    }
}