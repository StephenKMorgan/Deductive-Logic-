package com.therefore.logic.engine

import com.therefore.logic.content.Curriculum
import com.therefore.logic.data.FeedbackKind
import com.therefore.logic.data.Mode
import com.therefore.logic.game.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Free play and the One-Line Challenge from the Games tab. */
class FreePlayTest {
    private fun solveWithHints(puzzle: Puzzle, rules: List<Rule>): Boolean {
        var s = Session.newGame("test", 1, Mode.FREE, puzzle, rules)
        repeat(60) {
            if (s.done) return true
            repeat(3) { s = Session.hint(s).state }
            if (s.feedback?.fill == null && s.rule == null) return false
            s = Session.fillHint(s).state
            s = Session.addLine(s).state
            if (s.feedback?.kind == FeedbackKind.BAD) return false
        }
        return s.done
    }

    @Test fun oneLineChallenges() {
        val c = Curriculum.byId(Curriculum.ONE_LINE_ID)
        val rules = Curriculum.playRules(c)
        for (level in 1..5) {
            assertTrue("level $level has challenges", Generator.oneLineCount(level) >= 3)
            for (seed in 1..25) {
                val p = Generator.generate(c.spec, level, seed * 7L + level)
                assertEquals("one premise", 1, p.premises.size)
                val used = p.solution.map { it.rule }.toSet()
                assertTrue("needs an assumption: $used", used.any { it == Rule.ACP || it == Rule.AIP })
                assertTrue(rules.containsAll(used))
                assertTrue("L$level hints solve ${p.premises} ∴ ${p.conclusion}", solveWithHints(p, rules))
            }
        }
        // The top level nests assumptions: some proof opens a second one before closing the first.
        val nested = (1..30).any { seed ->
            val p = Generator.generate(c.spec, 5, seed.toLong())
            var depth = 0; var max = 0
            for (st in p.solution) { if (st.rule.kind == RuleKind.ASSUMPTION) depth++; if (st.rule.kind == RuleKind.CLOSE) depth--; max = maxOf(max, depth) }
            max >= 2
        }
        assertTrue(nested)
    }

    @Test fun freePlayAtEveryDifficulty() {
        val c = Curriculum.byId(Curriculum.FREE_PLAY_ID)
        for (level in 1..5) for (seed in 1..10) {
            val p = Generator.generate(c.spec, level, seed * 13L + level)
            assertTrue(c.spec.rules.containsAll(p.solution.map { it.rule }))
            assertTrue("free play L$level", solveWithHints(p, Curriculum.playRules(c)))
        }
        // Longer proofs at higher difficulty, on average.
        fun avg(level: Int) = (1..20).map { Generator.generate(c.spec, level, it.toLong()).solution.size }.average()
        assertTrue(avg(5) > avg(1))
    }
}
