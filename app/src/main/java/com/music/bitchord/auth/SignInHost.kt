package com.music.bitchord.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.music.bitchord.R
import kotlinx.coroutines.delay

/** How many times, and how far apart, the signed-in page is asked who it is. */
private const val AUTO_ATTEMPTS = 10
private const val AUTO_PAUSE_MS = 700L

/**
 * The full-screen Google sign-in: the title row over [YtMusicLoginScreen].
 *
 * A fresh sign-in finishes by itself: once YouTube Music has loaded, the profile
 * it shows is taken, with a spinner over the page meanwhile. "Use this profile"
 * stays for switching channel, and for a sign-in that couldn't be read.
 */
@Composable
fun SignInHost(
    mode: WebSessionMode,
    initialCookie: String?,
    onClose: () -> Unit,
    /** Hands a session over to be checked and stored; answers whether it was. */
    onSession: (CapturedSession, (Boolean) -> Unit) -> Unit,
    onSignedIn: () -> Unit,
) {
    // A counter rather than a flag so a second tap, after a failed first one, is
    // still a new request rather than a value that was already true.
    var captureRequest by remember(mode) { mutableIntStateOf(0) }
    var captureFailed by remember(mode) { mutableStateOf(false) }
    var pageReady by remember(mode) { mutableStateOf(false) }
    var confirming by remember(mode) { mutableStateOf(false) }
    // Still trying on its own. Off for good after one refusal or too many misses.
    var automatic by remember(mode) { mutableStateOf(mode == WebSessionMode.SIGN_IN) }
    var attempts by remember(mode) { mutableIntStateOf(0) }
    var checking by remember(mode) { mutableStateOf(false) }
    val signingIn = automatic && (pageReady || checking)

    LaunchedEffect(mode, pageReady, automatic) {
        if (!pageReady || !automatic) return@LaunchedEffect
        while (attempts < AUTO_ATTEMPTS) {
            if (!checking) {
                attempts++
                captureRequest++
            }
            delay(AUTO_PAUSE_MS)
        }
        if (!checking) automatic = false
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when (mode) {
                            WebSessionMode.SIGN_IN -> stringResource(R.string.sign_in_youtube_music)
                            WebSessionMode.SWITCH_CHANNEL -> stringResource(R.string.choose_profile)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (pageReady && !signingIn) {
                        Text(
                            text = if (captureFailed) {
                                stringResource(R.string.profile_unavailable)
                            } else {
                                stringResource(R.string.switch_profile_hint)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
                if (pageReady && !signingIn) {
                    TextButton(onClick = {
                        captureFailed = false
                        confirming = true
                        captureRequest++
                    }, enabled = !confirming) {
                        Text(
                            if (confirming) stringResource(R.string.checking)
                            else stringResource(R.string.use_this_profile),
                        )
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                YtMusicLoginScreen(
                    mode = mode,
                    initialCookie = initialCookie,
                    captureRequest = captureRequest,
                    onPageReady = { pageReady = it },
                    onCaptureUnavailable = {
                        // A miss while trying alone is expected; the next one follows.
                        if (!automatic) {
                            confirming = false
                            captureFailed = true
                        }
                    },
                    onCaptured = { session ->
                        if (!checking) {
                            checking = true
                            onSession(session) { accepted ->
                                checking = false
                                confirming = false
                                if (accepted) {
                                    onSignedIn()
                                } else {
                                    automatic = false
                                    captureFailed = true
                                }
                            }
                        }
                    },
                )
                if (signingIn) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(
                            Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            CircularProgressIndicator()
                            Text(
                                stringResource(R.string.checking),
                                modifier = Modifier.padding(top = 16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }
        }
    }
}
