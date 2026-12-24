package com.example.ui.state

import androidx.lifecycle.ViewModel
import com.example.data.PrintCatalogRepository
import com.example.data.QuoteEngine
import com.example.model.AppTab
import com.example.model.CustomSizeUnit
import com.example.model.FulfillmentMode
import com.example.model.OrderConfigState
import com.example.model.PrintCategory
import com.example.model.PrintService
import com.example.model.QuoteBreakdown
import com.example.model.QuoteCartItem
import com.example.model.UploadedFileInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class PrintShopUiState(
    val activeTab: AppTab = AppTab.HOME,
    val searchQuery: String = "",
    val selectedCatalogCategory: PrintCategory? = null,
    val orderConfig: OrderConfigState = defaultOrderConfig(),
    val quoteCart: List<QuoteCartItem> = emptyList(),
    val isCartSheetVisible: Boolean = false
) {
    val activeService: PrintService
        get() = PrintCatalogRepository.getServiceById(orderConfig.selectedServiceId)

    val filteredCatalogServices: List<PrintService>
        get() = PrintCatalogRepository.searchServices(searchQuery, selectedCatalogCategory)

    val quoteBreakdown: QuoteBreakdown
        get() = QuoteEngine.calculate(activeService, orderConfig)

    val cartEstimatedTotal: Double
        get() = quoteCart.sumOf { it.estimatedTotal }

    companion object {
        fun defaultOrderConfig(): OrderConfigState {
            val initial = PrintCatalogRepository.allServices.first()
            return OrderConfigState(
                selectedCategoryFilter = null,
                selectedServiceId = initial.id,
                selectedSize = initial.sizes.first().label,
                selectedMaterial = initial.materials.first().label,
                selectedColorMode = initial.colorModes.first().label,
                isDoubleSided = false,
                quantity = initial.defaultQuantity
            )
        }
    }
}

class PrintShopViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PrintShopUiState())
    val uiState: StateFlow<PrintShopUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openCatalogCategory(category: PrintCategory?) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.CATALOG,
                selectedCatalogCategory = category,
                searchQuery = ""
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCatalogCategory(category: PrintCategory?) {
        _uiState.update { it.copy(selectedCatalogCategory = category) }
    }

    fun startOrderForService(service: PrintService) {
        _uiState.update { state ->
            state.copy(
                activeTab = AppTab.ORDER,
                orderConfig = state.orderConfig.copy(
                    selectedCategoryFilter = service.category,
                    selectedServiceId = service.id,
                    selectedSize = service.sizes.first().label,
                    selectedMaterial = service.materials.first().label,
                    selectedColorMode = service.colorModes.first().label,
                    isDoubleSided = false,
                    quantity = service.defaultQuantity,
                    selectedFinishingIds = emptySet()
                )
            )
        }
    }

    fun selectOrderCategoryFilter(category: PrintCategory?) {
        _uiState.update { state ->
            val currentService = PrintCatalogRepository.getServiceById(state.orderConfig.selectedServiceId)
            val updatedConfig = if (category != null && currentService.category != category) {
                val firstInCategory = PrintCatalogRepository.getServicesForCategory(category).first()
                state.orderConfig.copy(
                    selectedCategoryFilter = category,
                    selectedServiceId = firstInCategory.id,
                    selectedSize = firstInCategory.sizes.first().label,
                    selectedMaterial = firstInCategory.materials.first().label,
                    selectedColorMode = firstInCategory.colorModes.first().label,
                    isDoubleSided = false,
                    quantity = firstInCategory.defaultQuantity,
                    selectedFinishingIds = emptySet()
                )
            } else {
                state.orderConfig.copy(selectedCategoryFilter = category)
            }
            state.copy(orderConfig = updatedConfig)
        }
    }

    fun selectOrderService(service: PrintService) {
        _uiState.update { state ->
            state.copy(
                orderConfig = state.orderConfig.copy(
                    selectedServiceId = service.id,
                    selectedSize = service.sizes.first().label,
                    selectedMaterial = service.materials.first().label,
                    selectedColorMode = service.colorModes.first().label,
                    isDoubleSided = false,
                    quantity = service.defaultQuantity,
                    selectedFinishingIds = emptySet()
                )
            )
        }
    }

    fun selectSize(size: String) {
        _uiState.update {
            it.copy(
                orderConfig = it.orderConfig.copy(
                    selectedSize = size,
                    useCustomSize = false
                )
            )
        }
    }

    fun setUseCustomSize(enabled: Boolean) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(useCustomSize = enabled)) }
    }

    fun updateCustomWidth(value: String) {
        val clean = value.filter { it.isDigit() || it == '.' }.take(7)
        _uiState.update {
            it.copy(orderConfig = it.orderConfig.copy(customWidthText = clean, useCustomSize = true))
        }
    }

    fun updateCustomHeight(value: String) {
        val clean = value.filter { it.isDigit() || it == '.' }.take(7)
        _uiState.update {
            it.copy(orderConfig = it.orderConfig.copy(customHeightText = clean, useCustomSize = true))
        }
    }

    fun setCustomSizeUnit(unit: CustomSizeUnit) {
        _uiState.update {
            it.copy(orderConfig = it.orderConfig.copy(customSizeUnit = unit, useCustomSize = true))
        }
    }

    fun applyCustomSizeFromEditor(widthText: String, heightText: String, unit: CustomSizeUnit) {
        _uiState.update {
            it.copy(
                orderConfig = it.orderConfig.copy(
                    useCustomSize = true,
                    customWidthText = widthText,
                    customHeightText = heightText,
                    customSizeUnit = unit
                )
            )
        }
    }

    fun selectMaterial(material: String) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(selectedMaterial = material)) }
    }

    fun selectColorMode(colorMode: String) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(selectedColorMode = colorMode)) }
    }

    fun setDoubleSided(doubleSided: Boolean) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(isDoubleSided = doubleSided)) }
    }

    fun updateQuantity(quantity: Int) {
        _uiState.update { state ->
            val minQty = state.activeService.minQuantity
            val safe = quantity.coerceIn(minQty, 50_000)
            state.copy(orderConfig = state.orderConfig.copy(quantity = safe))
        }
    }

    fun incrementQuantity(delta: Int) {
        val current = _uiState.value.orderConfig.quantity
        updateQuantity(current + delta)
    }

    fun toggleFinishing(finishingId: String) {
        _uiState.update { state ->
            val current = state.orderConfig.selectedFinishingIds
            val updated = if (finishingId in current) current - finishingId else current + finishingId
            state.copy(orderConfig = state.orderConfig.copy(selectedFinishingIds = updated))
        }
    }

    fun setArtworkDesignNeeded(needed: Boolean) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(artworkDesignNeeded = needed)) }
    }

    fun updateDesignNotes(notes: String) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(designNotes = notes)) }
    }

    fun setExpressRush(rush: Boolean) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(expressRush = rush)) }
    }

    fun updateCustomerName(name: String) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(customerName = name)) }
    }

    fun setFulfillmentMode(mode: FulfillmentMode) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(fulfillmentMode = mode)) }
    }

    fun setUploadedFile(fileInfo: UploadedFileInfo?) {
        _uiState.update { it.copy(orderConfig = it.orderConfig.copy(uploadedFile = fileInfo)) }
    }

    fun addCurrentOrderToCart() {
        _uiState.update { state ->
            val service = state.activeService
            val config = state.orderConfig
            val breakdown = QuoteEngine.calculate(service, config)
            val finishingNames = service.finishingOptions
                .filter { it.id in config.selectedFinishingIds }
                .joinToString(", ") { it.label }
            val parts = buildList {
                if (config.useCustomSize) {
                    add("Custom ${config.customWidthText}×${config.customHeightText} ${config.customSizeUnit.symbol}")
                } else if (config.selectedSize.isNotBlank()) {
                    add(config.selectedSize)
                }
                if (config.selectedMaterial.isNotBlank()) add(config.selectedMaterial)
                if (config.selectedColorMode.isNotBlank()) add(config.selectedColorMode)
                if (service.supportsDoubleSided) add(if (config.isDoubleSided) "Double-Sided" else "Single-Sided")
                if (finishingNames.isNotBlank()) add(finishingNames)
            }
            val item = QuoteCartItem(
                id = UUID.randomUUID().toString(),
                serviceName = service.name,
                categoryTitle = service.category.shortTitle,
                summarySpec = parts.joinToString(" • "),
                quantity = config.quantity,
                unitLabel = service.unitLabel,
                attachedFileName = config.uploadedFile?.displayName,
                designNeeded = config.artworkDesignNeeded,
                expressRush = config.expressRush,
                estimatedTotal = breakdown.totalEstimate
            )
            state.copy(quoteCart = state.quoteCart + item)
        }
    }

    fun removeCartItem(itemId: String) {
        _uiState.update { state ->
            state.copy(quoteCart = state.quoteCart.filterNot { it.id == itemId })
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(quoteCart = emptyList()) }
    }

    fun setCartSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(isCartSheetVisible = visible) }
    }
}
