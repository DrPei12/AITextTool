package com.example.aitexttool.data

/**
 * Data class representing user settings.
 *
 * @property apiKey The API key for the AI service.
 * @property baseUrl The base URL for the AI service API.
 * @property modelName The name of the AI model to use.
 */
data class UserSettings(
    val apiKey: String = "",
    val baseUrl: String = "https://api.deepseek.com/v1/",
    val modelName: String = "deepseek-chat"
)
