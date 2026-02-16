package app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ResponseRequest(
    val model: String,
    val input: String
)

@Serializable
data class ResponseEnvelope(
    val output: List<ResponseOutput>? = null,
    val error: ResponseError? = null
)

@Serializable
data class ResponseOutput(
    val content: List<ResponseContent>? = null
)

@Serializable
data class ResponseContent(
    val type: String? = null,
    val text: String? = null
)

@Serializable
data class ResponseError(
    val message: String? = null
)
