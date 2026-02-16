package app.presentation

import app.domain.model.SendPromptResult
import app.domain.repository.PromptRepository

class CliController(
    private val promptRepository: PromptRepository
) {
    fun run(args: Array<String>): Int {
        val verbose = args.any { it == VERBOSE_FLAG }
        val promptArgs = args.filterNot { it == VERBOSE_FLAG }
        val prompt = if (promptArgs.isNotEmpty()) promptArgs.joinToString(" ") else DEFAULT_PROMPT

        return when (val result = promptRepository.sendPrompt(prompt)) {
            is SendPromptResult.Success -> {
                if (verbose) {
                    println(result.rawJson)
                    return SUCCESS_EXIT_CODE
                }

                val outputText = result.outputText
                if (outputText.isNullOrBlank()) {
                    println("Could not extract output text from response.")
                    ERROR_EXIT_CODE
                } else {
                    println(outputText)
                    SUCCESS_EXIT_CODE
                }
            }

            is SendPromptResult.Failure -> {
                val statusPrefix = result.statusCode?.let { "HTTP $it: " }.orEmpty()
                println("${statusPrefix}${result.message}")
                if (verbose && !result.rawJson.isNullOrBlank()) {
                    println(result.rawJson)
                }
                ERROR_EXIT_CODE
            }
        }
    }

    private companion object {
        const val VERBOSE_FLAG = "-verbose"
        const val DEFAULT_PROMPT = "Give me one short productivity tip."
        const val SUCCESS_EXIT_CODE = 0
        const val ERROR_EXIT_CODE = 1
    }
}
