package app.kozica.voice

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import app.kozica.data.routes.Announcement
import app.kozica.ui.settings.AppLanguage
import app.kozica.ui.settings.inAppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Whether the phone has an offline voice in the app's language, as of the last check (docs/phase-7d.md § 4). */
enum class VoiceAvailability { UNKNOWN, AVAILABLE, UNAVAILABLE }

/** The voice as Following and Settings use it; every call on the main thread. */
interface Speaker {
    val availability: StateFlow<VoiceAvailability>

    /** Checks for an offline voice again, without keeping the engine. */
    fun check()

    /**
     * Keeps the engine for [keeper] while it follows a Route in Cycling with the voice on, checking it again; the map
     * and the recording each keep it on their own, so either can let go first.
     */
    fun open(keeper: Any)

    /** Lets the engine go once no keeper is left and what is queued has been said. */
    fun close(keeper: Any)

    /** Says [announcement] if [aloud], and logs it either way with the line's [metres]. */
    fun say(
        announcement: Announcement,
        metres: Double?,
        aloud: Boolean,
    )

    /** Stops what is being said and drops what is queued: the mute. */
    fun hush()

    object None : Speaker {
        override val availability: StateFlow<VoiceAvailability> = MutableStateFlow(VoiceAvailability.UNKNOWN)

        override fun check() = Unit

        override fun open(keeper: Any) = Unit

        override fun close(keeper: Any) = Unit

        override fun say(
            announcement: Announcement,
            metres: Double?,
            aloud: Boolean,
        ) = Unit

        override fun hush() = Unit
    }
}

/**
 * The phone's own text-to-speech engine, asked only for an offline voice (ADR-0008's amendment). The engine is
 * another app, bound while a check or a Following needs it and let go after.
 */
class PhoneVoice(
    context: Context,
) : Speaker {
    private val context = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes =
        AudioAttributes
            .Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    private val focus =
        AudioFocusRequest
            .Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attributes)
            .build()

    private val _availability = MutableStateFlow(VoiceAvailability.UNKNOWN)
    override val availability: StateFlow<VoiceAvailability> = _availability.asStateFlow()

    private var engine: TextToSpeech? = null
    private var ready = false
    private val keepers = mutableSetOf<Any>()
    private val kept get() = keepers.isNotEmpty()
    private val speaking = Utterances()
    private var utterances = 0
    private var binds = 0

    override fun check() {
        if (engine == null) {
            bind()
        } else if (ready) {
            choose()
        }
    }

    override fun open(keeper: Any) {
        keepers += keeper
        check()
    }

    override fun close(keeper: Any) {
        keepers -= keeper
        if (speaking.idle) release()
    }

    override fun say(
        announcement: Announcement,
        metres: Double?,
        aloud: Boolean,
    ) {
        val sentence = context.inAppLanguage().resources.sentenceOf(announcement)
        val tts = engine
        val outcome =
            when {
                !aloud -> "silent"
                tts == null || !ready || _availability.value != VoiceAvailability.AVAILABLE -> "unavailable"
                // A call in progress refuses it, and then nothing is said (docs/phase-7d.md § 4).
                audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> "refused"
                else -> {
                    val params =
                        Bundle().apply {
                            putString(
                                TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS,
                                "false",
                            )
                        }
                    val id = "kozica-${utterances++}"
                    speaking.started(id)
                    if (tts.speak(sentence, TextToSpeech.QUEUE_ADD, params, id) == TextToSpeech.SUCCESS) {
                        // An engine that dies mid-sentence calls nothing back, and the focus would be held for good.
                        main.postDelayed({ finished(id) }, STALLED_MILLIS)
                        "said"
                    } else {
                        finished(id)
                        "failed"
                    }
                }
            }
        logVoice(sentence, metres, outcome)
    }

    override fun hush() {
        engine?.stop()
        stopped()
    }

    private fun bind() {
        ready = false
        val bound = ++binds
        val tts =
            TextToSpeech(context) { status ->
                main.post {
                    if (bound != binds || engine == null) return@post
                    if (status == TextToSpeech.SUCCESS) {
                        ready = true
                        choose()
                    } else {
                        _availability.value = VoiceAvailability.UNAVAILABLE
                        engine?.shutdown()
                        engine = null
                        ready = false
                        stopped()
                    }
                }
            }
        tts.setAudioAttributes(attributes)
        tts.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    main.post { finished(utteranceId) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    main.post { finished(utteranceId) }
                }

                override fun onError(
                    utteranceId: String?,
                    errorCode: Int,
                ) {
                    main.post { finished(utteranceId) }
                }

                override fun onStop(
                    utteranceId: String?,
                    interrupted: Boolean,
                ) {
                    main.post { finished(utteranceId) }
                }
            },
        )
        engine = tts
    }

    private fun choose() {
        val tts = engine ?: return
        val language =
            spokenLanguage(
                context.inAppLanguage().resources.configuration.locales.let { list ->
                    (0 until list.size()).map(list::get)
                },
                AppLanguage.entries.map { it.tag },
            )
        val voices = runCatching { tts.voices }.getOrNull().orEmpty().associateBy { it.name }
        val chosen = chooseOfflineVoice(engineOf(voices.values, tts), language)?.let { voices[it.name] }
        if (chosen != null && tts.setVoice(chosen) == TextToSpeech.SUCCESS) {
            _availability.value = VoiceAvailability.AVAILABLE
        } else {
            _availability.value = VoiceAvailability.UNAVAILABLE
        }
        if (!kept) release()
    }

    private fun finished(id: String?) {
        if (speaking.ended(id)) stopped()
    }

    private fun stopped() {
        speaking.clear()
        audio.abandonAudioFocusRequest(focus)
        if (!kept) release()
    }

    private fun release() {
        if (kept || !speaking.idle) return
        engine?.shutdown()
        engine = null
        ready = false
    }
}

/** The sentences handed to the engine and not yet over, each ended once whichever callback or timeout comes first. */
internal class Utterances {
    private val pending = mutableSetOf<String>()

    val idle: Boolean get() = pending.isEmpty()

    fun started(id: String) {
        pending += id
    }

    /** Whether [id] was the last one still pending. */
    fun ended(id: String?): Boolean = id != null && pending.remove(id) && pending.isEmpty()

    fun clear() = pending.clear()
}

private const val STALLED_MILLIS = 30_000L

private fun engineOf(
    voices: Collection<Voice>,
    tts: TextToSpeech,
): VoiceEngine =
    object : VoiceEngine {
        override val voices =
            voices.map {
                VoiceCandidate(
                    it.name,
                    it.locale,
                    it.isNetworkConnectionRequired,
                    it.features.orEmpty(),
                    it.quality,
                )
            }
        override val defaultVoice = runCatching { tts.defaultVoice?.name }.getOrNull()
    }

/** "Install a voice": the engine's own install screen, else the system's text-to-speech settings. */
fun Context.openVoiceInstall() {
    val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(install)
    } catch (_: ActivityNotFoundException) {
        try {
            startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Unit
        }
    }
}
