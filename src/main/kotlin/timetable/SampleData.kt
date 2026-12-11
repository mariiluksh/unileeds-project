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
            end = LocalTime(11, 0),
            room = "Bragg Teaching Lab (2.05)",
            lecturer = "Dr. Sarah Mitchell",
            sessionType = "Lab",
            description = "Agile team development, Ktor web services, and automated testing."
        ),
        Lecture(
            moduleCode = "COMP2860",
            title = "Operating Systems",
            day = DayOfWeek.MONDAY,
            start = LocalTime(13, 0),
            end = LocalTime(14, 0),
            room = "Roger Stevens LT 20 (10.20)",
            lecturer = "Dr. Priya Nair",
            sessionType = "Lecture",
            description = "Processes, threads, CPU scheduling, memory management, and file systems."
        ),
        Lecture(
            moduleCode = "COMP2870",
            title = "Theoretical Foundations",
            day = DayOfWeek.TUESDAY,
            start = LocalTime(12, 0),
            end = LocalTime(13, 0),
            room = "Chemistry LT A (2.15)",
            lecturer = "Prof. David Chen",
            sessionType = "Lecture",
            description = "Automata theory, formal languages, computability, and complexity."
        ),
        Lecture(
            moduleCode = "COMP2850",
            title = "Software Engineering",
            day = DayOfWeek.TUESDAY,
            start = LocalTime(15, 0),
            end = LocalTime(16, 0),
            room = "Bragg Teaching Lab (2.05)",
            lecturer = "Dr. Sarah Mitchell",
            sessionType = "Lecture",
            description = "Agile team development, Ktor web services, and automated testing."
        ),
        Lecture(
            moduleCode = "COMP2860",
            title = "Operating Systems",
            day = DayOfWeek.WEDNESDAY,
            start = LocalTime(10, 0),
            end = LocalTime(11, 0),
            room = "Mechanical Engineering LT A (1.33)",
            lecturer = "Dr. Priya Nair",
            sessionType = "Lecture",
            description = "Processes, threads, CPU scheduling, memory management, and file systems."
        ),
        Lecture(
            moduleCode = "COMP2870",
            title = "Theoretical Foundations",
            day = DayOfWeek.WEDNESDAY,
            start = LocalTime(14, 0),
            end = LocalTime(15, 0),
            room = "Roger Stevens LT 14 (8.14)",
            lecturer = "Prof. David Chen",
            sessionType = "Tutorial",
            description = "Automata theory, formal languages, computability, and complexity."
        ),
        Lecture(
            moduleCode = "COMP Skills",
            title = "Interview Skills",
            day = DayOfWeek.THURSDAY,
            start = LocalTime(14, 0),
            end = LocalTime(15, 0),
            room = "William Bragg SR (GR.18)",
            lecturer = "Alex Turner",
            sessionType = "Workshop",
            description = "Technical interview preparation, CV feedback, and whiteboard problem solving."
        ),
        Lecture(
            moduleCode = "COMP2850",
            title = "Software Engineering",
            day = DayOfWeek.THURSDAY,
            start = LocalTime(16, 0),
            end = LocalTime(17, 0),
            room = "Bragg Teaching Lab (2.05)",
            lecturer = "Dr. Sarah Mitchell",
            sessionType = "Lab",
            description = "Agile team development, Ktor web services, and automated testing."
        ),
        Lecture(
            moduleCode = "COMP Skills",
            title = "Interview Skills",
            day = DayOfWeek.FRIDAY,
            start = LocalTime(11, 0),
            end = LocalTime(12, 0),
            room = "William Bragg SR (GR.18)",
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