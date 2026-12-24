package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.ShopInfo
import com.example.model.UploadedFileInfo
import java.net.URLEncoder
import kotlin.math.roundToInt

object IntentHelper {

    fun dialShop(context: Context): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ShopInfo.PHONE_RAW}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openWhatsApp(context: Context, message: String? = null): Boolean = runCatching {
        val encoded = if (!message.isNullOrBlank()) {
            "?text=" + URLEncoder.encode(message, "UTF-8")
        } else {
            ""
        }
        val uri = Uri.parse("https://wa.me/${ShopInfo.WHATSAPP_NUMBER}$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openDirections(context: Context): Boolean = runCatching {
        val encoded = URLEncoder.encode(ShopInfo.MAPS_QUERY, "UTF-8")
        val webMapsUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, webMapsUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun readFileMetadata(context: Context, uri: Uri, forceImage: Boolean = false): UploadedFileInfo {
        var displayName = "Selected file"
        var sizeBytes: Long? = null
        val mimeType = context.contentResolver.getType(uri)
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }?.let {
                            displayName = it
                        }
                    }
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        sizeBytes = cursor.getLong(sizeIndex)
                    }
                }
            }
        }
        val isImage = forceImage ||
            mimeType?.startsWith("image/") == true ||
            displayName.lowercase().let {
                it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") || it.endsWith(".webp")
            }
        return UploadedFileInfo(
            uri = uri,
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = sizeBytes,
            isImage = isImage
        )
    }

    fun formatFileSize(bytes: Long?): String {
        if (bytes == null || bytes <= 0L) return "Ready to send"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            "${kb.roundToInt()} KB"
        } else {
            val mb = kb / 1024.0
            String.format("%.1f MB", mb)
        }
    }
}
