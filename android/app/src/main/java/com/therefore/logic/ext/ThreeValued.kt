package com.therefore.logic.ext

import com.therefore.logic.engine.Formula
import com.therefore.logic.engine.Op

/**
 * Three-valued logics. Values are 0 (false), 1 (the middle value) and 2 (true).
 * Kleene's K3: the middle value is "unknown"; only true counts as true.
 * Łukasiewicz's Ł3: like K3, but A → B is min(2, 2 − A + B), so P → P is always true.
 * Priest's LP: the same tables as K3, but the middle value means "both true and false", and it counts as true.
 */
enum class ThreeLogic(val label: String, val middle: String, val short: String) {
    KLEENE("Kleene", "unknown", "U"),
    LUKASIEWICZ("Łukasiewicz", "unknown", "U"),
    LP("LP (paraconsistent)", "both", "B"),
}

object Three {
    fun eval(f: Formula, v: Map<Char, Int>, logic: ThreeLogic): Int = when (f) {
        is Formula.Atom -> v.getValue(f.v)
        is Formula.Not -> 2 - eval(f.a, v, logic)
        is Formula.Bin -> {
            val a = eval(f.a, v, logic)
            val b = eval(f.b, v, logic)
            when (f.op) {
                Op.AND -> minOf(a, b)
                Op.OR -> maxOf(a, b)
                Op.IMP -> imp(a, b, logic)
                Op.IFF -> minOf(imp(a, b, logic), imp(b, a, logic))
            }
        }
        else -> error("Three-valued logic is propositional only")
    }

    private fun imp(a: Int, b: Int, logic: ThreeLogic) =
        if (logic == ThreeLogic.LUKASIEWICZ) minOf(2, 2 - a + b) else maxOf(2 - a, b)

    /** Which values count as true when judging arguments. */
    fun designated(v: Int, logic: ThreeLogic) = if (logic == ThreeLogic.LP) v >= 1 else v == 2

    fun name(v: Int, logic: ThreeLogic) = when (v) { 0 -> "F"; 2 -> "T"; else -> logic.short }

    /** Every assignment of the three values to [letters]. */
    fun rows(letters: List<Char>): Sequence<Map<Char, Int>> = sequence {
        var n = 1
        repeat(letters.size) { n *= 3 }
        for (i in 0 until n) {
            var k = i
            yield(letters.associateWith { (k % 3).also { k /= 3 } })
        }
    }
}
