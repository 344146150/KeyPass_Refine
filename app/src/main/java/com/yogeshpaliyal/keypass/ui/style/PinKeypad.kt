package com.yogeshpaliyal.keypass.ui.style

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 锁密码位数，全项目唯一来源 */
const val PIN_LENGTH = 6

/**
 * 液体玻璃圆点条。
 *
 * - 已输入的位填充为深色实心，未输入是极淡的灰色空心圈
 * - [shakeTrigger] 每次自增会触发一次整排左右抖动，用于错误反馈
 */
@Composable
fun PinDots(
    filled: Int,
    modifier: Modifier = Modifier,
    length: Int = PIN_LENGTH,
    shakeTrigger: Int = 0
) {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger == 0) return@LaunchedEffect
        val step = 12f
        listOf(step, -step, step * 0.7f, -step * 0.7f, step * 0.35f, 0f).forEach { target ->
            offsetX.animateTo(target, tween(durationMillis = 55))
        }
    }

    Row(
        modifier = modifier.graphicsLayer { translationX = offsetX.value },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { index ->
            val isFilled = index < filled
            Box(
                modifier = Modifier
                    .size(if (isFilled) 14.dp else 13.dp)
                    .clip(CircleShape)
                    .background(
                        if (isFilled) GlassColors.TextPrimary
                        else Color(0x336B7280)
                    )
            )
        }
    }
}

/**
 * PIN 数字键盘。
 *
 * 视觉是圆形液体玻璃：半透灰白底 + 顶部受光渐变 + 左上柔光点，无边框，按下缩到 0.94。
 * 键盘本身不持有状态，只把按键事件抛出去，创建 / 确认 / 登录三个场景共用。
 */
@Composable
fun PinKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 280.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        listOf("123", "456", "789").forEach { row ->
            PinKeyRow(
                keys = row.toList(),
                onDigit = onDigit,
                enabled = enabled
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            // 左下留空，保持 3 列节奏
            Spacer(modifier = Modifier.weight(1f))
            PinKey(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 7.dp),
                enabled = enabled,
                onClick = { onDigit('0') }
            ) {
                PinKeyLabel("0")
            }
            PinKey(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 7.dp),
                enabled = enabled,
                onClick = onBackspace
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backspace,
                    contentDescription = "删除",
                    tint = GlassColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun PinKeyRow(
    keys: List<Char>,
    onDigit: (Char) -> Unit,
    enabled: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        keys.forEach { key ->
            PinKey(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 7.dp),
                enabled = enabled,
                onClick = { onDigit(key) }
            ) {
                PinKeyLabel(key.toString())
            }
        }
    }
}

@Composable
private fun PinKeyLabel(text: String) {
    Text(
        text = text,
        fontFamily = FontFamily.SansSerif,
        fontSize = 26.sp,
        fontWeight = FontWeight.Medium,
        color = GlassColors.TextPrimary
    )
}

@Composable
private fun PinKey(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pinKeyScale"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(CircleShape)
            // 底层半透灰白，和胶囊同一套 token
            .background(GlassColors.ChipFillStrong)
            // 顶部受光的竖向渐变，模拟玻璃厚度
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x59FFFFFF),
                        Color(0x1AFFFFFF),
                        Color(0x00FFFFFF)
                    )
                )
            )
            // 左上角柔光点，液体玻璃的高光来源
            .drawBehind {
                val center = Offset(size.width * 0.32f, size.height * 0.24f)
                val radius = size.width * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3DFFFFFF), Color(0x00FFFFFF)),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
