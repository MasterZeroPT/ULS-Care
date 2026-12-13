package ipca.healthcode.ulscare.ui.senior

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

// Reconhecimento de voz Android em português de Portugal (pt-PT) para o perfil Sénior.
// Sempre encerrado em destroy() no onDispose do Composable.
class SeniorVoiceRecognizer(
    context : Context,
    private val onListeningChanged : (Boolean) -> Unit,
    private val onPartialText : (String) -> Unit,
    private val onFinalText : (String) -> Unit,
    private val onError : (String) -> Unit,
) {
    private val appContext = context.applicationContext
    private var recognizer : SpeechRecognizer? = null

    val isAvailable : Boolean
        get() = runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)

    fun startListening() {
        if (!isAvailable) {
            onError("O reconhecimento de voz não está disponível neste telemóvel. Pode escrever abaixo.")
            return
        }
        stopListening()
        val sr = runCatching { SpeechRecognizer.createSpeechRecognizer(appContext) }.getOrNull()
        if (sr == null) {
            onError("Não foi possível iniciar o microfone. Pode escrever a sua dúvida abaixo.")
            return
        }
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params : Bundle?) {
                onListeningChanged(true)
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB : Float) = Unit
            override fun onBufferReceived(buffer : ByteArray?) = Unit

            override fun onEndOfSpeech() {
                onListeningChanged(false)
            }

            override fun onError(error : Int) {
                onListeningChanged(false)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Não foi possível captar áudio. Tente novamente ou escreva."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permita o microfone para falar ou escreva abaixo."
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "Não ouvi nenhuma frase. Toque no microfone e fale com calma."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Sem ligação para reconhecimento de voz. Pode escrever a sua dúvida abaixo."
                    else -> "Não foi possível ouvir agora. Pode tentar outra vez ou escrever abaixo."
                }
                onError(msg)
            }

            override fun onResults(results : Bundle?) {
                onListeningChanged(false)
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (text.isNotBlank()) onFinalText(text)
            }

            override fun onPartialResults(partialResults : Bundle?) {
                val text = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (text.isNotBlank()) onPartialText(text)
            }

            override fun onEvent(eventType : Int, params : Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-PT")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-PT")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching {
            onListeningChanged(true)
            sr.startListening(intent)
        }.onFailure {
            onListeningChanged(false)
            onError("Não foi possível ligar o microfone. Pode escrever abaixo.")
        }
    }

    fun stopListening() {
        runCatching { recognizer?.stopListening() }
        onListeningChanged(false)
    }

    fun destroy() {
        runCatching {
            recognizer?.cancel()
            recognizer?.destroy()
        }
        recognizer = null
        onListeningChanged(false)
    }
}
