package de.pianoflow.ui.files

import android.net.Uri
import android.widget.EditText
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat

@Composable
fun FilesWithImport(onBack: () -> Unit, onOpenSong: (String) -> Unit) = FilesScreen(onBack, onOpenSong)

/** Eingabefeld, in das die Tastatur (Zwischenablage) Bilder einfügen kann. */
@Composable
fun PasteField(onImage: (Uri) -> Unit) {
    AndroidView(modifier = Modifier.fillMaxWidth(), factory = { ctx ->
        EditText(ctx).apply {
            hint = "📋 Hier tippen, dann Bild in der Tastatur-Zwischenablage antippen"
            setHintTextColor(android.graphics.Color.GRAY)
            ViewCompat.setOnReceiveContentListener(this, arrayOf("image/*")) { _, payload ->
                val clip = payload.clip
                val u = (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri }.firstOrNull()
                if (u == null) payload else { onImage(u); null }
            }
        }
    })
}
