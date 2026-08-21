package com.tanman.ytdlpmusic.auth

import android.webkit.CookieManager

interface CookieProvider {
    fun getCookie(url: String): String?
    fun clearCookies()
}

class WebViewCookieProvider : CookieProvider {
    override fun getCookie(url: String): String? = CookieManager.getInstance().getCookie(url)

    override fun clearCookies() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
    }
}
