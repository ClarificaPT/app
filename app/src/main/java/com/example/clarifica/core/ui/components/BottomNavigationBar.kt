package com.example.clarifica.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.icons.Book_5
import com.example.clarifica.core.ui.icons.Pill
import com.example.clarifica.core.ui.icons.ThreeDotsIcon
import com.example.clarifica.core.ui.theme.ClarificaTheme
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextSecondary

@Composable
fun BottomNavigationBar(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.navigationBarsPadding()
        ) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "Início",
                    iconContent = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Início",
                            tint = if (selectedTab == 0) GreenPrimary else TextSecondary,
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
                            tint = if (selectedTab == 1) GreenPrimary else TextSecondary,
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
                            tint = if (selectedTab == 2) GreenPrimary else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = "Mais",
                    iconContent = {
                        ThreeDotsIcon(
                            color = if (selectedTab == 3) GreenPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp)
    ) {
        iconContent()

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) GreenPrimary else TextSecondary
        )
    }
}

@Composable
@Preview
fun BottomNavigationBarPreview() {
    ClarificaTheme {
        BottomNavigationBar {}
    }
}
