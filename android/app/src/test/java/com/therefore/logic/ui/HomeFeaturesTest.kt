package com.therefore.logic.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.geometry.Offset
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.therefore.logic.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Home tab: bookmarks, saved proofs, Review My Mistakes, and the long-press rule card. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class HomeFeaturesTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val shots = File(System.getProperty("user.dir"), "build/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(Canvas(bmp)) }
        File(shots, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitFor(text: String, timeout: Long = 5000) = try {
        rule.waitUntil(timeout) { rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: Throwable) {
        shot("fail-lesson-" + text.filter { it.isLetterOrDigit() }.take(30))
        throw e
    }

    private fun tap(text: String) = rule.onAllNodesWithText(text).onFirst().performClick()
    private fun tapDesc(desc: String) = rule.onNodeWithContentDescription(desc).performClick()
    private fun cite(n: Int) = rule.onNode(hasContentDescription("Line $n,", substring = true)).performClick()
    private fun pickRule(title: String) {
        tapDesc("Rule picker")
        waitFor(title)
        rule.onNode(hasText(title) and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
    }

    private val games get() = androidx.lifecycle.ViewModelProvider(rule.activity)[GamesViewModel::class.java]

    private fun press(text: String) = rule.onNode(hasText(text) and hasClickAction()).performScrollTo().performClick()
    private fun force(i: Int, lit: String) = rule.onNode(hasContentDescription("Force clause $i: $lit")).performScrollTo().performClick()
    private fun guess(letter: Char, value: Boolean) {
        rule.onNode(hasContentDescription("Letter $letter, unset")).performScrollTo().performClick()
        val item = "Guess $letter is ${if (value) "true" else "false"}"
        waitFor(item)
        rule.onNode(hasText(item) and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
    }

    private val container get() = (rule.activity.application as com.therefore.logic.TheApp).container
    private val game get() = androidx.lifecycle.ViewModelProvider(rule.activity)[GameViewModel::class.java]

    @Test fun bookmarksSavedProofsReviewAndRuleCards() {
        waitFor("Today's proofs")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Tap ☆ on a lesson", substring = true))
        shot("H0-home-bottom")
        rule.onNode(hasScrollAction()).performScrollToIndex(0)
        shot("H0-home-top")
        // Bookmark a lesson from the lesson player.
        tap("Learn"); waitFor("Propositional Logic")
        tap("If–Then Basics")
        waitFor("Lessons")
        rule.onNode(hasScrollAction()).performScrollToNode(hasContentDescription("Start lesson: Modus Ponens"))
        tapDesc("Start lesson: Modus Ponens")
        waitFor("A conditional is a promise")
        tapDesc("Bookmark this lesson")
        rule.waitUntil(3000) { rule.onAllNodes(hasContentDescription("Remove bookmark")).fetchSemanticsNodes().isNotEmpty() }
        tapDesc("Close lesson")
        waitFor("Lessons")

        // Play a practice puzzle; long-press a rule in the menu to read its card.
        tap("Practice · Level 1")
        waitFor("Hint")
        shot("H0-practice")
        rule.onNode(hasContentDescription("MP, Modus Ponens", substring = true)).performSemanticsAction(SemanticsActions.OnLongClick)
        waitFor("If P then Q; P is true; so Q.")
        shot("H1-rule-card")
        tap("Use MP")
        waitFor("Modus Ponens · cite two lines")

        // Reveal the solution, then save the proof.
        tap("Solution")
        tap("Show solution")
        waitFor("Solution shown", 8000)
        rule.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText("☆  Save this proof"))
        tap("☆  Save this proof")
        waitFor("Saved: it's on your Home tab")
        val puzzle = game.state.value!!.puzzle

        // A record of mistakes with Com and Impl, so Review My Mistakes appears.
        kotlinx.coroutines.runBlocking {
            container.db.attempts().insert(com.therefore.logic.data.Attempt(
                courseId = "rearrange", level = 1, date = java.time.LocalDate.now().toString(), grade = "B", stars = 2, score = 80, lines = 4, modelLines = 4,
                mistakes = 3, hints = 0, seconds = 60, revealed = false, finishedAt = System.currentTimeMillis(), mode = "PRACTICE",
                rulesUsed = "Com", mistakeRules = "Com,Impl,Com",
            ))
        }
        rule.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText("Back to the course"))
        tap("Back to the course")
        waitFor("Lessons")
        tapDesc("Back to courses")
        tap("Home")
        waitFor("Com · Impl")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Modus Ponens"))
        shot("H2-home-saved")

        // Replay the saved proof.
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Play →"))
        tap("Play →")
        rule.waitUntil(5000) { game.state.value?.let { !it.done && it.puzzle.conclusion == puzzle.conclusion } == true }
        waitFor("Hint")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }

        // Review My Mistakes starts a puzzle that needs Com or Impl.
        rule.onNode(hasScrollAction()).performScrollToNode(hasContentDescription("Review: Com · Impl"))
        tapDesc("Review: Com · Impl")
        rule.waitUntil(8000) { game.state.value?.courseId?.startsWith("review-") == true }
        val used = game.state.value!!.puzzle.solution.map { it.rule }
        assertTrue(used.toString(), used.any { it == com.therefore.logic.engine.Rule.Com || it == com.therefore.logic.engine.Rule.Impl })
        waitFor("Review My Mistakes")
        shot("H3-review")
    }
}
