package com.music.bitchord.ui.velora

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.music.bitchord.ui.components.LocalVoiceSearch

/** Voice search through the phone's own speech input, so the app needs no microphone permission. */
@Composable
fun VoiceSearchHost(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val waiting = remember { mutableStateOf<((String) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (result.resultCode == Activity.RESULT_OK && !words.isNullOrBlank()) waiting.value?.invoke(words)
        waiting.value = null
    }
    val ask = remember(launcher) {
        { onWords: (String) -> Unit ->
            waiting.value = onWords
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a song or artist")
            try {
                launcher.launch(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "This phone has no voice input.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    CompositionLocalProvider(LocalVoiceSearch provides ask, content = content)
}
