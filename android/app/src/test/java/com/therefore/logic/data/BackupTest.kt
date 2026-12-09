package com.therefore.logic.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.therefore.logic.TheApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Moving to a new phone: a backup file brings back every proof, lesson, setting and game score. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BackupTest {
    private val c = ApplicationProvider.getApplicationContext<TheApp>().container

    private fun attempt(course: String, date: String, grade: String, at: Long) = Attempt(courseId = course, level = 2, date = date, grade = grade,
        stars = 3, score = 90, lines = 5, modelLines = 5, mistakes = 0, hints = 0, seconds = 60, revealed = false, finishedAt = at,
        mode = if (course == "daily") Mode.DAILY.name else Mode.PRACTICE.name, rulesUsed = "MP,MT", mistakeRules = "")

    @Test fun backupAndRestoreEverything() = runBlocking {
        c.db.attempts().insertAll(listOf(attempt("ifthen", "2026-12-01", "A", 1000), attempt("daily", "2026-12-02", "S", 2000)))
        c.db.lessons().markDone(LessonDone("ifthen-1", 500))
        c.db.savedGame().put(SavedGame(0, "{\"in\":\"progress\"}"))
        c.settings.setTheme(ThemeMode.DARK); c.settings.setAccent(AccentTheme.ROSE); c.settings.setReminder(true, 8 * 60)
        c.games.quiz(7); c.games.island(true)
        val before = c.progress.progress.first()
        val text = Backup.export(c)

        // A brand-new phone: nothing there
        c.db.attempts().clear(); c.db.lessons().clear(); c.db.savedGame().clear()
        c.settings.setTheme(ThemeMode.LIGHT); c.games.reset()
        assertEquals(0, c.progress.progress.first().totalSolved)

        Backup.restore(c, Backup.parse(text)!!)
        val after = c.progress.progress.first()
        assertEquals(before.totalSolved, after.totalSolved)
        assertEquals(before.courses, after.courses)
        assertEquals(before.days, after.days)
        assertEquals(setOf("ifthen-1"), after.lessonsDone)
        assertEquals("{\"in\":\"progress\"}", c.db.savedGame().get()?.json)
        val s = c.settings.current()
        assertEquals(ThemeMode.DARK, s.theme); assertEquals(AccentTheme.ROSE, s.accent); assertTrue(s.reminder); assertEquals(8 * 60, s.reminderAt)
        val g = c.games.stats.first()
        assertEquals(7, g.quizBest); assertEquals(1, g.islandSolved)
    }

    @Test fun otherFilesAreRefused() {
        assertNull(Backup.parse("not json"))
        assertNull(Backup.parse("{\"coins\": 5}"))  // e.g. a Surf & Swirl backup
    }
}
