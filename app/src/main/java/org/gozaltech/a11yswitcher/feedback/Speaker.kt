package org.gozaltech.a11yswitcher.feedback

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import timber.log.Timber

class Speaker(
    private val context: Context,
    private val settings: () -> SwitcherSettings,
    private val onReady: (Speaker) -> Unit = {},
) {
    private class Connection(
        val engine: String?,
    ) {
        lateinit var tts: TextToSpeech
    }

    private val main = MainScope()
    private val candidates = ArrayDeque<String?>()
    private var active: TextToSpeech? = null
    private var pending: String? = null
    private var released = false

    fun init() {
        candidates.clear()
        settings().ttsEngine?.let(candidates::addLast)
        candidates.addLast(SYSTEM_DEFAULT)
        connectNext()
    }

    fun speak(
        text: String,
        flush: Boolean = true,
    ) {
        val tts = active
        if (tts == null) {
            pending = if (flush) text else listOfNotNull(pending, text).joinToString(" ")
        } else {
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts.speak(text, mode, null, text.hashCode().toString())
        }
    }

    fun voices(): List<Voice> =
        active
            ?.voices
            .orEmpty()
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features }

    fun reconfigure() {
        active?.let(::configure)
    }

    fun stop() {
        active?.stop()
    }

    fun release() {
        released = true
        active?.shutdown()
        active = null
    }

    private fun connectNext() {
        if (released || candidates.isEmpty()) return
        val connection = Connection(candidates.removeFirst())
        val listener = TextToSpeech.OnInitListener { status -> main.launch { onInit(connection, status) } }
        connection.tts = TextToSpeech(context, listener, connection.engine)
    }

    private fun onInit(
        connection: Connection,
        status: Int,
    ) {
        when {
            released -> connection.tts.shutdown()
            status == TextToSpeech.SUCCESS -> configure(connection.tts)
            else -> fallBack(connection)
        }
    }

    private fun fallBack(connection: Connection) {
        Timber.w("TTS engine ${connection.engine ?: "default"} failed to initialise")
        if (connection.engine == SYSTEM_DEFAULT) {
            connection.tts.engines
                .map { it.name }
                .filterNot { it == settings().ttsEngine }
                .forEach(candidates::addLast)
        }
        connection.tts.shutdown()
        connectNext()
    }

    private fun configure(tts: TextToSpeech) {
        val current = settings()
        tts.setAudioAttributes(current.audioStream.attributes)
        tts.setSpeechRate(current.ttsRate)
        tts.setPitch(current.ttsPitch)
        val chosen = current.ttsVoice?.let { name -> tts.voices?.firstOrNull { it.name == name } }
        (chosen ?: tts.defaultVoice)?.let { tts.voice = it }
        active = tts
        pending?.let(::speak)
        pending = null
        onReady(this)
    }

    private companion object {
        val SYSTEM_DEFAULT: String? = null
    }
}
