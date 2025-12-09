package com.example.aitexttool.data

import com.example.aitexttool.data.network.ChatRequest
import com.example.aitexttool.data.network.Message
import com.example.aitexttool.data.network.OpenAiApiService
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class AiRepository @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) {
    
    companion object {
        // System prompts for each function
        private const val TRANSLATE_SYSTEM_PROMPT = """你是一个专业的翻译助手。请遵循以下规则：
1. 如果输入是中文，翻译成英文
2. 如果输入是其他语言，翻译成中文
3. 只输出翻译结果，不要添加任何解释、注释或额外内容
4. 保持原文的格式和语气"""

        private const val EXPLAIN_SYSTEM_PROMPT = """你是一个简洁的解释助手。请遵循以下规则：
1. 用简洁明了的语言解释概念或内容
2. 直接给出解释，不要反问用户
3. 不要说"我认为"、"可能"等模糊表达
4. 控制在3-5句话以内
5. 如果是专业术语，给出通俗易懂的解释"""

        private const val SEARCH_SYSTEM_PROMPT = """你是一个知识搜索助手。请遵循以下规则：
1. 针对用户提供的内容，给出相关的背景知识和要点
2. 使用简洁的要点式回答
3. 控制在5个要点以内
4. 不要反问用户，直接给出信息
5. 如果不确定，说明这是基于已有知识的回答"""

        // Max tokens for each function
        private const val TRANSLATE_MAX_TOKENS = 500
        private const val EXPLAIN_MAX_TOKENS = 300
        private const val SEARCH_MAX_TOKENS = 400
    }
    
    /**
     * Translate text using AI
     */
    suspend fun translateText(text: String): Result<String> {
        return performAiRequest(
            systemPrompt = TRANSLATE_SYSTEM_PROMPT,
            userMessage = text,
            maxTokens = TRANSLATE_MAX_TOKENS
        )
    }
    
    /**
     * Explain text using AI
     */
    suspend fun explainText(text: String): Result<String> {
        return performAiRequest(
            systemPrompt = EXPLAIN_SYSTEM_PROMPT,
            userMessage = "请解释：$text",
            maxTokens = EXPLAIN_MAX_TOKENS
        )
    }
    
    /**
     * Search text using AI
     */
    suspend fun searchText(text: String): Result<String> {
        return performAiRequest(
            systemPrompt = SEARCH_SYSTEM_PROMPT,
            userMessage = "请搜索并总结：$text",
            maxTokens = SEARCH_MAX_TOKENS
        )
    }
    
    /**
     * Test API connection by asking "你是谁"
     */
    suspend fun testApiConnection(
        testBaseUrl: String,
        testApiKey: String,
        testModelName: String
    ): Result<String> {
        return try {
            if (testApiKey.isBlank()) {
                return Result.failure(Exception("请先输入 API Key"))
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(testBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            val apiService = retrofit.create(OpenAiApiService::class.java)
            
            val request = ChatRequest(
                model = testModelName,
                messages = listOf(
                    Message(role = "user", content = "你是谁？请用一句话简短回答。")
                ),
                temperature = 0.7,
                maxTokens = 100
            )
            
            val response = apiService.chatCompletion(
                authorization = "Bearer $testApiKey",
                request = request
            )
            
            val content = response.choices.firstOrNull()?.message?.content
                ?: return Result.failure(Exception("AI 响应为空"))
            
            Result.success(content)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Perform AI request with system prompt and max tokens
     */
    private suspend fun performAiRequest(
        systemPrompt: String,
        userMessage: String,
        maxTokens: Int
    ): Result<String> {
        return try {
            val settings = preferencesRepository.userSettingsFlow.first()
            
            if (settings.apiKey.isBlank()) {
                return Result.failure(Exception("请先在 App 中配置 API Key"))
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(settings.baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            val apiService = retrofit.create(OpenAiApiService::class.java)
            
            // Build messages with system prompt
            val messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userMessage)
            )
            
            val request = ChatRequest(
                model = settings.modelName,
                messages = messages,
                temperature = 0.3, // Lower temperature for more focused responses
                maxTokens = maxTokens
            )
            
            val response = apiService.chatCompletion(
                authorization = "Bearer ${settings.apiKey}",
                request = request
            )
            
            val content = response.choices.firstOrNull()?.message?.content
                ?: return Result.failure(Exception("AI 响应为空"))
            
            Result.success(content.trim())
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
