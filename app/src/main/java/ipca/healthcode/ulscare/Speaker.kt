package ipca.healthcode.ulscare

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log

// Leitura em voz alta de qualquer ecrã (TextToSpeech do Android, funciona sem Internet).
object Speaker {

    private var tts : TextToSpeech? = null
    private var isReady = false

    fun init(context : Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = LOCALE_PT
                isReady = true
            } else {
                Log.w(TAG, "TextToSpeech não ficou disponível")
            }
        }
    }

    fun speak(text : String) {
        if (!isReady) return
        if (tts?.isSpeaking == true) {
            // tocar outra vez no botão pára a leitura
            tts?.stop()
            return
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ulscare")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
