package app.domain.model

sealed class SendPromptResult {
    data class Success(
        val rawJson: String,
        val outputText: String?
    ) : SendPromptResult()

    data class Failure(
        val message: String,
        val statusCode: Int? = null,
        val rawJson: String? = null
    ) : SendPromptResult()
}
