package app.data.network

data class HttpTransportRequest(
    val url: String,
    val method: String,
    val headers: Map<String, String>,
    val body: String? = null,
    val timeoutSeconds: Double
)

data class HttpTransportResponse(
    val statusCode: Int?,
    val body: String?,
    val errorMessage: String?
)

interface HttpTransport {
    fun execute(request: HttpTransportRequest): HttpTransportResponse
}
