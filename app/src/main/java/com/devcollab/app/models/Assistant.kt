// The conversation with Ask AI.
package com.devcollab.app.models

data class AssistantRequest(
    // The conversation so far, with the newest message last
    val messages: List<AssistantMessage>,
    // The web path of the open project, so "this project" makes sense. Can be empty
    val page: String
)

// role is "user" (the person) or "assistant" (the AI)
data class AssistantMessage(val role: String, val text: String)

data class AssistantReply(
    // Markdown text
    val reply: String = "",
    // Projects that fit the question
    val projects: List<Project> = emptyList(),
    // "gemini", or "mock" when the AI is busy and this is a basic answer
    val mode: String = "gemini"
)
