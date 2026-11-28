package com.yogeshpaliyal.keypass.ui.style

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Soft Glassmorphism 设计令牌。
 *
 * 低饱和、无实线边框、无硬黑阴影：所有层次靠"半透明白 + 极淡软阴影 + 大留白"拉开。
 */
object GlassColors {
    val TextPrimary = Color(0xFF14161B)
    val TextSecondary = Color(0xFF6C7280)
    val TextTertiary = Color(0xFF9AA0AC)

    /** 面板底色：半透奶白 */
    val PanelTint = Color(0xB3FFFFFF)
    val PanelSheenTop = Color(0x5CFFFFFF)
    val PanelSheenBottom = Color(0x0DFFFFFF)

    val FieldFill = Color(0x59FFFFFF)

    /**
     * 胶囊底色。
     *
     * 原来是 0x66FFFFFF（纯白 40%）压在 0xB3FFFFFF 的奶白面板上，几乎看不出边界；
     * 换成中性灰的低透明度，颜色偏冷灰、不饱和，只为了把胶囊和底区分开，不抢标题层级。
     */
    val ChipFill = Color(0x4A6B7280)
    val ChipFillPressed = Color(0x5C6B7280)
    val ChipFillStrong = Color(0x556B7280)
    val ActionFill = Color(0x8AFFFFFF)

    val Cta = Color(0xFF17191F)
    val CtaText = Color(0xFFF7F7FA)

    val BackdropTop = Color(0xFFF3F4F8)
    val BackdropBottom = Color(0xFFE6E9F1)
    val GlowBlue = Color(0x4D9CB9FF)
    val GlowPeach = Color(0x40FFD7C2)
    val GlowMint = Color(0x33C3EAD6)
}

object GlassShapes {
    /**
     * 面板圆角。
     *
     * 需求里写的是 999px，但面板本身就是竖长卡片，999 会被系统按"宽/高一半"裁剪成胶囊形，
     * 顶部圆弧会吃掉标题区。这里取 44dp（约 132px @3x），保持"四角统一超大圆角"的观感又不裁内容。
     * 想更圆只改这一行。
     */
    val PanelCorner = RoundedCornerShape(44.dp)
    val Field = RoundedCornerShape(20.dp)
    val Capsule = RoundedCornerShape(999.dp)
}

object GlassType {
    val PanelTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = GlassColors.TextPrimary,
        letterSpacing = (-0.3).sp
    )

    val PanelSubtitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = GlassColors.TextSecondary
    )

    val SectionTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = GlassColors.TextPrimary
    )

    val FieldLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = GlassColors.TextSecondary,
        letterSpacing = 0.2.sp
    )

    /** 字段名内嵌进输入框后的占位样式：比正文略淡，但不至于读不出来 */
    val FieldPlaceholder = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = GlassColors.TextTertiary
    )

    val FieldValue = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = GlassColors.TextPrimary
    )

    val FieldHint = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = GlassColors.TextTertiary
    )

    val ChipText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = GlassColors.TextPrimary
    )

    val CtaText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = GlassColors.CtaText,
        letterSpacing = 0.2.sp
    )
}

/**
 * 底层柔光景深：低饱和径向光斑叠在浅色渐变上，作为磨砂面板的"背后"。
 */
@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GlassColors.BackdropTop, GlassColors.BackdropBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val blueCenter = Offset(w * 0.12f, h * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlassColors.GlowBlue, Color.Transparent),
                    center = blueCenter,
                    radius = w * 0.95f
                ),
                radius = w * 0.95f,
                center = blueCenter
            )

            val peachCenter = Offset(w * 0.92f, h * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlassColors.GlowPeach, Color.Transparent),
                    center = peachCenter,
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = peachCenter
            )

            val mintCenter = Offset(w * 0.35f, h * 0.92f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlassColors.GlowMint, Color.Transparent),
                    center = mintCenter,
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = mintCenter
            )
        }
    }
}

/**
 * 居中悬浮磨砂面板：半透奶白 + 顶部柔光渐变 + 大范围极淡软阴影，无实线边框。
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = GlassShapes.PanelCorner
    Box(
        modifier = modifier
            .shadow(
                elevation = 26.dp,
                shape = shape,
                clip = false,
                ambientColor = Color(0x10000000),
                spotColor = Color(0x1C000000)
            )
            .clip(shape)
            .background(GlassColors.PanelTint)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(GlassColors.PanelSheenTop, GlassColors.PanelSheenBottom)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            content = content
        )
    }
}

/**
 * 模块标题 + 模块内容。模块之间靠留白分隔，不使用分割线。
 */
@Composable
fun GlassSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, style = GlassType.SectionTitle)
        Spacer(modifier = Modifier.height(14.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

/**
 * 小圆胶囊按钮。
 */
@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(GlassShapes.Capsule)
            .background(GlassColors.ChipFill)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = GlassColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = GlassType.ChipText, maxLines = 1)
    }
}

/**
 * 通栏深色胶囊 CTA 按钮，曲率与面板统一。
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = GlassShapes.Capsule
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                clip = false,
                ambientColor = Color(0x1A000000),
                spotColor = Color(0x24000000)
            )
            .clip(shape)
            .background(GlassColors.Cta)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = GlassType.CtaText, maxLines = 1)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color(0x0D000000),
                spotColor = Color(0x14000000)
            )
            .clip(CircleShape)
            .background(GlassColors.ActionFill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(19.dp),
            tint = GlassColors.TextPrimary
        )
    }
}

/**
 * 玻璃质感的输入行：字段名内嵌进输入框，不再单独占一行小灰标题。
 *
 * 空值时字段名以占位形式显示；一旦输入内容就淡出，清空后淡入。
 *
 * @param testTag 打在 BasicTextField 本体上，保证 UI 测试能输入 / 断言文本。
 */
@Composable
fun GlassTextField(
    label: String,
    value: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val hasValue = !value.isNullOrEmpty()
    val placeholderAlpha by animateFloatAsState(
        targetValue = if (hasValue) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (hasValue) 180 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "fieldPlaceholderAlpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(GlassShapes.Field)
            .background(GlassColors.FieldFill)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        BasicTextField(
            value = value ?: "",
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            textStyle = GlassType.FieldValue,
            singleLine = singleLine,
            minLines = minLines,
            cursorBrush = SolidColor(GlassColors.TextPrimary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            decorationBox = { innerTextField ->
                Box {
                    if (placeholderAlpha > 0.01f) {
                        Text(
                            text = label.ifEmpty { hint ?: "" },
                            style = GlassType.FieldPlaceholder,
                            maxLines = 1,
                            modifier = Modifier.alpha(placeholderAlpha)
                        )
                    }
                    innerTextField()
                }
            }
        )
        trailing?.invoke()
    }
}

/**
 * 下拉式胶囊：胶囊本身 + 右侧箭头整体可点，展开时箭头转 180°。
 */
@Composable
fun GlassDisclosureChip(
    text: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "disclosureRotation"
    )

    Row(
        modifier = modifier
            .clip(GlassShapes.Capsule)
            .background(if (expanded) GlassColors.ChipFillStrong else GlassColors.ChipFill)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = GlassColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = GlassType.ChipText, maxLines = 1)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起" else "展开",
            modifier = Modifier
                .size(16.dp)
                .rotate(rotation),
            tint = GlassColors.TextSecondary
        )
    }
}
