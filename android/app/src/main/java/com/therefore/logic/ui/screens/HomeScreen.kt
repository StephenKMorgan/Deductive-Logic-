@file:OptIn(ExperimentalLayoutApi::class)

package com.therefore.logic.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.therefore.logic.content.Curriculum
import com.therefore.logic.data.GameState
import com.therefore.logic.data.Library
import com.therefore.logic.data.Progress
import com.therefore.logic.data.SavedProof
import com.therefore.logic.engine.Rule
import com.therefore.logic.ui.components.CardShape
import com.therefore.logic.ui.components.Eyebrow
import com.therefore.logic.ui.components.FormulaText
import com.therefore.logic.ui.components.SectionTitle
import com.therefore.logic.ui.theme.FormulaStyle
import com.therefore.logic.ui.theme.LocalPalette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * The Home tab: today's daily proofs and streak, a puzzle in progress, what to learn next,
 * practice aimed at your mistakes, and everything you've starred.
 */
@Composable
fun HomeScreen(
    progress: Progress,
    game: GameState?,
    library: Library,
    tricky: List<Rule>,
    dailyInProgress: (String) -> Boolean,
    onResume: () -> Unit,
    onDaily: (String) -> Unit,
    onCalendar: () -> Unit,
    onLesson: (String) -> Unit,
    onReview: (List<Rule>) -> Unit,
    onReplay: (SavedProof) -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit,
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val upNext = Curriculum.classes.flatMap { it.courses }.firstNotNullOfOrNull { c ->
        c.lessons.firstOrNull { it.id !in progress.lessonsDone }?.let { c to it }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            BrandHeader("∴", "Therefore", "Deductive logic proofs, one line at a time") {
                TextButton(onClick = onStats) { Text("Stats") }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = p.muted) }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (game != null && !game.done) {
                    CardRow(onResume, bg = p.accentSoft, border = p.accent) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Puzzle in progress")
                            Text("${Curriculum.byId(game.courseId).title} · line ${game.lines.size + 1}", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("Resume →", color = p.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
                WeekStrip(progress, today, onCalendar)
            }
        }
        item { Box(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp)) { SectionTitle("Today's proofs") } }
        item {
            DailyCard(
                "Daily proof", "A mixed puzzle that can use any of the 18 rules.",
                progress.days[today.toString()], dailyInProgress(Curriculum.DAILY_ID), false,
            ) { onDaily(Curriculum.DAILY_ID) }
        }
        item {
            DailyCard(
                "Daily predicate proof", "A puzzle with ∀ and ∃, using the quantifier rules.",
                progress.predicateDays[today.toString()], dailyInProgress(Curriculum.DAILY_PRED_ID), false,
            ) { onDaily(Curriculum.DAILY_PRED_ID) }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                upNext?.let { (c, lesson) ->
                    CardRow({ onLesson(lesson.id) }) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Up next · ${Curriculum.classOf(c)?.code ?: ""} · ${c.title}")
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                        Text("Start →", color = p.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (tricky.isNotEmpty()) CardRow({ onReview(tricky) }) {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Review my mistakes")
                        Text("Practice that needs " + tricky.joinToString(", ") { it.abbr }, style = MaterialTheme.typography.titleMedium)
                        Text("The rules you've picked most often on lines that were rejected.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                    Text("Start →", color = p.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item { Box(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp)) { SectionTitle("Saved") } }
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

/** This week, Sunday to Saturday: a filled dot for a day solved on time, a ring for one caught up later. Tap for the full calendar. */
@Composable
private fun WeekStrip(progress: Progress, today: LocalDate, onCalendar: () -> Unit) {
    val p = LocalPalette.current
    val sunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    Column(
        Modifier.fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).clickable(onClick = onCalendar)
            .semantics { contentDescription = "${progress.streak} day streak. Open the calendar" }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${progress.streak} day streak", style = MaterialTheme.typography.titleMedium)
                if (progress.bestStreak > progress.streak) Text("Best ${progress.bestStreak}", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Text("Calendar ›", color = p.accent, fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0 until 7) {
                val d = sunday.plusDays(i.toLong())
                val results = listOfNotNull(progress.days[d.toString()], progress.predicateDays[d.toString()]).filter { !it.studied }
                val onTime = results.any { it.onTime }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(d.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelSmall, color = if (d == today) p.accent else p.muted)
                    Box(
                        Modifier.size(22.dp).clip(CircleShape)
                            .background(if (onTime) p.accent else androidx.compose.ui.graphics.Color.Transparent)
                            .border(2.dp, when { onTime -> p.accent; results.isNotEmpty() -> p.accent; d == today -> p.ink; else -> p.line }, CircleShape),
                    )
                }
            }
        }
    }
}
