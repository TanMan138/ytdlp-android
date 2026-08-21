package com.tanman.ytdlpmusic.auth

import android.webkit.CookieManager

interface CookieProvider {
    fun getCookie(url: String): String?
}

class WebViewCookieProvider : CookieProvider {
    override fun getCookie(url: String): String? = CookieManager.getInstance().getCookie(url)
}
