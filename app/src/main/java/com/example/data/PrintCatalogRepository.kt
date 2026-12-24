package com.example.data

import com.example.model.FinishingOption
import com.example.model.OptionItem
import com.example.model.PrintCategory
import com.example.model.PrintService

object PrintCatalogRepository {

    val allServices: List<PrintService> = listOf(
        // 1. Photostat & Everyday Document Printing
        PrintService(
            id = "bw_color_photostat",
            category = PrintCategory.PHOTOSTAT_DOCS,
            name = "B&W & Color Photostat / Photocopy",
            description = "Crisp high-speed photocopies in A4, A3, Legal & Ledger sizes with automatic sorting.",
            unitLabel = "page",
            baseUnitPrice = 2.0,
            minQuantity = 1,
            defaultQuantity = 20,
            quickQuantities = listOf(10, 50, 100, 500),
            supportsDoubleSided = true,
            doubleSidedMultiplier = 1.6,
            sizes = listOf(
                OptionItem("A4 (8.3 × 11.7\")", priceMultiplier = 1.0),
                OptionItem("Legal (8.5 × 14\")", priceMultiplier = 1.25),
                OptionItem("A3 (11.7 × 16.5\")", priceMultiplier = 2.1),
                OptionItem("Ledger (11 × 17\")", priceMultiplier = 2.2)
            ),
            materials = listOf(
                OptionItem("75 GSM Daily Bond", priceDeltaPerUnit = 0.0),
                OptionItem("80 GSM Bright Copy", priceDeltaPerUnit = 0.5),
                OptionItem("100 GSM Executive", priceDeltaPerUnit = 2.0),
                OptionItem("120 GSM Heavy Sheet", priceDeltaPerUnit = 3.5)
            ),
            colorModes = listOf(
                OptionItem("Black & White", priceMultiplier = 1.0),
                OptionItem("Full Color", priceMultiplier = 4.5)
            ),
            finishingOptions = listOf(
                FinishingOption("staple", "Corner Stapling / Collate", 5.0, isFlatJobFee = true),
                FinishingOption("spiral", "Spiral Binding", 35.0, isFlatJobFee = true),
                FinishingOption("pouch_lam", "Pouch Lamination (per sheet)", 20.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "Instant / 15 min",
            isPopular = true,
            searchKeywords = "photostat photocopy xerox a4 a3 legal ledger bw color copy"
        ),
        PrintService(
            id = "laser_inkjet_docs",
            category = PrintCategory.PHOTOSTAT_DOCS,
            name = "Laser & Inkjet Document Printing",
            description = "PDF, Word, PPT, single/double-sided office handouts, thesis & project booklets.",
            unitLabel = "page",
            baseUnitPrice = 3.0,
            minQuantity = 1,
            defaultQuantity = 30,
            quickQuantities = listOf(10, 30, 100, 300),
            supportsDoubleSided = true,
            doubleSidedMultiplier = 1.7,
            sizes = listOf(
                OptionItem("A4 Standard", priceMultiplier = 1.0),
                OptionItem("Legal", priceMultiplier = 1.2),
                OptionItem("A3 Presentation", priceMultiplier = 2.2),
                OptionItem("A5 Booklet", priceMultiplier = 0.85)
            ),
            materials = listOf(
                OptionItem("75 GSM Standard", priceDeltaPerUnit = 0.0),
                OptionItem("100 GSM Bond / Thesis", priceDeltaPerUnit = 2.5),
                OptionItem("130 GSM Gloss / Matte", priceDeltaPerUnit = 5.0),
                OptionItem("170 GSM Art Paper", priceDeltaPerUnit = 8.0)
            ),
            colorModes = listOf(
                OptionItem("Laser B&W", priceMultiplier = 1.0),
                OptionItem("Color Inkjet / Laser", priceMultiplier = 4.0)
            ),
            finishingOptions = listOf(
                FinishingOption("spiral_bind", "Spiral Binding", 35.0, isFlatJobFee = true),
                FinishingOption("wiro_bind", "Wiro Metal Binding", 60.0, isFlatJobFee = true),
                FinishingOption("hard_bind", "Golden Embossed Hardbound", 220.0, isFlatJobFee = true),
                FinishingOption("thermal_lam", "Cover Thermal Lamination", 30.0, isFlatJobFee = true)
            ),
            turnaroundLabel = "Same Day",
            isPopular = true,
            searchKeywords = "laser inkjet pdf word ppt thesis project booklet dissertation report print document"
        ),
        PrintService(
            id = "scanning_ocr_archive",
            category = PrintCategory.PHOTOSTAT_DOCS,
            name = "High-Speed Scanning, OCR & Archiving",
            description = "Fast multi-page ADF scanning to searchable PDF, JPEG, email or USB archiving.",
            unitLabel = "page",
            baseUnitPrice = 5.0,
            minQuantity = 1,
            defaultQuantity = 15,
            quickQuantities = listOf(5, 20, 50, 200),
            supportsDoubleSided = true,
            doubleSidedMultiplier = 1.5,
            sizes = listOf(
                OptionItem("A4 / Legal Scan", priceMultiplier = 1.0),
                OptionItem("A3 Flatbed Scan", priceMultiplier = 2.5)
            ),
            materials = listOf(
                OptionItem("300 DPI Standard PDF", priceDeltaPerUnit = 0.0),
                OptionItem("600 DPI Archival HD", priceDeltaPerUnit = 4.0)
            ),
            colorModes = listOf(
                OptionItem("Color / Auto-Crop", priceMultiplier = 1.0),
                OptionItem("OCR Searchable PDF", priceMultiplier = 1.4)
            ),
            finishingOptions = listOf(
                FinishingOption("pdf_merge", "Merge & Name Bookmarks", 40.0, isFlatJobFee = true),
                FinishingOption("usb_copy", "Copy to USB / Cloud Share", 20.0, isFlatJobFee = true)
            ),
            turnaroundLabel = "15–30 min",
            searchKeywords = "scan scanning ocr digital archive pdf document bulk"
        ),
        PrintService(
            id = "id_pvc_card_print",
            category = PrintCategory.PHOTOSTAT_DOCS,
            name = "Aadhaar, PAN, Voter & Smart PVC Cards",
            description = "High-definition durable waterproof PVC smart card printing & ID card lamination.",
            unitLabel = "card",
            baseUnitPrice = 60.0,
            minQuantity = 1,
            defaultQuantity = 1,
            quickQuantities = listOf(1, 2, 5, 20),
            supportsDoubleSided = true,
            doubleSidedMultiplier = 1.2,
            sizes = listOf(
                OptionItem("CR80 Smart PVC (86 × 54mm)", priceMultiplier = 1.0),
                OptionItem("Pocket Laminated Paper Card", priceMultiplier = 0.5)
            ),
            materials = listOf(
                OptionItem("Rigid Glossy PVC (0.76mm)", priceDeltaPerUnit = 0.0),
                OptionItem("Matte Frosted PVC", priceDeltaPerUnit = 15.0)
            ),
            colorModes = listOf(
                OptionItem("Full Color HD", priceMultiplier = 1.0)
            ),
            finishingOptions = listOf(
                FinishingOption("id_holder", "Clear Card Holder", 15.0, isFlatJobFee = false),
                FinishingOption("pouch_seal", "Heavy Pouch Lamination", 15.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "10 min",
            isPopular = true,
            searchKeywords = "aadhaar pan voter smart id pvc card driving license plastic print"
        ),

        // 2. Photo & Framing Prints
        PrintService(
            id = "passport_visa_photos",
            category = PrintCategory.PHOTO_FRAMING,
            name = "Passport, Visa & Stamp-Size Photos",
            description = "Instant studio-lit passport, US/UK/Schengen visa, and stamp-size photo sheets.",
            unitLabel = "sheet",
            baseUnitPrice = 80.0,
            minQuantity = 1,
            defaultQuantity = 1,
            quickQuantities = listOf(1, 2, 4, 10),
            sizes = listOf(
                OptionItem("Indian Passport (8 pcs)", priceMultiplier = 1.0),
                OptionItem("Visa 2×2\" (6 pcs)", priceMultiplier = 1.25),
                OptionItem("Stamp Size (16 pcs)", priceMultiplier = 0.9),
                OptionItem("Joint Couple Sheet (6 pcs)", priceMultiplier = 1.35)
            ),
            materials = listOf(
                OptionItem("260 GSM RC Glossy", priceDeltaPerUnit = 0.0),
                OptionItem("260 GSM Silk Matte", priceDeltaPerUnit = 10.0)
            ),
            colorModes = listOf(
                OptionItem("Full Color Studio Edit", priceMultiplier = 1.0),
                OptionItem("Bg Cleanup + Soft Copy", priceMultiplier = 1.35)
            ),
            finishingOptions = listOf(
                FinishingOption("digital_copy", "Email / WhatsApp Soft Copy", 20.0, isFlatJobFee = true),
                FinishingOption("cut_pack", "Precision Die-Cut & Sleeve", 10.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "5–10 min",
            isPopular = true,
            searchKeywords = "passport visa stamp photo urgent studio sheet digital"
        ),
        PrintService(
            id = "studio_photo_prints",
            category = PrintCategory.PHOTO_FRAMING,
            name = "Studio Photo Prints",
            description = "Lab-grade vibrant prints from 4×6 up to A3 in Glossy, Matte, Lustre & Metallic.",
            unitLabel = "print",
            baseUnitPrice = 20.0,
            minQuantity = 1,
            defaultQuantity = 10,
            quickQuantities = listOf(1, 5, 10, 25),
            sizes = listOf(
                OptionItem("4×6\" Classic", priceMultiplier = 1.0),
                OptionItem("5×7\" Portrait", priceMultiplier = 1.8),
                OptionItem("6×8\" Album", priceMultiplier = 2.6),
                OptionItem("8×12\" Portrait", priceMultiplier = 4.5),
                OptionItem("A4 Fine Art", priceMultiplier = 4.0),
                OptionItem("A3 Poster Photo", priceMultiplier = 8.0)
            ),
            materials = listOf(
                OptionItem("260 GSM Glossy", priceDeltaPerUnit = 0.0),
                OptionItem("260 GSM Matte", priceDeltaPerUnit = 2.0),
                OptionItem("300 GSM Lustre Pearl", priceDeltaPerUnit = 10.0),
                OptionItem("300 GSM Metallic", priceDeltaPerUnit = 20.0)
            ),
            colorModes = listOf(
                OptionItem("True Color Lab Grade", priceMultiplier = 1.0),
                OptionItem("Classic B&W Silver Tone", priceMultiplier = 1.0)
            ),
            finishingOptions = listOf(
                FinishingOption("white_border", "Classic White Border", 0.0, isFlatJobFee = true),
                FinishingOption("photo_lam", "Anti-Fade Matte Lamination", 25.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "30 min",
            searchKeywords = "photo print 4x6 5x7 6x8 8x12 a4 a3 glossy matte lustre metallic album"
        ),
        PrintService(
            id = "canvas_acrylic_frames",
            category = PrintCategory.PHOTO_FRAMING,
            name = "Photo Frames, Collages & Wall Art",
            description = "Classic wooden/black/gold photo frames, canvas prints, acrylic mounts & polaroid sets.",
            unitLabel = "piece",
            baseUnitPrice = 450.0,
            minQuantity = 1,
            defaultQuantity = 1,
            quickQuantities = listOf(1, 2, 4, 6),
            sizes = listOf(
                OptionItem("8×12\" Desk / Wall Frame", priceMultiplier = 1.0),
                OptionItem("12×18\" Medium Gallery", priceMultiplier = 1.85),
                OptionItem("16×24\" Statement Frame", priceMultiplier = 2.9),
                OptionItem("20×30\" Grand Wall Art", priceMultiplier = 4.2),
                OptionItem("Polaroid Mini Set (12 pcs)", priceMultiplier = 0.45)
            ),
            materials = listOf(
                OptionItem("Framed Matte Print", priceDeltaPerUnit = 0.0),
                OptionItem("380 GSM Artist Canvas", priceDeltaPerUnit = 250.0),
                OptionItem("5mm Crystal Acrylic Mount", priceDeltaPerUnit = 420.0)
            ),
            colorModes = listOf(
                OptionItem("Full Color Archival Ink", priceMultiplier = 1.0),
                OptionItem("Collage Layout Design", priceMultiplier = 1.25)
            ),
            finishingOptions = listOf(
                FinishingOption("wood_frame", "Teak / Black / Gold Frame", 220.0, isFlatJobFee = false),
                FinishingOption("gift_wrap", "Protective Corner Pack", 80.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "Same / Next Day",
            isPopular = true,
            searchKeywords = "canvas acrylic photo collage polaroid frame wall art portrait framing"
        ),

        // 3. Lamination & Binding
        PrintService(
            id = "pouch_thermal_lamination",
            category = PrintCategory.LAMINATION_BINDING,
            name = "Thermal & Pouch Lamination",
            description = "Crystal-clear waterproof lamination for certificates, marksheets, ID cards & A4/A3 sheets.",
            unitLabel = "sheet",
            baseUnitPrice = 20.0,
            minQuantity = 1,
            defaultQuantity = 5,
            quickQuantities = listOf(1, 5, 10, 25),
            sizes = listOf(
                OptionItem("ID / Pocket Card", priceMultiplier = 0.75),
                OptionItem("A4 Document Sheet", priceMultiplier = 1.0),
                OptionItem("Legal Size Sheet", priceMultiplier = 1.3),
                OptionItem("A3 Poster / Certificate", priceMultiplier = 2.2)
            ),
            materials = listOf(
                OptionItem("125 Micron Standard Gloss", priceDeltaPerUnit = 0.0),
                OptionItem("250 Micron Heavy Pouch", priceDeltaPerUnit = 15.0),
                OptionItem("Matte Anti-Glare Thermal", priceDeltaPerUnit = 10.0)
            ),
            colorModes = listOf(
                OptionItem("Crystal Clear Seal", priceMultiplier = 1.0)
            ),
            finishingOptions = listOf(
                FinishingOption("trim_edge", "Rounded Corner Edge Trim", 5.0, isFlatJobFee = false)
            ),
            turnaroundLabel = "10 min",
            searchKeywords = "thermal lamination pouch laminate waterproof certificate marksheet id card"
        ),
        PrintService(
            id = "spiral_wiro_hardbound",
            category = PrintCategory.LAMINATION_BINDING,
            name = "Spiral, Wiro & Hardbound Binding",
            description = "Neat spiral & metal wiro binding for notes/reports, plus golden-embossed thesis hardbinding.",
            unitLabel = "book",
            baseUnitPrice = 40.0,
            minQuantity = 1,
            defaultQuantity = 3,
            quickQuantities = listOf(1, 3, 10, 25),
            sizes = listOf(
                OptionItem("A4 Spiral Binding", priceMultiplier = 1.0),
                OptionItem("Wiro Metal Binding", priceMultiplier = 1.6),
                OptionItem("Hardbound Golden Embossed", priceMultiplier = 5.5),
                OptionItem("A3 Drawing Portfolio Bind", priceMultiplier = 2.3)
            ),
            materials = listOf(
                OptionItem("Clear Sheet + Black Back", priceDeltaPerUnit = 0.0),
                OptionItem("Thick Cardstock Cover", priceDeltaPerUnit = 15.0),
                OptionItem("Rexine / Leatherette Cover", priceDeltaPerUnit = 75.0)
            ),
            colorModes = listOf(
                OptionItem("Standard Clean Finish", priceMultiplier = 1.0),
                OptionItem("Custom Gold Cover Title", priceMultiplier = 1.35)
            ),
            finishingOptions = listOf(
                FinishingOption("index_tabs", "Printed Divider Tabs", 35.0, isFlatJobFee = false),
                FinishingOption("precision_trim", "Hydraulic Edge Trimming", 40.0, isFlatJobFee = true)
            ),
            turnaroundLabel = "15–45 min",
            isPopular = true,
            searchKeywords = "spiral wiro hardbound binding thesis project report book cover"
        )
    )

    fun getServiceById(id: String): PrintService =
        allServices.firstOrNull { it.id == id } ?: allServices.first()

    fun getServicesForCategory(category: PrintCategory?): List<PrintService> =
        if (category == null) allServices else allServices.filter { it.category == category }

    fun searchServices(query: String, category: PrintCategory?): List<PrintService> {
        val base = getServicesForCategory(category)
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return base
        return base.filter { service ->
            service.name.lowercase().contains(trimmed) ||
                service.description.lowercase().contains(trimmed) ||
                service.category.title.lowercase().contains(trimmed) ||
                service.searchKeywords.lowercase().contains(trimmed)
        }
    }

    val popularServices: List<PrintService>
        get() = allServices.filter { it.isPopular }
}
