package com.yogeshpaliyal.keypass.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.keypass.ui.style.IcostCard
import com.yogeshpaliyal.keypass.ui.style.IcostColors
import com.yogeshpaliyal.keypass.ui.style.IcostFab
import com.yogeshpaliyal.keypass.ui.style.IcostSearchField
import com.yogeshpaliyal.keypass.ui.style.IcostShapes
import com.yogeshpaliyal.keypass.ui.style.IcostTypography

@Composable
internal fun IcostMainPreviewContent() {
    var keyword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IcostColors.PageBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            IcostSearchField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                value = keyword,
                onValueChange = { keyword = it },
                placeholder = "输入关键词"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val titles = listOf("工资", "餐饮-三餐", "数码")
                val notes = listOf("孙子龙的花呗", "5827", "孙子龙的花呗")
                val amounts = listOf("+¥157.00", "-¥299.54", "-¥249.00")

                repeat(3) { index ->
                    IcostCard(shape = IcostShapes.ListItem) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = IcostColors.SearchFieldBackground,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = IcostColors.TextSecondary
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 18.dp, end = 16.dp)
                            ) {
                                Text(
                                    text = titles[index],
                                    style = IcostTypography.BillName
                                )
                                Text(
                                    text = notes[index],
                                    style = IcostTypography.SecondaryText
                                )
                            }

                            Text(
                                text = amounts[index],
                                style = IcostTypography.BillName,
                                color = if (index == 0) IcostColors.Income else IcostColors.Expense
                            )
                        }
                    }
                }
            }
        }

        IcostFab(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            onClick = {}
        )
    }
}

@Preview(
    name = "iOS/iCost 搜索账号主界面",
    widthDp = 400,
    heightDp = 780,
    backgroundColor = 0xFFF7F7F7,
    showBackground = true
)
@Composable
private fun IcostMainScreenPreview() {
    MaterialTheme {
        IcostMainPreviewContent()
    }
}
