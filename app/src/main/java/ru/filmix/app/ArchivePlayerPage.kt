package ru.filmix.app

import android.app.Activity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@Composable
internal fun ArchivePlayerPage(identifier: String, title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = context as? Activity
    val playbackPreferences = remember(context) { context.getSharedPreferences("film_house_playback", Activity.MODE_PRIVATE) }
    var source by remember(identifier) { mutableStateOf<ArchivePlaybackSource?>(null) }
    var loading by remember(identifier) { mutableStateOf(true) }
    var error by remember(identifier) { mutableStateOf<String?>(null) }
    var fullscreen by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var speedExpanded by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(identifier) {
        loading = true
        error = null
        source = null
        try {
            source = ArchivePlaybackRepository.resolve(identifier)
        } catch (e: Exception) {
            error = e.message ?: "Не удалось получить видеофайл"
        } finally {
            loading = false
        }
    }

    val player = remember(source) {
        source?.let { resolved ->
            ExoPlayer.Builder(context).build().apply {
                val subtitles = resolved.subtitles.map { subtitle ->
                    MediaItem.SubtitleConfiguration.Builder(subtitle.uri)
                        .setMimeType(subtitle.mimeType)
                        .setLanguage(subtitle.language)
                        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                        .build()
                }
                val item = MediaItem.Builder()
                    .setUri(resolved.videoUri)
                    .setSubtitleConfigurations(subtitles)
                    .build()
                setMediaItem(item)
                val savedPosition = playbackPreferences.getLong("position_$identifier", 0L)
                if (savedPosition > 0L) seekTo(savedPosition)
                prepare()
                playWhenReady = true
            }
        }
    }

    DisposableEffect(player, identifier) {
        onDispose {
            player?.let {
                playbackPreferences.edit().putLong("position_$identifier", if (it.playbackState == Player.STATE_ENDED) 0L else it.currentPosition).apply()
                it.release()
            }
        }
    }

    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) player?.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(fullscreen, activity) {
        val decor = activity?.window?.decorView
        if (fullscreen) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            decor?.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            decor?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            decor?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    Column(Modifier.fillMaxSize().background(Bg)) {
        if (!fullscreen) Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = TextMain)
            }
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(title, color = TextMain, fontSize = 15.sp, maxLines = 1)
                Text("FILM HOUSE • ПРОСМОТР", color = TextSub, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
            IconButton(onClick = { fullscreen = !fullscreen }) {
                Icon(
                    if (fullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = if (fullscreen) "Выйти из полного экрана" else "Полный экран",
                    tint = Accent
                )
            }
        }

        when {
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
                Text("Подготавливаем видео…", color = TextSub, modifier = Modifier.padding(top = 76.dp))
            }
            error != null -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("Не удалось открыть видео", color = TextMain, style = MaterialTheme.typography.titleMedium)
                    Text(error ?: "", color = TextSub, modifier = Modifier.padding(top = 8.dp))
                    Text("Попробуй другой материал из каталога.", color = TextSub, modifier = Modifier.padding(top = 8.dp))
                }
            }
            player != null -> {
                Box(Modifier.fillMaxWidth().weight(1f)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            this.player = player
                            useController = true
                            controllerAutoShow = true
                            controllerShowTimeoutMs = 4500
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                            keepScreenOn = true
                        }
                    },
                    update = { it.player = player }
                )
                if (fullscreen) {
                    IconButton(
                        onClick = { fullscreen = false },
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                    ) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Выйти из полного экрана", tint = Accent)
                    }
                }
                }

                if (!fullscreen) Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Скорость", color = TextSub, fontSize = 12.sp)
                    Spacer(Modifier.width(10.dp))
                    Box {
                        TextButton(onClick = { speedExpanded = true }) {
                            Text("\${playbackSpeed}×", color = Accent)
                        }
                        DropdownMenu(expanded = speedExpanded, onDismissRequest = { speedExpanded = false }) {
                            listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { speed ->
                                DropdownMenuItem(
                                    text = { Text("\${speed}×", color = if (speed == playbackSpeed) Accent else TextMain) },
                                    onClick = {
                                        playbackSpeed = speed
                                        player.setPlaybackSpeed(speed)
                                        speedExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("⚙ В панели плеера — дорожки", color = TextSub, fontSize = 10.sp)
                }
                if (playbackError != null) {
                    Text(playbackError!!, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp))
                }
            }
        }

        if (!fullscreen) {
            Text(
                "Если у видео есть несколько озвучек или субтитров, выбери их через настройки дорожек в панели плеера.",
                color = TextSub, fontSize = 10.sp, lineHeight = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
            )
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Источник не смог воспроизвести этот формат или поток."
            }
        }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }
}
