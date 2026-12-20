package com.profit.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun TaskRow(t: Task, store: Store, onStart: (String, String?) -> Unit, deletable: Boolean = false) {
    val p = pal(); val w = workoutById(t.wid)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(p.surface)
            .border(1.dp, p.line, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CheckCircle(t.done) { store.toggleTask(t.id) }
        Column(Modifier.weight(1f)) {
            Body(t.t, bold = true, color = if (t.done) p.mute else p.fg)
            Mute((if (t.time.isNotBlank()) t.time + " \u00b7 " else "") + (if (w != null) "${w.type} \u00b7 ${minsOf(w)} min" else "Task"), size = 12)
        }
        if (w != null && !t.done) {
            Button({ onStart(w.id, t.id) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White)) {
                Icon(Icons.Filled.PlayArrow, null, Modifier.size(16.dp)); Text("Start", fontSize = 13.sp)
            }
        }
        if (deletable) IconButton({ store.deleteTask(t.id) }) { Icon(Icons.Filled.Delete, "Delete task", tint = p.mute) }
    }
}

@Composable
fun ToolsGrid(onTool: (String) -> Unit) {
    val p = pal()
    val items = listOf(
        Triple("bf", "Body fat", Icons.Filled.MonitorWeight), Triple("cal", "Calories", Icons.Filled.LocalFireDepartment),
        Triple("ideal", "Ideal weight", Icons.Filled.Person), Triple("rope", "Jump rope", Icons.Filled.Timer),
        Triple("rm", "1RM", Icons.Filled.FitnessCenter)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (k, name, icon) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(16.dp))
                            .clickable { onTool(k) }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) { Icon(icon, null, Modifier.size(30.dp), tint = p.accent); Display(name, 20) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun HomeScreen(store: Store, steps: Int, onOpen: (String) -> Unit, onGo: (Int) -> Unit, onTool: (String) -> Unit, onStart: (String, String?) -> Unit) {
    val d = store.data; val u = d.user ?: return; val p = pal(); val day = today()
    val ws = weekStart(); val wc = weekCount(d, ws); val st = streakOf(d)
    val weekMin = (0..6).sumOf { minsOn(d, ws.plusDays(it.toLong()).toString()) }
    val tasks = d.tasks.filter { it.d == day }
    val hour = LocalTime.now().hour
    val greet = if (hour < 12) "Good morning" else if (hour < 17) "Good afternoon" else "Good evening"
    val wat = d.water[day] ?: 0
    val rec = (WORKOUTS.filter {
        when (u.goal) { "lose" -> it.type == "HIIT" || it.type == "Cardio"; "fit" -> true; else -> it.type == "Strength" }
    } + WORKOUTS).distinct().take(6)
    Screen {
        Column { Mute("$greet,"); Display(u.name, 34, p.accent) }
        if (d.sample) PCard { Mute("Showing sample history. Clear it any time in Profile.", size = 13) }
        PCard {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Ring(wc / d.weekGoal.toFloat(), 100.dp, 10.dp, p.accent) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Display("$wc/${d.weekGoal}", 28); Mute("days", size = 11) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalFireDepartment, null, tint = p.amber); Spacer(Modifier.width(4.dp)); Display("$st day streak", 22, p.amber)
                    }
                    Mute(if (st > 0) "Keep it going. A small step every day leads to big achievements over time." else "Today's effort makes you who you'll be tomorrow. Start a streak with any workout.", size = 13)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Today", "${kcalOn(d, day)}", "kcal burned", Modifier.weight(1f))
            StatBox("This week", "$weekMin", "minutes", Modifier.weight(1f))
            StatBox("Weight", "${curW(d)}", "kg, target ${u.target}", Modifier.weight(1f))
        }
        PCard {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Ring(steps / d.stepGoal.toFloat(), 76.dp, 8.dp, p.good) { Icon(Icons.Filled.DirectionsWalk, null, tint = p.good) }
                Column {
                    H2("Steps"); Display("%,d".format(steps), 28); Mute("Goal %,d".format(d.stepGoal), size = 12)
                }
            }
            if (steps == 0) Mute("Counts steps from your phone's sensor while Pro-Fit is installed. Allow Physical activity in Settings if this stays at 0.", size = 12)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            H2("Today's plan"); TextButton({ onGo(2) }) { Text("Open calendar", color = p.accent) }
        }
        if (tasks.isEmpty()) {
            PCard { Body("Nothing planned yet", bold = true); Mute("Pick a workout and add it to today."); PButton("Browse workouts", { onGo(1) }, ghost = true) }
        } else tasks.take(3).forEach { TaskRow(it, store, onStart) }
        PCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { H2("Water"); Mute("$wat of 8 glasses") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 1..8) {
                    Box(
                        Modifier.weight(1f).aspectRatio(0.75f).clip(RoundedCornerShape(10.dp))
                            .background(if (i <= wat) p.water.copy(alpha = 0.3f) else p.surface2)
                            .clickable { store.setWater(if (wat == i) i - 1 else i) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.WaterDrop, "Glass $i", Modifier.size(18.dp), tint = if (i <= wat) p.water else p.mute) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            H2("Recommended"); TextButton({ onGo(1) }) { Text("See all", color = p.accent) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rec.forEach { w -> WorkoutCard(w, w.id in d.fav, { store.toggleFav(w.id) }, { onOpen(w.id) }, Modifier.width(260.dp)) }
        }
        H2("Calculators")
        ToolsGrid(onTool)
        Mute("Today's effort makes you who you'll be tomorrow. Give it your best.", size = 12, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun WorkoutsScreen(store: Store, onOpen: (String) -> Unit) {
    val d = store.data; val p = pal()
    var q by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("All") }
    val list = WORKOUTS.filter {
        (type == "All" || (type == "Saved" && it.id in d.fav) || it.type == type) &&
            (q.isBlank() || "${it.name} ${it.type} ${it.muscles} ${it.level}".contains(q.trim(), ignoreCase = true))
    }
    Screen {
        Column { Display("Workouts"); Mute("Guided sessions with timers, no equipment needed.") }
        Field("Search name, muscle or level", q, { q = it })
        ChipRow { listOf("All", "Saved") .plus(TYPES).forEach { PChip(it, type == it) { type = it } } }
        if (list.isEmpty()) PCard { Body("No workouts match", bold = true); Mute("Try another word or clear the filter.") }
        list.forEach { w -> WorkoutCard(w, w.id in d.fav, { store.toggleFav(w.id) }, { onOpen(w.id) }, Modifier.fillMaxWidth()) }
        H2("Muscle focus")
        ChipRow { listOf("Back", "Chest", "Legs", "Core", "Arms", "Cardio").forEach { m -> PChip(m, q.equals(m, true)) { q = if (q.equals(m, true)) "" else m } } }
    }
}

@Composable
fun DetailScreen(w: Workout, store: Store, onClose: () -> Unit, onStart: () -> Unit) {
    val p = pal(); val h = typeHue(w.type); val d = store.data
    val sets = seqOf(w).count { !it.rest }
    var added by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(p.bg).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = p.fg) }
            Spacer(Modifier.weight(1f))
            IconButton({ store.toggleFav(w.id) }) {
                Icon(if (w.id in d.fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Save", tint = p.accent)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color.hsv(h, 0.65f, 0.52f), Color.hsv((h + 20f) % 360f, 0.6f, 0.2f)))).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("${w.type.uppercase()} \u00b7 ${w.level.uppercase()}", color = Color(0xCCFFFFFF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                Display(w.name, 34, Color.White)
                Text(w.blurb, color = Color(0xE6FFFFFF), fontSize = 14.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Time", "${minsOf(w)}", "min", Modifier.weight(1f))
                StatBox("Sets", "$sets", "total", Modifier.weight(1f))
                StatBox("Burn", "~${(minsOf(w) * typeRate(w.type) * curW(d) / 70f).toInt()}", "kcal", Modifier.weight(1f))
            }
            Column(Modifier.clip(RoundedCornerShape(16.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(16.dp))) {
                w.steps.forEach { s ->
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Body(s.name, bold = true); Mute(s.tip, size = 12) }
                        Spacer(Modifier.width(8.dp))
                        Text("${s.sets} \u00d7 " + (if (s.timed) "${s.v}s" else "${s.v} reps"), color = p.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = p.line)
                }
            }
            PCard {
                Body("Stay injury-free", bold = true)
                guideFor(w.type).tips.take(3).forEach { Mute("\u2022  $it", size = 13) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PButton(if (added) "Added" else "Add to today", {
                if (!added) { store.addTask(today(), w.name, "", w.id); added = true }
            }, Modifier.weight(1f), ghost = true, icon = Icons.Filled.CalendarMonth)
            PButton("Start", onStart, Modifier.weight(1f), icon = Icons.Filled.PlayArrow)
        }
    }
}

@Composable
fun PlayerScreen(w: Workout, store: Store, taskId: String?, onExit: () -> Unit) {
    val p = pal(); val seq = remember(w.id) { seqOf(w) }
    var i by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(if (seq[0].timed) seq[0].v else 0) }
    var left by remember { mutableIntStateOf(total) }
    var paused by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf<Summary?>(null) }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    DisposableEffect(Unit) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } }

    fun finish() {
        if (summary != null) return
        if (elapsed < 15) { onExit(); return }
        summary = store.logWorkout(w, elapsed, taskId)
    }
    fun go(n: Int) {
        if (n >= seq.size) { finish(); return }
        if (n < 0) return
        i = n; total = if (seq[n].timed) seq[n].v else 0; left = total
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (!paused && !confirm && summary == null) {
                elapsed++
                if (seq[i].timed) { left--; if (left <= 0) go(i + 1) }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(p.bg).systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        val s = summary
        if (s != null) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.CheckCircle, null, Modifier.size(64.dp), tint = p.good)
                Display("Workout complete", 36, align = TextAlign.Center)
                Mute(w.name)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox("Time", "${s.mins}", "min", Modifier.weight(1f))
                    StatBox("Burned", "${s.kcal}", "kcal", Modifier.weight(1f))
                    StatBox("Streak", "${streakOf(store.data)}", "days", Modifier.weight(1f))
                }
                if (s.newBadges.isNotEmpty()) PCard(Modifier.fillMaxWidth()) {
                    Mute("NEW BADGE" + if (s.newBadges.size > 1) "S" else "", size = 11)
                    s.newBadges.forEach { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.EmojiEvents, null, tint = p.amber); Spacer(Modifier.width(8.dp)); Body(it, bold = true) } }
                }
            }
            PButton("Done", onExit, Modifier.fillMaxWidth())
            return@Column
        }
        val cur = seq[i]
        val work = seq.filter { !it.rest }
        val doneWork = seq.take(i).count { !it.rest }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton({ confirm = true }) { Icon(Icons.Filled.Close, "End workout", tint = p.fg) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Body(w.name, bold = true); Mute("$doneWork of ${work.size} sets", size = 12) }
            Spacer(Modifier.size(48.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            work.indices.forEach { k -> Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(if (k < doneWork) p.accent else p.surface2)) }
        }
        if (confirm) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
                Display("End workout?", 34)
                Mute("${elapsed / 60} min ${elapsed % 60} s done so far.")
                PButton("Finish and save", { confirm = false; finish() }, Modifier.fillMaxWidth())
                PButton("Keep going", { confirm = false }, Modifier.fillMaxWidth(), ghost = true)
                PButton("Discard", onExit, Modifier.fillMaxWidth(), ghost = true)
            }
        } else {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
                if (cur.rest) {
                    Mute("REST", size = 12)
                    Ring(if (total > 0) left / total.toFloat() else 0f, 180.dp, 12.dp, p.good) { Display("$left", 80) }
                    Mute("UP NEXT", size = 12); Display(cur.next, 26, align = TextAlign.Center)
                    PButton("+10 seconds", { left += 10; total += 10 }, ghost = true)
                } else {
                    Mute("SET ${cur.set} OF ${cur.sets}", size = 12)
                    Display(cur.name, 38, align = TextAlign.Center)
                    if (cur.timed) Ring(if (total > 0) left / total.toFloat() else 0f, 190.dp, 12.dp, p.accent) { Display("$left", 84) }
                    else {
                        Display("${cur.v}", 84); Mute("reps")
                        PButton("Set done", { go(i + 1) }, icon = Icons.Filled.Check)
                    }
                    Mute(cur.tip, align = TextAlign.Center)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ go(i - 1) }, Modifier.background(p.surface2, CircleShape)) { Icon(Icons.Filled.SkipPrevious, "Previous", tint = p.fg) }
                PButton(if (paused) "Resume" else "Pause", { paused = !paused }, Modifier.weight(1f), icon = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause)
                IconButton({ go(i + 1) }, Modifier.background(p.surface2, CircleShape)) { Icon(Icons.Filled.SkipNext, "Skip", tint = p.fg) }
            }
        }
    }
}
