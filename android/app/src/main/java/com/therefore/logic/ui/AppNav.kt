package com.therefore.logic.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.therefore.logic.TheApp
import com.therefore.logic.content.Curriculum
import com.therefore.logic.data.Progress
import com.therefore.logic.data.Settings
import com.therefore.logic.data.ThemeMode
import com.therefore.logic.reminder.Reminders
import com.therefore.logic.ui.screens.DailyScreen
import com.therefore.logic.ui.screens.HomeScreen
import com.therefore.logic.ui.screens.LearnScreen
import com.therefore.logic.ui.screens.StatsScreen
import com.therefore.logic.ui.screens.GamesScreen
import com.therefore.logic.ui.screens.GameId
import com.therefore.logic.ui.screens.IslandScreen
import com.therefore.logic.ui.screens.QuizScreen
import com.therefore.logic.ui.screens.BoardScreen
import com.therefore.logic.ui.screens.CourseAction
import com.therefore.logic.ui.screens.CourseScreen
import com.therefore.logic.ui.screens.LessonPlayerScreen
import com.therefore.logic.data.Mode
import androidx.lifecycle.viewmodel.compose.viewModel
import com.therefore.logic.ui.screens.PlayScreen
import com.therefore.logic.ui.screens.ResultScreen
import com.therefore.logic.ui.screens.RulesScreen
import com.therefore.logic.ui.screens.SettingsScreen
import com.therefore.logic.ui.theme.LocalPalette
import com.therefore.logic.ui.theme.Mono
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private object Routes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val DAILY = "daily"
    const val RULES = "rules"
    const val GAMES = "games"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val COURSE = "course/{id}"
    const val LESSON = "lesson/{id}"
    const val PLAY = "play"
    const val RESULT = "result"
    fun course(id: String) = "course/$id"
    fun lesson(id: String) = "lesson/$id"
}

private val TABS = listOf(
    Triple(Routes.HOME, "Home", com.therefore.logic.ui.components.TabIcons.Home),
    Triple(Routes.LEARN, "Learn", com.therefore.logic.ui.components.TabIcons.Learn),
    Triple(Routes.GAMES, "Games", com.therefore.logic.ui.components.TabIcons.Games),
)

@Composable
fun ThereforeApp(vm: GameViewModel, settings: Settings, openDaily: Boolean) {
    val context = LocalContext.current
    val container = (context.applicationContext as TheApp).container
    val nav = rememberNavController()
    val gamesVm: GamesViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val progress by container.progress.progress.collectAsStateWithLifecycle(Progress())
    val library by container.library.library.collectAsStateWithLifecycle(com.therefore.logic.data.Library())
    val attempts by container.progress.attempts.collectAsStateWithLifecycle(emptyList())
    // The three propositional rules you've picked most often on rejected lines.
    val learning = remember(attempts, progress) { com.therefore.logic.data.Stats.compute(attempts, progress, java.time.LocalDate.now()) }
    val tricky = remember(learning) {
        learning.trickyRules
            .mapNotNull { (abbr, _) -> com.therefore.logic.engine.Rule.entries.firstOrNull { it.abbr == abbr } }
            .filter(Curriculum::reviewable).take(3)
    }
    val game by vm.state.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val p = LocalPalette.current

    // The daily reminder opens Home, where today's two proofs are.
    LaunchedEffect(openDaily) { if (openDaily) nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true }; launchSingleTop = true } }

    /** Resumes a matching puzzle in progress, or generates a new one, then opens the board. */
    fun play(courseId: String, mode: Mode, level: Int? = null, lessonId: String? = null, fresh: Boolean = false, date: java.time.LocalDate = java.time.LocalDate.now()) = scope.launch {
        if (fresh || !vm.hasGame(courseId, mode, lessonId, level, date)) vm.start(courseId, mode, level, lessonId, date)
        withContext(Dispatchers.Main.immediate) {
            val fromCalendar = runCatching { nav.getBackStackEntry(Routes.DAILY) }.isSuccess
            val back = if (Curriculum.isDaily(courseId)) (if (fromCalendar) Routes.DAILY else Routes.HOME) else Routes.course(courseId)
            nav.navigate(Routes.PLAY) { popUpTo(back); launchSingleTop = true }
        }
    }

    Scaffold(
        containerColor = p.bg,
        bottomBar = {
            if (route in TABS.map { it.first }) NavigationBar(containerColor = p.surface) {
                for ((r, label, icon) in TABS) NavigationBarItem(
                    selected = route == r,
                    onClick = { nav.navigate(r) { popUpTo(Routes.HOME) { saveState = true }; launchSingleTop = true; restoreState = true } },
                    icon = { androidx.compose.material3.Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp)) },
                    label = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = p.accentSoft, selectedTextColor = p.accent, selectedIconColor = p.accent),
                )
            }
        },
    ) { pad ->
        if (!loaded) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        NavHost(nav, startDestination = Routes.HOME, Modifier.padding(pad)) {
            composable(Routes.HOME) {
                HomeScreen(
                    progress, game, library, learning, tricky,
                    dailyInProgress = { id -> vm.hasGame(id, Mode.DAILY) },
                    onResume = { nav.navigate(if (game?.done == true) Routes.RESULT else Routes.PLAY) },
                    onDaily = { id -> play(id, Mode.DAILY) },
                    onCalendar = { nav.navigate(Routes.DAILY) },
                    onLesson = { nav.navigate(Routes.lesson(it)) },
                    onReview = { rules -> play(Curriculum.reviewId(rules), Mode.FREE, 3, fresh = true) },
                    onReplay = { saved -> vm.replay(saved); nav.navigate(Routes.PLAY) { launchSingleTop = true } },
                    onFreePlay = { nav.navigate(GameId.FREE.route) },
                    onOneLine = { nav.navigate(GameId.ONE_LINE.route) },
                    onSettings = { nav.navigate(Routes.SETTINGS) },
                    onStats = { nav.navigate(Routes.STATS) },
                )
            }
            composable(Routes.LEARN) {
                LearnScreen(
                    progress, library.folded,
                    onFold = { codes -> container.scope.launch { container.library.setFolded(codes) } },
                    onCourse = { nav.navigate(Routes.course(it)) },
                    onRules = { nav.navigate(Routes.RULES) },
                    onLesson = { nav.navigate(Routes.lesson(it)) },
                )
            }
            composable(Routes.DAILY) {
                DailyScreen(progress, inProgress = { id, date -> vm.hasGame(id, Mode.DAILY, date = date) }, onBack = { nav.popBackStack() }) { id, date -> play(id, Mode.DAILY, date = date) }
            }
            composable(Routes.RULES) { RulesScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.STATS) {
                StatsScreen(com.therefore.logic.data.Stats.compute(attempts, progress, java.time.LocalDate.now()), progress) { nav.popBackStack() }
            }
            composable(Routes.GAMES) {
                GamesScreen(gamesVm, onPracticeSet = { id -> nav.navigate(Routes.lesson(Curriculum.practiceSetId(id, System.nanoTime() and 0xFFFFFFFFFFL))) }) { nav.navigate(it.route) }
            }
            composable(GameId.ISLAND.route) { IslandScreen(gamesVm) { nav.popBackStack() } }
            composable(GameId.QUIZ.route) { QuizScreen(gamesVm) { nav.popBackStack() } }
            composable(GameId.BOARD.route) { BoardScreen(gamesVm) { nav.popBackStack() } }
            composable(GameId.FREE.route) { com.therefore.logic.ui.screens.FreePlayScreen(false, { nav.popBackStack() }) { id, lvl -> play(id, Mode.FREE, lvl, fresh = true) } }
            composable(GameId.ONE_LINE.route) { com.therefore.logic.ui.screens.FreePlayScreen(true, { nav.popBackStack() }) { id, lvl -> play(id, Mode.FREE, lvl, fresh = true) } }
            composable(GameId.SOLVER.route) { com.therefore.logic.ui.screens.SolverScreen(gamesVm) { nav.popBackStack() } }
            composable(Routes.COURSE) { entry ->
                val id = entry.arguments?.getString("id") ?: return@composable
                CourseScreen(
                    id, progress,
                    resumeLabel = if (vm.hasGame(id, Mode.PRACTICE)) "Resume practice puzzle" else null,
                    onBack = { nav.popBackStack() },
                ) { action ->
                    when (action) {
                        CourseAction.Practice -> play(id, Mode.PRACTICE)
                        is CourseAction.Lesson -> nav.navigate(Routes.lesson(action.lessonId))
                        is CourseAction.FreePlay -> play(id, Mode.FREE, action.level, action.lessonId, fresh = true)
                        CourseAction.PracticeSet -> nav.navigate(Routes.lesson(Curriculum.practiceSetId(id, System.nanoTime() and 0xFFFFFFFFFFL)))
                    }
                }
            }
            composable(Routes.LESSON) { entry ->
                val id = entry.arguments?.getString("id") ?: return@composable
                val lessonVm: LessonViewModel = viewModel()
                LaunchedEffect(id) { lessonVm.open(id) }
                if (lessonVm.state.collectAsStateWithLifecycle().value?.lessonId != id) return@composable
                val courseId = Curriculum.lesson(id).first.id
                LessonPlayerScreen(
                    lessonVm, progress,
                    bookmarked = id in library.lessons,
                    onBookmark = { container.scope.launch { container.library.toggleLesson(id) } },
                    onClose = { nav.popBackStack() },
                    onNextLesson = { next -> nav.navigate(Routes.lesson(next)) { popUpTo(Routes.course(courseId)) } },
                    onFreePlay = { level -> play(courseId, Mode.FREE, level, id, fresh = true) },
                    onPracticeSet = {
                        nav.navigate(Routes.lesson(Curriculum.practiceSetId(courseId, System.nanoTime() and 0xFFFFFFFFFFL))) { popUpTo(Routes.course(courseId)) }
                    },
                )
            }
            // These screens redirect when their game is missing or finished, but only while they are the
            // screen on top. A screen that is animating away (e.g. results, after "Next puzzle" has
            // started a new game) must not act, or it would pop the new screen off the stack.
            composable(Routes.PLAY) { entry ->
                val s = game
                val onTop = { nav.currentBackStackEntry?.id == entry.id }
                if (s == null) { LaunchedEffect(Unit) { if (onTop()) nav.popBackStack() }; return@composable }
                LaunchedEffect(s.done) { if (s.done && onTop()) nav.navigate(Routes.RESULT) { popUpTo(Routes.PLAY) { inclusive = true } } }
                if (!s.done) PlayScreen(vm, s, onBack = { nav.popBackStack() })
            }
            composable(Routes.RESULT) { entry ->
                val s = game
                if (s?.result == null) { LaunchedEffect(Unit) { if (nav.currentBackStackEntry?.id == entry.id) nav.popBackStack() }; return@composable }
                val back = {
                    val realCourse = Curriculum.allCourses.any { it.id == s.courseId }
                    when {
                        s.isDaily -> nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true }; launchSingleTop = true }
                        realCourse -> nav.navigate(Routes.course(s.courseId)) { popUpTo(Routes.LEARN); launchSingleTop = true }
                        else -> nav.popBackStack()
                    }
                }
                val saved = com.therefore.logic.data.SavedProof(s.courseId, s.level, s.puzzle, 0L)
                ResultScreen(
                    s,
                    saved = library.proofs.any { it.key == saved.key },
                    onSave = { container.scope.launch { container.library.toggleProof(saved.copy(savedAt = System.currentTimeMillis())) } },
                    onBack = { back() },
                    onNext = {
                        play(s.courseId, s.mode, if (s.mode == Mode.FREE) s.level else null, s.lessonId, fresh = true,
                            date = s.date?.let(java.time.LocalDate::parse) ?: java.time.LocalDate.now())
                    },
                    onLesson = { back() },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings, progress,
                    onBack = { nav.popBackStack() },
                    onPlainText = { v -> container.scope.launch { container.settings.setPlainText(v) } },
                    onTheme = { v: ThemeMode -> container.scope.launch { container.settings.setTheme(v) } },
                    onAccent = { v -> container.scope.launch { container.settings.setAccent(v) } },
                    onTextSize = { v -> container.scope.launch { container.settings.setTextSize(v) } },
                    onStats = { nav.navigate(Routes.STATS) },
                    onRules = { nav.navigate(Routes.RULES) },
                    onExport = {
                        scope.launch {
                            val gameStats = container.games.stats.first()
                            val json = withContext(Dispatchers.Default) {
                                com.therefore.logic.data.Export.build(attempts, progress, library, gameStats, java.time.LocalDate.now())
                            }
                            com.therefore.logic.data.Export.share(
                                context, json,
                                "My Therefore progress: ${progress.totalSolved} proofs solved, ${progress.lessonsDone.size} lessons finished, ${progress.streak} day streak.",
                            )
                        }
                    },
                    onHaptics = { v -> container.scope.launch { container.settings.setHaptics(v) } },
                    onReminder = { on, at ->
                        container.scope.launch { container.settings.setReminder(on, at) }
                        if (on) Reminders.schedule(context, at) else Reminders.cancel(context)
                    },
                    onReset = { vm.resetAll(); container.scope.launch { container.games.reset(); container.library.reset() } },
                )
            }
        }
    }
}
