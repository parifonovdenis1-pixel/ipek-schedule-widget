package ru.ipek.schedulewidget

import org.jsoup.Jsoup
import java.net.URLEncoder

data class LessonItem(val number: String, val time: String, val subject: String, val details: String, val isCurrent: Boolean)
data class DaySchedule(val dateTitle: String, val lessons: List<LessonItem>)

object ScheduleParser {
    fun fetchSchedule(group: String = "В-24-1"): DaySchedule {
        val encodedGroup = URLEncoder.encode(group, "UTF-8")
        val url = "https://pilot-ipek.ru"
        val doc = Jsoup.connect(url).userAgent("Mozilla/5.0 (Linux; Android 14)").timeout(10000).get()
        val lines = doc.body().text().replace("·", "\n·").split(Regex("\\s{2,}|\\n")).map { it.trim() }.filter { it.isNotEmpty() }
        val dateRegex = Regex("(\\d{1,2}\\s+[а-яА-Я]+.*|сегодня|завтра)", RegexOption.IGNORE_CASE)
        val dateTitle = lines.firstOrNull { dateRegex.containsMatchIn(it) && it.length < 45 } ?: "Актуальное расписание"
        val lessons = mutableListOf<LessonItem>()
        val pairStartRegex = Regex("^([1-8])\\s+(\\d{1,2}:\\d{2}[–-]\\d{1,2}:\\d{2})(.*)$")
        var i = 0
        while (i < lines.size) {
            val match = pairStartRegex.find(lines[i])
            if (match != null) {
                val num = "${match.groupValues[1]} пара"
                val time = match.groupValues[2].substringBefore("–").substringBefore("-")
                val rest = match.groupValues[3].trim()
                val subject = if (rest.isNotEmpty()) rest else if (i + 1 < lines.size) { i++; lines[i] } else "Занятие"
                val detailsBuilder = StringBuilder()
                var isCurrent = false
                while (i + 1 < lines.size && !pairStartRegex.containsMatchIn(lines[i + 1])) {
                    val nextLine = lines[i + 1]
                    if (nextLine.contains("Обновлено", true) || nextLine.contains("завтра", true)) break
                    if (nextLine.contains("идёт сейчас", true)) isCurrent = true
                    else if (nextLine.length < 60) {
                        if (detailsBuilder.isNotEmpty()) detailsBuilder.append(" ")
                        detailsBuilder.append(nextLine)
                    }
                    i++
                }
                lessons.add(LessonItem(num, time, subject, detailsBuilder.toString().ifEmpty { "Аудитория уточняется" }, isCurrent))
            }
            i++
        }
        return DaySchedule(dateTitle, lessons.take(5))
    }
}
