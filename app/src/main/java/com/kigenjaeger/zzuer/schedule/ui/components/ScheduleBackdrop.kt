package com.kigenjaeger.zzuer.schedule.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.kigenjaeger.zzuer.schedule.ui.theme.LocalIsDarkTheme
import androidx.compose.material3.MaterialTheme

/** Shared backdrop for the two schedule screens, keeping custom wallpapers readable. */
@Composable
fun ScheduleBackdrop(
    wallpaperPath: String?,
    modifier: Modifier = Modifier
) {
    val dark = LocalIsDarkTheme.current
    val hasWallpaper = !wallpaperPath.isNullOrBlank()
    val base = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        base,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (dark) 0.32f else 0.38f),
                        base
                    )
                )
            )
    ) {
        if (hasWallpaper) {
            AsyncImage(
                model = wallpaperPath,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        val veil = if (dark) Color(0xFF071510) else Color(0xFFF5FBF8)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            veil.copy(alpha = if (hasWallpaper) 0.36f else 0.08f),
                            Color.Transparent,
                            veil.copy(alpha = if (hasWallpaper) 0.48f else 0.14f)
                        )
                    )
                )
        )
    }
}

/** Keeps the selected wallpaper behind every destination, including nested settings screens. */
@Composable
fun AppBackdrop(
    wallpaperPath: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        ScheduleBackdrop(wallpaperPath = wallpaperPath)
        content()
    }
}
