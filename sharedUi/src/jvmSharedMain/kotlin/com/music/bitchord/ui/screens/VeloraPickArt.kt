package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

/*
 * Top Picks art as on iOS 1.0.48: a collage of covers for the stations, frosted glass over a blob for
 * the moods, and the yearly rewrap card that closes the row.
 */

/** Whether a station card has the four covers its collage needs. */
internal val com.music.bitchord.data.model.TopPick.hasCollage: Boolean get() = images.size >= 4

/** Four covers in a 2×2 mosaic, fading to dark at the foot where the caption sits. */
@Composable
internal fun CoverCollage(covers: List<String>, modifier: Modifier = Modifier) {
    Box(modifier.background(Color.Black)) {
        Column(Modifier.fillMaxSize()) {
            for (row in 0..1) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0..1) {
                        AsyncImage(
                            model = covers.getOrNull(row * 2 + col),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.78f)),
            ),
        )
    }
}

/** A mood: its blob of colours with a frosted glass panel carrying the name. */
@Composable
internal fun MoodGlassCard(title: String, line: String, pair: List<Color>, modifier: Modifier = Modifier) {
    Box(modifier) {
        PrismFluid(pair, title, Modifier.fillMaxSize())
        val panel = RoundedCornerShape(18.dp)
        Column(
            Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth()
                .clip(panel)
                .background(Color.White.copy(alpha = 0.16f))
                .border(0.6.dp, Color.White.copy(alpha = 0.28f), panel)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (line.isNotBlank()) Text(line, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** The yearly rewrap: warm brown, a huge faint year, and covers fanned across it. */
@Composable
internal fun RewrapCardArt(covers: List<String>, year: String, title: String, modifier: Modifier = Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFF8A5A3C), Color(0xFF3A2216))))) {
        Text(
            year, fontSize = 150.sp, fontWeight = FontWeight.Black, color = Color.White.copy(alpha = 0.10f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 4.dp),
        )
        Box(Modifier.align(Alignment.Center).padding(bottom = 36.dp)) {
            covers.take(3).forEachIndexed { i, url ->
                val tilt = listOf(-9f, 0f, 9f)[i]
                AsyncImage(
                    model = url, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(start = (i * 38).dp, top = (if (i == 1) 0 else 14).dp)
                        .rotate(tilt)
                        .size3(84)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }
        }
        Text(
            title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2,
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        )
    }
}

private fun Modifier.size3(dp: Int): Modifier = this.size(dp.dp)
