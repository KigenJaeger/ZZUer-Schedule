package com.kigenjaeger.zzuer.schedule

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kigenjaeger.zzuer.schedule.data.model.StartScreen
import com.kigenjaeger.zzuer.schedule.ui.schedule.WeeklyScheduleScreen
import com.kigenjaeger.zzuer.schedule.ui.schoolselection.list.AdapterSelectionScreen
import com.kigenjaeger.zzuer.schedule.ui.schoolselection.list.SchoolSelectionListScreen
import com.kigenjaeger.zzuer.schedule.ui.schoolselection.web.WebViewScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.SettingsScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.SettingsViewModel
import com.kigenjaeger.zzuer.schedule.ui.settings.backup.BackupScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.conversion.CourseTableConversionScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.course.AddEditCourseScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.coursemanagement.CourseInstanceListScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.coursemanagement.CourseNameListScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.coursetables.ManageCourseTablesScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.style.StyleSettingsScreen
import com.kigenjaeger.zzuer.schedule.ui.settings.time.TimeSlotManagementScreen
import com.kigenjaeger.zzuer.schedule.ui.components.AppBackdrop
import com.kigenjaeger.zzuer.schedule.ui.theme.ShiguangScheduleTheme
import com.kigenjaeger.zzuer.schedule.ui.today.TodayScheduleScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.uiState.collectAsState()

            // 设置读取完成前先铺好主题与壁纸底衬，避免清后台重进时闪一下白屏/空表。
            ShiguangScheduleTheme(
                settings = state.appSettings,
                wallpaperPath = state.wallpaperPath
            ) {
                AppBackdrop(wallpaperPath = state.wallpaperPath) {
                    if (state.isReady) {
                        val startDest = remember(state.appSettings.startScreen) {
                            when (state.appSettings.startScreen) {
                                StartScreen.COURSE_SCHEDULE -> Destination.CourseSchedule
                                StartScreen.TODAY_SCHEDULE -> Destination.TodaySchedule
                            }
                        }
                        AppNavigation(startDestination = startDest)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(startDestination: Destination) {
    val backStack = rememberNavBackStack(startDestination)

    // 当前选中的主 tab（持久保留，不走 NavDisplay 销毁/重建）
    var currentMainTab by remember { mutableStateOf(startDestination) }

    val onNavigate: (Destination) -> Unit = remember(backStack) {
        { dest ->
            if (dest.isMainScreen) {
                currentMainTab = dest
                // 主 tab 切换不动 backStack，这样 ViewModel 不会被销毁
                if (backStack.size > 1) {
                    // 回到主页时清理已打开的二级页面
                    while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                }
                backStack[0] = dest
            } else {
                if (backStack.lastOrNull() != dest) {
                    backStack.add(dest)
                }
            }
        }
    }

    val onBack: () -> Unit = remember(backStack) {
        {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
    }

    val emphasizedDecelerate = CubicBezierEasing(0.2f, 0.85f, 0.7f, 1f)
    val emphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val mainEnterSpec = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
    val mainExitSpec = tween<Float>(durationMillis = 140, easing = emphasizedAccelerate)
    val detailEnterSpec = tween<Float>(durationMillis = 280, easing = emphasizedDecelerate)
    val detailExitSpec = tween<Float>(durationMillis = 160, easing = emphasizedAccelerate)

    // 三个主 tab 始终保持组合（ViewModel 不销毁），切换用动画淡入淡出
    val targetAlphaTodaySchedule = if (currentMainTab is Destination.TodaySchedule && backStack.size <= 1) 1f else 0f
    val targetAlphaCourseSchedule = if (currentMainTab is Destination.CourseSchedule && backStack.size <= 1) 1f else 0f
    val targetAlphaSettings = if (currentMainTab is Destination.Settings && backStack.size <= 1) 1f else 0f

    val animSpec = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
    val alphaTodaySchedule by animateFloatAsState(targetAlphaTodaySchedule, animSpec, label = "tabAlphaToday")
    val alphaCourseSchedule by animateFloatAsState(targetAlphaCourseSchedule, animSpec, label = "tabAlphaCourse")
    val alphaSettings by animateFloatAsState(targetAlphaSettings, animSpec, label = "tabAlphaSettings")

    Box(modifier = Modifier.fillMaxSize()) {
        // 今日课表
        Box(modifier = Modifier
            .fillMaxSize()
            .zIndex(if (currentMainTab is Destination.TodaySchedule) 1f else 0f)
            .graphicsLayer { alpha = alphaTodaySchedule }
        ) {
            TodayScheduleScreen(onNavigate, onBack)
        }
        // 周课表
        Box(modifier = Modifier
            .fillMaxSize()
            .zIndex(if (currentMainTab is Destination.CourseSchedule) 1f else 0f)
            .graphicsLayer { alpha = alphaCourseSchedule }
        ) {
            WeeklyScheduleScreen(onNavigate, onBack)
        }
        // 设置
        Box(modifier = Modifier
            .fillMaxSize()
            .zIndex(if (currentMainTab is Destination.Settings) 1f else 0f)
            .graphicsLayer { alpha = alphaSettings }
        ) {
            SettingsScreen(onNavigate, onBack)
        }

        // 二级页面通过 NavDisplay 覆盖在上方
        if (backStack.size > 1) {
            // 主 tab 为保活而始终留在组合树中；在二级页打开时，它们会透明但仍可命中触摸。
            // 将 NavDisplay 放入更高的层级，避免透明主页面把二级页的点击误派发到自身。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = onBack,
                    transitionSpec = {
                        (fadeIn(animationSpec = detailEnterSpec) + scaleIn(initialScale = 0.97f, animationSpec = detailEnterSpec)) togetherWith
                            (fadeOut(animationSpec = detailExitSpec) + scaleOut(targetScale = 0.99f, animationSpec = detailExitSpec))
                    },
                    popTransitionSpec = {
                        (fadeIn(animationSpec = detailEnterSpec) + scaleIn(initialScale = 0.97f, animationSpec = detailEnterSpec)) togetherWith
                            (fadeOut(animationSpec = detailExitSpec) + scaleOut(targetScale = 0.99f, animationSpec = detailExitSpec))
                    },
                    predictivePopTransitionSpec = {
                        (fadeIn(animationSpec = detailEnterSpec) + scaleIn(initialScale = 0.97f, animationSpec = detailEnterSpec)) togetherWith
                            (fadeOut(animationSpec = detailExitSpec) + scaleOut(targetScale = 0.99f, animationSpec = detailExitSpec))
                    },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator()
                    )
                ) { key ->
                    val destination = key as Destination
                    NavEntry(key = key, metadata = metadata { put(ShiguangNavMetadata.IsMainScreenKey, false) }) {
                        Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                            DetailScreenContent(targetDest = destination, onNavigate = onNavigate, onBack = onBack)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreenContent(
    targetDest: Destination,
    onNavigate: (Destination) -> Unit,
    onBack: () -> Unit
) {
    when (targetDest) {
        Destination.TimeSlotSettings -> TimeSlotManagementScreen(onNavigate, onBack)
        Destination.ManageCourseTables -> ManageCourseTablesScreen(onNavigate, onBack)
        Destination.SchoolSelectionListScreen -> SchoolSelectionListScreen(onNavigate, onBack)
        Destination.CourseTableConversion -> CourseTableConversionScreen(onNavigate, onBack)
        Destination.CourseManagementList -> CourseNameListScreen(onNavigate, onBack)
        Destination.StyleSettings -> StyleSettingsScreen(onBack)
        Destination.BackupAndRestore -> BackupScreen(onBack)
        is Destination.AdapterSelection -> AdapterSelectionScreen(
            onNavigate, onBack, targetDest.schoolId, targetDest.schoolName, targetDest.categoryNumber, targetDest.resourceFolder
        )
        is Destination.WebView -> WebViewScreen(
            onNavigate, onBack, targetDest.initialUrl, targetDest.assetJsPath
        )
        is Destination.AddEditCourse -> AddEditCourseScreen(
            onBack, targetDest.courseId
        )
        is Destination.CourseManagementDetail -> CourseInstanceListScreen(
            targetDest.courseName, onBack, onNavigate
        )
        else -> {}
    }
}
