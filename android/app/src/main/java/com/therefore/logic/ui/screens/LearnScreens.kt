@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.therefore.logic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.therefore.logic.content.Course
import com.therefore.logic.content.Curriculum
import com.therefore.logic.data.GameState
import com.therefore.logic.data.Progress
import com.therefore.logic.ui.components.CardShape
import com.therefore.logic.ui.components.Eyebrow
import com.therefore.logic.ui.components.GradeBadge
import com.therefore.logic.ui.components.Ledger
import com.therefore.logic.ui.components.LedgerRow
import com.therefore.logic.ui.components.LevelDots
import com.therefore.logic.ui.components.LogicText
import com.therefore.logic.ui.components.Panel
import com.therefore.logic.ui.components.RuleCard
import com.therefore.logic.ui.components.SectionTitle
import com.therefore.logic.ui.components.Tag
import com.therefore.logic.ui.components.TipBox
import com.therefore.logic.ui.theme.LocalPalette
import com.therefore.logic.ui.theme.Mono
import java.time.LocalDate
import java.time.format.TextStyle as DateStyle
import java.util.Locale

@Composable
fun BrandHeader(mark: String, title: String, subtitle: String, action: @Composable () -> Unit = {}) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(p.accent), contentAlignment = Alignment.Center) {
            Text(mark, color = p.onAccent, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = Mono)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = p.muted)
        }
        action()
    }
}

/** The Learn tab: courses grouped into classes, each a big card that folds away. */
@Composable
fun LearnScreen(
    progress: Progress,
    folded: Set<String>?,
    onFold: (Set<String>) -> Unit,
    onCourse: (String) -> Unit,
    onRules: () -> Unit,
    onLesson: (String) -> Unit = {},
) {
    val p = LocalPalette.current
    val classes = Curriculum.classes
    var query by rememberSaveable { mutableStateOf("") }
    fun complete(c: Curriculum.LogicClass) = c.courses.all { k -> k.lessons.all { it.id in progress.lessonsDone } }
    // Until the learner folds something, finished classes start folded.
    val shut = folded ?: classes.filter(::complete).map { it.code }.toSet()
    val all = classes.flatMap { it.courses }
    val total = all.sumOf { it.lessons.size }
    val done = all.sumOf { c -> c.lessons.count { it.id in progress.lessonsDone } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            BrandHeader("∴", "Learn", "$done of $total lessons finished") {
                androidx.compose.material3.TextButton(onClick = onRules) { Text("Rules") }
            }
        }
        item {
            androidx.compose.material3.OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                placeholder = { Text("Search lessons, courses and rules") },
                leadingIcon = { Icon(androidx.compose.material.icons.Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(androidx.compose.material.icons.Icons.Default.Close, "Clear search") } },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).semantics { contentDescription = "Search lessons" },
                shape = CardShape,
            )
        }
        if (query.isNotBlank()) {
            val hits = searchLearn(query)
            if (hits.isEmpty()) item {
                Text("Nothing matches \"$query\". Try a rule (MP, De Morgan), a topic (paradox, time) or a course name.",
                    Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
            }
            items(hits, key = { "hit-" + it.id }) { h ->
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape)
                        .clickable { if (h.lesson) onLesson(h.id) else onCourse(h.id) }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val done = h.lesson && h.id in progress.lessonsDone
                    Text(if (h.lesson) (if (done) "✓" else "•") else "▤", color = if (done) p.good else p.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(h.title, style = MaterialTheme.typography.titleSmall)
                        Text(h.where, style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                    Text(if (h.lesson) "Lesson" else "Course", style = MaterialTheme.typography.labelSmall, color = p.muted)
                }
            }
            return@LazyColumn
        }
        for (k in classes) {
            val open = k.code !in shut
            item(key = "class-" + k.code) {
                ClassHeader(k, progress, open) { onFold(if (open) shut + k.code else shut - k.code) }
            }
            if (open) items(k.courses, key = { "course-" + it.id }) { c ->
                CourseRow(k.courses.indexOf(c) + 1, c, progress, Modifier.padding(start = 24.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)) { onCourse(c.id) }
            }
        }
    }
}

/** A search result: a lesson or a course, and where it lives. */
private data class LearnHit(val id: String, val title: String, val where: String, val lesson: Boolean)

/** Finds courses and lessons whose text (titles, summaries, rule names and abbreviations) contains every word typed. */
private fun searchLearn(query: String): List<LearnHit> {
    val words = query.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
    fun matches(text: String) = text.lowercase().let { t -> words.all { it in t } }
    val out = ArrayList<LearnHit>()
    for (k in Curriculum.classes) for (c in k.courses) {
        val courseText = "${c.title} ${c.blurb} ${c.short} ${k.code} ${k.title}"
        if (matches(courseText)) out += LearnHit(c.id, c.title, "${k.code} · ${k.title}", false)
        for (l in c.lessons) {
            val text = "${l.title} ${l.summary} ${l.rules.joinToString(" ") { it.abbr + " " + it.title }} ${c.title} ${c.short}"
            if (matches(text)) out += LearnHit(l.id, l.title, "${c.title} · ${k.code}", true)
        }
    }
    return out.take(40)
}

/** A class's big header card: code, title, progress bar, and a fold chevron. The whole card is the tap target. */
@Composable
private fun ClassHeader(k: Curriculum.LogicClass, progress: Progress, open: Boolean, onToggle: () -> Unit) {
    val p = LocalPalette.current
    val total = k.courses.sumOf { it.lessons.size }
    val done = k.courses.sumOf { c -> c.lessons.count { it.id in progress.lessonsDone } }
    val finished = total > 0 && done == total
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp).fillMaxWidth().clip(CardShape)
            .background(if (open) p.accentSoft else p.surface).border(1.5.dp, if (open) p.accent else p.line, CardShape)
            .clickable(onClick = onToggle)
            .semantics { contentDescription = "${k.code} ${k.title}, $done of $total lessons, ${if (open) "open" else "folded"}" }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(k.code.uppercase(), style = MaterialTheme.typography.labelMedium, color = if (finished) p.good else p.accent, fontWeight = FontWeight.Bold)
                Text(k.title, style = MaterialTheme.typography.titleLarge)
            }
            Box(Modifier.size(44.dp).clip(CircleShape).background(p.surface), contentAlignment = Alignment.Center) {
                Text(if (open) "▴" else "▾", fontSize = 22.sp, color = p.accent, fontWeight = FontWeight.Bold)
            }
        }
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(p.line)) {
            if (done > 0) Box(
                Modifier.fillMaxWidth(done.toFloat() / total).height(8.dp).clip(RoundedCornerShape(4.dp))
                    .background(if (finished) p.good else p.accent),
            )
        }
        Text(
            "$done of $total lessons · ${k.courses.size} course${if (k.courses.size == 1) "" else "s"}" + if (finished) " · complete" else "",
            style = MaterialTheme.typography.bodySmall, color = p.muted,
        )
        if (open) Text(k.about, style = MaterialTheme.typography.bodyMedium, color = p.muted)
    }
}

@Composable
internal fun CardRow(onClick: () -> Unit, bg: Color = LocalPalette.current.surface, border: Color = LocalPalette.current.line, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(CardShape).background(bg).border(1.dp, border, CardShape).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun CourseRow(n: Int, c: Course, progress: Progress, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val stats = progress.course(c.id)
    Row(
        modifier.fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val lessonsDone = c.lessons.count { it.id in progress.lessonsDone }
        LessonRing(n, lessonsDone, c.lessons.size)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(c.title, style = MaterialTheme.typography.titleMedium)
            Text(c.blurb, style = MaterialTheme.typography.bodyMedium, color = p.muted)
            FlowRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.Center) {
                Tag(c.short)
                if (c.practisesProofs) Box(Modifier.padding(top = 5.dp)) { LevelDots(stats.level) }
                val done = c.lessons.count { it.id in progress.lessonsDone }
                Text("$done/${c.lessons.size} lessons", style = MaterialTheme.typography.bodySmall, color = p.muted)
                if (stats.solved > 0) Text("${stats.solved} solved", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
        GradeBadge(stats.best)
    }
}

/** The course number inside a ring that fills as lessons are finished; green when they all are. */
@Composable
private fun LessonRing(n: Int, done: Int, total: Int) {
    val p = LocalPalette.current
    val complete = total > 0 && done == total
    Box(
        Modifier.size(38.dp).semantics { contentDescription = "Course $n, $done of $total lessons finished" },
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(38.dp)) {
            val w = 3.dp.toPx()
            val inset = w / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - w, size.height - w)
            val tl = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(p.line, 0f, 360f, false, tl, arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(w))
            if (done > 0) drawArc(
                if (complete) p.good else p.accent, -90f, 360f * done / total, false, tl, arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        }
        Text("$n", fontFamily = Mono, fontWeight = FontWeight.SemiBold, color = if (complete) p.good else p.muted)
    }
}

@Composable
fun DailyScreen(progress: Progress, inProgress: (String, LocalDate) -> Boolean, onBack: () -> Unit = {}, onStart: (String, LocalDate) -> Unit) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    var month by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, "Back to Home")
            }
        }
        item { BrandHeader("◷", "Daily Proofs", "${progress.streak} day streak" + if (progress.bestStreak > progress.streak) " · best ${progress.bestStreak}" else "") }
        item {
            Panel(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                MonthCalendar(month, today, selected, progress, onMonth = { month = it }, onPick = { selected = it })
            }
        }
        item {
            val past = selected != today
            Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    if (past) selected.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d")) else "Today",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (past) Text("Catch-up solves earn a grade but don't count toward your streak.", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
        item {
            DailyCard(
                "Daily proof", "A mixed puzzle that can use any of the 18 rules.",
                progress.days[selected.toString()], inProgress(Curriculum.DAILY_ID, selected), selected != today,
            ) { onStart(Curriculum.DAILY_ID, selected) }
        }
        item {
            DailyCard(
                "Daily predicate proof", "A puzzle with ∀ and ∃, using the quantifier rules.",
                progress.predicateDays[selected.toString()], inProgress(Curriculum.DAILY_PRED_ID, selected), selected != today,
            ) { onStart(Curriculum.DAILY_PRED_ID, selected) }
        }
    }
}

/**
 * A month of daily results. Each day shows two dots (∴ the daily proof, ∀ the predicate proof);
 * a ring around the day means it was solved on the day itself and counts toward the streak.
 */
@Composable
private fun MonthCalendar(
    month: java.time.YearMonth, today: LocalDate, selected: LocalDate, progress: Progress,
    onMonth: (java.time.YearMonth) -> Unit, onPick: (LocalDate) -> Unit,
) {
    val p = LocalPalette.current
    val first = month.atDay(1)
    val lead = first.dayOfWeek.value % 7 // Sunday first
    val cells = (0 until lead).map { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onMonth(month.minusMonths(1)) }, enabled = month.isAfter(java.time.YearMonth.from(today).minusMonths(12))) {
                Text("‹", fontSize = 26.sp, color = p.ink)
            }
            Text(
                month.month.getDisplayName(DateStyle.FULL, Locale.getDefault()) + " " + month.year,
                Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            IconButton(onClick = { onMonth(month.plusMonths(1)) }, enabled = month.isBefore(java.time.YearMonth.from(today))) {
                Text("›", fontSize = 26.sp, color = if (month.isBefore(java.time.YearMonth.from(today))) p.ink else p.line)
            }
        }
        Row {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = p.muted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        cells.chunked(7).forEach { week ->
            Row {
                for (c in 0 until 7) {
                    val d = week.getOrNull(c)
                    Box(Modifier.weight(1f).height(54.dp).padding(2.dp), contentAlignment = Alignment.Center) {
                        if (d != null) DayCell(d, today, selected, progress, onPick)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            LegendDot(p.accent, "solved"); LegendDot(p.star, "S rank")
            Box(Modifier.size(14.dp).border(2.dp, p.accent, CircleShape))
            Text("solved on the day (streak)", style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
        Text(
            "❄ a streak freeze covered that day. You earn one for every 7 days in a row and can hold 2.",
            style = MaterialTheme.typography.labelSmall, color = p.muted,
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalPalette.current.muted)
    }
}

@Composable
private fun DayCell(d: LocalDate, today: LocalDate, selected: LocalDate, progress: Progress, onPick: (LocalDate) -> Unit) {
    val p = LocalPalette.current
    val future = d.isAfter(today)
    val results = listOf(progress.days[d.toString()], progress.predicateDays[d.toString()])
    val streakDay = results.any { it != null && !it.studied && it.onTime }
    val frozen = d.toString() in progress.frozenDays
    val isSel = d == selected
    Column(
        Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
            .background(if (isSel) p.accentSoft else Color.Transparent)
            .border(if (streakDay || frozen) 2.dp else 0.dp, if (streakDay) p.accent else if (frozen) p.accent.copy(alpha = 0.45f) else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(enabled = !future) { onPick(d) }
            .semantics {
                contentDescription = "$d" + results.mapIndexed { i, r ->
                    val name = if (i == 0) "daily proof" else "predicate proof"
                    when { r == null -> ""; r.studied -> ", $name studied"; else -> ", $name grade ${r.grade}" }
                }.joinToString("") + (if (streakDay) ", solved on the day" else "") + if (frozen) ", covered by a streak freeze" else ""
            },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "${d.dayOfMonth}", fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
            color = when { future -> p.line; d == today -> p.accent; else -> p.ink },
        )
        if (frozen) Text("❄", fontSize = 10.sp, color = p.accent)
        else Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            results.forEach { r ->
                val color = when {
                    r == null -> p.line.copy(alpha = if (future) 0f else 0.6f)
                    r.studied -> p.muted
                    r.grade == "S" -> p.star
                    else -> p.accent
                }
                Box(Modifier.size(7.dp).clip(CircleShape).background(color))
            }
        }
    }
}

@Composable
internal fun DailyCard(title: String, about: String, result: com.therefore.logic.data.DayResult?, inProgress: Boolean, past: Boolean, onStart: () -> Unit) {
    val p = LocalPalette.current
    Panel(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(about, style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                if (result != null) GradeBadge(result.grade)
            }
            Text(
                when {
                    result == null -> "Beat par (fewer lines than the model proof) with no mistakes or hints for a rare S rank."
                    result.studied -> "You studied the solution. Replay it any time."
                    result.grade == "S" -> "S rank today: a perfect proof."
                    else -> "Solved with grade ${result.grade}. Replay it to try for S; your best grade is kept."
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            val label = if (inProgress) "Resume" else if (result != null) "Replay" else if (past) "Catch up" else "Start"
            Button(onClick = onStart, Modifier.fillMaxWidth().semantics { contentDescription = "$label $title" }) {
                Text(label)
            }
        }
    }
}
