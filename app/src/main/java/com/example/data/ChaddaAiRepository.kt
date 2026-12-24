package com.example.data

import com.example.model.PrintCategory
import com.example.model.ShopInfo
import kotlinx.coroutines.delay

enum class ChatRole {
    USER,
    ASSISTANT
}

data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val isPlaceholder: Boolean = false
)

data class AiReply(
    val text: String,
    val isPlaceholder: Boolean
)

/**
 * Single abstraction for all AI assistant calls in Print to Chadda.
 * Swap PlaceholderAiRepository with a Firebase AI Logic implementation
 * if Firebase is enabled later.
 */
interface AiRepository {
    val isUsingPlaceholder: Boolean
    suspend fun sendMessage(history: List<ChatMessage>, userMessage: String): AiReply
}

/**
 * Sample / placeholder implementation used while Firebase setup is declined.
 * Never makes external network calls or uses embedded API keys.
 */
class PlaceholderAiRepository : AiRepository {
    override val isUsingPlaceholder: Boolean = true

    override suspend fun sendMessage(history: List<ChatMessage>, userMessage: String): AiReply {
        delay(450L)
        val q = userMessage.lowercase()
        val responseText = when {
            listOf("photostat", "xerox", "photocopy", "copy", "फोटोस्टेट", "कॉपी").any { it in q } -> {
                "Sample Response — ${ShopInfo.BUSINESS_NAME} offers B&W & Color Photostat in A4, A3, Legal & Ledger sizes starting around ₹2/page (B&W). Bulk discounts apply automatically from 50+ copies. Open the Quote tab to calculate an exact estimate or send directly on WhatsApp!"
            }
            listOf("passport", "visa", "stamp", "पासपोर्ट", "वीज़ा").any { it in q } -> {
                "Sample Response — Passport, Visa & Stamp-size photo sheets are ready in 5–10 minutes starting around ₹80/sheet on glossy or matte photo paper, with optional background cleanup and soft copy. Visit the Photo & Frames section in Catalog or tap Quote to configure!"
            }
            listOf("frame", "photo", "canvas", "acrylic", "फ्रेम", "फोटो").any { it in q } -> {
                "Sample Response — We do Studio Photo Prints (4×6 to A3 in Glossy, Matte, Lustre & Metallic) as well as Wooden/Black/Gold Photo Frames, Canvas Prints, Acrylic Mounts & Polaroid sets starting from ₹450 for 8×12\" frames."
            }
            listOf("laminat", "bind", "spiral", "wiro", "hardbound", "लेमिनेशन", "बाइंडिंग").any { it in q } -> {
                "Sample Response — Thermal & Pouch Lamination starts around ₹20/sheet (ID to A3 size). Spiral, Wiro & Golden Embossed Hardbound Binding starts around ₹40/book — ideal for marksheets, certificates, notes & thesis projects."
            }
            listOf("pvc", "aadhaar", "pan", "voter", "id card", "आधार", "पैन").any { it in q } -> {
                "Sample Response — Waterproof Smart PVC ID Card printing (Aadhaar, PAN, Voter, DL) starts around ₹60/card and is usually ready in 10 minutes. You can also add a clear card holder or pouch lamination."
            }
            listOf("document", "pdf", "print", "laser", "scan", "प्रिंट", "स्कैन", "डॉक्यूमेंट").any { it in q } -> {
                "Sample Response — Laser & Inkjet Document Printing (PDF, Word, PPT, single/double-sided) starts around ₹3/page, and high-speed ADF Scanning/OCR starts around ₹5/page. You can attach your file in the Quote tab to prepare a WhatsApp order."
            }
            listOf("address", "location", "where", "map", "timing", "time", "open", "hours", "पता", "कहाँ", "टाइम", "समय").any { it in q } -> {
                "Sample Response — ${ShopInfo.BUSINESS_NAME} is located at ${ShopInfo.ADDRESS_FULL}. ${ShopInfo.HOURS}. Call or WhatsApp us on ${ShopInfo.PHONE_DISPLAY} for quick assistance!"
            }
            listOf("owner", "uncle", "ramesh", "chadda", "head", "मालिक", "अंकल", "रमेश").any { it in q } -> {
                "Sample Response — With Warm Regards & Respect — ${ShopInfo.RESPECT_NAME} (${ShopInfo.RESPECT_ROLE}) leads ${ShopInfo.BUSINESS_NAME}. For direct inquiries, call or WhatsApp ${ShopInfo.PHONE_DISPLAY}."
            }
            listOf("stationery", "mug", "shirt", "gift", "flex", "banner", "स्टेशनरी", "गिफ्ट", "मग").any { it in q } -> {
                "Sample Response — ${ShopInfo.BUSINESS_NAME} focuses strictly on ${PrintCategory.entries.joinToString(", ") { it.shortTitle }}. We do not offer stationery, merchandise, or custom gifts. Let me know if you need photostats, document printing, photo frames, lamination, or binding!"
            }
            else -> {
                "Sample Response — Namaste! I'm Chadda AI (Preview Mode). At ${ShopInfo.BUSINESS_NAME}, we specialize in Photostat & Everyday Documents, Photo & Framing Prints, and Lamination & Binding. Ask me about rates, sizes, timings, or tap WhatsApp (${ShopInfo.PHONE_DISPLAY}) to talk directly with the shop desk!"
            }
        }
        return AiReply(text = responseText, isPlaceholder = true)
    }
}
