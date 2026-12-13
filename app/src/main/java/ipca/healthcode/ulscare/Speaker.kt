package ipca.healthcode.ulscare

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Leitura em voz alta de qualquer ecrã (TextToSpeech do Android, funciona sem Internet).
object Speaker {

    private var tts : TextToSpeech? = null
    private var isReady = false
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking : StateFlow<Boolean> = _isSpeaking.asStateFlow()

    fun init(context : Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = LOCALE_PT
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId : String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId : String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId : String?) {
                        _isSpeaking.value = false
                    }

                    override fun onStop(utteranceId : String?, interrupted : Boolean) {
                        _isSpeaking.value = false
                    }
                })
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
            _isSpeaking.value = false
            return
        }
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ulscare")
        _isSpeaking.value = (result == TextToSpeech.SUCCESS)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _isSpeaking.value = false
    }
}
