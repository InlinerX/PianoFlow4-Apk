package de.pianoflow.ui.practice

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Metronom mit Taktanzeige (4/4, erster Schlag betont). */
@Composable
fun MetronomeCard() {
    var bpm by remember { mutableIntStateOf(80) }
    var on by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(-1) }
    LaunchedEffect(on) {
        if (!on) { beat = -1; return@LaunchedEffect }
        val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        try {
            var i = 0
            while (true) {
                tg.startTone(if (i % 4 == 0) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, 60)
                beat = i % 4
                i++
                delay(60000L / bpm)
            }
        } finally { tg.release() }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("🥁 Metronom · $bpm BPM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { bpm = (bpm - 5).coerceAtLeast(30) }) { Text("−5") }
                Slider(value = bpm.toFloat(), onValueChange = { bpm = it.toInt() }, valueRange = 30f..220f, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { bpm = (bpm + 5).coerceAtMost(220) }) { Text("+5") }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text((0..3).joinToString("  ") { if (it == beat) "●" else "○" }, style = MaterialTheme.typography.titleLarge)
                Button(onClick = { on = !on }) { Text(if (on) "⏹ Stopp" else "▶ Start") }
            }
        }
    }
}
