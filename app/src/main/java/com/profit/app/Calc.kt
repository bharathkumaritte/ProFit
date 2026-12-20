package com.profit.app

import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

class CalcResult(val big: String, val tag: String?, val rows: List<Pair<String, String>>, val note: String)

private fun r1(v: Float): String = ((v * 10).roundToInt() / 10f).toString()
private fun r1(v: Double): String = r1(v.toFloat())

object Calc {
    fun bodyFat(male: Boolean, h: Float, neck: Float, waist: Float, hip: Float, weight: Float): CalcResult? {
        val bf: Double = if (male) {
            if (waist <= neck) return null
            495.0 / (1.0324 - 0.19077 * log10((waist - neck).toDouble()) + 0.15456 * log10(h.toDouble())) - 450.0
        } else {
            if (waist + hip <= neck) return null
            495.0 / (1.29579 - 0.35004 * log10((waist + hip - neck).toDouble()) + 0.221 * log10(h.toDouble())) - 450.0
        }
        val v = bf.coerceIn(2.0, 60.0)
        val cat = if (male) when { v < 6 -> "Essential"; v < 14 -> "Athletic"; v < 18 -> "Fitness"; v < 25 -> "Average"; else -> "Above average" }
        else when { v < 14 -> "Essential"; v < 21 -> "Athletic"; v < 25 -> "Fitness"; v < 32 -> "Average"; else -> "Above average" }
        return CalcResult("${r1(v)}%", cat,
            listOf("Fat mass at ${r1(weight)} kg" to "${r1(weight * v / 100)} kg", "Lean mass" to "${r1(weight * (1 - v / 100))} kg"),
            "US Navy tape method. Accuracy is about 3 to 4 points.")
    }

    fun calories(male: Boolean, age: Int, h: Float, w: Float, activity: Float, adjust: Int): CalcResult {
        val bmr = 10 * w + 6.25f * h - 5 * age + (if (male) 5 else -161)
        val tdee = bmr * activity
        val tgt = tdee + adjust
        val p = (w * (if (adjust < 0) 2f else 1.8f)).roundToInt()
        val fat = (tgt * 0.25f / 9).roundToInt()
        val carb = maxOf(0, ((tgt - p * 4 - fat * 9) / 4).roundToInt())
        return CalcResult("${tgt.roundToInt()} kcal / day", null,
            listOf("Resting burn (BMR)" to "${bmr.roundToInt()} kcal", "Maintenance" to "${tdee.roundToInt()} kcal",
                "Protein" to "${p} g", "Carbohydrate" to "${carb} g", "Fat" to "${fat} g"),
            "Mifflin-St Jeor equation. Adjust after two weeks based on how your weight responds.")
    }

    fun idealWeight(male: Boolean, h: Float): CalcResult {
        val inch = h / 2.54f - 60f
        val dev = (if (male) 50f else 45.5f) + 2.3f * inch
        val rob = (if (male) 52f else 49f) + (if (male) 1.9f else 1.7f) * inch
        val mil = (if (male) 56.2f else 53.1f) + (if (male) 1.41f else 1.36f) * inch
        val ham = (if (male) 48f else 45.5f) + (if (male) 2.7f else 2.2f) * inch
        val avg = (dev + rob + mil + ham) / 4
        val hm = h / 100f
        return CalcResult("${r1(avg)} kg", null,
            listOf("Devine" to "${r1(dev)} kg", "Robinson" to "${r1(rob)} kg", "Miller" to "${r1(mil)} kg", "Hamwi" to "${r1(ham)} kg",
                "Healthy BMI range" to "${r1(18.5f * hm * hm)} to ${r1(24.9f * hm * hm)} kg"),
            "Formulas assume average build. The BMI range is the more useful guide.")
    }

    fun jumpRope(minutes: Float, weight: Float, pace: String): CalcResult {
        val met = when (pace) { "slow" -> 8.8f; "fast" -> 12.3f; else -> 11.8f }
        val jpm = when (pace) { "slow" -> 80; "fast" -> 140; else -> 110 }
        return CalcResult("${(met * weight * minutes / 60f).roundToInt()} kcal", null,
            listOf("Estimated jumps" to "${(jpm * minutes).roundToInt()}", "Intensity (MET)" to "$met"),
            "Estimate from MET values. Real burn varies with technique and body size.")
    }

    fun oneRepMax(lift: Float, reps: Int): CalcResult? {
        if (reps < 1 || reps > 12 || lift <= 0f) return null
        val ep = lift * (1 + reps / 30f)
        val br = if (reps == 1) lift else lift * 36f / (37f - reps)
        val rm = (ep + br) / 2
        val table = listOf(95 to 2, 90 to 4, 85 to 6, 80 to 8, 75 to 10, 70 to 12, 60 to 15)
        return CalcResult("${r1(rm)} kg", null,
            table.map { "${it.first}% \u00b7 about ${it.second} reps" to "${r1(rm * it.first / 100f)} kg" },
            "Average of the Epley and Brzycki formulas. Test a true max only with a spotter.")
    }
}
