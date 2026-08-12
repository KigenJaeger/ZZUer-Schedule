package com.kigenjaeger.zzuer.schedule.ui.settings

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kigenjaeger.zzuer.schedule.Destination
import com.kigenjaeger.zzuer.schedule.R
import com.kigenjaeger.zzuer.schedule.data.model.AppThemeMode
import com.kigenjaeger.zzuer.schedule.ui.components.BottomNavigationBar
import com.kigenjaeger.zzuer.schedule.ui.components.DatePickerModal
import com.kigenjaeger.zzuer.schedule.ui.components.NativeNumberPicker
import com.kigenjaeger.zzuer.schedule.ui.components.FloatingNavigationDefaults
import com.kigenjaeger.zzuer.schedule.ui.theme.LocalIsDarkTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

// 常量，用于统一间距和边距
private val SETTING_PADDING = 16.dp
private val SECTION_SPACING = 16.dp
private val ITEM_SPACING = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigate: (Destination) -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = LocalIsDarkTheme.current
    val topBarContentColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurface

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.title_schedule_settings), color = topBarContentColor) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = topBarContentColor,
                    navigationIconContentColor = topBarContentColor,
                    actionIconContentColor = topBarContentColor
                ),
                scrollBehavior = scrollBehavior
            )
        },
    ) { innerPadding ->
        if (!uiState.isReady) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding))
        } else {
            // 从原子状态中解构数据
            val appSettings = uiState.appSettings
            val courseTableConfig = uiState.courseConfig
            val displayCurrentWeek = uiState.currentWeek

            val showWeekends = courseTableConfig?.showWeekends ?: true
            val semesterStartDateString = courseTableConfig?.semesterStartDate
            val semesterTotalWeeks = courseTableConfig?.semesterTotalWeeks ?: 18
            val firstDayOfWeekInt = courseTableConfig?.firstDayOfWeek ?: DayOfWeek.MONDAY.value

            val semesterStartDate: LocalDate? = remember(semesterStartDateString) {
                semesterStartDateString?.let {
                    try {
                        LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE)
                    } catch (e: DateTimeParseException) {
                        Log.e("SettingsScreen", "Failed to parse date string: $it", e)
                        null
                    }
                }
            }

            var showTotalWeeksDialog by remember { mutableStateOf(false) }
            var showManualWeekDialog by remember { mutableStateOf(false) }
            var showDatePickerModal by remember { mutableStateOf(false) }
            var showFirstDayOfWeekDialog by remember { mutableStateOf(false) }

            // contentPadding 而非 Modifier.padding：列表铺满到屏幕底部，
            // 设置项会从半透明胶囊下方透出来，同时最后一项仍能滑到胶囊上方。
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = SETTING_PADDING),
                contentPadding = PaddingValues(bottom = FloatingNavigationDefaults.ScrollContentClearance),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SECTION_SPACING)
            ) {
                item {
                    // 通用设置卡片
                    AppearanceSettingsSection(
                        themeMode = appSettings.themeMode,
                        useDynamicColor = appSettings.useDynamicColor,
                        onThemeModeChanged = viewModel::onThemeModeChanged,
                        onDynamicColorChanged = viewModel::onUseDynamicColorChanged,
                        onWallpaperClick = { onNavigate(Destination.StyleSettings) }
                    )
                }
                item {
                    GeneralSettingsSection(
                        showNonCurrentWeek = appSettings.showNonCurrentWeekCourses,
                        onShowNonCurrentWeekChanged = { isChecked -> viewModel.onShowNonCurrentWeekChanged(isChecked) },
                        showWeekends = showWeekends,
                        onShowWeekendsChanged = { isChecked -> viewModel.onShowWeekendsChanged(isChecked) },
                        semesterStartDate = semesterStartDate,
                        semesterTotalWeeks = semesterTotalWeeks,
                        firstDayOfWeekInt = firstDayOfWeekInt,
                        displayCurrentWeek = displayCurrentWeek,
                        onSemesterStartDateClick = { showDatePickerModal = true },
                        onSemesterTotalWeeksClick = { showTotalWeeksDialog = true },
                        onManualWeekClick = { showManualWeekDialog = true },
                        onFirstDayOfWeekClick = { showFirstDayOfWeekDialog = true }
                    )
                }
                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp,horizontal = 16.dp),
                        thickness = 1.dp, // 设置分隔线的厚度
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                item {
                    // 高级功能卡片
                    AdvancedSettingsSection(onNavigate = onNavigate)
                }
            }

            if (showDatePickerModal) {
                DatePickerModal(
                    onDateSelected = { selectedDateMillis ->
                        viewModel.onSemesterStartDateSelected(selectedDateMillis)
                    },
                    onDismiss = { showDatePickerModal = false }
                )
            }

            if (showTotalWeeksDialog) {
                NumberPickerDialog(
                    title = stringResource(R.string.dialog_title_select_total_weeks),
                    range = 1..30,
                    initialValue = semesterTotalWeeks,
                    onDismiss = { showTotalWeeksDialog = false },
                    onConfirm = { selectedWeeks ->
                        viewModel.onSemesterTotalWeeksSelected(selectedWeeks)
                        showTotalWeeksDialog = false
                    }
                )
            }

            if (showManualWeekDialog) {
                ManualWeekPickerDialog(
                    totalWeeks = semesterTotalWeeks,
                    currentWeek = displayCurrentWeek,
                    onDismiss = { showManualWeekDialog = false },
                    onConfirm = { weekNumber ->
                        viewModel.onCurrentWeekManuallySet(weekNumber)
                        showManualWeekDialog = false
                    }
                )
            }

            if (showFirstDayOfWeekDialog) {
                DayOfWeekPickerDialog(
                    initialDayOfWeekInt = firstDayOfWeekInt,
                    onDismiss = { showFirstDayOfWeekDialog = false },
                    onConfirm = { selectedDayInt ->
                        viewModel.onFirstDayOfWeekSelected(selectedDayInt)
                        showFirstDayOfWeekDialog = false
                    }
                )
            }
        }
    }
        BottomNavigationBar(
            currentDestination = Destination.Settings,
            onTabSelected = onNavigate,
            isTransparent = true,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/**
 * 通用设置卡片
 */
@Composable
private fun GeneralSettingsSection(
    showNonCurrentWeek: Boolean,
    onShowNonCurrentWeekChanged: (Boolean) -> Unit,
    showWeekends: Boolean,
    onShowWeekendsChanged: (Boolean) -> Unit,
    semesterStartDate: LocalDate?,
    semesterTotalWeeks: Int,
    firstDayOfWeekInt: Int,
    displayCurrentWeek: Int?,
    onSemesterStartDateClick: () -> Unit,
    onSemesterTotalWeeksClick: () -> Unit,
    onManualWeekClick: () -> Unit,
    onFirstDayOfWeekClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = glassCardColors()
    ) {
        Column(
            modifier = Modifier.padding(SETTING_PADDING),
            verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)
        ) {
            Text(
                stringResource(R.string.section_title_general_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // 是否显示非本周课程开关
            SettingItem(
                title = stringResource(R.string.item_show_non_current_week),
                subtitle = stringResource(R.string.desc_show_non_current_week)
            ) {
                Switch(checked = showNonCurrentWeek, onCheckedChange = onShowNonCurrentWeekChanged)
            }

            // 显示周末设置项
            SettingItem(
                title = stringResource(R.string.item_show_weekends),
                subtitle = stringResource(R.string.desc_show_weekends)
            ) {
                Switch(checked = showWeekends, onCheckedChange = onShowWeekendsChanged)
            }

            // 开始上课时间设置项
            SettingItem(
                title = stringResource(R.string.item_set_start_date),
                subtitle = stringResource(R.string.desc_set_start_date),
                onClick = onSemesterStartDateClick
            ) {
                Text(
                    text = semesterStartDate?.format(DateTimeFormatter.ofPattern(stringResource(R.string.date_format_year_month_day)))
                        ?: stringResource(R.string.status_not_set),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // 本学期总周数设置项
            SettingItem(
                title = stringResource(R.string.item_total_weeks),
                subtitle = stringResource(R.string.desc_total_weeks),
                onClick = onSemesterTotalWeeksClick
            ) {
                Text(
                    text = stringResource(R.string.status_total_weeks_format, semesterTotalWeeks),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // 当前周数设置项
            SettingItem(
                title = stringResource(R.string.item_current_week),
                subtitle = stringResource(R.string.desc_current_week_manual),
                onClick = onManualWeekClick
            ) {
                val weekStatusText = when {
                    semesterStartDate == null -> stringResource(R.string.status_set_start_date_first)
                    displayCurrentWeek == null -> stringResource(R.string.title_vacation)
                    else -> stringResource(R.string.status_current_week_format, displayCurrentWeek)
                }
                Text(
                    text = weekStatusText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SettingItem(
                title = stringResource(R.string.item_first_day_of_week),
                subtitle = stringResource(R.string.desc_first_day_of_week),
                onClick = onFirstDayOfWeekClick
            ) {
                val dayText = when (firstDayOfWeekInt) {
                    DayOfWeek.MONDAY.value -> stringResource(R.string.day_of_week_monday)
                    DayOfWeek.SUNDAY.value -> stringResource(R.string.day_of_week_sunday)
                    else -> stringResource(R.string.day_of_week_monday)
                }
                Text(
                    text = dayText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // 快捷操作页面
        }
    }
}

/**
 * 高级功能卡片
 */
@Composable
private fun AdvancedSettingsSection(onNavigate: (Destination) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = glassCardColors()
    ) {
        Column(
            modifier = Modifier.padding(SETTING_PADDING),
            verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)
        ) {
            Text(
                stringResource(R.string.section_title_advanced_features),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            // 课表导入/导出设置项
            SettingItem(
                title = stringResource(R.string.item_course_conversion),
                subtitle = stringResource(R.string.desc_course_conversion),
                onClick = { onNavigate(Destination.CourseTableConversion) }
            )
            // 课程提醒设置项
            // 管理课表设置项
            SettingItem(
                title = stringResource(R.string.title_manage_course_tables),
                subtitle = stringResource(R.string.desc_manage_course_tables),
                onClick = { onNavigate(Destination.ManageCourseTables) }
            )

            // 课程管理设置项
            SettingItem(
                title = stringResource(R.string.item_course_management),
                subtitle = stringResource(R.string.desc_course_management),
                onClick = { onNavigate(Destination.CourseManagementList) }
            )

            // 自定义时间段设置项
            SettingItem(
                title = stringResource(R.string.item_time_slot_customization),
                subtitle = stringResource(R.string.desc_time_slot_customization),
                onClick = { onNavigate(Destination.TimeSlotSettings) }
            )

            // 个性化配置
            // 更多选项设置项
        }
    }
}

/**
 * 封装单个设置项的可组合函数，提高代码复用性
 */
@Composable
private fun AppearanceSettingsSection(
    themeMode: AppThemeMode,
    useDynamicColor: Boolean,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onWallpaperClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = glassCardColors()
    ) {
        Column(
            modifier = Modifier.padding(SETTING_PADDING),
            verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)
        ) {
            Text(
                text = stringResource(R.string.theme_settings_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.theme_mode_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ThemeModeSelector(
                selectedMode = themeMode,
                onModeSelected = onThemeModeChanged
            )
            SettingItem(
                title = stringResource(R.string.dynamic_color_title),
                subtitle = stringResource(R.string.dynamic_color_desc)
            ) {
                Switch(checked = useDynamicColor, onCheckedChange = onDynamicColorChanged)
            }
            SettingItem(
                title = stringResource(R.string.item_personalization),
                subtitle = stringResource(R.string.desc_personalization),
                onClick = onWallpaperClick
            )
        }
    }
}

@Composable
private fun ThemeModeSelector(
    selectedMode: AppThemeMode,
    onModeSelected: (AppThemeMode) -> Unit
) {
    val modes = listOf(
        AppThemeMode.FOLLOW_SYSTEM to stringResource(R.string.theme_follow_system),
        AppThemeMode.LIGHT to stringResource(R.string.theme_light),
        AppThemeMode.DARK to stringResource(R.string.theme_dark)
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun glassCardColors() = CardDefaults.cardColors(
    containerColor = if (LocalIsDarkTheme.current) {
        Color(0xFF2A2B2F).copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.76f)
    },
    contentColor = if (LocalIsDarkTheme.current) Color.White else MaterialTheme.colorScheme.onSurface
)

@Composable
private fun SettingItem(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit = { Icon(icon, contentDescription = null) }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailingContent()
    }
}

/**
 * 手动周数选择器对话框
 */
@Composable
fun ManualWeekPickerDialog(
    totalWeeks: Int,
    currentWeek: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int?) -> Unit
) {
    val optionOnVacationText = stringResource(R.string.title_vacation)

    // 构建选项列表
    val weekOptions = listOf(optionOnVacationText) + (1..totalWeeks).map { stringResource(R.string.status_current_week_format, it) }

    val initialSelectedValue = when (currentWeek) {
        null -> optionOnVacationText
        else -> stringResource(R.string.status_current_week_format, currentWeek)
    }

    var dialogSelectedValue by remember { mutableStateOf(initialSelectedValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_manual_set_week)) },
        text = {
            NativeNumberPicker(
                values = weekOptions,
                selectedValue = dialogSelectedValue,
                onValueChange = { newValue ->
                    dialogSelectedValue = newValue
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val weekNumber = if (dialogSelectedValue == optionOnVacationText) {
                    null
                } else {
                    dialogSelectedValue.filter { it.isDigit() }.toIntOrNull()
                }
                onConfirm(weekNumber)
            }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

/**
 * 每周起始日选择器对话框
 */
@Composable
fun DayOfWeekPickerDialog(
    initialDayOfWeekInt: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val dayOfWeekMondayText = stringResource(R.string.day_of_week_monday)
    val dayOfWeekSundayText = stringResource(R.string.day_of_week_sunday)

    // 选项列表，及其对应的 DayOfWeek Int 值 (1=周一, 7=周日)
    val dayOptionsMap = mapOf(
        dayOfWeekMondayText to DayOfWeek.MONDAY.value,
        dayOfWeekSundayText to DayOfWeek.SUNDAY.value
    )
    val dayOptions = dayOptionsMap.keys.toList()

    val initialSelectedDayText = dayOptionsMap.entries.firstOrNull { it.value == initialDayOfWeekInt }?.key
        ?: dayOfWeekMondayText // 默认显示周一

    var dialogSelectedText by remember { mutableStateOf(initialSelectedDayText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_set_first_day_of_week)) },
        text = {
            NativeNumberPicker(
                values = dayOptions,
                selectedValue = dialogSelectedText,
                onValueChange = { newValue ->
                    dialogSelectedText = newValue
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val selectedDayInt = dayOptionsMap[dialogSelectedText] ?: DayOfWeek.MONDAY.value
                onConfirm(selectedDayInt)
            }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}


/**
 * 数字选择器对话框
 */
@Composable
private fun NumberPickerDialog(
    title: String,
    range: IntRange,
    initialValue: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var dialogSelectedValue by remember { mutableStateOf(initialValue.coerceIn(range)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            NativeNumberPicker(
                values = range.toList(),
                selectedValue = initialValue.coerceIn(range),
                onValueChange = { newValue ->
                    dialogSelectedValue = newValue
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(dialogSelectedValue) }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
