package com.example

import io.ktor.http.ContentType
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import timetable.Lecture
import timetable.Student
import timetable.sampleStudent
import timetable.buildTimetableView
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
            val student: Student = sampleStudent()
            val requestedDay = call.request.queryParameters["day"]
                ?.let { day -> DayOfWeek.entries.firstOrNull { it.name.equals(day, ignoreCase = true) } }
            val now = Clock.System.now().toLocalDateTime(TimeZone.of("Europe/London"))
            val view = buildTimetableView(student.timetable.getLectures(), now, requestedDay)
            call.respondTemplate("timetable.peb", mapOf("view" to view, "student" to student))
        }
    }
}