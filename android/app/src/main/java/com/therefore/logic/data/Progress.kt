package com.therefore.logic.data

import com.therefore.logic.content.Curriculum
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

data class CourseStats(val solved: Int = 0, val best: String? = null) {
    /** Puzzles get longer every two solves, up to level 5. */
    val level: Int get() = minOf(5, 1 + solved / 2)
}

/** [onTime]: solved on the puzzle's own day (only these count toward the streak). */
data class DayResult(val grade: String, val stars: Int, val onTime: Boolean = true) {
    val studied get() = grade == Grades.REVEALED
}

data class Progress(
    val courses: Map<String, CourseStats> = emptyMap(),
    val days: Map<String, DayResult> = emptyMap(),
    /** The daily predicate proof, by date. */
    val predicateDays: Map<String, DayResult> = emptyMap(),
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val totalSolved: Int = 0,
    val perfect: Int = 0,
    val lessonsDone: Set<String> = emptySet(),
    /** Streak freezes saved up (one per 7 days in a row, up to 2). */
    val freezes: Int = 0,
    /** Missed days a freeze covered, so the streak carried on. */
    val frozenDays: Set<String> = emptySet(),
) {
    fun course(id: String) = courses[id] ?: CourseStats()
}

object Grades {
    const val REVEALED = "–"
    /** Daily proof only: no mistakes, no hints, and fewer lines than par. */
    const val S = "S"
    private val rank = mapOf(S to 5, "A" to 4, "B" to 3, "C" to 2, "D" to 1)
    fun better(a: String, b: String?): String = if (b == null || (rank[a] ?: 0) > (rank[b] ?: 0)) a else b
}

class ProgressRepository(private val dao: AttemptDao, private val lessons: LessonDao) {
    val progress: Flow<Progress> = combine(dao.all(), lessons.done()) { attempts, done ->
        compute(attempts, LocalDate.now()).copy(lessonsDone = done.toSet())
    }

    suspend fun current(): Progress = progress.first()

    /** Every finished puzzle, oldest first (for the stats screen). */
    val attempts: Flow<List<Attempt>> = dao.all()

    companion object {
        /** The local date an attempt was finished on. */
        fun finishedOn(a: Attempt): String =
            java.time.Instant.ofEpochMilli(a.finishedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()

        data class StreakState(val streak: Int, val best: Int, val freezes: Int, val frozen: Set<String>)

        /**
         * Walks every day from the first solve to today. A solved day adds to the streak, and every 7th day in a row
         * earns a freeze (up to 2 held). A missed day uses a freeze if there is one, and the streak carries on;
         * otherwise the streak ends. Today doesn't count as missed until it's over.
         */
        fun streakWithFreezes(solved: Set<LocalDate>, today: LocalDate): StreakState {
            if (solved.isEmpty()) return StreakState(0, 0, 0, emptySet())
            var d = solved.min()
            var streak = 0; var best = 0; var freezes = 0
            val frozen = HashSet<String>()
            while (!d.isAfter(today)) {
                when {
                    d in solved -> {
                        streak++
                        best = maxOf(best, streak)
                        if (streak % 7 == 0) freezes = minOf(2, freezes + 1)
                    }
                    d == today -> {}
                    streak > 0 && freezes > 0 -> { freezes--; frozen += d.toString() }
                    else -> { streak = 0; freezes = 0 }
                }
                d = d.plusDays(1)
            }
            return StreakState(streak, best, freezes, frozen)
        }

        fun compute(attempts: List<Attempt>, today: LocalDate): Progress {
            val courses = HashMap<String, CourseStats>()
            val days = HashMap<String, DayResult>()
            val predicateDays = HashMap<String, DayResult>()
            for (a in attempts) {
                if (Curriculum.isDaily(a.courseId)) {
                    val map = if (a.courseId == Curriculum.DAILY_ID) days else predicateDays
                    val prev = map[a.date]
                    val onTime = !a.revealed && finishedOn(a) == a.date
                    map[a.date] = when {
                        prev == null -> DayResult(a.grade, a.stars, onTime)
                        a.revealed -> prev
                        prev.studied -> DayResult(a.grade, a.stars, onTime)
                        else -> DayResult(Grades.better(a.grade, prev.grade), maxOf(a.stars, prev.stars), prev.onTime || onTime)
                    }
                } else if (!a.revealed && a.mode == Mode.PRACTICE.name) {
                    val prev = courses[a.courseId] ?: CourseStats()
                    courses[a.courseId] = CourseStats(prev.solved + 1, Grades.better(a.grade, prev.best))
                }
            }
            // A day counts toward the streak if either daily proof was solved on that day.
            val solvedDays = (days.filterValues { !it.studied && it.onTime }.keys + predicateDays.filterValues { !it.studied && it.onTime }.keys).toSet()
            val s = streakWithFreezes(solvedDays.map(LocalDate::parse).toSet(), today)
            val streak = s.streak
            val best = s.best
            return Progress(
                courses = courses,
                days = days,
                predicateDays = predicateDays,
                streak = streak,
                bestStreak = best,
                freezes = s.freezes,
                frozenDays = s.frozen,
                totalSolved = attempts.count { !it.revealed },
                perfect = attempts.count { !it.revealed && it.mistakes == 0 && it.hints == 0 },
            )
        }
    }
}
