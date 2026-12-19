package org.gozaltech.a11yswitcher.feedback

import android.media.AudioFormat
import android.media.AudioTrack
import org.gozaltech.a11yswitcher.data.AudioStream
import timber.log.Timber

class Earcons {
    private val tracks = mutableMapOf<Pair<Cue, AudioStream>, AudioTrack>()

    fun play(
        cue: Cue,
        stream: AudioStream,
    ) {
        val track = tracks.getOrPut(cue to stream) { createTrack(ToneSynth.render(cue.tones), stream) }
        try {
            track.stop()
            track.reloadStaticData()
            track.play()
        } catch (e: IllegalStateException) {
            Timber.w(e, "Earcon $cue could not be played")
        }
    }

    fun release() {
        tracks.values.forEach(AudioTrack::release)
        tracks.clear()
    }

    private fun createTrack(
        pcm: ShortArray,
        stream: AudioStream,
    ): AudioTrack =
        AudioTrack
            .Builder()
            .setAudioAttributes(stream.attributes)
            .setAudioFormat(
                AudioFormat
                    .Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(ToneSynth.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            ).setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
            .build()
            .also { it.write(pcm, 0, pcm.size) }
}
