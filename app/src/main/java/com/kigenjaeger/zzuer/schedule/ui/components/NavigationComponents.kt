package com.kigenjaeger.zzuer.schedule.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewWeek
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kigenjaeger.zzuer.schedule.Destination
import com.kigenjaeger.zzuer.schedule.R

object FloatingNavigationDefaults {
    /** 胶囊本体高度。 */
    val CapsuleHeight = 60.dp
    /** 胶囊与系统手势区之间的下边距。 */
    val CapsuleBottomMargin = 12.dp
    /** 胶囊与其上方内容之间的呼吸间隙。 */
    val CapsuleTopGap = 12.dp

    /**
     * 仅用于「可滚动列表」的 contentPadding。
     *
     * 注意：这里必须用 contentPadding，不能用 Modifier.padding。
     * contentPadding 只延长滚动内容的终点（让最后一项能滑到胶囊上方看清），
     * 而不会压缩视口 —— 内容依旧铺满到屏幕最底部，可以从半透明胶囊下方透出来。
     */
    val ScrollContentClearance = CapsuleHeight + CapsuleBottomMargin + CapsuleTopGap
}

/**
 * 三个主页面共用的悬浮胶囊导航。
 * 只承载三个图标，不再铺满窗口，底部避开系统手势区。
 */
@Composable
fun BottomNavigationBar(
    currentDestination: Destination,
    onTabSelected: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    isTransparent: Boolean = false,
    contentColor: Color? = null
) {
    val navItems = listOf(
        Triple(stringResource(R.string.nav_today_schedule), Destination.TodaySchedule, Icons.Filled.ViewAgenda to Icons.Outlined.ViewAgenda),
        Triple(stringResource(R.string.nav_course_schedule), Destination.CourseSchedule, Icons.Filled.ViewWeek to Icons.Outlined.ViewWeek),
        Triple(stringResource(R.string.nav_settings), Destination.Settings, Icons.Filled.AccountCircle to Icons.Outlined.AccountCircle)
    )
    val foreground = contentColor ?: MaterialTheme.colorScheme.onSurface
    val subdued = foreground.copy(alpha = 0.62f)
    val capsuleShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .wrapContentSize()
            .navigationBarsPadding()
            .padding(bottom = FloatingNavigationDefaults.CapsuleBottomMargin),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .width(224.dp)
                .height(FloatingNavigationDefaults.CapsuleHeight)
                .clip(capsuleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isTransparent) 0.26f else 0.34f))
                .border(
                    width = 1.dp,
                    color = foreground.copy(alpha = if (isTransparent) 0.14f else 0.10f),
                    shape = capsuleShape
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (label, destination, icons) ->
                val isSelected = currentDestination::class == destination::class
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 340f
                    ),
                    label = "navigationIconScale"
                )
                val interactionSource = remember { MutableInteractionSource() }
                val itemShape = RoundedCornerShape(percent = 50)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(56.dp)
                        .clip(itemShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { if (!isSelected) onTabSelected(destination) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 34.dp)
                                .clip(itemShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isTransparent) 0.42f else 0.55f))
                        )
                    }
                    val icon = if (isSelected) icons.first else icons.second
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else subdued,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavigationBarPreview() {
    MaterialTheme {
        BottomNavigationBar(
            currentDestination = Destination.Settings,
            onTabSelected = {}
        )
    }
}
