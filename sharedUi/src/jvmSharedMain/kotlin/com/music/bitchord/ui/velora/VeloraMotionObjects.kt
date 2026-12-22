package com.music.bitchord.ui.velora

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// VELORA Motion Objects (as on iOS): small, quiet line illustrations that sit inside Home section
// headers, Radio stations, Library tiles and the listening insight. Each is drawn in code on a 1 × 1
// canvas centred on zero, in the theme's own ink and accent.
//
// They cost nothing when still: the frame clock runs only while an object is on screen, the app is
// resumed, the setting is on and the phone is neither saving power nor hot; otherwise one still frame
// is drawn. The clock is held to 12 frames a second, and at most three objects move at once.

enum class MotionGroup { GEOMETRY, WIREFRAME, VINYL, MORPH, MUSIC, LINE_ART }

enum class MotionKind(val group: MotionGroup) {
    ORBIT_RINGS(MotionGroup.GEOMETRY), HEX_SPIN(MotionGroup.GEOMETRY), TRIANGLE_STACK(MotionGroup.GEOMETRY),
    DIAMOND_PULSE(MotionGroup.GEOMETRY), DOT_GRID(MotionGroup.GEOMETRY),
    WIRE_CUBE(MotionGroup.WIREFRAME), WIRE_SPHERE(MotionGroup.WIREFRAME), WIRE_PYRAMID(MotionGroup.WIREFRAME), WIRE_CYLINDER(MotionGroup.WIREFRAME),
    VINYL_RECORD(MotionGroup.VINYL), VINYL_SLEEVE(MotionGroup.VINYL), TONEARM_DISC(MotionGroup.VINYL), CASSETTE(MotionGroup.VINYL),
    MORPH_BLOB(MotionGroup.MORPH), MORPH_STAR(MotionGroup.MORPH), LISSAJOUS(MotionGroup.MORPH), WAVE_RING(MotionGroup.MORPH),
    NOTE(MotionGroup.MUSIC), DOUBLE_NOTE(MotionGroup.MUSIC), EQ_BARS(MotionGroup.MUSIC), HEADPHONES(MotionGroup.MUSIC), METRONOME(MotionGroup.MUSIC),
    RADIO_TOWER(MotionGroup.LINE_ART), SOUND_LINE(MotionGroup.LINE_ART), SPARKLE(MotionGroup.LINE_ART),
    MOON_ORBIT(MotionGroup.LINE_ART), HEARTBEAT(MotionGroup.LINE_ART), SPEAKER_WAVES(MotionGroup.LINE_ART);

    companion object {
        /** A fresh draw each launch, then steady while the app runs, so an object never changes under the eye. */
        private val salt = (0 until 100_000).random()

        fun pick(seed: String, spot: MotionSpot): MotionKind {
            val pool = entries.filter { it.group in spot.groups }
            val hash = seed.fold(5381) { acc, ch -> acc * 33 + ch.code }
            return pool[abs(hash + salt) % pool.size]
        }

        /** Headers carry one only now and then: personal shelves always, the rest one in five. */
        fun headerShows(title: String): Boolean {
            val lower = title.lowercase()
            if (listOf("mix", "for you", "discover", "picks", "made for", "daily", "replay", "release", "new ").any { it in lower }) return true
            return abs(title.fold(7) { acc, ch -> acc * 31 + ch.code }) % 5 == 0
        }
    }
}

/** Where an object sits decides which families it is picked from. */
enum class MotionSpot(val groups: List<MotionGroup>) {
    HEADER(listOf(MotionGroup.GEOMETRY, MotionGroup.LINE_ART, MotionGroup.WIREFRAME)),
    MIX(listOf(MotionGroup.VINYL, MotionGroup.MORPH, MotionGroup.MUSIC)),
    RADIO(listOf(MotionGroup.LINE_ART, MotionGroup.VINYL, MotionGroup.MUSIC)),
    INSIGHT(listOf(MotionGroup.LINE_ART, MotionGroup.MORPH, MotionGroup.MUSIC)),
    CARD(listOf(MotionGroup.MORPH, MotionGroup.GEOMETRY, MotionGroup.WIREFRAME, MotionGroup.VINYL)),
    TILE(listOf(MotionGroup.MUSIC, MotionGroup.VINYL, MotionGroup.LINE_ART)),
}

/** At most this many objects move at once; the rest hold a still frame, so a screen full of them stays cheap. */
private object MotionBudget {
    private const val LIMIT = 3
    private var live = 0
    fun take(): Boolean { if (live >= LIMIT) return false; live += 1; return true }
    fun give() { live = (live - 1).coerceAtLeast(0) }
}

/** One object, drawn at [size] square. [tint] colours the whole drawing; null takes the theme's ink and accent. */
@Composable
fun MotionObject(kind: MotionKind, modifier: Modifier = Modifier, size: Dp = 44.dp, phase: Double = 0.0, tint: Color? = null) {
    val enabled by VeloraAppearance.motionObjects.collectAsStateWithLifecycle()
    if (!enabled) return
    val powerSave by VeloraAppearance.powerSave.collectAsStateWithLifecycle()
    val hot by VeloraAppearance.thermalHot.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val holdsSlot = remember { booleanArrayOf(false) }
    DisposableEffect(Unit) {
        holdsSlot[0] = MotionBudget.take()
        onDispose { if (holdsSlot[0]) { MotionBudget.give(); holdsSlot[0] = false } }
    }
    val live = holdsSlot[0] && !powerSave && !hot
    var frame by remember { mutableLongStateOf(0L) }
    LaunchedEffect(live) {
        if (!live) return@LaunchedEffect
        val start = System.nanoTime()
        while (true) {
            // Only while resumed; 12 frames a second.
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) frame = System.nanoTime() - start
            kotlinx.coroutines.delay(1000L / 12)
        }
    }
    val ink = (tint?.copy(alpha = 0.9f)) ?: MaterialInk.ink()
    val accent = tint ?: LocalVeloraTheme.current.accentColor
    val t = if (live) frame / 1e9 * 0.7 + phase else 1.4 + phase
    Canvas(modifier.size(size)) {
        val s = minOf(this.size.width, this.size.height)
        withTransform({ translate(this@Canvas.size.width / 2, this@Canvas.size.height / 2); scale(s, s, Offset.Zero) }) {
            MotionArt.draw(kind, this, t, ink, accent)
        }
    }
}

/** The ink for a drawing without a tint: the text colour, slightly soft. */
private object MaterialInk {
    @Composable
    fun ink(): Color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
}

/** An object chosen for a place: the same seed always gets the same one while the app runs. */
@Composable
fun MotionObjectSlot(seed: String, spot: MotionSpot, modifier: Modifier = Modifier, size: Dp = 40.dp, tint: Color? = null) {
    MotionObject(
        kind = MotionKind.pick(seed, spot), modifier = modifier, size = size, tint = tint,
        phase = (abs(seed.fold(3) { acc, ch -> acc * 31 + ch.code } % 97)) / 10.0,
    )
}

// MARK: - Drawing

private fun pt(x: Double, y: Double) = Offset(x.toFloat(), y.toFloat())
private fun Color.a(f: Double) = copy(alpha = (alpha * f).toFloat().coerceIn(0f, 1f))

internal object MotionArt {
    private const val LW = 0.04f

    private class Pen(val d: DrawScope, val ink: Color, val accent: Color) {
        val soft = ink.a(0.45)

        fun stroke(path: Path, color: Color, w: Float = LW) =
            d.drawPath(path, color, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))

        fun fill(path: Path, color: Color) = d.drawPath(path, color)

        /** A nested drawing moved and turned (radians) about the origin. */
        fun moved(tx: Double = 0.0, ty: Double = 0.0, turn: Double = 0.0, block: () -> Unit) =
            d.withTransform({ translate(tx.toFloat(), ty.toFloat()); rotate((turn * 180 / PI).toFloat(), Offset.Zero) }) { block() }

        fun circle(x: Double, y: Double, r: Double) = Path().apply { addOval(Rect((x - r).toFloat(), (y - r).toFloat(), (x + r).toFloat(), (y + r).toFloat())) }
        fun oval(x: Double, y: Double, w: Double, h: Double) = Path().apply { addOval(Rect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())) }
        fun rrect(x: Double, y: Double, w: Double, h: Double, r: Double) =
            Path().apply { addRoundRect(RoundRect(Rect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()), CornerRadius(r.toFloat()))) }

        fun poly(points: List<Offset>, closed: Boolean = true) = Path().apply {
            points.firstOrNull()?.let { moveTo(it.x, it.y) }
            points.drop(1).forEach { lineTo(it.x, it.y) }
            if (closed) close()
        }

        /** An arc about [cx],[cy]: angles in degrees, increasing clockwise on screen, from [start] to [end]. */
        fun arc(cx: Double, cy: Double, r: Double, start: Double, end: Double) = Path().apply {
            addArc(Rect((cx - r).toFloat(), (cy - r).toFloat(), (cx + r).toFloat(), (cy + r).toFloat()), start.toFloat(), (end - start).toFloat())
        }

        fun regular(sides: Int, radius: Double, rotation: Double) = (0 until sides).map { i ->
            val a = rotation + i * 2 * PI / sides - PI / 2
            pt(radius * cos(a), radius * sin(a))
        }

        fun star4(r: Double): Path = poly((0 until 8).map { i ->
            val a = i * PI / 4 - PI / 2
            val rad = if (i % 2 == 0) r else r * 0.22
            pt(rad * cos(a), rad * sin(a))
        })

        /** A point of a 3D shape turned about the vertical axis and tilted, flattened to the page. */
        fun project(x: Double, y: Double, z: Double, ay: Double, ax: Double): Offset {
            val cy = cos(ay); val sy = sin(ay); val cx = cos(ax); val sx = sin(ax)
            val x1 = x * cy + z * sy
            val z1 = -x * sy + z * cy
            return pt(x1, y * cx - z1 * sx)
        }

        fun record(cx: Double, cy: Double, radius: Double, t: Double) = moved(cx, cy) {
            stroke(circle(0.0, 0.0, radius), ink)
            stroke(circle(0.0, 0.0, radius * 0.72), ink.a(0.35), 0.025f)
            stroke(circle(0.0, 0.0, radius * 0.52), ink.a(0.35), 0.025f)
            fill(circle(0.0, 0.0, radius * 0.24), accent)
            stroke(arc(0.0, 0.0, radius * 0.86, t * 1.2 * 180 / PI, (t * 1.2 + 0.7) * 180 / PI), accent.a(0.9))
        }

        fun noteHead(x: Double, y: Double, color: Color) = d.withTransform({
            translate((x + 0.12).toFloat(), y.toFloat()); rotate(-20f, Offset.Zero)
        }) { fill(oval(-0.13, -0.09, 0.26, 0.18), color) }
    }

    fun draw(kind: MotionKind, d: DrawScope, t: Double, ink: Color, accent: Color) = with(Pen(d, ink, accent)) {
        when (kind) {
            MotionKind.ORBIT_RINGS -> {
                for (i in 0 until 3) moved(turn = t * 0.5 + i * PI / 3) {
                    stroke(oval(-0.42, -0.16, 0.84, 0.32), if (i == 0) accent else soft)
                }
                val a = t * 1.4
                fill(circle(0.42 * cos(a) * cos(t * 0.5) - 0.16 * sin(a) * sin(t * 0.5),
                    0.42 * cos(a) * sin(t * 0.5) + 0.16 * sin(a) * cos(t * 0.5), 0.05), accent)
            }
            MotionKind.HEX_SPIN -> {
                stroke(poly(regular(6, 0.42, t * 0.4)), ink)
                stroke(poly(regular(6, 0.24, -t * 0.6)), accent)
                fill(circle(0.0, 0.0, 0.04), accent)
            }
            MotionKind.TRIANGLE_STACK -> for (i in 0 until 3) {
                val dir = if (i % 2 == 0) 1.0 else -1.0
                stroke(poly(regular(3, 0.46 - 0.13 * i, t * (0.5 + 0.2 * i) * dir)), if (i == 1) accent else ink.a(0.9 - 0.25 * i))
            }
            MotionKind.DIAMOND_PULSE -> for (i in 0 until 4) {
                val r = 0.1 + 0.1 * i + 0.025 * sin(t * 1.8 - i * 0.8)
                stroke(poly(regular(4, r, 0.0)), if (i == 1) accent else ink.a(1 - 0.18 * i))
            }
            MotionKind.DOT_GRID -> for (ix in 0 until 4) for (iy in 0 until 4) {
                val wave = 0.5 + 0.5 * sin(t * 2 - (ix + iy) * 0.7)
                fill(circle((ix - 1.5) * 0.24, (iy - 1.5) * 0.24, 0.035 + 0.03 * wave), if (ix == iy) accent else ink)
            }
            MotionKind.WIRE_CUBE -> {
                val v = listOf(
                    Triple(-1, -1, -1), Triple(1, -1, -1), Triple(1, 1, -1), Triple(-1, 1, -1),
                    Triple(-1, -1, 1), Triple(1, -1, 1), Triple(1, 1, 1), Triple(-1, 1, 1),
                )
                val p = v.map { project(it.first * 0.24, it.second * 0.24, it.third * 0.24, t * 0.7, 0.5) }
                val edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 4 to 5, 5 to 6, 6 to 7, 7 to 4, 0 to 4, 1 to 5, 2 to 6, 3 to 7)
                edges.forEachIndexed { n, e -> stroke(poly(listOf(p[e.first], p[e.second]), false), if (n < 4) accent else ink) }
            }
            MotionKind.WIRE_SPHERE -> {
                stroke(oval(-0.4, -0.4, 0.8, 0.8), ink)
                for (k in 0 until 3) {
                    val w = 0.4 * abs(cos(t * 0.6 + k * PI / 3))
                    stroke(oval(-w, -0.4, 2 * w, 0.8), if (k == 0) accent else soft)
                }
                for (lat in listOf(-0.2, 0.0, 0.2)) {
                    val hw = sqrt((0.16 - lat * lat).coerceAtLeast(0.0))
                    stroke(oval(-hw, lat - 0.05, 2 * hw, 0.1), soft, 0.03f)
                }
            }
            MotionKind.WIRE_PYRAMID -> {
                val apex = project(0.0, -0.4, 0.0, t * 0.7, 0.35)
                val base = listOf(Triple(-0.3, 0.25, -0.3), Triple(0.3, 0.25, -0.3), Triple(0.3, 0.25, 0.3), Triple(-0.3, 0.25, 0.3))
                    .map { project(it.first, it.second, it.third, t * 0.7, 0.35) }
                stroke(poly(base), ink)
                base.forEach { stroke(poly(listOf(apex, it), false), accent) }
            }
            MotionKind.WIRE_CYLINDER -> {
                stroke(oval(-0.3, -0.34, 0.6, 0.18), ink)
                stroke(oval(-0.3, 0.16, 0.6, 0.18), soft)
                stroke(poly(listOf(pt(-0.3, -0.25), pt(-0.3, 0.25)), false), ink)
                stroke(poly(listOf(pt(0.3, -0.25), pt(0.3, 0.25)), false), ink)
                val a = t * 0.9
                stroke(poly(listOf(pt(0.3 * cos(a), -0.25 + 0.09 * sin(a)), pt(0.3 * cos(a), 0.25 + 0.09 * sin(a))), false), accent)
            }
            MotionKind.VINYL_RECORD -> record(0.0, 0.0, 0.42, t)
            MotionKind.VINYL_SLEEVE -> {
                d.clipRect(0.13f, -0.5f, 0.73f, 0.5f) { record(0.1 + 0.07 * sin(t * 1.2), 0.0, 0.3, t) }
                stroke(rrect(-0.42, -0.3, 0.55, 0.6, 0.05), ink)
                fill(circle(-0.15, 0.0, 0.05), accent)
            }
            MotionKind.TONEARM_DISC -> {
                record(-0.06, 0.06, 0.34, t)
                val swing = 0.04 * sin(t * 0.9)
                stroke(poly(listOf(pt(0.36, -0.36), pt(0.2 + swing, -0.12 + swing), pt(0.04 + swing, -0.04)), false), accent)
                stroke(circle(0.36, -0.36, 0.05), ink)
            }
            MotionKind.CASSETTE -> {
                stroke(rrect(-0.42, -0.26, 0.84, 0.52, 0.07), ink)
                for (x in listOf(-0.17, 0.17)) {
                    stroke(circle(x, -0.03, 0.09), accent)
                    for (s in 0 until 3) {
                        val a = t * 2 + s * 2 * PI / 3
                        stroke(poly(listOf(pt(x, -0.03), pt(x + 0.09 * cos(a), -0.03 + 0.09 * sin(a))), false), accent, 0.03f)
                    }
                }
                stroke(poly(listOf(pt(-0.22, 0.26), pt(-0.15, 0.13), pt(0.15, 0.13), pt(0.22, 0.26)), false), soft)
            }
            MotionKind.MORPH_BLOB -> for ((scale, color, offset) in listOf(Triple(1.0, accent, 0.0), Triple(0.6, soft, PI))) {
                val n = 2 + 2.6 * (0.5 + 0.5 * sin(t * 0.9 + offset))
                val pts = (0 until 72).map { i ->
                    val a = i / 72.0 * 2 * PI
                    val r = 0.4 * scale * (abs(cos(a)).pow(n) + abs(sin(a)).pow(n)).pow(-1 / n)
                    val rot = t * 0.3
                    pt(r * cos(a + rot), r * sin(a + rot))
                }
                stroke(poly(pts), color)
            }
            MotionKind.MORPH_STAR -> for ((k, color, dir) in listOf(Triple(5.0, accent, 1.0), Triple(3.0, soft, -1.0))) {
                val amp = 0.1 * (0.5 + 0.5 * sin(t * 0.8)) + 0.02
                val base = if (k == 5.0) 0.3 else 0.18
                stroke(poly((0 until 90).map { i ->
                    val a = i / 90.0 * 2 * PI
                    val r = base + amp * cos(k * a - dir * t * 1.2)
                    pt(r * cos(a), r * sin(a))
                }), color)
            }
            MotionKind.LISSAJOUS -> {
                stroke(poly((0 until 160).map { i ->
                    val a = i / 160.0 * 2 * PI
                    pt(0.4 * sin(3 * a + t * 0.6), 0.4 * sin(2 * a))
                }), accent)
                val a = t * 1.2
                fill(circle(0.4 * sin(3 * a + t * 0.6), 0.4 * sin(2 * a), 0.045), ink)
            }
            MotionKind.WAVE_RING -> for ((base, wob, k, speed, color) in listOf(
                listOf(0.3, 0.04, 6.0, 2.0), listOf(0.4, 0.03, 5.0, -1.7),
            ).mapIndexed { i, v -> Quint(v[0], v[1], v[2], v[3], if (i == 0) ink else accent) }) {
                stroke(poly((0 until 100).map { i ->
                    val a = i / 100.0 * 2 * PI
                    val r = base + wob * sin(k * a + t * speed)
                    pt(r * cos(a), r * sin(a))
                }), color)
            }
            MotionKind.NOTE -> moved(0.0, 0.03 * sin(t * 2), 0.06 * sin(t * 1.5)) {
                noteHead(-0.1, 0.25, accent)
                stroke(poly(listOf(pt(0.02, 0.22), pt(0.02, -0.32)), false), ink)
                val flag = Path().apply {
                    moveTo(0.02f, -0.32f)
                    cubicTo(0.12f, -0.3f, 0.3f, -0.2f, 0.1f, -0.02f)
                }
                stroke(flag, ink)
            }
            MotionKind.DOUBLE_NOTE -> {
                listOf(-0.2, 0.15).forEachIndexed { i, x ->
                    moved(0.0, 0.04 * sin(t * 2.2 + i * PI)) {
                        val hy = if (i == 0) 0.25 else 0.15
                        noteHead(x, hy, ink)
                        stroke(poly(listOf(pt(x + 0.12, hy - 0.03), pt(x + 0.12, if (i == 0) -0.25 else -0.35)), false), ink)
                    }
                }
                stroke(poly(listOf(pt(-0.08, -0.25), pt(0.27, -0.35)), false), accent, 0.09f)
            }
            MotionKind.EQ_BARS -> for (i in 0 until 5) {
                val h = 0.1 + 0.5 * (0.5 + 0.5 * sin(t * 2.2 + i * 1.1))
                fill(rrect((i - 2) * 0.17 - 0.05, 0.3 - h, 0.1, h, 0.05), if (i == 2) accent else ink)
            }
            MotionKind.HEADPHONES -> {
                stroke(arc(0.0, 0.04, 0.32, 180.0, 360.0), ink)
                val pulse = 0.02 * sin(t * 2.4)
                fill(rrect(-0.4 - pulse, 0.04, 0.16 + pulse, 0.3, 0.06), accent)
                fill(rrect(0.24, 0.04, 0.16 + pulse, 0.3, 0.06), accent)
            }
            MotionKind.METRONOME -> {
                stroke(poly(listOf(pt(-0.2, 0.4), pt(0.2, 0.4), pt(0.1, -0.4), pt(-0.1, -0.4))), ink)
                val a = 0.5 * sin(t * 2.4)
                val end = pt(0.6 * sin(a), 0.3 - 0.6 * cos(a))
                stroke(poly(listOf(pt(0.0, 0.3), end), false), accent)
                fill(circle(end.x * 0.6, 0.3 + (end.y - 0.3) * 0.6, 0.05), accent)
            }
            MotionKind.RADIO_TOWER -> {
                stroke(poly(listOf(pt(-0.14, 0.4), pt(0.0, -0.1), pt(0.14, 0.4)), false), ink)
                stroke(poly(listOf(pt(-0.1, 0.2), pt(0.1, 0.2)), false), soft)
                stroke(poly(listOf(pt(-0.05, 0.05), pt(0.05, 0.05)), false), soft)
                fill(circle(0.0, -0.14, 0.04), accent)
                for (i in 0 until 3) {
                    val ph = (t * 0.5 + i / 3.0) % 1.0
                    stroke(arc(0.0, -0.14, 0.1 + 0.32 * ph, -145.0, -35.0), accent.a(1 - ph))
                }
            }
            MotionKind.SOUND_LINE -> {
                stroke(poly(listOf(pt(-0.45, 0.0), pt(0.45, 0.0)), false), ink.a(0.2), 0.02f)
                stroke(poly((0..90).map { n ->
                    val x = -0.45 + n * 0.01
                    val env = exp(-(x * 3.2).pow(2))
                    pt(x, 0.26 * (0.6 + 0.4 * sin(t)) * env * sin(x * 14 - t * 3))
                }, false), accent, 0.045f)
            }
            MotionKind.SPARKLE -> {
                moved(-0.05, 0.02, 0.25 * sin(t * 0.8)) { fill(star4(0.34 * (0.85 + 0.15 * sin(t * 1.6))), accent) }
                moved(0.28, -0.28) { fill(star4(0.1 * (0.8 + 0.2 * sin(t * 2.1 + 1))), ink) }
                moved(0.3, 0.26) { fill(star4(0.07 * (0.8 + 0.2 * sin(t * 1.7 + 2))), ink) }
            }
            MotionKind.MOON_ORBIT -> {
                val moon = Path().apply {
                    addArc(Rect(-0.3f, -0.3f, 0.3f, 0.3f), 70f, 220f)
                    quadraticTo(-0.14f, 0f, 0.103f, 0.282f)
                    close()
                }
                fill(moon, accent)
                val a = t * 1.0
                stroke(circle(0.1 + 0.34 * cos(a), 0.14 * sin(a) - 0.02, 0.04), ink)
                listOf(pt(0.3, -0.3), pt(0.36, 0.2), pt(-0.4, -0.3)).forEachIndexed { i, p ->
                    fill(circle(p.x.toDouble(), p.y.toDouble(), 0.012 + 0.014 * (0.5 + 0.5 * sin(t * 2 + i * 2))), ink)
                }
            }
            MotionKind.HEARTBEAT -> stroke(poly((0..90).map { n ->
                val x = -0.45 + n * 0.01
                val v = ((x + t * 0.25 + 10) % 0.6) / 0.6
                pt(x, -0.3 * exp(-((v - 0.45) * 26).pow(2)) + 0.12 * exp(-((v - 0.56) * 26).pow(2)))
            }, false), accent, 0.045f)
            MotionKind.SPEAKER_WAVES -> {
                stroke(poly(listOf(pt(-0.4, -0.1), pt(-0.26, -0.1), pt(-0.1, -0.26), pt(-0.1, 0.26), pt(-0.26, 0.1), pt(-0.4, 0.1))), ink)
                for (i in 0 until 3) {
                    stroke(arc(-0.06, 0.0, 0.14 + 0.12 * i, -45.0, 45.0), accent.a(0.35 + 0.65 * (0.5 + 0.5 * sin(t * 2 - i * 0.9))))
                }
            }
        }
    }

    private data class Quint(val a: Double, val b: Double, val c: Double, val d: Double, val color: Color)
}
