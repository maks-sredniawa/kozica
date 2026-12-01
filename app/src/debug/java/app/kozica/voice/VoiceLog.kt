package app.kozica.voice

import android.util.Log
import java.util.Locale

fun logVoice(
    sentence: String,
    metres: Double?,
    outcome: String,
) {
    val at = metres?.let { String.format(Locale.ROOT, "%.0f", it) } ?: "-"
    // JVM unit tests run the debug source set, where android.util.Log is a stub that throws.
    runCatching { Log.i("KozicaVoice", "metres=$at outcome=$outcome sentence=$sentence") }
}
