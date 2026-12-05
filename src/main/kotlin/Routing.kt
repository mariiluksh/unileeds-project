package com.example

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import timetable.Lecture
import timetable.Student
import timetable.sampleStudent
import io.ktor.http.HttpStatusCode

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
        get("/timetable") {
            val student:Student = sampleStudent()
            call.respondTemplate("timetable.peb", mapOf("lectures" to student.timetable.getLectures()))
        }
        get("/lecture/{moduleCode}") {
            val moduleCode = call.parameters["moduleCode"]
            val student = sampleStudent()
            val lecture = moduleCode?.let {
                student.timetable.getLectureByModuleCode(it) 
            }

            if (lecture == null) {
                call.respond(HttpStatusCode.NotFound, "Lecture not found")
            } else {
                call.respondTemplate(
                    "lecture.peb",
                    mapOf(
                        "lecture" to lecture,
                        "week" to student.timetable.week
                    )
                )
            }
        }
    }
}