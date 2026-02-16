package app

import app.data.network.FoundationHttpTransport
import app.data.repository.OpenAiPromptRepository
import app.presentation.CliController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.serialization.json.Json
import platform.posix.getenv
import kotlin.system.exitProcess

@OptIn(ExperimentalForeignApi::class)
fun main(args: Array<String>) {
    val apiKey = getenv("OPENAI_API_KEY")?.toKString()
    if (apiKey.isNullOrBlank()) {
        println("Missing OPENAI_API_KEY environment variable.")
        exitProcess(1)
    }

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    val repository = OpenAiPromptRepository(
        apiKey = apiKey,
        transport = FoundationHttpTransport(),
        json = json
    )
    val cliController = CliController(repository)
    val exitCode = cliController.run(args)
    exitProcess(exitCode)
}
