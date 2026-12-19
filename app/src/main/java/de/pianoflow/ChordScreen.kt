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

private val ROOTS = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B", "H")
private val TYPES = listOf(
    Triple("Dur", "", listOf(0, 4, 7)), Triple("Moll", "m", listOf(0, 3, 7)), Triple("Septakkord", "7", listOf(0, 4, 7, 10)),
    Triple("Große Septime", "maj7", listOf(0, 4, 7, 11)), Triple("Moll-Septime", "m7", listOf(0, 3, 7, 10)),
    Triple("Vermindert", "dim", listOf(0, 3, 6)), Triple("Sus4", "sus4", listOf(0, 5, 7)), Triple("Quinte", "5", listOf(0, 7)),
)

/** Akkord-Lexikon: Grundton und Art wählen, Töne ansehen und anhören. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordScreen(onBack: () -> Unit) {
    var root by rememberSaveable { mutableIntStateOf(0) }
    var type by rememberSaveable { mutableIntStateOf(0) }
    var inv by rememberSaveable { mutableIntStateOf(0) }
    val (typeName, suffix, steps) = TYPES[type]
    val base = steps.map { 60 + root + it }
    val k = inv.coerceAtMost(steps.size - 1)
    val voiced = base.drop(k) + base.take(k).map { it + 12 }
    val notes = voiced.map { ROOTS[it % 12] }
    val pcs = base.map { it % 12 }.toSet()
    Scaffold(topBar = { TopAppBar(title = { Text("🎹 Akkord-Lexikon") }, navigationIcon = { TextButton(onClick = onBack) { Text("Zurück") } }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Grundton", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ROOTS.forEachIndexed { i, r -> FilterChip(selected = root == i, onClick = { root = i }, label = { Text(r) }) }
            }
            Text("Art", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TYPES.forEachIndexed { i, t -> FilterChip(selected = type == i, onClick = { type = i }, label = { Text(t.first) }) }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ROOTS[root] + suffix, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("$typeName: " + notes.joinToString(" – "), style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Grundstellung", "1. Umkehrung", "2. Umkehrung").take(steps.size).forEachIndexed { i, n ->
                            FilterChip(selected = k == i, onClick = { inv = i }, label = { Text(n) })
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        (0..11).forEach { pc ->
                            val on = pc in pcs
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(4.dp))
                                .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant).padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center) {
                                Text(ROOTS[pc], style = MaterialTheme.typography.labelSmall,
                                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { MiniSynth.play(voiced) }, modifier = Modifier.weight(1f)) { Text("🔊 Zusammen") }
                        OutlinedButton(onClick = { MiniSynth.arpeggio(voiced) }, modifier = Modifier.weight(1f)) { Text("🎶 Nacheinander") }
                    }
                }
            }
        }
    }
}
