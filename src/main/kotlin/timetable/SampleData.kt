package timetable

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

fun sampleStudent(): Student {
    val lectures = listOf(
        Lecture(
            moduleCode = "COMP2850",
            title = "Software Engineering",
            day = DayOfWeek.MONDAY,
            start = LocalTime(9, 0),
            room = "Bragg Teaching Lab (2.05)",
            end = LocalTime(10, 0),
            lecturer = "Dr. Sarah Mitchell",
            sessionType = "Lab",
            description = "Agile team development, Ktor web services, and automated testing."
        ),
        Lecture(
            moduleCode = "COMP28670",
            title = "Theoretical Foundations",
            day = DayOfWeek.TUESDAY,
            start = LocalTime(12, 0),
            room = "Chemistry LT A (2.15)",
            end = LocalTime(13, 0),
            lecturer = "Prof. David Chen",
            sessionType = "Lecture",
            description = "Automata theory, formal languages, computability, and complexity."
        ),
        Lecture(
            moduleCode = "COMP2860",
            title = "Operating Systems",
            day = DayOfWeek.WEDNESDAY,
            start = LocalTime(10, 0),
            room = "Mechanical Engineering LT A (1.33)",
            end = LocalTime(11, 0),
            lecturer = "Dr. Priya Nair",
            sessionType = "Lecture",
            description = "Processes, threads, CPU scheduling, memory management, and file systems."
        ),
        Lecture(
            moduleCode = "COMP Skills",
            title = "Interview Skills",
            day = DayOfWeek.THURSDAY,
            start = LocalTime(14, 0),
            room = "William Bragg SR (GR.18)",
            end = LocalTime(15, 0),
            lecturer = "Alex Turner",
            sessionType = "Workshop",
            description = "Technical interview preparation, CV feedback, and whiteboard problem solving."
        )
    )

    val timetable = Timetable(1, lectures)

    return Student(
        201711789,
        "Polina Guhman",
        "MEng Computer Science (Artificial Intelligence)",
        timetable
    )
}