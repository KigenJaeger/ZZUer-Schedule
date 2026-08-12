package com.kigenjaeger.zzuer.schedule.widget.list_vertical

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.kigenjaeger.zzuer.schedule.MainActivity
import com.kigenjaeger.zzuer.schedule.R
import com.kigenjaeger.zzuer.schedule.widget.WidgetCourseProto
import com.kigenjaeger.zzuer.schedule.widget.WidgetPalette
import com.kigenjaeger.zzuer.schedule.widget.WidgetSnapshot
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

/** A seven-column weekly board whose rows are aligned by course start time. */
object ListVerticalNativeRenderer {

    fun render(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_list_vertical_native)
        resetWidgetState(views)
        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))

        val currentWeek = snapshot.current_week.takeIf { it > 0 }
        if (currentWeek == null) {
            showFullStatus(
                views,
                context.getString(R.string.title_vacation),
                context.getString(R.string.widget_vacation_expecting)
            )
            return views
        }

        val weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val coursesByDate = snapshot.courses
            .asSequence()
            .filter { !it.is_skipped }
            .mapNotNull { course ->
                runCatching { LocalDate.parse(course.date) }.getOrNull()?.let { it to course }
            }
            .filter { (date, _) -> date in weekStart..weekEnd }
            .groupBy({ it.first }, { it.second })

        val courses = coursesByDate.values.sumOf(List<WidgetCourseProto>::size)
        views.setTextViewText(R.id.tv_header_title, context.getString(R.string.title_current_week, currentWeek.toString()))
        views.setTextViewText(R.id.tv_header_count_summary, context.getString(R.string.widget_course_total_count, courses))

        if (courses == 0) {
            showInnerStatus(views, context.getString(R.string.text_no_course))
        } else {
            renderWeek(context, views, weekStart, coursesByDate)
        }
        return views
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun resetWidgetState(views: RemoteViews) {
        views.setViewVisibility(R.id.container_full_status, View.GONE)
        views.setViewVisibility(R.id.inner_content_card, View.VISIBLE)
        views.setViewVisibility(R.id.container_week_day_headers, View.GONE)
        views.setViewVisibility(R.id.container_week_time_rows, View.GONE)
        views.setViewVisibility(R.id.container_status, View.GONE)
        views.removeAllViews(R.id.container_week_day_headers)
        views.removeAllViews(R.id.container_week_time_rows)
    }

    private fun renderWeek(
        context: Context,
        views: RemoteViews,
        weekStart: LocalDate,
        coursesByDate: Map<LocalDate, List<WidgetCourseProto>>
    ) {
        val weekdayNames = context.resources.getStringArray(R.array.week_days_short_names)
        views.setViewVisibility(R.id.container_week_day_headers, View.VISIBLE)
        views.setViewVisibility(R.id.container_week_time_rows, View.VISIBLE)

        repeat(7) { index ->
            val date = weekStart.plusDays(index.toLong())
            val headerView = RemoteViews(context.packageName, R.layout.widget_week_day_header)
            headerView.setTextViewText(
                R.id.tv_week_day_header,
                "${weekdayNames[index]}\n${date.monthValue}.${date.dayOfMonth}"
            )
            views.addView(R.id.container_week_day_headers, headerView)
        }

        val coursesByDateAndStartTime = coursesByDate.mapValues { (_, dayCourses) ->
            dayCourses.mapNotNull { course ->
                parseStartTime(course.start_time)?.let { it to course }
            }.groupBy({ it.first }, { it.second })
        }
        val startTimes = coursesByDateAndStartTime
            .values
            .asSequence()
            .flatMap { it.keys.asSequence() }
            .distinct()
            .sorted()

        startTimes.forEach { startTime ->
            val timeRow = RemoteViews(context.packageName, R.layout.widget_week_time_row)
            repeat(7) { index ->
                val date = weekStart.plusDays(index.toLong())
                coursesByDateAndStartTime[date]
                    ?.get(startTime)
                    .orEmpty()
                    .forEach { course ->
                        timeRow.addView(dayCellIds[index], createCourseView(context, course))
                    }
            }
            views.addView(R.id.container_week_time_rows, timeRow)
        }
    }

    private fun createCourseView(context: Context, course: WidgetCourseProto): RemoteViews =
        RemoteViews(context.packageName, R.layout.widget_week_course_block).apply {
            setTextViewText(R.id.tv_week_course_name, course.name)
            setTextViewText(
                R.id.tv_week_course_time,
                "${course.start_time.take(5)}\n${course.end_time.take(5)}"
            )
            WidgetPalette.applyCourseStyle(
                context,
                this,
                R.id.week_course_card,
                R.id.week_course_indicator,
                course.color_int
            )
        }

    private fun parseStartTime(value: String): LocalTime? = runCatching {
        LocalTime.parse(value.take(5))
    }.getOrNull()

    private fun showFullStatus(views: RemoteViews, title: String, message: String) {
        views.setViewVisibility(R.id.inner_content_card, View.GONE)
        views.setViewVisibility(R.id.container_full_status, View.VISIBLE)
        views.setTextViewText(R.id.tv_full_status_title, title)
        views.setTextViewText(R.id.tv_full_status_msg, message)
    }

    private fun showInnerStatus(views: RemoteViews, title: String) {
        views.setViewVisibility(R.id.container_week_day_headers, View.GONE)
        views.setViewVisibility(R.id.container_week_time_rows, View.GONE)
        views.setViewVisibility(R.id.container_status, View.VISIBLE)
        views.setTextViewText(R.id.tv_status_title, title)
    }

    private val dayCellIds = intArrayOf(
        R.id.container_week_day_0,
        R.id.container_week_day_1,
        R.id.container_week_day_2,
        R.id.container_week_day_3,
        R.id.container_week_day_4,
        R.id.container_week_day_5,
        R.id.container_week_day_6
    )
}
