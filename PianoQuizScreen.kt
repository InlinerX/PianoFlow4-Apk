package de.pianoflow.ui.extra

import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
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

private class Q(val q: String, val right: String, vararg val wrong: String)

private val QUESTIONS = listOf(
    Q("Wie viele Tasten hat ein großes Klavier?", "88", "76", "61", "100"),
    Q("Wie viele davon sind schwarz?", "36", "52", "44", "30"),
    Q("Wie heißt der Ton zwischen A und C?", "H", "D", "E", "F"),
    Q("Wie viele verschiedene Töne hat eine Dur-Tonleiter (ohne die Oktave)?", "7", "5", "8", "12"),
    Q("Was bedeutet „forte“?", "laut", "leise", "schnell", "langsam"),
    Q("Was bedeutet „piano“?", "leise", "laut", "hoch", "schnell"),
    Q("Was bedeutet „Allegro“?", "schnell und lebhaft", "langsam", "sehr laut", "weich"),
    Q("Wie viele Schläge hat ein 3/4-Takt?", "3", "4", "6", "2"),
    Q("Aus wie vielen Tönen besteht ein Dreiklang?", "3", "2", "4", "5"),
    Q("Welcher Schlüssel steht meist bei der rechten Hand?", "Violinschlüssel", "Bassschlüssel", "Taktschlüssel", "Hauptschlüssel"),
    Q("Wie nennt man den Abstand von acht Tönen?", "Oktave", "Quinte", "Terz", "Sekunde"),
    Q("Wie viele Schläge dauert eine ganze Note im 4/4-Takt?", "4", "1", "2", "8"),
    Q("Wie viele Linien hat ein Notensystem?", "5", "4", "6", "3"),
    Q("Was erhöht eine Note um einen Halbton?", "Kreuz (♯)", "Be (♭)", "Auflösungszeichen", "Pause"),
    Q("Welcher Ton ist die Quinte von C?", "G", "F", "E", "A"),
    Q("Was bedeutet „Ritardando“?", "langsamer werden", "schneller werden", "lauter werden", "Pause machen"),
    Q("Wie viele Halbtöne hat eine Oktave?", "12", "8", "10", "7"),
    Q("Wie heißt die tiefste Taste eines großen Klaviers?", "A", "C", "H", "E"),
    Q("Was bedeutet eine Fermate?", "Ton oder Pause länger halten", "Wiederholung", "leiser werden", "Taktwechsel"),
    Q("Welche Terz hat ein Moll-Akkord?", "kleine Terz", "große Terz", "Quarte", "Sekunde"),
    Q("Was bedeutet ein Punkt hinter einer Note?", "Sie dauert die Hälfte länger", "Sie wird kürzer", "Sie wird lauter", "Sie wird wiederholt"),
    Q("Wie viele Achtelnoten passen in eine Viertelnote?", "2", "4", "1", "8"),
)

/** Klavier-Quiz: 12 Fragen zum Wissen rund ums Klavier. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PianoQuizScreen(onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<String?>(null) }
    var best by remember { mutableIntStateOf(0) }
    val order = remember(round) { QUESTIONS.shuffled().take(12) }
    Scaffold(topBar = { TopAppBar(title = { Text("🧠 Klavier-Quiz") }, navigationIcon = { TextButton(onClick = onBack) { Text("Zurück") } }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (idx >= order.size) {
                Text("Geschafft! $score von ${order.size} richtig.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(if (score == order.size) "Perfekt – du bist ein Klavier-Profi! 🏆" else if (score >= order.size / 2) "Stark! Noch eine Runde für die volle Punktzahl?" else "Kein Problem, üben macht den Meister.")
                Text("Bestes Ergebnis: $best", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { round++; idx = 0; score = 0; chosen = null }, modifier = Modifier.fillMaxWidth()) { Text("Neue Runde") }
            } else {
                val q = order[idx]
                val options = remember(round, idx) { (listOf(q.right) + q.wrong).shuffled() }
                Text("Frage ${idx + 1} von ${order.size} · Punkte: $score", style = MaterialTheme.typography.labelLarge)
                LinearProgressIndicator(progress = { idx / order.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text(q.q, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                options.forEach { o ->
                    val c = chosen
                    val label = if (c == null) o else if (o == q.right) "✅ $o" else if (o == c) "❌ $o" else o
                    OutlinedButton(onClick = { if (chosen == null) { chosen = o; if (o == q.right) score++ } }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                }
                if (chosen != null) Button(onClick = { idx++; chosen = null; if (idx >= order.size && score > best) best = score }, modifier = Modifier.fillMaxWidth()) { Text(if (idx + 1 >= order.size) "Ergebnis" else "Weiter") }
            }
        }
    }
}
