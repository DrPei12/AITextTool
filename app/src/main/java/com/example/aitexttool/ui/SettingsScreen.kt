package com.example.aitexttool.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aitexttool.data.AiRepository
import com.example.aitexttool.data.UserPreferencesRepository
import kotlinx.coroutines.launch

// Provider data class
data class ApiProvider(
    val name: String,
    val baseUrl: String,
    val models: List<String>,
    val helpUrl: String
)

// Available providers
val API_PROVIDERS = listOf(
    // ===== 国际顶尖 =====
    ApiProvider(
        name = "OpenAI",
        baseUrl = "https://api.openai.com/v1/",
        models = listOf("gpt-4o", "gpt-4o-mini", "gpt-4-turbo", "gpt-3.5-turbo", "o1-preview", "o1-mini"),
        helpUrl = "https://platform.openai.com/api-keys"
    ),
    ApiProvider(
        name = "Claude (Anthropic)",
        baseUrl = "https://api.anthropic.com/v1/",
        models = listOf("claude-3-5-sonnet-20241022", "claude-3-5-haiku-20241022", "claude-3-opus-20240229", "claude-3-sonnet-20240229"),
        helpUrl = "https://console.anthropic.com/settings/keys"
    ),
    ApiProvider(
        name = "Google Gemini",
        baseUrl = "https://generativelanguage.googleapis.com/v1beta/",
        models = listOf("gemini-2.0-flash-exp", "gemini-1.5-pro", "gemini-1.5-flash", "gemini-1.5-flash-8b"),
        helpUrl = "https://aistudio.google.com/app/apikey"
    ),
    ApiProvider(
        name = "xAI (Grok)",
        baseUrl = "https://api.x.ai/v1/",
        models = listOf("grok-beta", "grok-vision-beta"),
        helpUrl = "https://console.x.ai/team/default/api-keys"
    ),
    
    // ===== 聚合平台 =====
    ApiProvider(
        name = "OpenRouter",
        baseUrl = "https://openrouter.ai/api/v1/",
        models = listOf("openai/gpt-4o", "anthropic/claude-3.5-sonnet", "google/gemini-pro-1.5", "meta-llama/llama-3.1-405b-instruct"),
        helpUrl = "https://openrouter.ai/keys"
    ),
    ApiProvider(
        name = "Groq",
        baseUrl = "https://api.groq.com/openai/v1/",
        models = listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant", "mixtral-8x7b-32768", "gemma2-9b-it"),
        helpUrl = "https://console.groq.com/keys"
    ),
    ApiProvider(
        name = "Together AI",
        baseUrl = "https://api.together.xyz/v1/",
        models = listOf("meta-llama/Llama-3.3-70B-Instruct-Turbo", "Qwen/Qwen2.5-72B-Instruct-Turbo", "mistralai/Mixtral-8x22B-Instruct-v0.1"),
        helpUrl = "https://api.together.xyz/settings/api-keys"
    ),
    ApiProvider(
        name = "Mistral AI",
        baseUrl = "https://api.mistral.ai/v1/",
        models = listOf("mistral-large-latest", "mistral-medium-latest", "mistral-small-latest", "codestral-latest"),
        helpUrl = "https://console.mistral.ai/api-keys"
    ),
    
    // ===== 国内服务商 =====
    ApiProvider(
        name = "DeepSeek",
        baseUrl = "https://api.deepseek.com/v1/",
        models = listOf("deepseek-chat", "deepseek-coder", "deepseek-reasoner"),
        helpUrl = "https://platform.deepseek.com/api_keys"
    ),
    ApiProvider(
        name = "豆包 (火山引擎)",
        baseUrl = "https://ark.cn-beijing.volces.com/api/v3/",
        models = listOf("doubao-pro-32k", "doubao-pro-128k", "doubao-lite-4k", "doubao-lite-32k"),
        helpUrl = "https://console.volcengine.com/ark/region:ark+cn-beijing/apiKey"
    ),
    ApiProvider(
        name = "智谱 AI (GLM)",
        baseUrl = "https://open.bigmodel.cn/api/paas/v4/",
        models = listOf("glm-4-plus", "glm-4-flash", "glm-4", "glm-3-turbo"),
        helpUrl = "https://open.bigmodel.cn/usercenter/apikeys"
    ),
    ApiProvider(
        name = "Moonshot (月之暗面)",
        baseUrl = "https://api.moonshot.cn/v1/",
        models = listOf("moonshot-v1-8k", "moonshot-v1-32k", "moonshot-v1-128k"),
        helpUrl = "https://platform.moonshot.cn/console/api-keys"
    ),
    ApiProvider(
        name = "硅基流动",
        baseUrl = "https://api.siliconflow.cn/v1/",
        models = listOf("Qwen/Qwen2.5-72B-Instruct", "deepseek-ai/DeepSeek-V2.5", "THUDM/glm-4-9b-chat", "Pro/Qwen/Qwen2.5-7B-Instruct"),
        helpUrl = "https://cloud.siliconflow.cn/account/ak"
    ),
    ApiProvider(
        name = "阿里云百炼",
        baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/",
        models = listOf("qwen-plus", "qwen-turbo", "qwen-max", "qwen-long"),
        helpUrl = "https://bailian.console.aliyun.com/?apiKey=1"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    repository: UserPreferencesRepository,
    aiRepository: AiRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    var apiKey by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("") }
    var modelName by remember { mutableStateOf("") }
    var isApiKeyVisible by remember { mutableStateOf(false) }
    
    // Dropdown states
    var isProviderDropdownExpanded by remember { mutableStateOf(false) }
    var isModelDropdownExpanded by remember { mutableStateOf(false) }
    var selectedProvider by remember { mutableStateOf<ApiProvider?>(null) }
    var isCustomBaseUrl by remember { mutableStateOf(false) }
    var isCustomModel by remember { mutableStateOf(false) }
    
    // Dialog states
    var showApiKeyHelpDialog by remember { mutableStateOf(false) }
    
    // API Test states
    var isTestingApi by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String?>(null) }
    var testSuccess by remember { mutableStateOf<Boolean?>(null) }

    // Load saved settings
    LaunchedEffect(Unit) {
        repository.userSettingsFlow.collect { settings ->
            if (apiKey.isEmpty()) apiKey = settings.apiKey
            if (baseUrl.isEmpty()) {
                baseUrl = settings.baseUrl
                // Try to match with known provider
                val matchedProvider = API_PROVIDERS.find { it.baseUrl == settings.baseUrl }
                if (matchedProvider != null) {
                    selectedProvider = matchedProvider
                    isCustomBaseUrl = false
                } else {
                    isCustomBaseUrl = true
                }
            }
            if (modelName.isEmpty()) {
                modelName = settings.modelName
                // Check if model is in provider's list
                if (selectedProvider != null && !selectedProvider!!.models.contains(settings.modelName)) {
                    isCustomModel = true
                }
            }
        }
    }

    // API Key Help Dialog
    if (showApiKeyHelpDialog) {
        AlertDialog(
            onDismissRequest = { showApiKeyHelpDialog = false },
            title = { Text("如何获取 API Key？") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "各服务商 API Key 获取方式：",
                        fontWeight = FontWeight.Bold
                    )
                    
                    API_PROVIDERS.forEach { provider ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(provider.helpUrl))
                                    context.startActivity(intent)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• ${provider.name}",
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "打开链接",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "提示：注册后在控制台/API管理页面创建密钥",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showApiKeyHelpDialog = false }) {
                    Text("知道了")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 助手配置") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ========== API Provider Selection ==========
            Text(
                text = "API 服务商",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            ExposedDropdownMenuBox(
                expanded = isProviderDropdownExpanded,
                onExpandedChange = { isProviderDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = if (isCustomBaseUrl) "自定义" else (selectedProvider?.name ?: "选择服务商"),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isProviderDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = isProviderDropdownExpanded,
                    onDismissRequest = { isProviderDropdownExpanded = false }
                ) {
                    API_PROVIDERS.forEach { provider ->
                        DropdownMenuItem(
                            text = { Text(provider.name) },
                            onClick = {
                                selectedProvider = provider
                                baseUrl = provider.baseUrl
                                isCustomBaseUrl = false
                                // Reset model to first option
                                if (provider.models.isNotEmpty()) {
                                    modelName = provider.models.first()
                                    isCustomModel = false
                                }
                                isProviderDropdownExpanded = false
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("✏️ 自定义") },
                        onClick = {
                            isCustomBaseUrl = true
                            selectedProvider = null
                            isProviderDropdownExpanded = false
                        }
                    )
                }
            }
            
            // Custom Base URL input (only show when custom is selected)
            if (isCustomBaseUrl) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("自定义 Base URL") },
                    placeholder = { Text("https://api.example.com/v1/") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // ========== Model Selection ==========
            Text(
                text = "模型选择",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (!isCustomBaseUrl && selectedProvider != null) {
                // Show model dropdown for known providers
                ExposedDropdownMenuBox(
                    expanded = isModelDropdownExpanded,
                    onExpandedChange = { isModelDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = if (isCustomModel) "自定义" else modelName,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isModelDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = isModelDropdownExpanded,
                        onDismissRequest = { isModelDropdownExpanded = false }
                    ) {
                        selectedProvider!!.models.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model) },
                                onClick = {
                                    modelName = model
                                    isCustomModel = false
                                    isModelDropdownExpanded = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("✏️ 自定义") },
                            onClick = {
                                isCustomModel = true
                                isModelDropdownExpanded = false
                            }
                        )
                    }
                }
                
                // Custom model input
                if (isCustomModel) {
                    OutlinedTextField(
                        value = modelName,
                        onValueChange = { modelName = it },
                        label = { Text("自定义模型名称") },
                        placeholder = { Text("输入模型名称") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            } else {
                // Custom provider - free text model input
                OutlinedTextField(
                    value = modelName,
                    onValueChange = { modelName = it },
                    label = { Text("模型名称") },
                    placeholder = { Text("输入模型名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // ========== API Key ==========
            Text(
                text = "API Key",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API Key") },
                placeholder = { Text("输入你的 API Key") },
                visualTransformation = if (isApiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Row {
                        // Help button
                        IconButton(onClick = { showApiKeyHelpDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Help,
                                contentDescription = "获取帮助",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        // Visibility toggle
                        IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                            Icon(
                                imageVector = if (isApiKeyVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (isApiKeyVisible) "隐藏" else "显示"
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ========== Action Buttons ==========
            Button(
                onClick = {
                    scope.launch {
                        repository.saveSettings(apiKey, baseUrl, modelName)
                        Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("保存配置")
            }
            
            // API Test button
            OutlinedButton(
                onClick = {
                    if (baseUrl.isBlank() || apiKey.isBlank() || modelName.isBlank()) {
                        Toast.makeText(context, "请先填写完整的配置信息", Toast.LENGTH_SHORT).show()
                        return@OutlinedButton
                    }
                    
                    isTestingApi = true
                    testResult = null
                    testSuccess = null
                    
                    scope.launch {
                        val result = aiRepository.testApiConnection(
                            testBaseUrl = baseUrl,
                            testApiKey = apiKey,
                            testModelName = modelName
                        )
                        
                        result.fold(
                            onSuccess = { response ->
                                testSuccess = true
                                testResult = "✅ API 测试成功！\n\n回答：$response"
                            },
                            onFailure = { error ->
                                testSuccess = false
                                val errorMsg = error.message ?: "未知错误"
                                testResult = if (errorMsg.contains("timeout", ignoreCase = true)) {
                                    "⏱️ 请求超时，请检查网络或更换 API Key"
                                } else {
                                    "❌ 测试失败：$errorMsg"
                                }
                            }
                        )
                        isTestingApi = false
                    }
                },
                enabled = !isTestingApi,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isTestingApi) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("正在测试...")
                } else {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("测试 API 连接")
                }
            }
            
            // Test result display
            if (testResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (testSuccess == true) 
                            MaterialTheme.colorScheme.primaryContainer
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = testResult!!,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Overlay permission button
            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } else {
                        Toast.makeText(context, "当前系统版本不需要此权限", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("开启悬浮窗权限")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Usage instructions
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "📖 使用说明",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. 选择 API 服务商和模型\n" +
                                "2. 输入 API Key 并保存\n" +
                                "3. 点击「测试 API 连接」验证配置\n" +
                                "4. 开启悬浮窗权限\n" +
                                "5. 在任意应用中选中文字\n" +
                                "6. 点击系统菜单中的「AI 助手」",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
