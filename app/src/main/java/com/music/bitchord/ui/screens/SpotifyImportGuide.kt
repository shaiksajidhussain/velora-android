package com.music.bitchord.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Whether the "Import from Spotify" guide is open. Raised from the Library's link. */
object SpotifyImportGuideState {
    var visible by mutableStateOf(false)
}

private const val TRANSFER_URL = "https://www.tunemymusic.com/transfer/spotify-to-youtube-music"

private val STEPS = listOf(
    "Tap “Open Tune My Music” below. It opens in your browser, so the Spotify and Google logins work normally.",
    "Pick Spotify as the source and sign in on Spotify’s own page. Choose the playlists you want to bring across.",
    "Pick YouTube Music as the destination and sign in with the same Google account you use in VELORA.",
    "Start the transfer and wait for it to finish. Songs that can’t be matched are listed there.",
    "Come back to VELORA, open Library and pull down to refresh. Your playlists appear with the rest.",
)

/**
 * How to move a Spotify playlist into VELORA.
 *
 * VELORA lists the playlists of the YouTube Music account it is signed in to, so
 * the move happens on that account: a transfer service puts the playlist on
 * YouTube Music, and VELORA then shows it. The user signs in to Spotify and
 * Google on those services' own pages; nothing here handles a password.
 */
@Composable
fun SpotifyImportGuideHost() {
    if (!SpotifyImportGuideState.visible) return
    val context = LocalContext.current
    val close = { SpotifyImportGuideState.visible = false }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Import from Spotify") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Bring a Spotify playlist into VELORA in a few steps. You need to be signed in to YouTube Music in VELORA first.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                STEPS.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${index + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(step, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "Tune My Music is a separate service and its free plan has a limit on songs. VELORA never sees your Spotify password. " +
                        "You can also do the same inside the YouTube Music app: Profile → Settings → Privacy & data → Transfer playlists from other apps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TRANSFER_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure { if (it !is ActivityNotFoundException) throw it }
                close()
            }) { Text("Open Tune My Music") }
        },
        dismissButton = { TextButton(onClick = close) { Text("Close") } },
    )
}
