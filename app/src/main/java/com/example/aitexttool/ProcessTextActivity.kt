package com.example.aitexttool

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * 处理系统文本选择的 Activity
 * 当用户在任意应用中选中文字并点击"AI 助手"时，此 Activity 会被启动
 */
@AndroidEntryPoint
class ProcessTextActivity : ComponentActivity() {
    
    companion object {
        private const val TAG = "ProcessTextActivity"
        const val EXTRA_SELECTED_TEXT = "EXTRA_SELECTED_TEXT"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Log.d(TAG, "ProcessTextActivity onCreate() 被调用")
        
        // 获取用户选中的文本
        val selectedText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
        
        if (selectedText != null) {
            Log.d(TAG, "获取到的文本: $selectedText")
            
            // 直接启动 FloatingActivity（无需悬浮窗权限）
            startFloatingActivity(selectedText.toString())
        } else {
            Log.w(TAG, "未获取到文本")
            Toast.makeText(this, "未获取到文本", Toast.LENGTH_SHORT).show()
        }
        
        // 完成后关闭Activity
        finish()
    }
    
    /**
     * 启动透明悬浮 Activity
     */
    private fun startFloatingActivity(text: String) {
        try {
            val intent = Intent(this, FloatingActivity::class.java).apply {
                putExtra(FloatingActivity.EXTRA_SELECTED_TEXT, text)
                // 使用新任务栈，避免影响原应用
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            Log.d(TAG, "已启动 FloatingActivity，传递文本: $text")
        } catch (e: Exception) {
            Log.e(TAG, "启动 FloatingActivity 失败", e)
            Toast.makeText(this, "启动失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
