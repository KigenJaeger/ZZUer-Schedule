package com.kigenjaeger.zzuer.schedule.ui.theme

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.graphics.drawable.toDrawable
import com.kigenjaeger.zzuer.schedule.data.model.AppSettingsModel
import com.kigenjaeger.zzuer.schedule.data.model.AppThemeMode
import com.kigenjaeger.zzuer.schedule.data.model.DualColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/**
 * 定义一个用于全局同步深色模式状态的 Local 变量
 */
val LocalIsDarkTheme = staticCompositionLocalOf { false }

/**
 * 从背景图多点位取到的课程块配色。
 * 为空表示没有背景图（或未开启动态取色），此时课程块使用内置默认色板。
 */
val LocalWallpaperCourseColors = staticCompositionLocalOf<List<DualColor>> { emptyList() }

private val YujianShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

/**
 * 外部调用的快捷主题函数
 * 自动根据 AppSettingsModel 处理所有主题逻辑
 */
@Composable
fun ShiguangScheduleTheme(
    settings: AppSettingsModel,
    wallpaperPath: String? = null,
    content: @Composable () -> Unit
) {
    val darkTheme = when (settings.themeMode) {
        AppThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        ShiguangScheduleTheme(
            darkTheme = darkTheme,
            dynamicColor = settings.useDynamicColor,
            customLightPrimary = Color(settings.customLightPrimary),
            customDarkPrimary = Color(settings.customDarkPrimary),
            wallpaperPath = wallpaperPath,
            content = content
        )
    }
}

/**
 * 核心主题实现函数
 */
@Composable
fun ShiguangScheduleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    customLightPrimary: Color = Purple40,
    customDarkPrimary: Color = Purple80,
    wallpaperPath: String? = null,
    content: @Composable () -> Unit
) {
    // Dynamic color is intentionally derived from the user's selected wallpaper. Decoding is
    // keyed by the path and performed off the main thread, so scrolling never repeats bitmap work.
    val wallpaperPalette = rememberWallpaperPalette(if (dynamicColor) wallpaperPath else null).value
    val lightPrimary = if (dynamicColor) {
        wallpaperPalette?.lightPrimary ?: MonetFallbackLightPrimary
    } else customLightPrimary
    val darkPrimary = if (dynamicColor) {
        wallpaperPalette?.darkPrimary ?: MonetFallbackDarkPrimary
    } else customDarkPrimary

    val baseColorScheme = if (darkTheme) {
            darkColorScheme(
                primary = darkPrimary,
                onPrimary = Color(0xFF101412),
                primaryContainer = darkPrimary.copy(alpha = 0.32f),
                onPrimaryContainer = Color.White,
                secondary = wallpaperPalette?.darkSecondary ?: YujianAmberDark,
                onSecondary = Color(0xFF101412),
                secondaryContainer = (wallpaperPalette?.darkSecondary ?: YujianAmberDark).copy(alpha = 0.30f),
                onSecondaryContainer = Color.White,
                tertiary = wallpaperPalette?.darkTertiary ?: Color(0xFFA4C9B1),
                onTertiary = Color(0xFF101412),
                tertiaryContainer = (wallpaperPalette?.darkTertiary ?: Color(0xFFA4C9B1)).copy(alpha = 0.28f),
                onTertiaryContainer = Color.White,
                background = YujianNight,
                onBackground = Color.White,
                surface = YujianNightSurface.copy(alpha = 0.92f),
                onSurface = Color.White,
                surfaceVariant = Color(0xFF414941),
                onSurfaceVariant = Color.White.copy(alpha = 0.78f),
                surfaceContainerLowest = Color(0xFF0B100B),
                surfaceContainerLow = Color(0xFF172922).copy(alpha = 0.78f),
                surfaceContainer = Color(0xFF1B3028).copy(alpha = 0.82f),
                surfaceContainerHigh = Color(0xFF263C33).copy(alpha = 0.86f),
                surfaceContainerHighest = Color(0xFF314A3F).copy(alpha = 0.9f),
                outline = Color(0xFF8A958A),
                outlineVariant = Color(0xFF414B42)
            )
        } else {
            lightColorScheme(
                primary = lightPrimary,
                onPrimary = Color.White,
                primaryContainer = lightPrimary.copy(alpha = 0.18f),
                onPrimaryContainer = YujianNavy,
                secondary = wallpaperPalette?.lightSecondary ?: YujianAmber,
                onSecondary = Color.White,
                secondaryContainer = (wallpaperPalette?.lightSecondary ?: YujianAmber).copy(alpha = 0.16f),
                onSecondaryContainer = Color(0xFF21372A),
                tertiary = wallpaperPalette?.lightTertiary ?: Color(0xFF3D6350),
                onTertiary = Color.White,
                tertiaryContainer = (wallpaperPalette?.lightTertiary ?: Color(0xFF3D6350)).copy(alpha = 0.15f),
                onTertiaryContainer = Color(0xFF002111),
                background = YujianPaper,
                onBackground = YujianInk,
                surface = YujianPaper.copy(alpha = 0.92f),
                onSurface = YujianInk,
                surfaceVariant = Color(0xFFDDE7DE),
                onSurfaceVariant = Color(0xFF414A42),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF3FAF5).copy(alpha = 0.74f),
                surfaceContainer = Color(0xFFEAF5EE).copy(alpha = 0.80f),
                surfaceContainerHigh = Color(0xFFE1F0E7).copy(alpha = 0.86f),
                surfaceContainerHighest = Color(0xFFD8E9DE).copy(alpha = 0.9f),
                outline = Color(0xFF707970),
                outlineVariant = Color(0xFFC0C9BF)
            )
    }

    val glassSurface = if (darkTheme) Color(0xFF242629).copy(alpha = 0.76f) else Color.White.copy(alpha = 0.78f)
    val colorScheme = baseColorScheme.copy(
        background = baseColorScheme.background.copy(alpha = if (darkTheme) 0.58f else 0.52f),
        surface = glassSurface,
        surfaceVariant = if (darkTheme) Color(0xFF35363A).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.68f),
        surfaceContainerLowest = glassSurface.copy(alpha = if (darkTheme) 0.66f else 0.60f),
        surfaceContainerLow = glassSurface.copy(alpha = if (darkTheme) 0.70f else 0.66f),
        surfaceContainer = glassSurface.copy(alpha = if (darkTheme) 0.74f else 0.72f),
        surfaceContainerHigh = glassSurface.copy(alpha = 0.78f),
        surfaceContainerHighest = glassSurface.copy(alpha = if (darkTheme) 0.82f else 0.84f)
    )

    // 处理系统状态栏和导航栏外观
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            val backgroundColor = baseColorScheme.background.toArgb()
            window.setBackgroundDrawable(backgroundColor.toDrawable())

            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()

            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalWallpaperCourseColors provides (wallpaperPalette?.courseColors ?: emptyList())
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = YujianShapes,
            content = content
        )
    }
}

private val MonetFallbackLightPrimary = Color(0xFF617D72)
private val MonetFallbackDarkPrimary = Color(0xFFB6D6C8)

private data class WallpaperPalette(
    val lightPrimary: Color,
    val darkPrimary: Color,
    val lightSecondary: Color,
    val darkSecondary: Color,
    val lightTertiary: Color,
    val darkTertiary: Color,
    /** 从壁纸多点位取到的课程块配色（浅/深主题成对）。 */
    val courseColors: List<DualColor>
)

@Composable
private fun rememberWallpaperPalette(path: String?) = produceState<WallpaperPalette?>(
    initialValue = null,
    key1 = path
) {
    value = if (path.isNullOrBlank()) null else withContext(Dispatchers.IO) { sampleWallpaper(path) }
}

private fun sampleWallpaper(path: String): WallpaperPalette? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = max(1, max(bounds.outWidth, bounds.outHeight) / 96)
        inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
    }
    val bitmap = BitmapFactory.decodeFile(path, options) ?: return null
    return try {
        var red = 0L
        var green = 0L
        var blue = 0L
        var count = 0L
        val stepX = max(1, bitmap.width / 32)
        val stepY = max(1, bitmap.height / 32)
        for (y in 0 until bitmap.height step stepY) {
            for (x in 0 until bitmap.width step stepX) {
                val pixel = bitmap.getPixel(x, y)
                red += AndroidColor.red(pixel)
                green += AndroidColor.green(pixel)
                blue += AndroidColor.blue(pixel)
                count++
            }
        }
        if (count == 0L) return null
        val average = Color(AndroidColor.rgb((red / count).toInt(), (green / count).toInt(), (blue / count).toInt()))
        WallpaperPalette(
            lightPrimary = wallpaperTone(average, 0f, 0.58f, 0.60f),
            darkPrimary = wallpaperTone(average, 0f, 0.48f, 0.78f),
            lightSecondary = wallpaperTone(average, 28f, 0.46f, 0.66f),
            darkSecondary = wallpaperTone(average, 28f, 0.40f, 0.82f),
            lightTertiary = wallpaperTone(average, -34f, 0.42f, 0.56f),
            darkTertiary = wallpaperTone(average, -34f, 0.36f, 0.76f),
            courseColors = sampleCourseColors(bitmap)
        )
    } finally {
        bitmap.recycle()
    }
}

/**
 * 课程块配色的多点位取样。
 *
 * 把壁纸切成 4x3 共 12 个区块，每块取平均色作为一个课程色的色相来源，
 * 于是配色会跟着背景图不同位置的颜色走，而不是全部由一个平均色推导。
 * 每个区块再按主题分别规范化明度/饱和度：浅色主题给明艳的浅色块配深字，
 * 深色主题给深沉的暗色块配浅字，保证文字始终可读。
 */
private fun sampleCourseColors(bitmap: android.graphics.Bitmap): List<DualColor> {
    val columns = 4
    val rows = 3
    val result = mutableListOf<DualColor>()

    for (row in 0 until rows) {
        for (column in 0 until columns) {
            val startX = bitmap.width * column / columns
            val endX = bitmap.width * (column + 1) / columns
            val startY = bitmap.height * row / rows
            val endY = bitmap.height * (row + 1) / rows

            var red = 0L
            var green = 0L
            var blue = 0L
            var count = 0L
            val stepX = max(1, (endX - startX) / 8)
            val stepY = max(1, (endY - startY) / 8)
            for (y in startY until endY step stepY) {
                for (x in startX until endX step stepX) {
                    val pixel = bitmap.getPixel(x, y)
                    red += AndroidColor.red(pixel)
                    green += AndroidColor.green(pixel)
                    blue += AndroidColor.blue(pixel)
                    count++
                }
            }
            if (count == 0L) continue

            val regionColor = Color(
                AndroidColor.rgb((red / count).toInt(), (green / count).toInt(), (blue / count).toInt())
            )
            val hsv = FloatArray(3)
            AndroidColor.colorToHSV(regionColor.toArgb(), hsv)
            // 灰度区块（饱和度过低）会导致课程块糊成一片，给它补一点饱和度。
            val saturation = hsv[1].coerceAtLeast(0.35f)

            result += DualColor(
                // 浅色主题：明艳、偏亮，配深色文字。
                light = wallpaperTone(regionColor, 0f, saturation.coerceIn(0.42f, 0.70f), 0.90f),
                // 深色主题：同色相但深沉低明度，配浅色文字。
                dark = wallpaperTone(regionColor, 0f, saturation.coerceIn(0.45f, 0.85f), 0.38f)
            )
        }
    }
    return result
}

private fun wallpaperTone(base: Color, hueShift: Float, saturation: Float, value: Float): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(base.toArgb(), hsv)
    hsv[0] = (hsv[0] + hueShift + 360f) % 360f
    hsv[1] = saturation
    hsv[2] = value
    return Color(AndroidColor.HSVToColor(hsv))
}
