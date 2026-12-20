package com.profit.app

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.max
import kotlin.math.roundToInt

@Serializable
data class User(
    val name: String, val age: Int, val heightCm: Float, val sex: String,
    val target: Float, val goal: String, val startW: Float
)

@Serializable
data class WorkoutLog(val d: String, val wid: String, val mins: Int, val kcal: Int)

@Serializable
data class WeightEntry(val d: String, val w: Float)

@Serializable
data class Task(
    val id: String, val d: String, val t: String,
    val time: String = "", val wid: String? = null, val done: Boolean = false
)

@Serializable
data class AppData(
    val user: User? = null,
    val logs: List<WorkoutLog> = emptyList(),
    val weights: List<WeightEntry> = emptyList(),
    val water: Map<String, Int> = emptyMap(),
    val tasks: List<Task> = emptyList(),
    val fav: List<String> = emptyList(),
    val theme: String = "auto",
    val weekGoal: Int = 4,
    val stepGoal: Int = 8000,
    val sample: Boolean = false,
    val calcUsed: Boolean = false,
    val reminderOn: Boolean = false,
    val reminderHour: Int = 18,
    val stepBase: Map<String, Float> = emptyMap()
)

class Step(val name: String, val timed: Boolean, val v: Int, val sets: Int, val tip: String)
class Workout(
    val id: String, val name: String, val type: String, val level: String,
    val muscles: String, val blurb: String, val steps: List<Step>, val rest: Int = 20
)
class Item(
    val name: String, val timed: Boolean, val v: Int, val set: Int, val sets: Int,
    val tip: String, val rest: Boolean = false, val next: String = ""
)
class Summary(val mins: Int, val kcal: Int, val newBadges: List<String>)
class BadgeDef(val id: String, val name: String, val test: (AppData) -> Boolean)

private fun timedStep(n: String, v: Int, s: Int, tip: String) = Step(n, true, v, s, tip)
private fun repStep(n: String, v: Int, s: Int, tip: String) = Step(n, false, v, s, tip)

val WORKOUTS: List<Workout> = listOf(
    Workout("w1", "Raise Your Heart Rate", "Cardio", "Beginner", "Cardio, Legs",
        "A low-impact warm start that lifts your pulse without equipment.", listOf(
            timedStep("March in place", 45, 2, "Swing your arms and keep your chest tall."),
            timedStep("Jumping jacks", 40, 3, "Land softly on the balls of your feet."),
            timedStep("High knees", 30, 3, "Drive knees to hip height and stay light."),
            timedStep("Butt kicks", 30, 2, "Heels to glutes, core braced."),
            timedStep("Shadow boxing", 45, 2, "Stay on your toes and rotate through the hips."))),
    Workout("w2", "Push Pull Legs", "Strength", "Intermediate", "Chest, Back, Legs",
        "One session that hits pushing, pulling and legs with bodyweight and a loaded bag.", listOf(
            repStep("Push-ups", 12, 3, "Body in one line from head to heels."),
            repStep("Bent-over rows", 12, 3, "Use a backpack or dumbbells. Flat back, pull to the hip."),
            repStep("Bodyweight squats", 15, 3, "Knees track over toes, sit back and down."),
            repStep("Reverse lunges", 10, 3, "Step back, front knee over the ankle."),
            timedStep("Superman hold", 30, 3, "Lift chest and legs together, breathe steadily."))),
    Workout("w3", "Full Body Burn", "HIIT", "Intermediate", "Full body",
        "Short hard intervals for a big calorie burn.", listOf(
            timedStep("Burpees", 40, 3, "Keep the pace you can hold for all 40 seconds."),
            timedStep("Mountain climbers", 40, 3, "Hips low, hands under shoulders."),
            timedStep("Squat jumps", 40, 3, "Soft landing, reset between jumps."),
            timedStep("Plank", 45, 2, "Squeeze glutes and abs, do not sag."))),
    Workout("w4", "Flexibility and Balance of Power", "Yoga", "Beginner", "Core, Hips, Legs",
        "Slow standing and floor poses that build balance and range of motion.", listOf(
            timedStep("Mountain pose", 30, 1, "Stand tall, ground through all four corners of the feet."),
            timedStep("Sun salutation", 60, 3, "Move with your breath, one breath per movement."),
            timedStep("Warrior II (each side)", 40, 2, "Front knee over ankle, shoulders stacked over hips."),
            timedStep("Tree pose", 30, 2, "Foot on calf or thigh, never on the knee."),
            timedStep("Child's pose", 60, 1, "Let the back soften and breathe into the ribs."))),
    Workout("w5", "Morning Flow", "Yoga", "Beginner", "Back, Hips",
        "Fifteen gentle minutes to wake up your spine.", listOf(
            timedStep("Cat-cow", 45, 2, "Match each movement to an inhale or exhale."),
            timedStep("Downward dog", 40, 3, "Bend the knees if hamstrings are tight."),
            timedStep("Low lunge", 40, 2, "Keep the front knee behind the toes."),
            timedStep("Seated twist", 30, 2, "Lengthen first, then rotate."))),
    Workout("w6", "Core Crusher", "Strength", "Beginner", "Core",
        "Abs, obliques and lower back with controlled reps.", listOf(
            timedStep("Plank", 40, 3, "Elbows under shoulders, neutral neck."),
            repStep("Crunches", 15, 3, "Lift with the abs, do not pull on the neck."),
            repStep("Leg raises", 12, 3, "Press the lower back into the floor."),
            repStep("Russian twists", 20, 2, "Rotate the ribcage, not just the arms."),
            repStep("Dead bug", 10, 2, "Move slowly and keep the back flat."))),
    Workout("w7", "Upper Body Builder", "Strength", "Intermediate", "Chest, Arms, Back",
        "Chest, shoulders and arms using bodyweight and light weights.", listOf(
            repStep("Push-ups", 12, 4, "Elbows about 45 degrees from the body."),
            repStep("Pike push-ups", 8, 3, "Hips high, head moves between the hands."),
            repStep("Chair dips", 12, 3, "Keep shoulders down and away from the ears."),
            repStep("Bicep curls", 12, 3, "Elbows pinned to the sides."),
            timedStep("Plank shoulder taps", 30, 3, "Keep hips still as you tap."))),
    Workout("w8", "Leg Day Essentials", "Strength", "Intermediate", "Legs, Glutes",
        "The basics for strong quads, glutes and calves.", listOf(
            repStep("Squats", 15, 4, "Chest up, push the floor away."),
            repStep("Walking lunges", 10, 3, "Long stride, upright torso."),
            repStep("Glute bridge", 15, 3, "Squeeze at the top for one second."),
            repStep("Calf raises", 20, 3, "Full range, slow on the way down."),
            timedStep("Wall sit", 40, 2, "Thighs parallel to the floor."))),
    Workout("w9", "Jump Rope Intervals", "Cardio", "Intermediate", "Calves, Cardio",
        "Rope rounds with active recovery hops.", listOf(
            timedStep("Jump rope", 60, 4, "Small jumps, wrists do the turning."),
            timedStep("Boxer step", 30, 3, "Shift weight side to side, stay on the toes."),
            timedStep("Side-to-side hops", 30, 3, "Light feet, quick ground contact."))),
    Workout("w10", "Desk Stretch Reset", "Stretch", "Beginner", "Neck, Back, Hips",
        "Ten minutes to undo a long day of sitting.", listOf(
            timedStep("Neck rolls", 30, 2, "Slow circles, no forcing."),
            timedStep("Chest opener", 30, 2, "Hands behind you, lift the chest."),
            timedStep("Seated hip stretch", 30, 2, "Cross ankle over knee, hinge forward."),
            timedStep("Standing forward fold", 40, 1, "Soft knees, let the head hang."),
            timedStep("Cat-cow", 30, 1, "Move with the breath."))),
    Workout("w11", "Tabata Ten", "HIIT", "Advanced", "Full body",
        "Twenty seconds hard, ten easy. Three moves, four rounds each.", listOf(
            timedStep("Jump squats", 20, 4, "All out for 20 seconds."),
            timedStep("Push-ups", 20, 4, "Fast but with full range."),
            timedStep("Mountain climbers", 20, 4, "Drive the knees, keep the hips level.")), rest = 10)
)

val TYPES = listOf("Cardio", "Strength", "HIIT", "Yoga", "Stretch")
fun typeHue(t: String): Float = when (t) {
    "Cardio" -> 350f; "Strength" -> 215f; "HIIT" -> 24f; "Yoga" -> 165f; else -> 275f
}
fun typeRate(t: String): Float = when (t) {
    "Cardio" -> 9f; "Strength" -> 6f; "HIIT" -> 11f; "Yoga" -> 3.5f; else -> 2.5f
}

fun workoutById(id: String?): Workout? = WORKOUTS.firstOrNull { it.id == id }

fun seqOf(w: Workout): List<Item> {
    val out = ArrayList<Item>()
    for (s in w.steps) for (k in 1..s.sets) {
        out.add(Item(s.name, s.timed, s.v, k, s.sets, s.tip))
        out.add(Item("Rest", true, w.rest, 0, 0, "", true))
    }
    if (out.isNotEmpty()) out.removeAt(out.size - 1)
    for (i in out.indices) {
        if (out[i].rest) {
            val n = out[i + 1]
            out[i] = Item("Rest", true, out[i].v, 0, 0, "", true, "${n.name} \u00b7 set ${n.set} of ${n.sets}")
        }
    }
    return out
}

fun minsOf(w: Workout): Int {
    var s = 0
    for (x in seqOf(w)) s += if (x.timed) x.v else x.v * 3
    return max(5, (s / 60f).roundToInt())
}

class Guide(val title: String, val tips: List<String>)
val GUIDES = listOf(
    Guide("Before every session", listOf(
        "Warm up for 3 to 5 minutes with easy movement before anything intense.",
        "Drink water, and wear shoes with grip on a flat, clear floor.",
        "Stop if you feel sharp pain, dizziness or chest tightness.")),
    Guide("Strength exercises", listOf(
        "Control the lowering phase. Rushing it is where most strains happen.",
        "Keep the spine neutral on rows, squats and lunges.",
        "Breathe out on the effort and do not hold your breath.",
        "Add reps or weight gradually, about 5 to 10 percent per week.")),
    Guide("Cardio and jump rope", listOf(
        "Land softly on the balls of the feet and let the knees bend.",
        "Use a rope that reaches your armpits when you stand on its middle.",
        "Build up in short rounds and rest between them.")),
    Guide("HIIT", listOf(
        "Quality beats speed. Cut the pace before form falls apart.",
        "Allow a day of rest or light movement between hard sessions.",
        "Skip high-impact moves if you have knee or ankle pain.")),
    Guide("Yoga", listOf(
        "Never push into pain. A stretch should feel like gentle tension.",
        "Bend the knees to protect the lower back in forward folds.",
        "Keep the weight off the knee joint in balance and lunge poses.")),
    Guide("Cool down", listOf(
        "Spend 3 to 5 minutes walking and stretching after you finish.",
        "Rehydrate and eat protein and carbohydrate within about two hours.",
        "Sleep is when muscle repairs, so protect it."))
)
fun guideFor(type: String): Guide = when (type) {
    "Strength" -> GUIDES[1]; "Cardio" -> GUIDES[2]; "HIIT" -> GUIDES[3]; "Yoga", "Stretch" -> GUIDES[4]; else -> GUIDES[0]
}

/* ---------- derived values ---------- */
fun today(): String = LocalDate.now().toString()
fun weekStart(): LocalDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun minsOn(d: AppData, day: String) = d.logs.filter { it.d == day }.sumOf { it.mins }
fun kcalOn(d: AppData, day: String) = d.logs.filter { it.d == day }.sumOf { it.kcal }

fun streakOf(d: AppData): Int {
    val set = d.logs.map { it.d }.toSet()
    var day = LocalDate.now()
    if (!set.contains(day.toString())) day = day.minusDays(1)
    var n = 0
    while (set.contains(day.toString())) { n++; day = day.minusDays(1) }
    return n
}

fun bestStreak(d: AppData): Int {
    val days = d.logs.map { LocalDate.parse(it.d) }.distinct().sorted()
    var best = 0; var cur = 0; var prev: LocalDate? = null
    for (x in days) {
        cur = if (prev != null && prev.plusDays(1) == x) cur + 1 else 1
        best = max(best, cur); prev = x
    }
    return best
}

fun weekCount(d: AppData, ws: LocalDate): Int {
    val a = ws.toString(); val b = ws.plusDays(6).toString()
    return d.logs.filter { it.d >= a && it.d <= b }.map { it.d }.distinct().size
}

fun anyGoalWeek(d: AppData): Boolean {
    val starts = d.logs.map { LocalDate.parse(it.d).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }.distinct()
    return starts.any { weekCount(d, it) >= d.weekGoal }
}

fun curW(d: AppData): Float =
    d.weights.maxByOrNull { it.d }?.w ?: d.user?.startW ?: 70f

val BADGES = listOf(
    BadgeDef("first", "First workout") { it.logs.isNotEmpty() },
    BadgeDef("ten", "10 workouts") { it.logs.size >= 10 },
    BadgeDef("s3", "3-day streak") { bestStreak(it) >= 3 },
    BadgeDef("s7", "7-day streak") { bestStreak(it) >= 7 },
    BadgeDef("kcal", "1,000 kcal") { d -> d.logs.sumOf { it.kcal } >= 1000 },
    BadgeDef("hr", "5 hours moved") { d -> d.logs.sumOf { it.mins } >= 300 },
    BadgeDef("water", "Hydration hero") { d -> d.water.values.any { it >= 8 } },
    BadgeDef("goal", "Weekly goal met") { anyGoalWeek(it) },
    BadgeDef("calc", "Number cruncher") { it.calcUsed }
)
fun earnedIds(d: AppData): Set<String> = BADGES.filter { it.test(d) }.map { it.id }.toSet()
