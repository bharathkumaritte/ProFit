package com.profit.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("profit", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    var data: AppData by mutableStateOf(load())
        private set

    private fun load(): AppData = try {
        val raw = prefs.getString("d", null)
        if (raw == null) AppData() else json.decodeFromString<AppData>(raw)
    } catch (e: Exception) {
        AppData()
    }

    fun update(f: (AppData) -> AppData) {
        data = f(data)
        prefs.edit().putString("d", json.encodeToString(data)).apply()
    }

    fun finishOnboarding(name: String, age: Int, height: Float, sex: String, weight: Float, target: Float, goal: String, sample: Boolean) {
        var startW = weight
        val weights = ArrayList<WeightEntry>()
        val logs = ArrayList<WorkoutLog>()
        val water = HashMap<String, Int>()
        if (sample) {
            val dir = if (goal == "lose") 1f else -1f
            val base = weight + dir * 2.4f
            val noise = floatArrayOf(0f, .2f, -.1f, .4f, .1f, .3f, -.1f, .2f)
            for (i in 0 until 8) {
                val frac = i / 7f
                val w = if (i == 7) weight else ((base + (weight - base) * frac + noise[i]) * 10).roundToInt() / 10f
                weights.add(WeightEntry(LocalDate.now().minusDays(((7 - i) * 7).toLong()).toString(), w))
            }
            startW = weights[0].w
            val ago = intArrayOf(1, 2, 4, 6, 8, 9, 11, 13, 15, 16, 18, 20, 22, 24, 27)
            ago.forEachIndexed { i, a ->
                val w = WORKOUTS[(i * 3) % WORKOUTS.size]
                val m = minsOf(w)
                logs.add(WorkoutLog(LocalDate.now().minusDays(a.toLong()).toString(), w.id, m, (m * typeRate(w.type) * weight / 70f).roundToInt()))
            }
            water[today()] = 3
        } else {
            weights.add(WeightEntry(today(), weight))
        }
        update {
            it.copy(
                user = User(name.ifBlank { "Athlete" }, age, height, sex, target, goal, startW),
                logs = logs, weights = weights, water = water, tasks = emptyList(), sample = sample, calcUsed = false
            )
        }
    }

    fun saveProfile(name: String, age: Int, height: Float, sex: String, target: Float, goal: String) = update {
        val u = it.user ?: return@update it
        it.copy(user = u.copy(name = name.ifBlank { u.name }, age = age, heightCm = height, sex = sex, target = target, goal = goal))
    }

    fun clearSample() = update {
        val u = it.user
        val w = curW(it)
        it.copy(logs = emptyList(), weights = listOf(WeightEntry(today(), w)), water = emptyMap(), sample = false,
            user = u?.copy(startW = w))
    }

    fun resetAll() = update { AppData(theme = it.theme) }

    fun logWeight(w: Float) = update { d ->
        val t = today()
        d.copy(weights = d.weights.filter { it.d != t } + WeightEntry(t, w))
    }

    fun setWater(n: Int) = update { it.copy(water = it.water + (today() to n)) }

    fun toggleFav(id: String) = update { it.copy(fav = if (id in it.fav) it.fav - id else it.fav + id) }

    fun addTask(day: String, title: String, time: String, wid: String?) = update {
        it.copy(tasks = it.tasks + Task(UUID.randomUUID().toString(), day, title, time, wid, false))
    }

    fun toggleTask(id: String) = update { d -> d.copy(tasks = d.tasks.map { if (it.id == id) it.copy(done = !it.done) else it }) }
    fun deleteTask(id: String) = update { d -> d.copy(tasks = d.tasks.filter { it.id != id }) }

    fun markCalcUsed() { if (!data.calcUsed) update { it.copy(calcUsed = true) } }

    fun logWorkout(w: Workout, elapsedSec: Int, taskId: String?): Summary {
        val before = earnedIds(data)
        val mins = max(1, (elapsedSec / 60f).roundToInt())
        val kcal = (elapsedSec / 60f * typeRate(w.type) * curW(data) / 70f).roundToInt()
        update { d ->
            d.copy(
                logs = d.logs + WorkoutLog(today(), w.id, mins, kcal),
                tasks = d.tasks.map { if (it.id == taskId) it.copy(done = true) else it }
            )
        }
        val after = earnedIds(data)
        return Summary(mins, kcal, BADGES.filter { it.id in after && it.id !in before }.map { it.name })
    }
}
