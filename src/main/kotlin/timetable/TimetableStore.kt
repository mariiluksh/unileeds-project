package timetable

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path

object TimetableStore {
    var storagePath: Path = Path.of("data/timetable.ics")

    private val http: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    fun hasImportedCalendar(): Boolean = Files.exists(storagePath)

    fun importFromUrl(rawUrl: String): ImportedTimetable {
        val url = rawUrl.trim().replaceFirst(Regex("^webcal://", RegexOption.IGNORE_CASE), "https://")
        require(url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)) {
            "Please enter a valid http://, https://, or webcal:// calendar URL."
        }

        val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in 200..299 && response.body().contains("BEGIN:VCALENDAR")) {
            "Could not load a valid .ics calendar from that URL (HTTP ${response.statusCode()})."
        }

        storagePath.parent?.let { Files.createDirectories(it) }
        Files.writeString(storagePath, response.body())
        return IcsParser.parseForWeek(response.body())
    }

    fun loadStudent(): Student {
        if (!Files.exists(storagePath)) return sampleStudent()
        val imported = IcsParser.parseForWeek(Files.readString(storagePath))
        return Student(
            studentId = 0,
            name = imported.studentName,
            course = "University of Leeds",
            timetable = Timetable(1, imported.lectures)
        )
    }

    fun clear() {
        Files.deleteIfExists(storagePath)
    }
}
