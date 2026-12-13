package com.example.clarifica.core.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary

@Composable
fun MainPageLayout(
    title: String,
    subtitle: String,
    innerPadding: PaddingValues = PaddingValues(),
    titleEmoji: String? = null,
    headerIllustration: @Composable (BoxScope.() -> Unit)? = null,
    onNotificationClick: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val horizontalPadding = 16.dp
    var isEmergencyExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun callNumber(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Organic waves background header
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )

        // Invisible backdrop overlay
        if (isEmergencyExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(99f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isEmergencyExpanded = false
                    }
            )
        }

        // Top Right Illustration if provided
        if (headerIllustration != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = horizontalPadding)
            ) {
                headerIllustration()
            }
        }

        // Compact Floating Dropdown Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = horizontalPadding)
                .padding(top = 64.dp)
                .zIndex(100f),
            contentAlignment = Alignment.TopEnd
        ) {
            AnimatedVisibility(
                visible = isEmergencyExpanded,
                enter = fadeIn() + scaleIn(transformOrigin = TransformOrigin(0.85f, 0f)),
                exit = fadeOut() + scaleOut(transformOrigin = TransformOrigin(0.85f, 0f))
            ) {
                Surface(
                    modifier = Modifier.width(250.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // 112 National Emergency
                        CompactDropdownCallRow(
                            title = "112 Emergência",
                            iconContent = {
                                Icon(
                                    imageVector = Icons.Outlined.Emergency,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            buttonColor = Color(0xFFDC2626),
                            onClick = {
                                callNumber("112")
                                isEmergencyExpanded = false
                            }
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            thickness = 0.5.dp
                        )

                        // SNS 24
                        CompactDropdownCallRow(
                            title = "Linha SNS 24",
                            iconContent = {
                                Image(
                                    painter = painterResource(id = R.drawable.sns24),
                                    contentDescription = "SNS 24 Logo",
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            buttonColor = GreenPrimary,
                            onClick = {
                                callNumber("808 24 24 24")
                                isEmergencyExpanded = false
                            }
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            thickness = 0.5.dp
                        )

                        // ULS Barcelos
                        CompactDropdownCallRow(
                            title = "ULS Barcelos",
                            iconContent = {
                                Icon(
                                    imageVector = Icons.Outlined.LocalHospital,
                                    contentDescription = null,
                                    tint = Color(0xFF0288D1),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            buttonColor = Color(0xFF0288D1),
                            onClick = {
                                callNumber("253 808 800")
                                isEmergencyExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Header Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = horizontalPadding)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Bar: ULS Logo + Text + Emergency & Notifications Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UlsLogoBadge(modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ULS",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Barcelos/Esposende",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextPrimary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Emergency SOS Button
                        IconButton(
                            onClick = { isEmergencyExpanded = !isEmergencyExpanded }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isEmergencyExpanded) Color(0xFFDC2626) else Color(0xFFFDE8E8),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Emergency,
                                        contentDescription = "Contactos de Emergência",
                                        tint = if (isEmergencyExpanded) Color.White else Color(0xFFDC2626),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Notifications Button
                        IconButton(onClick = onNotificationClick) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notificações",
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    if (titleEmoji != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = titleEmoji,
                            fontSize = 28.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Subtitle
                Text(
                    text = subtitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth(if (headerIllustration != null) 0.68f else 1.0f)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Content Surface Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding, vertical = 20.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun CompactDropdownCallRow(
    title: String,
    iconContent: @Composable () -> Unit,
    buttonColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(18.dp),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = buttonColor.copy(alpha = 0.12f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Ligar",
                    tint = buttonColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Ligar",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonColor
                )
            }
        }
    }
}
