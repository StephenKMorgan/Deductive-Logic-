package com.therefore.logic.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.therefore.logic.content.Curriculum
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.time.LocalDate

/** Everything about your progress in one JSON file, to share (for example with Claude, to tailor new lessons). */
object Export {
    fun build(attempts: List<Attempt>, progress: Progress, library: Library, games: GameStats, today: LocalDate): JsonObject {
        val stats = Stats.compute(attempts, progress, today)
        return buildJsonObject {
            put("app", "Therefore")
            put("exportedOn", today.toString())
            putJsonObject("summary") {
                put("proofsSolved", stats.totalSolved)
                put("perfectShare", stats.perfectShare)
                put("typicalSeconds", stats.medianSeconds)
                put("streak", progress.streak)
                put("bestStreak", progress.bestStreak)
                put("freezes", progress.freezes)
                put("lessonsFinished", progress.lessonsDone.size)
                put("lessonsTotal", Curriculum.classes.sumOf { k -> k.courses.sumOf { it.lessons.size } })
                putJsonObject("trickiestRules") { stats.trickyRules.forEach { (r, n) -> put(r, n) } }
                putJsonObject("mostUsedRules") { stats.favouriteRules.forEach { (r, n) -> put(r, n) } }
                putJsonObject("grades") { stats.grades.forEach { (g, n) -> put(g, n) } }
            }
            putJsonArray("classes") {
                for (k in Curriculum.classes) add(buildJsonObject {
                    put("code", k.code); put("title", k.title)
                    putJsonArray("courses") {
                        for (c in k.courses) add(buildJsonObject {
                            put("id", c.id); put("title", c.title)
                            put("level", progress.course(c.id).level)
                            put("practiceSolved", progress.course(c.id).solved)
                            progress.course(c.id).best?.let { put("bestGrade", it) }
                            put("lessonsDone", buildJsonArray { c.lessons.filter { it.id in progress.lessonsDone }.forEach { add(it.title) } })
                            put("lessonsLeft", buildJsonArray { c.lessons.filter { it.id !in progress.lessonsDone }.forEach { add(it.title) } })
                        })
                    }
                })
            }
            putJsonArray("puzzles") {
                for (a in attempts) add(buildJsonObject {
                    put("course", a.courseId); put("mode", a.mode); put("level", a.level); put("date", a.date)
                    put("grade", a.grade); put("lines", a.lines); put("modelLines", a.modelLines)
                    put("mistakes", a.mistakes); put("hints", a.hints); put("seconds", a.seconds); put("revealed", a.revealed)
                    put("rulesUsed", a.rulesUsed); put("mistakeRules", a.mistakeRules)
                })
            }
            putJsonObject("games") {
                put("islandSolved", games.islandSolved); put("islandBestStreak", games.islandBestStreak)
                put("quizBest", games.quizBest); put("boardSolved", games.boardSolved); put("solverSolved", games.solverSolved)
            }
            put("bookmarkedLessons", buildJsonArray { library.lessons.forEach { add(it) } })
            put("savedProofs", library.proofs.size)
        }
    }

    /** Writes the export to a file and opens the share sheet for it. */
    fun share(context: Context, json: JsonObject, summary: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "therefore-progress-${LocalDate.now()}.json")
        file.writeText(json.toString())
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val send = Intent(Intent.ACTION_SEND).setType("application/json")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, "My Therefore progress")
            .putExtra(Intent.EXTRA_TEXT, summary)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "Share your progress").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
