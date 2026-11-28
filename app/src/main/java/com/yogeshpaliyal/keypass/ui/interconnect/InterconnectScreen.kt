package com.yogeshpaliyal.keypass.ui.interconnect

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yogeshpaliyal.common.data.AccountModel
import com.yogeshpaliyal.keypass.R
import com.yogeshpaliyal.keypass.ui.redux.actions.NavigationAction
import com.yogeshpaliyal.keypass.ui.redux.states.AccountDetailState
import com.yogeshpaliyal.keypass.ui.redux.states.InterconnectState
import com.yogeshpaliyal.keypass.ui.style.GlassShapes
import com.yogeshpaliyal.keypass.ui.style.IcostColors
import com.yogeshpaliyal.keypass.ui.style.IcostTypography
import com.yogeshpaliyal.keypass.ui.style.Provider
import com.yogeshpaliyal.keypass.ui.style.Providers
import org.reduxkotlin.compose.rememberDispatcher

private val CardShape = RoundedCornerShape(28.dp)
private val SheetShape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp)

/**
 * 「互联」页：把同一个第三方平台下的多个账户收在一起。
 *
 * 空态时屏幕正中是比 Dock 更大的加号；有数据后加号收到右上角，避免遮挡列表。
 */
@Composable
fun InterconnectScreen(
    state: InterconnectState,
    viewModel: InterconnectViewModel = hiltViewModel()
) {
    val accounts by viewModel.linkedAccounts.observeAsState()
    val dispatch = rememberDispatcher()

    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    var expandedProvider by rememberSaveable { mutableStateOf(state.expandedProvider) }

    val grouped = remember(accounts) {
        accounts.orEmpty()
            .filter { !it.provider.isNullOrBlank() }
            .groupBy { it.provider!! }
    }
    // 按 Providers 里的固定顺序展示，避免每次进入顺序抖动
    val orderedProviders = Providers.all.filter { grouped.containsKey(it.key) }

    Box(modifier = Modifier.fillMaxSize()) {
        InterconnectBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                // 给底部 Dock 留位置
                .padding(bottom = 96.dp)
        ) {
            InterconnectHeader(
                hasData = orderedProviders.isNotEmpty(),
                onAdd = { pickerOpen = true }
            )

            if (orderedProviders.isEmpty()) {
                InterconnectEmptyState(onAdd = { pickerOpen = true })
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orderedProviders, key = { it.key }) { provider ->
                        ProviderCard(
                            provider = provider,
                            accounts = grouped[provider.key].orEmpty(),
                            expanded = expandedProvider == provider.key,
                            onToggle = {
                                expandedProvider =
                                    if (expandedProvider == provider.key) null else provider.key
                            },
                            onAccountClick = { account ->
                                dispatch(
                                    NavigationAction(
                                        AccountDetailState(
                                            accountId = account.id,
                                            provider = account.provider
                                        )
                                    )
                                )
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }

        ProviderPicker(
            visible = pickerOpen,
            onDismiss = { pickerOpen = false },
            onPick = { provider ->
                pickerOpen = false
                dispatch(NavigationAction(AccountDetailState(provider = provider.key)))
            }
        )
    }

    BackHandler(enabled = pickerOpen) { pickerOpen = false }
}

/** 与主页同一张浅灰底，避免互联页看起来像另一个 App */
@Composable
private fun InterconnectBackdrop() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IcostColors.PageBackground)
    )
}

@Composable
private fun InterconnectHeader(hasData: Boolean, onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.interconnect_title),
                style = IcostTypography.PageTitle
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.interconnect_subtitle),
                fontSize = 13.sp,
                color = IcostColors.TextSecondary
            )
        }

        if (hasData) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(elevation = 3.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("interconnectAdd")
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(id = R.string.interconnect_picker_title),
                    modifier = Modifier.size(24.dp),
                    tint = IcostColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun InterconnectEmptyState(onAdd: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = Color(0x0F000000),
                        spotColor = Color(0x1A000000)
                    )
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("interconnectAddEmpty")
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(id = R.string.interconnect_picker_title),
                    modifier = Modifier.size(34.dp),
                    tint = IcostColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.interconnect_add_first),
                fontSize = 14.sp,
                color = IcostColors.TextSecondary
            )
        }
    }
}

@Composable
private fun ProviderCard(
    provider: Provider,
    accounts: List<AccountModel>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAccountClick: (AccountModel) -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "providerChevron"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Color.White)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderAvatar(provider = provider, size = 36.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(id = provider.labelRes),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = IcostColors.TextPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(id = R.string.interconnect_account_count, accounts.size),
                fontSize = 12.sp,
                color = IcostColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "收起" else "展开",
                modifier = Modifier
                    .size(18.dp)
                    .rotate(rotation),
                tint = IcostColors.TextSecondary
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { account ->
                    AccountCapsule(account = account, onClick = { onAccountClick(account) })
                }
            }
        }
    }
}

@Composable
private fun AccountCapsule(account: AccountModel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GlassShapes.Capsule)
            .background(Color(0x0D14161B))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = account.title ?: account.username.orEmpty(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = IcostColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (!account.username.isNullOrBlank()) {
            Text(
                text = " · ${account.username}",
                fontSize = 12.sp,
                color = IcostColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProviderAvatar(provider: Provider, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0x1414161B)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = provider.initial,
            fontSize = (size.value * 0.4f).sp,
            fontWeight = FontWeight.Medium,
            color = IcostColors.TextSecondary
        )
    }
}

/**
 * 平台选择浮层：底部对齐、占屏 88%、顶部 44dp 圆角、底部方角。
 */
@Composable
private fun ProviderPicker(
    visible: Boolean,
    onDismiss: () -> Unit,
    onPick: (Provider) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x33000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        ) { fullHeight -> fullHeight } + fadeIn(animationSpec = tween(200)),
        exit = slideOutVertically(
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        ) { fullHeight -> fullHeight } + fadeOut(animationSpec = tween(160))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .clip(SheetShape)
                    .background(Color(0xFFF7F7F9))
                    // 吃掉自身区域的点击，避免点到卡片空白处时穿透到遮罩把浮层关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(GlassShapes.Capsule)
                        .background(Color(0x1F6B7280))
                )

                Text(
                    text = stringResource(id = R.string.interconnect_picker_title),
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 18.dp),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = IcostColors.TextPrimary
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 18.dp)
                ) {
                    ProviderGroupBox(
                        title = stringResource(id = R.string.interconnect_group_domestic),
                        providers = Providers.domestic,
                        onPick = onPick
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ProviderGroupBox(
                        title = stringResource(id = R.string.interconnect_group_overseas),
                        providers = Providers.overseas,
                        onPick = onPick
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProviderGroupBox(
    title: String,
    providers: List<Provider>,
    onPick: (Provider) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = IcostColors.TextPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            providers.forEachIndexed { index, provider ->
                ProviderRow(
                    provider = provider,
                    showDivider = index != providers.lastIndex,
                    onClick = { onPick(provider) }
                )
            }
        }
    }
}

@Composable
private fun ProviderRow(provider: Provider, showDivider: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("provider_${provider.key}")
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderAvatar(provider = provider, size = 32.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(id = provider.labelRes),
                fontSize = 15.sp,
                color = IcostColors.TextPrimary
            )
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .padding(start = 60.dp)
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(Color(0x14000000))
            )
        }
    }
}
