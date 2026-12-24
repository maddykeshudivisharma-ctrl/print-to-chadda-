package com.example.data

import com.example.model.OrderConfigState
import com.example.model.PrintService
import com.example.model.QuoteBreakdown
import com.example.model.QuoteCartItem
import com.example.model.ShopInfo
import kotlin.math.roundToInt

object QuoteEngine {

    const val DESIGN_ASSIST_FEE = 150.0
    const val EXPRESS_MULTIPLIER = 0.25

    fun calculate(service: PrintService, config: OrderConfigState): QuoteBreakdown {
        val sizeMultiplier = if (config.useCustomSize) {
            val w = config.customWidthText.toFloatOrNull()?.coerceIn(0.5f, 20000f) ?: 8f
            val h = config.customHeightText.toFloatOrNull()?.coerceIn(0.5f, 20000f) ?: 12f
            val wIn = w * config.customSizeUnit.toInches
            val hIn = h * config.customSizeUnit.toInches
            val areaSqIn = (wIn * hIn).coerceAtLeast(1f)
            // Scale relative to standard A4 area (8.3 x 11.7 ≈ 97 sq.in), gently clamped
            (areaSqIn / 97f).toDouble().coerceIn(0.6, 8.0)
        } else {
            (service.sizes.firstOrNull { it.label == config.selectedSize }
                ?: service.sizes.first()).priceMultiplier
        }
        val materialOption = service.materials.firstOrNull { it.label == config.selectedMaterial }
            ?: service.materials.first()
        val colorOption = service.colorModes.firstOrNull { it.label == config.selectedColorMode }
            ?: service.colorModes.first()

        val sideFactor = if (service.supportsDoubleSided && config.isDoubleSided) {
            service.doubleSidedMultiplier
        } else {
            1.0
        }

        val unitPrice = ((service.baseUnitPrice *
            sizeMultiplier *
            colorOption.priceMultiplier *
            sideFactor) + materialOption.priceDeltaPerUnit).coerceAtLeast(1.0)

        val safeQty = config.quantity.coerceAtLeast(service.minQuantity)
        val rawPrintSubtotal = unitPrice * safeQty

        val bulkDiscountPercent = when {
            safeQty >= 1000 -> 18
            safeQty >= 500 -> 14
            safeQty >= 200 -> 10
            safeQty >= 100 -> 7
            safeQty >= 50 -> 5
            else -> 0
        }
        val bulkDiscountAmount = rawPrintSubtotal * (bulkDiscountPercent / 100.0)

        val finishingTotal = service.finishingOptions
            .filter { it.id in config.selectedFinishingIds }
            .sumOf { option ->
                if (option.isFlatJobFee) option.flatOrPerUnitCost
                else option.flatOrPerUnitCost * safeQty
            }

        val designFee = if (config.artworkDesignNeeded) DESIGN_ASSIST_FEE else 0.0

        val subtotalAfterDiscount = (rawPrintSubtotal - bulkDiscountAmount) + finishingTotal + designFee
        val expressFee = if (config.expressRush) subtotalAfterDiscount * EXPRESS_MULTIPLIER else 0.0
        val totalEstimate = (subtotalAfterDiscount + expressFee).coerceAtLeast(10.0)

        val minRange = (totalEstimate * 0.95).roundToInt().toDouble()
        val maxRange = (totalEstimate * 1.08).roundToInt().toDouble()

        return QuoteBreakdown(
            unitEffectivePrice = unitPrice,
            printSubtotal = rawPrintSubtotal,
            finishingTotal = finishingTotal,
            designFee = designFee,
            bulkDiscountPercent = bulkDiscountPercent,
            bulkDiscountAmount = bulkDiscountAmount,
            expressRushFee = expressFee,
            totalEstimate = totalEstimate,
            estimatedMinTotal = minRange,
            estimatedMaxTotal = maxRange
        )
    }

    fun formatInr(amount: Double): String {
        val rounded = amount.roundToInt()
        val str = rounded.toString()
        if (str.length <= 3) return "₹$str"
        val lastThree = str.takeLast(3)
        val rest = str.dropLast(3)
        val formattedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        return "₹$formattedRest,$lastThree"
    }

    fun formatSingleOrderMessage(
        service: PrintService,
        config: OrderConfigState,
        breakdown: QuoteBreakdown
    ): String = buildString {
        appendLine("Hello ${ShopInfo.BUSINESS_NAME} (${ShopInfo.APP_TITLE})!")
        appendLine("Namaste ${ShopInfo.RESPECT_NAME} & Team,")
        appendLine("I would like to request this print order / quote:")
        appendLine()
        appendLine("• Service: ${service.name}")
        appendLine("• Category: ${service.category.title}")
        val sizeLabel = if (config.useCustomSize) {
            "Custom: ${config.customWidthText.ifBlank { "?" }} × ${config.customHeightText.ifBlank { "?" }} ${config.customSizeUnit.symbol}"
        } else {
            config.selectedSize
        }
        if (sizeLabel.isNotBlank()) appendLine("• Size: $sizeLabel")
        if (config.selectedMaterial.isNotBlank()) appendLine("• Material / GSM: ${config.selectedMaterial}")
        if (config.selectedColorMode.isNotBlank()) appendLine("• Color Mode: ${config.selectedColorMode}")
        if (service.supportsDoubleSided) {
            appendLine("• Sides: ${if (config.isDoubleSided) "Double-Sided" else "Single-Sided"}")
        }
        appendLine("• Quantity: ${config.quantity} ${service.unitLabel}(s)")
        val chosenFinishing = service.finishingOptions
            .filter { it.id in config.selectedFinishingIds }
            .joinToString(", ") { it.label }
        if (chosenFinishing.isNotBlank()) {
            appendLine("• Finishing: $chosenFinishing")
        }
        if (config.uploadedFile != null) {
            appendLine("• Attached File: ${config.uploadedFile.displayName} (I will send it in this chat)")
        }
        if (config.artworkDesignNeeded) {
            appendLine("• Artwork / Design Needed: Yes (+${formatInr(DESIGN_ASSIST_FEE)} est.)")
        }
        if (config.designNotes.isNotBlank()) {
            appendLine("• Notes / Brief: ${config.designNotes.trim()}")
        }
        if (config.expressRush) {
            appendLine("• Priority: Express Same-Day Rush")
        }
        appendLine("• Fulfillment: ${config.fulfillmentMode.label}")
        if (config.customerName.isNotBlank()) {
            appendLine("• Customer: ${config.customerName.trim()}")
        }
        appendLine()
        if (breakdown.bulkDiscountPercent > 0) {
            appendLine("Bulk Discount Applied: ${breakdown.bulkDiscountPercent}% (-${formatInr(breakdown.bulkDiscountAmount)})")
        }
        appendLine("Estimated Total: ${formatInr(breakdown.totalEstimate)} (Range: ${formatInr(breakdown.estimatedMinTotal)} – ${formatInr(breakdown.estimatedMaxTotal)})")
        appendLine()
        append("Please confirm final price and turnaround time. Thank you!")
    }

    fun formatCartOrderMessage(
        items: List<QuoteCartItem>,
        customerName: String,
        fulfillmentLabel: String
    ): String = buildString {
        appendLine("Hello ${ShopInfo.BUSINESS_NAME} (${ShopInfo.APP_TITLE})!")
        appendLine("Namaste ${ShopInfo.RESPECT_NAME} & Team,")
        appendLine("Please confirm the following combined print order (${items.size} items):")
        appendLine()
        items.forEachIndexed { index, item ->
            appendLine("${index + 1}. ${item.serviceName} — Qty: ${item.quantity} ${item.unitLabel}(s)")
            appendLine("   Specs: ${item.summarySpec}")
            if (item.attachedFileName != null) {
                appendLine("   File: ${item.attachedFileName}")
            }
            if (item.designNeeded) appendLine("   Design Help: Requested")
            if (item.expressRush) appendLine("   Priority: Express Same-Day")
            appendLine("   Est.: ${formatInr(item.estimatedTotal)}")
        }
        appendLine()
        val grandTotal = items.sumOf { it.estimatedTotal }
        appendLine("Estimated Combined Total: ${formatInr(grandTotal)}")
        appendLine("Fulfillment: $fulfillmentLabel")
        if (customerName.isNotBlank()) appendLine("Customer: ${customerName.trim()}")
        appendLine()
        append("I will share attached files here shortly. Thank you!")
    }
}
