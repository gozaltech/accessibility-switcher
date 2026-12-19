package org.gozaltech.a11yswitcher.ui.speech

import android.content.Context
import android.speech.tts.Voice
import androidx.annotation.StringRes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.data.AudioStream
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.feedback.Speaker
import org.gozaltech.a11yswitcher.feedback.TtsEngines
import org.gozaltech.a11yswitcher.ui.AppViewModel
import org.gozaltech.a11yswitcher.ui.components.Choice
import javax.inject.Inject

data class SpeechUiState(
    val engines: List<Choice<String?>> = emptyList(),
    val engine: String? = null,
    val voices: List<Choice<String?>> = emptyList(),
    val voice: String? = null,
    val rate: Float = 1f,
    val pitch: Float = 1f,
    val stream: AudioStream = AudioStream.ACCESSIBILITY,
)

@HiltViewModel
class SpeechViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        repo: SettingsRepository,
    ) : AppViewModel(repo) {
        private val engines =
            withDefault(
                R.string.speech_engine_default,
                TtsEngines.installed(context).map { Choice(it.packageName, it.label) },
            )
        private val voices = MutableStateFlow<List<Voice>>(emptyList())
        private var speaker = createSpeaker()

        val uiState: StateFlow<SpeechUiState> = combine(settings, voices, ::toUiState).asState(SpeechUiState())

        fun setEngine(engine: String?) {
            update { it.copy(ttsEngine = engine, ttsVoice = null) }
            voices.value = emptyList()
            speaker.release()
            speaker = createSpeaker()
        }

        fun apply(transform: (SwitcherSettings) -> SwitcherSettings) {
            update(transform)
            speaker.reconfigure()
        }

        fun test() = speaker.speak(context.getString(R.string.speech_sample))

        override fun onCleared() = speaker.release()

        private fun createSpeaker() =
            Speaker(context, { settings.value }) { voices.value = it.voices() }.also(Speaker::init)

        private fun toUiState(
            settings: SwitcherSettings,
            voices: List<Voice>,
        ) = SpeechUiState(
            engines = engines,
            engine = settings.ttsEngine,
            voices =
                withDefault(
                    R.string.speech_voice_default,
                    voices
                        .sortedWith(
                            compareBy({ it.locale.displayName }, { it.name }),
                        ).map { Choice(it.name, label(it)) },
                ),
            voice = settings.ttsVoice,
            rate = settings.ttsRate,
            pitch = settings.ttsPitch,
            stream = settings.audioStream,
        )

        private fun withDefault(
            @StringRes label: Int,
            choices: List<Choice<String>>,
        ): List<Choice<String?>> = listOf(Choice<String?>(null, context.getString(label))) + choices

        private fun label(voice: Voice): String {
            val label = context.getString(R.string.speech_voice_label, voice.locale.displayName, voice.name)
            return if (voice.isNetworkConnectionRequired) {
                context.getString(R.string.speech_voice_network, label)
            } else {
                label
            }
        }
    }
