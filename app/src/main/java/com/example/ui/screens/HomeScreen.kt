package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PrintCatalogRepository
import com.example.data.QuoteEngine
import com.example.model.PrintCategory
import com.example.model.PrintService
import com.example.model.ShopInfo
import com.example.ui.components.BrandGradientTitle
import com.example.ui.components.CmykAccentBar
import com.example.ui.components.OfferTickerBanner
import com.example.ui.components.QuickActionStrip
import com.example.ui.components.RespectCreditBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.ShopFooterCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.categorySoftBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElectricCyanSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SunshineYellowSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.VibrantMagenta
import com.example.ui.theme.VibrantMagentaSoft

@Composable
fun HomeScreen(
    onOpenCatalog: (PrintCategory?) -> Unit,
    onOpenOrderBuilder: () -> Unit,
    onStartOrderForService: (PrintService) -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Banner Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shadowElevation = 3.dp
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_studio_1798044324777),
                                contentDescription = "Chadda Photostate modern CMYK printing studio",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                DeepNavy.copy(alpha = 0.08f),
                                                DeepNavy.copy(alpha = 0.68f)
                                            )
                                        )
                                    )
                            )
                            Surface(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .align(Alignment.TopStart),
                                shape = RoundedCornerShape(999.dp),
                                color = SunshineYellow
                            ) {
                                Text(
                                    text = "Ghaziabad's Full-Service Print Studio",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = ShopInfo.BUSINESS_NAME,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SunshineYellow
                                )
                                Text(
                                    text = "Photostat, Document Printing, Photo Prints & Frames.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SurfaceWhite
                                )
                            }
                        }

                        CmykAccentBar(heightDp = 5)

                        Column(modifier = Modifier.padding(16.dp)) {
                            BrandGradientTitle(
                                text = ShopInfo.APP_TITLE,
                                fontSize = 36.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Fast, crisp photostat, document printing, scanning, passport & studio photo framing, lamination & binding right at Mohan Nagar, Sahibabad.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            RespectCreditBadge()
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onOpenOrderBuilder,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .heightIn(min = 50.dp)
                                        .testTag("hero_instant_quote_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DeepNavy,
                                        contentColor = SurfaceWhite
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Calculate,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Instant Quote")
                                }
                                OutlinedButton(
                                    onClick = { onOpenCatalog(null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("hero_browse_catalog_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, ElectricCyan)
                                ) {
                                    Text(
                                        text = "Catalog",
                                        color = ElectricCyanDark
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            QuickActionStrip(
                                onCallClick = onCallClick,
                                onWhatsAppClick = onWhatsAppClick,
                                onDirectionsClick = onDirectionsClick
                            )
                        }
                    }
                }
            }

            // Bulk Discount Ticker
            item {
                OfferTickerBanner(onBuildQuoteClick = onOpenOrderBuilder)
            }

            // Quick Camera Print Banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenOrderBuilder)
                        .testTag("home_camera_print_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = VibrantMagentaSoft,
                    border = BorderStroke(1.dp, VibrantMagenta.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VibrantMagenta),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = "Click photo to print",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Click Photo & Send to Print",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy
                            )
                            Text(
                                text = "Snap a document or photo with your camera & share to WhatsApp",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Open camera quote",
                            tint = VibrantMagenta,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Visual Studio Showcase Cards (Photo, Stationery, Merch)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Print Highlights",
                        subtitle = "Crafted in-house with studio color accuracy",
                        actionLabel = "See All",
                        onActionClick = { onOpenCatalog(null) }
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        item {
                            VisualShowcaseCard(
                                imageRes = R.drawable.img_cat_photo_frame_1798044324400,
                                badge = "Passport in 5 min",
                                badgeColor = VibrantMagenta,
                                title = "Photo & Framing",
                                subtitle = "4×6 to A3, Canvas & Wall Frames",
                                onClick = { onOpenCatalog(PrintCategory.PHOTO_FRAMING) }
                            )
                        }
                        item {
                            VisualShowcaseCard(
                                imageRes = R.drawable.img_hero_studio_1798044324777,
                                badge = "Instant Copies",
                                badgeColor = ElectricCyanDark,
                                title = "Photostat & Documents",
                                subtitle = "B&W/Color, Laser, Scan & PVC IDs",
                                onClick = { onOpenCatalog(PrintCategory.PHOTOSTAT_DOCS) }
                            )
                        }
                    }
                }
            }

            // Core Services Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Our Core Services",
                        subtitle = "Tap any department to explore services & rates"
                    )
                    val categories = PrintCategory.entries
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        categories.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { category ->
                                    CategoryTileCard(
                                        category = category,
                                        count = PrintCatalogRepository.getServicesForCategory(category).size,
                                        onClick = { onOpenCatalog(category) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Popular Quick-Order Picks
            item {
                SectionHeaderRow(
                    title = "Popular Quick Orders",
                    subtitle = "Jump straight into the quote calculator"
                )
            }

            items(PrintCatalogRepository.popularServices, key = { it.id }) { service ->
                PopularServiceRow(
                    service = service,
                    onClick = { onStartOrderForService(service) }
                )
            }

            // Why Choose Chadda Photostate
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Why Choose Chadda Photostate",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepNavy
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PromisePill(
                                icon = Icons.Outlined.Bolt,
                                title = "Same-Day Speed",
                                desc = "Instant copies & rush desk",
                                bg = ElectricCyanSoft,
                                tint = ElectricCyanDark,
                                modifier = Modifier.weight(1f)
                            )
                            PromisePill(
                                icon = Icons.Outlined.ColorLens,
                                title = "True CMYK",
                                desc = "Crisp color & GSM stock",
                                bg = VibrantMagentaSoft,
                                tint = VibrantMagenta,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PromisePill(
                                icon = Icons.Outlined.SupportAgent,
                                title = "Design Assist",
                                desc = "Artwork cleanup & layouts",
                                bg = SunshineYellowSoft,
                                tint = DeepNavy,
                                modifier = Modifier.weight(1f)
                            )
                            PromisePill(
                                icon = Icons.Outlined.LocalShipping,
                                title = "Easy Pickup",
                                desc = "Mohan Nagar & local drop",
                                bg = MaterialTheme.colorScheme.surfaceVariant,
                                tint = DeepNavy,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Footer Card
            item {
                ShopFooterCard(
                    onCallClick = onCallClick,
                    onWhatsAppClick = onWhatsAppClick,
                    onDirectionsClick = onDirectionsClick
                )
            }
        }
    }
}

@Composable
private fun VisualShowcaseCard(
    imageRes: Int,
    badge: String,
    badgeColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(230.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier
                        .padding(10.dp)
                        .align(Alignment.TopStart),
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CategoryTileCard(
    category: PrintCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(category)
    val softBg = categorySoftBg(category)

    Surface(
        modifier = modifier
            .heightIn(min = 126.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_category_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = category.title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$count+",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = category.shortTitle,
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PopularServiceRow(
    service: PrintService,
    onClick: () -> Unit
) {
    val accent = categoryAccentColor(service.category)
    val softBg = categorySoftBg(service.category)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("popular_service_${service.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(service.category),
                    contentDescription = service.name,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "From ${QuoteEngine.formatInr(service.baseUnitPrice)} / ${service.unitLabel} • ${service.turnaroundLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ElectricCyanSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Configure ${service.name}",
                    tint = ElectricCyanDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PromisePill(
    icon: ImageVector,
    title: String,
    desc: String,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = DeepNavy
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}
