package com.therefore.logic.engine

import com.therefore.logic.data.Attempt
import com.therefore.logic.data.Export
import com.therefore.logic.data.GameStats
import com.therefore.logic.data.Library
import com.therefore.logic.data.ProgressRepository
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Streak freezes and the progress export. */
class StreakAndExportTest {
    private val today = LocalDate.of(2026, 12, 20)
    private fun days(vararg back: Int) = back.map { today.minusDays(it.toLong()) }.toSet()
    private fun run(from: Int, to: Int) = (to..from).map { today.minusDays(it.toLong()) }

    @Test fun freezes() {
        // Six days in a row: no freeze yet, and a missed day ends the streak.
        var s = ProgressRepository.streakWithFreezes((run(8, 3) + today.minusDays(1)).toSet(), today)
        assertEquals(1, s.streak)
        // Seven in a row earn a freeze, which covers one missed day.
        s = ProgressRepository.streakWithFreezes((run(9, 3) + today.minusDays(1)).toSet(), today)
        assertEquals(8, s.streak)
        assertEquals(setOf(today.minusDays(2).toString()), s.frozen)
        assertEquals(0, s.freezes)
        // Two missed days with only one freeze: the streak ends.
        s = ProgressRepository.streakWithFreezes((run(10, 4) + today.minusDays(1)).toSet(), today)
        assertEquals(1, s.streak)
        // Freezes cap at two.
        s = ProgressRepository.streakWithFreezes(run(30, 0).toSet(), today)
        assertEquals(31, s.streak)
        assertEquals(2, s.freezes)
        // Today not solved yet doesn't break anything.
        s = ProgressRepository.streakWithFreezes(run(5, 1).toSet(), today)
        assertEquals(5, s.streak)
        assertEquals(emptySet<String>(), s.frozen)
        assertEquals(0, ProgressRepository.streakWithFreezes(emptySet(), today).streak)
        assertTrue(days(1).isNotEmpty())
    }

    @Test fun exportHasTheEssentials() {
        val attempts = listOf(
            Attempt(courseId = "ifthen", level = 1, date = today.toString(), grade = "A", stars = 3, score = 95, lines = 2, modelLines = 2,
                mistakes = 1, hints = 0, seconds = 40, revealed = false, finishedAt = System.currentTimeMillis(), mode = "PRACTICE",
                rulesUsed = "MP,MP", mistakeRules = "MT"),
        )
        val progress = ProgressRepository.compute(attempts, today).copy(lessonsDone = setOf("ifthen-1"))
        val json = Export.build(attempts, progress, Library(lessons = setOf("ifthen-2")), GameStats(), today)
        val summary = json["summary"]!!.jsonObject
        assertEquals(1, summary["proofsSolved"]!!.jsonPrimitive.int)
        assertEquals(1, summary["lessonsFinished"]!!.jsonPrimitive.int)
        assertEquals(1, summary["trickiestRules"]!!.jsonObject["MT"]!!.jsonPrimitive.int)
        assertEquals(1, json["puzzles"]!!.jsonArray.size)
        assertEquals(7, json["classes"]!!.jsonArray.size)
        val firstCourse = json["classes"]!!.jsonArray[0].jsonObject["courses"]!!.jsonArray[0].jsonObject
        assertEquals("ifthen", firstCourse["id"]!!.jsonPrimitive.content)
        assertEquals(1, firstCourse["lessonsDone"]!!.jsonArray.size)
    }
}
