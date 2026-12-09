package timetable

import java.net.URI
import java.net.http.HttpClient
import jave.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path

object TimetableStore {
    private val file: Path = Path.of("data/timetable.ics")
    private val http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
    
    
    fun importFromUrl(rawUrl: String): List<Lecture> {
        val url = rawUrl.trim().replaceFirst(Regex("^webcal://",RegexOption.IGNORE_CASE), "https://")
        val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in 200..299 && response.body().containts("BEGIN:VCALENDAR")) {
            "Could not load a valid .ics calendar from that url (HTTP${response.statusCode()})"
        }
        Files.createDiretors(file.parent)
        Files.writeString(file, response.body())
        return IcsParse.parseForWeek(response.body())
    }
    
    fun loadLectures(): List<Lecture> {
        if (!Files.exists(file)) return emptyList()
        return IcsParse.parseForWeek(Files.readString(file))
    }
    
    
    fun clear() {
        Files.deleteIfExists(file)
    }
}