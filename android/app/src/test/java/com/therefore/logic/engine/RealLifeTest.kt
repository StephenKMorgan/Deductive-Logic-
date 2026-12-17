package com.therefore.logic.engine

import com.therefore.logic.content.Curriculum
import com.therefore.logic.content.FALLACIES
import com.therefore.logic.content.FALLACY_CASES
import com.therefore.logic.content.LessonStep
import com.therefore.logic.content.REAL_LIFE_MIX_ID
import com.therefore.logic.content.baseRateQuiz
import com.therefore.logic.content.fallacyQuiz
import com.therefore.logic.content.translationQuiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Logic 110: fallacy questions, translations, base rates, and the practice sets. */
class RealLifeTest {
    private fun same(a: Formula, b: Formula): Boolean {
        val letters = (a.atoms() + b.atoms()).toList()
        return (0 until (1 shl letters.size)).all { m ->
            val v = letters.withIndex().associate { (i, l) -> l to ((m shr i) and 1 == 1) }
            a.eval(v) == b.eval(v)
        }
    }

    @Test fun fallacies() {
        val names = FALLACIES.map { it.name }.toSet()
        assertEquals(FALLACIES.size, names.size)
        for (c in FALLACY_CASES) assertTrue(c.fallacy, c.fallacy in names)
        // Every fallacy has at least one example.
        for (f in FALLACIES) assertTrue(f.name, FALLACY_CASES.any { it.fallacy == f.name })
        val rng = Random(3)
        for (c in FALLACY_CASES) {
            val q = fallacyQuiz(c, rng)
            assertEquals(3, q.options.toSet().size)
            assertEquals(c.fallacy, q.options[q.answer])
        }
    }

    @Test fun translationsMeanWhatTheySay() {
        val rng = Random(7)
        repeat(300) {
            val q = translationQuiz(rng)
            val formulas = q.options.map { Parser.parseOrNull(it) ?: error("Bad formula ${it} in ${q.question}") }
            val right = formulas[q.answer]
            // The wrong options really are different statements.
            formulas.forEachIndexed { i, f -> if (i != q.answer) assertFalse("${q.question}: ${q.options[i]} ≡ ${q.options[q.answer]}", same(f, right)) }
            assertFalse(q.question, q.question.contains("to can") || q.question.contains("  "))
        }
        // Spot checks on meaning.
        val p = Parser.parseOrNull("¬P → Q")!!
        assertTrue("unless is or", same(p, Parser.parseOrNull("P ∨ Q")!!))
    }

    @Test fun baseRates() {
        val rng = Random(11)
        repeat(200) {
            val q = baseRateQuiz(rng)
            assertEquals(3, q.options.toSet().size)
            val answer = q.options[q.answer].filter { it.isDigit() }.toInt()
            assertTrue(answer in 0..100)
            // The explanation's numbers agree with the answer.
            assertTrue(q.explain.contains("about $answer%"))
        }
    }

    @Test fun logic110AndItsPractice() {
        val k = Curriculum.classes.first { it.code == "Logic 110" }
        assertEquals(listOf("everyday", "fallacies", "words", "evidence", "arguing"), k.courses.map { it.id })
        assertTrue(k.courses.sumOf { it.lessons.size } >= 15)
        for (c in k.courses + Curriculum.byId(REAL_LIFE_MIX_ID)) for (seed in 1L..20L) {
            val (_, set) = Curriculum.lesson(Curriculum.practiceSetId(c.id, seed))
            assertTrue(c.id, set.steps.size >= 6)
            set.steps.filterIsInstance<LessonStep.Quiz>().forEach { assertTrue(it.answer in it.options.indices); assertEquals(it.options.size, it.options.toSet().size) }
        }
        assertEquals(10, Curriculum.lesson(Curriculum.practiceSetId(REAL_LIFE_MIX_ID, 1)).second.steps.size)
    }
}
