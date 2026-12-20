package com.profit.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp), content = content
    )
}

@Composable
fun Display(text: String, size: Int = 34, color: Color = pal().fg, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, modifier, color = color, fontFamily = DisplayFont, fontWeight = FontWeight.Bold,
        fontSize = size.sp, lineHeight = (size * 1.05f).sp, textAlign = align)
}

@Composable
fun H2(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier, color = pal().fg, fontFamily = DisplayFont, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, letterSpacing = 0.6.sp)
}

@Composable
fun Mute(text: String, modifier: Modifier = Modifier, size: Int = 14, align: TextAlign? = null) {
    Text(text, modifier, color = pal().mute, fontSize = size.sp, textAlign = align, lineHeight = (size * 1.35f).sp)
}

@Composable
fun Body(text: String, modifier: Modifier = Modifier, bold: Boolean = false, color: Color = pal().fg) {
    Text(text, modifier, color = color, fontSize = 15.sp, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal)
}

@Composable
fun PCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val p = pal(); val shape = RoundedCornerShape(16.dp)
    var m = modifier.clip(shape).background(p.surface).border(1.dp, p.line, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
fun PButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, ghost: Boolean = false, icon: ImageVector? = null) {
    val p = pal()
    Button(
        onClick, modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (ghost) p.surface2 else p.accent,
            contentColor = if (ghost) p.fg else Color.White
        )
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun PChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = pal(); val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape).background(if (selected) p.accent else p.surface)
            .border(1.dp, if (selected) p.accent else p.line, shape).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(text, color = if (selected) Color.White else p.mute, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}

@Composable
fun ChipRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

@Composable
fun Seg(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    val p = pal(); val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(p.surface2).padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        options.forEach { (k, label) ->
            val on = k == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(if (on) p.accent else Color.Transparent)
                    .clickable { onSelect(k) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text(label, color = if (on) Color.White else p.mute, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
        }
    }
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, number: Boolean = false) {
    val p = pal()
    OutlinedTextField(
        value, onChange, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Decimal else KeyboardType.Text),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = p.accent, unfocusedBorderColor = p.line, focusedLabelColor = p.accent,
            unfocusedLabelColor = p.mute, cursorColor = p.accent, focusedTextColor = p.fg, unfocusedTextColor = p.fg
        )
    )
}

@Composable
fun StatBox(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    val p = pal(); val shape = RoundedCornerShape(14.dp)
    Column(modifier.clip(shape).background(p.surface).border(1.dp, p.line, shape).padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Mute(label, size = 12)
        Display(value, 28)
        Mute(sub, size = 12)
    }
}

@Composable
fun Ring(pct: Float, size: Dp, stroke: Dp, color: Color, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val track = pal().surface2
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val sz = Size(this.size.width - s, this.size.height - s)
            drawArc(track, 0f, 360f, false, Offset(s / 2, s / 2), sz, style = Stroke(s))
            drawArc(color, -90f, 360f * pct.coerceIn(0f, 1f), false, Offset(s / 2, s / 2), sz, style = Stroke(s, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun CheckCircle(done: Boolean, onClick: () -> Unit) {
    val p = pal()
    Box(
        Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(if (done) p.good else Color.Transparent)
            .border(2.dp, if (done) p.good else p.line, RoundedCornerShape(8.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { if (done) Icon(Icons.Filled.Check, "Done", Modifier.size(16.dp), tint = Color(0xFF06150E)) }
}

@Composable
fun WorkoutCard(w: Workout, fav: Boolean, onFav: () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val h = typeHue(w.type)
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier.height(180.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Color.hsv(h, 0.65f, 0.52f), Color.hsv((h + 20f) % 360f, 0.6f, 0.2f))))
            .clickable(onClick = onClick)
    ) {
        Text(w.level.uppercase(), Modifier.padding(14.dp).clip(RoundedCornerShape(50)).background(Color(0x59000000)).padding(horizontal = 8.dp, vertical = 3.dp),
            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        Box(
            Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(Color(0x66000000)).clickable(onClick = onFav),
            contentAlignment = Alignment.Center
        ) { Icon(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, if (fav) "Remove from saved" else "Save", Modifier.size(18.dp), tint = Color.White) }
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(w.name, color = Color.White, fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 27.sp)
            Text("${w.type}  \u00b7  ${minsOf(w)} min  \u00b7  ${w.muscles}", color = Color(0xE6FFFFFF), fontSize = 12.sp)
        }
    }
}
