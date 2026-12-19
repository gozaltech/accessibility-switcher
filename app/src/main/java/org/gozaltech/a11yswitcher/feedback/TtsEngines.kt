package org.gozaltech.a11yswitcher.feedback

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.speech.tts.TextToSpeech

data class TtsEngine(
    val packageName: String,
    val label: String,
)

object TtsEngines {
    fun installed(context: Context): List<TtsEngine> {
        val pm = context.packageManager
        return pm
            .queryTtsServices()
            .map { TtsEngine(it.serviceInfo.packageName, it.loadLabel(pm).toString()) }
            .distinctBy(TtsEngine::packageName)
            .sortedBy { it.label.lowercase() }
    }

    private fun PackageManager.queryTtsServices(): List<ResolveInfo> {
        val intent = Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            queryIntentServices(intent, 0)
        }
    }
}
