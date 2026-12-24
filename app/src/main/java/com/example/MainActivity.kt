package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.QuoteEngine
import com.example.model.AppTab
import com.example.model.ShopInfo
import com.example.ui.components.BrandDotMark
import com.example.ui.components.BrandGradientTitle
import com.example.ui.components.QuoteCartSheet
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ChaddaAiScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderBuilderScreen
import com.example.ui.state.ChaddaAiViewModel
import com.example.ui.state.PrintShopViewModel
import com.example.ui.theme.CrispCanvas
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElectricCyanSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrintToChaddaTheme
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.VibrantMagenta
import com.example.util.IntentHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrintToChaddaTheme {
                PrintToChaddaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintToChaddaApp(
    viewModel: PrintShopViewModel = viewModel(),
    aiViewModel: ChaddaAiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showQrDialog by remember { mutableStateOf(false) }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val handleCopyAppLink: () -> Unit = {
        IntentHelper.copyToClipboard(context, "Print to Chadda Link", ShopInfo.APP_SHARE_URL)
        showMessage("App link copied to clipboard")
    }

    val handleShareAppLink: () -> Unit = {
        if (!IntentHelper.shareAppLink(context)) {
            showMessage("Unable to open share sheet on this device.")
        }
    }

    // Back handler returns from secondary tabs to Home
    BackHandler(enabled = state.activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val handleCall: () -> Unit = {
        if (!IntentHelper.dialShop(context)) {
            showMessage("Unable to open phone dialer on this device.")
        }
    }

    val handleQuickWhatsApp: () -> Unit = {
        val msg = "Hello ${ShopInfo.BUSINESS_NAME} (${ShopInfo.APP_TITLE})! Namaste ${ShopInfo.RESPECT_NAME} & Team, I would like to inquire about printing services."
        if (!IntentHelper.openWhatsApp(context, msg)) {
            showMessage("Unable to open WhatsApp link on this device.")
        }
    }

    val handleDirections: () -> Unit = {
        if (!IntentHelper.openDirections(context)) {
            showMessage("Unable to open Maps directions on this device.")
        }
    }

    val handleOrderWhatsApp: () -> Unit = {
        val msg = QuoteEngine.formatSingleOrderMessage(
            service = state.activeService,
            config = state.orderConfig,
            breakdown = state.quoteBreakdown
        )
        val attached = state.orderConfig.uploadedFile
        val ok = if (attached != null) {
            IntentHelper.shareFileAndQuote(context, attached, msg)
        } else {
            IntentHelper.openWhatsApp(context, msg)
        }
        if (!ok) {
            showMessage("Unable to open WhatsApp link on this device.")
        }
    }

    val handleSendFileWhatsApp: () -> Unit = {
        val attached = state.orderConfig.uploadedFile
        val msg = QuoteEngine.formatSingleOrderMessage(
            service = state.activeService,
            config = state.orderConfig,
            breakdown = state.quoteBreakdown
        )
        if (attached != null) {
            if (!IntentHelper.shareFileAndQuote(context, attached, msg)) {
                showMessage("Unable to share photo on this device.")
            }
        } else {
            handleOrderWhatsApp()
        }
    }

    val handleCopyQuote: () -> Unit = {
        val msg = QuoteEngine.formatSingleOrderMessage(
            service = state.activeService,
            config = state.orderConfig,
            breakdown = state.quoteBreakdown
        )
        IntentHelper.copyToClipboard(context, "Print to Chadda Quote", msg)
        showMessage("Quote summary copied to clipboard")
    }

    val handleSendCartWhatsApp: () -> Unit = {
        val msg = QuoteEngine.formatCartOrderMessage(
            items = state.quoteCart,
            customerName = state.orderConfig.customerName,
            fulfillmentLabel = state.orderConfig.fulfillmentMode.label
        )
        if (!IntentHelper.openWhatsApp(context, msg)) {
            showMessage("Unable to open WhatsApp link on this device.")
        }
    }

    val handleCopyCartQuote: () -> Unit = {
        val msg = QuoteEngine.formatCartOrderMessage(
            items = state.quoteCart,
            customerName = state.orderConfig.customerName,
            fulfillmentLabel = state.orderConfig.fulfillmentMode.label
        )
        IntentHelper.copyToClipboard(context, "Print to Chadda Combined Quote", msg)
        showMessage("Combined quote copied to clipboard")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CrispCanvas,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceWhite,
                        titleContentColor = DeepNavy
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandDotMark()
                            Spacer(modifier = Modifier.width(8.dp))
                            BrandGradientTitle(
                                text = ShopInfo.APP_TITLE,
                                fontSize = 22.sp
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showQrDialog = true },
                            modifier = Modifier.testTag("top_bar_qr_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode2,
                                contentDescription = "Show app QR code",
                                tint = DeepNavy
                            )
                        }
                        IconButton(
                            onClick = { viewModel.setCartSheetVisible(true) },
                            modifier = Modifier.testTag("top_bar_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (state.quoteCart.isNotEmpty()) {
                                        Badge(
                                            containerColor = VibrantMagenta,
                                            contentColor = SurfaceWhite
                                        ) {
                                            Text(state.quoteCart.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingBag,
                                    contentDescription = "Open quote list",
                                    tint = DeepNavy
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 4.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyanDark,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = ElectricCyanSoft,
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = { Text(tabLabel(tab)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyanDark,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = ElectricCyanSoft,
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText
                                )
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = state.activeTab,
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                onOpenCatalog = { category -> viewModel.openCatalogCategory(category) },
                                onOpenOrderBuilder = { viewModel.selectTab(AppTab.ORDER) },
                                onStartOrderForService = { service -> viewModel.startOrderForService(service) },
                                onCallClick = handleCall,
                                onWhatsAppClick = handleQuickWhatsApp,
                                onDirectionsClick = handleDirections
                            )
                            AppTab.CATALOG -> CatalogScreen(
                                searchQuery = state.searchQuery,
                                selectedCategory = state.selectedCatalogCategory,
                                services = state.filteredCatalogServices,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCatalogCategory,
                                onConfigureService = { service -> viewModel.startOrderForService(service) }
                            )
                            AppTab.ORDER -> OrderBuilderScreen(
                                orderConfig = state.orderConfig,
                                activeService = state.activeService,
                                breakdown = state.quoteBreakdown,
                                onSelectCategoryFilter = viewModel::selectOrderCategoryFilter,
                                onSelectService = viewModel::selectOrderService,
                                onSelectSize = viewModel::selectSize,
                                onSetUseCustomSize = viewModel::setUseCustomSize,
                                onUpdateCustomWidth = viewModel::updateCustomWidth,
                                onUpdateCustomHeight = viewModel::updateCustomHeight,
                                onSetCustomSizeUnit = viewModel::setCustomSizeUnit,
                                onApplyCustomSizeFromEditor = viewModel::applyCustomSizeFromEditor,
                                onSelectMaterial = viewModel::selectMaterial,
                                onSelectColorMode = viewModel::selectColorMode,
                                onSetDoubleSided = viewModel::setDoubleSided,
                                onUpdateQuantity = viewModel::updateQuantity,
                                onIncrementQuantity = viewModel::incrementQuantity,
                                onToggleFinishing = viewModel::toggleFinishing,
                                onSetArtworkDesignNeeded = viewModel::setArtworkDesignNeeded,
                                onUpdateDesignNotes = viewModel::updateDesignNotes,
                                onSetExpressRush = viewModel::setExpressRush,
                                onUpdateCustomerName = viewModel::updateCustomerName,
                                onSetFulfillmentMode = viewModel::setFulfillmentMode,
                                onSetUploadedFile = viewModel::setUploadedFile,
                                onAddToCart = {
                                    viewModel.addCurrentOrderToCart()
                                    showMessage("Added to your quote list")
                                },
                                onCopyQuote = handleCopyQuote,
                                onOrderWhatsApp = handleOrderWhatsApp,
                                onSendFileWhatsApp = handleSendFileWhatsApp,
                                onCallClick = handleCall
                            )
                            AppTab.ABOUT -> AboutScreen(
                                onCallClick = handleCall,
                                onWhatsAppClick = handleQuickWhatsApp,
                                onDirectionsClick = handleDirections,
                                onCopyAppLink = handleCopyAppLink,
                                onShareAppLink = handleShareAppLink,
                                onOpenCatalogCategory = { category -> viewModel.openCatalogCategory(category) }
                            )
                            AppTab.CHADDA_AI -> ChaddaAiScreen(
                                uiState = aiState,
                                onInputChange = aiViewModel::updateInput,
                                onSendMessage = aiViewModel::sendMessage,
                                onClearChat = aiViewModel::clearChat,
                                onOpenQuoteBuilder = { viewModel.selectTab(AppTab.ORDER) },
                                onCallClick = handleCall,
                                onWhatsAppClick = handleQuickWhatsApp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Scan to Open Print to Chadda",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepNavy
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, ElectricCyanSoft)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_qr_code),
                            contentDescription = "Scannable QR code for Print to Chadda",
                            modifier = Modifier
                                .size(220.dp)
                                .padding(6.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ShopInfo.APP_SHARE_URL,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText,
                        textAlign = TextAlign.Center
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { handleCopyAppLink() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Copy Link", color = ElectricCyanDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showQrDialog = false
                        handleShareAppLink()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy,
                        contentColor = SurfaceWhite
                    )
                ) {
                    Text("Share")
                }
            }
        )
    }

    if (state.isCartSheetVisible) {
        QuoteCartSheet(
            items = state.quoteCart,
            estimatedTotal = state.cartEstimatedTotal,
            onDismiss = { viewModel.setCartSheetVisible(false) },
            onRemoveItem = viewModel::removeCartItem,
            onClearAll = viewModel::clearCart,
            onCopyCartQuote = handleCopyCartQuote,
            onSendCartWhatsApp = handleSendCartWhatsApp
        )
    }
}

private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.HOME -> "Home"
    AppTab.CATALOG -> "Catalog"
    AppTab.ORDER -> "Quote"
    AppTab.ABOUT -> "About"
    AppTab.CHADDA_AI -> "Chadda AI"
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.CATALOG -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
    AppTab.ORDER -> if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
    AppTab.ABOUT -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
    AppTab.CHADDA_AI -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
}
