package com.example.clarifica.core.ui.components

import androidx.compose.animation.core.tween

import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.SurfaceColor
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.BackgroundScreen
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary

@Composable
fun MainPageLayout(
    title: String,
    subtitle: String,
    innerPadding: PaddingValues = PaddingValues(),
    titleEmoji: String? = null,
    titleAction: (@Composable () -> Unit)? = null,
    headerIllustration: @Composable (BoxScope.() -> Unit)? = null,
    remainderBackground: Color = Color.Transparent,
    content: @Composable ColumnScope.() -> Unit
) {
    val horizontalPadding = Spacing.xl
    var isEmergencyExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val compactThreshold = with(LocalDensity.current) { 145.dp.toPx() }
    val compactHeader by remember(scrollState, compactThreshold) {
        derivedStateOf { scrollState.value > compactThreshold }
    }

    fun callNumber(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    }

    Box(
        modifier = Modifier.fillMaxSize().background(remainderBackground)
    ) {
        // Organic waves background
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )

        // Invisible backdrop overlay to dismiss dropdown when clicking anywhere outside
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

        // Compact Floating Dropdown Overlay (Anchored Top-Right right below the Emergency button)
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
                    modifier = Modifier
                        .width(250.dp)
                        .shadow(12.dp, RoundedCornerShape(CornerRadius.card), spotColor = Color(0x22000000)),
                    shape = RoundedCornerShape(CornerRadius.card),
                    color = SurfaceColor,
                    border = BorderStroke(1.dp, BorderCard)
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

                        HorizontalDivider(color = BorderCard, thickness = 1.dp)

                        // SNS 24 with official vector logo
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

                        HorizontalDivider(color = BorderCard, thickness = 1.dp)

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
                .verticalScroll(scrollState)
        ) {
            // Header Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = horizontalPadding)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Bar: SNS Logo + Emergency & Notifications Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandHeaderLogos(logoHeight = 34.dp)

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

                        HeaderActionButtons()
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Keep the action beside the title when there is room for both.
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val inlineAction = titleAction != null && maxWidth >= 300.dp && LocalDensity.current.fontScale <= 1.3f
                    Column {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                modifier = if (inlineAction) Modifier.weight(1f) else Modifier,
                                fontSize = AppTextSize.hero,
                                lineHeight = AppLineHeight.hero,
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary
                            )
                            if (titleEmoji != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = titleEmoji, fontSize = AppTextSize.display)
                            }
                            if (inlineAction) {
                                Spacer(Modifier.width(8.dp))
                                titleAction?.invoke()
                            }
                        }
                        if (titleAction != null && !inlineAction) {
                            Spacer(Modifier.height(8.dp))
                            titleAction()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Subtitle
                Text(
                    text = subtitle,
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Normal,
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth(if (headerIllustration != null) 0.68f else 1.0f)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Content Surface Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = BackgroundScreen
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
        AnimatedVisibility(
            visible = compactHeader,
            modifier = Modifier.align(Alignment.TopCenter).zIndex(5f),
            enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { -it / 3 },
            exit = fadeOut(tween(130)) + slideOutVertically(tween(130)) { -it / 3 }
        ) {
            Surface(color = SurfaceColor, shadowElevation = 2.dp) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp)
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, Modifier.weight(1f), fontSize = AppTextSize.section,
                        fontWeight = FontWeight.Bold, color = GreenPrimary)
                    HeaderActionButtons()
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
                fontSize = AppTextSize.caption,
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
                    fontSize = AppTextSize.caption,
                    fontWeight = FontWeight.Bold,
                    color = buttonColor
                )
            }
        }
    }
}
