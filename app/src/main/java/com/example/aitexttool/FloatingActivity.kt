package com.example.aitexttool

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.aitexttool.data.AiRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FloatingActivity : ComponentActivity() {

    companion object {
        private const val TAG = "FloatingActivity"
        const val EXTRA_SELECTED_TEXT = "EXTRA_SELECTED_TEXT"
    }

    @Inject
    lateinit var aiRepository: AiRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val selectedText = intent.getStringExtra(EXTRA_SELECTED_TEXT) ?: ""
        Log.d(TAG, "收到文本: $selectedText")

        setContent {
            FloatingActivityContent(
                selectedText = selectedText,
                aiRepository = aiRepository,
                onDismiss = { finish() },
                onCopy = { text -> copyToClipboard(text) }
            )
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("AI助手", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}

@Composable
fun FloatingActivityContent(
    selectedText: String,
    aiRepository: AiRepository,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var isVisible by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    // 动画进入
    LaunchedEffect(Unit) {
        isVisible = true
    }

    // 执行 AI 请求
    fun performAiAction(action: suspend () -> Result<String>) {
        isExpanded = true
        isLoading = true
        aiResult = ""

        scope.launch {
            val result = action()
            isLoading = false
            result.fold(
                onSuccess = { content -> aiResult = content },
                onFailure = { error -> aiResult = "请求失败: ${error.message}" }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                isVisible = false
                onDismiss()
            }
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(300)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(300)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { /* 阻止点击穿透 */ },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // 顶部拖动条
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.LightGray)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 选中的文本预览
                    if (selectedText.isNotEmpty()) {
                        Text(
                            text = if (selectedText.length > 100) "${selectedText.take(100)}..." else selectedText,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // 操作按钮行
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ActionButton(
                            icon = Icons.Outlined.Translate,
                            label = "翻译",
                            onClick = { performAiAction { aiRepository.translateText(selectedText) } }
                        )
                        ActionButton(
                            icon = Icons.Default.Description,
                            label = "解释",
                            onClick = { performAiAction { aiRepository.explainText(selectedText) } }
                        )
                        ActionButton(
                            icon = Icons.Default.Search,
                            label = "搜索",
                            onClick = { performAiAction { aiRepository.searchText(selectedText) } }
                        )
                        ActionButton(
                            icon = Icons.Default.ContentCopy,
                            label = "复制",
                            onClick = { 
                                onCopy(selectedText)
                                isVisible = false
                                onDismiss()
                            }
                        )
                    }

                    // AI 结果区域
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp, max = 300.dp)
                        ) {
                            if (isLoading) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFFFF5722)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("正在思考...", color = Color.Gray)
                                }
                            } else if (aiResult.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = aiResult,
                                        fontSize = 15.sp,
                                        color = Color.Black.copy(alpha = 0.9f),
                                        lineHeight = 22.sp
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // 底部操作
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { onCopy(aiResult) }) {
                                            Icon(
                                                Icons.Default.ContentCopy,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = Color(0xFFFF5722)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("复制结果", color = Color(0xFFFF5722))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 关闭按钮
                    TextButton(
                        onClick = {
                            isVisible = false
                            onDismiss()
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("关闭", color = Color.Gray)
                    }
                    
                    // 底部安全区域
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(28.dp),
            tint = Color(0xFFFF5722)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}
