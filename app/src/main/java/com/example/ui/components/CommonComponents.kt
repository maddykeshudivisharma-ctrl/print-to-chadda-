package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Whatsapp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PrintCategory
import com.example.model.ShopInfo
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElectricCyanSoft
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SunshineYellowDark
import com.example.ui.theme.SunshineYellowSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.VibrantMagenta
import com.example.ui.theme.VibrantMagentaDark
import com.example.ui.theme.VibrantMagentaSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.cmykGradientBrush

@Composable
fun BrandGradientTitle(
    text: String = ShopInfo.APP_TITLE,
    fontSize: TextUnit = 32.sp,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            lineHeight = fontSize * 1.12f,
            letterSpacing = (-0.4).sp,
            brush = cmykGradientBrush()
        ),
        maxLines = 2
    )
}

@Composable
fun CmykAccentBar(
    modifier: Modifier = Modifier,
    heightDp: Int = 4
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(999.dp))
    ) {
        Box(modifier = Modifier.weight(1f).height(heightDp.dp).background(ElectricCyan))
        Box(modifier = Modifier.weight(1f).height(heightDp.dp).background(VibrantMagenta))
        Box(modifier = Modifier.weight(1f).height(heightDp.dp).background(SunshineYellow))
        Box(modifier = Modifier.weight(1f).height(heightDp.dp).background(DeepNavy))
    }
}

@Composable
fun RespectCreditBadge(
    darkStyle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = if (darkStyle) NavySurface else SunshineYellowSoft
    val borderColor = if (darkStyle) SunshineYellow.copy(alpha = 0.55f) else SunshineYellow
    val iconTint = if (darkStyle) SunshineYellow else SunshineYellowDark
    val titleColor = if (darkStyle) SurfaceWhite else DeepNavy
    val subColor = if (darkStyle) Color(0xFFCBD5E1) else SunshineYellowDark

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (darkStyle) SunshineYellow.copy(alpha = 0.16f) else SunshineYellow.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = "Proprietor honor badge",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "With Warm Regards & Respect",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = subColor
                )
                Text(
                    text = "${ShopInfo.RESPECT_NAME} (${ShopInfo.RESPECT_ROLE})",
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun QuickActionStrip(
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionButton(
            label = "Call",
            icon = Icons.Outlined.Call,
            containerColor = ElectricCyanSoft,
            contentColor = ElectricCyanDark,
            borderColor = ElectricCyan.copy(alpha = 0.4f),
            testTag = "quick_call_button",
            onClick = onCallClick,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "WhatsApp",
            icon = Icons.Outlined.Whatsapp,
            containerColor = Color(0xFFDCFCE7),
            contentColor = Color(0xFF15803D),
            borderColor = WhatsAppGreen.copy(alpha = 0.45f),
            testTag = "quick_whatsapp_button",
            onClick = onWhatsAppClick,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Directions",
            icon = Icons.Outlined.Directions,
            containerColor = VibrantMagentaSoft,
            contentColor = VibrantMagentaDark,
            borderColor = VibrantMagenta.copy(alpha = 0.35f),
            testTag = "quick_directions_button",
            onClick = onDirectionsClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShopFooterCard(
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = DeepNavy,
        border = BorderStroke(1.dp, NavyCardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            CmykAccentBar(heightDp = 4)
            Spacer(modifier = Modifier.height(14.dp))
            BrandGradientTitle(
                text = ShopInfo.APP_TITLE,
                fontSize = 26.sp
            )
            Text(
                text = ShopInfo.BUSINESS_NAME,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(12.dp))
            RespectCreditBadge(darkStyle = true)
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = "Address",
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ShopInfo.ADDRESS_FULL,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = "Phone",
                    tint = SunshineYellow,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${ShopInfo.PHONE_DISPLAY} (Call & WhatsApp)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = "Opening hours",
                    tint = VibrantMagenta,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ShopInfo.HOURS,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FooterActionPill(
                    label = "Call Now",
                    icon = Icons.Outlined.Call,
                    tint = ElectricCyan,
                    onClick = onCallClick,
                    modifier = Modifier.weight(1f)
                )
                FooterActionPill(
                    label = "WhatsApp",
                    icon = Icons.Outlined.Whatsapp,
                    tint = Color(0xFF4ADE80),
                    onClick = onWhatsAppClick,
                    modifier = Modifier.weight(1f)
                )
                FooterActionPill(
                    label = "Map",
                    icon = Icons.Outlined.Directions,
                    tint = SunshineYellow,
                    onClick = onDirectionsClick,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "© ${ShopInfo.BUSINESS_NAME} • Mohan Nagar, Ghaziabad",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun FooterActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, NavyCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = SurfaceWhite,
                maxLines = 1
            )
        }
    }
}

fun categoryIcon(category: PrintCategory): ImageVector = when (category) {
    PrintCategory.PHOTOSTAT_DOCS -> Icons.Outlined.Description
    PrintCategory.PHOTO_FRAMING -> Icons.Outlined.PhotoCamera
    PrintCategory.LAMINATION_BINDING -> Icons.Outlined.Book
}

fun categoryAccentColor(category: PrintCategory): Color = when (category) {
    PrintCategory.PHOTOSTAT_DOCS -> ElectricCyan
    PrintCategory.PHOTO_FRAMING -> VibrantMagenta
    PrintCategory.LAMINATION_BINDING -> SunshineYellowDark
}

fun categorySoftBg(category: PrintCategory): Color = when (category) {
    PrintCategory.PHOTOSTAT_DOCS -> ElectricCyanSoft
    PrintCategory.PHOTO_FRAMING -> VibrantMagentaSoft
    PrintCategory.LAMINATION_BINDING -> SunshineYellowSoft
}

@Composable
fun BrandDotMark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(ElectricCyan))
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(VibrantMagenta))
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SunshineYellow))
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DeepNavy
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick),
                color = Color.Transparent
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyanDark
                    )
                }
            }
        }
    }
}

@Composable
fun CmykBorderCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    ElectricCyan.copy(alpha = 0.55f),
                    VibrantMagenta.copy(alpha = 0.45f),
                    SunshineYellow.copy(alpha = 0.55f)
                )
            )
        ),
        shadowElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun OfferTickerBanner(
    onBuildQuoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onBuildQuoteClick),
        shape = RoundedCornerShape(16.dp),
        color = SunshineYellowSoft,
        border = BorderStroke(1.dp, SunshineYellow.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SunshineYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "Bulk savings offer",
                    tint = DeepNavy,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bulk Print Savings up to 18% OFF",
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy
                )
                Text(
                    text = "Auto-applied on 50+ photocopies, prints & bound sets",
                    style = MaterialTheme.typography.bodySmall,
                    color = SunshineYellowDark
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DeepNavy
            ) {
                Text(
                    text = "Quote",
                    style = MaterialTheme.typography.labelSmall,
                    color = SurfaceWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
