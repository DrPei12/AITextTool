package com.example.aitexttool

import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.aitexttool.data.AiRepository
import com.example.aitexttool.ui.FloatingMenu
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FloatingWindowService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    
    companion object {
        private const val TAG = "FloatingWindowService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ai_assistant_channel"
    }
    
    @Inject
    lateinit var aiRepository: AiRepository
    
    private lateinit var windowManager: WindowManager
    private var floatingView: ComposeView? = null
    
    // Lifecycle components required for Compose
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()
    
    // State for selected text and AI results
    private val selectedText = mutableStateOf("")
    private val aiResult = mutableStateOf("")
    private val isExpanded = mutableStateOf(false)
    private val isLoading = mutableStateOf(false)
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate()")
        
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        // 创建通知渠道并启动前台服务
        createNotificationChannel()
        val notification = createNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                CHANNEL_ID,
                "AI Assistant Service",
                android.app.NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Running AI Assistant overlay"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): android.app.Notification {
        return androidx.core.app.NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AI 助手正在运行")
            .setContentText("点击复制或翻译文本")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand()")
        
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        
        // 接收传递过来的文本
        val text = intent?.getStringExtra(ProcessTextActivity.EXTRA_SELECTED_TEXT)
        if (text != null) {
            selectedText.value = text
            // 重置状态
            aiResult.value = ""
            isExpanded.value = false
            isLoading.value = false
            
            Log.d(TAG, "收到文本: $text")
            showFloatingWindow()
        }
        
        return START_NOT_STICKY
    }
    
    private fun showFloatingWindow() {
        // 如果已存在，先移除
        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                Log.e(TAG, "移除旧悬浮窗失败", e)
            }
            floatingView = null
        }
        
        // 创建 ComposeView
        floatingView = ComposeView(this).apply {
            // 设置 Lifecycle owners (Compose 必需)
            setViewTreeLifecycleOwner(this@FloatingWindowService)
            setViewTreeViewModelStoreOwner(this@FloatingWindowService)
            setViewTreeSavedStateRegistryOwner(this@FloatingWindowService)
            
            // 设置 Compose 内容
            setContent {
                FloatingMenu(
                    selectedText = selectedText.value,
                    aiResult = aiResult.value,
                    isExpanded = isExpanded.value,
                    isLoading = isLoading.value,
                    onCopyClick = {
                        copyToClipboard(selectedText.value)
                    },
                    onTranslateClick = {
                        performAiAction { aiRepository.translateText(selectedText.value) }
                    },
                    onExplainClick = {
                        performAiAction { aiRepository.explainText(selectedText.value) }
                    },
                    onSearchClick = {
                        performAiAction { aiRepository.searchText(selectedText.value) }
                    },
                    onCopyResultClick = {
                        copyToClipboard(aiResult.value)
                    },
                    onCloseClick = {
                        closeFloatingWindow()
                    }
                )
            }
        }
        
        // 配置悬浮窗参数
        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL or Gravity.TOP
            y = 100 // 距离顶部 100px
        }
        
        // 添加到窗口
        try {
            windowManager.addView(floatingView, layoutParams)
            Log.d(TAG, "悬浮窗已显示")
        } catch (e: Exception) {
            Log.e(TAG, "添加悬浮窗失败", e)
            stopSelf()
        }
    }
    
    private fun performAiAction(action: suspend () -> Result<String>) {
        isExpanded.value = true
        isLoading.value = true
        aiResult.value = ""
        
        lifecycleScope.launch {
            val result = action()
            isLoading.value = false
            result.fold(
                onSuccess = { content ->
                    aiResult.value = content
                },
                onFailure = { error ->
                    aiResult.value = "请求失败: ${error.message}"
                    Log.e(TAG, "AI Request failed", error)
                }
            )
        }
    }
    
    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("AI助手", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
    }
    
    private fun closeFloatingWindow() {
        Log.d(TAG, "关闭悬浮窗")
        stopSelf()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy()")
        
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        
        // 移除悬浮窗
        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                Log.e(TAG, "移除悬浮窗失败", e)
            }
            floatingView = null
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    // LifecycleOwner implementation
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    
    // ViewModelStoreOwner implementation
    override val viewModelStore: ViewModelStore get() = store
    
    // SavedStateRegistryOwner implementation
    override val savedStateRegistry: SavedStateRegistry 
        get() = savedStateRegistryController.savedStateRegistry
}
