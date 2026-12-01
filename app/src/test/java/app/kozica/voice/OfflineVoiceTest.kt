package app.kozica.voice

import android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS
import android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class OfflineVoiceTest {
    private val polish = Locale.forLanguageTag("pl-PL")

    private class FakeEngine(
        override val voices: List<VoiceCandidate>,
        override val defaultVoice: String? = null,
    ) : VoiceEngine

    private fun voice(
        name: String,
        tag: String = "pl-PL",
        network: Boolean = false,
        features: Set<String> = emptySet(),
        quality: Int = 300,
    ) = VoiceCandidate(name, Locale.forLanguageTag(tag), network, features, quality)

    @Test
    fun `refuses a voice that needs the network`() {
        assertNull(chooseOfflineVoice(FakeEngine(listOf(voice("pl-network", network = true))), polish))
    }

    @Test
    fun `refuses a voice that synthesises over the network`() {
        val online = voice("pl-online", features = setOf(KEY_FEATURE_NETWORK_SYNTHESIS))
        assertNull(chooseOfflineVoice(FakeEngine(listOf(online)), polish))
    }

    @Test
    fun `refuses a voice whose data is not on the phone`() {
        val missing = voice("pl-missing", features = setOf(KEY_FEATURE_NOT_INSTALLED))
        assertNull(chooseOfflineVoice(FakeEngine(listOf(missing)), polish))
    }

    @Test
    fun `refuses a voice in another language, even the engine's default`() {
        val english = voice("en-local", tag = "en-GB")
        assertNull(chooseOfflineVoice(FakeEngine(listOf(english), defaultVoice = "en-local"), polish))
    }

    @Test
    fun `picks the offline voice in the app's language over an online one`() {
        val engine =
            FakeEngine(
                listOf(
                    voice("pl-network", network = true, quality = 500),
                    voice("en-local", tag = "en-US"),
                    voice("pl-local"),
                ),
                defaultVoice = "pl-network",
            )
        assertEquals("pl-local", chooseOfflineVoice(engine, polish)?.name)
    }

    @Test
    fun `prefers the engine's default, then the language's own country, then quality`() {
        val austrian = voice("de-at", tag = "de-AT", quality = 400)
        val german = voice("de-de", tag = "de-DE", quality = 200)
        val better = voice("de-de-better", tag = "de-DE", quality = 300)
        val germany = Locale.forLanguageTag("de-DE")
        assertEquals("de-at", chooseOfflineVoice(FakeEngine(listOf(german, austrian), "de-at"), germany)?.name)
        assertEquals("de-de-better", chooseOfflineVoice(FakeEngine(listOf(austrian, german, better)), germany)?.name)
        assertEquals("de-at", chooseOfflineVoice(FakeEngine(listOf(austrian, german)), Locale.GERMAN)?.name)
    }

    @Test
    fun `an engine with no voices has none to give`() {
        assertNull(chooseOfflineVoice(FakeEngine(emptyList()), polish))
    }

    @Test
    fun `the spoken language is the first shipped one, else English`() {
        val shipped = listOf("en", "pl")
        assertEquals("pl", spokenLanguage(listOf(Locale.GERMAN, polish), shipped).language)
        assertEquals("en", spokenLanguage(listOf(Locale.GERMAN), shipped).language)
        assertEquals("en", spokenLanguage(emptyList(), shipped).language)
    }
}
