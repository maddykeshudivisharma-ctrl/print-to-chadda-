package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CustomSizeUnit
import com.example.model.UploadedFileInfo
import com.example.ui.theme.CrispCanvas
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElectricCyanSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SunshineYellowDark
import com.example.ui.theme.SunshineYellowSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.VibrantMagenta
import com.example.util.ImageEditHelper
import com.example.util.PhotoEditParams
import com.example.util.PrintSizePreset
import com.example.util.TonePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun PhotoEditorDialog(
    sourceUri: Uri,
    initialSizePreset: PrintSizePreset = PrintSizePreset.ORIGINAL,
    initialCustomWidth: String = "6",
    initialCustomHeight: String = "8",
    initialCustomUnit: CustomSizeUnit = CustomSizeUnit.INCHES,
    onDismiss: () -> Unit,
    onApply: (UploadedFileInfo, PrintSizePreset, String?, String?, CustomSizeUnit?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var basePreviewBitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var editedPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(sourceUri) { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var params by remember(sourceUri) {
        mutableStateOf(
            PhotoEditParams(
                sizePreset = initialSizePreset,
                customWidthText = initialCustomWidth,
                customHeightText = initialCustomHeight,
                customUnit = initialCustomUnit
            )
        )
    }

    // Load preview bitmap on IO thread
    LaunchedEffect(sourceUri) {
        isLoading = true
        errorMessage = null
        val decoded = withContext(Dispatchers.IO) {
            ImageEditHelper.decodeSampledBitmap(context, sourceUri, maxDimension = 1000)
                ?.let { ImageEditHelper.fitPreviewBitmap(it, maxDim = 860) }
        }
        if (decoded == null) {
            errorMessage = "Could not open this image for editing."
        } else {
            basePreviewBitmap = decoded
        }
        isLoading = false
    }

    // Re-render live preview whenever edit parameters change
    LaunchedEffect(basePreviewBitmap, params) {
        val base = basePreviewBitmap ?: return@LaunchedEffect
        val rendered = withContext(Dispatchers.Default) {
            ImageEditHelper.renderEditedBitmap(base, params)
        }
        editedPreviewBitmap = rendered
    }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = CrispCanvas
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = SurfaceWhite, shadowElevation = 2.dp) {
                    Column {
                        CmykAccentBar(heightDp = 4)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                enabled = !isSaving,
                                modifier = Modifier.testTag("editor_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Close editor",
                                    tint = DeepNavy
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Edit & Size for Print",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Dark/Light, B&W Copy, Rotate & exact size crop",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                            }
                            IconButton(
                                onClick = { params = PhotoEditParams() },
                                enabled = !isSaving,
                                modifier = Modifier.testTag("editor_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Reset edits",
                                    tint = ElectricCyanDark
                                )
                            }
                        }
                    }
                }

                // Live Preview Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(DeepNavy)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> CircularProgressIndicator(color = ElectricCyan)
                        errorMessage != null -> Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SunshineYellow
                        )
                        editedPreviewBitmap != null -> {
                            val bmp = editedPreviewBitmap!!
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Edited print preview",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFF1E293B)
                                ) {
                                    val aspectNote = when (params.sizePreset) {
                                        PrintSizePreset.ORIGINAL -> "Original Ratio"
                                        PrintSizePreset.CUSTOM -> "Custom ${params.customWidthText}×${params.customHeightText} ${params.customUnit.symbol}"
                                        else -> "${params.sizePreset.label} • ${if (params.swapAspect) "Rotated Ratio" else "Print Crop"}"
                                    }
                                    Text(
                                        text = "$aspectNote • ${params.tonePreset.label} • ${bmp.width}×${bmp.height}px",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SunshineYellow,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Controls Panel
                Surface(
                    color = SurfaceWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tone / Look Presets (Dark Copy / B&W / Lighter / Vivid)
                        Text(
                            text = "Look / Darkness Preset",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepNavy
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(TonePreset.entries) { tone ->
                                val selected = params.tonePreset == tone
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        params = params.copy(
                                            tonePreset = tone,
                                            brightness = tone.defaultBrightness,
                                            contrast = tone.defaultContrast
                                        )
                                    },
                                    label = { Text(tone.label) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tone_${tone.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepNavy,
                                        selectedLabelColor = SurfaceWhite
                                    )
                                )
                            }
                        }

                        // Print Size / Crop Presets
                        Text(
                            text = "Crop to Print Size",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepNavy
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(PrintSizePreset.entries, key = { it.id }) { size ->
                                val selected = params.sizePreset == size
                                FilterChip(
                                    selected = selected,
                                    onClick = { params = params.copy(sizePreset = size) },
                                    label = { Text(size.label) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("size_${size.id}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyanSoft,
                                        selectedLabelColor = ElectricCyanDark
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = SubtleBorder,
                                        selectedBorderColor = ElectricCyan
                                    )
                                )
                            }
                        }

                        // Inline Custom Size Panel inside Photo Editor
                        if (params.sizePreset == PrintSizePreset.CUSTOM) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = ElectricCyanSoft.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Custom Print Size (Enter Any Dimensions)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepNavy
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = params.customWidthText,
                                            onValueChange = { raw ->
                                                val clean = raw.filter { it.isDigit() || it == '.' }.take(7)
                                                params = params.copy(customWidthText = clean)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("editor_custom_width_input"),
                                            label = { Text("Width") },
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
                                            value = params.customHeightText,
                                            onValueChange = { raw ->
                                                val clean = raw.filter { it.isDigit() || it == '.' }.take(7)
                                                params = params.copy(customHeightText = clean)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("editor_custom_height_input"),
                                            label = { Text("Height") },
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
                                            val sel = params.customUnit == unit
                                            FilterChip(
                                                selected = sel,
                                                onClick = { params = params.copy(customUnit = unit) },
                                                label = { Text(unit.symbol) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("editor_unit_${unit.symbol}"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = DeepNavy,
                                                    selectedLabelColor = SurfaceWhite,
                                                    containerColor = SurfaceWhite
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Rotate / Flip / Orientation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditorIconAction(
                                label = "Rotate",
                                icon = Icons.AutoMirrored.Outlined.RotateRight,
                                onClick = {
                                    params = params.copy(rotationDegrees = (params.rotationDegrees + 90) % 360)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            EditorIconAction(
                                label = "Flip",
                                icon = Icons.Outlined.Flip,
                                onClick = {
                                    params = params.copy(flipHorizontal = !params.flipHorizontal)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (params.sizePreset != PrintSizePreset.ORIGINAL &&
                                params.sizePreset != PrintSizePreset.SQUARE
                            ) {
                                EditorIconAction(
                                    label = "Swap H/V",
                                    icon = Icons.Outlined.ScreenRotation,
                                    onClick = {
                                        params = params.copy(swapAspect = !params.swapAspect)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Brightness Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Brightness (Light / Dark)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "${params.brightness.roundToInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyanDark
                                )
                            }
                            Slider(
                                value = params.brightness,
                                onValueChange = { params = params.copy(brightness = it) },
                                valueRange = -80f..80f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricCyan,
                                    activeTrackColor = ElectricCyan
                                )
                            )
                        }

                        // Contrast / Darkness Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Contrast (Dark Ink Crispness)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "${String.format("%.2f", params.contrast)}×",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantMagenta
                                )
                            }
                            Slider(
                                value = params.contrast,
                                onValueChange = { params = params.copy(contrast = it) },
                                valueRange = 0.6f..2.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = VibrantMagenta,
                                    activeTrackColor = VibrantMagenta
                                )
                            )
                        }
                    }
                }

                // Bottom Save Bar
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (isSaving) return@Button
                                isSaving = true
                                scope.launch {
                                    val saved = withContext(Dispatchers.IO) {
                                        val fullSource = ImageEditHelper.decodeSampledBitmap(
                                            context,
                                            sourceUri,
                                            maxDimension = 2000
                                        ) ?: return@withContext null
                                        val finalBmp = ImageEditHelper.renderEditedBitmap(fullSource, params)
                                        val sizeTag = if (params.sizePreset == PrintSizePreset.CUSTOM) {
                                            "custom_${params.customWidthText}x${params.customHeightText}${params.customUnit.symbol}_${params.tonePreset.name}"
                                        } else {
                                            "${params.sizePreset.id}_${params.tonePreset.name}"
                                        }
                                        val info = ImageEditHelper.saveEditedToCache(
                                            context,
                                            finalBmp,
                                            sizeTag
                                        )
                                        if (finalBmp !== fullSource) finalBmp.recycle()
                                        fullSource.recycle()
                                        info
                                    }
                                    isSaving = false
                                    if (saved != null) {
                                        onApply(
                                            saved,
                                            params.sizePreset,
                                            if (params.sizePreset == PrintSizePreset.CUSTOM) params.customWidthText else null,
                                            if (params.sizePreset == PrintSizePreset.CUSTOM) params.customHeightText else null,
                                            if (params.sizePreset == PrintSizePreset.CUSTOM) params.customUnit else null
                                        )
                                    } else {
                                        errorMessage = "Could not save edited image."
                                    }
                                }
                            },
                            enabled = !isLoading && !isSaving && basePreviewBitmap != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("editor_apply_save_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepNavy,
                                contentColor = SurfaceWhite
                            )
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = SunshineYellow
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Preparing Print File…")
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apply Edits & Use for Print")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorIconAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = SunshineYellowSoft,
        border = BorderStroke(1.dp, SunshineYellow.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SunshineYellowDark,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                maxLines = 1
            )
        }
    }
}
