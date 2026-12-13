package com.therefore.logic.engine

import com.therefore.logic.content.Curriculum
import com.therefore.logic.content.LessonStep
import com.therefore.logic.content.ThreeGoal
import com.therefore.logic.content.f
import com.therefore.logic.ext.Cat
import com.therefore.logic.ext.CatKind
import com.therefore.logic.ext.MoreDrills
import com.therefore.logic.ext.Three
import com.therefore.logic.ext.ThreeLogic
import com.therefore.logic.ext.Venn
import com.therefore.logic.ext.VennDiagram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Proof strategy, syllogisms, logic gates, many-valued logic, knowledge puzzles and paradoxes. */
class SixCoursesTest {
    private val steps get() = Curriculum.allCourses.flatMap { it.lessons }.flatMap { it.steps }

    /** The diagram a careful student would draw: the required shading, and an X in the first open region of each "Some". */
    private fun draw(cats: List<Cat>, n: Int): VennDiagram {
        val shaded = cats.filter { it.universal }.flatMap { it.target(n) }.toSet()
        val xs = cats.filter { !it.universal }.map { c -> c.target(n).first { it !in shaded } }.toSet()
        return VennDiagram(shaded, xs)
    }

    @Test fun fifteenValidSyllogisms() {
        // The modern count: 15 of the 256 standard forms are valid without existential import.
        var valid = 0
        for (mk in CatKind.entries) for (mo in 0..1) for (nk in CatKind.entries) for (no in 0..1) for (ck in CatKind.entries) {
            val major = if (mo == 0) Cat(mk, 2, 1) else Cat(mk, 1, 2)
            val minor = if (no == 0) Cat(nk, 0, 2) else Cat(nk, 2, 0)
            if (Venn.valid(listOf(major, minor), Cat(ck, 0, 1), 3)) valid++
        }
        assertEquals(15, valid)
        val terms = listOf("S", "P", "M")
        assertTrue(Venn.valid(listOf(Venn.parse("All M are P", terms), Venn.parse("All S are M", terms)), Venn.parse("All S are P", terms), 3))
        assertFalse(Venn.valid(listOf(Venn.parse("All P are M", terms), Venn.parse("All S are M", terms)), Venn.parse("All S are P", terms), 3))
    }

    @Test fun vennStepsCanBeDrawnAndJudged() {
        val vs = steps.filterIsInstance<LessonStep.VennStep>()
        assertTrue(vs.size >= 6)
        val expected = mapOf("Barbara" to true, "The undistributed middle" to false, "No and Some" to true, "Darapti" to false)
        for (v in vs) {
            val cats = v.statements.map { Venn.parse(it, v.terms) }
            val d = draw(cats, v.terms.size)
            assertTrue(v.title, Venn.matches(d, cats, v.terms.size))
            assertNull(v.title, Venn.problem(d, cats, v.terms, v.terms.size))
            assertFalse("${v.title} starts drawn", Venn.matches(VennDiagram(), cats, v.terms.size))
            assertNotNull(Venn.problem(VennDiagram(), cats, v.terms, v.terms.size))
            v.conclusion?.let { c -> expected[v.title]?.let { assertEquals(v.title, it, Venn.valid(cats, Venn.parse(c, v.terms), v.terms.size)) } }
        }
        // An X in a shaded region, or stray shading, is caught.
        val terms = listOf("S", "P")
        val all = listOf(Venn.parse("All S are P", terms))
        assertFalse(Venn.matches(VennDiagram(setOf(1, 3)), all, 2))
        assertTrue(Venn.problem(VennDiagram(setOf(1, 3)), all, terms, 2)!!.contains("isn't required"))
    }

    @Test fun threeValuedLogics() {
        val u = mapOf('P' to 1)
        assertEquals(1, Three.eval(f("P v ~P"), u, ThreeLogic.KLEENE))
        assertEquals(1, Three.eval(f("P -> P"), u, ThreeLogic.KLEENE))
        assertEquals(2, Three.eval(f("P -> P"), u, ThreeLogic.LUKASIEWICZ))
        assertEquals(0, Three.eval(f("P & Q"), mapOf('P' to 1, 'Q' to 0), ThreeLogic.KLEENE))
        assertTrue(Three.designated(1, ThreeLogic.LP))
        assertFalse(Three.designated(1, ThreeLogic.KLEENE))
        assertEquals(9, Three.rows(listOf('P', 'Q')).count())
        for (t in steps.filterIsInstance<LessonStep.ThreeStep>()) {
            val letters = t.formulas.flatMap { f(it).atoms() }.distinct()
            fun hit(v: Map<Char, Int>) = when (t.goal) {
                ThreeGoal.VALUE -> Three.eval(f(t.formulas[0]), v, t.logic) == t.target
                ThreeGoal.COUNTEREXAMPLE -> t.formulas.dropLast(1).all { Three.designated(Three.eval(f(it), v, t.logic), t.logic) } &&
                    !Three.designated(Three.eval(f(t.formulas.last()), v, t.logic), t.logic)
                ThreeGoal.ALL_ROWS -> true
            }
            assertTrue(t.title, Three.rows(letters).any(::hit))
            if (t.goal != ThreeGoal.ALL_ROWS) assertFalse("${t.title} starts solved", hit(letters.associateWith { 2 }))
        }
    }

    @Test fun practiceSetsForTheNewCourses() {
        for (seed in 1L..40L) {
            val rng = Random(seed)
            for (s in MoreDrills.syllogisms(rng).filterIsInstance<LessonStep.VennStep>()) {
                val cats = s.statements.map { Venn.parse(it, s.terms) }
                assertTrue(Venn.matches(draw(cats, 3), cats, 3))
                assertEquals(s.success.startsWith("Valid"), Venn.valid(cats, Venn.parse(s.conclusion!!, s.terms), 3))
            }
            for (q in MoreDrills.gateSet(rng).filterIsInstance<LessonStep.Quiz>()) {
                // Recompute the answer from the question text.
                val inputs = Regex("([PQR]) = ([01])").findAll(q.question.substringBefore(". What")).associate { it.groupValues[1][0] to (it.groupValues[2] == "1") }
                val formula = f(q.question.substringAfter("What does ").removeSuffix(" output?"))
                assertEquals(q.question, if (formula.eval(inputs)) 0 else 1, q.answer)
            }
            for (t in MoreDrills.threeSet(rng).filterIsInstance<LessonStep.ThreeStep>()) {
                val fm = f(t.formulas[0])
                assertTrue(Three.rows(fm.atoms().toList()).any { Three.eval(fm, it, t.logic) == t.target })
                assertFalse(Three.eval(fm, fm.atoms().associateWith { 2 }, t.logic) == t.target)
            }
            for (id in listOf("knowledge", "paradoxes")) assertTrue(Curriculum.lesson(Curriculum.practiceSetId(id, seed)).second.steps.isNotEmpty())
        }
    }

    @Test fun strategyPracticeUsesTheTrickyRules() {
        val c = Curriculum.byId("strategy")
        assertTrue(c.practisesProofs)
        for (level in 1..5) for (seed in 1..12) {
            val puzzle = Generator.generate(c.spec, level, seed * 41L + level)
            val used = puzzle.solution.map { it.rule }.toSet()
            assertTrue("strategy L$level uses Com, Impl or Dist: $used", used.any { it in c.spec.focus })
            val lines = ArrayList<ProofLine>()
            for (n in Proofs.numbered(puzzle)) {
                if (n.rule != null) assertTrue(Proofs.checkLine(lines, n.rule!!, n.cites, n.formula, puzzle.conclusion).ok)
                lines += n.line
            }
            assertEquals(puzzle.conclusion, lines.last().formula)
        }
        // Learn-tab sections stay together, so each heading appears once.
        val sections = Curriculum.extraCourses.map { it.section }
        assertEquals(sections.distinct(), sections.zipWithNext().filter { (a, b) -> a != b }.map { it.second }.let { listOf(sections.first()) + it })
    }
}
