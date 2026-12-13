package com.therefore.logic.ext

import kotlin.random.Random

/**
 * Aristotle's four kinds of categorical statement, diagrammed with Venn circles.
 * Terms are numbered circles (0, 1, 2); a region is the set of circles it lies inside, as a bit mask.
 */
enum class CatKind(val word: String) { A("All"), E("No"), I("Some"), O("Some") }

data class Cat(val kind: CatKind, val subj: Int, val pred: Int) {
    val universal get() = kind == CatKind.A || kind == CatKind.E

    fun show(terms: List<String>) = when (kind) {
        CatKind.A -> "All ${terms[subj]} are ${terms[pred]}"
        CatKind.E -> "No ${terms[subj]} are ${terms[pred]}"
        CatKind.I -> "Some ${terms[subj]} are ${terms[pred]}"
        CatKind.O -> "Some ${terms[subj]} are not ${terms[pred]}"
    }

    /** The regions this statement is about: shaded (empty) for A and E, holding an X for I and O. */
    fun target(circles: Int): Set<Int> = Venn.regions(circles).filter { r ->
        val s = r and (1 shl subj) != 0
        val p = r and (1 shl pred) != 0
        when (kind) {
            CatKind.A, CatKind.O -> s && !p
            CatKind.E, CatKind.I -> s && p
        }
    }.toSet()

    /** True in a model where each region is empty or not. */
    fun holds(nonEmpty: Set<Int>, circles: Int) = target(circles).let { t -> if (universal) t.none { it in nonEmpty } else t.any { it in nonEmpty } }
}

/** What the learner has drawn: shaded regions (known empty) and X's (known occupied). */
data class VennDiagram(val shaded: Set<Int> = emptySet(), val xs: Set<Int> = emptySet())

object Venn {
    /** Every region inside at least one circle. */
    fun regions(circles: Int) = (1 until (1 shl circles)).toList()

    /** Reads "All S are P", "No …", "Some … are …", "Some … are not …" over the given term names. */
    fun parse(s: String, terms: List<String>): Cat {
        val w = s.trim().removeSuffix(".")
        fun idx(t: String) = terms.indexOf(t.trim()).also { require(it >= 0) { "Unknown term $t in $s" } }
        return when {
            w.startsWith("All ") -> w.removePrefix("All ").split(" are ").let { Cat(CatKind.A, idx(it[0]), idx(it[1])) }
            w.startsWith("No ") -> w.removePrefix("No ").split(" are ").let { Cat(CatKind.E, idx(it[0]), idx(it[1])) }
            " are not " in w -> w.removePrefix("Some ").split(" are not ").let { Cat(CatKind.O, idx(it[0]), idx(it[1])) }
            else -> w.removePrefix("Some ").split(" are ").let { Cat(CatKind.I, idx(it[0]), idx(it[1])) }
        }
    }

    /**
     * Whether a diagram correctly shows the statements: exactly the shading the universal ones require, and for
     * each particular one an X in an unshaded region it's about. Every X must belong to some particular statement.
     */
    fun matches(d: VennDiagram, statements: List<Cat>, circles: Int): Boolean {
        val shade = statements.filter { it.universal }.flatMap { it.target(circles) }.toSet()
        if (d.shaded != shade) return false
        val particulars = statements.filter { !it.universal }
        if (d.xs.any { x -> x in d.shaded || particulars.none { x in it.target(circles) } }) return false
        return particulars.all { p -> d.xs.any { it in p.target(circles) } }
    }

    /** What's wrong with a diagram, in a sentence, or null when it's right. */
    fun problem(d: VennDiagram, statements: List<Cat>, terms: List<String>, circles: Int): String? {
        val shade = statements.filter { it.universal }.flatMap { it.target(circles) }.toSet()
        if (!d.shaded.containsAll(shade)) {
            val st = statements.first { it.universal && !d.shaded.containsAll(it.target(circles)) }
            return "\"${st.show(terms)}\" needs more shading: shade every part of ${regionWords(st, terms)}."
        }
        if (d.shaded != shade) return "Some shading isn't required by any statement. Only \"All\" and \"No\" statements shade regions."
        val particulars = statements.filter { !it.universal }
        d.xs.firstOrNull { it in d.shaded }?.let { return "An X can't go in a shaded region: shading means nothing is there." }
        if (d.xs.any { x -> particulars.none { x in it.target(circles) } }) return "One of the X's isn't where any \"Some\" statement puts it."
        particulars.firstOrNull { p -> d.xs.none { it in p.target(circles) } }?.let {
            return "\"${it.show(terms)}\" needs an X in ${regionWords(it, terms)}" +
                (if (it.target(circles).any { r -> r in d.shaded }) ", in the part that isn't shaded." else ".")
        }
        return null
    }

    fun regionWords(c: Cat, terms: List<String>) = when (c.kind) {
        CatKind.A, CatKind.O -> "${terms[c.subj]} outside ${terms[c.pred]}"
        CatKind.E, CatKind.I -> "where ${terms[c.subj]} and ${terms[c.pred]} overlap"
    }

    /** Valid (modern reading, no existence assumed): every way of filling the regions that makes the premises true makes the conclusion true. */
    fun valid(premises: List<Cat>, conclusion: Cat, circles: Int): Boolean {
        val rs = regions(circles)
        for (mask in 0 until (1 shl rs.size)) {
            val nonEmpty = rs.filterIndexed { i, _ -> (mask shr i) and 1 == 1 }.toSet()
            if (premises.all { it.holds(nonEmpty, circles) } && !conclusion.holds(nonEmpty, circles)) return false
        }
        return true
    }

    /** A random standard-form syllogism over S (0), P (1) and M (2), valid or not as asked. */
    fun randomSyllogism(rng: Random, wantValid: Boolean): Triple<Cat, Cat, Cat> {
        repeat(2000) {
            fun cat(a: Int, b: Int) = Cat(CatKind.entries[rng.nextInt(4)], a, b).let { if (rng.nextBoolean()) it else it.copy(subj = b, pred = a) }
            val major = cat(2, 1) // M and P
            val minor = cat(0, 2) // S and M
            val conclusion = Cat(CatKind.entries[rng.nextInt(4)], 0, 1)
            // Two particular premises never prove anything, which makes for dull practice.
            if (!major.universal && !minor.universal) return@repeat
            if (valid(listOf(major, minor), conclusion, 3) == wantValid) return Triple(major, minor, conclusion)
        }
        return Triple(Cat(CatKind.A, 2, 1), Cat(CatKind.A, 0, 2), Cat(CatKind.A, 0, 1))
    }
}
