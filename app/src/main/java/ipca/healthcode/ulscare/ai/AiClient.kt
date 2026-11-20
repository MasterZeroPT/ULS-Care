package ipca.healthcode.ulscare.ai

import ipca.healthcode.ulscare.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Cliente do servidor de IA (MedGemma) com API compatível com OpenAI:
// POST {AI_BASE_URL}/chat/completions
// O LLM nunca corre no telemóvel e só recebe texto já anonimizado
// ou o nome do medicamento com o texto do folheto oficial.
object AiClient {

    val isConfigured : Boolean
        get() = BuildConfig.AI_BASE_URL.isNotBlank()

    suspend fun chat(system : String, user : String, json : Boolean = false) : String {
        if (!isConfigured) throw IllegalStateException("Servidor de IA não configurado")

        return withContext(Dispatchers.IO) {
            val body = JSONObject()
            body.put("model", BuildConfig.AI_MODEL)
            body.put("temperature", 0.1)
            body.put("messages", JSONArray()
                .put(JSONObject().put("role", "system").put("content", system))
                .put(JSONObject().put("role", "user").put("content", user)))
            if (json) {
                body.put("response_format", JSONObject().put("type", "json_object"))
            }

            val connection = URL(BuildConfig.AI_BASE_URL.trimEnd('/') + "/chat/completions")
                .openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            if (BuildConfig.AI_KEY.isNotBlank()) {
                connection.setRequestProperty("Authorization", "Bearer ${BuildConfig.AI_KEY}")
            }
            connection.outputStream.use { it.write(body.toString().toByteArray()) }

            if (connection.responseCode !in 200..299) {
                throw RuntimeException("Servidor de IA respondeu ${connection.responseCode}")
            }
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(response)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }
    }
}
