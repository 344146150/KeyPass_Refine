package com.yogeshpaliyal.keypass.ui.style

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object IcostColors {
    val PageBackground = Color(0xFFF7F7F7)
    val CardContainer = Color(0xFFFFFFFF)
    val SearchFieldBackground = Color(0xFFF1F1F3)
    val TextPrimary = Color(0xFF111111)
    val TextSecondary = Color(0xFF777777)
    val FabIcon = Color(0xFF000000)
    val Income = Color(0xFF34C759)
    val Expense = Color(0xFFEB4D3D)
}

object IcostShapes {
    val SearchField = RoundedCornerShape(12.dp)
    val SummaryCard = RoundedCornerShape(16.dp)
    val GroupCard = RoundedCornerShape(16.dp)
    val ListItem = RoundedCornerShape(16.dp)
    val Dock = RoundedCornerShape(50)
    val Capsule = RoundedCornerShape(50)
}

object IcostTypography {
    val PageTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        color = IcostColors.TextPrimary
    )

    val LargeAmount = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        color = IcostColors.TextPrimary
    )

    val BillName = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = IcostColors.TextPrimary
    )

    val SecondaryText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = IcostColors.TextSecondary
    )

    val BottomTabText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = IcostColors.TextSecondary
    )

    val SearchInput = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = IcostColors.TextPrimary
    )

    val SearchPlaceholder = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = IcostColors.TextSecondary
    )
}

@Composable
fun IcostCard(
    modifier: Modifier = Modifier,
    shape: Shape = IcostShapes.GroupCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(
        containerColor = IcostColors.CardContainer,
        contentColor = IcostColors.TextPrimary
    )
    val elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)

    if (onClick != null) {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            onClick = onClick,
            content = content
        )
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            content = content
        )
    }
}

@Composable
fun IcostFab(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: ImageVector = Icons.Rounded.Add,
    contentDescription: String? = "添加"
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(elevation = 1.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(IcostColors.CardContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
            tint = IcostColors.FabIcon
        )
    }
}

@Composable
fun IcostSearchField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    trailingContent: (@Composable () -> Unit)? = null
) {
    BasicTextField(
        modifier = modifier.height(44.dp),
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = IcostTypography.SearchInput,
        cursorBrush = SolidColor(IcostColors.TextPrimary),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(IcostShapes.SearchField)
                    .background(IcostColors.SearchFieldBackground)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = IcostColors.TextSecondary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = IcostTypography.SearchPlaceholder
                        )
                    }
                    innerTextField()
                }

                trailingContent?.invoke()
            }
        }
    )
}
