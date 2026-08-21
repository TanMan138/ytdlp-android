package com.tanman.ytdlpmusic.auth

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val LOGIN_URL = "https://music.youtube.com"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginWebViewScreen(
    authRepository: AuthRepository,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            CookieManager.getInstance().setAcceptCookie(true)
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: android.webkit.WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        return if (AllowedLoginHost.isAllowed(url)) {
                            false // let the WebView load it normally
                        } else {
                            true // block in-WebView navigation; do not open externally, just block
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        val cookie = LoginCookieExtractor.tryExtract(WebViewCookieProvider(), LOGIN_URL)
                        if (cookie != null && authRepository.saveLogin(cookie)) {
                            onLoginSuccess()
                        }
                    }
                }
                loadUrl(LOGIN_URL)
            }
        }
    )
}
