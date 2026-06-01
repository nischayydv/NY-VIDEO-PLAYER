package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PrimaryRed
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.model.StreamItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    stream: StreamItem,
    onBack: () -> Unit,
    analyticsLatency: Int,
    analyticsBitrate: String,
    analyticsAudio: String,
    analyticsVideo: String,
    analyticsFps: Int,
    analyticsBuffer: Float,
    onProgressUpdate: (Long, Long) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()

    // ExoPlayer State Reference
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    // Position and Duration
    var currentPosition by remember { mutableStateOf(0L) }
    var totalDuration by remember { mutableStateOf(0L) }

    // UI Overlay Controls state
    var showControls by remember { mutableStateOf(true) }
    var showStatsOverlay by remember { mutableStateOf(false) }

    // Gesture status bubbles
    var gestureActionText by remember { mutableStateOf("") }
    var showGestureBubble by remember { mutableStateOf(false) }

    // Audio Manager for volume gestures
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    // Setup and release player
    DisposableEffect(stream.url) {
        // Construct deep connection DataSource Factory with headers and user agent
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        val headers = mutableMapOf<String, String>()
        
        stream.cookieValue?.let { if (it.isNotEmpty()) headers["Cookie"] = it }
        stream.refererValue?.let { if (it.isNotEmpty()) headers["Referer"] = it }
        stream.originValue?.let { if (it.isNotEmpty()) headers["Origin"] = it }
        if (headers.isNotEmpty()) {
            httpDataSourceFactory.setDefaultRequestProperties(headers)
        }
        stream.userAgent?.let { if (it.isNotEmpty()) { httpDataSourceFactory.setUserAgent(it) } }

        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpDataSourceFactory)

        val player = ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_OFF
                
                // Configure MediaItem with URI and DRM configurations
                val mediaItemBuilder = MediaItem.Builder()
                    .setUri(stream.url)
                
                if (!stream.drmScheme.isNullOrEmpty() && 
                    !stream.drmScheme.equals("None", ignoreCase = true) && 
                    !stream.drmLicenceUrl.isNullOrEmpty()
                ) {
                    val uuid = if (stream.drmScheme.equals("Widevine", ignoreCase = true)) {
                        C.WIDEVINE_UUID
                    } else {
                        C.CLEARKEY_UUID
                    }
                    mediaItemBuilder.setDrmConfiguration(
                        MediaItem.DrmConfiguration.Builder(uuid)
                            .setLicenseUri(stream.drmLicenceUrl)
                            .build()
                    )
                }

                setMediaItem(mediaItemBuilder.build())
                if (!stream.isLive && stream.resumePosition > 0) {
                    seekTo(stream.resumePosition)
                }
                prepare()
            }

        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    totalDuration = player.duration
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Unable to connect to stream feed: ${error.message}"
                isBuffering = false
            }
        }

        player.addListener(listener)
        exoPlayer = player

        // Periodically record playback position
        val progressJob = coroutineScope.launch {
            while (true) {
                delay(1000)
                if (player.isPlaying) {
                    currentPosition = player.currentPosition
                    onProgressUpdate(player.currentPosition, player.duration)
                }
            }
        }

        onDispose {
            progressJob.cancel()
            player.removeListener(listener)
            player.release()
            exoPlayer = null
        }
    }

    // Auto-hide controls effect
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(5000)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Android View with ExoPlayer
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showControls = !showControls },
                        onDoubleTap = { offset ->
                            val screenWidth = size.width
                            val tapX = offset.x
                            exoPlayer?.let { player ->
                                val seekTime = 10000L
                                if (tapX < screenWidth / 2) {
                                    // Rewind
                                    val target = (player.currentPosition - seekTime).coerceAtLeast(0L)
                                    player.seekTo(target)
                                    gestureActionText = "⏪ -10s"
                                } else {
                                    // Fast Forward
                                    val target = (player.currentPosition + seekTime).coerceAtMost(player.duration)
                                    player.seekTo(target)
                                    gestureActionText = "⏩ +10s"
                                }
                                coroutineScope.launch {
                                    showGestureBubble = true
                                    delay(1000)
                                    showGestureBubble = false
                                }
                            }
                        }
                    )
                },
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { playerView ->
                playerView.player = exoPlayer
            }
        )

        // 2. Gesture Controller Overlay for Drag Actions (Left = Brightness, Right = Volume)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                        override fun onScroll(
                            e1: MotionEvent?,
                            e2: MotionEvent,
                            distanceX: Float,
                            distanceY: Float
                        ): Boolean {
                            if (e1 == null) return false
                            val screenWidth = size.width
                            val startX = e1.x
                            val deltaY = distanceY / size.height.toFloat()

                            if (startX < screenWidth / 2) {
                                // Left Side: Brightness controls
                                activity?.let { act ->
                                    val lp = act.window.attributes
                                    var screenBrightness = lp.screenBrightness
                                    if (screenBrightness < 0f) screenBrightness = 0.5f
                                    val newBrightness = (screenBrightness + deltaY).coerceIn(0.01f, 1.0f)
                                    lp.screenBrightness = newBrightness
                                    act.window.attributes = lp
                                    gestureActionText = "🔆 Brightness: ${(newBrightness * 100).toInt()}%"
                                    coroutineScope.launch {
                                        showGestureBubble = true
                                        delay(800)
                                        showGestureBubble = false
                                    }
                                }
                            } else {
                                // Right Side: Volume controls
                                val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val volumeChange = if (deltaY > 0) 1 else -1
                                val targetVol = (currentVol + volumeChange).coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                gestureActionText = "🔊 Volume: ${(targetVol * 100 / maxVolume)}%"
                                coroutineScope.launch {
                                    showGestureBubble = true
                                    delay(800)
                                    showGestureBubble = false
                                }
                            }
                            return true
                        }
                    })

                    // Inject custom OnTouchEvent listener
                    android.view.View.OnTouchListener { _, event ->
                        gestureDetector.onTouchEvent(event)
                        false
                    }
                }
        )

        // 3. Ambient Status / Buffering Spinners
        if (isBuffering) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Buffering Stream...",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 4. Custom Error Overlay
        playbackError?.let { err ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Playback Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Streaming Error",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            onClick = {
                                playbackError = null
                                isBuffering = true
                                exoPlayer?.let { player ->
                                    player.setMediaItem(MediaItem.fromUri(stream.url))
                                    player.prepare()
                                }
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry Connection")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retry Link")
                        }
                    }
                }
            }
        }

        // 5. Volume/Brightness/Seek Gesture HUD indicator
        AnimatedVisibility(
            visible = showGestureBubble,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = gestureActionText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 6. Premium Glassmorphic Control HUD
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            // Header Action Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Close Player", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (stream.isLive) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EmeraldGreen)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = stream.name,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = stream.category + " • " + (stream.resolution ?: "Auto Detect"),
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
                IconButton(
                    onClick = { showStatsOverlay = !showStatsOverlay },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (showStatsOverlay) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            else Color.Black.copy(alpha = 0.5f)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Stream Latency Stats",
                        tint = Color.White
                    )
                }
            }
        }

        // Overlay: Real-time network and stream statistics dashboard (Cinema Engine HUD)
        AnimatedVisibility(
            visible = showStatsOverlay,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .width(280.dp)
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.NetworkCheck,
                            contentDescription = "Network Link Statistics",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CINEMA ENGINE STATS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                    StatRow("Network Latency", "${analyticsLatency} ms")
                    StatRow("Resolution Max", stream.resolution ?: "1920x1080")
                    StatRow("Stream Bitrate", analyticsBitrate)
                    StatRow("Framerate", "${analyticsFps} FPS")
                    StatRow("Video Codec", analyticsVideo)
                    StatRow("Audio Codec", analyticsAudio)

                    Column {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Buffer Health", color = Color.Gray, fontSize = 11.sp)
                            Text("${analyticsBuffer.toInt()}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = analyticsBuffer / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = if (analyticsBuffer > 60f) EmeraldGreen else MaterialTheme.colorScheme.primary,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }

        // Bottom Controls HUD Overlay
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                // If VOD, show progress bar slider
                if (!stream.isLive && totalDuration > 0) {
                    Column(modifier = Modifier.padding(bottom = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatTime(currentPosition),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = formatTime(totalDuration),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Slider(
                            value = currentPosition.toFloat(),
                            onValueChange = { value ->
                                currentPosition = value.toLong()
                                exoPlayer?.seekTo(currentPosition)
                            },
                            valueRange = 0f..totalDuration.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                            )
                        )
                    }
                }

                // Primary Controller Toggles ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            exoPlayer?.let { player ->
                                val target = (player.currentPosition - 10000L).coerceAtLeast(0L)
                                player.seekTo(target)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay10,
                            contentDescription = "Rewind 10 Seconds",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Main PLAY PAUSE button
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                exoPlayer?.let { player ->
                                    if (player.isPlaying) {
                                        player.pause()
                                    } else {
                                        player.play()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play Status Toggle",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            exoPlayer?.let { player ->
                                val target = (player.currentPosition + 10000L).coerceAtMost(player.duration)
                                player.seekTo(target)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forward10,
                            contentDescription = "Forward 10 Seconds",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
    }
}

private fun formatTime(millis: Long): String {
    val totalSecs = millis / 1000
    val secs = totalSecs % 60
    val mins = (totalSecs / 60) % 60
    val hours = totalSecs / 3600
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
