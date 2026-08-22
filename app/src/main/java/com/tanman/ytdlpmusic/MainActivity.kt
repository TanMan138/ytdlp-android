package com.tanman.ytdlpmusic

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.tanman.ytdlpmusic.auth.AuthRepository
import com.tanman.ytdlpmusic.auth.EncryptedPrefsAuthStorage
import com.tanman.ytdlpmusic.auth.LoginWebViewScreen
import com.tanman.ytdlpmusic.auth.WebViewCookieProvider
import com.tanman.ytdlpmusic.download.DownloadEnqueuer
import com.tanman.ytdlpmusic.download.DownloadQueueScreen
import com.tanman.ytdlpmusic.download.DownloadSettings
import com.tanman.ytdlpmusic.download.SettingsScreen
import com.tanman.ytdlpmusic.library.LibraryDatabase
import com.tanman.ytdlpmusic.library.LibraryHomeScreen
import com.tanman.ytdlpmusic.library.LibraryRepository
import com.tanman.ytdlpmusic.library.OkHttpTransport
import com.tanman.ytdlpmusic.library.PlaylistDetailScreen
import com.tanman.ytdlpmusic.library.YTMusicApiClient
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
        val database = LibraryDatabase.getInstance(applicationContext)
        setContent {
            YtdlpMusicTheme {
                AppRoot(authRepository = authRepository, database = database)
            }
        }
    }
}

sealed class Screen {
    object LibraryHome : Screen()
    data class PlaylistDetail(val playlistId: String) : Screen()
    object Settings : Screen()
    object DownloadQueue : Screen()
}

@Composable
fun AppRoot(
    authRepository: AuthRepository,
    database: LibraryDatabase,
    libraryRepositoryFactory: (String) -> LibraryRepository = { cookie ->
        LibraryRepository(database.libraryDao(), YTMusicApiClient(OkHttpTransport(), cookie))
    }
) {
    var isAuthenticated by remember { mutableStateOf(authRepository.isAuthenticated()) }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (isAuthenticated) {
            SignedInApp(
                authRepository = authRepository,
                libraryRepositoryFactory = libraryRepositoryFactory,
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
private fun SignedInApp(
    authRepository: AuthRepository,
    libraryRepositoryFactory: (String) -> LibraryRepository,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val libraryRepository = remember { libraryRepositoryFactory(authRepository.getCookieString().orEmpty()) }
    val downloadSettings = remember { DownloadSettings(context) }
    var screen by remember { mutableStateOf<Screen>(Screen.LibraryHome) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { screen = Screen.LibraryHome }) { Text(text = "Library") }
            Button(onClick = { screen = Screen.DownloadQueue }) { Text(text = "Downloads") }
            Button(onClick = { screen = Screen.Settings }) { Text(text = "Settings") }
            Button(onClick = onSignOut) { Text(text = "Sign out") }
        }

        when (val current = screen) {
            is Screen.LibraryHome -> LibraryHomeScreen(
                repository = libraryRepository,
                onPlaylistClick = { playlistId -> screen = Screen.PlaylistDetail(playlistId) }
            )
            is Screen.PlaylistDetail -> Column(modifier = Modifier.fillMaxSize()) {
                Button(onClick = { screen = Screen.LibraryHome }, modifier = Modifier.padding(8.dp)) {
                    Text(text = "Back")
                }
                PlaylistDetailScreen(
                    repository = libraryRepository,
                    playlistId = current.playlistId,
                    onSelectionConfirmed = { videoIds ->
                        DownloadEnqueuer.enqueue(context, current.playlistId, videoIds)
                    }
                )
            }
            is Screen.Settings -> SettingsScreen(settings = downloadSettings)
            is Screen.DownloadQueue -> DownloadQueueScreen()
        }
    }
}
