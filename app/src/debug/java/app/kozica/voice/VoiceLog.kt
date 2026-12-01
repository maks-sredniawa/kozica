package app.kozica.voice

import android.util.Log
import java.util.Locale

/**
 * One line per sentence under `KozicaVoice`, with its metre on the line, for phase 7d's readings
 * (docs/phase-7d.md, Readings). `outcome` is `said`, or why not: `silent` (muted or switched off),
 * `unavailable`, `refused` (audio focus) or `failed`.
 */
fun logVoice(
    sentence: String,
    metres: Double?,
    outcome: String,
) {
    val at = metres?.let { String.format(Locale.ROOT, "%.0f", it) } ?: "-"
    // JVM unit tests run the debug source set, where android.util.Log is a stub that throws.
    runCatching { Log.i("KozicaVoice", "metres=$at outcome=$outcome sentence=$sentence") }
}
