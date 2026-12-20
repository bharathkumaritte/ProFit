package com.profit.app

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var store: Store
    private val steps = mutableIntStateOf(0)
    private var registered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        store = Store(applicationContext)
        setContent {
            val actPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { registerSensor() }
            val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            val signedIn = store.data.user != null
            LaunchedEffect(signedIn) {
                if (signedIn && Build.VERSION.SDK_INT >= 29 && !hasPermission(Manifest.permission.ACTIVITY_RECOGNITION)) {
                    actPerm.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                } else if (signedIn) registerSensor()
            }
            ProFitApp(store, steps.intValue) {
                if (Build.VERSION.SDK_INT >= 33 && !hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
                    notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private fun hasPermission(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

    private fun registerSensor() {
        if (registered) return
        if (Build.VERSION.SDK_INT >= 29 && !hasPermission(Manifest.permission.ACTIVITY_RECOGNITION)) return
        val sm = getSystemService(SENSOR_SERVICE) as SensorManager
        val s = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return
        registered = sm.registerListener(this, s, SensorManager.SENSOR_DELAY_UI)
    }

    override fun onResume() { super.onResume(); if (store.data.user != null) registerSensor() }
    override fun onPause() {
        super.onPause()
        if (registered) { (getSystemService(SENSOR_SERVICE) as SensorManager).unregisterListener(this); registered = false }
    }

    override fun onSensorChanged(e: SensorEvent) {
        val total = e.values[0]
        val day = LocalDate.now().toString()
        var base = store.data.stepBase[day]
        if (base == null || total < base) {
            base = total
            store.update { it.copy(stepBase = mapOf(day to total)) }
        }
        steps.intValue = (total - base).toInt().coerceAtLeast(0)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

private class TabDef(val label: String, val icon: ImageVector)

@Composable
fun ProFitApp(store: Store, steps: Int, askNotif: () -> Unit) {
    val d = store.data
    val dark = when (d.theme) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    ProFitTheme(dark) {
        val p = pal()
        if (d.user == null) { Onboarding(store); return@ProFitTheme }
        val tabs = listOf(TabDef("Home", Icons.Filled.Home), TabDef("Workouts", Icons.Filled.FitnessCenter), TabDef("Plan", Icons.Filled.CalendarMonth),
            TabDef("Progress", Icons.Filled.ShowChart), TabDef("Profile", Icons.Filled.Person))
        var tab by rememberSaveable { mutableStateOf(0) }
        var sub by rememberSaveable { mutableStateOf<String?>(null) }     // edit | guides | tools
        var tool by rememberSaveable { mutableStateOf<String?>(null) }
        var detail by rememberSaveable { mutableStateOf<String?>(null) }
        var playId by rememberSaveable { mutableStateOf<String?>(null) }
        var playTask by rememberSaveable { mutableStateOf<String?>(null) }

        BackHandler(enabled = playId == null && (detail != null || sub != null)) {
            if (detail != null) detail = null
            else if (sub == "tools" && tool != null) tool = null
            else sub = null
        }
        val openTool: (String) -> Unit = { k -> tab = 4; sub = "tools"; tool = k }
        val start: (String, String?) -> Unit = { id, task -> detail = null; playId = id; playTask = task }

        Box(Modifier.fillMaxSize().background(p.bg)) {
            Scaffold(
                containerColor = p.bg,
                bottomBar = {
                    NavigationBar(containerColor = p.surface) {
                        tabs.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i, onClick = { tab = i; sub = null; tool = null },
                                icon = { Icon(t.icon, t.label) }, label = { androidx.compose.material3.Text(t.label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = p.accent, selectedTextColor = p.accent, indicatorColor = p.surface2,
                                    unselectedIconColor = p.mute, unselectedTextColor = p.mute
                                )
                            )
                        }
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    when (tab) {
                        0 -> HomeScreen(store, steps, { detail = it }, { tab = it }, openTool, start)
                        1 -> WorkoutsScreen(store) { detail = it }
                        2 -> PlanScreen(store, start)
                        3 -> ProgressScreen(store)
                        else -> when (sub) {
                            "edit" -> EditProfileScreen(store) { sub = null }
                            "guides" -> GuidesScreen { sub = null }
                            "tools" -> ToolsScreen(store, tool, { tool = it }) { sub = null }
                            else -> ProfileScreen(store, { sub = it }, askNotif)
                        }
                    }
                }
            }
            val dw = workoutById(detail)
            if (dw != null && playId == null) DetailScreen(dw, store, { detail = null }) { start(dw.id, null) }
            val pw = workoutById(playId)
            if (pw != null) {
                BackHandler { /* leave via the on-screen close button so progress is not lost by accident */ }
                PlayerScreen(pw, store, playTask) { playId = null; playTask = null }
            }
        }
    }
}
