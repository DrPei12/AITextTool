package com.example.aitexttool

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashActivity : ComponentActivity() {
    
    private lateinit var webView: WebView
    
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 创建全屏 WebView
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            
            // 添加 JavaScript 接口，让 HTML 可以通知 Android 动画完成
            addJavascriptInterface(AndroidInterface(), "AndroidInterface")
            
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    // 页面加载完成
                }
            }
            
            // 加载 assets 中的 HTML 文件
            loadUrl("file:///android_asset/splash.html")
        }
        
        setContentView(webView)
        
        // 备用：如果 JavaScript 接口失败，使用定时器跳转
        webView.postDelayed({
            navigateToMain()
        }, 4000) // 4秒后自动跳转
    }
    
    private fun navigateToMain() {
        if (!isFinishing) {
            startActivity(Intent(this, MainActivity::class.java))
            // 添加过渡动画
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
    
    // JavaScript 接口类
    inner class AndroidInterface {
        @JavascriptInterface
        fun onAnimationComplete() {
            // 在主线程执行跳转
            runOnUiThread {
                navigateToMain()
            }
        }
    }
    
    override fun onBackPressed() {
        // 禁用返回键
    }
    
    override fun onDestroy() {
        super.onDestroy()
        webView.destroy()
    }
}
