package com.profit.app

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as DateStyle
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.abs

/* ---------------- Onboarding ---------------- */
@Composable
fun Onboarding(store: Store) {
    val p = pal()
    var name by remember { mutableStateOf("Bharath") }
    var age by remember { mutableStateOf("21") }
    var height by remember { mutableStateOf("172") }
    var weight by remember { mutableStateOf("65") }
    var target by remember { mutableStateOf("70") }
    var sex by remember { mutableStateOf("male") }
    var goal by remember { mutableStateOf("gain") }
    var sample by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(p.bg).systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row { Display("PRO", 54); Display("-", 54, p.accent); Display("FIT", 54) }
        Mute("Train and live the new experience of exercising at home.")
        PCard {
            H2("Set up your profile")
            Field("Name", name, { name = it })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field("Age", age, { age = it }, Modifier.weight(1f), true)
                Field("Height (cm)", height, { height = it }, Modifier.weight(1f), true)
            }
            Mute("Sex (used in body fat and calorie formulas)", size = 12)
            Seg(listOf("male" to "Male", "female" to "Female"), sex) { sex = it }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field("Weight (kg)", weight, { weight = it }, Modifier.weight(1f), true)
                Field("Target (kg)", target, { target = it }, Modifier.weight(1f), true)
            }
            Mute("Goal", size = 12)
            ChipRow { GOALS.forEach { (k, v) -> PChip(v, goal == k) { goal = k } } }
            Row(Modifier.clickable { sample = !sample }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(sample, { sample = it }, colors = CheckboxDefaults.colors(checkedColor = p.accent))
                Body("Start with sample history so the charts have data")
            }
            PButton("Start training", {
                store.finishOnboarding(
                    name.trim(), age.toIntOrNull()?.coerceIn(12, 90) ?: 21, height.toFloatOrNull()?.coerceIn(120f, 230f) ?: 170f, sex,
                    weight.toFloatOrNull()?.coerceIn(30f, 250f) ?: 65f, target.toFloatOrNull()?.coerceIn(30f, 250f) ?: 70f, goal, sample
                )
            }, Modifier.fillMaxWidth())
            Mute("Everything stays on this device. Values above are examples from the project report, change them to yours.", size = 12)
        }
    }
}

val GOALS = linkedMapOf("lose" to "Lose weight", "gain" to "Gain weight", "muscle" to "Build muscle", "fit" to "Stay fit")

/* ---------------- Plan ---------------- */
@Composable
fun PlanScreen(store: Store, onStart: (String, String?) -> Unit) {
    val d = store.data; val p = pal()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var sel by remember { mutableStateOf(LocalDate.now()) }
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var pick by remember { mutableStateOf<String?>(null) }
    val selS = sel.toString()
    val lead = month.atDay(1).dayOfWeek.value - 1
    val days = month.lengthOfMonth()
    Screen {
        Column { Display("Plan"); Mute("Schedule workouts and to-dos, then tick them off.") }
        PCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton({ month = month.minusMonths(1) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous month", tint = p.fg) }
                H2(month.month.getDisplayName(DateStyle.FULL, Locale.getDefault()) + " " + month.year)
                IconButton({ month = month.plusMonths(1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month", tint = p.fg) }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Mute(it, size = 12) } }
            }
            val cells = lead + days
            val rows = (cells + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val n = r * 7 + c - lead + 1
                        if (n < 1 || n > days) { Spacer(Modifier.weight(1f).aspectRatio(1f)); continue }
                        val date = month.atDay(n); val ds = date.toString()
                        val hasT = d.tasks.any { it.d == ds }; val hasL = d.logs.any { it.d == ds }
                        val isSel = date == sel
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) p.accent else Color.Transparent)
                                .border(if (date == LocalDate.now() && !isSel) 1.5.dp else 0.dp, p.accent, RoundedCornerShape(12.dp))
                                .clickable { sel = date },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$n", color = if (isSel) Color.White else p.fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(6.dp)) {
                                    if (hasT) Box(Modifier.size(5.dp).background(if (isSel) Color.White else p.mute, CircleShape))
                                    if (hasL) Box(Modifier.size(5.dp).background(if (isSel) Color.White else p.good, CircleShape))
                                }
                            }
                        }
                    }
                }
            }
            Mute("Grey dot: planned. Green dot: workout done.", size = 12)
        }
        H2(if (sel == LocalDate.now()) "Today" else sel.dayOfWeek.getDisplayName(DateStyle.FULL, Locale.getDefault()) + " " + sel.dayOfMonth + " " + sel.month.getDisplayName(DateStyle.SHORT, Locale.getDefault()))
        val tasks = d.tasks.filter { it.d == selS }
        if (tasks.isEmpty()) Mute("No tasks for this day.")
        tasks.forEach { TaskRow(it, store, onStart, deletable = true) }
        d.logs.filter { it.d == selS }.forEach { l ->
            PCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.Check, null, tint = p.good)
                    Column { Body(workoutById(l.wid)?.name ?: "Workout", bold = true); Mute("Completed \u00b7 ${l.mins} min \u00b7 ${l.kcal} kcal", size = 12) }
                }
            }
        }
        PCard(Modifier.fillMaxWidth()) {
            H2("Add to this day")
            Mute("Workout (optional)", size = 12)
            ChipRow {
                PChip("Custom", pick == null) { pick = null }
                WORKOUTS.forEach { w -> PChip(w.name, pick == w.id) { pick = w.id } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field("Title", title, { title = it }, Modifier.weight(2f))
                Field("Time", time, { time = it }, Modifier.weight(1f))
            }
            PButton("Add", {
                val w = workoutById(pick)
                val t = title.trim().ifEmpty { w?.name ?: "" }
                if (t.isNotEmpty()) { store.addTask(selS, t, time.trim(), w?.id); title = ""; time = ""; pick = null }
            }, Modifier.fillMaxWidth(), icon = Icons.Filled.Add)
        }
    }
}

/* ---------------- Progress ---------------- */
@Composable
fun WeightChart(d: AppData) {
    val p = pal(); val tm = rememberTextMeasurer()
    val ws = d.weights.sortedBy { it.d }
    val target = d.user?.target ?: 70f
    if (ws.isEmpty()) { Mute("Log a weight to see your trend."); return }
    val vals = ws.map { it.w } + target
    val lo = floor(vals.min() - 1f)
    val hiR = ceil(vals.max() + 1f)
    val step = max(1f, ceil((hiR - lo) / 4f))
    val hi = lo + step * 4
    val small = TextStyle(color = p.mute, fontSize = 10.sp)
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val left = 34.dp.toPx(); val right = size.width - 12.dp.toPx(); val top = 14.dp.toPx(); val bottom = size.height - 24.dp.toPx()
        fun x(i: Int) = if (ws.size == 1) (left + right) / 2 else left + (right - left) * i / (ws.size - 1)
        fun y(v: Float) = top + (bottom - top) * (1 - (v - lo) / (hi - lo))
        for (k in 0..4) {
            val v = lo + step * k
            drawLine(p.line, Offset(left, y(v)), Offset(right, y(v)), 1.dp.toPx())
            val r = tm.measure(v.toInt().toString(), small)
            drawText(r, topLeft = Offset(left - 6.dp.toPx() - r.size.width, y(v) - r.size.height / 2f))
        }
        drawLine(p.amber, Offset(left, y(target)), Offset(right, y(target)), 1.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
        val tr = tm.measure("Target ${target} kg", TextStyle(color = p.amber, fontSize = 10.sp))
        drawText(tr, topLeft = Offset(right - tr.size.width, y(target) - tr.size.height - 2.dp.toPx()))
        if (ws.size > 1) {
            val path = Path(); val area = Path()
            ws.forEachIndexed { i, e -> if (i == 0) { path.moveTo(x(i), y(e.w)); area.moveTo(x(i), bottom); area.lineTo(x(i), y(e.w)) } else { path.lineTo(x(i), y(e.w)); area.lineTo(x(i), y(e.w)) } }
            area.lineTo(x(ws.size - 1), bottom); area.close()
            drawPath(area, p.accent.copy(alpha = 0.14f))
            drawPath(path, p.accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        val li = ws.size - 1; val last = ws[li]
        drawCircle(p.surface, 7.dp.toPx(), Offset(x(li), y(last.w))); drawCircle(p.accent, 5.dp.toPx(), Offset(x(li), y(last.w)))
        val lr = tm.measure("${last.w} kg", TextStyle(color = p.fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold))
        val ly = if (last.w >= target) y(last.w) + 10.dp.toPx() else y(last.w) - lr.size.height - 8.dp.toPx()
        drawText(lr, topLeft = Offset(min(x(li) - lr.size.width / 2f, size.width - lr.size.width), ly))
        val a = tm.measure(ws.first().d.takeLast(5), small); val b = tm.measure(last.d.takeLast(5), small)
        drawText(a, topLeft = Offset(left, size.height - a.size.height)); drawText(b, topLeft = Offset(right - b.size.width, size.height - b.size.height))
    }
}

@Composable
fun ProgressScreen(store: Store) {
    val d = store.data; val u = d.user ?: return; val p = pal()
    val w = curW(d); val bmi = w / ((u.heightCm / 100f) * (u.heightCm / 100f))
    val cat = if (bmi < 18.5f) "Underweight" else if (bmi < 25f) "Healthy" else if (bmi < 30f) "Overweight" else "Obese"
    val total = u.target - u.startW
    val pct = if (total == 0f) 1f else ((w - u.startW) / total).coerceIn(0f, 1f)
    val ws = weekStart()
    val mins = (0..6).map { minsOn(d, ws.plusDays(it.toLong()).toString()) }
    val mx = max(30, mins.max())
    val got = earnedIds(d)
    var wText by remember(w) { mutableStateOf("$w") }
    Screen {
        Column { Display("Progress"); Mute("Your trend, your week, your badges.") }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox("BMI", "%.1f".format(bmi), cat, Modifier.weight(1f))
            StatBox("Workouts", "${d.logs.size}", "${d.logs.sumOf { it.mins }} min, ${d.logs.sumOf { it.kcal }} kcal", Modifier.weight(1f))
        }
        PCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { H2("Weight"); Mute("%.1f kg to target".format(abs(u.target - w)), size = 12) }
            WeightChart(d)
            LinearProgressIndicator({ pct }, Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = p.accent, trackColor = p.surface2)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                Field("Log today's weight (kg)", wText, { wText = it }, Modifier.weight(1f), true)
                PButton("Save", { wText.toFloatOrNull()?.takeIf { it in 30f..250f }?.let { store.logWeight(it) } })
            }
        }
        PCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { H2("This week"); Mute("${mins.sum()} min", size = 12) }
            Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                mins.forEachIndexed { i, m ->
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Text(if (m > 0) "$m" else "", color = p.fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Box(Modifier.width(24.dp).height(max(3f, m / mx.toFloat() * 84f).dp).clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)).background(if (m > 0) p.accent else p.surface2))
                        Spacer(Modifier.height(4.dp))
                        Mute(listOf("M", "T", "W", "T", "F", "S", "S")[i], size = 11)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { H2("Badges"); Mute("${got.size} of ${BADGES.size}", size = 12) }
        BADGES.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { b ->
                    val on = b.id in got
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(14.dp)).padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, null, Modifier.size(28.dp), tint = if (on) p.amber else p.mute.copy(alpha = 0.5f))
                        Text(b.name, color = if (on) p.fg else p.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, lineHeight = 14.sp)
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/* ---------------- Profile ---------------- */
@Composable
fun NavRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    val p = pal()
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = p.accent); Body(text, Modifier.weight(1f)); Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = p.mute)
    }
}

@Composable
fun ProfileScreen(store: Store, onSub: (String) -> Unit, askNotif: () -> Unit) {
    val d = store.data; val u = d.user ?: return; val p = pal(); val ctx = LocalContext.current
    var sure by remember { mutableStateOf(false) }
    Screen {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(84.dp).clip(CircleShape).background(p.accent), contentAlignment = Alignment.Center) { Display(u.name.take(1).uppercase(), 36, Color.White) }
            Display("${u.name}, ${u.age}", 32)
            Text(GOALS[u.goal] ?: "", color = p.accent, fontWeight = FontWeight.SemiBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Start", "${u.startW}", "kg", Modifier.weight(1f)); StatBox("Now", "${curW(d)}", "kg", Modifier.weight(1f)); StatBox("Target", "${u.target}", "kg", Modifier.weight(1f))
        }
        Column(Modifier.clip(RoundedCornerShape(16.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(16.dp))) {
            NavRow(Icons.Filled.Edit, "Edit profile") { onSub("edit") }; HorizontalDivider(color = p.line)
            NavRow(Icons.Filled.Calculate, "Calculators") { onSub("tools") }; HorizontalDivider(color = p.line)
            NavRow(Icons.Filled.Shield, "Safety guidelines") { onSub("guides") }
        }
        PCard(Modifier.fillMaxWidth()) {
            Mute("Weekly goal: workout days", size = 12)
            Seg((2..6).map { "$it" to "$it" }, "${d.weekGoal}") { n -> store.update { it.copy(weekGoal = n.toInt()) } }
            Mute("Daily step goal", size = 12)
            Seg(listOf(6000, 8000, 10000).map { "$it" to "%,d".format(it) }, "${d.stepGoal}") { n -> store.update { it.copy(stepGoal = n.toInt()) } }
            Mute("Appearance", size = 12)
            Seg(listOf("auto" to "Auto", "dark" to "Dark", "light" to "Light"), d.theme) { t -> store.update { it.copy(theme = t) } }
        }
        PCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Body("Daily workout reminder", bold = true); Mute("A notification at %02d:00".format(d.reminderHour), size = 12) }
                Switch(d.reminderOn, { on ->
                    store.update { it.copy(reminderOn = on) }
                    if (on) { askNotif(); Reminders.schedule(ctx, d.reminderHour) } else Reminders.cancel(ctx)
                }, colors = SwitchDefaults.colors(checkedTrackColor = p.accent))
            }
            if (d.reminderOn) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton({ val h = (d.reminderHour + 23) % 24; store.update { it.copy(reminderHour = h) }; Reminders.schedule(ctx, h) }) { Text("\u2212 1 hour") }
                OutlinedButton({ val h = (d.reminderHour + 1) % 24; store.update { it.copy(reminderHour = h) }; Reminders.schedule(ctx, h) }) { Text("+ 1 hour") }
            }
        }
        Column(Modifier.clip(RoundedCornerShape(16.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(16.dp))) {
            if (d.sample) { NavRow(Icons.Filled.Delete, "Clear sample history") { store.clearSample() }; HorizontalDivider(color = p.line) }
            NavRow(Icons.Filled.Close, if (sure) "Tap again to erase everything" else "Reset all data and sign out") {
                if (sure) { Reminders.cancel(ctx); store.resetAll(); sure = false } else sure = true
            }
        }
        Mute("Pro-Fit gives general fitness information, not medical advice. Data stays on this device.", size = 12, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun BackHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = pal().fg) }
        Display(title, 30)
    }
}

@Composable
fun EditProfileScreen(store: Store, onBack: () -> Unit) {
    val u = store.data.user ?: return
    var name by remember { mutableStateOf(u.name) }
    var age by remember { mutableStateOf("${u.age}") }
    var height by remember { mutableStateOf("${u.heightCm}") }
    var target by remember { mutableStateOf("${u.target}") }
    var sex by remember { mutableStateOf(u.sex) }
    var goal by remember { mutableStateOf(u.goal) }
    Screen {
        BackHeader("Edit profile", onBack)
        PCard(Modifier.fillMaxWidth()) {
            Field("Name", name, { name = it })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field("Age", age, { age = it }, Modifier.weight(1f), true); Field("Height (cm)", height, { height = it }, Modifier.weight(1f), true)
            }
            Seg(listOf("male" to "Male", "female" to "Female"), sex) { sex = it }
            Field("Target weight (kg)", target, { target = it }, number = true)
            ChipRow { GOALS.forEach { (k, v) -> PChip(v, goal == k) { goal = k } } }
            PButton("Save changes", {
                store.saveProfile(name.trim(), age.toIntOrNull()?.coerceIn(12, 90) ?: u.age, height.toFloatOrNull()?.coerceIn(120f, 230f) ?: u.heightCm,
                    sex, target.toFloatOrNull()?.coerceIn(30f, 250f) ?: u.target, goal)
                onBack()
            }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun GuidesScreen(onBack: () -> Unit) {
    val p = pal()
    Screen {
        BackHeader("Safety guidelines", onBack)
        Mute("Short rules for exercise and yoga that help you avoid injury.")
        GUIDES.forEachIndexed { i, g ->
            var open by remember { mutableStateOf(i == 0) }
            PCard(Modifier.fillMaxWidth(), onClick = { open = !open }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Body(g.title, bold = true); Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = p.mute)
                }
                if (open) g.tips.forEach { Mute("\u2022  $it", size = 13) }
            }
        }
        Mute("If you have a medical condition, are pregnant or have not exercised in a long time, check with a doctor before starting.", size = 12)
    }
}

/* ---------------- Calculators ---------------- */
@Composable
fun ToolsScreen(store: Store, kind: String?, onKind: (String?) -> Unit, onBack: () -> Unit) {
    val d = store.data; val u = d.user ?: return; val p = pal()
    if (kind == null) {
        Screen { BackHeader("Calculators", onBack); ToolsGrid { onKind(it) }; Mute("Estimates only. Use them as a guide, not a diagnosis.", size = 12) }
        return
    }
    val names = mapOf("bf" to "Body fat percentage", "cal" to "Daily calories", "ideal" to "Ideal weight", "rope" to "Jump rope", "rm" to "One-rep max")
    var sex by remember(kind) { mutableStateOf(u.sex) }
    var h by remember(kind) { mutableStateOf("${u.heightCm}") }
    var neck by remember(kind) { mutableStateOf("36") }
    var waist by remember(kind) { mutableStateOf("80") }
    var hip by remember(kind) { mutableStateOf("95") }
    var age by remember(kind) { mutableStateOf("${u.age}") }
    var wt by remember(kind) { mutableStateOf("${curW(d)}") }
    var act by remember(kind) { mutableStateOf("1.55") }
    var adj by remember(kind) { mutableStateOf(if (u.goal == "lose") "-500" else if (u.goal == "fit") "0" else "300") }
    var minutes by remember(kind) { mutableStateOf("10") }
    var pace by remember(kind) { mutableStateOf("mod") }
    var lift by remember(kind) { mutableStateOf("60") }
    var reps by remember(kind) { mutableStateOf("8") }
    var res by remember(kind) { mutableStateOf<CalcResult?>(null) }
    var err by remember(kind) { mutableStateOf<String?>(null) }
    fun f(s: String) = s.toFloatOrNull() ?: 0f
    Screen {
        BackHeader(names[kind] ?: "", { onKind(null) })
        PCard(Modifier.fillMaxWidth()) {
            if (kind in listOf("bf", "cal", "ideal")) Seg(listOf("male" to "Male", "female" to "Female"), sex) { sex = it }
            when (kind) {
                "bf" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Field("Height (cm)", h, { h = it }, Modifier.weight(1f), true); Field("Neck (cm)", neck, { neck = it }, Modifier.weight(1f), true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Field("Waist (cm)", waist, { waist = it }, Modifier.weight(1f), true)
                        if (sex == "female") Field("Hip (cm)", hip, { hip = it }, Modifier.weight(1f), true) else Spacer(Modifier.weight(1f))
                    }
                }
                "cal" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Field("Age", age, { age = it }, Modifier.weight(1f), true); Field("Height", h, { h = it }, Modifier.weight(1f), true); Field("Weight", wt, { wt = it }, Modifier.weight(1f), true)
                    }
                    Mute("Activity level", size = 12)
                    ChipRow { listOf("1.2" to "Sedentary", "1.375" to "Light", "1.55" to "Moderate", "1.725" to "Hard").forEach { (k, v) -> PChip(v, act == k) { act = k } } }
                    Mute("Goal", size = 12)
                    ChipRow { listOf("-500" to "Lose 0.5 kg/week", "0" to "Maintain", "300" to "Gain slowly").forEach { (k, v) -> PChip(v, adj == k) { adj = k } } }
                }
                "ideal" -> Field("Height (cm)", h, { h = it }, number = true)
                "rope" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Field("Minutes", minutes, { minutes = it }, Modifier.weight(1f), true); Field("Weight (kg)", wt, { wt = it }, Modifier.weight(1f), true) }
                    Seg(listOf("slow" to "Slow", "mod" to "Moderate", "fast" to "Fast"), pace) { pace = it }
                }
                "rm" -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Field("Weight lifted (kg)", lift, { lift = it }, Modifier.weight(1f), true); Field("Reps (1 to 12)", reps, { reps = it }, Modifier.weight(1f), true) }
            }
            PButton("Calculate", {
                err = null; res = null
                val male = sex == "male"
                val r: CalcResult? = when (kind) {
                    "bf" -> Calc.bodyFat(male, f(h), f(neck), f(waist), f(hip), curW(d))
                    "cal" -> Calc.calories(male, f(age).toInt(), f(h), f(wt), f(act), f(adj).toInt())
                    "ideal" -> Calc.idealWeight(male, f(h))
                    "rope" -> Calc.jumpRope(f(minutes), f(wt), pace)
                    else -> Calc.oneRepMax(f(lift), f(reps).toInt())
                }
                if (r == null) err = "Check your measurements and try again." else { res = r; store.markCalcUsed() }
            }, Modifier.fillMaxWidth())
        }
        err?.let { PCard(Modifier.fillMaxWidth()) { Body(it) } }
        res?.let { r ->
            PCard(Modifier.fillMaxWidth()) {
                Display(r.big, 44, p.fg)
                r.tag?.let { Text(it, color = p.accent, fontWeight = FontWeight.SemiBold) }
                r.rows.forEach { (k, v) -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Mute(k); Body(v, bold = true) } }
                Mute(r.note, size = 12)
            }
        }
    }
}
