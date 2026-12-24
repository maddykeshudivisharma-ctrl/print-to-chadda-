package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.CustomSizeUnit
import com.example.model.UploadedFileInfo
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

enum class PrintSizePreset(
    val id: String,
    val label: String,
    val aspectWidth: Float?,
    val aspectHeight: Float?
) {
    ORIGINAL("original", "Original", null, null),
    A4("a4", "A4 Doc", 210f, 297f),
    LEGAL("legal", "Legal", 216f, 356f),
    PASSPORT("passport", "Passport", 35f, 45f),
    ID_CARD("id_card", "ID / Aadhaar", 86f, 54f),
    PHOTO_4X6("photo_4x6", "4×6\"", 4f, 6f),
    PHOTO_5X7("photo_5x7", "5×7\"", 5f, 7f),
    PHOTO_8X12("photo_8x12", "8×12\"", 8f, 12f),
    SQUARE("square", "1:1", 1f, 1f),
    CUSTOM("custom", "Custom", null, null)
}

enum class TonePreset(
    val label: String,
    val isGrayscale: Boolean,
    val defaultBrightness: Float,
    val defaultContrast: Float,
    val defaultSaturation: Float
) {
    ORIGINAL("Normal", false, 0f, 1f, 1f),
    DARK_XEROX("Dark Copy", true, 12f, 1.55f, 0f),
    BW_COPY("B&W Copy", true, 0f, 1.2f, 0f),
    LIGHT_BRIGHT("Lighter", false, 28f, 1.05f, 1.05f),
    VIVID("Vivid Photo", false, 6f, 1.15f, 1.28f)
}

data class PhotoEditParams(
    val sizePreset: PrintSizePreset = PrintSizePreset.ORIGINAL,
    val customWidthText: String = "6",
    val customHeightText: String = "8",
    val customUnit: CustomSizeUnit = CustomSizeUnit.INCHES,
    val swapAspect: Boolean = false,
    val tonePreset: TonePreset = TonePreset.ORIGINAL,
    val brightness: Float = 0f,      // -80..80
    val contrast: Float = 1f,        // 0.6..2.0
    val rotationDegrees: Int = 0,    // 0, 90, 180, 270
    val flipHorizontal: Boolean = false
)

object ImageEditHelper {

    fun decodeSampledBitmap(context: Context, uri: Uri, maxDimension: Int = 1800): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val origW = bounds.outWidth
        val origH = bounds.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > maxDimension * 1.5 || origH / sampleSize > maxDimension * 1.5) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val exifRotation = readExifRotation(context, uri)
        if (exifRotation != 0) {
            val m = Matrix().apply { postRotate(exifRotation.toFloat()) }
            val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
            if (rotated !== raw) raw.recycle()
            rotated
        } else {
            raw
        }
    }.getOrNull()

    private fun readExifRotation(context: Context, uri: Uri): Int = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    }.getOrDefault(0)

    fun buildColorMatrix(params: PhotoEditParams): ColorMatrix {
        val result = ColorMatrix()

        // Saturation / grayscale first
        val sat = if (params.tonePreset.isGrayscale) 0f else params.tonePreset.defaultSaturation
        val satMatrix = ColorMatrix().apply { setSaturation(sat) }
        result.postConcat(satMatrix)

        // Contrast & Brightness
        val c = params.contrast.coerceIn(0.5f, 2.2f)
        val b = params.brightness.coerceIn(-100f, 100f)
        val t = (1f - c) * 128f + b
        val bcMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(bcMatrix)
        return result
    }

    fun renderEditedBitmap(source: Bitmap, params: PhotoEditParams): Bitmap {
        // 1. Rotate / flip
        val transform = Matrix().apply {
            if (params.flipHorizontal) postScale(-1f, 1f, source.width / 2f, source.height / 2f)
            if (params.rotationDegrees != 0) postRotate(params.rotationDegrees.toFloat())
        }
        val oriented = Bitmap.createBitmap(source, 0, 0, source.width, source.height, transform, true)

        // 2. Crop to target print size ratio (standard preset or user custom size)
        val preset = params.sizePreset
        val rawAspectPair: Pair<Float, Float>? = when {
            preset == PrintSizePreset.CUSTOM -> {
                val cw = params.customWidthText.toFloatOrNull()?.takeIf { it > 0f }
                val ch = params.customHeightText.toFloatOrNull()?.takeIf { it > 0f }
                if (cw != null && ch != null) cw to ch else null
            }
            preset.aspectWidth != null && preset.aspectHeight != null -> preset.aspectWidth to preset.aspectHeight
            else -> null
        }

        val cropped = if (rawAspectPair != null) {
            val targetW = if (params.swapAspect) rawAspectPair.second else rawAspectPair.first
            val targetH = if (params.swapAspect) rawAspectPair.first else rawAspectPair.second
            val targetRatio = (targetW / targetH).coerceIn(0.1f, 10f)
            val srcW = oriented.width.toFloat()
            val srcH = oriented.height.toFloat()
            val srcRatio = srcW / srcH

            val cropW: Int
            val cropH: Int
            if (srcRatio > targetRatio) {
                cropH = oriented.height
                cropW = (cropH * targetRatio).roundToInt().coerceIn(1, oriented.width)
            } else {
                cropW = oriented.width
                cropH = (cropW / targetRatio).roundToInt().coerceIn(1, oriented.height)
            }
            val startX = ((oriented.width - cropW) / 2).coerceAtLeast(0)
            val startY = ((oriented.height - cropH) / 2).coerceAtLeast(0)
            Bitmap.createBitmap(oriented, startX, startY, cropW, cropH)
        } else {
            oriented
        }

        // Optional exact pixel resize on full-res save when Custom unit is PX (safe cap 3200px)
        val sized = if (preset == PrintSizePreset.CUSTOM && params.customUnit == CustomSizeUnit.PX) {
            val pxW = params.customWidthText.toFloatOrNull()?.roundToInt()?.coerceIn(64, 3200)
            val pxH = params.customHeightText.toFloatOrNull()?.roundToInt()?.coerceIn(64, 3200)
            if (pxW != null && pxH != null && cropped.width > 900) {
                val targetPxW = if (params.swapAspect) pxH else pxW
                val targetPxH = if (params.swapAspect) pxW else pxH
                Bitmap.createScaledBitmap(cropped, targetPxW, targetPxH, true)
            } else {
                cropped
            }
        } else {
            cropped
        }

        // 3. Apply color matrix (Dark Copy / B&W / Brightness / Contrast)
        val output = Bitmap.createBitmap(sized.width, sized.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(buildColorMatrix(params))
        }
        canvas.drawBitmap(sized, 0f, 0f, paint)

        // Clean up intermediate bitmaps if distinct
        if (sized !== cropped && sized !== oriented && sized !== source) sized.recycle()
        if (cropped !== oriented && cropped !== source) cropped.recycle()
        if (oriented !== source && oriented !== output) oriented.recycle()
        return output
    }

    fun saveEditedToCache(context: Context, bitmap: Bitmap, sizeTag: String): UploadedFileInfo? = runCatching {
        val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeTag = sizeTag.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val file = File(dir, "print_${safeTag}_$stamp.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        UploadedFileInfo(
            uri = uri,
            displayName = file.name,
            mimeType = "image/jpeg",
            sizeBytes = file.length(),
            isImage = true
        )
    }.getOrNull()

    fun fitPreviewBitmap(source: Bitmap, maxDim: Int = 900): Bitmap {
        val maxSide = maxOf(source.width, source.height)
        if (maxSide <= maxDim) return source
        val scale = min(maxDim.toFloat() / source.width, maxDim.toFloat() / source.height)
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }
}
