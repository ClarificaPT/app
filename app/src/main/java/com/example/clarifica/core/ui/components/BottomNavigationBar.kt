package com.example.clarifica.core.ui.components

import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.icons.BookOutlineIcon
import com.example.clarifica.core.ui.icons.Book_5
import com.example.clarifica.core.ui.icons.Pill
import com.example.clarifica.core.ui.icons.PillOutlineIcon
import com.example.clarifica.core.ui.icons.ThreeDotsIcon
import com.example.clarifica.core.ui.theme.ClarificaTheme
import com.example.clarifica.core.ui.theme.GreenAccent
import com.example.clarifica.core.ui.theme.TextSecondary

@Composable
fun BottomNavigationBar(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceColor
    ) {
        Column(
            modifier = Modifier.navigationBarsPadding()
        ) {
            HorizontalDivider(color = BorderCard, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    label = "Início",
                    iconContent = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "Início",
                            tint = if (selectedTab == 0) GreenAccent else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    isSelected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = "Aprender",
                    iconContent = {
                        Icon(
                            imageVector = Book_5,
                            contentDescription = "Aprender",
                            tint = if (selectedTab == 1) GreenAccent else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )

                    },
                    isSelected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = "Medicação",
                    iconContent = {
                        Icon(
                            imageVector = Pill,
                            contentDescription = "Medicação",
                            tint = if (selectedTab == 2) GreenAccent else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = "Exames",
                    iconContent = {
                        Icon(
                            imageVector = Icons.Filled.Assignment,
                            contentDescription = "Procedimentos e exames",
                            tint = if (selectedTab == 3) GreenAccent else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    isSelected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                    modifier = Modifier.weight(1f)
                )


            }
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    iconContent: @Composable () -> Unit,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorWidth by animateDpAsState(if (isSelected) 32.dp else 0.dp, tween(180), label = "tab-indicator")
    val labelColor by animateColorAsState(if (isSelected) GreenAccent else TextSecondary, tween(180), label = "tab-label")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .heightIn(min = 72.dp)
            .semantics { selected = isSelected }
            .clickable(role = Role.Tab, onClick = onClick)
    ) {
        // Active indicator line at top of selected tab
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .background(
                    GreenAccent,
                    RoundedCornerShape(bottomStart = 1.dp, bottomEnd = 1.dp)
                )
        )

        Spacer(modifier = Modifier.height(10.dp))

        iconContent()

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = AppTextSize.caption,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = labelColor
        )
    }
}

@Composable
@Preview
fun BottomNavigationBarPreview() {
    ClarificaTheme() {
        BottomNavigationBar {  }
    }
}
