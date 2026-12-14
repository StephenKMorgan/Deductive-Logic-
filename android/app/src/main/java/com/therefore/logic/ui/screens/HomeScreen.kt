@file:OptIn(ExperimentalLayoutApi::class)

package com.therefore.logic.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.therefore.logic.content.Curriculum
import com.therefore.logic.data.DayResult
import com.therefore.logic.data.GameState
import com.therefore.logic.data.LearningStats
import com.therefore.logic.data.Library
import com.therefore.logic.data.Progress
import com.therefore.logic.data.SavedProof
import com.therefore.logic.engine.Rule
import com.therefore.logic.engine.RuleKind
import com.therefore.logic.ui.components.CardShape
import com.therefore.logic.ui.components.Eyebrow
import com.therefore.logic.ui.components.FormulaText
import com.therefore.logic.ui.components.RuleCard
import com.therefore.logic.ui.components.SectionTitle
import com.therefore.logic.ui.theme.FormulaStyle
import com.therefore.logic.ui.theme.LocalPalette
import com.therefore.logic.ui.theme.Mono
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * The Home tab: a greeting, your streak and today's puzzles up top, then where you are in the course list,
 * quick ways to play, how your week is going, a rule of the day, and everything you've saved.
 */
@Composable
fun HomeScreen(
    progress: Progress,
    game: GameState?,
    library: Library,
    stats: LearningStats,
    tricky: List<Rule>,
    dailyInProgress: (String) -> Boolean,
    onResume: () -> Unit,
    onDaily: (String) -> Unit,
    onCalendar: () -> Unit,
    onLesson: (String) -> Unit,
    onReview: (List<Rule>) -> Unit,
    onReplay: (SavedProof) -> Unit,
    onFreePlay: () -> Unit,
    onOneLine: () -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit,
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val daily = progress.days[today.toString()]
    val predicate = progress.predicateDays[today.toString()]
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Greeting.
        item {
            Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")).uppercase(), style = MaterialTheme.typography.labelMedium, color = p.muted)
                    Text(greeting(), style = MaterialTheme.typography.headlineMedium)
                }
                TextButton(onClick = onStats) { Text("Stats") }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = p.muted) }
            }
        }
        // Puzzle in progress, if any: the most likely thing to come back for.
        if (game != null && !game.done) item {
            CardRow(onResume, bg = p.accentSoft, border = p.accent) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("Puzzle in progress")
                    Text("${Curriculum.byId(game.courseId).title} · line ${game.lines.size + 1}", style = MaterialTheme.typography.titleSmall)
                }
                Text("Resume →", color = p.accent, fontWeight = FontWeight.SemiBold)
            }
        }
        item { StreakHero(progress, today, listOfNotNull(daily, predicate).count { !it.studied }, onCalendar) }
        item { SectionTitle("Today's proofs") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DailyTile("Daily proof", "Any of the 18 rules", daily, dailyInProgress(Curriculum.DAILY_ID), Modifier.weight(1f)) { onDaily(Curriculum.DAILY_ID) }
                DailyTile("Daily predicate proof", "∀ and ∃", predicate, dailyInProgress(Curriculum.DAILY_PRED_ID), Modifier.weight(1f)) { onDaily(Curriculum.DAILY_PRED_ID) }
            }
        }
        item { KeepLearning(progress, onLesson, onFreePlay) }
        item { SectionTitle("Quick play") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("∴", "Free Play", "Pick a difficulty", Modifier.weight(1f), onFreePlay)
                QuickTile("1→∴", "One line", "One premise", Modifier.weight(1f), onOneLine)
                if (tricky.isNotEmpty()) QuickTile("↺", "Review", tricky.joinToString(" · ") { it.abbr }, Modifier.weight(1f)) { onReview(tricky) }
            }
        }
        item { WeekStats(stats) }
        item { RuleOfTheDay(today) }
        item { SectionTitle("Saved") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val lessons = library.lessons.mapNotNull { id -> runCatching { Curriculum.lesson(id) }.getOrNull() }
                if (lessons.isEmpty() && library.proofs.isEmpty()) Text(
                    "Tap ☆ on a lesson, or \"Save this proof\" after a puzzle, to keep it here.",
                    style = MaterialTheme.typography.bodyMedium, color = p.muted,
                )
                for ((c, l) in lessons) CardRow({ onLesson(l.id) }) {
                    Text("★  ", color = p.star)
                    Column(Modifier.weight(1f)) {
                        Text(l.title, style = MaterialTheme.typography.titleSmall)
                        Text(c.title, style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                    Text("Open →", color = p.accent, fontWeight = FontWeight.SemiBold)
                }
                for (s in library.proofs) CardRow({ onReplay(s) }) {
                    Text("★  ", color = p.star)
                    Column(Modifier.weight(1f)) {
                        FormulaText(s.puzzle.premises.joinToString(",  ") { it.show() } + "  ∴ " + s.puzzle.conclusion.show(), style = FormulaStyle.copy(fontSize = 14.sp))
                        Text(runCatching { Curriculum.byId(s.courseId).title }.getOrDefault("Proof"), style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                    Text("Play →", color = p.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun greeting(): String {
    val h = LocalTime.now().hour
    return when { h < 5 -> "Up late?"; h < 12 -> "Good morning"; h < 18 -> "Good afternoon"; else -> "Good evening" }
}

/** The big card at the top: streak, today's progress, and this week as dots. Tap for the month calendar. */
@Composable
private fun StreakHero(progress: Progress, today: LocalDate, solvedToday: Int, onCalendar: () -> Unit) {
    val p = LocalPalette.current
    val on = p.onAccent
    val sunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.accent).clickable(onClick = onCalendar)
            .semantics { contentDescription = "${progress.streak} day streak. $solvedToday of 2 daily proofs done today. Open the calendar" }
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${progress.streak}", fontSize = 52.sp, fontWeight = FontWeight.Bold, color = on, fontFamily = Mono)
            Column(Modifier.padding(start = 10.dp, bottom = 10.dp).weight(1f)) {
                Text("day streak", style = MaterialTheme.typography.titleMedium, color = on)
                Text(
                    (if (progress.bestStreak > progress.streak) "Best ${progress.bestStreak}" else if (progress.streak > 0) "Your best yet" else "Solve today's proof to start one") +
                        if (progress.freezes > 0) "  ·  ❄ ${progress.freezes} freeze${if (progress.freezes == 1) "" else "s"} saved" else "",
                    style = MaterialTheme.typography.bodySmall, color = on.copy(alpha = 0.8f),
                )
            }
            Text("Calendar ›", color = on, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 10.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0 until 7) {
                val d = sunday.plusDays(i.toLong())
                val results = listOfNotNull(progress.days[d.toString()], progress.predicateDays[d.toString()]).filter { !it.studied }
                val onTime = results.any { it.onTime }
                val frozen = d.toString() in progress.frozenDays
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(d.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelSmall, color = on.copy(alpha = if (d == today) 1f else 0.75f), fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal)
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(if (onTime) on else Color.Transparent)
                            .border(2.dp, if (results.isNotEmpty() || d == today) on else on.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (onTime) Text("✓", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        else if (frozen) Text("❄", color = on, fontSize = 12.sp)
                    }
                }
            }
        }
        Text(
            when (solvedToday) { 0 -> "Today's two proofs are waiting below."; 1 -> "1 of 2 daily proofs done today."; else -> "Both daily proofs done today. Nice." },
            style = MaterialTheme.typography.bodyMedium, color = on,
        )
    }
}

/** A compact tile for one of today's puzzles: its state and one button. */
@Composable
private fun DailyTile(title: String, about: String, result: DayResult?, inProgress: Boolean, modifier: Modifier, onStart: () -> Unit) {
    val p = LocalPalette.current
    val done = result != null && !result.studied
    val label = if (inProgress) "Resume" else if (result != null) "Replay" else "Start"
    Column(
        modifier.clip(CardShape).background(if (done) p.goodSoft else p.surface).border(1.dp, if (done) p.good else p.line, CardShape)
            .clickable(onClick = onStart).semantics { contentDescription = "$label $title" }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(if (title == "Daily proof") title else title.removePrefix("Daily ").replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleSmall)
        Text(about, style = MaterialTheme.typography.bodySmall, color = p.muted)
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (done) {
                Text(result!!.grade, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = p.good)
                Text("  " + "★".repeat(result.stars), color = p.star, modifier = Modifier.weight(1f))
            } else Text(if (inProgress) "In progress" else "Ready", style = MaterialTheme.typography.bodySmall, color = p.accent, modifier = Modifier.weight(1f))
            Text("$label →", color = p.accent, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Where you are on the Learn tab: your current class with a progress ring, and the next lesson. */
@Composable
private fun KeepLearning(progress: Progress, onLesson: (String) -> Unit, onFreePlay: () -> Unit) {
    val p = LocalPalette.current
    val next = Curriculum.classes.firstNotNullOfOrNull { k ->
        k.courses.firstNotNullOfOrNull { c -> c.lessons.firstOrNull { it.id !in progress.lessonsDone }?.let { Triple(k, c, it) } }
    }
    if (next == null) {
        CardRow(onFreePlay) {
            Column(Modifier.weight(1f)) {
                Eyebrow("Keep learning")
                Text("Every lesson finished", style = MaterialTheme.typography.titleMedium)
                Text("Keep sharp with Free Play and the One-Line Challenge.", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Text("Play →", color = p.accent, fontWeight = FontWeight.SemiBold)
        }
        return
    }
    val (k, c, lesson) = next
    val total = k.courses.sumOf { it.lessons.size }
    val done = k.courses.sumOf { co -> co.lessons.count { it.id in progress.lessonsDone } }
    Row(
        Modifier.fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).clickable { onLesson(lesson.id) }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(58.dp)) {
                val w = 5.dp.toPx()
                val tl = Offset(w / 2, w / 2)
                val sz = Size(size.width - w, size.height - w)
                drawArc(p.line, 0f, 360f, false, tl, sz, style = Stroke(w))
                if (done > 0) drawArc(p.accent, -90f, 360f * done / total, false, tl, sz, style = Stroke(w, cap = StrokeCap.Round))
            }
            Text("${100 * done / maxOf(1, total)}%", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Eyebrow("Keep learning · ${k.code}")
            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
            Text("${c.title} · ${k.title}", style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        Text("Start →", color = p.accent, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuickTile(mark: String, title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        modifier.clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).clickable(onClick = onClick)
            .semantics { contentDescription = "$title: $sub" }.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(p.accentSoft), contentAlignment = Alignment.Center) {
            Text(mark, fontFamily = Mono, fontWeight = FontWeight.Bold, color = p.accent, fontSize = 15.sp)
        }
        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1)
    }
}

/** This week at a glance. */
@Composable
private fun WeekStats(stats: LearningStats) {
    val p = LocalPalette.current
    val week = stats.perDay.takeLast(7).sumOf { it.second }
    val time = stats.medianSeconds.let { if (it >= 60) "${it / 60}m ${it % 60}s" else "${it}s" }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Your week")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for ((v, l) in listOf("$week" to "proofs this week", "${(stats.perfectShare * 100).toInt()}%" to "perfect proofs", time to "typical time")) {
                Column(Modifier.weight(1f).clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).padding(12.dp)) {
                    Text(v, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(l, style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }
        }
    }
}

/** A different rule each day, from the 18 rules and the assumption rules. */
@Composable
private fun RuleOfTheDay(today: LocalDate) {
    val p = LocalPalette.current
    val rules = Rule.entries.filter { (it.isStandard && !it.isQuantifierRule && !it.isIdentityRule && !it.isSatRule) || it.kind == RuleKind.CLOSE }
    val r = rules[(today.toEpochDay() % rules.size).toInt()]
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Rule of the day")
        RuleCard(r)
        Text("Long-press any rule in a puzzle to see its card.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.height(20.dp))
    }
}
