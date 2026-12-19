package de.pianoflow.ui.roulette

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.pianoflow.data.Library
import de.pianoflow.domain.Difficulty
import de.pianoflow.domain.Song

private val CHALLENGES = listOf(
    "Nur mit der rechten Hand", "Langsam: etwa 70 % vom Tempo", "Einmal komplett ohne Fehler",
    "Zweimal hintereinander", "Mit dem Metronom aus dem Übungs-Fenster", "Einmal, ohne auf die Tasten zu schauen",
)

/** Das Los entscheidet: zufälliges Lied nach Stufe, dazu eine kleine Aufgabe. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouletteScreen(onBack: () -> Unit, onOpenSong: (String) -> Unit) {
    val songs by Library.songs.collectAsState()
    var level by rememberSaveable { mutableStateOf("Alle") }
    var picked by remember { mutableStateOf<Song?>(null) }
    var challenge by remember { mutableStateOf("") }
    var spins by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf(listOf<Song>()) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("🎲 Lieder-Roulette") }, navigationIcon = { TextButton(onClick = onBack) { Text("Zurück") } })
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Weißt du nicht, was du spielen sollst? Lass das Los entscheiden.", style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Alle", "Leicht", "Mittel", "Schwer").forEach { l ->
                    FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l) })
                }
            }
            Button(onClick = {
                val pool = songs.filter { level == "Alle" || it.difficulty.label == level }
                if (pool.isNotEmpty()) { val s = pool.random(); picked = s; challenge = CHALLENGES.random(); spins++; history = (listOf(s) + history.filter { it.id != s.id }).take(6) }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (picked == null) "🎲 Lied ziehen" else "🎲 Nochmal ziehen") }
            picked?.let { s ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${s.genre} · ${s.difficulty.label}", style = MaterialTheme.typography.bodyMedium)
                        Text("🎯 Aufgabe: $challenge", style = MaterialTheme.typography.bodyLarge)
                        Button(onClick = { onOpenSong(s.id) }, modifier = Modifier.fillMaxWidth()) { Text("Lied öffnen") }
                    }
                }
            }
            if (spins > 0) Text("Gezogen: $spins", style = MaterialTheme.typography.bodySmall)
            if (history.size > 1) {
                Text("Zuletzt gezogen", style = MaterialTheme.typography.labelLarge)
                history.drop(1).forEach { h -> TextButton(onClick = { onOpenSong(h.id) }) { Text(h.title + " · " + h.difficulty.label) } }
            }
        }
    }
}
