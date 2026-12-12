package app.kozica.voice

import android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS
import android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED
import java.util.Locale

/** What the chooser needs of one of the engine's voices, so it can be tested without an engine. */
data class VoiceCandidate(
    val name: String,
    val locale: Locale,
    val networkRequired: Boolean,
    val features: Set<String> = emptySet(),
    val quality: Int = 0,
)

/** The engine as the chooser sees it: its voices, and the one it would use by default. */
interface VoiceEngine {
    val voices: List<VoiceCandidate>
    val defaultVoice: String?
}

/**
 * ADR-0008's amendment and docs/phase-7d.md § 4: a voice in [language] that runs on the phone, or none. One that
 * needs the network, synthesises over it, or whose data is not on the phone yet is refused, and so is every
 * other language's. Of the rest, the engine's default first, then the [language]'s own country, then quality.
 */
fun chooseOfflineVoice(
    engine: VoiceEngine,
    language: Locale,
): VoiceCandidate? =
    engine.voices
        .filter { it.locale.sameLanguage(language) && it.offline }
        .maxWithOrNull(
            compareBy<VoiceCandidate> { it.name == engine.defaultVoice }
                .thenBy { it.locale.sameCountry(language) }
                .thenBy { it.quality },
        )

// Engines may report "pol" and "POL" where the app's locale says "pl" and "PL".
private fun Locale.sameLanguage(other: Locale): Boolean =
    language.isNotEmpty() && (language == other.language || iso3Language?.equals(other.iso3Language) == true)

private fun Locale.sameCountry(other: Locale): Boolean =
    other.country.isNotEmpty() && (country == other.country || iso3Country?.equals(other.iso3Country) == true)

private val Locale.iso3Language: String?
    get() = runCatching { isO3Language }.getOrNull()?.takeIf { it.isNotEmpty() }

// isO3Country throws for a region that is already three letters, where isO3Language returns it as it is.
private val Locale.iso3Country: String?
    get() = country.takeIf { it.length == 3 } ?: runCatching { isO3Country }.getOrNull()?.takeIf { it.isNotEmpty() }

private val VoiceCandidate.offline: Boolean
    get() = !networkRequired && KEY_FEATURE_NETWORK_SYNTHESIS !in features && KEY_FEATURE_NOT_INSTALLED !in features

/**
 * The language the sentences come out in: the first of [locales] that the app ships, else English, as Android
 * picks the app's strings, so the voice never reads one language's sentence in another's voice.
 */
fun spokenLanguage(
    locales: List<Locale>,
    shipped: List<String>,
): Locale =
    locales.firstOrNull { locale ->
        shipped.any { it.substringBefore('-').equals(locale.language, ignoreCase = true) }
    } ?: Locale.ENGLISH
