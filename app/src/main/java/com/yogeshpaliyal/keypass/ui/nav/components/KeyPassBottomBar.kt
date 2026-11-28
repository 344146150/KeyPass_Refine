package com.yogeshpaliyal.keypass.ui.nav.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.keypass.ui.nav.BottomNavViewModel
import com.yogeshpaliyal.keypass.ui.redux.actions.NavigationAction
import com.yogeshpaliyal.keypass.ui.redux.selectState
import com.yogeshpaliyal.keypass.ui.redux.states.AccountDetailState
import com.yogeshpaliyal.keypass.ui.redux.states.HomeState
import com.yogeshpaliyal.keypass.ui.redux.states.InterconnectState
import com.yogeshpaliyal.keypass.ui.redux.states.KeyPassState
import com.yogeshpaliyal.keypass.ui.redux.states.ScreenState
import com.yogeshpaliyal.keypass.ui.redux.states.SettingsState
import com.yogeshpaliyal.keypass.ui.style.IcostColors
import com.yogeshpaliyal.keypass.ui.style.IcostTypography
import org.reduxkotlin.compose.rememberDispatcher

private val DockShape = RoundedCornerShape(50)
private val DockItemWidth = 84.dp
private val DockHeight = 60.dp
private val SelectedIndicatorSize = 48.dp

/**
 * 底部 Dock。
 *
 * 三个 Tab（主页 / 生成密码 / 设置）都通过独立的页面路由跳转，
 * 每次切换都会清空页面栈，保证 Tab 之间是平级关系、不会相互叠加。
 */
@Composable
fun KeyPassBottomBar(
    viewModel: BottomNavViewModel
) {
    val currentScreen: ScreenState by selectState<KeyPassState, ScreenState> { this.currentScreen }
    val dispatchAction = rememberDispatcher()

    var lastDockIndex by remember { mutableIntStateOf(0) }
    val selectedIndex = when (currentScreen) {
        is HomeState -> 0
        is InterconnectState -> 1
        is SettingsState -> 2
        // 详情等二级页面沿用进入前的 Tab 高亮
        else -> lastDockIndex
    }
    LaunchedEffect(currentScreen) {
        if (currentScreen is HomeState ||
            currentScreen is InterconnectState ||
            currentScreen is SettingsState
        ) {
            lastDockIndex = selectedIndex
        }
    }
    val selectedOffset by animateDpAsState(
        targetValue = DockItemWidth * selectedIndex + (DockItemWidth - SelectedIndicatorSize) / 2,
        animationSpec = spring(),
        label = "dockSelectionOffset"
    )
    AnimatedVisibility(visible = currentScreen.showMainBottomAppBar) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .width(DockItemWidth * 3)
                    .height(DockHeight)
                    .shadow(elevation = 3.dp, shape = DockShape)
                    .clip(DockShape)
            ) {
                Row(modifier = Modifier.fillMaxHeight()) {
                    DockSegment(
                        modifier = Modifier.width(DockItemWidth)
                    )
                    DockSegment(
                        modifier = Modifier.width(DockItemWidth)
                    )
                    DockSegment(
                        modifier = Modifier.width(DockItemWidth)
                    )
                }

                Box(
                    modifier = Modifier
                        .offset(x = selectedOffset)
                        .align(Alignment.CenterStart)
                        .size(SelectedIndicatorSize)
                        .background(Color.White.copy(alpha = 0.72f), DockShape)
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    DockAction(
                        modifier = Modifier.width(DockItemWidth),
                        selected = selectedIndex == 0,
                        icon = Icons.Outlined.Home,
                        label = "主页",
                        onClick = {
                            dispatchAction(
                                NavigationAction(HomeState(), clearBackStack = true)
                            )
                        }
                    )
                    DockAction(
                        modifier = Modifier.width(DockItemWidth),
                        selected = selectedIndex == 1,
                        icon = Icons.Outlined.Link,
                        label = "互联",
                        onClick = {
                            // 「生成密码」Tab 已下线（代码保留），第二项改为互联
                            dispatchAction(
                                NavigationAction(InterconnectState(), clearBackStack = true)
                            )
                        }
                    )
                    DockAction(
                        modifier = Modifier.width(DockItemWidth),
                        selected = selectedIndex == 2,
                        icon = Icons.Outlined.Settings,
                        label = "设置",
                        onClick = {
                            dispatchAction(
                                NavigationAction(SettingsState, clearBackStack = true)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(elevation = 3.dp, shape = DockShape)
                    .clip(DockShape)
                    .testTag("btnAdd")
                    .background(Color.White.copy(alpha = 0.92f))
                    .clickable { dispatchAction(NavigationAction(AccountDetailState())) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "添加",
                    modifier = Modifier.size(24.dp),
                    tint = IcostColors.FabIcon
                )
            }
        }
    }
}

@Composable
private fun DockSegment(
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(Color.White.copy(alpha = 0.82f))
    )
}

@Composable
private fun DockAction(
    modifier: Modifier = Modifier,
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val tint = if (selected) IcostColors.TextPrimary else IcostColors.TextSecondary

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(top = 8.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(22.dp),
            tint = tint
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            style = IcostTypography.BottomTabText,
            color = tint,
            maxLines = 1
        )
    }
}
