package com.kigenjaeger.zzuer.schedule.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.widget.RemoteViews

/** Resolves widget course colors from the phone's Monet palette with a calm fallback. */
object WidgetPalette {
    private val lightFallback = intArrayOf(
        0xB8B7E4D6L.toInt(), 0xB8B8E1F5L.toInt(), 0xB8D9CBF2L.toInt(),
        0xB8F2C9D9L.toInt(), 0xB8F6D5B8L.toInt(), 0xB8D9E6B6L.toInt()
    )
    private val darkFallback = intArrayOf(
        0xB85A8375L.toInt(), 0xB8577188L.toInt(), 0xB8687EA1L.toInt(),
        0xB889667CL.toInt(), 0xB87B7560L.toInt(), 0xB8658474L.toInt()
    )

    fun courseColor(context: Context, index: Int): Int {
        val isDark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            val palette = if (isDark) darkFallback else lightFallback
            return palette[index.mod(palette.size)]
        }
        val colors = intArrayOf(
            context.getColor(if (isDark) android.R.color.system_accent1_600 else android.R.color.system_accent1_100),
            context.getColor(if (isDark) android.R.color.system_accent2_600 else android.R.color.system_accent2_100),
            context.getColor(if (isDark) android.R.color.system_accent3_600 else android.R.color.system_accent3_100),
            context.getColor(if (isDark) android.R.color.system_accent1_500 else android.R.color.system_accent1_200),
            context.getColor(if (isDark) android.R.color.system_accent2_500 else android.R.color.system_accent2_200),
            context.getColor(if (isDark) android.R.color.system_accent3_500 else android.R.color.system_accent3_200)
        )
        return (colors[index.mod(colors.size)] and 0x00FFFFFF) or -0x4D000000
    }

    fun applyCourseStyle(context: Context, views: RemoteViews, backgroundId: Int, indicatorId: Int, courseIndex: Int) {
        val color = courseColor(context, courseIndex)
        views.setInt(backgroundId, "setColorFilter", color)
        views.setInt(indicatorId, "setColorFilter", color or -0x1000000)
    }
}
