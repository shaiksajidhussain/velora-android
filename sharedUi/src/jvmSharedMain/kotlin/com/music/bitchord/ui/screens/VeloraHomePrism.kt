package com.music.bitchord.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickKind
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.VeloraAppearance
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The Prism Home (iOS: HomeLayoutsPrism.swift): glowing fluid blob cards for the mixes and Top Picks,
// a 3:4 portrait Top Picks card with its label above, plain cover cards, and song rows in pages of
// four with a "⋮" on each. Like the other layouts it draws the feed HomeScreen loads, in its order,
// with the same open and menu actions.

private val Gutter = 20.dp

internal val HomeStyle.isPrism: Boolean get() = this == HomeStyle.PRISM

// MARK: - Palettes

/** Per-mix colours: each kind of mix has its own hue (five colours each). */
internal object PrismPalette {
    private fun hex(vararg v: Long): List<Color> = v.map { Color(0xFF000000L or it) }

    private val pink = hex(0xFF0055, 0xF00035, 0xFF696F, 0xFF9B91, 0xFFB0B8)
    private val purple = hex(0x5B1FD1, 0x8E2DE2, 0xB65CFF, 0x3A1C71, 0xD27BFF)
    private val teal = hex(0x1E5AA8, 0x2BB3B1, 0x4FD1B5, 0x3A8DDE, 0x8FE3E0)
    private val indigo = hex(0x0A1FD6, 0x2F6BFF, 0x5FA8FF, 0x1A1F8F, 0x8FC3FF)
    private val orange = hex(0xE8431C, 0xFF7A1A, 0xFFC53D, 0xD62E1F, 0xFF9A5C)
    private val green = hex(0x12B886, 0x2EC4B6, 0x5BE3A5, 0x0B7A75, 0x9AF0C4)
    private val cycle get() = listOf(teal, orange, indigo, green, purple)

    /** The five colours for a mix, by its name. */
    fun base(title: String): List<Color> {
        val t = title.lowercase()
        if ("supermix" in t || "new release" in t || "new music" in t) return pink
        if ("discover" in t || "favorite" in t || "favourite" in t) return purple
        if ("chill" in t) return teal
        if ("get up" in t) return orange
        if ("friends" in t) return indigo
        if ("replay" in t) return green
        val digits = t.filter { it.isDigit() }.toIntOrNull()
        return cycle[abs(digits ?: stableHash(t)) % cycle.size]
    }

    /** Two colours (a mood) grown into five. */
    fun base(pair: List<Color>): List<Color> {
        val a = pair.firstOrNull() ?: Color(0xFF2F6BFF)
        val b = pair.lastOrNull() ?: a
        return listOf(a, b, b.blend(Color.White, 0.4f), a.blend(Color.Black, 0.15f), b.blend(Color.Black, 0.2f))
    }

    /** Dark and light steps, so the blobs have a shadow and a highlight rather than one flat colour. */
    fun contrast(base: List<Color>): List<Color> {
        fun at(i: Int) = base[i % base.size]
        return listOf(at(3).blend(Color.Black, 0.62f), at(1), at(2).blend(Color.White, 0.45f), at(0), at(0).blend(Color.Black, 0.35f))
    }

    /** 0…1, steady for a title, so every card drifts differently but a mix always looks the same. */
    fun seed(title: String): Float {
        var h = stableHash(title.trim().lowercase())
        h = h xor (h ushr 16); h *= 0x45d9f3b; h = h xor (h ushr 16); h *= 0x45d9f3b; h = h xor (h ushr 16)
        return ((h and 0x7fffffff) % 1000) / 1000f
    }

    private fun stableHash(s: String): Int {
        var h = 2166136261L
        for (b in s.encodeToByteArray()) h = ((h xor (b.toLong() and 0xFF)) * 16777619L) and 0xFFFFFFFFL
        return (h and 0x7fffffff).toInt()
    }

    /** "Chill Mix" -> ("Chill", "Mix"); "My Mix 1" -> ("My Mix", "1"). */
    fun split(title: String): Pair<String, String?> {
        val words = title.trim().split(" ").filter { it.isNotEmpty() }
        val last = words.lastOrNull()
        if (words.size >= 2 && last != null && (last.equals("Mix", ignoreCase = true) || last.all { it.isDigit() })) {
            return words.dropLast(1).joinToString(" ") to last
        }
        return title.trim() to null
    }
}

internal fun Color.blend(other: Color, amount: Float): Color = Color(
    red = red + (other.red - red) * amount,
    green = green + (other.green - green) * amount,
    blue = blue + (other.blue - blue) * amount,
)

// MARK: - Fluid art

/**
 * The glowing blob backdrop: soft radial pools of the mix's colours drifting slowly over a dark
 * base. The drift is read only in the draw pass, so it repaints the card without recomposing it.
 * How far and how fast the pools move is the Liquidity setting; Battery Saver and a hot phone
 * leave them still.
 */
@Composable
internal fun PrismFluid(palette: List<Color>, seed: Float, modifier: Modifier = Modifier, animated: Boolean = true) {
    val liquidity by VeloraAppearance.liquidity.collectAsStateWithLifecycle()
    val powerSave by VeloraAppearance.powerSave.collectAsStateWithLifecycle()
    val thermalHot by VeloraAppearance.thermalHot.collectAsStateWithLifecycle()
    val runs = animated && !powerSave && !thermalHot && liquidity > 0.02f
    // One slow turn of the whole drift; the speed is the period, so the Liquidity slider changes it.
    val periodMs = (26_000f - 17_000f * liquidity).toInt().coerceAtLeast(6_000)
    val phase: State<Float> = if (runs) {
        rememberInfiniteTransition(label = "prismFluid").animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Restart),
            label = "prismPhase",
        )
    } else remember { object : State<Float> { override val value = seed } }
    val reach = 0.12f + 0.3f * liquidity
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = (phase.value + seed) * 2f * PI.toFloat()
        drawRect(palette[4])
        for (i in 0 until 4) {
            val k = i.toFloat()
            val color = palette[(i + 1) % palette.size]
            val cx = w * (0.5f + reach * sin(t * (1f + (i % 2)) + k * 1.7f + seed * 6f))
            val cy = h * (0.5f + reach * cos(t * (1f + ((i + 1) % 2)) + k * 2.3f + seed * 4f))
            val radius = w * (0.78f + 0.08f * i)
            drawCircle(
                brush = Brush.radialGradient(
                    0f to color.copy(alpha = 0.95f), 0.55f to color.copy(alpha = 0.5f), 1f to Color.Transparent,
                    center = Offset(cx, cy), radius = radius, tileMode = TileMode.Clamp,
                ),
                radius = radius, center = Offset(cx, cy),
            )
        }
        // The shadowed pool: a dark one off-centre, so the blob has depth.
        val dx = w * (0.5f + reach * 0.8f * cos(t + seed * 3f))
        val dy = h * (0.55f + reach * 0.8f * sin(t * 2f + seed))
        drawCircle(
            brush = Brush.radialGradient(0f to palette[0].copy(alpha = 0.85f), 1f to Color.Transparent, center = Offset(dx, dy), radius = w * 0.62f),
            radius = w * 0.62f, center = Offset(dx, dy),
        )
    }
}

@Composable
internal fun PrismFluid(title: String, modifier: Modifier = Modifier) {
    val palette = remember(title) { PrismPalette.contrast(PrismPalette.base(title)) }
    PrismFluid(palette, remember(title) { PrismPalette.seed(title) }, modifier)
}

@Composable
internal fun PrismFluid(pair: List<Color>, key: String, modifier: Modifier = Modifier) {
    val palette = remember(pair, key) { PrismPalette.contrast(PrismPalette.base(pair)) }
    PrismFluid(palette, remember(key) { PrismPalette.seed(key) }, modifier)
}

/** Rows sliding off the side edges fade out into the background instead of being cut off hard. */
internal fun Modifier.prismEdgeFade(): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithCache {
        val brush = Brush.horizontalGradient(
            0f to Color.Transparent, 0.07f to Color.Black, 0.93f to Color.Black, 1f to Color.Transparent,
        )
        onDrawWithContent {
            drawContent()
            drawRect(brush, blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
        }
    }

// MARK: - Top Picks card

/**
 * A Top Picks card as Prism draws it: the label above, then a 3:4 card. Stations, moods and mixes
 * are fluid blobs with the name big in the middle and a line at the foot; releases and artists show
 * their picture with its lower edge running on, out of focus, behind the caption.
 */
@Composable
internal fun PrismPickCard(
    pick: TopPick,
    eyebrow: String,
    title: String,
    blobColors: List<Color>?,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(eyebrow, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.75f).clip(shape)
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), shape),
        ) {
            when (pick.kind) {
                TopPickKind.REPLAY -> RewrapCardArt(pick.images, rewrapYear(), title, Modifier.fillMaxSize())
                TopPickKind.PERSONAL_STATION ->
                    if (pick.hasCollage) CoverCollage(pick.images, Modifier.fillMaxSize()) else PrismBlobCard(title, fluidKey = "Made for you Station", moodPair = null)
                TopPickKind.DISCOVERY_STATION ->
                    if (pick.hasCollage) CoverCollage(pick.images, Modifier.fillMaxSize()) else PrismBlobCard(title, fluidKey = "Discover Mix", moodPair = null)
                TopPickKind.MOOD -> MoodGlassCard(title, "", blobColors ?: listOf(Color(0xFF3A6EA5), Color(0xFF8E5EA2)), Modifier.fillMaxSize())
                TopPickKind.NEW_RELEASE_MIX -> PrismBlobCard(title, fluidKey = title, moodPair = null)
                else -> PrismPhotoCard(pick.images.firstOrNull(), eyebrow, title)
            }
        }
    }
}

@Composable
private fun PrismBlobCard(name: String, fluidKey: String, moodPair: List<Color>?) {
    Box(Modifier.fillMaxSize()) {
        if (moodPair != null) PrismFluid(moodPair, name, Modifier.fillMaxSize()) else PrismFluid(fluidKey, Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.6f to Color.Transparent, 0.78f to Color.Black.copy(alpha = 0.16f), 1f to Color.Black.copy(alpha = 0.42f)),
            ),
        )
        val (head, tail) = PrismPalette.split(name)
        Column(Modifier.align(Alignment.Center).padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(head, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 38.sp)
            if (tail != null) Text(tail, fontSize = 34.sp, color = Color.White.copy(alpha = 0.92f), textAlign = TextAlign.Center)
        }
        Text("Music", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.95f), modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 16.dp)) {
            Text("Made for You", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
            Text(prismDescription(name, moodPair != null), fontSize = 13.sp, color = Color.White.copy(alpha = 0.88f), maxLines = 2)
        }
    }
}

private fun prismDescription(name: String, mood: Boolean): String {
    val t = name.lowercase()
    return when {
        "new music" in t || "new release" in t -> "Fresh releases picked for you, updated often."
        "chill" in t -> "Laid-back tracks to unwind to, picked from what you love."
        "friends" in t -> "Songs to share with friends, tuned to your taste."
        "get up" in t -> "High-energy tracks to get you moving."
        "favorite" in t || "favourite" in t -> "The songs you keep coming back to, all in one mix."
        "replay" in t -> "Your recent listening, ready to play again."
        mood -> "A mood picked from what you listen to."
        else -> "A mix made just for you, from the music you love."
    }
}

/** A release or an artist: the picture's lower edge runs on, out of focus, behind the caption. */
@Composable
private fun PrismPhotoCard(image: String?, eyebrow: String, title: String) {
    Box(Modifier.fillMaxSize().background(Color(0xFF111111))) {
        AsyncImage(
            model = image.artworkAt(120), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.25f; scaleY = 1.25f }.blur(26.dp),
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))))
        Column(Modifier.fillMaxSize()) {
            AsyncImage(
                model = image.artworkAt(CARD_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
            Column(Modifier.padding(horizontal = 14.dp).padding(top = 10.dp)) {
                Text(eyebrow, fontSize = 13.sp, color = Color.White.copy(alpha = 0.62f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// MARK: - Shelves

@Composable
private fun PrismHeader(shelf: HomeShelf) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 10.dp)) {
        Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 2)
        if (shelf.subtitle.isNotBlank()) {
            Text(localizeShelfSubtitle(shelf.subtitle), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** Only real mixes get the glowing blobs; "Albums for you" and the like keep their covers. */
private fun HomeShelf.isMix(): Boolean {
    val t = title.lowercase()
    if ("album" in t || "single" in t || "video" in t || "playlist" in t) return false
    return "mix" in t || "made for" in t || "daily" in t || "discover" in t
}

@Composable
internal fun PrismRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        PrismHeader(shelf)
        when {
            shelf.isMostlySongs -> PrismSongPages(shelf.items, width, open, hold)
            shelf.isMix() -> PrismRun(shelf.items, 12.dp) { item -> PrismBlobTile(item, open, hold) }
            else -> PrismRun(shelf.items, 14.dp) { item -> PrismCoverCard(item, open, hold) }
        }
    }
}

@Composable
internal fun PrismHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    if (shelf.items.isNotEmpty()) PrismRow(style, shelf, 0, width, open, hold)
}

@Composable
private fun PrismRun(items: List<ShelfItem>, spacing: Dp, card: @Composable (ShelfItem) -> Unit) {
    LazyRow(
        modifier = Modifier.prismEdgeFade(),
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
    ) {
        itemsIndexed(items) { _, item -> card(item) }
    }
}

@Composable
private fun Modifier.tile(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

@Composable
private fun PrismCaption(item: ShelfItem) {
    Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
    val sub = localizeCardSubtitle(item.subtitle)
    if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** A cover, with its name and artist under it. */
@Composable
private fun PrismCoverCard(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.width(150.dp).tile(item, open, hold), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(150.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), shape),
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) { PrismCaption(item) }
    }
}

/** A mix: the glowing blob with its name, and the name and artists below. */
@Composable
private fun PrismBlobTile(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.width(150.dp).tile(item, open, hold), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(150.dp).clip(shape)) {
            PrismFluid(item.title, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.22f))))
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Music", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.9f))
                Text(item.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) { PrismCaption(item) }
    }
}

/** Songs: four to a page, a hairline between rows, a "⋮" on each; the next page peeks in. */
@Composable
private fun PrismSongPages(items: List<ShelfItem>, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    SidewaysPages(items, 4, width - Gutter * 2 - 28.dp, spacing = 12.dp) { _, page ->
        Column {
            page.forEachIndexed { position, item ->
                Row(Modifier.fillMaxWidth().tile(item, open, hold).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = item.thumbnailUrl.artworkAt(ROW_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { PrismCaption(item) }
                    if (hold != null) {
                        IconButton(onClick = { hold(item) }, modifier = Modifier.size(40.dp, 40.dp)) {
                            Icon(Icons.Rounded.MoreVert, "More for ${item.title}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (position < page.size - 1) {
                    Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(0.5.dp).background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)))
                }
            }
        }
    }
}
