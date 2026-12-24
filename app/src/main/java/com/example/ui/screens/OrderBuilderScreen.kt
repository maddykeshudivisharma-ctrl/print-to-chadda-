package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.PrintCatalogRepository
import com.example.data.QuoteEngine
import com.example.model.CustomSizeUnit
import com.example.model.FulfillmentMode
import com.example.model.OrderConfigState
import com.example.model.PrintCategory
import com.example.model.PrintService
import com.example.model.QuoteBreakdown
import com.example.model.UploadedFileInfo
import com.example.ui.components.CmykAccentBar
import com.example.ui.components.CmykBorderCard
import com.example.ui.components.PhotoEditorDialog
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElectricCyanSoft
import com.example.ui.theme.MutedText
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
import com.example.util.IntentHelper
import com.example.util.PrintSizePreset
import android.net.Uri
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderBuilderScreen(
    orderConfig: OrderConfigState,
    activeService: PrintService,
    breakdown: QuoteBreakdown,
    onSelectCategoryFilter: (PrintCategory?) -> Unit,
    onSelectService: (PrintService) -> Unit,
    onSelectSize: (String) -> Unit,
    onSetUseCustomSize: (Boolean) -> Unit,
    onUpdateCustomWidth: (String) -> Unit,
    onUpdateCustomHeight: (String) -> Unit,
    onSetCustomSizeUnit: (CustomSizeUnit) -> Unit,
    onApplyCustomSizeFromEditor: (String, String, CustomSizeUnit) -> Unit,
    onSelectMaterial: (String) -> Unit,
    onSelectColorMode: (String) -> Unit,
    onSetDoubleSided: (Boolean) -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    onIncrementQuantity: (Int) -> Unit,
    onToggleFinishing: (String) -> Unit,
    onSetArtworkDesignNeeded: (Boolean) -> Unit,
    onUpdateDesignNotes: (String) -> Unit,
    onSetExpressRush: (Boolean) -> Unit,
    onUpdateCustomerName: (String) -> Unit,
    onSetFulfillmentMode: (FulfillmentMode) -> Unit,
    onSetUploadedFile: (UploadedFileInfo?) -> Unit,
    onAddToCart: () -> Unit,
    onCopyQuote: () -> Unit,
    onOrderWhatsApp: () -> Unit,
    onSendFileWhatsApp: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var showPhotoEditor by remember { mutableStateOf(false) }

    // Zero-permission Camera capture using system Camera app + FileProvider
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        val file = pendingCameraFile
        if (success && uri != null && file != null) {
            cameraError = null
            onSetUploadedFile(
                UploadedFileInfo(
                    uri = uri,
                    displayName = file.name,
                    mimeType = "image/jpeg",
                    sizeBytes = file.length(),
                    isImage = true
                )
            )
        }
    }

    val launchCamera: () -> Unit = {
        val created = IntentHelper.createCameraImageUri(context)
        if (created == null) {
            cameraError = "Unable to prepare camera storage."
        } else {
            pendingCameraUri = created.first
            pendingCameraFile = created.second
            cameraError = null
            runCatching {
                cameraLauncher.launch(created.first)
            }.onFailure {
                cameraError = "No camera app available on this device."
            }
        }
    }

    // Zero-permission Photo Picker for images (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSetUploadedFile(IntentHelper.readFileMetadata(context, uri, forceImage = true))
        }
    }

    // Zero-permission Storage Access Framework picker for PDFs, Docs, Artwork files
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onSetUploadedFile(IntentHelper.readFileMetadata(context, uri))
        }
    }

    val servicesInFilter = PrintCatalogRepository.getServicesForCategory(orderConfig.selectedCategoryFilter)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Order Builder & Quote Engine",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepNavy
                    )
                    Text(
                        text = "Attach artwork, customize specs, and get an instant ₹ estimate.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            // 1. File Upload & Preview + Design Needed Toggle
            item {
                SectionCard(title = "1. File / Artwork Upload", accent = ElectricCyan) {
                    val file = orderConfig.uploadedFile
                    if (file == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ElectricCyanSoft.copy(alpha = 0.55f))
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudUpload,
                                    contentDescription = "Upload artwork",
                                    tint = ElectricCyanDark,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Snap a photo, pick from gallery, or attach a PDF",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Send directly to Chadda Photostate on WhatsApp to print",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = launchCamera,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("open_camera_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VibrantMagenta,
                                        contentColor = SurfaceWhite
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Click Photo with Camera")
                                }
                                if (!cameraError.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cameraError.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VibrantMagentaDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("pick_photo_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ElectricCyan)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoLibrary,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = ElectricCyanDark
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Gallery", color = ElectricCyanDark)
                                    }
                                    Button(
                                        onClick = {
                                            documentPickerLauncher.launch(
                                                arrayOf(
                                                    "application/pdf",
                                                    "image/*",
                                                    "application/msword",
                                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                                    "application/vnd.ms-powerpoint",
                                                    "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("pick_document_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DeepNavy,
                                            contentColor = SurfaceWhite
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PDF / File")
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ElectricCyanSoft.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (file.isImage) {
                                    AsyncImage(
                                        model = file.uri,
                                        contentDescription = "Preview of ${file.displayName}",
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DeepNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = "Attached document",
                                            tint = SunshineYellow,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DeepNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${if (file.isImage) "Image preview" else "Document / Artwork"} • ${IntentHelper.formatFileSize(file.sizeBytes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyanDark
                                    )
                                    Text(
                                        text = "Share file in WhatsApp chat after dispatch.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText
                                    )
                                }
                                IconButton(
                                    onClick = { onSetUploadedFile(null) },
                                    modifier = Modifier.testTag("remove_uploaded_file_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove attached file",
                                        tint = VibrantMagenta,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (file.isImage) {
                                    Button(
                                        onClick = { showPhotoEditor = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("edit_size_photo_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DeepNavy,
                                            contentColor = SurfaceWhite
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Tune,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Edit & Size", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = launchCamera,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("retake_camera_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ElectricCyan)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = ElectricCyanDark,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Retake", color = ElectricCyanDark, maxLines = 1)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .padding(bottom = 10.dp)
                            ) {
                                Button(
                                    onClick = onSendFileWhatsApp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("send_photo_whatsapp_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WhatsAppGreen,
                                        contentColor = SurfaceWhite
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Whatsapp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send This File to Print on WhatsApp")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Artwork / Design Needed Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VibrantMagentaSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Brush,
                                contentDescription = "Artwork design assistance",
                                tint = VibrantMagenta,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Artwork / Design Needed",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy
                            )
                            Text(
                                text = "Desk creates or cleans up your layout (+${QuoteEngine.formatInr(QuoteEngine.DESIGN_ASSIST_FEE)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
                        }
                        Switch(
                            checked = orderConfig.artworkDesignNeeded,
                            onCheckedChange = onSetArtworkDesignNeeded,
                            modifier = Modifier.testTag("artwork_needed_switch"),
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = VibrantMagenta,
                                checkedThumbColor = SurfaceWhite
                            )
                        )
                    }

                    AnimatedVisibility(visible = orderConfig.artworkDesignNeeded) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = orderConfig.designNotes,
                                onValueChange = onUpdateDesignNotes,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("design_notes_input"),
                                label = { Text("Design instructions / text to include") },
                                placeholder = { Text("e.g., Add shop logo, phone number, blue theme…") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VibrantMagenta,
                                    unfocusedBorderColor = SubtleBorder
                                )
                            )
                        }
                    }
                }
            }

            // 2. Filterable Service Selector
            item {
                SectionCard(title = "2. Select Category & Service", accent = VibrantMagenta) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = orderConfig.selectedCategoryFilter == null,
                                onClick = { onSelectCategoryFilter(null) },
                                label = { Text("All") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        items(PrintCategory.entries, key = { it.id }) { category ->
                            FilterChip(
                                selected = orderConfig.selectedCategoryFilter == category,
                                onClick = { onSelectCategoryFilter(category) },
                                label = { Text(category.shortTitle) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyanSoft,
                                    selectedLabelColor = ElectricCyanDark,
                                    selectedLeadingIconColor = ElectricCyanDark
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(servicesInFilter, key = { it.id }) { service ->
                            val isSelected = service.id == activeService.id
                            Surface(
                                modifier = Modifier
                                    .widthIn(min = 180.dp, max = 230.dp)
                                    .heightIn(min = 74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectService(service) }
                                    .testTag("order_service_${service.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) DeepNavy else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ElectricCyan else SubtleBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = service.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) SurfaceWhite else DeepNavy,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "From ${QuoteEngine.formatInr(service.baseUnitPrice)} / ${service.unitLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) SunshineYellow else MutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Dynamic Specifications (Size, Paper/GSM, Color, Sides, Quantity, Finishing)
            item {
                SectionCard(title = "3. Print Specifications", accent = SunshineYellowDark) {
                    SpecLabel("Size / Format")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeService.sizes.forEach { option ->
                            OptionChip(
                                label = option.label,
                                selected = !orderConfig.useCustomSize && orderConfig.selectedSize == option.label,
                                onClick = { onSelectSize(option.label) }
                            )
                        }
                        FilterChip(
                            selected = orderConfig.useCustomSize,
                            onClick = { onSetUseCustomSize(!orderConfig.useCustomSize) },
                            label = { Text("Custom Size") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("custom_size_toggle_chip"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VibrantMagentaSoft,
                                selectedLabelColor = VibrantMagentaDark,
                                selectedLeadingIconColor = VibrantMagentaDark,
                                containerColor = SurfaceWhite,
                                labelColor = DeepNavy
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = orderConfig.useCustomSize,
                                borderColor = SubtleBorder,
                                selectedBorderColor = VibrantMagenta
                            )
                        )
                    }

                    // Inline Custom Size Panel
                    AnimatedVisibility(visible = orderConfig.useCustomSize) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .testTag("order_custom_size_panel"),
                            shape = RoundedCornerShape(16.dp),
                            color = ElectricCyanSoft.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Custom Size Panel (Enter Anything)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepNavy
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = orderConfig.customWidthText,
                                        onValueChange = onUpdateCustomWidth,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("order_custom_width_input"),
                                        label = { Text("Width") },
                                        placeholder = { Text("e.g. 8") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = SurfaceWhite,
                                            unfocusedContainerColor = SurfaceWhite,
                                            focusedBorderColor = ElectricCyan
                                        )
                                    )
                                    Text(
                                        text = "×",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepNavy
                                    )
                                    OutlinedTextField(
                                        value = orderConfig.customHeightText,
                                        onValueChange = onUpdateCustomHeight,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("order_custom_height_input"),
                                        label = { Text("Height") },
                                        placeholder = { Text("e.g. 12") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = SurfaceWhite,
                                            unfocusedContainerColor = SurfaceWhite,
                                            focusedBorderColor = ElectricCyan
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CustomSizeUnit.entries.forEach { unit ->
                                        val selected = orderConfig.customSizeUnit == unit
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSetCustomSizeUnit(unit) },
                                            label = { Text(unit.symbol) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("order_unit_${unit.symbol}"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = DeepNavy,
                                                selectedLabelColor = SurfaceWhite,
                                                containerColor = SurfaceWhite
                                            )
                                        )
                                    }
                                }
                                val wVal = orderConfig.customWidthText.toFloatOrNull()
                                val hVal = orderConfig.customHeightText.toFloatOrNull()
                                if (wVal != null && hVal != null && wVal > 0f && hVal > 0f) {
                                    val wIn = wVal * orderConfig.customSizeUnit.toInches
                                    val hIn = hVal * orderConfig.customSizeUnit.toInches
                                    val areaText = String.format("%.1f", wIn * hIn)
                                    Text(
                                        text = "Selected: ${orderConfig.customWidthText} × ${orderConfig.customHeightText} ${orderConfig.customSizeUnit.symbol} (approx. $areaText sq.in • live quote updated)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyanDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SpecLabel("Paper / Material / GSM")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeService.materials.forEach { option ->
                            OptionChip(
                                label = option.label,
                                selected = orderConfig.selectedMaterial == option.label,
                                onClick = { onSelectMaterial(option.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SpecLabel("Color / Print Mode")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeService.colorModes.forEach { option ->
                            OptionChip(
                                label = option.label,
                                selected = orderConfig.selectedColorMode == option.label,
                                onClick = { onSelectColorMode(option.label) }
                            )
                        }
                    }

                    if (activeService.supportsDoubleSided) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SpecLabel("Print Sides")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OptionChip(
                                label = "Single-Sided",
                                selected = !orderConfig.isDoubleSided,
                                onClick = { onSetDoubleSided(false) }
                            )
                            OptionChip(
                                label = "Double-Sided",
                                selected = orderConfig.isDoubleSided,
                                onClick = { onSetDoubleSided(true) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SpecLabel("Quantity (${activeService.unitLabel}s) • Min ${activeService.minQuantity}")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val step = if (activeService.minQuantity >= 50) 25 else if (activeService.minQuantity >= 10) 5 else 1
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onIncrementQuantity(-step) }
                                .testTag("qty_decrease_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Decrease quantity", tint = DeepNavy)
                            }
                        }

                        OutlinedTextField(
                            value = orderConfig.quantity.toString(),
                            onValueChange = { raw ->
                                raw.filter { it.isDigit() }.toIntOrNull()?.let { onUpdateQuantity(it) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qty_input"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = DeepNavy),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SubtleBorder
                            )
                        )

                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onIncrementQuantity(step) }
                                .testTag("qty_increase_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = DeepNavy
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Add, contentDescription = "Increase quantity", tint = SurfaceWhite)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        activeService.quickQuantities.forEach { preset ->
                            FilterChip(
                                selected = orderConfig.quantity == preset,
                                onClick = { onUpdateQuantity(preset) },
                                label = { Text("$preset") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    if (activeService.finishingOptions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SpecLabel("Optional Finishing & Binding")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeService.finishingOptions.forEach { fin ->
                                val selected = fin.id in orderConfig.selectedFinishingIds
                                val priceNote = if (fin.isFlatJobFee) {
                                    "+${QuoteEngine.formatInr(fin.flatOrPerUnitCost)}"
                                } else {
                                    "+${QuoteEngine.formatInr(fin.flatOrPerUnitCost)}/u"
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleFinishing(fin.id) },
                                    label = { Text("${fin.label} ($priceNote)") },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SunshineYellowSoft,
                                        selectedLabelColor = DeepNavy,
                                        selectedLeadingIconColor = SunshineYellowDark
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Express Rush
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SunshineYellowSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ElectricBolt,
                                contentDescription = "Express rush",
                                tint = SunshineYellowDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Express Same-Day Print",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy
                            )
                            Text(
                                text = "Priority queue ready in 2–4 hrs (+25%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
                        }
                        Switch(
                            checked = orderConfig.expressRush,
                            onCheckedChange = onSetExpressRush,
                            modifier = Modifier.testTag("express_rush_switch"),
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = SunshineYellowDark,
                                checkedThumbColor = SurfaceWhite
                            )
                        )
                    }
                }
            }

            // 4. Customer Details & Fulfillment
            item {
                SectionCard(title = "4. Pickup / Delivery Details", accent = DeepNavy) {
                    OutlinedTextField(
                        value = orderConfig.customerName,
                        onValueChange = onUpdateCustomerName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input"),
                        label = { Text("Your Name (optional)") },
                        placeholder = { Text("e.g., Rahul Sharma") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SubtleBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FulfillmentMode.entries.forEach { mode ->
                            OptionChip(
                                label = mode.label,
                                selected = orderConfig.fulfillmentMode == mode,
                                onClick = { onSetFulfillmentMode(mode) }
                            )
                        }
                    }
                }
            }

            // 5. Live Estimated Quote Summary Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = DeepNavy,
                    border = BorderStroke(1.dp, NavyCardBorder),
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        CmykAccentBar(heightDp = 4)
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Estimated Quote",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = QuoteEngine.formatInr(breakdown.totalEstimate),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = SurfaceWhite,
                                    modifier = Modifier.testTag("live_quote_total")
                                )
                                Text(
                                    text = "Expected range: ${QuoteEngine.formatInr(breakdown.estimatedMinTotal)} – ${QuoteEngine.formatInr(breakdown.estimatedMaxTotal)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                            if (breakdown.bulkDiscountPercent > 0) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SunshineYellow
                                ) {
                                    Text(
                                        text = "${breakdown.bulkDiscountPercent}% BULK OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NavySurface
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BreakdownRow(
                                    label = "Base Print (${orderConfig.quantity} × ${QuoteEngine.formatInr(breakdown.unitEffectivePrice)})",
                                    value = QuoteEngine.formatInr(breakdown.printSubtotal)
                                )
                                if (breakdown.bulkDiscountAmount > 0) {
                                    BreakdownRow(
                                        label = "Bulk Discount (${breakdown.bulkDiscountPercent}%)",
                                        value = "-${QuoteEngine.formatInr(breakdown.bulkDiscountAmount)}",
                                        valueColor = SunshineYellow
                                    )
                                }
                                if (breakdown.finishingTotal > 0) {
                                    BreakdownRow(
                                        label = "Finishing & Binding",
                                        value = "+${QuoteEngine.formatInr(breakdown.finishingTotal)}"
                                    )
                                }
                                if (breakdown.designFee > 0) {
                                    BreakdownRow(
                                        label = "Artwork / Design Assist",
                                        value = "+${QuoteEngine.formatInr(breakdown.designFee)}"
                                    )
                                }
                                if (breakdown.expressRushFee > 0) {
                                    BreakdownRow(
                                        label = "Express Same-Day Rush",
                                        value = "+${QuoteEngine.formatInr(breakdown.expressRushFee)}",
                                        valueColor = ElectricCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Primary WhatsApp Dispatch
                        Button(
                            onClick = onOrderWhatsApp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("order_whatsapp_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = SurfaceWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Whatsapp,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Order on WhatsApp",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Add to multi-item quote list
                        OutlinedButton(
                            onClick = onAddToCart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("add_to_cart_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, ElectricCyan)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddShoppingCart,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Quote List", color = SurfaceWhite)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCopyQuote,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_quote_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NavyCardBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    tint = Color(0xFFE2E8F0),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Quote", color = Color(0xFFE2E8F0))
                            }
                            OutlinedButton(
                                onClick = onCallClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("order_call_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NavyCardBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Call,
                                    contentDescription = null,
                                    tint = SunshineYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Shop", color = SunshineYellow)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    val attachedImage = orderConfig.uploadedFile
    if (showPhotoEditor && attachedImage != null && attachedImage.isImage) {
        PhotoEditorDialog(
            sourceUri = attachedImage.uri,
            initialSizePreset = if (orderConfig.useCustomSize) PrintSizePreset.CUSTOM else PrintSizePreset.ORIGINAL,
            initialCustomWidth = orderConfig.customWidthText.ifBlank { "6" },
            initialCustomHeight = orderConfig.customHeightText.ifBlank { "8" },
            initialCustomUnit = orderConfig.customSizeUnit,
            onDismiss = { showPhotoEditor = false },
            onApply = { editedFile, preset, customW, customH, customU ->
                showPhotoEditor = false
                onSetUploadedFile(editedFile)
                if (preset == PrintSizePreset.CUSTOM && !customW.isNullOrBlank() && !customH.isNullOrBlank() && customU != null) {
                    onApplyCustomSizeFromEditor(customW, customH, customU)
                }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SpecLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = DeepNavy,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier.heightIn(min = 48.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DeepNavy,
            selectedLabelColor = SurfaceWhite,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            labelColor = DeepNavy
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = SubtleBorder,
            selectedBorderColor = ElectricCyan
        )
    )
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    valueColor: Color = SurfaceWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
