package timetable

import kotlinx.serialization.Serializable

@Serializable
data class Timetable(
    val week: Int,
    private val lectures: List<Lecture>
) {
    fun getLectures(): List<Lecture> = lectures

    fun getLectureByModuleCode(moduleCode: String): Lecture? =
        lectures.find { it.moduleCode.equals(moduleCode, ignoreCase = true) }

    fun getLecturesByModuleCode(moduleCode: String): List<Lecture> =
        lectures.filter { it.moduleCode.equals(moduleCode, ignoreCase = true) }
}