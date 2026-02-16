package app.data.repository

import app.data.model.ResponseEnvelope
import app.data.model.ResponseRequest
import app.data.network.HttpTransport
import app.data.network.HttpTransportRequest
import app.domain.model.SendPromptResult
import app.domain.repository.PromptRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class OpenAiPromptRepository(
    private val apiKey: String,
    private val transport: HttpTransport,
    private val json: Json,
    private val url: String = RESPONSES_URL,
    private val model: String = DEFAULT_MODEL,
    private val timeoutSeconds: Double = DEFAULT_TIMEOUT_SECONDS
) : PromptRepository {

    override fun sendPrompt(prompt: String): SendPromptResult {
        val payload = json.encodeToString(ResponseRequest(model = model, input = prompt))
        val response = transport.execute(
            HttpTransportRequest(
                url = url,
                method = "POST",
                headers = mapOf(
                    "Authorization" to "Bearer $apiKey",
                    "Content-Type" to "application/json"
                ),
                body = payload,
                timeoutSeconds = timeoutSeconds
            )
        )

        if (!response.errorMessage.isNullOrBlank()) {
            return SendPromptResult.Failure(message = "Request failed: ${response.errorMessage}")
        }

        if (response.body == null) {
            return SendPromptResult.Failure(message = "Request failed: empty response data")
        }

        val parsed = parseResponse(response.body)
        val statusCode = response.statusCode
        if (statusCode != null && statusCode !in 200..299) {
            val apiMessage = parsed?.error?.message ?: "Request failed"
            return SendPromptResult.Failure(
                message = apiMessage,
                statusCode = statusCode,
                rawJson = response.body
            )
        }

        return SendPromptResult.Success(
            rawJson = response.body,
            outputText = extractFirstOutputText(parsed)
        )
    }

    private fun parseResponse(rawJson: String): ResponseEnvelope? =
        try {
            json.decodeFromString(ResponseEnvelope.serializer(), rawJson)
        } catch (_: Throwable) {
            null
        }

    private fun extractFirstOutputText(response: ResponseEnvelope?): String? {
        val output = response?.output ?: return null
        for (item in output) {
            for (contentItem in item.content.orEmpty()) {
                if (contentItem.type == OUTPUT_TEXT_TYPE && !contentItem.text.isNullOrBlank()) {
                    return contentItem.text
                }
            }
        }
        return null
    }

    private companion object {
        const val RESPONSES_URL = "https://api.openai.com/v1/responses"
        const val DEFAULT_MODEL = "gpt-5-mini"
        const val OUTPUT_TEXT_TYPE = "output_text"
        const val DEFAULT_TIMEOUT_SECONDS = 30.0
    }
}
