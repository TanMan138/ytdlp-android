package com.tanman.ytdlpmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.tanman.ytdlpmusic.auth.AuthRepository
import com.tanman.ytdlpmusic.auth.EncryptedPrefsAuthStorage
import com.tanman.ytdlpmusic.auth.LoginWebViewScreen
import com.tanman.ytdlpmusic.auth.WebViewCookieProvider
import com.tanman.ytdlpmusic.ui.theme.YtdlpMusicTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                com.yausername.youtubedl_android.YoutubeDL.getInstance().init(applicationContext)
                com.yausername.ffmpeg.FFmpeg.getInstance().init(applicationContext)
            } catch (e: com.yausername.youtubedl_android.YoutubeDLException) {
                android.util.Log.e("MainActivity", "failed to initialize youtubedl-android", e)
            }
        }
        val authRepository = AuthRepository(
            EncryptedPrefsAuthStorage(applicationContext),
            WebViewCookieProvider()
        )
        setContent {
            YtdlpMusicTheme {
                AppRoot(authRepository)
            }
        }
    }
}

@Composable
fun AppRoot(authRepository: AuthRepository) {
    var isAuthenticated by remember { mutableStateOf(authRepository.isAuthenticated()) }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (isAuthenticated) {
            SignedInScreen(
                onSignOut = {
                    authRepository.signOut()
                    isAuthenticated = false
                }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = stringResource(R.string.app_greeting),
                    modifier = Modifier.padding(16.dp)
                )
                LoginWebViewScreen(
                    authRepository = authRepository,
                    onLoginSuccess = { isAuthenticated = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SignedInScreen(onSignOut: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Signed in")
            Button(onClick = onSignOut) {
                Text(text = "Sign out")
            }
        }
    }
}
