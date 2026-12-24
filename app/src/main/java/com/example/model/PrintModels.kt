package com.example.model

import android.net.Uri
import androidx.compose.runtime.Immutable

enum class AppTab {
    HOME,
    CATALOG,
    ORDER,
    ABOUT,
    CHADDA_AI
}

enum class PrintCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val tagline: String
) {
    PHOTOSTAT_DOCS(
        id = "photostat_docs",
        title = "Photostat & Everyday Documents",
        shortTitle = "Photostat & Docs",
        tagline = "B&W/Color copies, laser prints, scanning & PVC ID cards"
    ),
    PHOTO_FRAMING(
        id = "photo_framing",
        title = "Photo & Framing Prints",
        shortTitle = "Photo & Frames",
        tagline = "Passport sets, glossy/matte studio prints, canvas & wall frames"
    ),
    LAMINATION_BINDING(
        id = "lamination_binding",
        title = "Lamination & Binding",
        shortTitle = "Lamination & Bind",
        tagline = "Thermal & pouch lamination, spiral, wiro & hardbound binding"
    )
}

@Immutable
data class OptionItem(
    val label: String,
    val priceDeltaPerUnit: Double = 0.0,
    val priceMultiplier: Double = 1.0
)

@Immutable
data class FinishingOption(
    val id: String,
    val label: String,
    val flatOrPerUnitCost: Double,
    val isFlatJobFee: Boolean = false
)

@Immutable
data class PrintService(
    val id: String,
    val category: PrintCategory,
    val name: String,
    val description: String,
    val unitLabel: String,
    val baseUnitPrice: Double,
    val minQuantity: Int = 1,
    val defaultQuantity: Int = 1,
    val quickQuantities: List<Int> = listOf(1, 10, 50, 100),
    val supportsDoubleSided: Boolean = false,
    val doubleSidedMultiplier: Double = 1.65,
    val sizes: List<OptionItem>,
    val materials: List<OptionItem>,
    val colorModes: List<OptionItem>,
    val finishingOptions: List<FinishingOption>,
    val turnaroundLabel: String = "Same Day",
    val isPopular: Boolean = false,
    val searchKeywords: String = ""
)

@Immutable
data class UploadedFileInfo(
    val uri: Uri,
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val isImage: Boolean
)

enum class FulfillmentMode(val label: String) {
    PICKUP("Store Pickup (Mohan Nagar)"),
    LOCAL_DELIVERY("Local Delivery (Ghaziabad / NCR)")
}

enum class CustomSizeUnit(val symbol: String, val toInches: Float) {
    INCHES("in", 1f),
    CM("cm", 1f / 2.54f),
    MM("mm", 1f / 25.4f),
    PX("px", 1f / 300f)
}

@Immutable
data class OrderConfigState(
    val selectedCategoryFilter: PrintCategory? = null,
    val selectedServiceId: String = "bw_color_photostat",
    val selectedSize: String = "",
    val useCustomSize: Boolean = false,
    val customWidthText: String = "8",
    val customHeightText: String = "12",
    val customSizeUnit: CustomSizeUnit = CustomSizeUnit.INCHES,
    val selectedMaterial: String = "",
    val selectedColorMode: String = "",
    val isDoubleSided: Boolean = false,
    val quantity: Int = 1,
    val selectedFinishingIds: Set<String> = emptySet(),
    val artworkDesignNeeded: Boolean = false,
    val designNotes: String = "",
    val expressRush: Boolean = false,
    val customerName: String = "",
    val fulfillmentMode: FulfillmentMode = FulfillmentMode.PICKUP,
    val uploadedFile: UploadedFileInfo? = null
)

@Immutable
data class QuoteBreakdown(
    val unitEffectivePrice: Double,
    val printSubtotal: Double,
    val finishingTotal: Double,
    val designFee: Double,
    val bulkDiscountPercent: Int,
    val bulkDiscountAmount: Double,
    val expressRushFee: Double,
    val totalEstimate: Double,
    val estimatedMinTotal: Double,
    val estimatedMaxTotal: Double
)

@Immutable
data class QuoteCartItem(
    val id: String,
    val serviceName: String,
    val categoryTitle: String,
    val summarySpec: String,
    val quantity: Int,
    val unitLabel: String,
    val attachedFileName: String?,
    val designNeeded: Boolean,
    val expressRush: Boolean,
    val estimatedTotal: Double
)

object ShopInfo {
    const val APP_TITLE = "Print to Chadda"
    const val BUSINESS_NAME = "Chadda Photostate"
    const val RESPECT_CREDIT = "With Warm Regards & Respect — Shri Ramesh Chadda Ji (Proprietor / Head)"
    const val RESPECT_NAME = "Shri Ramesh Chadda Ji"
    const val RESPECT_ROLE = "Proprietor / Head"
    const val PHONE_RAW = "9625162797"
    const val PHONE_DISPLAY = "+91 96251 62797"
    const val WHATSAPP_NUMBER = "919625162797"
    const val ADDRESS_FULL = "285, Rajendra Nagar, Shyam Park Main, Mohan Nagar, Sahibabad, Ghaziabad, Uttar Pradesh 201005"
    const val HOURS = "Open Daily • 9:00 AM – 9:30 PM"
    const val MAPS_QUERY = "Chadda Photostate 285 Rajendra Nagar Shyam Park Main Mohan Nagar Sahibabad Ghaziabad Uttar Pradesh 201005"
    const val APP_SHARE_URL = "https://ais-pre-ugzqqj4l2ajlzru4ciqi2p-711742711851.asia-northeast1.run.app"
}
