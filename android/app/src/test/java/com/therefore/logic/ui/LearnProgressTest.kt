package com.therefore.logic.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.therefore.logic.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Learn tab: lesson rings, the Up next card and folding sections. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class LearnProgressTest {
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

    @Test fun ringsUpNextAndFolding() {
        tap("Learn"); waitFor("Propositional Logic")
        // Finish every lesson in the first course and one in the second.
        val first = com.therefore.logic.content.Curriculum.courses[0]
        val second = com.therefore.logic.content.Curriculum.courses[1]
        kotlinx.coroutines.runBlocking {
            for (l in first.lessons + second.lessons.take(1)) container.db.lessons().markDone(com.therefore.logic.data.LessonDone(l.id, System.currentTimeMillis()))
        }
        Thread.sleep(500)
        // Up next, on the Home tab.
        tap("Home")
        waitFor(second.lessons[1].title)
        shot("R0-home")
        tap("Learn")
        rule.waitUntil(5000) { rule.onAllNodes(hasContentDescription("Course 1, ${first.lessons.size} of ${first.lessons.size} lessons finished")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithContentDescription("Course 2, 1 of ${second.lessons.size} lessons finished").assertExists()
        shot("R1-learn-rings")
        // Fold the first section: its courses disappear.
        rule.onNode(hasContentDescription("Logic 101", substring = true)).performClick()
        rule.waitUntil(3000) { rule.onAllNodesWithText(first.title).fetchSemanticsNodes().isEmpty() }
        shot("R2-learn-folded")
        rule.onNode(hasContentDescription("Logic 101", substring = true)).performClick()
        waitFor(first.title)
        // Up next opens the lesson.
        tap("Home")
        tap(second.lessons[1].title)
        waitFor("Step 1 of")
    }
}
