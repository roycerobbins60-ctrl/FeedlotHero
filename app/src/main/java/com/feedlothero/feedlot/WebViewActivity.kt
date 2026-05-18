package com.feedlothero.feedlot

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity

class WebViewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val webView = WebView(this)
        webView.webViewClient = WebViewClient()
        
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.setSupportZoom(true)
        
        // This URL should point to your hosted PWA
        webView.loadUrl("https://feedlot-hero.vercel.app") 
        
        setContentView(webView)
    }
}
