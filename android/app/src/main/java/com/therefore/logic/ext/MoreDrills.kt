package com.therefore.logic.ext

import com.therefore.logic.content.LessonStep
import com.therefore.logic.content.ThreeGoal
import com.therefore.logic.engine.Formula
import kotlin.random.Random

/** Practice sets for syllogisms, logic gates and three-valued logic. */
object MoreDrills {
    /** Themed terms for syllogisms: subject, predicate, middle. Single words, so statements read naturally. */
    private val THEMES = listOf(
        listOf("cats", "pets", "mammals"), listOf("poets", "dreamers", "writers"), listOf("squares", "polygons", "rectangles"),
        listOf("robots", "toys", "machines"), listOf("whales", "swimmers", "mammals"), listOf("judges", "lawyers", "graduates"),
        listOf("violins", "instruments", "fiddles"), listOf("planets", "spheres", "worlds"),
    )

    fun syllogism(rng: Random, wantValid: Boolean): LessonStep.VennStep {
        val terms = THEMES[rng.nextInt(THEMES.size)]
        val (major, minor, conclusion) = Venn.randomSyllogism(rng, wantValid)
        return LessonStep.VennStep(
            "Syllogism", "Diagram the premises, then decide: valid or invalid?", terms,
            listOf(major.show(terms), minor.show(terms)), conclusion.show(terms),
            success = if (wantValid) "Valid: drawing the premises already drew the conclusion." else "Invalid: the premises leave room for the conclusion to be false.",
        )
    }

    fun syllogisms(rng: Random): List<LessonStep> = listOf(true, false, true, false).shuffled(rng).map { syllogism(rng, it) }

    /** Every gate (non-letter part) of a circuit, innermost first. */
    private fun gates(f: Formula, out: MutableList<Formula> = ArrayList()): List<Formula> {
        when (f) {
            is Formula.Not -> gates(f.a, out)
            is Formula.Bin -> { gates(f.a, out); gates(f.b, out) }
            else -> return out
        }
        if (f !in out) out += f
        return out
    }

    fun gateQuiz(rng: Random): LessonStep.Quiz {
        val letters = if (rng.nextBoolean()) "PQ" else "PQR"
        var f = Drills.small(rng, letters, 2)
        repeat(50) { if (f.atoms().size < 2 || f.size > 9) f = Drills.small(rng, letters, 2) }
        val v = f.atoms().associateWith { rng.nextBoolean() }
        fun bit(b: Boolean) = if (b) "1" else "0"
        val out = f.eval(v)
        val steps = gates(f).joinToString("; ") { g -> "${g.show()} = ${bit(g.eval(v))}" }
        return LessonStep.Quiz(
            "Circuit", "Inputs: " + v.entries.joinToString(", ") { "${it.key} = ${bit(it.value)}" } + ". What does ${f.show()} output?",
            listOf("1", "0"), if (out) 0 else 1, "Gate by gate: $steps.",
        )
    }

    fun gateSet(rng: Random): List<LessonStep> = List(5) { gateQuiz(rng) }

    /** A three-valued challenge: reach a value that the starting row (everything true) doesn't give. */
    fun threeStep(rng: Random): LessonStep.ThreeStep {
        repeat(300) {
            val logic = ThreeLogic.entries[rng.nextInt(3)]
            val f = Drills.small(rng, "PQ", 1 + rng.nextInt(2))
            val letters = f.atoms().toList()
            val start = letters.associateWith { 2 }
            val target = rng.nextInt(3)
            if (Three.eval(f, start, logic) == target) return@repeat
            if (Three.rows(letters).none { Three.eval(f, it, logic) == target }) return@repeat
            val word = when (target) { 2 -> "true"; 0 -> "false"; else -> logic.middle }
            return LessonStep.ThreeStep(
                "Three values", "In ${logic.label} logic, make ${f.show()} $word.", listOf(f.show()), logic, ThreeGoal.VALUE, target,
                success = "Done.",
            )
        }
        return LessonStep.ThreeStep("Three values", "Make P ∨ ¬P ${ThreeLogic.KLEENE.middle}.", listOf("P ∨ ¬P"), ThreeLogic.KLEENE, ThreeGoal.VALUE, 1, "Done.")
    }

    fun threeSet(rng: Random): List<LessonStep> = List(5) { threeStep(rng) }
}
