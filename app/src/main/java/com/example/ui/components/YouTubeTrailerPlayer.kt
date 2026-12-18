package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.MediaVideo
import com.example.ui.theme.CineTheme
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.delay

private const val EMBED_TIMEOUT_MS = 6_000L

@Composable
fun YouTubeTrailerPlayer(
    trailer: MediaVideo?,
    trailerCandidates: List<MediaVideo> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val candidates = remember(trailer, trailerCandidates) {
        val base = if (trailerCandidates.isNotEmpty()) {
            trailerCandidates
        } else {
            listOfNotNull(trailer)
        }
        base.filter { it.key.isNotBlank() }.distinctBy { it.key }
    }
    if (candidates.isEmpty()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedIndex by remember(candidates) { mutableIntStateOf(0) }
    val activeTrailer = candidates[selectedIndex.coerceIn(0, candidates.lastIndex)]

    var attemptKey by remember(activeTrailer.key) { mutableIntStateOf(0) }
    var isPlayerRequested by remember(activeTrailer.key, attemptKey) { mutableStateOf(false) }
    var hasReachedReadyOrPlaying by remember(activeTrailer.key, attemptKey) { mutableStateOf(false) }
    var hasPlaybackError by remember(activeTrailer.key, attemptKey) { mutableStateOf(false) }
    var errorStatusMessage by remember(activeTrailer.key, attemptKey) { mutableStateOf<String?>(null) }
    var hasAutoLaunchedExternal by remember(activeTrailer.key, attemptKey) { mutableStateOf(false) }

    LaunchedEffect(isPlayerRequested, hasReachedReadyOrPlaying, hasPlaybackError, activeTrailer.key, attemptKey) {
        if (isPlayerRequested && !hasReachedReadyOrPlaying && !hasPlaybackError) {
            delay(EMBED_TIMEOUT_MS)
            if (!hasReachedReadyOrPlaying && !hasPlaybackError) {
                hasPlaybackError = true
                errorStatusMessage = "Embedded player timed out (6s) — opened in YouTube."
                if (!hasAutoLaunchedExternal) {
                    hasAutoLaunchedExternal = true
                    openYouTubeTrailerExternally(context, activeTrailer)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("youtube_trailer_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (activeTrailer.official) "OFFICIAL TRAILER" else "TRAILER",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (activeTrailer.official) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "Official",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        ) {
            if (!isPlayerRequested || hasPlaybackError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            if (hasPlaybackError) {
                                openYouTubeTrailerExternally(context, activeTrailer)
                            } else {
                                isPlayerRequested = true
                            }
                        }
                        .testTag(if (hasPlaybackError) "trailer_error_fallback" else "trailer_lazy_thumbnail"),
                ) {
                    AsyncImage(
                        model = activeTrailer.youtubeThumbnailUrl,
                        contentDescription = "${activeTrailer.name} trailer thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        CineTheme.extraColors.posterOverlayScrim.copy(alpha = 0.25f),
                                        CineTheme.extraColors.posterOverlayScrim.copy(alpha = 0.80f),
                                    )
                                )
                            )
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(62.dp)
                            .align(Alignment.Center),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = if (hasPlaybackError) {
                                    "Watch trailer in YouTube"
                                } else {
                                    "Play trailer"
                                },
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = activeTrailer.name.ifBlank { "Watch Trailer" },
                            style = MaterialTheme.typography.labelLarge,
                            color = CineTheme.extraColors.posterOverlayContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (hasPlaybackError) {
                            Text(
                                text = errorStatusMessage ?: "Embedded player unavailable — tap to open in YouTube",
                                style = MaterialTheme.typography.labelMedium,
                                color = CineTheme.extraColors.posterOverlayContent.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else {
                key(activeTrailer.key, attemptKey) {
                    val playerViewHolder = remember { arrayOfNulls<YouTubePlayerView>(1) }
                    DisposableEffect(lifecycleOwner, activeTrailer.key, attemptKey) {
                        onDispose {
                            playerViewHolder[0]?.let { view ->
                                lifecycleOwner.lifecycle.removeObserver(view)
                                view.release()
                            }
                            playerViewHolder[0] = null
                        }
                    }

                    AndroidView(
                        factory = { ctx ->
                            YouTubePlayerView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                enableAutomaticInitialization = false
                                lifecycleOwner.lifecycle.addObserver(this)

                                val options = IFramePlayerOptions.Builder(ctx)
                                    .controls(1)
                                    .rel(0)
                                    .origin("https://${ctx.packageName}")
                                    .build()

                                initialize(
                                    object : AbstractYouTubePlayerListener() {
                                        override fun onReady(youTubePlayer: YouTubePlayer) {
                                            post {
                                                hasReachedReadyOrPlaying = true
                                            }
                                            youTubePlayer.loadVideo(activeTrailer.key, 0f)
                                        }

                                        override fun onStateChange(
                                            youTubePlayer: YouTubePlayer,
                                            state: PlayerConstants.PlayerState,
                                        ) {
                                            if (state == PlayerConstants.PlayerState.PLAYING) {
                                                post {
                                                    hasReachedReadyOrPlaying = true
                                                }
                                            }
                                        }

                                        override fun onError(
                                            youTubePlayer: YouTubePlayer,
                                            error: PlayerConstants.PlayerError,
                                        ) {
                                            post {
                                                hasPlaybackError = true
                                                errorStatusMessage = describePlayerError(error)
                                                if (!hasAutoLaunchedExternal) {
                                                    hasAutoLaunchedExternal = true
                                                    openYouTubeTrailerExternally(context, activeTrailer)
                                                }
                                            }
                                        }
                                    },
                                    true,
                                    options,
                                )
                                playerViewHolder[0] = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("trailer_youtube_player_view"),
                    )
                }
            }
        }

        if (errorStatusMessage != null) {
            Text(
                text = errorStatusMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("trailer_error_status_text"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeTrailer.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (candidates.size > 1) {
                    TextButton(
                        onClick = {
                            selectedIndex = (selectedIndex + 1) % candidates.size
                            attemptKey += 1
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("try_another_trailer_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Try another video (${selectedIndex + 1}/${candidates.size})")
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { openYouTubeTrailerExternally(context, activeTrailer) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_youtube_external_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "YouTube",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun describePlayerError(error: PlayerConstants.PlayerError): String = when (error.name) {
    "REQUEST_MISSING_HTTP_REFERER" ->
        "YouTube embed error 153 (missing/invalid embedder referer) — opened in YouTube."
    "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER" ->
        "Video cannot play embedded (YouTube error 150) — opened in YouTube."
    "VIDEO_NOT_FOUND" ->
        "YouTube video unavailable (error 100) — opened in YouTube."
    "INVALID_PARAMETER_IN_REQUEST" ->
        "Invalid YouTube video parameter (error 2) — opened in YouTube."
    "HTML_5_PLAYER" ->
        "YouTube WebView player error (error 5) — opened in YouTube."
    else ->
        "YouTube player error (${error.name}) — opened in YouTube."
}

private fun openYouTubeTrailerExternally(
    context: Context,
    trailer: MediaVideo,
) {
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:${trailer.key}"))
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(trailer.youtubeWatchUrl))
    try {
        context.startActivity(appIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(webIntent)
        } catch (_: ActivityNotFoundException) {
            // No browser or YouTube client installed
        }
    }
}
