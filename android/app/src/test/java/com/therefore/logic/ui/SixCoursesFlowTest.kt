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

/** Venn diagrams, three-valued tables and the strategy course, played with real taps. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class SixCoursesFlowTest {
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

    private fun openLesson(course: String, lesson: String) {
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(course))
        tap(course)
        waitFor("Lessons")
        rule.onNode(hasScrollAction()).performScrollToNode(hasContentDescription("Start lesson: $lesson"))
        tapDesc("Start lesson: $lesson")
    }

    private fun leave() {
        tapDesc("Close lesson")
        waitFor("Lessons")
        tapDesc("Back to courses")
        rule.waitForIdle()
    }

    private fun on(desc: String) = rule.onNode(hasContentDescription(desc)).performScrollTo().performClick()

    /** Taps the middle of a Venn region (bit mask of circles), found by sampling the diagram's own layout. */
    private fun tapRegion(circles: Int, mask: Int) {
        val node = rule.onNode(hasContentDescription("Venn diagram", substring = true))
        node.performScrollTo()
        val size = node.fetchSemanticsNode().size
        val (c, r) = com.therefore.logic.ui.components.vennLayout(circles, size.width.toFloat(), size.height.toFloat())
        val pts = (0 until 80).flatMap { x -> (0 until 80).map { y -> Offset(size.width * x / 80f, size.height * y / 80f) } }
            .filter { com.therefore.logic.ui.components.vennRegionAt(it, c, r) == mask }
        val mid = Offset(pts.map { it.x }.average().toFloat(), pts.map { it.y }.average().toFloat())
        val target = pts.minBy { (it - mid).getDistance() }
        node.performTouchInput { click(target) }
        rule.waitForIdle()
    }

    @Test fun vennThreeValuesAndStrategy() {
        tap("Learn"); waitFor("Propositional Logic")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Proof Strategy"))
        shot("V0-learn-skills")

        openLesson("Syllogisms", "Four kinds of statement")
        waitFor("Aristotle's logic")
        tap("Continue")
        waitFor("shade the part of cats outside mammals")
        tapRegion(2, 1)
        waitFor("Nothing is a cat without being a mammal")
        shot("V1-venn-all")
        tap("Continue")
        waitFor("Some birds are not flyers")
        press("X")
        tapRegion(2, 1)
        waitFor("penguins")
        shot("V2-venn-x")
        leave()

        openLesson("Syllogisms", "Testing syllogisms")
        waitFor("Three circles")
        tap("Continue")
        waitFor("The most famous valid form")
        for (m in listOf(4, 5, 1, 3)) tapRegion(3, m)
        waitFor("Does the diagram already show the conclusion?")
        shot("V3-barbara-drawn")
        press("Valid")
        waitFor("Medieval students named this form Barbara")
        shot("V4-barbara-valid")
        leave()

        openLesson("Many-Valued Logic", "True, false, unknown")
        waitFor("A third value")
        tap("Continue")
        on("P is true. Tap to change.")
        waitFor("With P unknown, ¬P is unknown too")
        shot("V5-three-valued")
        leave()

        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Proof Strategy"))
        tap("Proof Strategy")
        waitFor("Lessons")
        shot("V6-strategy-course")
    }
}
