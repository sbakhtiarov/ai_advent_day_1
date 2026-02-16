package app.domain.repository

import app.domain.model.SendPromptResult

interface PromptRepository {
    fun sendPrompt(prompt: String): SendPromptResult
}
