package com.goodgirl.accounting

import android.content.ClipData
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Switch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Slider
import androidx.compose.material3.OutlinedTextField as Material3OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.goodgirl.accounting.data.AccountingBackupManager
import com.goodgirl.accounting.data.ExchangeRateHistoryRepository
import com.goodgirl.accounting.data.ExchangeRateCorrectionPreview
import com.goodgirl.accounting.data.previewExchangeRateCorrection
import com.goodgirl.accounting.data.applyExchangeRateCorrection
import com.goodgirl.accounting.data.archiveExchangeRate
import com.goodgirl.accounting.data.CashTransactionRepository
import com.goodgirl.accounting.data.CategoryRepository
import com.goodgirl.accounting.data.InvoiceLineDraft
import com.goodgirl.accounting.data.InvoicePdfExporter
import com.goodgirl.accounting.data.InvoiceRepository
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.local.DailySalesDraftEntity
import com.goodgirl.accounting.data.local.DailySalesDraftLineEntity
import com.goodgirl.accounting.data.local.DailySalesDraftExpenseEntity
import com.goodgirl.accounting.data.FinancialReportPdfExporter
import com.goodgirl.accounting.data.DailySalesReportPdfExporter
import com.goodgirl.accounting.data.DailySalesReportPdfRow
import com.goodgirl.accounting.data.GeneralLedgerStatementsPdfExporter
import com.goodgirl.accounting.data.PartyRepository
import com.goodgirl.accounting.data.PartyPaymentRepository
import com.goodgirl.accounting.data.PartyStatementPdfExporter
import com.goodgirl.accounting.data.PartyStatementRules
import com.goodgirl.accounting.data.ProductBarcodeLabelPdfExporter
import com.goodgirl.accounting.data.ProductBarcodeLabelBatchItem
import com.goodgirl.accounting.data.ProductBarcodeRepository
import com.goodgirl.accounting.data.ProductRepository
import com.goodgirl.accounting.data.ProductUnitRepository
import com.goodgirl.accounting.data.StockRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.CategoryEntity
import com.goodgirl.accounting.data.local.PartyEntity
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.ui.BarcodeScannerScreen
import com.goodgirl.accounting.domain.CashTransactionRules
import com.goodgirl.accounting.domain.FinancialReportCalculator
import com.goodgirl.accounting.domain.TrialBalanceCalculator
import com.goodgirl.accounting.domain.CashFlowStatementCalculator
import com.goodgirl.accounting.domain.GeneralLedgerFinancialStatementsCalculator
import com.goodgirl.accounting.domain.InvoicePostingRules
import com.goodgirl.accounting.domain.InvoiceDiscountAllocator
import com.goodgirl.accounting.domain.PartyBalanceCalculator
import com.goodgirl.accounting.domain.ProductInputRules
import com.goodgirl.accounting.domain.ProductSearchRules
import com.goodgirl.accounting.domain.ReportPeriodRules
import com.goodgirl.accounting.domain.StockInputRules
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

internal data class AppPalette(
    val brandBlue: Color,
    val background: Color,
    val cardSurface: Color,
    val softGreen: Color,
    val softRed: Color,
    val softPurple: Color,
    val ink: Color,
    val mutedText: Color,
    val surfaceVariant: Color
)

private val LightPalette = AppPalette(
    brandBlue = Color(0xFF18AFC3),
    background = Color(0xFFEAF6FA),
    cardSurface = Color(0xFFFFFFFF),
    softGreen = Color(0xFF34865A),
    softRed = Color(0xFFC34D5A),
    softPurple = Color(0xFF438DA8),
    ink = Color(0xFF203744),
    mutedText = Color(0xFF607985),
    surfaceVariant = Color(0xFFDCEAF0)
)

private val DarkPalette = AppPalette(
    brandBlue = Color(0xFF36BCE0),
    background = Color(0xFF071F36),
    cardSurface = Color(0xFF0E3554),
    softGreen = Color(0xFF83D3A8),
    softRed = Color(0xFFFF929A),
    softPurple = Color(0xFF72CBE4),
    ink = Color(0xFFEAF7FC),
    mutedText = Color(0xFFB2D6E3),
    surfaceVariant = Color(0xFF164B6C)
)


internal fun appPaletteFor(
    isDark: Boolean,
    @Suppress("UNUSED_PARAMETER") paletteId: String
): AppPalette {
    // The approved visual identity has one coordinated light/dark blue palette.
    return if (isDark) DarkPalette else LightPalette
}


private val homeShortcutOptions = listOf(
    "daily_sales" to "المبيعات اليومية",
    "price_settings" to "تحديد سعر البيع",
    "sales" to "المبيعات والفواتير",
    "purchases" to "المشتريات",
    "products" to "المنتجات والمخزون",
    "parties" to "العملاء والموردون",
    "accounts" to "الحسابات والديون",
    "cash" to "الصندوق والمصروفات",
    "reports" to "التقارير والأرباح",
    "backup" to "النسخ الاحتياطي والاستعادة",
    "general_accounting" to "المحاسبة العامة"
)
private val defaultHomeShortcutIds = homeShortcutOptions.map { it.first }.toSet()

private var activePalette by mutableStateOf(LightPalette)
internal val BrandBlue get() = activePalette.brandBlue
internal val LightGray get() = activePalette.background
internal val CardSurface get() = activePalette.cardSurface
internal val SoftGreen get() = activePalette.softGreen
internal val SoftRed get() = activePalette.softRed
internal val SoftPurple get() = activePalette.softPurple
internal val Ink get() = activePalette.ink
internal val MutedText get() = activePalette.mutedText
private val BrandOnPrimary get() =
    if (activePalette == DarkPalette) Color(0xFF10232C) else Color.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(234, 243, 247)
        window.navigationBarColor = android.graphics.Color.rgb(234, 243, 247)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GoodGirlApp()
            }
        }
    }
}

@Composable
private fun GoodGirlApp() {
    val context = LocalContext.current
    val settingsPreferences = remember(context) {
        context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
    }
    var darkThemeEnabled by remember {
        mutableStateOf(settingsPreferences.getBoolean("dark_theme_enabled", false))
    }
    var fontScale by remember {
        mutableStateOf(normalizeAppFontScale(settingsPreferences.getFloat("font_scale", 1.0f)))
    }
    var visibleShortcutIds by remember {
        mutableStateOf(
            (settingsPreferences.getStringSet("home_shortcuts", null)?.toSet() ?: defaultHomeShortcutIds)
                .intersect(defaultHomeShortcutIds)
        )
    }
    var homeShortcutLabels by remember {
        mutableStateOf(
            homeShortcutOptions.associate { (id, defaultLabel) ->
                id to (settingsPreferences.getString("home_shortcut_label_$id", defaultLabel) ?: defaultLabel)
            }
        )
    }
    val selectedPalette = appPaletteFor(darkThemeEnabled, "ocean")
    SideEffect {
        activePalette = selectedPalette
        (context as? MainActivity)?.window?.let { window ->
            val systemBarColor = selectedPalette.background.toArgb()
            window.statusBarColor = systemBarColor
            window.navigationBarColor = systemBarColor
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                val lightStatusFlag = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                window.decorView.systemUiVisibility = if (darkThemeEnabled) {
                    window.decorView.systemUiVisibility and lightStatusFlag.inv()
                } else {
                    window.decorView.systemUiVisibility or lightStatusFlag
                }
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val lightNavigationFlag = android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                window.decorView.systemUiVisibility = if (darkThemeEnabled) {
                    window.decorView.systemUiVisibility and lightNavigationFlag.inv()
                } else {
                    window.decorView.systemUiVisibility or lightNavigationFlag
                }
            }
        }
    }
    var activePage by remember { mutableStateOf("dashboard") }

    LaunchedEffect(activePage) {
        val targetOrientation = if (activePage == "daily_sales" || activePage == "pos") {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        var hostContext: android.content.Context? = context
        while (hostContext != null && hostContext !is MainActivity) {
            hostContext = (hostContext as? android.content.ContextWrapper)?.baseContext
        }
        (hostContext as? MainActivity)?.let { activity ->
            if (activity.requestedOrientation != targetOrientation) {
                activity.requestedOrientation = targetOrientation
            }
        }
    }
    var showCalculator by remember { mutableStateOf(false) }
    var statementPartyId by remember { mutableStateOf<String?>(null) }
    var statementReturnPage by remember { mutableStateOf("parties") }
    var journalReturnPage by remember { mutableStateOf("journal_book") }
    var salesReturnPage by remember { mutableStateOf("dashboard") }
    var partiesReturnPage by remember { mutableStateOf("dashboard") }
    var productsReturnPage by remember { mutableStateOf("dashboard") }
    var categoriesReturnPage by remember { mutableStateOf("products") }
    var unitsProductId by remember { mutableStateOf<String?>(null) }
    var historyProductId by remember { mutableStateOf<String?>(null) }
    var journalEntryDetailId by remember { mutableStateOf<String?>(null) }
    var accountLedgerId by remember { mutableStateOf<String?>(null) }
    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var showUnsavedChangesDialog by remember { mutableStateOf(false) }
    var pendingNavigationPage by remember { mutableStateOf<String?>(null) }
    val requestNavigation: (String) -> Unit = { destination ->
        if (activePage in setOf(
                "sales", "purchases", "products", "cash", "daily_sales",
                "price_settings", "parties", "categories", "product_units", "settings", "statement", "backup"
            ) && hasUnsavedChanges) {
            pendingNavigationPage = destination
            showUnsavedChangesDialog = true
        } else {
            hasUnsavedChanges = false
            activePage = destination
        }
    }
    val backTargetPage = previousAppPage(
        currentPage = activePage,
        statementReturnPage = statementReturnPage,
        journalReturnPage = journalReturnPage,
        salesReturnPage = salesReturnPage,
        partiesReturnPage = partiesReturnPage,
        productsReturnPage = productsReturnPage,
        categoriesReturnPage = categoriesReturnPage
    )
    val selectedBottomSection = when (activePage) {
        "daily_sales", "pos", "sales", "purchases" -> "daily_sales"
        "products", "categories", "product_units", "stock_history" -> "products"
        "accounts", "parties", "statement", "cash" -> "accounts"
        "reports" -> "reports"
        else -> ""
    }
    BackHandler(enabled = activePage != "dashboard") {
        requestNavigation(backTargetPage)
    }
    val baseDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * fontScale
        )
    ) {
    MaterialTheme(
        colorScheme = if (darkThemeEnabled) {
            darkColorScheme(
                primary = selectedPalette.brandBlue,
                secondary = selectedPalette.softPurple,
                background = selectedPalette.background,
                surface = selectedPalette.cardSurface,
                onPrimary = Color(0xFF10232C),
                onSurface = selectedPalette.ink,
                onBackground = selectedPalette.ink,
                surfaceVariant = selectedPalette.surfaceVariant,
                onSurfaceVariant = selectedPalette.mutedText
            )
        } else {
            lightColorScheme(
                primary = selectedPalette.brandBlue,
                secondary = selectedPalette.softPurple,
                background = selectedPalette.background,
                surface = selectedPalette.cardSurface,
                onPrimary = BrandOnPrimary,
                onSurface = selectedPalette.ink,
                onBackground = selectedPalette.ink,
                surfaceVariant = selectedPalette.surfaceVariant,
                onSurfaceVariant = selectedPalette.mutedText
            )
        }
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = selectedPalette.background) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // Material3 NavigationBar measures taller than 80dp with its label/icon layout.
                        // Keep the active page fully above it so bottom-most buttons remain tappable.
                        .padding(bottom = 112.dp)
                        .testTag("active-page-$activePage")
                ) {
                    when (activePage) {
                "cash" -> CashManagementScreen(
                    onBack = { requestNavigation("dashboard") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "master_data" -> BasicDataManagementScreen(
                    onBack = { requestNavigation("dashboard") },
                    onOpenProducts = {
                        productsReturnPage = "master_data"
                        requestNavigation("products")
                    },
                    onOpenCategories = {
                        categoriesReturnPage = "master_data"
                        requestNavigation("categories")
                    },
                    onOpenParties = {
                        partiesReturnPage = "master_data"
                        requestNavigation("parties")
                    }
                )
                "general_accounting" -> GeneralAccountingHubScreen(
                    onBack = { activePage = "dashboard" },
                    onOpenChart = { activePage = "chart_of_accounts" },
                    onOpenJournal = { activePage = "journal_book" },
                    onOpenPeriodClose = { activePage = "period_close" }
                )
                "period_close" -> PeriodClosingScreen(
                    onBack = { activePage = "general_accounting" }
                )
                "chart_of_accounts" -> ChartOfAccountsScreen(
                    onBack = { activePage = "general_accounting" },
                    onOpenLedger = { id ->
                        accountLedgerId = id
                        activePage = "account_ledger"
                    }
                )
                "account_ledger" -> AccountLedgerScreen(
                    accountId = accountLedgerId.orEmpty(),
                    onBack = { activePage = "chart_of_accounts" },
                    onOpenEntry = { id ->
                        journalEntryDetailId = id
                        journalReturnPage = "account_ledger"
                        activePage = "journal_detail"
                    }
                )
                "journal_book" -> JournalBookScreen(
                    onBack = { activePage = "general_accounting" },
                    onOpenEntry = { id ->
                        journalEntryDetailId = id
                        journalReturnPage = "journal_book"
                        activePage = "journal_detail"
                    }
                )
                "journal_detail" -> JournalEntryDetailScreen(
                    entryId = journalEntryDetailId.orEmpty(),
                    onBack = { activePage = journalReturnPage }
                )
                "reports" -> FinancialReportsScreen(onBack = { activePage = "dashboard" })
                "backup" -> BackupManagementScreen(
                    onBack = { requestNavigation("dashboard") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "settings" -> SettingsScreen(
                    onBack = { requestNavigation("dashboard") },
                    isDarkTheme = darkThemeEnabled,
                    onDarkThemeChanged = { enabled ->
                        settingsPreferences.edit().putBoolean("dark_theme_enabled", enabled).apply()
                        darkThemeEnabled = enabled
                    },
                    fontScale = fontScale,
                    onFontScaleChanged = { scale ->
                        val normalized = normalizeAppFontScale(scale)
                        settingsPreferences.edit().putFloat("font_scale", normalized).apply()
                        fontScale = normalized
                    },
                    visibleShortcutIds = visibleShortcutIds,
                    onVisibleShortcutIdsChanged = { ids ->
                        val normalized = ids.intersect(defaultHomeShortcutIds)
                        settingsPreferences.edit().putStringSet("home_shortcuts", normalized.toMutableSet()).apply()
                        visibleShortcutIds = normalized
                    },
                    homeShortcutLabels = homeShortcutLabels,
                    onHomeShortcutLabelChanged = { id, label ->
                        val safeLabel = sanitizeHomeShortcutLabel(label)
                        settingsPreferences.edit().putString("home_shortcut_label_$id", safeLabel).apply()
                        homeShortcutLabels = homeShortcutLabels + (id to safeLabel)
                    },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "sales" -> InvoiceManagementScreen(
                    kind = "SALE",
                    onBack = { requestNavigation(salesReturnPage) },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "pos", "daily_sales" -> DailySalesScreen(
                    onBack = { requestNavigation("dashboard") },
                    onOpenFullInvoice = {
                        salesReturnPage = "daily_sales"
                        requestNavigation("sales")
                    },
                    onOpenSettings = { requestNavigation("settings") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "price_settings" -> ProductPriceManagementScreen(
                    onBack = { requestNavigation("dashboard") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "purchases" -> InvoiceManagementScreen(
                    kind = "PURCHASE",
                    onBack = { requestNavigation("dashboard") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "products" -> ProductManagementScreen(
                    onBack = { requestNavigation(productsReturnPage) },
                    onManageUnits = { productId ->
                        unitsProductId = productId
                        requestNavigation("product_units")
                    },
                    onManageCategories = {
                        categoriesReturnPage = "products"
                        requestNavigation("categories")
                    },
                    onViewHistory = { productId ->
                        historyProductId = productId
                        requestNavigation("stock_history")
                    },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "categories" -> ProductCategoriesScreen(
                    onBack = { requestNavigation(categoriesReturnPage) },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "product_units" -> ProductUnitsScreen(
                    productId = unitsProductId.orEmpty(),
                    onBack = { requestNavigation("products") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "stock_history" -> StockHistoryScreen(
                    productId = historyProductId.orEmpty(),
                    onBack = { requestNavigation("products") },
                    onHome = { requestNavigation("dashboard") }
                )
                "accounts" -> AccountsAndDebtsScreen(
                    onBack = { activePage = "dashboard" },
                    onManageParties = {
                        partiesReturnPage = "accounts"
                        activePage = "parties"
                    },
                    onOpenStatement = { partyId ->
                        Log.i("GoodGirlPartyStatement", "Opening statement for party=$partyId")
                        statementPartyId = partyId
                        statementReturnPage = "accounts"
                        activePage = "statement"
                    }
                )
                "parties" -> PartyManagementScreen(
                    onBack = { requestNavigation(partiesReturnPage) },
                    onOpenStatement = { partyId ->
                        statementPartyId = partyId
                        statementReturnPage = "parties"
                        // PartyManagementScreen blocks this callback while its form is dirty.
                        // Navigate directly so stale parent dirty-state cannot trap a clean statement tap.
                        hasUnsavedChanges = false
                        activePage = "statement"
                    },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                "statement" -> PartyStatementScreen(
                    partyId = statementPartyId.orEmpty(),
                    onBack = { requestNavigation(statementReturnPage) },
                    onHome = { requestNavigation("dashboard") },
                    onUnsavedChangesChanged = { hasUnsavedChanges = it }
                )
                else -> DashboardScreen(
                    visibleShortcutIds = visibleShortcutIds,
                    homeShortcutLabels = homeShortcutLabels,
                    onOpenMasterData = { requestNavigation("master_data") },
                    onOpenDailySales = { activePage = "daily_sales" },
                    onOpenPriceSettings = { activePage = "price_settings" },
                    onOpenSales = {
                        salesReturnPage = "dashboard"
                        activePage = "sales"
                    },
                    onOpenPurchases = { activePage = "purchases" },
                    onOpenProducts = {
                        productsReturnPage = "dashboard"
                        activePage = "products"
                    },
                    onOpenParties = {
                        partiesReturnPage = "dashboard"
                        activePage = "parties"
                    },
                    onOpenAccounts = { activePage = "accounts" },
                    onOpenCash = { activePage = "cash" },
                    onOpenGeneralAccounting = { activePage = "general_accounting" },
                    onOpenReports = { activePage = "reports" },
                    onOpenBackup = { activePage = "backup" },
                    onOpenSettings = { activePage = "settings" }
                )
                    }
            }
            NavigationBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .testTag("app-bottom-navigation"),
                containerColor = CardSurface,
                contentColor = Ink,
                tonalElevation = 6.dp
            ) {
                if (activePage == "daily_sales" || activePage == "pos") {
                    NavigationBarItem(
                        selected = true,
                        onClick = { requestNavigation("daily_sales") },
                        icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "المبيعات اليومية") },
                        label = { Text("المبيعات اليومية", fontSize = 9.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "products",
                        onClick = { requestNavigation("products") },
                        icon = { Icon(Icons.Filled.Inventory, contentDescription = "المخزون") },
                        label = { Text("المخزون", fontSize = 9.sp) }
                    )
                    NavigationBarItem(
                        selected = activePage == "purchases",
                        onClick = { requestNavigation("purchases") },
                        icon = { Icon(Icons.Filled.BusinessCenter, contentDescription = "المشتريات") },
                        label = { Text("المشتريات", fontSize = 9.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "accounts",
                        onClick = { requestNavigation("accounts") },
                        icon = { Icon(Icons.Filled.AccountBalance, contentDescription = "الحسابات") },
                        label = { Text("الحسابات", fontSize = 9.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "reports",
                        onClick = { requestNavigation("reports") },
                        icon = { Icon(Icons.Filled.TrendingUp, contentDescription = "التقارير") },
                        label = { Text("التقارير", fontSize = 9.sp) }
                    )
                    NavigationBarItem(
                        selected = activePage == "settings",
                        onClick = { requestNavigation("settings") },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "الإعدادات") },
                        label = { Text("الإعدادات", fontSize = 9.sp) }
                    )
                } else {
                    NavigationBarItem(
                        selected = activePage == "dashboard",
                        onClick = { requestNavigation("dashboard") },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "الرئيسية") },
                        label = { Text("الرئيسية", fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "daily_sales",
                        onClick = { requestNavigation("daily_sales") },
                        icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "المبيعات") },
                        label = { Text("المبيعات", fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "products",
                        onClick = { requestNavigation("products") },
                        icon = { Icon(Icons.Filled.Inventory, contentDescription = "المخزون") },
                        label = { Text("المخزون", fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "accounts",
                        onClick = { requestNavigation("accounts") },
                        icon = { Icon(Icons.Filled.AccountBalance, contentDescription = "الحسابات") },
                        label = { Text("الحسابات", fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedBottomSection == "reports",
                        onClick = { requestNavigation("reports") },
                        icon = { Icon(Icons.Filled.TrendingUp, contentDescription = "التقارير") },
                        label = { Text("التقارير", fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = false,
                        enabled = activePage != "dashboard",
                        onClick = { requestNavigation(backTargetPage) },
                        icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع") },
                        label = { Text("رجوع", fontSize = 10.sp) }
                    )
                }
            }
            FloatingActionButton(
                onClick = { showCalculator = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 88.dp)
                    .testTag("calculator-fab"),
                containerColor = BrandBlue,
                contentColor = BrandOnPrimary
            ) {
                Icon(Icons.Filled.Calculate, contentDescription = "الحاسبة")
            }
            if (showCalculator) {
                QuickCalculatorDialog(onDismiss = { showCalculator = false })
            }
            if (showUnsavedChangesDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showUnsavedChangesDialog = false
                        pendingNavigationPage = null
                    },
                    title = { Text("لديك بيانات غير محفوظة") },
                    text = {
                        Text("أدخلت بيانات لم يتم حفظها بعد. هل تريد مغادرة الشاشة دون حفظها؟")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val destination = pendingNavigationPage
                                showUnsavedChangesDialog = false
                                pendingNavigationPage = null
                                hasUnsavedChanges = false
                                if (destination != null) activePage = destination
                            }
                        ) {
                            Text("مغادرة دون حفظ")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showUnsavedChangesDialog = false
                                pendingNavigationPage = null
                            }
                        ) {
                            Text("متابعة التعديل")
                        }
                    }
                )
            }
            }
        }
    }
    }
}

@Composable
private fun QuickCalculatorDialog(onDismiss: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var storedOperand by remember { mutableStateOf<String?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var replaceDisplayOnInput by remember { mutableStateOf(false) }

    fun clearAll() {
        display = "0"
        storedOperand = null
        pendingOperator = null
        replaceDisplayOnInput = false
    }

    fun evaluatePending() {
        val left = storedOperand ?: return
        val operator = pendingOperator ?: return
        try {
            display = com.goodgirl.accounting.domain.SimpleCalculatorRules.evaluate(
                left = left,
                operator = operator,
                right = display
            )
        } catch (_: Exception) {
            display = "خطأ"
        }
        storedOperand = null
        pendingOperator = null
        replaceDisplayOnInput = true
    }

    fun handleKey(key: String) {
        when (key) {
            "C" -> clearAll()
            "⌫" -> {
                display = if (replaceDisplayOnInput || display.length <= 1) {
                    "0"
                } else {
                    display.dropLast(1).ifBlank { "0" }
                }
                replaceDisplayOnInput = false
            }
            "±" -> {
                if (display != "0" && display != "خطأ") {
                    display = if (display.startsWith("-")) display.drop(1) else "-$display"
                }
            }
            "." -> {
                display = when {
                    replaceDisplayOnInput || display == "خطأ" -> "0."
                    display.contains(".") -> display
                    else -> display + "."
                }
                replaceDisplayOnInput = false
            }
            "=" -> evaluatePending()
            "+", "−", "×", "÷" -> {
                if (storedOperand != null && pendingOperator != null && !replaceDisplayOnInput) {
                    evaluatePending()
                }
                if (display != "خطأ") {
                    storedOperand = display
                    pendingOperator = key
                    replaceDisplayOnInput = true
                }
            }
            else -> {
                if (key.length == 1 && key[0].isDigit()) {
                    display = when {
                        replaceDisplayOnInput || display == "خطأ" -> key
                        display == "0" -> key
                        display.length < 16 -> display + key
                        else -> display
                    }
                    replaceDisplayOnInput = false
                }
            }
        }
    }

    val keyRows = listOf(
        listOf("C", "⌫", "±", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الحاسبة السريعة") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("calculator-display"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        display,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        textAlign = TextAlign.End,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        maxLines = 1
                    )
                }
                keyRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { key ->
                            Button(
                                onClick = { handleKey(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("calculator-key-$key"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Text(key, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (row.size == 3) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

/**
 * Resolves a predictable parent destination for the global back control and
 * Android system back. Return destinations are retained for detail flows.
 */
internal fun previousAppPage(
    currentPage: String,
    statementReturnPage: String = "parties",
    journalReturnPage: String = "journal_book",
    salesReturnPage: String = "dashboard",
    partiesReturnPage: String = "dashboard",
    productsReturnPage: String = "dashboard",
    categoriesReturnPage: String = "products"
): String = when (currentPage) {
    "chart_of_accounts", "journal_book", "period_close" -> "general_accounting"
    "account_ledger" -> "chart_of_accounts"
    "journal_detail" -> journalReturnPage
    "categories" -> categoriesReturnPage
    "products" -> productsReturnPage
    "product_units", "stock_history" -> "products"
    "statement" -> statementReturnPage
    "sales" -> salesReturnPage
    "parties" -> partiesReturnPage
    "dashboard" -> "dashboard"
    else -> "dashboard"
}

@Composable
private fun DashboardScreen(
    onOpenMasterData: () -> Unit,
    onOpenDailySales: () -> Unit,
    onOpenPriceSettings: () -> Unit,
    onOpenSales: () -> Unit,
    onOpenPurchases: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenParties: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenCash: () -> Unit,
    onOpenGeneralAccounting: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenSettings: () -> Unit,
    visibleShortcutIds: Set<String>,
    homeShortcutLabels: Map<String, String>
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val invoices by database.invoiceDao().observeAll().collectAsState(initial = emptyList())
    val ledgerEntries by database.ledgerDao().observeAll().collectAsState(initial = emptyList())
    val customers by database.partyDao().observeByKind("CUSTOMER").collectAsState(initial = emptyList())
    val suppliers by database.partyDao().observeByKind("SUPPLIER").collectAsState(initial = emptyList())

    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val tomorrowStart = remember(todayStart) {
        Calendar.getInstance().apply {
            timeInMillis = todayStart
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
    }
    val todaySales = remember(invoices, todayStart, tomorrowStart) {
        invoices.filter {
            it.status == "POSTED" && it.kind == "SALE" && it.issuedAt >= todayStart && it.issuedAt < tomorrowStart
        }.groupBy { it.currencyCode }.mapValues { (_, rows) ->
            rows.fold(BigDecimal.ZERO) { total, invoice -> total.add(invoice.total.toBigDecimal()) }
        }
    }
    val todayReceipts = remember(ledgerEntries, todayStart, tomorrowStart) {
        ledgerEntries.filter {
            it.entryType == "CASH_IN" && it.occurredAt >= todayStart && it.occurredAt < tomorrowStart
        }.groupBy { it.currencyCode }.mapValues { (_, rows) ->
            rows.fold(BigDecimal.ZERO) { total, entry -> total.add(entry.amount.toBigDecimal()) }
        }
    }
    val customerBalances = remember(customers, ledgerEntries) {
        val totals = mutableMapOf<String, BigDecimal>()
        customers.forEach { party ->
            PartyBalanceCalculator.calculate("CUSTOMER", ledgerEntries.filter { it.partyId == party.id })
                .forEach { (currency, amount) ->
                    totals[currency] = (totals[currency] ?: BigDecimal.ZERO).add(amount)
                }
        }
        totals
    }
    val supplierBalances = remember(suppliers, ledgerEntries) {
        val totals = mutableMapOf<String, BigDecimal>()
        suppliers.forEach { party ->
            PartyBalanceCalculator.calculate("SUPPLIER", ledgerEntries.filter { it.partyId == party.id })
                .forEach { (currency, amount) ->
                    totals[currency] = (totals[currency] ?: BigDecimal.ZERO).add(amount)
                }
        }
        totals
    }
    val postedInvoiceCount = remember(invoices) { invoices.count { it.status == "POSTED" } }
    var dashboardMenuExpanded by remember { mutableStateOf(false) }

    val dashboardTiles = listOf(
        Triple("daily_sales", homeShortcutLabels["daily_sales"].orEmpty().ifBlank { "المبيعات اليومية" }, Icons.Filled.BarChart) to onOpenDailySales,
        Triple("sales", homeShortcutLabels["sales"].orEmpty().ifBlank { "إضافة مبيع" }, Icons.Filled.ShoppingCart) to onOpenSales,
        Triple("products", homeShortcutLabels["products"].orEmpty().ifBlank { "إدارة المخزون" }, Icons.Filled.Inventory) to onOpenProducts,
        Triple("accounts", homeShortcutLabels["accounts"].orEmpty().ifBlank { "قائمة الحسابات" }, Icons.Filled.MenuBook) to onOpenAccounts,
        Triple("reports", homeShortcutLabels["reports"].orEmpty().ifBlank { "التقارير" }, Icons.Filled.TrendingUp) to onOpenReports,
        Triple("settings", "الإعدادات", Icons.Filled.Settings) to onOpenSettings,
        Triple("purchases", homeShortcutLabels["purchases"].orEmpty().ifBlank { "المشتريات" }, Icons.Filled.Receipt) to onOpenPurchases,
        Triple("parties", homeShortcutLabels["parties"].orEmpty().ifBlank { "العملاء والموردون" }, Icons.Filled.People) to onOpenParties,
        Triple("cash", homeShortcutLabels["cash"].orEmpty().ifBlank { "الصندوق والمصروفات" }, Icons.Filled.BusinessCenter) to onOpenCash,
        Triple("general_accounting", homeShortcutLabels["general_accounting"].orEmpty().ifBlank { "المحاسبة العامة" }, Icons.Filled.AccountBalance) to onOpenGeneralAccounting,
        Triple("backup", homeShortcutLabels["backup"].orEmpty().ifBlank { "النسخ الاحتياطي" }, Icons.Filled.Backup) to onOpenBackup,
        Triple("price_settings", homeShortcutLabels["price_settings"].orEmpty().ifBlank { "تحديد سعر البيع" }, Icons.Filled.LocalOffer) to onOpenPriceSettings
    ).filter { (tile, _) -> tile.first == "settings" || tile.first in visibleShortcutIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Good Girl", color = BrandOnPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("نظام إدارة ومحاسبة متكامل", color = BrandOnPrimary, fontSize = 14.sp)
                }
                Box {
                    Icon(
                        Icons.Filled.Menu,
                        contentDescription = "القائمة",
                        tint = BrandOnPrimary,
                        modifier = Modifier.size(28.dp).clickable { dashboardMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = dashboardMenuExpanded,
                        onDismissRequest = { dashboardMenuExpanded = false }
                    ) {
                        listOf(
                            "المبيعات اليومية" to onOpenDailySales,
                            "إضافة مبيع" to onOpenSales,
                            "المشتريات" to onOpenPurchases,
                            "إدارة البيانات الأساسية" to onOpenMasterData,
                            "المنتجات والمخزون" to onOpenProducts,
                            "العملاء والموردون" to onOpenParties,
                            "الحسابات والديون" to onOpenAccounts,
                            "الصندوق والمصروفات" to onOpenCash,
                            "المحاسبة العامة" to onOpenGeneralAccounting,
                            "التقارير" to onOpenReports,
                            "النسخ الاحتياطي" to onOpenBackup,
                            "الإعدادات" to onOpenSettings
                        ).forEach { (label, action) ->
                            DropdownMenuItem(
                                modifier = if (label == "إدارة البيانات الأساسية") {
                                    Modifier.testTag("dashboard-menu-master-data")
                                } else {
                                    Modifier
                                },
                                text = { Text(label) },
                                onClick = {
                                    dashboardMenuExpanded = false
                                    action()
                                }
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard-master-data")
                .clickable(onClick = onOpenMasterData),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Storage, contentDescription = "قاعدة البيانات", tint = BrandBlue, modifier = Modifier.size(36.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("إدارة البيانات الأساسية", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "إدارة المنتجات والتصنيفات ووحدات القياس والعملاء والموردين من مكان واحد",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenBackup,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGreen)
            ) {
                Text("إجراء نسخة احتياطية", maxLines = 1, fontSize = 12.sp)
            }
            Button(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("الإعدادات", maxLines = 1)
            }
        }

        Text("ملخص اليوم", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard("مبيعات اليوم", formatCurrencyTotals(todaySales), "حسب العملة", BrandBlue, Modifier.weight(1f))
            SummaryCard("مقبوضات اليوم", formatCurrencyTotals(todayReceipts), "حركات قبض الصندوق", SoftGreen, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard("أرصدة العملاء", formatCurrencyTotals(customerBalances), "مستحق لنا", SoftRed, Modifier.weight(1f))
            SummaryCard("أرصدة الموردين", formatCurrencyTotals(supplierBalances), "مستحق علينا", SoftPurple, Modifier.weight(1f))
        }
        SummaryCard("الفواتير المرحلة", postedInvoiceCount.toString(), "فاتورة", BrandBlue, Modifier.fillMaxWidth())

        Text("الأقسام الرئيسية", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        dashboardTiles.chunked(2).forEach { tileRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tileRow.forEach { (tile, action) ->
                    DashboardTile(
                        title = tile.second,
                        icon = tile.third,
                        onClick = action,
                        testTag = "dashboard-${tile.first}",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (tileRow.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (dashboardTiles.isEmpty()) {
            Text("لا توجد اختصارات ظاهرة. يمكنك اختيار الاختصارات من الإعدادات.", color = MutedText, fontSize = 12.sp)
        }

        Text(
            "تعتمد المؤشرات على الفواتير والحركات المسجلة؛ تبقى أرصدة الليرة والدولار منفصلة.",
            color = MutedText,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun BasicDataManagementScreen(
    onBack: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenParties: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text(
            "إدارة البيانات الأساسية",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "من هنا يمكنك تنظيم البيانات التي تعتمد عليها عمليات البيع والشراء والمخزون والحسابات.",
            color = MutedText,
            fontSize = 13.sp
        )
        SectionRow(
            number = 1,
            title = "المنتجات والمخزون",
            icon = "📦",
            onClick = onOpenProducts
        )
        SectionRow(
            number = 2,
            title = "تصنيفات المنتجات",
            icon = "🏷️",
            onClick = onOpenCategories
        )
        SectionRow(
            number = 3,
            title = "العملاء والموردون",
            icon = "👥",
            onClick = onOpenParties
        )
    }
}

@Composable
private fun DashboardTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = BrandBlue,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                title,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ProductPriceManagementScreen(
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { ProductRepository(database) }
    val products by repository.observeProducts().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var priceInputs by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var messages by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var savingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var savedPriceBaselines by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var dirtyPriceIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(dirtyPriceIds) {
        onUnsavedChangesChanged(dirtyPriceIds.isNotEmpty())
    }

    val filteredProducts = products.filter { product ->
        searchQuery.isBlank() ||
            product.name.contains(searchQuery.trim(), ignoreCase = true) ||
            product.sku.contains(searchQuery.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("العودة إلى لوحة التحكم")
        }
        Text(
            "تحديد سعر البيع",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "عدّل سعر البيع الافتراضي للمادة. يُطبّق السعر الجديد على المبيعات القادمة فقط، ولا يغيّر أسعار الفواتير السابقة أو كلفة الشراء أو رصيد المخزون.",
            color = MutedText,
            fontSize = 13.sp
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("البحث باسم المادة أو رمزها") },
            singleLine = true
        )

        if (filteredProducts.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Text(
                    if (products.isEmpty()) "لا توجد مواد مسجلة بعد." else "لا توجد مواد مطابقة للبحث.",
                    modifier = Modifier.padding(16.dp),
                    color = MutedText
                )
            }
        } else {
            filteredProducts.forEach { product ->
                val enteredPrice = priceInputs[product.id] ?: product.salePrice
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(product.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "السعر الحالي: " + product.salePrice + " " + product.priceCurrencyCode +
                                "  •  الوحدة: " + product.baseUnit,
                            color = MutedText,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = enteredPrice,
                            onValueChange = { candidate ->
                                if (
                                    candidate.all { it in '0'..'9' || it == '.' } &&
                                    candidate.count { it == '.' } <= 1
                                ) {
                                    priceInputs = priceInputs + (product.id to candidate)
                                    val savedBaseline = savedPriceBaselines[product.id] ?: product.salePrice
                                    dirtyPriceIds = if (candidate == savedBaseline) {
                                        dirtyPriceIds - product.id
                                    } else {
                                        dirtyPriceIds + product.id
                                    }
                                    messages = messages - product.id
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("سعر البيع الجديد للوحدة") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            enabled = product.id !in savingIds
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    savingIds = savingIds + product.id
                                    messages = messages - product.id
                                    try {
                                        val cleanPrice = ProductInputRules.normalizeNonNegativeDecimal(
                                            enteredPrice,
                                            "سعر البيع"
                                        )
                                        val updated = repository.updateSalePrice(product.id, cleanPrice)
                                        check(updated) { "تعذر العثور على المادة لتحديث سعرها" }
                                        priceInputs = priceInputs + (product.id to cleanPrice)
                                        savedPriceBaselines = savedPriceBaselines + (product.id to cleanPrice)
                                        dirtyPriceIds = dirtyPriceIds - product.id
                                        messages = messages + (product.id to "تم تحديث سعر البيع للمبيعات الجديدة.")
                                    } catch (error: Exception) {
                                        messages = messages + (
                                            product.id to (error.message ?: "تعذر تحديث سعر البيع")
                                        )
                                    } finally {
                                        savingIds = savingIds - product.id
                                    }
                                }
                            },
                            enabled = product.id !in savingIds,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (product.id in savingIds) "جارٍ حفظ السعر..." else "حفظ سعر البيع")
                        }
                        messages[product.id]?.let { message ->
                            Text(
                                message,
                                color = if (message.startsWith("تم")) SoftGreen else SoftRed,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    onBack: () -> Unit,
    isDarkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit,
    fontScale: Float,
    onFontScaleChanged: (Float) -> Unit,
    visibleShortcutIds: Set<String>,
    onVisibleShortcutIdsChanged: (Set<String>) -> Unit,
    homeShortcutLabels: Map<String, String>,
    onHomeShortcutLabelChanged: (String, String) -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val preferences = remember(context) {
        context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
    }
    var exchangeRate by remember {
        mutableStateOf(preferences.getString("usd_syp_rate", "1") ?: "1")
    }
    var savedExchangeRate by remember {
        mutableStateOf(preferences.getString("usd_syp_rate", "1") ?: "1")
    }
    var lastUpdated by remember {
        mutableStateOf(preferences.getLong("usd_syp_rate_updated_at", 0L))
    }
    val rateHistory by database.exchangeRateHistoryDao().observeAll().collectAsState(initial = emptyList())
    val rateAudits by database.exchangeRateAuditDao().observeAll().collectAsState(initial = emptyList())
    var message by remember { mutableStateOf<String?>(null) }
    var selectedCorrectionRateId by remember { mutableStateOf<String?>(null) }
    var correctionRate by remember { mutableStateOf("") }
    var correctionReason by remember { mutableStateOf("") }
    var correctionPreview by remember { mutableStateOf<ExchangeRateCorrectionPreview?>(null) }
    var correctionMessage by remember { mutableStateOf<String?>(null) }
    var isPreviewingCorrection by remember { mutableStateOf(false) }
    var isApplyingCorrection by remember { mutableStateOf(false) }
    var confirmCorrection by remember { mutableStateOf(false) }
    var pendingArchiveRateId by remember { mutableStateOf<String?>(null) }
    var archiveMessage by remember { mutableStateOf<String?>(null) }
    val latestRateId = rateHistory.maxWithOrNull(
        compareBy<com.goodgirl.accounting.data.local.ExchangeRateHistoryEntity> { it.effectiveAt }
            .thenBy { it.recordedAt }
            .thenBy { it.id }
    )?.id
    val selectedCorrectionRate = rateHistory.firstOrNull { it.id == selectedCorrectionRateId }
    val hasUnsavedSettingsChanges =
        exchangeRate != savedExchangeRate ||
            (selectedCorrectionRate != null &&
                (correctionRate != selectedCorrectionRate.rate || correctionReason.isNotBlank()))
    LaunchedEffect(hasUnsavedSettingsChanges) {
        onUnsavedChangesChanged(hasUnsavedSettingsChanges)
    }

    LaunchedEffect(database) {
        runCatching {
            ExchangeRateHistoryRepository.importLegacyPreferences(context, database)
        }.onFailure {
            message = it.message ?: "تعذر ترحيل سجل أسعار الصرف القديم"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text(
            "الإعدادات",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Card(
            modifier = Modifier.fillMaxWidth().testTag("daily-sales-entry-panel"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text("المظهر", color = Ink, fontWeight = FontWeight.Bold)
                    Text(
                        if (isDarkTheme) "الوضع الداكن مفعّل" else "الوضع الفاتح مفعّل",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = onDarkThemeChanged
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ألوان التطبيق المعتمدة", color = Ink, fontWeight = FontWeight.Bold)
                Text(
                    "تُستخدم هوية موحدة في جميع الشاشات: أزرق جليدي وبطاقات بيضاء ولمسات تركوازية في الوضع الفاتح، وكحلي داكن مع تركواز في الوضع الداكن. بدّل الوضع من مفتاح المظهر أعلاه.",
                    color = MutedText,
                    fontSize = 12.sp
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حجم الخط", color = Ink, fontWeight = FontWeight.Bold)
                Text(
                    "${(fontScale * 100).toInt()}% — يتغير حجم النص في جميع شاشات التطبيق",
                    color = MutedText,
                    fontSize = 12.sp
                )
                Slider(
                    value = fontScale,
                    onValueChange = onFontScaleChanged,
                    valueRange = 0.9f..1.2f,
                    steps = 5
                )
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("90%", color = MutedText, fontSize = 11.sp)
                    Text("120%", color = MutedText, fontSize = 11.sp)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اختصارات الصفحة الرئيسية", color = Ink, fontWeight = FontWeight.Bold)
                Text(
                    "يمكنك إظهار أو إخفاء كل اختصار وتعديل اسمه الظاهر في لوحة التحكم. لا يؤدي ذلك إلى حذف بيانات القسم.",
                    color = MutedText,
                    fontSize = 12.sp
                )
                homeShortcutOptions.forEach { (id, title) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = homeShortcutLabels[id] ?: title,
                            onValueChange = { onHomeShortcutLabelChanged(id, it) },
                            modifier = Modifier.weight(1f),
                            label = { Text(title) },
                            singleLine = true
                        )
                        Checkbox(
                            checked = id in visibleShortcutIds,
                            onCheckedChange = { checked ->
                                val updated = if (checked) visibleShortcutIds + id else visibleShortcutIds - id
                                onVisibleShortcutIdsChanged(updated)
                            }
                        )
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("العملات وأسعار الصرف", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "حدد قيمة الدولار الواحد بالليرة السورية. يُستخدم السعر المحفوظ كقيمة افتراضية للفواتير الجديدة بالدولار، ويمكن تعديل السعر داخل الفاتورة عند الحاجة.",
                    color = MutedText,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = exchangeRate,
                    onValueChange = {
                        exchangeRate = it
                        message = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("سعر 1 دولار مقابل الليرة السورية") },
                    singleLine = true
                )
                if (lastUpdated > 0L) {
                    Text(
                        "آخر تعديل: " + SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(lastUpdated)),
                        color = MutedText,
                        fontSize = 12.sp
                    )
                } else {
                    Text("لم يتم حفظ سعر صرف بعد.", color = MutedText, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        val normalized = runCatching {
                            BigDecimal(exchangeRate.trim().replace(',', '.'))
                        }.getOrNull()
                        if (normalized == null || normalized <= BigDecimal.ZERO) {
                            message = "أدخل سعر صرف صحيحاً أكبر من صفر."
                        } else {
                            val cleanRate = normalized.stripTrailingZeros().toPlainString()
                            scope.launch {
                                try {
                                    val savedAt = ExchangeRateHistoryRepository.saveCurrentRate(
                                        context = context,
                                        database = database,
                                        enteredRate = cleanRate
                                    )
                                    exchangeRate = cleanRate
                                    savedExchangeRate = cleanRate
                                    lastUpdated = savedAt
                                    message = "تم حفظ السعر في السجل الدائم. سيُستخدم للعمليات الجديدة فقط، دون تعديل العمليات السابقة."
                                } catch (error: Exception) {
                                    message = error.message ?: "تعذر حفظ سعر الصرف"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("حفظ سعر الصرف")
                }
                message?.let {
                    Text(
                        it,
                        color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                        fontSize = 13.sp
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("سجل تعديلات سعر الصرف", color = Ink, fontWeight = FontWeight.Bold)
                if (rateHistory.isEmpty()) {
                    Text("لا يوجد سجل تعديلات حتى الآن.", color = MutedText, fontSize = 12.sp)
                } else {
                    rateHistory.forEach { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    item.rate + " ل.س / USD" + if (item.id == latestRateId) " — الحالي" else "",
                                    color = BrandBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (item.effectiveAt > 0L) SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(item.effectiveAt)) else "",
                                    color = MutedText,
                                    fontSize = 11.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TextButton(onClick = {
                                    selectedCorrectionRateId = item.id
                                    correctionRate = item.rate
                                    correctionReason = ""
                                    correctionPreview = null
                                    correctionMessage = null
                                    confirmCorrection = false
                                }) {
                                    Text("تصحيح هذا السعر")
                                }
                                if (item.id != latestRateId) {
                                    TextButton(onClick = {
                                        pendingArchiveRateId = item.id
                                        archiveMessage = null
                                    }) {
                                        Text("أرشفة")
                                    }
                                }
                            }
                        }
                        androidx.compose.material3.Divider(color = LightGray.copy(alpha = 0.8f))
                    }
                }
                archiveMessage?.let {
                    Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 12.sp)
                }
            }
        }
        selectedCorrectionRateId?.let { selectedId ->
            val selectedRate = rateHistory.firstOrNull { it.id == selectedId }
            if (selectedRate != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("تصحيح سعر تاريخي", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("السعر المسجل: " + selectedRate.rate + " ل.س / USD", color = MutedText, fontSize = 12.sp)
                        OutlinedTextField(
                            value = correctionRate,
                            onValueChange = {
                                correctionRate = it
                                correctionPreview = null
                                confirmCorrection = false
                                correctionMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("السعر الصحيح الجديد") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = correctionReason,
                            onValueChange = {
                                correctionReason = it
                                correctionMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("سبب التصحيح (مطلوب للتدقيق)") },
                            minLines = 2
                        )
                        Button(
                            enabled = !isPreviewingCorrection && !isApplyingCorrection,
                            onClick = {
                                scope.launch {
                                    isPreviewingCorrection = true
                                    correctionPreview = null
                                    confirmCorrection = false
                                    correctionMessage = null
                                    try {
                                        correctionPreview = previewExchangeRateCorrection(
                                            database = database,
                                            historyId = selectedId,
                                            proposedRate = correctionRate
                                        )
                                    } catch (error: Exception) {
                                        correctionMessage = error.message ?: "تعذرت معاينة العمليات"
                                    } finally {
                                        isPreviewingCorrection = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isPreviewingCorrection) "جارٍ إعداد المعاينة..." else "معاينة العمليات المتأثرة")
                        }
                        correctionPreview?.let { preview ->
                            androidx.compose.material3.Divider(color = LightGray)
                            Text(
                                "الفترة: " + SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(preview.effectiveFrom)) +
                                    (preview.effectiveUntilExclusive?.let {
                                        " حتى " + SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(it))
                                    } ?: " — حتى آخر سجل"),
                                color = MutedText,
                                fontSize = 12.sp
                            )
                            Text(
                                "الفواتير: " + preview.invoiceCount +
                                    " | حركات الحساب: " + preview.ledgerCount +
                                    " | قيود اليومية: " + preview.journalCount,
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold
                            )
                            if (preview.records.isEmpty()) {
                                Text("لا توجد عمليات تحمل السعر القديم ضمن هذه الفترة.", color = MutedText, fontSize = 12.sp)
                            } else {
                                preview.records.take(25).forEach { target ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(target.displayName + " — " + target.amountSummary, color = Ink, fontSize = 12.sp)
                                        Text(
                                            target.recordType + " | " + target.sourceType + " / " + target.sourceId,
                                            color = MutedText,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                if (preview.records.size > 25) {
                                    Text("تم إظهار أول 25 عملية من أصل " + preview.records.size, color = MutedText, fontSize = 11.sp)
                                }
                            }
                            Text(
                                "التصحيح يغيّر لقطة سعر الصرف المرجعية فقط. لن تتغير المبالغ أو إجماليات الفواتير أو أرصدة الحسابات أو أرباح المبيعات.",
                                color = MutedText,
                                fontSize = 12.sp
                            )
                            Button(
                                enabled = !isApplyingCorrection && correctionReason.trim().isNotEmpty(),
                                onClick = { confirmCorrection = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("متابعة لتأكيد التصحيح")
                            }
                        }
                        if (confirmCorrection && correctionPreview != null) {
                            Text(
                                "تأكيد نهائي: سيتم تحديث " + correctionPreview!!.records.size +
                                    " لقطة سعر مرتبطة بالسعر القديم، وتسجيل العملية في سجل التدقيق. لن تتغير أي مبالغ مالية.",
                                color = Ink,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Button(
                                enabled = !isApplyingCorrection,
                                onClick = {
                                    scope.launch {
                                        isApplyingCorrection = true
                                        correctionMessage = null
                                        try {
                                            val result = applyExchangeRateCorrection(
                                                context = context,
                                                database = database,
                                                historyId = selectedId,
                                                proposedRate = correctionRate,
                                                reason = correctionReason
                                            )
                                            if (result.currentRateUpdated) {
                                                val correctedCurrentRate =
                                                    preferences.getString("usd_syp_rate", correctionRate) ?: correctionRate
                                                exchangeRate = correctedCurrentRate
                                                savedExchangeRate = correctedCurrentRate
                                                lastUpdated = preferences.getLong(
                                                    "usd_syp_rate_updated_at",
                                                    System.currentTimeMillis()
                                                )
                                            }
                                            correctionMessage =
                                                "تم التصحيح وتسجيله. الفواتير: " + result.updatedInvoiceCount +
                                                "، حركات الحساب: " + result.updatedLedgerCount +
                                                "، قيود اليومية: " + result.updatedJournalCount +
                                                ". لم تتغير المبالغ المالية."
                                            message = correctionMessage
                                            selectedCorrectionRateId = null
                                            correctionPreview = null
                                            confirmCorrection = false
                                        } catch (error: Exception) {
                                            correctionMessage = error.message ?: "تعذر تطبيق التصحيح"
                                        } finally {
                                            isApplyingCorrection = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isApplyingCorrection) "جارٍ تنفيذ التصحيح..." else "تأكيد التصحيح وتسجيل التدقيق")
                            }
                            TextButton(onClick = { confirmCorrection = false }) { Text("إلغاء التأكيد") }
                        }
                        correctionMessage?.let {
                            Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            selectedCorrectionRateId = null
                            correctionPreview = null
                            confirmCorrection = false
                        }) { Text("إغلاق") }
                    }
                }
            }
        }
        pendingArchiveRateId?.let { archiveId ->
            val archiveRate = rateHistory.firstOrNull { it.id == archiveId }
            if (archiveRate != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تأكيد أرشفة السعر " + archiveRate.rate, color = Ink, fontWeight = FontWeight.Bold)
                        Text("سيبقى السجل محفوظاً في قاعدة البيانات والنسخ الاحتياطية، ولن تُحذف الحركات السابقة.", color = MutedText, fontSize = 12.sp)
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        archiveExchangeRate(database, archiveId, "أرشفة يدوية من إعدادات أسعار الصرف")
                                        archiveMessage = "تمت أرشفة سجل السعر دون حذف أثره المحاسبي."
                                        pendingArchiveRateId = null
                                    } catch (error: Exception) {
                                        archiveMessage = error.message ?: "تعذرت أرشفة السعر"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("تأكيد الأرشفة") }
                        TextButton(onClick = { pendingArchiveRateId = null }) { Text("إلغاء") }
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("سجل تدقيق أسعار الصرف", color = Ink, fontWeight = FontWeight.Bold)
                if (rateAudits.isEmpty()) {
                    Text("لا توجد أحداث تدقيق مسجلة حتى الآن.", color = MutedText, fontSize = 12.sp)
                } else {
                    rateAudits.take(20).forEach { audit ->
                        Text(
                            when (audit.eventType) {
                                "RATE_IMPORTED" -> "استيراد سجل قديم"
                                "RATE_SET" -> "اعتماد سعر جديد"
                                "RATE_CORRECTION" -> "تصحيح سعر تاريخي"
                                "RATE_ARCHIVED" -> "أرشفة سعر تاريخي"
                                else -> audit.eventType
                            },
                            color = BrandBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            "السعر السابق: " + audit.oldRate.ifBlank { "—" } +
                                " | السعر الجديد: " + audit.newRate,
                            color = Ink,
                            fontSize = 12.sp
                        )
                        Text(
                            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(audit.correctedAt)),
                            color = MutedText,
                            fontSize = 11.sp
                        )
                        if (audit.affectedInvoiceCount + audit.affectedLedgerCount + audit.affectedJournalCount > 0) {
                            Text(
                                "عمليات مرتبطة — فواتير: " + audit.affectedInvoiceCount +
                                    " | حركات: " + audit.affectedLedgerCount +
                                    " | قيود: " + audit.affectedJournalCount,
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                        Text(audit.reason, color = MutedText, fontSize = 12.sp)
                        Text(
                            if (audit.financialAmountsChanged) "تغيّرت القيم المالية ضمن عملية منفصلة موثقة."
                            else "لم تتغير المبالغ أو الأرصدة المالية.",
                            color = MutedText,
                            fontSize = 11.sp
                        )
                        androidx.compose.material3.Divider(color = LightGray)
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ملاحظات", color = Ink, fontWeight = FontWeight.Bold)
                Text("• سعر الصرف محفوظ محلياً على هذا الجهاز.", color = MutedText, fontSize = 12.sp)
                Text("• الفواتير السابقة تحتفظ بسعر الصرف المسجل وقت إنشائها.", color = MutedText, fontSize = 12.sp)
                Text("• سجل أسعار الصرف محفوظ ضمن بيانات التطبيق والنسخ الاحتياطية، وتغيير السعر الحالي لا يعدّل الحركات السابقة.", color = MutedText, fontSize = 12.sp)
                Text("• العملة السورية تعتمد سعر صرف 1 تلقائياً.", color = MutedText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BackupManagementScreen(
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    EncryptedBackupManagementScreen(onBack, onUnsavedChangesChanged)
}
@Composable
private fun InvoiceManagementScreen(
    kind: String,
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { InvoiceRepository(database) }
    val barcodeRepository = remember(database) { ProductBarcodeRepository(database) }
    val productRepository = remember(database) { ProductRepository(database) }
    val products by database.productDao().observeActiveProducts().collectAsState(initial = emptyList())
    val partyKind = if (kind == "SALE") "CUSTOMER" else "SUPPLIER"
    val parties by database.partyDao().observeByKind(partyKind).collectAsState(initial = emptyList())
    val invoices by repository.observeInvoices().collectAsState(initial = emptyList())
    val invoiceLines by database.invoiceDao().observeAllLines().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var pendingPdfInvoiceId by remember { mutableStateOf<String?>(null) }
    var isExportingPdf by remember { mutableStateOf(false) }
    var pdfMessage by remember { mutableStateOf<String?>(null) }
    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val targetInvoice = invoices.firstOrNull { it.id == pendingPdfInvoiceId }
        if (uri != null && targetInvoice != null) {
            val targetLines = invoiceLines.filter { it.invoiceId == targetInvoice.id }
            val targetPartyName = parties.firstOrNull { it.id == targetInvoice.partyId }?.name
            scope.launch {
                isExportingPdf = true
                pdfMessage = null
                try {
                    InvoicePdfExporter.write(
                        context = context,
                        destination = uri,
                        invoice = targetInvoice,
                        lines = targetLines,
                        partyName = targetPartyName
                    )
                    pdfMessage = "تم حفظ ملف PDF للفاتورة " + targetInvoice.invoiceNumber
                } catch (error: Exception) {
                    pdfMessage = error.message ?: "تعذر إنشاء ملف PDF"
                } finally {
                    isExportingPdf = false
                    pendingPdfInvoiceId = null
                }
            }
        } else {
            pendingPdfInvoiceId = null
        }
    }
    val draftLines = remember(kind) { mutableStateListOf<InvoiceLineDraft>() }

    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var selectedUnitName by remember { mutableStateOf<String?>(null) }
    var unitMenuExpanded by remember { mutableStateOf(false) }
    var productMenuExpanded by remember { mutableStateOf(false) }
    var selectedPartyId by remember { mutableStateOf<String?>(null) }
    var partyMenuExpanded by remember { mutableStateOf(false) }
    var quantity by remember { mutableStateOf("1") }
    var unitPrice by remember { mutableStateOf("0") }
    var lineDiscount by remember { mutableStateOf("0") }
    var invoiceDiscount by remember { mutableStateOf("0") }
    var paidAmount by remember { mutableStateOf("0") }
    var currencyCode by remember { mutableStateOf("SYP") }
    val defaultExchangeRate = remember(context) {
        context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
            .getString("usd_syp_rate", "1") ?: "1"
    }
    var exchangeRate by remember { mutableStateOf(defaultExchangeRate) }
    var note by remember { mutableStateOf("") }
    var defaultInvoiceDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var issuedAt by remember { mutableStateOf(defaultInvoiceDate) }
    val invoiceDateLabel = remember(issuedAt) {
        SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(issuedAt))
    }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var paymentInvoiceId by remember { mutableStateOf<String?>(null) }
    var paymentAmount by remember { mutableStateOf("") }
    var paymentNote by remember { mutableStateOf("") }
    var isSavingPayment by remember { mutableStateOf(false) }
    var paymentMessage by remember { mutableStateOf<String?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var unknownBarcodeValue by remember { mutableStateOf("") }
    var unknownBarcodeFormat by remember { mutableStateOf("EAN_13") }
    var showUnknownBarcodeDialog by remember { mutableStateOf(false) }
    var showLinkBarcodeDialog by remember { mutableStateOf(false) }
    var showCreateBarcodeProductDialog by remember { mutableStateOf(false) }
    var createBarcodeProductName by remember { mutableStateOf("") }
    var createBarcodeProductSku by remember { mutableStateOf("") }
    var createBarcodeProductUnit by remember { mutableStateOf("قطعة") }
    var createBarcodePurchaseCost by remember { mutableStateOf("0") }
    var createBarcodeSalePrice by remember { mutableStateOf("0") }
    var isCreatingBarcodeProduct by remember { mutableStateOf(false) }

    val productUnits by database.productUnitDao()
        .observeForProduct(selectedProductId ?: "")
        .collectAsState(initial = emptyList())
    val selectedProduct = products.firstOrNull { it.id == selectedProductId }
    val selectedUnit = productUnits.firstOrNull { it.unitName == selectedUnitName }
        ?: productUnits.firstOrNull { it.isBaseUnit }
    val selectedParty = parties.firstOrNull { it.id == selectedPartyId }
    fun selectProductFromBarcode(product: ProductEntity) {
        require(product.isActive) { "لا يمكن استخدام مادة مؤرشفة" }
        if (draftLines.isNotEmpty() && product.priceCurrencyCode != currencyCode) {
            throw IllegalArgumentException(
                "عملة المادة لا تطابق عملة الفاتورة الحالية. أكمل الفاتورة أو ابدأ فاتورة جديدة بهذه العملة."
            )
        }
        if (draftLines.isEmpty() && product.priceCurrencyCode != currencyCode) {
            currencyCode = product.priceCurrencyCode
            exchangeRate = if (product.priceCurrencyCode == "USD") {
                context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
                    .getString("usd_syp_rate", "1") ?: "1"
            } else "1"
        }
        selectedProductId = product.id
        selectedUnitName = product.baseUnit
        unitPrice = if (kind == "SALE") product.salePrice else product.purchaseCost
        quantity = "1"
        lineDiscount = "0"
    }
    val barcodeLinkCandidates = products.filter {
        draftLines.isEmpty() || it.priceCurrencyCode == currencyCode
    }
    val screenTitle = if (kind == "SALE") "فاتورة بيع جديدة" else "فاتورة شراء جديدة"
    val unitPriceLabel = if (kind == "SALE") "سعر البيع للوحدة" else "كلفة الشراء للوحدة"

    val subtotal = draftLines.fold(BigDecimal.ZERO) { total, line ->
        total.add(line.quantity.toBigDecimal().multiply(line.unitPrice.toBigDecimal()))
    }
    val lineDiscountTotal = draftLines.fold(BigDecimal.ZERO) { total, line ->
        total.add(line.discount.toBigDecimal())
    }
    val enteredInvoiceDiscount = runCatching { BigDecimal(invoiceDiscount.trim()) }.getOrDefault(BigDecimal.ZERO)
    val calculatedTotal = subtotal.subtract(lineDiscountTotal).subtract(enteredInvoiceDiscount).max(BigDecimal.ZERO)
    val hasUnsavedInvoiceChanges = hasUnsavedInvoiceDraft(
        InvoiceDraftState(
            draftLineCount = draftLines.size,
            hasSelectedProduct = selectedProductId != null,
            hasSelectedParty = selectedPartyId != null,
            quantity = quantity,
            unitPrice = unitPrice,
            lineDiscount = lineDiscount,
            invoiceDiscount = invoiceDiscount,
            paidAmount = paidAmount,
            currencyCode = currencyCode,
            exchangeRate = exchangeRate,
            defaultExchangeRate = defaultExchangeRate,
            note = note,
            issuedAt = issuedAt,
            defaultIssuedAt = defaultInvoiceDate,
            paymentPanelOpen = paymentInvoiceId != null,
            paymentAmount = paymentAmount,
            paymentNote = paymentNote
        )
    )
    LaunchedEffect(hasUnsavedInvoiceChanges) {
        onUnsavedChangesChanged(hasUnsavedInvoiceChanges)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text(screenTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            if (kind == "SALE") "اختيار المواد والكميات وتسجيل المقبوض والمتبقي" else "تسجيل المواد الواردة وتحديث كلفة المخزون",
            color = MutedText,
            fontSize = 13.sp
        )

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("بيانات الفاتورة", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                TextButton(
                    onClick = {
                        val selectedDate = Calendar.getInstance().apply { timeInMillis = issuedAt }
                        val dialog = android.app.DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                issuedAt = Calendar.getInstance().apply {
                                    timeInMillis = issuedAt
                                    set(Calendar.YEAR, year)
                                    set(Calendar.MONTH, month)
                                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                }.timeInMillis
                            },
                            selectedDate.get(Calendar.YEAR),
                            selectedDate.get(Calendar.MONTH),
                            selectedDate.get(Calendar.DAY_OF_MONTH)
                        )
                        dialog.datePicker.maxDate = System.currentTimeMillis()
                        dialog.show()
                    }
                ) {
                    Text("تاريخ الفاتورة: $invoiceDateLabel")
                }
                Text(
                    "يمكن تسجيل فاتورة بتاريخ سابق، بشرط أن يقع ضمن تاريخ المخزون الموثوق للمادة.",
                    color = MutedText,
                    fontSize = 11.sp
                )
                Box {
                    Button(onClick = { partyMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedParty?.name ?: if (kind == "SALE") "اختيار العميل (اختياري للنقدي)" else "اختيار المورد (اختياري للنقدي)")
                    }
                    DropdownMenu(expanded = partyMenuExpanded, onDismissRequest = { partyMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("بدون حساب — عملية نقدية") },
                            onClick = { selectedPartyId = null; partyMenuExpanded = false }
                        )
                        parties.forEach { party ->
                            DropdownMenuItem(
                                text = { Text(party.name) },
                                onClick = { selectedPartyId = party.id; partyMenuExpanded = false }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = draftLines.isEmpty(),
                        onClick = { currencyCode = "SYP"; exchangeRate = "1"; selectedProductId = null; selectedUnitName = null }
                    ) { Text(if (currencyCode == "SYP") "✓ الليرة السورية" else "الليرة السورية") }
                    TextButton(
                        enabled = draftLines.isEmpty(),
                        onClick = { currencyCode = "USD"; exchangeRate = context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE).getString("usd_syp_rate", "1") ?: "1"; selectedProductId = null; selectedUnitName = null }
                    ) { Text(if (currencyCode == "USD") "✓ الدولار الأمريكي" else "الدولار الأمريكي") }
                }
                if (draftLines.isNotEmpty()) {
                    Text("لا يمكن تبديل عملة الفاتورة بعد إضافة المواد. احذف المواد أولاً إذا أردت تغيير العملة.", color = MutedText, fontSize = 12.sp)
                }
                if (currencyCode == "USD") {
                    OutlinedTextField(
                        exchangeRate,
                        { exchangeRate = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("سعر صرف الدولار مقابل الليرة") },
                        singleLine = true
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("إضافة مادة إلى الفاتورة", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                Box {
                    Button(
                        onClick = { productMenuExpanded = true },
                        enabled = products.any { it.priceCurrencyCode == currencyCode },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedProduct?.name ?: "اختيار المادة (" + currencyCode + ")")
                    }
                    DropdownMenu(expanded = productMenuExpanded, onDismissRequest = { productMenuExpanded = false }) {
                        products.filter { it.priceCurrencyCode == currencyCode }.forEach { product ->
                            DropdownMenuItem(
                                text = { Text(product.name + " — المتوفر: " + product.stockQuantity + " " + product.baseUnit) },
                                onClick = {
                                    selectedProductId = product.id
                                    selectedUnitName = product.baseUnit
                                    unitPrice = if (kind == "SALE") product.salePrice else product.purchaseCost
                                    productMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                TextButton(
                    onClick = { showBarcodeScanner = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("مسح الباركود لاختيار المادة")
                }
                if (products.none { it.priceCurrencyCode == currencyCode }) {
                    Text("لا توجد مواد معرفة بهذه العملة. أضف مادة أو عدّل عملتها من شاشة المنتجات.", color = MutedText, fontSize = 12.sp)
                }
                if (selectedProduct != null) {
                    Box {
                        Button(onClick = { unitMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("وحدة القياس: " + (selectedUnit?.unitName ?: selectedProduct.baseUnit))
                        }
                        DropdownMenu(expanded = unitMenuExpanded, onDismissRequest = { unitMenuExpanded = false }) {
                            productUnits.forEach { unit ->
                                DropdownMenuItem(
                                    text = {
                                        Text("1 " + unit.unitName + " = " + unit.baseFactor + " " + selectedProduct.baseUnit)
                                    },
                                    onClick = {
                                        selectedUnitName = unit.unitName
                                        val basePrice = (if (kind == "SALE") selectedProduct.salePrice else selectedProduct.purchaseCost).toBigDecimal()
                                        unitPrice = basePrice.multiply(unit.baseFactor.toBigDecimal()).stripTrailingZeros().toPlainString()
                                        unitMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(quantity, { quantity = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الكمية") }, singleLine = true)
                OutlinedTextField(unitPrice, { unitPrice = it }, modifier = Modifier.fillMaxWidth(), label = { Text(unitPriceLabel) }, singleLine = true)
                OutlinedTextField(lineDiscount, { lineDiscount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("خصم المادة") }, singleLine = true)
                Button(
                    onClick = {
                        try {
                            val product = selectedProduct ?: throw IllegalArgumentException("اختر مادة أولاً")
                            val cleanQuantity = InvoicePostingRules.normalizePositiveQuantity(quantity)
                            val cleanPrice = InvoicePostingRules.normalizeNonNegativeAmount(unitPrice, unitPriceLabel)
                            val cleanDiscount = InvoicePostingRules.normalizeNonNegativeAmount(lineDiscount, "خصم المادة")
                            InvoicePostingRules.calculateLineTotal(cleanQuantity, cleanPrice, cleanDiscount)
                            draftLines.add(
                                InvoiceLineDraft(
                                    productId = product.id,
                                    quantity = cleanQuantity,
                                    unitPrice = cleanPrice,
                                    discount = cleanDiscount,
                                    unitName = selectedUnit?.unitName ?: product.baseUnit
                                )
                            )
                            quantity = "1"
                            lineDiscount = "0"
                            message = null
                        } catch (error: Exception) {
                            message = error.message ?: "تعذر إضافة المادة"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("إضافة إلى الفاتورة") }
            }
        }

        if (draftLines.isNotEmpty()) {
            Text("مواد الفاتورة (" + draftLines.size + ")", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
            draftLines.forEachIndexed { index, line ->
                val productName = products.firstOrNull { it.id == line.productId }?.name ?: "مادة"
                val net = InvoicePostingRules.calculateLineTotal(line.quantity, line.unitPrice, line.discount)
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(productName, color = Ink, fontWeight = FontWeight.Bold)
                            Text(line.quantity + " " + (line.unitName ?: "") + " × " + line.unitPrice + " = " + net + " " + currencyCode, color = MutedText, fontSize = 12.sp)
                        }
                        TextButton(onClick = { draftLines.removeAt(index) }) { Text("حذف") }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("ملخص الفاتورة", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                Text("المجموع قبل الخصومات: " + subtotal.stripTrailingZeros().toPlainString() + " " + currencyCode, color = Ink)
                Text("خصومات المواد: " + lineDiscountTotal.stripTrailingZeros().toPlainString(), color = MutedText, fontSize = 13.sp)
                OutlinedTextField(invoiceDiscount, { invoiceDiscount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("خصم إضافي على الفاتورة") }, singleLine = true)
                Text("الإجمالي التقريبي: " + calculatedTotal.stripTrailingZeros().toPlainString() + " " + currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold)
                OutlinedTextField(paidAmount, { paidAmount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("المبلغ المقبوض / المدفوع") }, singleLine = true)
                OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات الفاتورة") }, minLines = 2)
                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            message = null
                            try {
                                val number = (if (kind == "SALE") "S-" else "P-") + System.currentTimeMillis().toString()
                                val result = repository.postInvoice(
                                    invoiceNumber = number,
                                    kind = kind,
                                    partyId = selectedPartyId,
                                    currencyCode = currencyCode,
                                    exchangeRateSnapshot = if (currencyCode == "SYP") "1" else exchangeRate,
                                    lines = draftLines.toList(),
                                    invoiceDiscount = invoiceDiscount,
                                    paidAmount = paidAmount,
                                    issuedAt = issuedAt,
                                    note = note
                                )
                                draftLines.clear()
                                invoiceDiscount = "0"
                                paidAmount = "0"
                                note = ""
                                defaultInvoiceDate = System.currentTimeMillis()
                                issuedAt = defaultInvoiceDate
                                quantity = "1"
                                unitPrice = "0"
                                lineDiscount = "0"
                                currencyCode = "SYP"
                                exchangeRate = "1"
                                selectedProductId = null
                                selectedUnitName = null
                                selectedPartyId = null
                                message = "تم ترحيل الفاتورة " + result.invoiceNumber + " — المتبقي: " + result.remaining + " " + currencyCode
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر ترحيل الفاتورة"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving && draftLines.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSaving) "جارٍ ترحيل الفاتورة..." else "حفظ وترحيل الفاتورة")
                }
                message?.let {
                    Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
                }
            }
        }

        val recentInvoices = invoices.filter { it.kind == kind }.take(10)
        Text("آخر الفواتير (" + recentInvoices.size + ")", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        recentInvoices.forEach { invoice ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(invoice.invoiceNumber, color = Ink, fontWeight = FontWeight.Bold)
                    Text("الإجمالي: " + invoice.total + " " + invoice.currencyCode, color = BrandBlue, fontSize = 13.sp)
                    Text("المدفوع: " + invoice.paid + " — المتبقي: " + invoice.remaining + " " + invoice.currencyCode, color = MutedText, fontSize = 12.sp)
                    TextButton(
                        enabled = !isExportingPdf,
                        onClick = {
                            pendingPdfInvoiceId = invoice.id
                            val safeNumber = invoice.invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
                            pdfExportLauncher.launch("GoodGirl_" + safeNumber + ".pdf")
                        }
                    ) { Text("تصدير PDF") }
                    if (invoice.remaining.toBigDecimalOrNull()?.compareTo(BigDecimal.ZERO) == 1) {
                        TextButton(onClick = {
                            paymentInvoiceId = invoice.id
                            paymentAmount = invoice.remaining
                            paymentNote = ""
                            paymentMessage = null
                        }) { Text(if (kind == "SALE") "تسجيل قبض" else "تسجيل دفع") }
                    }
                }
            }
        }

        val paymentInvoice = recentInvoices.firstOrNull { it.id == paymentInvoiceId }
        if (paymentInvoice != null) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        (if (kind == "SALE") "قبض دفعة من " else "دفع دفعة إلى ") + paymentInvoice.invoiceNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Ink
                    )
                    Text("المتبقي الحالي: " + paymentInvoice.remaining + " " + paymentInvoice.currencyCode, color = BrandBlue)
                    OutlinedTextField(paymentAmount, { paymentAmount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("قيمة الدفعة") }, singleLine = true)
                    OutlinedTextField(paymentNote, { paymentNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظة الدفعة") }, minLines = 2)
                    Button(
                        onClick = {
                            scope.launch {
                                isSavingPayment = true
                                paymentMessage = null
                                try {
                                    val result = repository.recordPayment(
                                        invoiceId = paymentInvoice.id,
                                        amount = paymentAmount,
                                        note = paymentNote
                                    )
                                    paymentMessage = "تم تسجيل الدفعة. المدفوع: " + result.paid + " — المتبقي: " + result.remaining + " " + result.currencyCode
                                    paymentInvoiceId = null
                                    paymentAmount = ""
                                    paymentNote = ""
                                } catch (error: Exception) {
                                    paymentMessage = error.message ?: "تعذر تسجيل الدفعة"
                                } finally {
                                    isSavingPayment = false
                                }
                            }
                        },
                        enabled = !isSavingPayment,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isSavingPayment) "جارٍ تسجيل الدفعة..." else "تأكيد الدفعة")
                    }
                    TextButton(onClick = { paymentInvoiceId = null }) { Text("إلغاء") }
                }
            }
        }
        pdfMessage?.let {
            Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
        }
        paymentMessage?.let {
            Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
        }
    }
    if (showBarcodeScanner) {
        Dialog(
            onDismissRequest = { showBarcodeScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = activePalette.background) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { value, format ->
                        scope.launch {
                            try {
                                val product = barcodeRepository.findProductByBarcode(value)
                                if (product == null) {
                                    if (kind == "PURCHASE") {
                                        unknownBarcodeValue = value.trim()
                                        unknownBarcodeFormat = format
                                        showUnknownBarcodeDialog = true
                                    } else {
                                        throw IllegalArgumentException(
                                            "الباركود غير مسجل. ابحث عن المادة يدوياً أو اربطه بها من شاشة المنتجات."
                                        )
                                    }
                                } else {
                                    if (!product.isActive) {
                                        throw IllegalArgumentException("الباركود مرتبط بمادة مؤرشفة؛ اختر مادة فعالة أو أعد تفعيلها.")
                                    }
                                    selectProductFromBarcode(product)
                                    message = "تم اختيار " + product.name + "؛ أدخل كمية الاستلام وكلفة هذه الدفعة."
                                }
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر التعامل مع الباركود"
                            } finally {
                                showBarcodeScanner = false
                            }
                        }
                    },
                    onClose = { showBarcodeScanner = false }
                )
            }
        }
    }

    if (showUnknownBarcodeDialog && kind == "PURCHASE") {
        AlertDialog(
            onDismissRequest = { showUnknownBarcodeDialog = false },
            title = { Text("باركود جديد غير مسجل") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الرمز المقروء: $unknownBarcodeValue")
                    Text("اختر الإجراء المناسب. لن تتم إضافة أي كمية إلى المخزون حتى ترحيل فاتورة الشراء.")
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            showUnknownBarcodeDialog = false
                            showLinkBarcodeDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("ربطه بمنتج موجود") }
                    TextButton(
                        onClick = {
                            createBarcodeProductName = ""
                            createBarcodeProductSku = ""
                            createBarcodeProductUnit = "قطعة"
                            createBarcodePurchaseCost = "0"
                            createBarcodeSalePrice = "0"
                            showUnknownBarcodeDialog = false
                            showCreateBarcodeProductDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إنشاء منتج جديد") }
                    TextButton(
                        onClick = { showUnknownBarcodeDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إلغاء") }
                }
            }
        )
    }

    if (showLinkBarcodeDialog && kind == "PURCHASE") {
        AlertDialog(
            onDismissRequest = { showLinkBarcodeDialog = false },
            title = { Text("اختر بطاقة المنتج لربط الباركود") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().height(320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("الباركود: $unknownBarcodeValue", color = MutedText, fontSize = 12.sp)
                    if (barcodeLinkCandidates.isEmpty()) {
                        Text("لا توجد منتجات فعالة مناسبة. يمكنك إنشاء بطاقة جديدة أو إنهاء الفاتورة الحالية.")
                    } else {
                        barcodeLinkCandidates.forEach { product ->
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        try {
                                            barcodeRepository.registerOriginalBarcode(
                                                productId = product.id,
                                                value = unknownBarcodeValue,
                                                format = unknownBarcodeFormat
                                            )
                                            selectProductFromBarcode(product)
                                            message = "تم ربط الباركود بالمادة " + product.name +
                                                ". أدخل كمية الاستلام وكلفة هذه الدفعة."
                                            showLinkBarcodeDialog = false
                                        } catch (error: Exception) {
                                            message = error.message ?: "تعذر ربط الباركود بالمادة"
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(product.name, color = Ink, fontWeight = FontWeight.Bold)
                                    Text(
                                        "المخزون: " + product.stockQuantity + " " + product.baseUnit +
                                            " — العملة: " + product.priceCurrencyCode,
                                        color = MutedText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLinkBarcodeDialog = false }) { Text("إغلاق") }
            }
        )
    }

    if (showCreateBarcodeProductDialog && kind == "PURCHASE") {
        AlertDialog(
            onDismissRequest = { if (!isCreatingBarcodeProduct) showCreateBarcodeProductDialog = false },
            title = { Text("إنشاء بطاقة منتج للباركود الجديد") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().height(360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("الباركود: $unknownBarcodeValue", color = MutedText, fontSize = 12.sp)
                    OutlinedTextField(
                        value = createBarcodeProductName,
                        onValueChange = { createBarcodeProductName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("اسم المنتج") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = createBarcodeProductSku,
                        onValueChange = { createBarcodeProductSku = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("رمز المنتج (اختياري)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = createBarcodeProductUnit,
                        onValueChange = { createBarcodeProductUnit = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("وحدة القياس الأساسية") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = createBarcodePurchaseCost,
                        onValueChange = { createBarcodePurchaseCost = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("كلفة شراء الوحدة لهذه الدفعة") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = createBarcodeSalePrice,
                        onValueChange = { createBarcodeSalePrice = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("سعر البيع الافتراضي") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text(
                        "سيُنشأ المنتج برصيد افتتاحي صفر. أدخل كمية الشراء في الفاتورة الحالية ليُضاف المخزون مرة واحدة فقط.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isCreatingBarcodeProduct && createBarcodeProductName.isNotBlank(),
                    onClick = {
                        isCreatingBarcodeProduct = true
                        scope.launch {
                            try {
                                val productId = productRepository.addProduct(
                                    sku = createBarcodeProductSku,
                                    name = createBarcodeProductName,
                                    unit = createBarcodeProductUnit,
                                    purchaseCost = createBarcodePurchaseCost,
                                    salePrice = createBarcodeSalePrice,
                                    openingStock = "0",
                                    note = "تم إنشاء بطاقة المنتج من استلام باركود $unknownBarcodeValue",
                                    priceCurrencyCode = currencyCode,
                                    openingExchangeRate = exchangeRate,
                                    initialBarcode = unknownBarcodeValue,
                                    initialBarcodeFormat = unknownBarcodeFormat
                                )
                                val createdProduct = database.productDao().findById(productId)
                                    ?: error("تم إنشاء المنتج ولكن تعذر استرجاع بطاقته")
                                selectProductFromBarcode(createdProduct)
                                message = "تم إنشاء بطاقة " + createdProduct.name +
                                    " وربط الباركود بها برصيد افتتاحي صفر. أدخل كمية الاستلام ثم أضفها للفاتورة."
                                showCreateBarcodeProductDialog = false
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر إنشاء بطاقة المنتج"
                            } finally {
                                isCreatingBarcodeProduct = false
                            }
                        }
                    }
                ) { Text(if (isCreatingBarcodeProduct) "جارٍ الإنشاء..." else "إنشاء وربط الباركود") }
            },
            dismissButton = {
                TextButton(
                    enabled = !isCreatingBarcodeProduct,
                    onClick = { showCreateBarcodeProductDialog = false }
                ) { Text("إلغاء") }
            }
        )
    }
}


@Composable
private fun FinancialReportsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val invoices by database.invoiceDao().observeAll().collectAsState(initial = emptyList())
    val invoiceLines by database.invoiceDao().observeAllLines().collectAsState(initial = emptyList())
    val ledgerEntries by database.ledgerDao().observeAll().collectAsState(initial = emptyList())
    val accounts by database.accountDao().observeAll().collectAsState(initial = emptyList())
    val journalEntries by database.journalEntryDao().observeAll().collectAsState(initial = emptyList())
    val journalLines by database.journalLineDao().observeAll().collectAsState(initial = emptyList())
    val stockCostAudits by database.stockCostRecalculationAuditDao().observeAll().collectAsState(initial = emptyList())
    val stockCostAuditItems by database.stockCostRecalculationItemDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selectedPeriod by remember { mutableStateOf("TODAY") }
    var showTrialBalance by remember { mutableStateOf(false) }
    var showLedgerStatements by remember { mutableStateOf(true) }
    var showCashFlow by remember { mutableStateOf(true) }
    var isExportingReport by remember { mutableStateOf(false) }
    var reportExportMessage by remember { mutableStateOf<String?>(null) }
    var isExportingStatementsPdf by remember { mutableStateOf(false) }
    var statementsPdfMessage by remember { mutableStateOf<String?>(null) }
    val now = System.currentTimeMillis()
    val trialBalanceResult = remember(accounts, journalEntries, journalLines, now) {
        runCatching {
            TrialBalanceCalculator.calculate(
                asOfInclusive = now,
                accounts = accounts,
                entries = journalEntries,
                lines = journalLines
            )
        }
    }
    val trialBalance = trialBalanceResult.getOrNull()
    val fromTime = remember(selectedPeriod) {
        ReportPeriodRules.startInclusive(
            period = selectedPeriod,
            reference = java.util.Calendar.getInstance()
        )
    }
    val generalLedgerStatementsResult = remember(
        accounts, journalEntries, journalLines, fromTime, now
    ) {
        runCatching {
            GeneralLedgerFinancialStatementsCalculator.calculate(
                periodStartInclusive = fromTime,
                periodEndInclusive = now,
                asOfInclusive = now,
                accounts = accounts,
                entries = journalEntries,
                lines = journalLines
            )
        }
    }
    val generalLedgerStatements = generalLedgerStatementsResult.getOrNull()
    val cashFlowStatementResult = remember(journalEntries, journalLines, fromTime, now) {
        runCatching {
            CashFlowStatementCalculator.calculate(
                periodStartInclusive = fromTime,
                periodEndInclusive = now,
                asOfInclusive = now,
                cashAccountIds = setOf("SYS-1000"),
                entries = journalEntries,
                lines = journalLines
            )
        }
    }
    val cashFlowStatement = cashFlowStatementResult.getOrNull()
    val effectiveCostsByLineId = remember(stockCostAudits, stockCostAuditItems) {
        val auditById = stockCostAudits.associateBy { it.id }
        stockCostAuditItems
            .groupBy { it.sourceId }
            .mapValues { (_, items) ->
                items.maxWithOrNull(
                    compareBy<com.goodgirl.accounting.data.local.StockCostRecalculationItemEntity> {
                        auditById[it.auditId]?.createdAt ?: Long.MIN_VALUE
                    }.thenBy { it.auditId }
                )!!.newUnitCost
            }
    }
    val report = remember(selectedPeriod, invoices, invoiceLines, ledgerEntries, effectiveCostsByLineId) {
        FinancialReportCalculator.calculate(
            fromInclusive = fromTime,
            toInclusive = now,
            invoices = invoices,
            lines = invoiceLines,
            ledgerEntries = ledgerEntries,
            effectiveUnitCostsByLineId = effectiveCostsByLineId
        )
    }

    val reportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExportingReport = true
                reportExportMessage = null
                try {
                    val label = when (selectedPeriod) {
                        "TODAY" -> "اليوم"
                        "WEEK" -> "هذا الأسبوع"
                        "MONTH" -> "هذا الشهر"
                        "YEAR" -> "هذه السنة"
                        else -> "كل المدة"
                    }
                    FinancialReportPdfExporter.write(
                        context = context,
                        destination = uri,
                        report = report,
                        periodLabel = label
                    )
                    reportExportMessage = "تم حفظ تقرير PDF بنجاح."
                } catch (error: Exception) {
                    reportExportMessage = error.message ?: "تعذر إنشاء تقرير PDF"
                } finally {
                    isExportingReport = false
                }
            }
        }
    }

    val generalLedgerPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExportingStatementsPdf = true
                statementsPdfMessage = null
                try {
                    val currentTrialBalance = trialBalance
                        ?: throw IllegalStateException(trialBalanceResult.exceptionOrNull()?.message ?: "لا تتوفر بيانات ميزان المراجعة")
                    val currentStatements = generalLedgerStatements
                        ?: throw IllegalStateException(generalLedgerStatementsResult.exceptionOrNull()?.message ?: "لا تتوفر القوائم المالية")
                    GeneralLedgerStatementsPdfExporter.write(
                        context = context,
                        destination = uri,
                        trialBalance = currentTrialBalance,
                        financialStatements = currentStatements,
                        cashFlowStatement = cashFlowStatement,
                        generatedAt = now
                    )
                    statementsPdfMessage = "تم حفظ القوائم المالية وميزان المراجعة والتدفقات النقدية بصيغة PDF."
                } catch (error: Exception) {
                    statementsPdfMessage = error.message ?: "تعذر إنشاء ملف القوائم المالية"
                } finally {
                    isExportingStatementsPdf = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text("التقارير والأرباح", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Button(
            onClick = {
                val periodSuffix = when (selectedPeriod) {
                    "TODAY" -> "Today"
                    "WEEK" -> "Week"
                    "MONTH" -> "Month"
                    "YEAR" -> "Year"
                    else -> "All"
                }
                val dateSuffix = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                reportPdfLauncher.launch("GoodGirl_Report_" + periodSuffix + "_" + dateSuffix + ".pdf")
            },
            enabled = !isExportingReport,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isExportingReport) "جارٍ تجهيز التقرير..." else "تصدير تقرير المبيعات التفصيلي إلى PDF")
        }
        reportExportMessage?.let {
            Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
        }
        Button(
            onClick = {
                val periodSuffix = when (selectedPeriod) {
                    "TODAY" -> "Today"
                    "WEEK" -> "Week"
                    "MONTH" -> "Month"
                    "YEAR" -> "Year"
                    else -> "All"
                }
                val dateSuffix = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                generalLedgerPdfLauncher.launch("GoodGirl_Financial_Statements_" + periodSuffix + "_" + dateSuffix + ".pdf")
            },
            enabled = !isExportingStatementsPdf && trialBalance != null && generalLedgerStatements != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isExportingStatementsPdf) "جارٍ تجهيز القوائم المالية..." else "تصدير القوائم المالية وميزان المراجعة إلى PDF")
        }
        statementsPdfMessage?.let {
            Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = { selectedPeriod = "TODAY" }, enabled = selectedPeriod != "TODAY") { Text("اليوم") }
            TextButton(onClick = { selectedPeriod = "WEEK" }, enabled = selectedPeriod != "WEEK") { Text("هذا الأسبوع") }
            TextButton(onClick = { selectedPeriod = "MONTH" }, enabled = selectedPeriod != "MONTH") { Text("هذا الشهر") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = { selectedPeriod = "YEAR" }, enabled = selectedPeriod != "YEAR") { Text("هذه السنة") }
            TextButton(onClick = { selectedPeriod = "ALL" }, enabled = selectedPeriod != "ALL") { Text("كل المدة") }
        }
        Text(
            when (selectedPeriod) {
                "TODAY" -> "نتائج اليوم حتى الآن"
                "WEEK" -> "نتائج الأسبوع الحالي حتى الآن"
                "MONTH" -> "نتائج الشهر الحالي حتى الآن"
                "YEAR" -> "نتائج السنة الحالية حتى الآن"
                else -> "إجمالي النتائج منذ بدء التسجيل"
            },
            color = MutedText,
            fontSize = 13.sp
        )

        TextButton(onClick = { showTrialBalance = !showTrialBalance }) {
            Text(if (showTrialBalance) "إخفاء ميزان المراجعة" else "عرض ميزان المراجعة")
        }
        if (showTrialBalance) {
            Text(
                "ميزان المراجعة حتى " + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now)),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                fontWeight = FontWeight.Bold
            )
            val trialBalanceError = trialBalanceResult.exceptionOrNull()
            if (trialBalanceError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        "تعذر حساب ميزان المراجعة: " + (trialBalanceError.message ?: "بيانات القيود غير سليمة"),
                        modifier = Modifier.padding(16.dp),
                        color = SoftRed
                    )
                }
            } else if (trialBalance == null || trialBalance.rows.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        "لا توجد قيود محاسبية مرحلة حتى الآن.",
                        modifier = Modifier.padding(16.dp),
                        color = MutedText
                    )
                }
            } else {
                trialBalance.currencySummaries.forEach { summary ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("ملخص العملة: " + summary.currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold)
                            ReportValueRow("إجمالي الحركات المدينة", summary.totalDebits, summary.currencyCode)
                            ReportValueRow("إجمالي الحركات الدائنة", summary.totalCredits, summary.currencyCode)
                            ReportValueRow("الأرصدة المدينة", summary.debitBalances, summary.currencyCode, strong = true)
                            ReportValueRow("الأرصدة الدائنة", summary.creditBalances, summary.currencyCode, strong = true)
                        }
                    }
                }
                Text("تفاصيل الحسابات", color = Ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                trialBalance.rows.forEach { row ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(row.accountCode + " — " + row.accountName, color = Ink, fontWeight = FontWeight.Bold)
                            val accountTypeLabel = when (row.accountType) {
                                "ASSET" -> "أصول"
                                "LIABILITY" -> "التزامات"
                                "EQUITY" -> "حقوق ملكية"
                                "REVENUE" -> "إيرادات"
                                "EXPENSE" -> "مصروفات"
                                else -> "غير محدد"
                            }
                            Text("العملة: " + row.currencyCode + "   |   نوع الحساب: " + accountTypeLabel, color = MutedText, fontSize = 12.sp)
                            ReportValueRow("إجمالي مدين", row.totalDebit, row.currencyCode)
                            ReportValueRow("إجمالي دائن", row.totalCredit, row.currencyCode)
                            ReportValueRow("الرصيد المدين", row.debitBalance, row.currencyCode, strong = true)
                            ReportValueRow("الرصيد الدائن", row.creditBalance, row.currencyCode, strong = true)
                        }
                    }
                }
                Text(
                    "كل عملة معروضة بشكل مستقل. ميزان المراجعة مبني على قيود اليومية المرحلة فقط ولا يجمع الليرة والدولار.",
                    color = MutedText,
                    fontSize = 12.sp
                )
            }
        }

        TextButton(onClick = { showLedgerStatements = !showLedgerStatements }) {
            Text(if (showLedgerStatements) "إخفاء القوائم المالية من دفتر الأستاذ" else "عرض القوائم المالية من دفتر الأستاذ")
        }
        if (showLedgerStatements) {
            Text(
                "قائمة الدخل والميزانية العمومية — من دفتر الأستاذ العام",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                fontWeight = FontWeight.Bold
            )
            val statementError = generalLedgerStatementsResult.exceptionOrNull()
            if (statementError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        "تعذر إنشاء القوائم المالية: " + (statementError.message ?: "بيانات القيود غير سليمة"),
                        modifier = Modifier.padding(16.dp),
                        color = SoftRed
                    )
                }
            } else if (generalLedgerStatements == null ||
                (generalLedgerStatements.balanceSheets.isEmpty() && generalLedgerStatements.incomeStatements.isEmpty())
            ) {
                Text("لا توجد قيود محاسبية كافية لإنشاء القوائم المالية.", color = MutedText)
            } else {
                generalLedgerStatements.incomeStatements.forEach { statement ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("قائمة الدخل — " + statement.currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold)
                            Text("الإيرادات", color = Ink, fontWeight = FontWeight.SemiBold)
                            statement.revenues.forEach { row ->
                                ReportValueRow(row.accountCode + " — " + row.accountName, row.amount, statement.currencyCode)
                            }
                            ReportValueRow("إجمالي الإيرادات", statement.totalRevenue, statement.currencyCode, strong = true)
                            androidx.compose.material3.Divider(color = LightGray)
                            Text("المصروفات", color = Ink, fontWeight = FontWeight.SemiBold)
                            statement.expenses.forEach { row ->
                                ReportValueRow(row.accountCode + " — " + row.accountName, row.amount, statement.currencyCode)
                            }
                            ReportValueRow("إجمالي المصروفات", statement.totalExpenses, statement.currencyCode, strong = true)
                            androidx.compose.material3.Divider(color = LightGray)
                            ReportValueRow("صافي ربح / خسارة الفترة", statement.netIncome, statement.currencyCode, strong = true)
                        }
                    }
                }
                generalLedgerStatements.balanceSheets.forEach { statement ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("الميزانية العمومية — " + statement.currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold)
                            Text("الأصول", color = Ink, fontWeight = FontWeight.SemiBold)
                            statement.assets.forEach { row ->
                                ReportValueRow(row.accountCode + " — " + row.accountName, row.amount, statement.currencyCode)
                            }
                            ReportValueRow("إجمالي الأصول", statement.totalAssets, statement.currencyCode, strong = true)
                            androidx.compose.material3.Divider(color = LightGray)
                            Text("الالتزامات", color = Ink, fontWeight = FontWeight.SemiBold)
                            statement.liabilities.forEach { row ->
                                ReportValueRow(row.accountCode + " — " + row.accountName, row.amount, statement.currencyCode)
                            }
                            ReportValueRow("إجمالي الالتزامات", statement.totalLiabilities, statement.currencyCode, strong = true)
                            androidx.compose.material3.Divider(color = LightGray)
                            Text("حقوق الملكية", color = Ink, fontWeight = FontWeight.SemiBold)
                            statement.equity.forEach { row ->
                                ReportValueRow(row.accountCode + " — " + row.accountName, row.amount, statement.currencyCode)
                            }
                            ReportValueRow("إجمالي حقوق الملكية", statement.totalEquity, statement.currencyCode)
                            ReportValueRow("الأرباح المحتجزة / نتيجة الفترات", statement.retainedEarnings, statement.currencyCode)
                            ReportValueRow("إجمالي الالتزامات وحقوق الملكية", statement.totalLiabilitiesAndEquity, statement.currencyCode, strong = true)
                            val balanced = statement.totalAssets.compareTo(statement.totalLiabilitiesAndEquity) == 0
                            Text(
                                if (balanced) "الميزانية متوازنة محاسبياً" else "تنبيه: الميزانية غير متوازنة",
                                color = if (balanced) SoftGreen else SoftRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Text(
                "هذه القوائم مستخرجة من قيود اليومية المرحلة. الأرصدة السابقة لترقية قاعدة البيانات تظهر كأرصدة افتتاحية، ولا تعيد بناء أرباح الفترات التاريخية السابقة للترقية.",
                color = MutedText,
                fontSize = 12.sp
            )
        }

        TextButton(onClick = { showCashFlow = !showCashFlow }) {
            Text(if (showCashFlow) "إخفاء قائمة التدفقات النقدية" else "عرض قائمة التدفقات النقدية")
        }
        if (showCashFlow) {
            Text(
                "قائمة التدفقات النقدية — من حركة الصندوق",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                fontWeight = FontWeight.Bold
            )
            val cashFlowError = cashFlowStatementResult.exceptionOrNull()
            if (cashFlowError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        "تعذر حساب التدفقات النقدية: " + (cashFlowError.message ?: "بيانات القيود غير سليمة"),
                        modifier = Modifier.padding(16.dp),
                        color = SoftRed
                    )
                }
            } else if (cashFlowStatement == null || !cashFlowStatement.coverageAvailable) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        "لا يمكن إعداد تدفقات نقدية موثوقة لهذه الفترة؛ فهي تسبق تاريخ ترحيل الأرصدة الافتتاحية للمحاسبة العامة.",
                        modifier = Modifier.padding(16.dp),
                        color = SoftRed
                    )
                }
            } else if (cashFlowStatement.statements.isEmpty()) {
                Text("لا توجد حركات نقدية في دفتر الأستاذ خلال الفترة المحددة.", color = MutedText)
            } else {
                if (cashFlowStatement.historyTruncated) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Text(
                            "تنبيه: لا يمكن إعادة بناء حركة الصندوق قبل ترقية المحاسبة العامة. يبدأ التقرير من تاريخ الرصيد الافتتاحي المرحّل: " +
                                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(cashFlowStatement.effectiveStartInclusive)),
                            modifier = Modifier.padding(14.dp),
                            color = SoftPurple,
                            fontSize = 12.sp
                        )
                    }
                }
                cashFlowStatement.statements.forEach { statement ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("العملة: " + statement.currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold)
                            ReportValueRow("رصيد النقدية الافتتاحي", statement.openingCashBalance, statement.currencyCode, strong = true)
                            statement.activities.forEach { activity ->
                                val sectionLabel = when (activity.section) {
                                    CashFlowStatementCalculator.OPERATING -> "الأنشطة التشغيلية"
                                    CashFlowStatementCalculator.INVESTING -> "الأنشطة الاستثمارية"
                                    CashFlowStatementCalculator.FINANCING -> "الأنشطة التمويلية"
                                    else -> "حركات نقدية غير مصنفة"
                                }
                                Text(sectionLabel, color = Ink, fontWeight = FontWeight.SemiBold)
                                ReportValueRow("المقبوضات", activity.cashInflows, statement.currencyCode)
                                ReportValueRow("المدفوعات", activity.cashOutflows, statement.currencyCode)
                                ReportValueRow("صافي النشاط", activity.netCashFlow, statement.currencyCode, strong = true)
                                if (activity.section == CashFlowStatementCalculator.UNCLASSIFIED && activity.transactionCount > 0) {
                                    Text(
                                        "عدد الحركات التي تحتاج إلى تصنيف محاسبي: " + activity.transactionCount,
                                        color = SoftPurple,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            androidx.compose.material3.Divider(color = LightGray)
                            ReportValueRow("صافي التغير في النقدية", statement.netCashChange, statement.currencyCode, strong = true)
                            ReportValueRow("رصيد النقدية الختامي", statement.closingCashBalance, statement.currencyCode, strong = true)
                            ReportValueRow("رصيد الصندوق الفعلي من الأستاذ", statement.actualClosingCashBalance, statement.currencyCode)
                            val reconciled = statement.reconciliationDifference.compareTo(BigDecimal.ZERO) == 0
                            Text(
                                if (reconciled) "تمت مطابقة رصيد التدفقات مع حساب الصندوق" else
                                    "فرق المطابقة: " + statement.reconciliationDifference.stripTrailingZeros().toPlainString() + " " + statement.currencyCode,
                                color = if (reconciled) SoftGreen else SoftRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Text(
                "يعرض التقرير فقط حساب الصندوق الحالي، ويصنّف مصادر البيع والشراء والتحصيلات والدفعات والإيراد والمصروف كأنشطة تشغيلية. القيود اليدوية غير المعروفة تظهر ضمن غير المصنفة ولا تُخفى.",
                color = MutedText,
                fontSize = 12.sp
            )
        }

        if (report.currencySummaries.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Text("لا توجد بيانات مالية ضمن الفترة المحددة.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else {
            report.currencySummaries.forEach { summary ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("العملة: " + summary.currencyCode, color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        ReportValueRow("مبيعات فواتير البيع", summary.sales, summary.currencyCode)
                        ReportValueRow("مشتريات فواتير الشراء", summary.purchases, summary.currencyCode)
                        ReportValueRow("تكلفة البضاعة المباعة", summary.costOfGoodsSold, summary.currencyCode)
                        ReportValueRow("مجمل الربح", summary.grossProfit, summary.currencyCode, strong = true)
                        ReportValueRow("إيرادات أخرى", summary.otherIncome, summary.currencyCode)
                        ReportValueRow("المصروفات", summary.expenses, summary.currencyCode)
                        androidx.compose.material3.Divider(color = LightGray)
                        ReportValueRow("صافي الربح", summary.netProfit, summary.currencyCode, strong = true)
                    }
                }
            }
        }

        Text("تحليل المبيعات حسب المادة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (report.products.isEmpty()) {
            Text("لا توجد مبيعات مواد ضمن الفترة المحددة.", color = MutedText, fontSize = 13.sp)
        } else {
            report.products.take(20).forEach { product ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(product.productName, color = Ink, fontWeight = FontWeight.Bold)
                        Text("الكمية بوحدة الأساس: " + product.quantity.stripTrailingZeros().toPlainString(), color = MutedText, fontSize = 12.sp)
                        Text("صافي المبيعات: " + product.revenue.stripTrailingZeros().toPlainString() + " " + product.currencyCode, color = BrandBlue, fontSize = 12.sp)
                        Text("تكلفة البضاعة: " + product.cost.stripTrailingZeros().toPlainString() + " " + product.currencyCode, color = MutedText, fontSize = 12.sp)
                        Text(
                            "ربح المادة: " + product.profit.stripTrailingZeros().toPlainString() + " " + product.currencyCode,
                            color = if (product.profit >= BigDecimal.ZERO) SoftGreen else SoftRed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Text(
            "ملاحظة: أرباح المواد تستخدم أحدث كلفة تاريخية فعّالة بعد التصحيحات المسجلة، مع إبقاء لقطة الفاتورة الأصلية محفوظة. تُعرض كل عملة مستقلة دون تحويل تلقائي.",
            color = MutedText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ReportValueRow(label: String, value: BigDecimal, currencyCode: String, strong: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (strong) Ink else MutedText, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
        Text(
            value.stripTrailingZeros().toPlainString() + " " + currencyCode,
            color = if (strong) BrandBlue else Ink,
            fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CashManagementScreen(
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { CashTransactionRepository(database) }
    val entries by repository.observeEntries().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var selectedKind by remember { mutableStateOf("INCOME") }
    var amount by remember { mutableStateOf("") }
    var currencyCode by remember { mutableStateOf("SYP") }
    var exchangeRate by remember {
        mutableStateOf(context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE).getString("usd_syp_rate", "1") ?: "1")
    }
    var description by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val hasUnsavedCashDraft = hasUnsavedCashDraft(amount, description)
    LaunchedEffect(hasUnsavedCashDraft) {
        onUnsavedChangesChanged(hasUnsavedCashDraft)
    }

    val cashMovements = remember(entries) {
        entries.filter { it.entryType == "CASH_IN" || it.entryType == "CASH_OUT" }
            .sortedByDescending { it.occurredAt }
    }
    val totals = remember(cashMovements) {
        val grouped = mutableMapOf<String, Pair<BigDecimal, BigDecimal>>()
        cashMovements.forEach { entry ->
            val previous = grouped[entry.currencyCode] ?: (BigDecimal.ZERO to BigDecimal.ZERO)
            val value = entry.amount.toBigDecimal()
            grouped[entry.currencyCode] = if (entry.entryType == "CASH_IN") {
                (previous.first.add(value) to previous.second)
            } else {
                (previous.first to previous.second.add(value))
            }
        }
        grouped
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("الصندوق والمصروفات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Text("تسجيل الإيرادات والمصروفات ومتابعة حركات القبض والصرف", color = MutedText, fontSize = 13.sp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("حركة مالية جديدة", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { selectedKind = "INCOME"; message = null },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedKind == "INCOME") SoftGreen else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selectedKind == "INCOME") Color.White else Ink
                        )
                    ) { Text(if (selectedKind == "INCOME") "✓ إيراد" else "إيراد") }
                    Button(
                        onClick = { selectedKind = "EXPENSE"; message = null },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedKind == "EXPENSE") SoftRed else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selectedKind == "EXPENSE") Color.White else Ink
                        )
                    ) { Text(if (selectedKind == "EXPENSE") "✓ مصروف" else "مصروف") }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("المبلغ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { currencyCode = "SYP"; exchangeRate = "1" },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currencyCode == "SYP") BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (currencyCode == "SYP") Color.White else Ink
                        )
                    ) { Text(if (currencyCode == "SYP") "✓ ليرة سورية" else "ليرة سورية", fontSize = 12.sp) }
                    Button(
                        onClick = {
                            currencyCode = "USD"
                            exchangeRate = context.getSharedPreferences(
                                "good_girl_settings",
                                android.content.Context.MODE_PRIVATE
                            ).getString("usd_syp_rate", "1") ?: "1"
                        },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currencyCode == "USD") BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (currencyCode == "USD") Color.White else Ink
                        )
                    ) { Text(if (currencyCode == "USD") "✓ دولار أمريكي" else "دولار أمريكي", fontSize = 12.sp) }
                }

                if (currencyCode == "USD") {
                    OutlinedTextField(
                        value = exchangeRate,
                        onValueChange = { exchangeRate = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("سعر صرف الدولار مقابل الليرة") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("البيان أو سبب الحركة") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            message = null
                            try {
                                repository.recordTransaction(
                                    kind = selectedKind,
                                    amount = amount,
                                    currencyCode = currencyCode,
                                    exchangeRate = if (currencyCode == "SYP") "1" else exchangeRate,
                                    description = description
                                )
                                amount = ""
                                description = ""
                                message = if (selectedKind == "INCOME") "تم تسجيل الإيراد وإضافته إلى الصندوق" else "تم تسجيل المصروف وتخفيض الصندوق"
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر حفظ الحركة"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text(if (isSaving) "جارٍ الحفظ..." else if (selectedKind == "INCOME") "تسجيل الإيراد" else "تسجيل المصروف")
                }
                message?.let {
                    Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
                }
            }
        }

        Text("ملخص الصندوق حسب العملة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (totals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Text("لا توجد حركات نقدية مسجلة بعد.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else {
            totals.forEach { (currency, pair) ->
                val net = pair.first.subtract(pair.second)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(currency, color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("إجمالي المقبوض: " + pair.first.stripTrailingZeros().toPlainString(), color = SoftGreen, fontSize = 13.sp)
                        Text("إجمالي المصروف: " + pair.second.stripTrailingZeros().toPlainString(), color = SoftRed, fontSize = 13.sp)
                        Text("صافي الحركات: " + net.stripTrailingZeros().toPlainString(), color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text("آخر حركات الصندوق", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (cashMovements.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Text("لا توجد حركات بعد.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else {
            cashMovements.take(30).forEach { entry ->
                val isIn = entry.entryType == "CASH_IN"
                val date = remember(entry.occurredAt) {
                    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(entry.occurredAt))
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (isIn) "قبض" else "صرف", color = if (isIn) SoftGreen else SoftRed, fontWeight = FontWeight.Bold)
                        Text(entry.amount + " " + entry.currencyCode, color = Ink, fontWeight = FontWeight.SemiBold)
                        Text(date, color = MutedText, fontSize = 11.sp)
                        if (entry.note.isNotBlank()) Text(entry.note, color = MutedText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountsAndDebtsScreen(
    onBack: () -> Unit,
    onManageParties: () -> Unit,
    onOpenStatement: (String) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val customers by database.partyDao().observeByKind("CUSTOMER").collectAsState(initial = emptyList())
    val suppliers by database.partyDao().observeByKind("SUPPLIER").collectAsState(initial = emptyList())
    val ledgerEntries by database.ledgerDao().observeAll().collectAsState(initial = emptyList())

    val customerRows = remember(customers, ledgerEntries) {
        customers.map { party ->
            val balances = PartyBalanceCalculator.calculate(
                party.kind,
                ledgerEntries.filter { it.partyId == party.id }
            ).filterValues { it.compareTo(BigDecimal.ZERO) != 0 }
            party to balances
        }.filter { it.second.isNotEmpty() }
    }
    val supplierRows = remember(suppliers, ledgerEntries) {
        suppliers.map { party ->
            val balances = PartyBalanceCalculator.calculate(
                party.kind,
                ledgerEntries.filter { it.partyId == party.id }
            ).filterValues { it.compareTo(BigDecimal.ZERO) != 0 }
            party to balances
        }.filter { it.second.isNotEmpty() }
    }
    val customerTotals = remember(customerRows) {
        val totals = mutableMapOf<String, BigDecimal>()
        customerRows.forEach { (_, balances) ->
            balances.forEach { (currency, amount) ->
                totals[currency] = (totals[currency] ?: BigDecimal.ZERO).add(amount)
            }
        }
        totals
    }
    val supplierTotals = remember(supplierRows) {
        val totals = mutableMapOf<String, BigDecimal>()
        supplierRows.forEach { (_, balances) ->
            balances.forEach { (currency, amount) ->
                totals[currency] = (totals[currency] ?: BigDecimal.ZERO).add(amount)
            }
        }
        totals
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("accounts-and-debts-scroll-container").padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text("الحسابات والديون", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            "متابعة المبالغ المستحقة لنا من العملاء والمستحقة علينا للموردين، مع إبقاء كل عملة مستقلة.",
            color = MutedText,
            fontSize = 13.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ديون العملاء", color = MutedText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(formatCurrencyTotals(customerTotals), color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(customerRows.size.toString() + " حساب عليه رصيد", color = MutedText, fontSize = 11.sp)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ديون الموردين", color = MutedText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(formatCurrencyTotals(supplierTotals), color = SoftRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(supplierRows.size.toString() + " حساب له رصيد", color = MutedText, fontSize = 11.sp)
                }
            }
        }

        Text("المبالغ المستحقة لنا", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (customerRows.isEmpty()) {
            Text("لا توجد أرصدة مستحقة على العملاء حالياً.", color = MutedText, fontSize = 13.sp)
        } else {
            customerRows.forEach { (party, balances) ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenStatement(party.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(party.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        balances.forEach { (currency, amount) ->
                            Text(
                                amount.stripTrailingZeros().toPlainString() + " " + currency,
                                modifier = Modifier.testTag("accounts-customer-balance-${party.id}-$currency"),
                                color = BrandBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                        Text("فتح كشف الحساب", color = BrandBlue, fontSize = 12.sp)
                    }
                }
            }
        }

        Text("المبالغ المستحقة للموردين", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (supplierRows.isEmpty()) {
            Text("لا توجد أرصدة مستحقة للموردين حالياً.", color = MutedText, fontSize = 13.sp)
        } else {
            supplierRows.forEach { (party, balances) ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenStatement(party.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(party.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        balances.forEach { (currency, amount) ->
                            Text(
                                amount.stripTrailingZeros().toPlainString() + " " + currency,
                                color = SoftRed,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                        Text("فتح كشف الحساب", color = BrandBlue, fontSize = 12.sp)
                    }
                }
            }
        }

        Button(onClick = onManageParties, modifier = Modifier.fillMaxWidth()) {
            Text("إدارة العملاء والموردين")
        }
    }
}

@Composable
private fun PartyStatementScreen(
    partyId: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { PartyRepository(database) }
    val party by repository.observeParty(partyId).collectAsState(initial = null)
    val entries by database.ledgerDao().observeForParty(partyId).collectAsState(initial = emptyList())
    val paymentRepository = remember(database) { PartyPaymentRepository(database) }
    val scope = rememberCoroutineScope()
    var showPaymentForm by remember { mutableStateOf(false) }
    var paymentAmount by remember { mutableStateOf("") }
    var paymentCurrency by remember { mutableStateOf("SYP") }
    var paymentRate by remember {
        mutableStateOf(context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE).getString("usd_syp_rate", "1") ?: "1")
    }
    var paymentNote by remember { mutableStateOf("") }
    var paymentMessage by remember { mutableStateOf("") }
    var isSavingPayment by remember { mutableStateOf(false) }
    var showDiscardPaymentDialog by remember { mutableStateOf(false) }
    val hasUnsavedPaymentDraft = hasUnsavedPartyPaymentDraft(
        isFormOpen = showPaymentForm,
        amount = paymentAmount,
        note = paymentNote
    )
    LaunchedEffect(hasUnsavedPaymentDraft) {
        onUnsavedChangesChanged(hasUnsavedPaymentDraft)
    }
    fun requestClosePaymentForm() {
        if (hasUnsavedPartyPaymentDraft(
                isFormOpen = showPaymentForm,
                amount = paymentAmount,
                note = paymentNote
            )
        ) {
            showDiscardPaymentDialog = true
        } else {
            showPaymentForm = false
        }
    }

    fun selectPaymentCurrency(currencyCode: String) {
        paymentCurrency = currencyCode
        paymentRate = if (currencyCode == "USD") {
            context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
                .getString("usd_syp_rate", "1") ?: "1"
        } else {
            "1"
        }
    }

    val statementEntries = remember(entries, party?.kind) {
        val relevantTypes = if (party?.kind == "CUSTOMER") {
            setOf("RECEIVABLE", "RECEIVABLE_PAYMENT")
        } else {
            setOf("PAYABLE", "PAYABLE_PAYMENT")
        }
        PartyStatementRules.orderEntries(entries.filter { it.entryType in relevantTypes })
    }
    val runningRows = remember(statementEntries, party?.kind) {
        val balances = mutableMapOf<String, BigDecimal>()
        statementEntries.map { entry ->
            val previous = balances[entry.currencyCode] ?: BigDecimal.ZERO
            val amount = entry.amount.toBigDecimal()
            val increases = if (party?.kind == "CUSTOMER") {
                entry.entryType == "RECEIVABLE"
            } else {
                entry.entryType == "PAYABLE"
            }
            val updated = if (increases) previous.add(amount) else previous.subtract(amount)
            balances[entry.currencyCode] = updated
            Triple(entry, updated, increases)
        }.reversed()
    }

    var isExportingStatement by remember { mutableStateOf(false) }
    var statementPdfMessage by remember { mutableStateOf<String?>(null) }
    val statementPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val currentParty = party
        if (uri != null && currentParty != null) {
            scope.launch {
                isExportingStatement = true
                statementPdfMessage = null
                try {
                    PartyStatementPdfExporter.write(context, uri, currentParty, statementEntries)
                    statementPdfMessage = "تم حفظ كشف الحساب بصيغة PDF."
                } catch (error: Exception) {
                    statementPdfMessage = error.message ?: "تعذر إنشاء ملف PDF"
                } finally {
                    isExportingStatement = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("party-statement-screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة إلى الحسابات",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("العودة إلى الحسابات")
                }
            }
            TextButton(onClick = onHome) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "الرئيسية",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("الرئيسية")
                }
            }
        }
        Text(
            "كشف الحساب",
            modifier = Modifier.testTag("party-statement-title"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        if (party == null) {
            Text("الحساب غير موجود", color = SoftRed)
        } else {
            Text(party?.name.orEmpty(), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            val balances = PartyBalanceCalculator.calculate(party?.kind.orEmpty(), entries)
            val availableCurrencies = listOf("SYP", "USD").filter { currency ->
                (balances[currency] ?: BigDecimal.ZERO).compareTo(BigDecimal.ZERO) > 0
            }
            LaunchedEffect(partyId, availableCurrencies, showPaymentForm, party?.currencyCode) {
                if (showPaymentForm && paymentCurrency !in availableCurrencies) {
                    val preferredCurrency = party?.currencyCode?.takeIf { it in availableCurrencies }
                        ?: availableCurrencies.firstOrNull()
                    if (preferredCurrency != null) selectPaymentCurrency(preferredCurrency)
                }
            }
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (party?.kind == "CUSTOMER") "المبالغ المستحقة لنا" else "المبالغ المستحقة علينا", color = MutedText, fontSize = 13.sp)
                    if (balances.isEmpty()) {
                        Text("لا يوجد رصيد مستحق", color = SoftGreen, fontWeight = FontWeight.Bold)
                    } else {
                        balances.forEach { (currency, amount) ->
                            Text(
                                amount.stripTrailingZeros().toPlainString() + " " + currency,
                                modifier = Modifier.testTag("party-statement-balance-$currency"),
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val safeName = party?.name.orEmpty().replace(Regex("[^A-Za-z0-9_-]"), "_").take(30).ifBlank { "Account" }
                    val dateSuffix = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                    statementPdfLauncher.launch("GoodGirl_Statement_" + safeName + "_" + dateSuffix + ".pdf")
                },
                enabled = !isExportingStatement,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isExportingStatement) "جارٍ تجهيز كشف الحساب..." else "تصدير كشف الحساب PDF")
            }
            if (statementPdfMessage != null) {
                Text(statementPdfMessage.orEmpty(), color = if (statementPdfMessage!!.startsWith("تم")) SoftGreen else SoftRed)
            }
            Button(
                onClick = {
                    if (showPaymentForm) {
                        requestClosePaymentForm()
                    } else {
                        showPaymentForm = true
                        paymentMessage = ""
                        val preferredCurrency = party?.currencyCode?.takeIf { it in availableCurrencies }
                            ?: availableCurrencies.firstOrNull()
                        if (preferredCurrency != null) selectPaymentCurrency(preferredCurrency)
                    }
                },
                enabled = !isSavingPayment && (showPaymentForm || availableCurrencies.isNotEmpty()),
                modifier = Modifier.fillMaxWidth().testTag("party-payment-toggle")
            ) {
                Text(if (party?.kind == "CUSTOMER") "تسجيل تحصيل مستقل" else "تسجيل دفعة مستقلة")
            }
            if (showPaymentForm) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تسجيل حركة مالية للحساب", color = Ink, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            paymentAmount,
                            { paymentAmount = it },
                            modifier = Modifier.fillMaxWidth().testTag("party-payment-amount"),
                            label = { Text("المبلغ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        Text("عملة الدفعة", color = Ink, fontWeight = FontWeight.SemiBold)
                        if (availableCurrencies.isEmpty()) {
                            Text("لا يوجد رصيد مستحق يمكن تسديده حالياً.", color = MutedText, fontSize = 12.sp)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                availableCurrencies.forEach { currency ->
                                    val selected = paymentCurrency == currency
                                    Button(
                                        onClick = { selectPaymentCurrency(currency) },
                                        enabled = !isSavingPayment,
                                        modifier = Modifier.weight(1f).testTag("party-payment-currency-$currency"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) BrandBlue else CardSurface,
                                            contentColor = if (selected) Color.White else Ink
                                        )
                                    ) {
                                        Text(if (currency == "USD") "دولار أمريكي (USD)" else "ليرة سورية (SYP)")
                                    }
                                }
                            }
                            val selectedBalance = balances[paymentCurrency] ?: BigDecimal.ZERO
                            Text(
                                "الرصيد المستحق بهذه العملة: " +
                                    selectedBalance.stripTrailingZeros().toPlainString() + " " + paymentCurrency,
                                color = BrandBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (party?.kind == "SUPPLIER") {
                                    "تُخصّص الدفعة لأقدم فواتير الشراء المستحقة أولاً، ثم للرصيد الافتتاحي أو الرصيد غير المرتبط بفاتورة. تسديد المورد يخفض الذمم والصندوق ولا يُسجّل كمصروف تشغيلي."
                                } else {
                                    "يُخصّص التحصيل لأقدم فواتير البيع المستحقة أولاً، ثم للرصيد الافتتاحي أو الرصيد غير المرتبط بفاتورة."
                                },
                                color = MutedText,
                                fontSize = 12.sp
                            )
                        }
                        if (paymentCurrency == "USD") {
                            OutlinedTextField(
                                paymentRate,
                                { paymentRate = it },
                                modifier = Modifier.fillMaxWidth().testTag("party-payment-exchange-rate"),
                                label = { Text("سعر صرف الدولار وقت الحركة") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        } else {
                            Text("سعر الصرف المعتمد لليرة السورية: 1", color = MutedText, fontSize = 12.sp)
                        }
                        OutlinedTextField(
                            paymentNote,
                            { paymentNote = it },
                            modifier = Modifier.fillMaxWidth().testTag("party-payment-note"),
                            label = { Text("البيان / الملاحظة") },
                            minLines = 2
                        )
                        if (paymentMessage.isNotBlank()) {
                            Text(paymentMessage, color = if (paymentMessage.startsWith("تم")) SoftGreen else SoftRed)
                        }
                        Button(
                            onClick = {
                                val currentParty = party ?: return@Button
                                scope.launch {
                                    isSavingPayment = true
                                    paymentMessage = ""
                                    try {
                                        paymentRepository.recordPayment(
                                            partyId = currentParty.id,
                                            amount = paymentAmount,
                                            currencyCode = paymentCurrency,
                                            exchangeRate = paymentRate,
                                            note = paymentNote
                                        )
                                        paymentMessage = "تم تسجيل الحركة وتحديث الصندوق وكشف الحساب"
                                        paymentAmount = ""
                                        paymentNote = ""
                                    } catch (error: Exception) {
                                        paymentMessage = error.message ?: "تعذر تسجيل الحركة"
                                    } finally {
                                        isSavingPayment = false
                                    }
                                }
                            },
                            enabled = !isSavingPayment && paymentCurrency in availableCurrencies,
                            modifier = Modifier.fillMaxWidth().testTag("party-payment-confirm")
                        ) {
                            Text(if (isSavingPayment) "جارٍ الحفظ..." else "تأكيد الحركة")
                        }
                        TextButton(onClick = { requestClosePaymentForm() }) { Text("إغلاق") }
                    }
                }
            }
            Text("الحركات المالية", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
            if (runningRows.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Text("لا توجد حركات مالية لهذا الحساب بعد.", modifier = Modifier.padding(18.dp), color = MutedText)
                }
            } else {
                runningRows.forEach { (entry, balanceAfter, increases) ->
                    val dateText = remember(entry.occurredAt) {
                        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(entry.occurredAt))
                    }
                    val title = when (entry.entryType) {
                        "RECEIVABLE" -> "فاتورة بيع / زيادة مستحق"
                        "RECEIVABLE_PAYMENT" -> "تحصيل / تخفيض المستحق"
                        "PAYABLE" -> "فاتورة شراء / زيادة مستحق"
                        "PAYABLE_PAYMENT" -> "دفعة مورد / تخفيض المستحق"
                        else -> entry.entryType
                    }
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, color = Ink, fontWeight = FontWeight.Bold)
                            Text(dateText, color = MutedText, fontSize = 11.sp)
                            Text(
                                (if (increases) "+" else "-") + entry.amount + " " + entry.currencyCode,
                                color = if (increases) SoftRed else SoftGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("الرصيد بعد الحركة: " + balanceAfter.stripTrailingZeros().toPlainString() + " " + entry.currencyCode, color = BrandBlue, fontSize = 12.sp)
                            if (entry.note.isNotBlank()) Text(entry.note, color = MutedText, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
    if (showDiscardPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardPaymentDialog = false },
            title = { Text("لديك حركة غير محفوظة") },
            text = { Text("هل تريد إغلاق نموذج الحركة والتخلص من المبلغ أو الملاحظات المدخلة؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardPaymentDialog = false
                        showPaymentForm = false
                        paymentAmount = ""
                        paymentNote = ""
                    }
                ) { Text("إغلاق دون حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardPaymentDialog = false }) {
                    Text("متابعة الإدخال")
                }
            }
        )
    }
}

@Composable
private fun PartyManagementScreen(
    onBack: () -> Unit,
    onOpenStatement: (String) -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { PartyRepository(database) }
    var selectedKind by remember { mutableStateOf("CUSTOMER") }
    val parties by repository.observeParties(selectedKind).collectAsState(initial = emptyList())
    val ledgerEntries by database.ledgerDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var editingId by remember { mutableStateOf<String?>(null) }
    var openingBalance by remember { mutableStateOf("0") }
    var openingCurrency by remember { mutableStateOf("SYP") }
    var openingExchangeRate by remember { mutableStateOf("1") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val editingParty = parties.firstOrNull { it.id == editingId }
    val partyDraftValues = PartyFormValues(
        name = name,
        phone = phone,
        address = address,
        note = note,
        openingBalance = openingBalance,
        openingCurrency = openingCurrency,
        openingExchangeRate = openingExchangeRate
    )
    val originalPartyDraftValues = editingParty?.let { party ->
        PartyFormValues(
            name = party.name,
            phone = party.phone,
            address = party.address,
            note = party.note,
            openingBalance = party.openingBalance,
            openingCurrency = party.currencyCode,
            openingExchangeRate = party.openingExchangeRate
        )
    }
    val hasUnsavedPartyChanges =
        (editingId != null && editingParty == null) ||
            hasUnsavedPartyForm(partyDraftValues, originalPartyDraftValues)
    LaunchedEffect(hasUnsavedPartyChanges) {
        onUnsavedChangesChanged(hasUnsavedPartyChanges)
    }

    fun clearForm() {
        editingId = null
        openingBalance = "0"
        openingCurrency = "SYP"
        openingExchangeRate = "1"
        name = ""
        phone = ""
        address = ""
        note = ""
    }

    fun loadParty(party: PartyEntity) {
        if (hasUnsavedPartyChanges) {
            message = "احفظ أو ألغِ البيانات الحالية قبل فتح جهة تعامل أخرى."
            return
        }
        editingId = party.id
        openingBalance = party.openingBalance
        openingCurrency = party.currencyCode
        openingExchangeRate = party.openingExchangeRate
        name = party.name
        phone = party.phone
        address = party.address
        note = party.note
        message = null
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text("العملاء والموردون", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Text("إدارة بيانات جهات التعامل وحفظها محلياً على الهاتف", color = MutedText, fontSize = 13.sp)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (hasUnsavedPartyChanges) {
                        message = "احفظ أو ألغِ البيانات الحالية قبل التبديل بين العملاء والموردين."
                    } else {
                        selectedKind = "CUSTOMER"
                        clearForm()
                        message = null
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("العملاء") }
            Button(
                onClick = {
                    if (hasUnsavedPartyChanges) {
                        message = "احفظ أو ألغِ البيانات الحالية قبل التبديل بين العملاء والموردين."
                    } else {
                        selectedKind = "SUPPLIER"
                        clearForm()
                        message = null
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("الموردون") }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(
                    if (editingId == null) {
                        if (selectedKind == "CUSTOMER") "إضافة عميل" else "إضافة مورد"
                    } else {
                        if (selectedKind == "CUSTOMER") "تعديل بيانات العميل" else "تعديل بيانات المورد"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink
                )
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الاسم *") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("رقم الهاتف") }, singleLine = true)
                OutlinedTextField(address, { address = it }, modifier = Modifier.fillMaxWidth(), label = { Text("العنوان") }, singleLine = true)
                if (editingId == null) {
                    OutlinedTextField(openingBalance, { openingBalance = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الرصيد الافتتاحي (اختياري)") }, singleLine = true)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { openingCurrency = "SYP"; openingExchangeRate = "1" }) {
                            Text(if (openingCurrency == "SYP") "✓ ليرة سورية" else "ليرة سورية")
                        }
                        TextButton(onClick = { openingCurrency = "USD"; openingExchangeRate = "1" }) {
                            Text(if (openingCurrency == "USD") "✓ دولار أمريكي" else "دولار أمريكي")
                        }
                    }
                    if (openingCurrency == "USD") {
                        OutlinedTextField(openingExchangeRate, { openingExchangeRate = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سعر صرف الدولار عند تسجيل الرصيد") }, singleLine = true)
                    }
                } else {
                    Text(
                        "الرصيد الافتتاحي محفوظ بسجله ولا يتغير من شاشة بيانات الحساب.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
                OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات") }, minLines = 2)
                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            message = null
                            try {
                                val wasEditing = editingId != null
                                repository.saveParty(
                                    id = editingId,
                                    kind = selectedKind,
                                    name = name,
                                    phone = phone,
                                    address = address,
                                    note = note,
                                    openingBalance = openingBalance,
                                    currencyCode = openingCurrency,
                                    openingExchangeRate = openingExchangeRate
                                )
                                clearForm()
                                message = if (wasEditing) "تم تحديث البيانات" else "تم حفظ البيانات"
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر حفظ البيانات"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSaving) "جارٍ الحفظ..." else if (editingId == null) "حفظ" else "حفظ التعديلات")
                }
                if (editingId != null) {
                    TextButton(onClick = { clearForm(); message = null }) { Text("إلغاء التعديل") }
                }
                message?.let {
                    Text(
                        it,
                        modifier = Modifier.testTag(
                            if (it == "احفظ أو ألغِ البيانات الحالية قبل فتح كشف الحساب.") {
                                "party-statement-navigation-blocked"
                            } else {
                                "party-management-message"
                            }
                        ),
                        color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Text(
            (if (selectedKind == "CUSTOMER") "قائمة العملاء (" else "قائمة الموردين (") + parties.size + ")",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        if (parties.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Text("لا توجد سجلات بعد. أضف أول جهة تعامل من النموذج أعلاه.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else {
            parties.forEach { party ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(party.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            TextButton(onClick = { loadParty(party) }) { Text("تعديل") }
                        }
                        if (party.phone.isNotBlank()) Text("الهاتف: " + party.phone, color = MutedText, fontSize = 12.sp)
                        if (party.address.isNotBlank()) Text("العنوان: " + party.address, color = MutedText, fontSize = 12.sp)
                        val balances = PartyBalanceCalculator.calculate(party.kind, ledgerEntries.filter { it.partyId == party.id })
                        balances.forEach { (currency, balance) ->
                            val label = if (party.kind == "CUSTOMER") "مستحق لنا" else "مستحق علينا"
                            Text(label + ": " + balance.stripTrailingZeros().toPlainString() + " " + currency, color = BrandBlue, fontSize = 12.sp)
                        }
                        TextButton(
                            onClick = {
                                Log.i(
                                    "GoodGirlPartyStatement",
                                    "Statement tapped; dirty=$hasUnsavedPartyChanges, kind=$selectedKind"
                                )
                                if (hasUnsavedPartyChanges) {
                                    message = "احفظ أو ألغِ البيانات الحالية قبل فتح كشف الحساب."
                                } else {
                                    onOpenStatement(party.id)
                                }
                            },
                            modifier = Modifier.testTag("party-statement-${party.id}")
                        ) { Text("كشف الحساب") }
                        if (party.note.isNotBlank()) Text("ملاحظة: " + party.note, color = MutedText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StockHistoryScreen(productId: String, onBack: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val product by database.productDao().observeProduct(productId).collectAsState(initial = null)
    val movements by database.stockMovementDao().observeForProduct(productId).collectAsState(initial = emptyList())
    val costAudits by database.stockCostRecalculationAuditDao().observeAll().collectAsState(initial = emptyList())
    val costAuditItems by database.stockCostRecalculationItemDao().observeAll().collectAsState(initial = emptyList())
    val invoices by database.invoiceDao().observeAll().collectAsState(initial = emptyList())
    val productCostAudits = remember(costAudits, productId) {
        costAudits.filter { it.productId == productId }.sortedWith(
            compareByDescending<com.goodgirl.accounting.data.local.StockCostRecalculationAuditEntity> { it.createdAt }
                .thenByDescending { it.id }
        )
    }
    val latestCostByMovement = remember(costAudits, costAuditItems) {
        val auditsById = costAudits.associateBy { it.id }
        costAuditItems.groupBy { it.movementId }.mapValues { (_, items) ->
            items.maxWithOrNull(
                compareBy<com.goodgirl.accounting.data.local.StockCostRecalculationItemEntity> {
                    auditsById[it.auditId]?.createdAt ?: Long.MIN_VALUE
                }.thenBy { it.auditId }
            )!!
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع إلى المنتجات",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("العودة إلى المنتجات")
                }
            }
            TextButton(onClick = onHome) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "الرئيسية",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("الرئيسية")
                }
            }
        }
        Text("سجل حركة المخزون", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        if (product == null) {
            Text("المنتج غير موجود", color = SoftRed)
        } else {
            Text(product?.name.orEmpty(), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("الرصيد الحالي", color = MutedText, fontSize = 12.sp)
                    Text(
                        product?.stockQuantity + " " + product?.baseUnit,
                        color = BrandBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }
            }
            Text("عدد الحركات: ${movements.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)

            if (productCostAudits.isNotEmpty()) {
                Text(
                    "سجل تصحيحات كلفة المخزون",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                productCostAudits.forEach { audit ->
                    val auditDate = remember(audit.createdAt) {
                        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(audit.createdAt))
                    }
                    val auditItems = costAuditItems.filter { it.auditId == audit.id }
                    val affectedSources = auditItems.map { item ->
                        when (item.sourceType.trim().uppercase()) {
                            "SALE_INVOICE" -> invoices.firstOrNull { it.id == item.invoiceId }
                                ?.let { "فاتورة بيع ${it.invoiceNumber}" } ?: "فاتورة بيع"
                            "MANUAL_ADJUSTMENT" -> "خسارة مخزون يدوية"
                            "STOCKTAKE_ADJUSTMENT" -> "نقص مكتشف بالجرد"
                            else -> "حركة إخراج مخزون"
                        }
                    }.distinct()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                if (audit.triggerType == "PURCHASE") "إعادة احتساب بعد فاتورة شراء"
                                else if (audit.triggerType == "SALE") "إعادة احتساب بعد فاتورة بيع"
                                else "إعادة احتساب كلفة المخزون",
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(auditDate, color = MutedText, fontSize = 11.sp)
                            Text(
                                "متوسط الكلفة: ${audit.oldEndingAverageCost} ← ${audit.newEndingAverageCost} ${audit.currencyCode}",
                                color = Ink,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "الرصيد: ${audit.oldEndingQuantity} ← ${audit.newEndingQuantity}",
                                color = MutedText,
                                fontSize = 12.sp
                            )
                            Text(
                                "عدد حركات إخراج المخزون المتأثرة: ${audit.affectedStockOutCount}",
                                color = MutedText,
                                fontSize = 12.sp
                            )
                            if (affectedSources.isNotEmpty()) {
                                Text(
                                    "المصادر المتأثرة: " + affectedSources.joinToString("، "),
                                    color = Ink,
                                    fontSize = 12.sp
                                )
                            }
                            if (audit.reason.isNotBlank()) {
                                Text("السبب: " + audit.reason, color = MutedText, fontSize = 11.sp)
                            }
                            auditItems.forEach { item ->
                                val itemSourceLabel = when (item.sourceType.trim().uppercase()) {
                                    "SALE_INVOICE" -> invoices.firstOrNull { it.id == item.invoiceId }
                                        ?.let { "فاتورة بيع ${it.invoiceNumber}" } ?: "فاتورة بيع"
                                    "MANUAL_ADJUSTMENT" -> "خسارة مخزون يدوية"
                                    "STOCKTAKE_ADJUSTMENT" -> "نقص مكتشف بالجرد"
                                    else -> "حركة إخراج مخزون"
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(itemSourceLabel, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(
                                        "الكلفة المعتمدة: ${item.oldUnitCost} ← ${item.newUnitCost} ${item.currencyCode}",
                                        color = MutedText,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "إجمالي الكلفة: ${item.oldExtendedCost} ← ${item.newExtendedCost} ${item.currencyCode}",
                                        color = MutedText,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    "لا توجد تصحيحات تاريخية لكلفة هذه المادة.",
                    color = MutedText,
                    fontSize = 12.sp
                )
            }
            if (movements.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Text("لا توجد حركات مسجلة لهذا المنتج بعد.", modifier = Modifier.padding(18.dp), color = MutedText)
                }
            } else {
                movements.forEach { movement ->
                    val isIncrease = movement.quantityDelta.toBigDecimal() > BigDecimal.ZERO
                    val quantity = movement.quantityDelta.toBigDecimal().abs().stripTrailingZeros().toPlainString()
                    val date = remember(movement.occurredAt) {
                        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(movement.occurredAt))
                    }
                    val isCurrencyCorrection = movement.sourceType == "PRODUCT_CURRENCY_CORRECTION"
                    val sourceLabel = when (movement.sourceType) {
                        "PRODUCT_CURRENCY_CORRECTION" -> "تصحيح عملة المنتج"
                        "OPENING_BALANCE" -> "رصيد افتتاحي"
                        "MANUAL_ADJUSTMENT" -> "تسوية مخزون يدوية"
                        "STOCKTAKE_ADJUSTMENT" -> "تسوية ناتجة عن الجرد"
                        "MIGRATION_RECONCILIATION" -> "تسوية رصيد تاريخية (تحديث التطبيق)"
                        "SALE_INVOICE" -> "فاتورة بيع"
                        "PURCHASE_INVOICE" -> "فاتورة شراء"
                        else -> "حركة مخزون"
                    }
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(sourceLabel, color = Ink, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isCurrencyCorrection) "دون تغيير الكمية" else (if (isIncrease) "+" else "-") + quantity + " " + (product?.baseUnit ?: ""),
                                    color = if (isCurrencyCorrection) BrandBlue else if (isIncrease) SoftGreen else SoftRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(date, color = MutedText, fontSize = 11.sp)
                            val auditedCost = latestCostByMovement[movement.id]
                            if (auditedCost != null) {
                                Text(
                                    "الكلفة الأصلية المسجلة: " + movement.unitCostSnapshot + " " + movement.currencyCode,
                                    color = MutedText,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "الكلفة المعتمدة بعد التصحيح: " + auditedCost.newUnitCost + " " + auditedCost.currencyCode,
                                    color = BrandBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            } else {
                                Text(
                                    "كلفة وحدة الأساس: " + movement.unitCostSnapshot + " " + movement.currencyCode,
                                    color = MutedText,
                                    fontSize = 12.sp
                                )
                            }
                            if (movement.note.isNotBlank()) {
                                Text(movement.note, color = MutedText, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCategoriesScreen(
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { CategoryRepository(database) }
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var editingId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val editingCategory = categories.firstOrNull { it.id == editingId }
    val categoryDraftValues = CategoryFormValues(name = name, note = note)
    val originalCategoryDraftValues = editingCategory?.let {
        CategoryFormValues(name = it.name, note = it.note)
    }
    val hasUnsavedCategoryChanges =
        (editingId != null && editingCategory == null) ||
            hasUnsavedCategoryForm(categoryDraftValues, originalCategoryDraftValues)
    LaunchedEffect(hasUnsavedCategoryChanges) {
        onUnsavedChangesChanged(hasUnsavedCategoryChanges)
    }

    fun clearForm() {
        editingId = null
        name = ""
        note = ""
    }

    fun loadCategory(category: CategoryEntity) {
        if (hasUnsavedCategoryChanges) {
            message = "احفظ أو ألغِ بيانات التصنيف الحالية قبل فتح تصنيف آخر."
            return
        }
        editingId = category.id
        name = category.name
        note = category.note
        message = null
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى المنتجات") }
        Text("تصنيفات المنتجات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(if (editingId == null) "إضافة تصنيف" else "تعديل التصنيف", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم التصنيف *") }, singleLine = true)
                OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات") }, minLines = 2)
                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            message = null
                            try {
                                repository.saveCategory(editingId, name, note)
                                val wasEditing = editingId != null
                                clearForm()
                                message = if (wasEditing) "تم تحديث التصنيف" else "تمت إضافة التصنيف"
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر حفظ التصنيف"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSaving) "جارٍ الحفظ..." else if (editingId == null) "إضافة التصنيف" else "حفظ التعديلات")
                }
                if (editingId != null) {
                    TextButton(onClick = { clearForm(); message = null }) { Text("إلغاء التعديل") }
                }
                message?.let {
                    Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
                }
            }
        }
        Text("التصنيفات المسجلة (${categories.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        if (categories.isEmpty()) {
            Text("لم تتم إضافة تصنيفات بعد. يمكنك ترك المنتجات دون تصنيف.", color = MutedText, fontSize = 13.sp)
        } else {
            categories.forEach { category ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(category.name, color = Ink, fontWeight = FontWeight.Bold)
                            if (category.note.isNotBlank()) Text(category.note, color = MutedText, fontSize = 12.sp)
                        }
                        TextButton(onClick = { loadCategory(category) }) { Text("تعديل") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductUnitsScreen(
    productId: String,
    onBack: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { ProductUnitRepository(database) }
    val product by database.productDao().observeProduct(productId).collectAsState(initial = null)
    val units by repository.observeUnits(productId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var unitName by remember { mutableStateOf("") }
    var factor by remember { mutableStateOf("1") }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val hasUnsavedUnitChanges = hasUnsavedUnitDraft(unitName, factor)
    LaunchedEffect(hasUnsavedUnitChanges) {
        onUnsavedChangesChanged(hasUnsavedUnitChanges)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى المنتجات") }
        Text("وحدات قياس المنتج", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        if (product == null) {
            Text("المنتج غير موجود", color = SoftRed)
        } else {
            Text(product?.name.orEmpty(), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "وحدة الأساس: " + product?.baseUnit + " — معامل التحويل يحدد عدد وحدات الأساس في الوحدة الإضافية.",
                color = MutedText,
                fontSize = 13.sp
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("إضافة وحدة جديدة", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                    OutlinedTextField(unitName, { unitName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم الوحدة الإضافية") }, singleLine = true)
                    OutlinedTextField(factor, { factor = it }, modifier = Modifier.fillMaxWidth(), label = { Text("كم وحدة أساس تحتوي؟") }, singleLine = true)
                    Text(
                        "مثال: وحدة الأساس قطعة، والكرتونة تحتوي 12 قطعة؛ اكتب 12.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                isSaving = true
                                message = null
                                try {
                                    repository.addAlternateUnit(productId, unitName, factor)
                                    unitName = ""
                                    factor = "1"
                                    message = "تمت إضافة وحدة القياس"
                                } catch (error: Exception) {
                                    message = error.message ?: "تعذر إضافة الوحدة"
                                } finally {
                                    isSaving = false
                                }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (isSaving) "جارٍ الحفظ..." else "إضافة الوحدة") }
                    message?.let {
                        Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 13.sp)
                    }
                }
            }
            Text("الوحدات المتاحة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
            units.forEach { unit ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(unit.unitName, color = Ink, fontWeight = FontWeight.Bold)
                        Text(
                            if (unit.isBaseUnit) "وحدة الأساس" else "1 " + unit.unitName + " = " + unit.baseFactor + " " + product?.baseUnit,
                            color = BrandBlue,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductManagementScreen(
    onBack: () -> Unit,
    onManageUnits: (String) -> Unit,
    onManageCategories: () -> Unit,
    onViewHistory: (String) -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val repository = remember(database) { ProductRepository(database) }
    val barcodeRepository = remember(database) { ProductBarcodeRepository(database) }
    val stockRepository = remember(database) { StockRepository(database) }
    val products by repository.observeProducts().collectAsState(initial = emptyList())
    val archivedProducts by repository.observeArchivedProducts().collectAsState(initial = emptyList())
    val categories by database.categoryDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var showArchivedProducts by remember { mutableStateOf(false) }
    var pendingProductRemovalId by remember { mutableStateOf<String?>(null) }
    var isChangingProductLifecycle by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("قطعة") }
    var purchaseCost by remember { mutableStateOf("0") }
    var salePrice by remember { mutableStateOf("0") }
    var priceCurrencyCode by remember { mutableStateOf("SYP") }
    var openingStock by remember { mutableStateOf("0") }
    var lowStockThreshold by remember { mutableStateOf("0") }
    var searchQuery by remember { mutableStateOf("") }
    var showLowStockOnly by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var currencyCorrectionReason by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var adjustingProductId by remember { mutableStateOf<String?>(null) }
    var adjustmentDelta by remember { mutableStateOf("") }
    var adjustmentCost by remember { mutableStateOf("0") }
    var stocktakeMode by remember { mutableStateOf(false) }
    var countedQuantity by remember { mutableStateOf("") }
    var adjustmentNote by remember { mutableStateOf("") }
    var stockMessage by remember { mutableStateOf<String?>(null) }
    var isSavingStock by remember { mutableStateOf(false) }
    var barcodeProductId by remember { mutableStateOf<String?>(null) }
    var barcodeEntries by remember { mutableStateOf(emptyList<com.goodgirl.accounting.data.local.ProductBarcodeEntity>()) }
    var barcodeInput by remember { mutableStateOf("") }
    var barcodeFormat by remember { mutableStateOf("EAN_13") }
    var barcodeFormatMenuExpanded by remember { mutableStateOf(false) }
    var barcodeMessage by remember { mutableStateOf<String?>(null) }
    var isSavingBarcode by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showInventoryLookupScanner by remember { mutableStateOf(false) }
    var barcodeLabelCopies by remember { mutableStateOf("1") }
    var barcodeLabelLayout by remember { mutableStateOf("MEDIUM") }
    var barcodeLabelLayoutExpanded by remember { mutableStateOf(false) }
    var includeBarcodePrice by remember { mutableStateOf(true) }
    var pendingBarcodeLabelProductId by remember { mutableStateOf<String?>(null) }
    var isBulkBarcodeSelectionMode by remember { mutableStateOf(false) }
    var bulkBarcodeSelection by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var pendingBulkBarcodeLabelProductIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var isExportingBarcodeLabels by remember { mutableStateOf(false) }
    val barcodeLabelPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val targetId = pendingBarcodeLabelProductId
        if (uri != null && targetId != null) {
            scope.launch {
                isExportingBarcodeLabels = true
                barcodeMessage = null
                try {
                    val targetProduct = database.productDao().findById(targetId)
                        ?: throw IllegalArgumentException("المادة المحددة لم تعد موجودة")
                    val targetBarcodes = database.productBarcodeDao().getForProduct(targetId)
                    val copies = barcodeLabelCopies.toIntOrNull()
                        ?: throw IllegalArgumentException("عدد النسخ غير صالح")
                    val layout = when (barcodeLabelLayout) {
                        "LARGE" -> 2 to 6
                        "SMALL" -> 4 to 10
                        else -> 3 to 8
                    }
                    val count = ProductBarcodeLabelPdfExporter.write(
                        context = context,
                        destination = uri,
                        product = targetProduct,
                        barcodes = targetBarcodes,
                        copiesPerBarcode = copies,
                        includePrice = includeBarcodePrice,
                        columns = layout.first,
                        rows = layout.second
                    )
                    barcodeMessage = "تم تجهيز $count ملصقاً في PDF بمقاس " +
                        (if (barcodeLabelLayout == "LARGE") "كبير" else if (barcodeLabelLayout == "SMALL") "صغير" else "متوسط") +
                        ". افتح الملف للطباعة أو المشاركة."
                } catch (error: Exception) {
                    barcodeMessage = error.message ?: "تعذر تجهيز ملصقات الباركود"
                } finally {
                    isExportingBarcodeLabels = false
                    pendingBarcodeLabelProductId = null
                }
            }
        } else {
            pendingBarcodeLabelProductId = null
        }
    }

    val bulkBarcodeLabelPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val targetIds = pendingBulkBarcodeLabelProductIds
        if (uri != null && targetIds.isNotEmpty()) {
            scope.launch {
                isExportingBarcodeLabels = true
                barcodeMessage = null
                try {
                    val layout = when (barcodeLabelLayout) {
                        "LARGE" -> 2 to 6
                        "SMALL" -> 4 to 10
                        else -> 3 to 8
                    }
                    val batchItems = targetIds.map { productId ->
                        val targetProduct = database.productDao().findById(productId)
                            ?: throw IllegalArgumentException("إحدى المواد المحددة لم تعد موجودة")
                        val targetBarcodes = database.productBarcodeDao().getForProduct(productId)
                        val copies = bulkBarcodeSelection[productId]?.toIntOrNull()
                            ?: throw IllegalArgumentException("عدد النسخ غير صالح للمادة: ${targetProduct.name}")
                        ProductBarcodeLabelBatchItem(
                            product = targetProduct,
                            barcodes = targetBarcodes,
                            copiesPerBarcode = copies
                        )
                    }
                    val count = ProductBarcodeLabelPdfExporter.writeBatch(
                        context = context,
                        destination = uri,
                        items = batchItems,
                        includePrice = includeBarcodePrice,
                        columns = layout.first,
                        rows = layout.second
                    )
                    barcodeMessage = "تم تجهيز $count ملصقاً لـ${targetIds.size} مواد في ملف PDF واحد."
                    isBulkBarcodeSelectionMode = false
                    bulkBarcodeSelection = emptyMap()
                } catch (error: Exception) {
                    barcodeMessage = error.message ?: "تعذر تجهيز ملف الباركود الجماعي"
                } finally {
                    isExportingBarcodeLabels = false
                    pendingBulkBarcodeLabelProductIds = emptyList()
                }
            }
        } else {
            pendingBulkBarcodeLabelProductIds = emptyList()
        }
    }

    val editingProduct = products.firstOrNull { it.id == editingId }
    val productFormValues = ProductFormValues(
        categoryId = selectedCategoryId,
        name = name,
        sku = sku,
        baseUnit = unit,
        purchaseCost = purchaseCost,
        salePrice = salePrice,
        currencyCode = priceCurrencyCode,
        openingStock = openingStock,
        lowStockThreshold = lowStockThreshold,
        note = note
    )
    val originalProductFormValues = editingProduct?.let { product ->
        ProductFormValues(
            categoryId = product.categoryId,
            name = product.name,
            sku = product.sku,
            baseUnit = product.baseUnit,
            purchaseCost = product.purchaseCost,
            salePrice = product.salePrice,
            currencyCode = product.priceCurrencyCode,
            openingStock = "0",
            lowStockThreshold = product.lowStockThreshold,
            note = product.note
        )
    }
    val adjustingProduct = products.firstOrNull { it.id == adjustingProductId }
    val hasUnsavedProductChanges =
        (editingId != null && editingProduct == null) ||
            hasUnsavedProductForm(productFormValues, originalProductFormValues) ||
            hasUnsavedStockAdjustment(
                StockAdjustmentDraft(
                    isOpen = adjustingProduct != null,
                    stocktakeMode = stocktakeMode,
                    currentStock = adjustingProduct?.stockQuantity.orEmpty(),
                    countedQuantity = countedQuantity,
                    quantityDelta = adjustmentDelta,
                    unitCost = adjustmentCost,
                    originalUnitCost = adjustingProduct?.purchaseCost.orEmpty(),
                    note = adjustmentNote
                )
            )
    LaunchedEffect(hasUnsavedProductChanges) {
        onUnsavedChangesChanged(hasUnsavedProductChanges)
    }
    LaunchedEffect(barcodeProductId) {
        barcodeInput = ""
        barcodeMessage = null
        barcodeEntries = barcodeProductId?.let { database.productBarcodeDao().getForProduct(it) }.orEmpty()
    }

    fun resetForm() {
        editingId = null
        selectedCategoryId = null
        name = ""
        sku = ""
        unit = "قطعة"
        purchaseCost = "0"
        salePrice = "0"
        priceCurrencyCode = "SYP"
        openingStock = "0"
        lowStockThreshold = "0"
        note = ""
        currencyCorrectionReason = ""
    }

    fun startEditing(product: ProductEntity) {
        if (hasUnsavedProductChanges) {
            if (adjustingProductId != null) {
                stockMessage = "احفظ أو ألغِ حركة المخزون الحالية قبل اختيار منتج آخر."
            } else {
                message = "احفظ أو ألغِ مسودة المنتج الحالية قبل اختيار منتج آخر."
            }
            return
        }
        resetForm()
        adjustingProductId = null
        stockMessage = null
        editingId = product.id
        selectedCategoryId = product.categoryId
        name = product.name
        sku = product.sku
        unit = product.baseUnit
        purchaseCost = product.purchaseCost
        salePrice = product.salePrice
        priceCurrencyCode = product.priceCurrencyCode
        currencyCorrectionReason = ""
        lowStockThreshold = product.lowStockThreshold
        note = product.note
        message = null
    }

    fun startStockAdjustment(product: ProductEntity) {
        if (hasUnsavedProductChanges) {
            if (adjustingProductId != null) {
                stockMessage = "احفظ أو ألغِ حركة المخزون الحالية قبل اختيار منتج آخر."
            } else {
                message = "احفظ أو ألغِ مسودة المنتج الحالية قبل بدء حركة مخزون."
            }
            return
        }
        resetForm()
        adjustingProductId = product.id
        adjustmentDelta = ""
        adjustmentCost = product.purchaseCost
        stocktakeMode = false
        countedQuantity = product.stockQuantity
        adjustmentNote = ""
        stockMessage = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("product-management-screen")
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("العودة إلى لوحة التحكم") }
        Text("المنتجات والمخزون", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        Text("إضافة المواد وحفظ أرصدتها على الهاتف دون الحاجة إلى الإنترنت", color = MutedText, fontSize = 13.sp)
        TextButton(onClick = onManageCategories) { Text("إدارة تصنيفات المنتجات") }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(if (editingId == null) "إضافة منتج جديد" else "تعديل بيانات المنتج", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth().testTag("product-name"), label = { Text("اسم المنتج *") }, singleLine = true)
                OutlinedTextField(sku, { sku = it }, modifier = Modifier.fillMaxWidth(), label = { Text("رمز المنتج (اختياري)") }, singleLine = true)
                Box {
                    Button(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "بدون تصنيف")
                    }
                    DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("بدون تصنيف") },
                            onClick = { selectedCategoryId = null; categoryMenuExpanded = false }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = { selectedCategoryId = category.id; categoryMenuExpanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(unit, { unit = it }, modifier = Modifier.fillMaxWidth().testTag("product-base-unit"), label = { Text("وحدة القياس الأساسية") }, singleLine = true)
                val editingProduct = products.firstOrNull { it.id == editingId }
                val canEditPurchaseCost = editingProduct == null ||
                    (editingProduct.stockQuantity.toBigDecimalOrNull()?.compareTo(BigDecimal.ZERO) == 0)
                OutlinedTextField(
                    purchaseCost,
                    { purchaseCost = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("كلفة الشراء الحالية") },
                    enabled = canEditPurchaseCost,
                    singleLine = true
                )
                if (!canEditPurchaseCost) {
                    Text(
                        "تُحدّث كلفة الشراء الحالية عند ترحيل فاتورة شراء جديدة، وتُطبّق على كامل الكمية المتبقية. لا تعدّلها يدوياً من بطاقة المنتج أثناء وجود مخزون.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
                OutlinedTextField(salePrice, { salePrice = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سعر البيع") }, singleLine = true)
                Text("عملة الكلفة وسعر البيع", color = MutedText, fontSize = 12.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        priceCurrencyCode = "SYP"
                        currencyCorrectionReason = if (editingProduct?.priceCurrencyCode != null && editingProduct.priceCurrencyCode != "SYP") {
                            "تصحيح خطأ في اختيار عملة المنتج"
                        } else ""
                    }) {
                        Text(if (priceCurrencyCode == "SYP") "✓ ليرة سورية" else "ليرة سورية")
                    }
                    TextButton(onClick = {
                        priceCurrencyCode = "USD"
                        currencyCorrectionReason = if (editingProduct?.priceCurrencyCode != null && editingProduct.priceCurrencyCode != "USD") {
                            "تصحيح خطأ في اختيار عملة المنتج"
                        } else ""
                    }) {
                        Text(if (priceCurrencyCode == "USD") "✓ دولار أمريكي" else "دولار أمريكي")
                    }
                }
                if (editingProduct != null && priceCurrencyCode != editingProduct.priceCurrencyCode) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = activePalette.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("تصحيح عملة المنتج", color = Ink, fontWeight = FontWeight.Bold)
                            Text(
                                "سيبقى سعر الشراء وسعر البيع بالقيم الرقمية نفسها، ولن يتم تحويلهما بسعر الصرف. ستُسجل حركة تصحيح للرصيد الحالي دون تغيير الكمية، وتبقى الفواتير وحركات المخزون السابقة كما هي.",
                                color = MutedText,
                                fontSize = 12.sp
                            )
                            OutlinedTextField(
                                value = currencyCorrectionReason,
                                onValueChange = { currencyCorrectionReason = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("سبب التصحيح *") },
                                minLines = 2
                            )
                        }
                    }
                }
                if (editingId == null) {
                    OutlinedTextField(openingStock, { openingStock = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الرصيد الافتتاحي") }, singleLine = true)
                }
                OutlinedTextField(
                    lowStockThreshold,
                    { lowStockThreshold = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("حد تنبيه انخفاض المخزون (0 لتعطيل التنبيه)") },
                    singleLine = true
                )
                if (editingId != null) {
                    val currentStock = products.firstOrNull { it.id == editingId }?.stockQuantity ?: "—"
                    Text("الرصيد الحالي: $currentStock — يُعدّل عبر حركات المخزون وليس من بطاقة المنتج.", color = MutedText, fontSize = 12.sp)
                }
                OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth().testTag("product-note"), label = { Text("ملاحظات") }, minLines = 2)

                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            message = null
                            try {
                                val wasEditing = editingId != null
                                if (wasEditing) {
                                    val id = editingId ?: return@launch
                                    val updated = repository.updateProduct(
                                        id = id,
                                        sku = sku,
                                        name = name,
                                        unit = unit,
                                        purchaseCost = purchaseCost,
                                        salePrice = salePrice,
                                        note = note,
                                        priceCurrencyCode = priceCurrencyCode,
                                        categoryId = selectedCategoryId,
                                        lowStockThreshold = lowStockThreshold,
                                        currencyCorrectionReason = if (editingProduct != null && editingProduct.priceCurrencyCode != priceCurrencyCode) currencyCorrectionReason else null,
                                        currencyCorrectionExchangeRate = context.getSharedPreferences(
                                            "good_girl_settings",
                                            android.content.Context.MODE_PRIVATE
                                        ).getString("usd_syp_rate", "1") ?: "1"
                                    )
                                    check(updated) { "تعذر العثور على المنتج لتحديثه" }
                                } else {
                                    val newProductId = repository.addProduct(
                                        sku = sku,
                                        name = name,
                                        unit = unit,
                                        purchaseCost = purchaseCost,
                                        salePrice = salePrice,
                                        openingStock = openingStock,
                                        note = note,
                                        priceCurrencyCode = priceCurrencyCode,
                                        categoryId = selectedCategoryId,
                                        lowStockThreshold = lowStockThreshold,
                                        openingExchangeRate = if (priceCurrencyCode == "SYP") "1" else (
                                            context.getSharedPreferences(
                                                "good_girl_settings",
                                                android.content.Context.MODE_PRIVATE
                                            ).getString("usd_syp_rate", "1") ?: "1"
                                        )
                                    )
                                    val createdBarcode = barcodeRepository.createInternalBarcode(newProductId)
                                    barcodeProductId = newProductId
                                    barcodeMessage = "تم إنشاء الباركود الداخلي: " + createdBarcode.barcodeValue
                                }
                                resetForm()
                                message = if (wasEditing) "تم تحديث بيانات المنتج بنجاح، دون تغيير حركاته السابقة" else "تم حفظ المنتج وإنشاء باركوده الداخلي بنجاح"
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر حفظ المنتج"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSaving) "جارٍ الحفظ..." else if (editingId != null) "حفظ التعديلات" else "حفظ المنتج")
                }
                message?.let {
                    Text(
                        it,
                        color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                        fontSize = 13.sp
                    )
                }
                if (editingId != null) {
                    TextButton(onClick = { resetForm(); message = null }) { Text("إلغاء التعديل") }
                }
            }
        }


        val adjustingProduct = products.firstOrNull { it.id == adjustingProductId }
        val barcodeProduct = products.firstOrNull { it.id == barcodeProductId }
        if (barcodeProduct != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("إدارة باركود: " + barcodeProduct.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (barcodeEntries.isEmpty()) {
                        Text("لا يوجد باركود مسجل لهذه المادة بعد.", color = MutedText, fontSize = 12.sp)
                    } else {
                        barcodeEntries.forEach { entry ->
                            Text(
                                entry.barcodeValue + " — " +
                                    (if (entry.origin == "INTERNAL") "رمز داخلي" else "باركود أصلي") +
                                    " — " + entry.format,
                                color = Ink,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                isSavingBarcode = true
                                barcodeMessage = null
                                try {
                                    val created = barcodeRepository.createInternalBarcode(barcodeProduct.id)
                                    barcodeEntries = database.productBarcodeDao().getForProduct(barcodeProduct.id)
                                    barcodeMessage = "الباركود الداخلي: " + created.barcodeValue
                                } catch (error: Exception) {
                                    barcodeMessage = error.message ?: "تعذر إنشاء الباركود"
                                } finally {
                                    isSavingBarcode = false
                                }
                            }
                        },
                        enabled = !isSavingBarcode && barcodeEntries.none { it.origin == "INTERNAL" },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (isSavingBarcode) "جارٍ إنشاء الباركود..." else "إنشاء باركود داخلي") }
                    OutlinedTextField(
                        value = barcodeInput,
                        onValueChange = { barcodeInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("إدخال باركود المنتج الموجود") },
                        singleLine = true
                    )
                    Box {
                        Button(onClick = { barcodeFormatMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                when (barcodeFormat) {
                                    "EAN_13" -> "الصيغة: EAN-13"
                                    "EAN_8" -> "الصيغة: EAN-8"
                                    "UPC_A" -> "الصيغة: UPC-A"
                                    else -> "الصيغة: Code 128"
                                }
                            )
                        }
                        DropdownMenu(
                            expanded = barcodeFormatMenuExpanded,
                            onDismissRequest = { barcodeFormatMenuExpanded = false }
                        ) {
                            listOf(
                                "EAN_13" to "EAN-13",
                                "EAN_8" to "EAN-8",
                                "UPC_A" to "UPC-A",
                                "CODE_128" to "Code 128"
                            ).forEach { (format, title) ->
                                DropdownMenuItem(
                                    text = { Text(title) },
                                    onClick = {
                                        barcodeFormat = format
                                        barcodeFormatMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                isSavingBarcode = true
                                barcodeMessage = null
                                try {
                                    barcodeRepository.registerOriginalBarcode(
                                        productId = barcodeProduct.id,
                                        value = barcodeInput,
                                        format = barcodeFormat
                                    )
                                    barcodeEntries = database.productBarcodeDao().getForProduct(barcodeProduct.id)
                                    barcodeInput = ""
                                    barcodeMessage = "تم ربط الباركود بالمادة بنجاح"
                                } catch (error: Exception) {
                                    barcodeMessage = error.message ?: "تعذر ربط الباركود"
                                } finally {
                                    isSavingBarcode = false
                                }
                            }
                        },
                        enabled = !isSavingBarcode && barcodeInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("حفظ وربط الباركود") }
                    TextButton(
                        onClick = { showBarcodeScanner = true },
                        enabled = !isSavingBarcode,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("مسح باركود بالكاميرا وربطه") }
                    Box {
                        Button(
                            onClick = { barcodeLabelLayoutExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "حجم الملصق: " + when (barcodeLabelLayout) {
                                    "LARGE" -> "كبير (2 × 6)"
                                    "SMALL" -> "صغير (4 × 10)"
                                    else -> "متوسط (3 × 8)"
                                }
                            )
                        }
                        DropdownMenu(
                            expanded = barcodeLabelLayoutExpanded,
                            onDismissRequest = { barcodeLabelLayoutExpanded = false }
                        ) {
                            listOf(
                                "LARGE" to "كبير — 2 أعمدة × 6 صفوف",
                                "MEDIUM" to "متوسط — 3 أعمدة × 8 صفوف",
                                "SMALL" to "صغير — 4 أعمدة × 10 صفوف"
                            ).forEach { (layout, title) ->
                                DropdownMenuItem(
                                    text = { Text(title) },
                                    onClick = {
                                        barcodeLabelLayout = layout
                                        barcodeLabelLayoutExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = barcodeLabelCopies,
                        onValueChange = { barcodeLabelCopies = it.filter { digit -> digit in '0'..'9' }.take(3) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("عدد النسخ لكل باركود") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("إظهار سعر البيع على الملصق", color = Ink, fontSize = 13.sp)
                        Switch(checked = includeBarcodePrice, onCheckedChange = { includeBarcodePrice = it })
                    }
                    Button(
                        onClick = {
                            pendingBarcodeLabelProductId = barcodeProduct.id
                            val safeName = barcodeProduct.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(30)
                            barcodeLabelPdfLauncher.launch("GoodGirl_Labels_$safeName.pdf")
                        },
                        enabled = !isExportingBarcodeLabels &&
                            barcodeEntries.isNotEmpty() &&
                            (barcodeLabelCopies.toIntOrNull() ?: 0) in 1..200,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isExportingBarcodeLabels) "جارٍ تجهيز الملصقات..." else "حفظ ملصقات PDF للطباعة")
                    }
                    barcodeMessage?.let {
                        Text(it, color = if (it.startsWith("تم") || it.startsWith("الباركود الداخلي")) SoftGreen else SoftRed, fontSize = 12.sp)
                    }
                    TextButton(onClick = { barcodeProductId = null }) { Text("إغلاق إدارة الباركود") }
                }
            }
        }

        val adjustmentDeltaPreview = if (stocktakeMode) {
            val current = adjustingProduct?.stockQuantity?.toBigDecimalOrNull()
            val counted = countedQuantity.trim().toBigDecimalOrNull()
            if (current != null && counted != null) counted.subtract(current) else null
        } else {
            adjustmentDelta.trim().toBigDecimalOrNull()
        }
        val isStockDecrease = adjustmentDeltaPreview?.signum() == -1
        val requiresIncomingCost = adjustmentDeltaPreview?.signum() == 1
        if (adjustingProduct != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        (if (stocktakeMode) "جرد مخزون: " else "حركة مخزون: ") + adjustingProduct.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Ink
                    )
                    Text(
                        "الرصيد الحالي: " + adjustingProduct.stockQuantity + " " + adjustingProduct.baseUnit,
                        color = BrandBlue,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = { stocktakeMode = false }) {
                            Text(if (!stocktakeMode) "✓ حركة إضافة أو سحب" else "حركة إضافة أو سحب")
                        }
                        TextButton(onClick = {
                            stocktakeMode = true
                            countedQuantity = adjustingProduct.stockQuantity
                        }) {
                            Text(if (stocktakeMode) "✓ جرد فعلي" else "جرد فعلي")
                        }
                    }
                    if (stocktakeMode) {
                        Text(
                            "أدخل الكمية الموجودة فعلياً بعد العدّ؛ سيحسب التطبيق الفرق ويسجّل حركة تسوية تلقائياً.",
                            color = MutedText,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            countedQuantity,
                            { countedQuantity = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("الكمية الفعلية بعد الجرد") },
                            singleLine = true
                        )
                    } else {
                        Text(
                            "اكتب كمية موجبة للإضافة أو سالبة للسحب، مثل 5 أو -2.",
                            color = MutedText,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            adjustmentDelta,
                            { adjustmentDelta = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("كمية الحركة (+ إضافة / - سحب)") },
                            singleLine = true
                        )
                    }
                    Text(
                        when {
                            isStockDecrease -> "سيُسجّل النقص بآخر تكلفة شراء معتمدة، دون تغيير تكلفة الشراء الحالية."
                            requiresIncomingCost == true -> "ستُقيّم الزيادة بآخر تكلفة شراء معتمدة، ولن تتغير تكلفة الشراء الحالية للمادة."
                            stocktakeMode && adjustmentDeltaPreview?.signum() == 0 -> "الكمية الفعلية تطابق الرصيد المسجل؛ لن تُنشأ حركة."
                            else -> "ستُقيّم حركة المخزون بآخر تكلفة شراء معتمدة، دون تغييرها."
                        },
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    Text(
                        "كلفة التقييم المعتمدة: ${adjustingProduct.purchaseCost} ${adjustingProduct.priceCurrencyCode} للوحدة",
                        color = BrandBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        adjustmentNote,
                        { adjustmentNote = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("سبب الحركة أو ملاحظات") },
                        minLines = 2
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                isSavingStock = true
                                stockMessage = null
                                try {
                                    val noteToSave = (
                                        (if (stocktakeMode) "جرد فعلي للمخزون" else "تسوية مخزون يدوية") +
                                            if (adjustmentNote.isBlank()) "" else " — " + adjustmentNote.trim()
                                        )
                                    if (stocktakeMode) {
                                        val result = stockRepository.reconcileStocktake(
                                            productId = adjustingProduct.id,
                                            countedQuantity = countedQuantity,
                                            note = noteToSave,
                                            exchangeRateSnapshot = if (adjustingProduct.priceCurrencyCode == "SYP") "1" else (
                                            context.getSharedPreferences(
                                                "good_girl_settings",
                                                android.content.Context.MODE_PRIVATE
                                            ).getString("usd_syp_rate", "1") ?: "1"
                                        )
                                        )
                                        stockMessage = if (result.adjustmentDelta == "0") {
                                            "تم التحقق من الجرد: الكمية مطابقة للرصيد المسجل، ولم تكن هناك حاجة إلى تسوية."
                                        } else {
                                            "تم حفظ الجرد وتسوية المخزون إلى " + result.resultingBalance
                                        }
                                        adjustingProductId = null
                                    } else {
                                        val deltaToSave = StockInputRules.normalizeDelta(adjustmentDelta)
                                        val newBalance = stockRepository.adjustStock(
                                            productId = adjustingProduct.id,
                                            quantityDelta = deltaToSave,
                                            note = noteToSave,
                                            exchangeRateSnapshot = if (adjustingProduct.priceCurrencyCode == "SYP") "1" else (
                                            context.getSharedPreferences(
                                                "good_girl_settings",
                                                android.content.Context.MODE_PRIVATE
                                            ).getString("usd_syp_rate", "1") ?: "1"
                                        )
                                        )
                                        stockMessage = "تم تحديث الرصيد إلى " + newBalance
                                        adjustingProductId = null
                                    }
                                } catch (error: Exception) {
                                    stockMessage = error.message ?: "تعذر تسجيل حركة المخزون"
                                } finally {
                                    isSavingStock = false
                                }
                            }
                        },
                        enabled = !isSavingStock,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isSavingStock) "جارٍ الحفظ..."
                            else if (stocktakeMode) "حفظ نتيجة الجرد وتسوية المخزون"
                            else "حفظ حركة المخزون"
                        )
                    }
                    TextButton(onClick = { adjustingProductId = null; stockMessage = null }) {
                        Text("إلغاء")
                    }
                }
            }
        }
        stockMessage?.let {
            Text(
                it,
                color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                fontSize = 13.sp
            )
        }

        val lowStockProducts = products.filter {
            ProductInputRules.isLowStock(it.stockQuantity, it.lowStockThreshold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (showArchivedProducts) "المنتجات المؤرشفة (${archivedProducts.size})" else "قائمة المنتجات (${products.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            TextButton(onClick = {
                showArchivedProducts = !showArchivedProducts
                searchQuery = ""
                showLowStockOnly = false
            }) {
                Text(if (showArchivedProducts) "عرض النشطة" else "عرض المؤرشفة")
            }
        }
        if (!showArchivedProducts && lowStockProducts.isNotEmpty()) {
            Text(
                "مواد منخفضة المخزون: " + lowStockProducts.size,
                color = SoftRed,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        OutlinedTextField(
            searchQuery,
            { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("بحث باسم المنتج أو الرمز أو التصنيف") },
            singleLine = true
        )
        if (!showArchivedProducts) {
            TextButton(
                onClick = { showInventoryLookupScanner = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("مسح الباركود للعثور على المادة وفتح الجرد") }
            TextButton(onClick = { showLowStockOnly = !showLowStockOnly }) {
                Text(if (showLowStockOnly) "عرض جميع المنتجات" else "عرض المواد منخفضة المخزون فقط")
            }
            TextButton(
                onClick = {
                    isBulkBarcodeSelectionMode = !isBulkBarcodeSelectionMode
                    bulkBarcodeSelection = emptyMap()
                    barcodeMessage = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isBulkBarcodeSelectionMode) "إلغاء تحديد الطباعة الجماعية" else "تحديد مواد لطباعة الباركود جماعياً")
            }
        }
        val normalizedSearch = searchQuery.trim().lowercase()
        val visibleProducts = products.filter { product ->
            val categoryName = categories.firstOrNull { it.id == product.categoryId }?.name.orEmpty()
            val matchesSearch = normalizedSearch.isBlank() ||
                product.name.lowercase().contains(normalizedSearch) ||
                product.sku.lowercase().contains(normalizedSearch) ||
                categoryName.lowercase().contains(normalizedSearch)
            val matchesStock = !showLowStockOnly ||
                ProductInputRules.isLowStock(product.stockQuantity, product.lowStockThreshold)
            matchesSearch && matchesStock
        }
        if (showArchivedProducts) {
            val filteredArchivedProducts = archivedProducts.filter { product ->
                normalizedSearch.isBlank() ||
                    product.name.contains(normalizedSearch, ignoreCase = true) ||
                    product.sku.contains(normalizedSearch, ignoreCase = true)
            }
            if (filteredArchivedProducts.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Text(
                        if (archivedProducts.isEmpty()) "لا توجد منتجات مؤرشفة." else "لا توجد مواد مؤرشفة مطابقة للبحث.",
                        modifier = Modifier.padding(18.dp),
                        color = MutedText
                    )
                }
            } else {
                filteredArchivedProducts.forEach { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(product.name, color = Ink, fontWeight = FontWeight.Bold)
                                Text(
                                    "مؤرشف · الرصيد المحفوظ: ${product.stockQuantity} ${product.baseUnit}",
                                    color = MutedText,
                                    fontSize = 12.sp
                                )
                                if (product.sku.isNotBlank()) {
                                    Text("الرمز: ${product.sku}", color = MutedText, fontSize = 11.sp)
                                }
                            }
                            TextButton(
                                enabled = !isChangingProductLifecycle,
                                onClick = {
                                    scope.launch {
                                        isChangingProductLifecycle = true
                                        try {
                                            val restored = repository.restoreProduct(product.id)
                                            message = if (restored) "تمت استعادة المنتج وإعادته إلى قائمة المنتجات النشطة." else "تعذرت استعادة المنتج."
                                        } catch (error: Exception) {
                                            message = error.message ?: "تعذرت استعادة المنتج."
                                        } finally {
                                            isChangingProductLifecycle = false
                                        }
                                    }
                                }
                            ) { Text("استعادة") }
                        }
                    }
                }
            }
        } else if (products.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Text("لا توجد منتجات مسجلة بعد. أضف أول منتج من النموذج أعلاه.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else if (visibleProducts.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Text("لا توجد منتجات مطابقة لمعايير البحث أو التصفية.", modifier = Modifier.padding(18.dp), color = MutedText)
            }
        } else if (isBulkBarcodeSelectionMode) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("الطباعة الجماعية للباركود", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(
                        "حدد المواد المطلوبة، ثم اكتب عدد النسخ لكل مادة. ستُجمع جميع الملصقات في ملف PDF واحد.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    Text("المواد المحددة: ${bulkBarcodeSelection.size}", color = Ink, fontWeight = FontWeight.SemiBold)
                    visibleProducts.forEach { product ->
                        val selectedCopies = bulkBarcodeSelection[product.id]
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = activePalette.background)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = selectedCopies != null,
                                    onCheckedChange = { checked ->
                                        bulkBarcodeSelection = if (checked) {
                                            bulkBarcodeSelection + (product.id to "1")
                                        } else {
                                            bulkBarcodeSelection - product.id
                                        }
                                    }
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(product.name, color = Ink, fontWeight = FontWeight.Bold)
                                    if (product.sku.isNotBlank()) {
                                        Text("الرمز: ${product.sku}", color = MutedText, fontSize = 11.sp)
                                    }
                                    if (selectedCopies != null) {
                                        OutlinedTextField(
                                            value = selectedCopies,
                                            onValueChange = { value ->
                                                bulkBarcodeSelection = bulkBarcodeSelection +
                                                    (product.id to value.filter { it in '0'..'9' }.take(3))
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            label = { Text("عدد النسخ لكل باركود") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            pendingBulkBarcodeLabelProductIds = bulkBarcodeSelection.keys.toList()
                            barcodeMessage = null
                            bulkBarcodeLabelPdfLauncher.launch("GoodGirl_Bulk_Labels.pdf")
                        },
                        enabled = !isExportingBarcodeLabels &&
                            bulkBarcodeSelection.isNotEmpty() &&
                            bulkBarcodeSelection.values.all { (it.toIntOrNull() ?: 0) in 1..200 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isExportingBarcodeLabels) "جارٍ تجهيز PDF..." else "حفظ جميع الملصقات في PDF واحد")
                    }
                    barcodeMessage?.let {
                        Text(
                            it,
                            color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(
                        onClick = {
                            isBulkBarcodeSelectionMode = false
                            bulkBarcodeSelection = emptyMap()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إلغاء") }
                }
            }
        } else {
            visibleProducts.forEach { product ->
                ProductListItem(
                    product,
                    categoryName = categories.firstOrNull { it.id == product.categoryId }?.name,
                    isLowStock = ProductInputRules.isLowStock(product.stockQuantity, product.lowStockThreshold),
                    onEdit = { startEditing(product) },
                    onStockAdjustment = { startStockAdjustment(product) },
                    onManageUnits = { onManageUnits(product.id) },
                    onManageBarcodes = { barcodeProductId = product.id },
                    onViewHistory = { onViewHistory(product.id) },
                    onArchiveOrDelete = {
                        if (hasUnsavedProductChanges) {
                            message = "احفظ أو ألغِ التعديل الحالي قبل حذف المنتج أو أرشفته."
                        } else {
                            pendingProductRemovalId = product.id
                        }
                    }
                )
            }
        }
    }
    if (showInventoryLookupScanner) {
        Dialog(
            onDismissRequest = { showInventoryLookupScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = activePalette.background) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { value, _ ->
                        scope.launch {
                            try {
                                val product = barcodeRepository.findProductByBarcode(value)
                                    ?.takeIf { it.isActive }
                                    ?: throw IllegalArgumentException("لا توجد مادة فعالة مرتبطة بهذا الباركود")
                                if (hasUnsavedProductChanges) {
                                    throw IllegalStateException("احفظ أو ألغِ مسودة المادة الحالية قبل فتح الجرد بالباركود")
                                }
                                searchQuery = product.name
                                startStockAdjustment(product)
                                stocktakeMode = true
                                countedQuantity = product.stockQuantity
                                stockMessage = "تم العثور على " + product.name + "؛ أدخل الكمية الفعلية لإكمال الجرد."
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر العثور على المادة بالباركود"
                            } finally {
                                showInventoryLookupScanner = false
                            }
                        }
                    },
                    onClose = { showInventoryLookupScanner = false }
                )
            }
        }
    }

    if (pendingProductRemovalId != null) {
        val target = products.firstOrNull { it.id == pendingProductRemovalId }
        AlertDialog(
            onDismissRequest = {
                if (!isChangingProductLifecycle) pendingProductRemovalId = null
            },
            title = { Text("حذف المنتج أو أرشفته") },
            text = {
                Text(
                    "سيتم حذف ${target?.name ?: "المنتج"} نهائياً فقط إذا لم تكن له أي فواتير أو حركات مخزون أو رصيد تاريخي. إذا كان له سجل محاسبي، فسيتم أرشفته مع الاحتفاظ بتاريخه ويمكن استعادته لاحقاً."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isChangingProductLifecycle,
                    onClick = {
                        val id = pendingProductRemovalId ?: return@TextButton
                        scope.launch {
                            isChangingProductLifecycle = true
                            try {
                                when (repository.removeOrArchiveProduct(id)) {
                                    com.goodgirl.accounting.data.ProductRemovalResult.DELETED -> {
                                        message = "تم حذف المنتج لعدم وجود سجل محاسبي أو حركات مرتبطة به."
                                        if (editingId == id) resetForm()
                                    }
                                    com.goodgirl.accounting.data.ProductRemovalResult.ARCHIVED -> {
                                        message = "تمت أرشفة المنتج مع الاحتفاظ بالفواتير وحركات المخزون وسجله."
                                        if (editingId == id) resetForm()
                                        if (adjustingProductId == id) {
                                            adjustingProductId = null
                                            stocktakeMode = false
                                            stockMessage = null
                                        }
                                    }
                                }
                                pendingProductRemovalId = null
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر حذف المنتج أو أرشفته."
                            } finally {
                                isChangingProductLifecycle = false
                            }
                        }
                    }
                ) { Text(if (isChangingProductLifecycle) "جارٍ التنفيذ..." else "تأكيد") }
            },
            dismissButton = {
                TextButton(
                    enabled = !isChangingProductLifecycle,
                    onClick = { pendingProductRemovalId = null }
                ) { Text("إلغاء") }
            }
        )
    }

    if (showBarcodeScanner && barcodeProductId != null) {
        Dialog(
            onDismissRequest = { showBarcodeScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = activePalette.background) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { value, format ->
                        scope.launch {
                            val productId = barcodeProductId
                            try {
                                if (productId == null) error("اختر مادة أولاً")
                                barcodeRepository.registerOriginalBarcode(productId, value, format)
                                barcodeEntries = database.productBarcodeDao().getForProduct(productId)
                                barcodeMessage = "تم مسح الباركود وربطه بالمادة بنجاح"
                            } catch (error: Exception) {
                                barcodeMessage = error.message ?: "تعذر ربط الباركود المقروء"
                            } finally {
                                showBarcodeScanner = false
                            }
                        }
                    },
                    onClose = { showBarcodeScanner = false }
                )
            }
        }
    }
}

@Composable
private fun ProductListItem(
    product: ProductEntity,
    categoryName: String?,
    isLowStock: Boolean,
    onEdit: () -> Unit,
    onStockAdjustment: () -> Unit,
    onManageUnits: () -> Unit,
    onManageBarcodes: () -> Unit,
    onViewHistory: () -> Unit,
    onArchiveOrDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                product.name,
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProductActionItem(
                    icon = Icons.Filled.Edit,
                    label = "تعديل",
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                )
                ProductActionItem(
                    icon = Icons.Filled.Inventory,
                    label = "المخزون",
                    onClick = onStockAdjustment,
                    modifier = Modifier.weight(1f)
                )
                ProductActionItem(
                    icon = Icons.Filled.Straighten,
                    label = "الوحدات",
                    onClick = onManageUnits,
                    modifier = Modifier.weight(1f)
                )
                ProductActionItem(
                    icon = Icons.Filled.QrCodeScanner,
                    label = "باركود",
                    onClick = onManageBarcodes,
                    modifier = Modifier.weight(1f)
                )
                ProductActionItem(
                    icon = Icons.Filled.History,
                    label = "السجل",
                    onClick = onViewHistory,
                    modifier = Modifier.weight(1f)
                )
            }
            if (product.sku.isNotBlank()) {
                Text("الرمز: ${product.sku}", color = MutedText, fontSize = 12.sp)
            }
            if (!categoryName.isNullOrBlank()) {
                Text("التصنيف: " + categoryName, color = MutedText, fontSize = 12.sp)
            }
            if (isLowStock) {
                Text("تنبيه: المخزون منخفض", color = SoftRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "الرصيد: ${product.stockQuantity} ${product.baseUnit}",
                    color = BrandBlue,
                    fontSize = 13.sp
                )
                Text(
                    "سعر البيع: ${product.salePrice} ${product.priceCurrencyCode}",
                    color = SoftGreen,
                    fontSize = 13.sp
                )
            }
            Text(
                "الكلفة: ${product.purchaseCost} ${product.priceCurrencyCode}",
                color = MutedText,
                fontSize = 12.sp
            )
            TextButton(
                onClick = onArchiveOrDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("حذف / أرشفة المنتج", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ProductActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick)
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 2.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = BrandBlue,
            modifier = Modifier.size(18.dp)
        )
        Text(
            label,
            color = Ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}


private data class DailySaleRow(
    val invoiceId: String,
    val invoiceNumber: String,
    val issuedAt: Long,
    val productName: String,
    val productCode: String,
    val quantity: String,
    val unitName: String,
    val unitPrice: String,
    val currencyCode: String,
    val netSales: BigDecimal,
    val profit: BigDecimal,
    val customerName: String,
    val remaining: String,
    val expenses: String,
    val note: String
)

private data class PendingDailySaleLine(
    val id: String,
    val productId: String,
    val productName: String,
    val quantity: String,
    val unitName: String,
    val unitFactor: String,
    val unitPrice: String,
    val purchaseCostSnapshot: String?,
    val discount: String,
    val currencyCode: String,
    val exchangeRate: String,
    val paidAmount: String,
    val customerId: String?,
    val note: String,
    val issuedAt: Long,
    val expenses: List<DailySalesDraftExpenseEntity> = emptyList()
)

private fun PendingDailySaleLine.toDraftEntity(lineOrder: Int) = DailySalesDraftLineEntity(
    id = id,
    draftId = DailySalesDraftRepository.ACTIVE_DRAFT_ID,
    lineOrder = lineOrder,
    productId = productId,
    productNameSnapshot = productName,
    quantity = quantity,
    unitName = unitName,
    unitFactor = unitFactor,
    unitPrice = unitPrice,
    purchaseCostSnapshot = purchaseCostSnapshot,
    discount = discount,
    currencyCode = currencyCode,
    exchangeRate = exchangeRate,
    paidAmount = paidAmount,
    customerId = customerId,
    note = note,
    issuedAt = issuedAt
)

private fun DailySalesDraftLineEntity.toPendingLine(
    expenses: List<DailySalesDraftExpenseEntity> = emptyList()
) = PendingDailySaleLine(
    id = id,
    productId = productId,
    productName = productNameSnapshot,
    quantity = quantity,
    unitName = unitName,
    unitFactor = unitFactor,
    unitPrice = unitPrice,
    purchaseCostSnapshot = purchaseCostSnapshot,
    discount = discount,
    currencyCode = currencyCode,
    exchangeRate = exchangeRate,
    paidAmount = paidAmount,
    customerId = customerId,
    note = note,
    issuedAt = issuedAt,
    expenses = expenses
)

@Composable
private fun DailySalesScreen(
    onBack: () -> Unit,
    onOpenFullInvoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onUnsavedChangesChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { AccountingDatabase.getInstance(context) }
    val dailySalesDraftRepository = remember(database) { DailySalesDraftRepository(database) }
    val dailySalesBarcodeRepository = remember(database) { ProductBarcodeRepository(database) }
    val dailySalesPartyRepository = remember(database) { PartyRepository(database) }
    val invoices by database.invoiceDao().observeAll().collectAsState(initial = emptyList())
    val invoiceLines by database.invoiceDao().observeAllLines().collectAsState(initial = emptyList())
    val ledgerEntries by database.ledgerDao().observeAll().collectAsState(initial = emptyList())
    val stockCostAudits by database.stockCostRecalculationAuditDao().observeAll().collectAsState(initial = emptyList())
    val stockCostAuditItems by database.stockCostRecalculationItemDao().observeAll().collectAsState(initial = emptyList())
    val effectiveCostsByLineId = remember(stockCostAudits, stockCostAuditItems) {
        val auditById = stockCostAudits.associateBy { it.id }
        stockCostAuditItems
            .groupBy { it.sourceId }
            .mapValues { (_, items) ->
                items.maxWithOrNull(
                    compareBy<com.goodgirl.accounting.data.local.StockCostRecalculationItemEntity> {
                        auditById[it.auditId]?.createdAt ?: Long.MIN_VALUE
                    }.thenBy { it.auditId }
                )!!.newUnitCost
            }
    }
    val products by database.productDao().observeActiveProducts().collectAsState(initial = emptyList())
    val allProducts by database.productDao().observeAllProducts().collectAsState(initial = emptyList())
    val categories by database.categoryDao().observeAll().collectAsState(initial = emptyList())
    val customers by database.partyDao().observeByKind("CUSTOMER").collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var selectedDay by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var selectedProductNameSnapshot by remember { mutableStateOf("") }
    var selectedPurchaseCostSnapshot by remember { mutableStateOf<String?>(null) }
    var currentCurrencyCode by remember { mutableStateOf("SYP") }
    var selectedUnitName by remember { mutableStateOf<String?>(null) }
    var selectedPartyId by remember { mutableStateOf<String?>(null) }
    var productMenuExpanded by remember { mutableStateOf(false) }
    var productSearchQuery by remember { mutableStateOf("") }
    var selectedProductCategoryId by remember { mutableStateOf<String?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var unitMenuExpanded by remember { mutableStateOf(false) }
    var partyMenuExpanded by remember { mutableStateOf(false) }
    var quantity by remember { mutableStateOf("1") }
    var salePrice by remember { mutableStateOf("0") }
    var lineDiscount by remember { mutableStateOf("0") }
    var exchangeRate by remember {
        mutableStateOf(context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE).getString("usd_syp_rate", "1") ?: "1")
    }
    var paidAmount by remember { mutableStateOf("") }
    var paidAmountTouched by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    val pendingDailySales = remember { mutableStateListOf<PendingDailySaleLine>() }
    var isDraftLoaded by remember { mutableStateOf(false) }
    var canPersistDraft by remember { mutableStateOf(false) }
    var isDraftPersisted by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var editingDraftLineId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var showMaterialPicker by remember { mutableStateOf(false) }
    var showDailySalesReview by remember { mutableStateOf(false) }
    var showSaleEditor by remember { mutableStateOf(false) }
    var inlinePartyMenuExpanded by remember { mutableStateOf(false) }
    var showCreateCustomer by remember { mutableStateOf(false) }
    var showExpenseEditor by remember { mutableStateOf(false) }
    var expenseEditingLineId by remember { mutableStateOf<String?>(null) }
    var editingExpenses by remember { mutableStateOf<List<DailySalesDraftExpenseEntity>>(emptyList()) }
    var expenseDescription by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseCurrencyCode by remember { mutableStateOf("SYP") }
    var expenseExchangeRate by remember { mutableStateOf("1") }
    var expenseMessage by remember { mutableStateOf<String?>(null) }
    var showDailySalesBarcodeScanner by remember { mutableStateOf(false) }
    var headerMenuExpanded by remember { mutableStateOf(false) }
    var newCustomerName by remember { mutableStateOf("") }
    var postedSalesSearchQuery by remember { mutableStateOf("") }
    var showDailyReport by remember { mutableStateOf(false) }
    var selectedDailySaleDetails by remember { mutableStateOf<DailySaleRow?>(null) }
    var isExportingDailyReportPdf by remember { mutableStateOf(false) }
    var dailyReportPdfMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(database) {
        try {
            val snapshot = dailySalesDraftRepository.loadSnapshot()
            snapshot.header?.let { saved ->
                selectedDay = saved.selectedDay
                selectedProductId = saved.selectedProductId
                selectedProductNameSnapshot = saved.selectedProductNameSnapshot
                selectedUnitName = saved.selectedUnitName
                productSearchQuery = saved.productSearchQuery
                selectedProductCategoryId = saved.selectedProductCategoryId
                quantity = saved.quantity
                salePrice = saved.salePrice
                lineDiscount = saved.lineDiscount
                currentCurrencyCode = saved.currencyCode
                exchangeRate = saved.exchangeRate
                paidAmount = saved.paidAmount
                paidAmountTouched = saved.paidAmountTouched
                selectedPartyId = saved.selectedPartyId
                note = saved.note
            }
            pendingDailySales.clear()
            val expensesByLineId = snapshot.expenses.groupBy { it.lineId }
            pendingDailySales.addAll(
                snapshot.lines.map { line ->
                    line.toPendingLine(expensesByLineId[line.id].orEmpty())
                }
            )
            canPersistDraft = true
            isDraftPersisted = true
        } catch (error: Exception) {
            message = "تعذر استعادة مسودة المبيعات: " + (error.message ?: "خطأ غير معروف")
        } finally {
            isDraftLoaded = true
        }
    }

    val productUnits by database.productUnitDao()
        .observeForProduct(selectedProductId ?: "")
        .collectAsState(initial = emptyList())
    val filteredProducts = remember(products, productSearchQuery, selectedProductCategoryId) {
        products.filter { product ->
            ProductSearchRules.matches(
                name = product.name,
                sku = product.sku,
                productCategoryId = product.categoryId,
                query = productSearchQuery,
                selectedCategoryId = selectedProductCategoryId
            )
        }
    }
    val selectedProductFromDatabase by database.productDao()
        .observeProduct(selectedProductId ?: "")
        .collectAsState(initial = null)
    val selectedProduct = products.firstOrNull { it.id == selectedProductId } ?: selectedProductFromDatabase
    val selectedUnit = productUnits.firstOrNull { it.unitName == selectedUnitName }
        ?: productUnits.firstOrNull { it.isBaseUnit }

    fun selectDailySalesProduct(product: ProductEntity) {
        if (!product.isActive) {
            message = "لا يمكن استخدام مادة مؤرشفة في مبيعة جديدة."
            return
        }
        val originalEditingLine = editingDraftLineId?.let { id ->
            pendingDailySales.firstOrNull { it.id == id }
        }
        selectedProductId = product.id
        selectedProductNameSnapshot = product.name
        selectedPurchaseCostSnapshot = if (originalEditingLine?.productId == product.id) {
            originalEditingLine.purchaseCostSnapshot ?: product.purchaseCost
        } else {
            product.purchaseCost
        }
        currentCurrencyCode = product.priceCurrencyCode
        selectedUnitName = product.baseUnit
        salePrice = product.salePrice
        lineDiscount = "0"
        exchangeRate = if (product.priceCurrencyCode == "SYP") "1" else {
            context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
                .getString("usd_syp_rate", "1") ?: "1"
        }
        paidAmountTouched = false
        paidAmount = ""
        showMaterialPicker = false
        message = null
    }


    LaunchedEffect(
        isDraftLoaded, canPersistDraft, isSaving, editingDraftLineId, selectedDay, selectedProductId,
        selectedProductNameSnapshot, currentCurrencyCode, selectedUnitName,
        productSearchQuery, selectedProductCategoryId, quantity, salePrice,
        lineDiscount, exchangeRate, paidAmount, paidAmountTouched,
        selectedPartyId, note, pendingDailySales.toList()
    ) {
        if (!isDraftLoaded || !canPersistDraft || isSaving) return@LaunchedEffect
        if (editingDraftLineId != null) {
            // Keep the last committed draft untouched while a saved row is being edited.
            // A process restart therefore restores the original row instead of losing its identity.
            isDraftPersisted = false
            return@LaunchedEffect
        }
        isDraftPersisted = false
        delay(300)
        val header = DailySalesDraftEntity(
            selectedDay = selectedDay,
            selectedProductId = selectedProductId,
            selectedProductNameSnapshot = selectedProductNameSnapshot,
            selectedUnitName = selectedUnitName,
            productSearchQuery = productSearchQuery,
            selectedProductCategoryId = selectedProductCategoryId,
            quantity = quantity,
            salePrice = salePrice,
            lineDiscount = lineDiscount,
            currencyCode = currentCurrencyCode,
            exchangeRate = exchangeRate,
            paidAmount = paidAmount,
            paidAmountTouched = paidAmountTouched,
            selectedPartyId = selectedPartyId,
            note = note,
            updatedAt = System.currentTimeMillis()
        )
        try {
            dailySalesDraftRepository.saveSnapshot(
                header,
                pendingDailySales.mapIndexed { index, line -> line.toDraftEntity(index) },
                pendingDailySales.flatMap { it.expenses }
            )
            isDraftPersisted = true
        } catch (error: Exception) {
            message = "تعذر حفظ مسودة المبيعات: " + (error.message ?: "خطأ غير معروف")
            isDraftPersisted = false
        }
    }

    val enteredQuantity = runCatching { BigDecimal(quantity.trim()) }.getOrDefault(BigDecimal.ZERO)
    val enteredPrice = runCatching { BigDecimal(salePrice.trim()) }.getOrDefault(BigDecimal.ZERO)
    val enteredDiscount = runCatching { BigDecimal(lineDiscount.trim()) }.getOrDefault(BigDecimal.ZERO)
    val previewGross = enteredQuantity.multiply(enteredPrice)
    val previewSales = previewGross.subtract(enteredDiscount).max(BigDecimal.ZERO)
    val unitFactor = runCatching { BigDecimal(selectedUnit?.baseFactor ?: "1") }.getOrDefault(BigDecimal.ONE)
    val previewUnitCost = if (editingDraftLineId != null) {
        selectedPurchaseCostSnapshot ?: selectedProduct?.purchaseCost ?: "0"
    } else {
        selectedProduct?.purchaseCost ?: "0"
    }
    val previewCost = enteredQuantity.multiply(unitFactor)
        .multiply(runCatching { BigDecimal(previewUnitCost) }.getOrDefault(BigDecimal.ZERO))
    val previewProfit = previewSales.subtract(previewCost)
    val effectivePaidAmount = if (paidAmountTouched) paidAmount else previewSales.stripTrailingZeros().toPlainString()
    val hasUnsavedDailySaleChanges = hasUnsavedDailySaleDraft(
        DailySaleDraftState(
            hasSelectedProduct = selectedProductId != null,
            hasSelectedParty = selectedPartyId != null,
            quantity = quantity,
            salePrice = salePrice,
            lineDiscount = lineDiscount,
            paidAmountTouched = paidAmountTouched,
            paidAmount = paidAmount,
            note = note,
            pendingLineCount = pendingDailySales.size
        )
    )

    val hasIncompleteCurrentDailySale = hasUnsavedDailySaleDraft(
        DailySaleDraftState(
            hasSelectedProduct = selectedProductId != null,
            hasSelectedParty = selectedPartyId != null,
            quantity = quantity,
            salePrice = salePrice,
            lineDiscount = lineDiscount,
            paidAmountTouched = paidAmountTouched,
            paidAmount = paidAmount,
            note = note,
            pendingLineCount = 0
        )
    )

    fun addDailySalesDraftLine() {
        try {
            val product = selectedProduct ?: throw IllegalArgumentException("اختر المادة أولاً")
            val unit = selectedUnit ?: throw IllegalArgumentException("اختر وحدة قياس صالحة للمادة")
            require(product.isActive) { "لا يمكن تسجيل مبيعة بمادة مؤرشفة" }
            val editingId = editingDraftLineId
            val editingIndex = editingId?.let { id -> pendingDailySales.indexOfFirst { it.id == id } } ?: -1
            if (editingId == null) {
                require(pendingDailySales.size < 100) { "وصلت إلى الحد الأقصى للمسودة (100 سطر)." }
            } else {
                require(editingIndex >= 0) { "السطر المراد تعديله لم يعد موجوداً في المسودة" }
            }
            val cleanQuantity = InvoicePostingRules.normalizePositiveQuantity(quantity)
            val cleanPrice = InvoicePostingRules.normalizeNonNegativeAmount(salePrice, "سعر المبيع")
            val cleanDiscount = InvoicePostingRules.normalizeNonNegativeAmount(lineDiscount, "خصم المبيعة")
            val cleanPaid = InvoicePostingRules.normalizeNonNegativeAmount(effectivePaidAmount, "المبلغ المقبوض")
            val netAmount = InvoicePostingRules.calculateLineTotal(cleanQuantity, cleanPrice, cleanDiscount)
            require(cleanPaid.toBigDecimal() <= netAmount.toBigDecimal()) {
                "المبلغ المقبوض لا يمكن أن يتجاوز إجمالي السطر"
            }
            require(
                netAmount.toBigDecimal().subtract(cleanPaid.toBigDecimal()).compareTo(BigDecimal.ZERO) == 0 ||
                    selectedPartyId != null
            ) { "اختر حساب العميل عند وجود مبلغ آجل" }
            val cleanRate = if (product.priceCurrencyCode == "SYP") "1" else
                InvoicePostingRules.normalizeNonNegativeAmount(exchangeRate, "سعر الصرف")
            require(cleanRate.toBigDecimal() > BigDecimal.ZERO) { "سعر الصرف يجب أن يكون أكبر من صفر" }
            val updatedLine = PendingDailySaleLine(
                id = editingId ?: DailySalesDraftRepository.newLineId(),
                productId = product.id,
                productName = product.name,
                quantity = cleanQuantity,
                unitName = unit.unitName,
                unitFactor = unit.baseFactor,
                unitPrice = cleanPrice,
                purchaseCostSnapshot = if (editingId != null) {
                    selectedPurchaseCostSnapshot ?: product.purchaseCost
                } else {
                    product.purchaseCost
                },
                discount = cleanDiscount,
                currencyCode = product.priceCurrencyCode,
                exchangeRate = cleanRate,
                paidAmount = cleanPaid,
                customerId = selectedPartyId,
                note = note.trim(),
                issuedAt = if (editingId != null) pendingDailySales[editingIndex].issuedAt else dailySalesIssuedAt(
                    selectedDayStartMillis = selectedDay,
                    currentTimeMillis = System.currentTimeMillis()
                ),
                expenses = if (editingId != null) pendingDailySales[editingIndex].expenses else emptyList()
            )
            if (editingId == null) pendingDailySales.add(updatedLine)
            else pendingDailySales[editingIndex] = updatedLine
            editingDraftLineId = null
            selectedProductId = null
            selectedProductNameSnapshot = ""
            selectedPurchaseCostSnapshot = null
            currentCurrencyCode = "SYP"
            selectedUnitName = null
            selectedPartyId = null
            quantity = "1"
            salePrice = "0"
            lineDiscount = "0"
            exchangeRate = context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
                .getString("usd_syp_rate", "1") ?: "1"
            paidAmount = ""
            paidAmountTouched = false
            note = ""
            productSearchQuery = ""
            message = if (editingId != null) {
                "تم حفظ تعديل السطر في المسودة. لم يُرحّل إلى المخزون أو الحسابات بعد."
            } else {
                "تمت إضافة السطر إلى الجدول كمسودة. لم يُرحّل إلى المخزون أو الحسابات بعد."
            }
        } catch (error: Exception) {
            message = error.message ?: "تعذر إضافة السطر إلى المسودة"
        }
    }

    fun beginEditingDailySalesDraftLine(
        pending: PendingDailySaleLine,
        index: Int,
        currentProductCost: String?
    ) {
        if (!isDraftPersisted) {
            message = "انتظر اكتمال حفظ المسودة قبل تعديل السطر."
            return
        }
        if (selectedProductId != null || note.isNotBlank() || paidAmountTouched) {
            message = "احفظ الإدخال الحالي أولاً قبل فتح سطر آخر للتعديل."
            return
        }
        selectedProductId = pending.productId
        selectedProductNameSnapshot = pending.productName
        selectedPurchaseCostSnapshot = pending.purchaseCostSnapshot ?: currentProductCost
        currentCurrencyCode = pending.currencyCode
        selectedUnitName = pending.unitName
        quantity = pending.quantity
        salePrice = pending.unitPrice
        lineDiscount = pending.discount
        exchangeRate = pending.exchangeRate
        paidAmount = pending.paidAmount
        val lineGross = runCatching {
            BigDecimal(pending.quantity).multiply(BigDecimal(pending.unitPrice))
                .subtract(BigDecimal(pending.discount))
        }.getOrDefault(BigDecimal.ZERO)
        paidAmountTouched = runCatching {
            BigDecimal(pending.paidAmount).compareTo(lineGross) != 0
        }.getOrDefault(true)
        selectedPartyId = pending.customerId
        note = pending.note
        selectedProductCategoryId = null
        productSearchQuery = ""
        selectedDay = Calendar.getInstance().apply {
            timeInMillis = pending.issuedAt
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        editingDraftLineId = pending.id
        isDraftPersisted = false
        message = "تعديل السطر رقم ${index + 1}؛ اضغط «حفظ التعديل» بعد الانتهاء."
    }

    fun cancelEditingDailySalesDraftLine() {
        editingDraftLineId = null
        selectedProductId = null
        selectedProductNameSnapshot = ""
        selectedPurchaseCostSnapshot = null
        currentCurrencyCode = "SYP"
        selectedUnitName = null
        selectedPartyId = null
        quantity = "1"
        salePrice = "0"
        lineDiscount = "0"
        exchangeRate = context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
            .getString("usd_syp_rate", "1") ?: "1"
        paidAmount = ""
        paidAmountTouched = false
        note = ""
        productSearchQuery = ""
        message = "تم إلغاء التعديل؛ بقي السطر الأصلي محفوظاً."
    }

    fun beginEditingDailySalesExpenses(pending: PendingDailySaleLine) {
        if (isSaving || !isDraftPersisted || selectedProductId != null || editingDraftLineId != null) {
            message = "احفظ أو ألغِ إدخال السطر الحالي قبل تعديل مصروفات سطر آخر."
            return
        }
        expenseEditingLineId = pending.id
        editingExpenses = pending.expenses
        expenseDescription = ""
        expenseAmount = ""
        expenseCurrencyCode = pending.currencyCode
        expenseExchangeRate = if (pending.currencyCode == "SYP") "1" else pending.exchangeRate
        expenseMessage = null
        showExpenseEditor = true
    }

    fun addDailySalesExpense() {
        try {
            val lineId = expenseEditingLineId ?: throw IllegalArgumentException("اختر سطر مبيعة أولاً")
            require(editingExpenses.size < 50) { "وصلت إلى الحد الأقصى للمصروفات لهذا السطر" }
            val previousCount = pendingDailySales.firstOrNull { it.id == lineId }?.expenses?.size ?: 0
            require(
                pendingDailySales.sumOf { it.expenses.size } - previousCount + editingExpenses.size < 500
            ) { "وصلت إلى الحد الأقصى لمصروفات المسودة" }
            val cleanDescription = expenseDescription.trim()
            require(cleanDescription.isNotEmpty()) { "بيان المصروف مطلوب" }
            require(cleanDescription.length <= 180) { "بيان المصروف طويل جداً" }
            val normalized = CashTransactionRules.normalize(
                amount = expenseAmount,
                currencyCode = expenseCurrencyCode,
                exchangeRate = if (expenseCurrencyCode == "SYP") "1" else expenseExchangeRate
            )
            editingExpenses = editingExpenses + DailySalesDraftExpenseEntity(
                id = UUID.randomUUID().toString(),
                draftId = DailySalesDraftRepository.ACTIVE_DRAFT_ID,
                lineId = lineId,
                description = cleanDescription,
                amount = normalized.amount,
                currencyCode = normalized.currencyCode,
                exchangeRateSnapshot = normalized.exchangeRate,
                createdAt = System.currentTimeMillis()
            )
            expenseDescription = ""
            expenseAmount = ""
            expenseMessage = "تمت إضافة المصروف إلى السطر. احفظ التعديلات لتثبيته في المسودة."
        } catch (error: Exception) {
            expenseMessage = error.message ?: "تعذر إضافة المصروف"
        }
    }

    fun saveDailySalesExpenseEditor() {
        val lineId = expenseEditingLineId
        val index = pendingDailySales.indexOfFirst { it.id == lineId }
        if (index < 0) {
            expenseMessage = "لم يعد سطر المبيعة موجوداً في المسودة."
            return
        }
        pendingDailySales[index] = pendingDailySales[index].copy(expenses = editingExpenses)
        showExpenseEditor = false
        expenseEditingLineId = null
        expenseMessage = null
        isDraftPersisted = false
        message = "تم حفظ مصروفات السطر في المسودة. لم تُرحّل بعد."
    }

    fun cancelDailySalesExpenseEditor() {
        showExpenseEditor = false
        expenseEditingLineId = null
        editingExpenses = emptyList()
        expenseDescription = ""
        expenseAmount = ""
        expenseMessage = null
    }


    fun postPendingDailySales() {
        if (isSaving || pendingDailySales.isEmpty()) return
        if (hasIncompleteCurrentDailySale || editingDraftLineId != null || showExpenseEditor) {
            message = "أكمل أو ألغِ إدخال السطر الحالي ومصروفاته قبل مراجعة الترحيل."
            return
        }
        scope.launch {
            isSaving = true
            message = null
            val totalToPost = pendingDailySales.size
            var postedCount = 0
            try {
                dailySalesDraftRepository.saveSnapshot(
                    DailySalesDraftEntity(
                        selectedDay = selectedDay,
                        selectedProductId = selectedProductId,
                        selectedProductNameSnapshot = selectedProductNameSnapshot,
                        selectedUnitName = selectedUnitName,
                        productSearchQuery = productSearchQuery,
                        selectedProductCategoryId = selectedProductCategoryId,
                        quantity = quantity,
                        salePrice = salePrice,
                        lineDiscount = lineDiscount,
                        currencyCode = currentCurrencyCode,
                        exchangeRate = exchangeRate,
                        paidAmount = paidAmount,
                        paidAmountTouched = paidAmountTouched,
                        selectedPartyId = selectedPartyId,
                        note = note,
                        updatedAt = System.currentTimeMillis()
                    ),
                    pendingDailySales.mapIndexed { index, line -> line.toDraftEntity(index) },
                    pendingDailySales.flatMap { it.expenses }
                )
                while (pendingDailySales.isNotEmpty()) {
                    val pending = pendingDailySales.first()
                    dailySalesDraftRepository.postPendingLine(
                        pending.toDraftEntity(0),
                        pending.expenses
                    )
                    pendingDailySales.removeAt(0)
                    postedCount += 1
                }
                message = "تم ترحيل " + postedCount + " سطراً بنجاح. تم تحديث المخزون والحسابات والتقارير."
            } catch (error: Exception) {
                message = "تم ترحيل " + postedCount + " من أصل " + totalToPost +
                    " سطراً. بقيت السطور غير المرحلة في المسودة. " +
                    (error.message ?: "تعذر إكمال الترحيل")
            } finally {
                // Reconfirm the final (possibly empty) snapshot after posting finishes.
                // This keeps navigation blocked until the debounced draft save is complete.
                isDraftPersisted = false
                isSaving = false
            }
        }
    }

    LaunchedEffect(
        isDraftLoaded, canPersistDraft, isDraftPersisted, editingDraftLineId,
        expenseEditingLineId, showExpenseEditor, isSaving
    ) {
        // Block navigation while a sale is being posted or either editor has unsaved changes.
        onUnsavedChangesChanged(
            isDraftLoaded && canPersistDraft &&
                (isSaving || !isDraftPersisted || editingDraftLineId != null ||
                    showExpenseEditor || expenseEditingLineId != null)
        )
    }

    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val dayBounds = remember(selectedDay) {
        val start = Calendar.getInstance().apply { timeInMillis = selectedDay }
        val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        start.timeInMillis to end.timeInMillis
    }
    val dayLabel = remember(selectedDay) {
        SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(selectedDay))
    }
    val weekdayLabel = remember(selectedDay) {
        SimpleDateFormat("EEEE", Locale("ar")).format(Date(selectedDay))
    }
    val rows = remember(invoices, invoiceLines, dayBounds, effectiveCostsByLineId, customers, ledgerEntries) {
        invoices.asSequence()
            .filter {
                it.kind == "SALE" && it.status == "POSTED" &&
                    it.issuedAt >= dayBounds.first && it.issuedAt < dayBounds.second
            }
            .flatMap { invoice ->
                val lines = invoiceLines.filter { it.invoiceId == invoice.id }
                val lineNetAmounts = lines.map { it.lineTotal.toBigDecimal() }
                val lineDiscountTotal = lines.fold(BigDecimal.ZERO) { total, line ->
                    total.add(line.discount.toBigDecimal())
                }
                val extraInvoiceDiscount = invoice.discount.toBigDecimal()
                    .subtract(lineDiscountTotal).max(BigDecimal.ZERO)
                val allocatedDiscounts = InvoiceDiscountAllocator.allocate(
                    lineNetAmounts,
                    extraInvoiceDiscount
                )
                lines.mapIndexed { index, line ->
                    val netSales = lineNetAmounts[index].subtract(allocatedDiscounts[index])
                    val cost = (effectiveCostsByLineId[line.id] ?: line.unitCostSnapshot).toBigDecimal()
                        .multiply(line.baseQuantity.toBigDecimal())
                    val expensesByCurrency = ledgerEntries
                        .filter {
                            it.sourceType == "DAILY_SALE_EXPENSE" &&
                                it.entryType == "EXPENSE" &&
                                it.sourceId == invoice.id
                        }
                        .groupBy { it.currencyCode }
                        .mapValues { (_, entries) ->
                            entries.fold(BigDecimal.ZERO) { total, entry ->
                                total.add(entry.amount.toBigDecimal())
                            }
                        }
                    DailySaleRow(
                        invoiceId = invoice.id,
                        invoiceNumber = invoice.invoiceNumber,
                        issuedAt = invoice.issuedAt,
                        productName = line.productNameSnapshot,
                        productCode = allProducts.firstOrNull { it.id == line.productId }?.sku.orEmpty(),
                        quantity = line.quantity,
                        unitName = line.unitSnapshot,
                        unitPrice = line.unitPriceSnapshot,
                        currencyCode = invoice.currencyCode,
                        netSales = netSales,
                        profit = netSales.subtract(cost),
                        customerName = customers.firstOrNull { it.id == invoice.partyId }?.name
                            ?: if (invoice.partyId == null) "نقدي" else "عميل غير متاح",
                        remaining = invoice.remaining,
                        expenses = if (expensesByCurrency.isNotEmpty()) formatCurrencyTotals(expensesByCurrency) else "—",
                        note = invoice.note
                    )
                }
            }
            .sortedByDescending { it.issuedAt }
            .toList()
    }
    val operationCount = remember(rows) {
        dailySalesOperationCount(rows.map { it.invoiceId })
    }
    val filteredRows = remember(rows, postedSalesSearchQuery) {
        val query = postedSalesSearchQuery.trim()
        if (query.isBlank()) rows else rows.filter { row ->
            row.productName.contains(query, ignoreCase = true) ||
                row.productCode.contains(query, ignoreCase = true) ||
                row.invoiceNumber.contains(query, ignoreCase = true)
        }
    }
    val invoiceSummaryRowIndices = remember(filteredRows) {
        dailySalesInvoiceSummaryRowIndices(filteredRows.map { it.invoiceId })
    }
    val salesTotals = remember(rows) {
        rows.groupBy { it.currencyCode }.mapValues { (_, items) ->
            items.fold(BigDecimal.ZERO) { total, row -> total.add(row.netSales) }
        }
    }
    val profitTotals = remember(rows) {
        rows.groupBy { it.currencyCode }.mapValues { (_, items) ->
            items.fold(BigDecimal.ZERO) { total, row -> total.add(row.profit) }
        }
    }

    val draftSalesTotals = remember(pendingDailySales.toList()) {
        pendingDailySales.groupBy { it.currencyCode }.mapValues { (_, lines) ->
            lines.fold(BigDecimal.ZERO) { total, line ->
                val net = BigDecimal(line.quantity).multiply(BigDecimal(line.unitPrice))
                    .subtract(BigDecimal(line.discount))
                total.add(net)
            }
        }
    }
    val draftProfitTotals = remember(pendingDailySales.toList()) {
        pendingDailySales.groupBy { it.currencyCode }.mapValues { (_, lines) ->
            lines.fold(BigDecimal.ZERO) { total, line ->
                val sales = BigDecimal(line.quantity).multiply(BigDecimal(line.unitPrice))
                    .subtract(BigDecimal(line.discount))
                val cost = BigDecimal(line.quantity).multiply(BigDecimal(line.unitFactor))
                    .multiply(BigDecimal(line.purchaseCostSnapshot ?: "0"))
                total.add(sales.subtract(cost))
            }
        }
    }
    val draftExpenseTotals = remember(pendingDailySales.toList()) {
        pendingDailySales.flatMap { it.expenses }
            .groupBy { it.currencyCode }
            .mapValues { (_, expenses) ->
                expenses.fold(BigDecimal.ZERO) { total, expense ->
                    total.add(BigDecimal(expense.amount))
                }
            }
    }

    val expenseTotals = remember(ledgerEntries, invoices, dayBounds) {
        val invoiceIds = invoices.asSequence()
            .filter {
                it.kind == "SALE" && it.status == "POSTED" &&
                    it.issuedAt >= dayBounds.first && it.issuedAt < dayBounds.second
            }
            .map { it.id }
            .toSet()
        ledgerEntries.asSequence()
            .filter {
                it.entryType == "EXPENSE" &&
                    it.sourceType == "DAILY_SALE_EXPENSE" &&
                    it.sourceId in invoiceIds
            }
            .groupBy { it.currencyCode }
            .mapValues { (_, entries) ->
                entries.fold(BigDecimal.ZERO) { total, entry ->
                    total.add(entry.amount.toBigDecimal())
                }
            }
    }

    val dailyReportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExportingDailyReportPdf = true
                dailyReportPdfMessage = null
                var saved = false
                try {
                    val summaryRowIndices = dailySalesInvoiceSummaryRowIndices(rows.map { it.invoiceId })
                    val reportRows = rows.mapIndexed { index, row ->
                        DailySalesReportPdfRow(
                            invoiceNumber = row.invoiceNumber,
                            issuedAt = row.issuedAt,
                            productName = row.productName,
                            productCode = row.productCode,
                            quantity = row.quantity,
                            unitName = row.unitName,
                            netSales = row.netSales,
                            profit = row.profit,
                            currencyCode = row.currencyCode,
                            customerName = row.customerName,
                            remaining = row.remaining,
                            expenses = if (index in summaryRowIndices) row.expenses else "—",
                            note = row.note
                        )
                    }
                    DailySalesReportPdfExporter.write(
                        context = context,
                        destination = uri,
                        dayLabel = dayLabel,
                        weekdayLabel = weekdayLabel,
                        operationCount = operationCount,
                        salesTotals = salesTotals,
                        profitTotals = profitTotals,
                        expenseTotals = expenseTotals,
                        rows = reportRows
                    )
                    saved = true
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newUri(context.contentResolver, "Good Girl PDF", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "مشاركة تقرير المبيعات اليومية")
                    )
                    dailyReportPdfMessage = "تم حفظ التقرير وفتح قائمة المشاركة."
                } catch (error: Exception) {
                    dailyReportPdfMessage = if (saved) {
                        "تم حفظ ملف PDF، لكن تعذّر فتح المشاركة: " + (error.message ?: "خطأ غير معروف")
                    } else {
                        error.message ?: "تعذر إنشاء تقرير PDF"
                    }
                } finally {
                    isExportingDailyReportPdf = false
                }
            }
        } else {
            dailyReportPdfMessage = "تم إلغاء حفظ التقرير."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp)
            .testTag(
                if (!isSaving && isDraftPersisted && pendingDailySales.isEmpty() &&
                    editingDraftLineId == null && !showExpenseEditor && expenseEditingLineId == null
                ) "daily-sales-draft-settled" else "daily-sales-draft-pending"
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF168F91), Color(0xFF18AFC3))),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("daily-sales-header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                androidx.compose.material3.IconButton(
                    onClick = { headerMenuExpanded = true },
                    modifier = Modifier.testTag("daily-sales-menu")
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "القائمة", tint = Color.White)
                }
                DropdownMenu(expanded = headerMenuExpanded, onDismissRequest = { headerMenuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("فاتورة بيع متعددة المواد") },
                        onClick = { headerMenuExpanded = false; onOpenFullInvoice() }
                    )
                    DropdownMenuItem(
                        text = { Text("الإعدادات") },
                        onClick = { headerMenuExpanded = false; onOpenSettings() }
                    )
                }
            }
            androidx.compose.material3.IconButton(onClick = onBack, modifier = Modifier.testTag("daily-sales-home")) {
                Icon(Icons.Filled.Home, contentDescription = "الرئيسية", tint = Color.White)
            }
            Row(
                modifier = Modifier.padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Filled.LocalOffer, contentDescription = "Good Girl", tint = Color.White, modifier = Modifier.size(16.dp))
                Text("Good Girl", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1)
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text(
                    "المبيعات اليومية",
                    modifier = Modifier.testTag("daily-sales-header-title").padding(start = 5.dp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
            TextButton(
                modifier = Modifier.width(78.dp).testTag("daily-sales-selected-date"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                onClick = {
                    val selectedDate = Calendar.getInstance().apply { timeInMillis = selectedDay }
                    val dialog = android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            selectedDay = Calendar.getInstance().apply {
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                        },
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH),
                        selectedDate.get(Calendar.DAY_OF_MONTH)
                    )
                    dialog.datePicker.maxDate = System.currentTimeMillis()
                    dialog.show()
                }
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dayLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp, maxLines = 1)
                        Text(weekdayLabel, color = Color.White, fontSize = 9.sp, maxLines = 1)
                    }
                    Icon(Icons.Filled.CalendarToday, contentDescription = "اختيار التاريخ", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            androidx.compose.material3.IconButton(onClick = onBack, modifier = Modifier.testTag("daily-sales-back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().testTag("daily-sales-actions"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextButton(
                modifier = Modifier.testTag("daily-sales-action-date"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 5.dp, vertical = 2.dp),
                onClick = {
                    val selectedDate = Calendar.getInstance().apply { timeInMillis = selectedDay }
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            selectedDay = Calendar.getInstance().apply {
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                        },
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH),
                        selectedDate.get(Calendar.DAY_OF_MONTH)
                    ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("التاريخ", fontSize = 10.sp, color = Ink)
                    Icon(Icons.Filled.CalendarToday, contentDescription = "التاريخ", tint = BrandBlue, modifier = Modifier.size(16.dp))
                }
            }
            androidx.compose.material3.OutlinedTextField(
                value = postedSalesSearchQuery,
                onValueChange = { postedSalesSearchQuery = it },
                modifier = Modifier.weight(1f).testTag("daily-sales-posted-search").heightIn(min = 48.dp),
                label = { Text("بحث بالاسم أو الكود", fontSize = 10.sp) },
                singleLine = true
            )
            OutlinedButton(
                onClick = { showDailyReport = true },
                modifier = Modifier.testTag("daily-sales-report"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 5.dp)
            ) { Text("تقرير اليوم", fontSize = 10.sp) }
            Button(
                onClick = { showMaterialPicker = true },
                modifier = Modifier.testTag("daily-sales-new-sale"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = 5.dp)
            ) { Text("بيع جديد", fontSize = 10.sp) }
        }

        Row(
            modifier = Modifier.fillMaxWidth().testTag("daily-sales-day-navigation"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                modifier = Modifier.testTag("daily-sales-day-previous"),
                onClick = {
                    selectedDay = Calendar.getInstance().apply {
                        timeInMillis = selectedDay
                        add(Calendar.DAY_OF_MONTH, -1)
                    }.timeInMillis
                }
            ) { Text("اليوم السابق") }
            TextButton(
                modifier = Modifier.testTag("daily-sales-return-today"),
                onClick = {
                    selectedDay = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
            ) { Text("العودة إلى اليوم") }
            TextButton(
                modifier = Modifier.testTag("daily-sales-day-next"),
                enabled = canAdvanceDailySalesDay(selectedDay, todayStart),
                onClick = {
                    selectedDay = Calendar.getInstance().apply {
                        timeInMillis = selectedDay
                        add(Calendar.DAY_OF_MONTH, 1)
                    }.timeInMillis
                }
            ) { Text("اليوم التالي") }
        }

        Text(
            "دفتر المبيعات اليومي (" + filteredRows.size + " من " + rows.size + " سطر)",
            modifier = Modifier.testTag("daily-sales-ledger-title"),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Tag the clipped viewport, not the wider 1040dp scrolling content.
                        .testTag("daily-sales-ledger-scroll")
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 4.dp)
                ) {
                    Column(modifier = Modifier.width(900.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily-sales-table-header")
                                .background(Color(0xFF168F91))
                                .padding(vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تسلسل", modifier = Modifier.width(44.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("المادة", modifier = Modifier.width(165.dp).padding(horizontal = 8.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("الكمية أو الوحدة", modifier = Modifier.width(85.dp).padding(horizontal = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("المبيع", modifier = Modifier.width(105.dp).padding(horizontal = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("الأرباح", modifier = Modifier.width(85.dp).padding(horizontal = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("العميل (دائن لأجل)", modifier = Modifier.width(130.dp).padding(horizontal = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("مصروفات", modifier = Modifier.width(85.dp).padding(horizontal = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("ملاحظات", modifier = Modifier.width(130.dp).padding(horizontal = 6.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Start)
                            Text("إجراء", modifier = Modifier.width(56.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                        if (filteredRows.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily-sales-empty-row")
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (rows.isEmpty()) "لا توجد مبيعات مرحلة في هذا اليوم."
                                    else "لا توجد نتائج تطابق البحث.",
                                    modifier = Modifier.testTag("daily-sales-empty-message"),
                                    color = MutedText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        filteredRows.forEachIndexed { index, row ->
                            val isInvoiceSummaryRow = index in invoiceSummaryRowIndices
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (index % 2 == 0) MaterialTheme.colorScheme.surface
                                        else CardSurface
                                    )
                                    .padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    (index + 1).toString(),
                                    modifier = Modifier.width(44.dp),
                                    color = MutedText,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                                Column(
                                    modifier = Modifier.width(165.dp).padding(horizontal = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(row.productName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2)
                                    Text(
                                        row.invoiceNumber + " · " + SimpleDateFormat("HH:mm", Locale.US).format(Date(row.issuedAt)),
                                        color = MutedText,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    row.quantity + " " + row.unitName,
                                    modifier = Modifier.width(85.dp).padding(horizontal = 4.dp),
                                    color = Ink,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Column(
                                    modifier = Modifier.width(105.dp).padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(row.netSales.stripTrailingZeros().toPlainString(), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 2)
                                    Text(row.currencyCode, color = MutedText, fontSize = 9.sp)
                                }
                                Text(
                                    row.profit.stripTrailingZeros().toPlainString() + " " + row.currencyCode,
                                    modifier = Modifier.width(85.dp).padding(horizontal = 4.dp),
                                    color = if (row.profit >= BigDecimal.ZERO) SoftGreen else SoftRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Column(
                                    modifier = Modifier.width(130.dp).padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(row.customerName, color = Ink, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 2)
                                    val remainingAmount = row.remaining.toBigDecimalOrNull() ?: BigDecimal.ZERO
                                    Text(
                                        when {
                                            !isInvoiceSummaryRow -> "—"
                                            remainingAmount > BigDecimal.ZERO -> "متبقي: " + remainingAmount.stripTrailingZeros().toPlainString()
                                            row.customerName == "نقدي" -> "نقدي"
                                            else -> "مسدد"
                                        },
                                        color = when {
                                            !isInvoiceSummaryRow -> MutedText
                                            remainingAmount > BigDecimal.ZERO -> SoftRed
                                            else -> SoftGreen
                                        },
                                        fontSize = 8.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    if (isInvoiceSummaryRow) row.expenses else "—",
                                    modifier = Modifier.width(85.dp).padding(horizontal = 4.dp),
                                    color = MutedText,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    row.note.ifBlank { "—" },
                                    modifier = Modifier.width(130.dp).padding(horizontal = 6.dp),
                                    color = MutedText,
                                    fontSize = 10.sp,
                                    maxLines = 3
                                )
                                TextButton(
                                    onClick = { selectedDailySaleDetails = row },
                                    modifier = Modifier.width(56.dp).testTag("daily-sales-row-details")
                                ) { Text("عرض") }
                            }
                            if (index < filteredRows.lastIndex) {
                                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("—", modifier = Modifier.width(44.dp), color = MutedText, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("إجمالي اليوم", modifier = Modifier.width(165.dp).padding(horizontal = 8.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(rows.size.toString() + " سطر", modifier = Modifier.width(85.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text(formatCurrencyTotals(salesTotals), modifier = Modifier.width(105.dp).padding(horizontal = 4.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text(formatCurrencyTotals(profitTotals), modifier = Modifier.width(85.dp).padding(horizontal = 4.dp), color = SoftGreen, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                            Text("—", modifier = Modifier.width(130.dp), color = MutedText, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text(
                                formatCurrencyTotals(expenseTotals),
                                modifier = Modifier.width(85.dp).padding(horizontal = 3.dp),
                                color = SoftRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center
                            )
                            Text("عدد السطور: " + rows.size, modifier = Modifier.width(130.dp).padding(horizontal = 6.dp), color = MutedText, fontSize = 10.sp)
                            Text("—", modifier = Modifier.width(56.dp), color = MutedText, fontSize = 10.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        Text(
            "اسحب الجدول أفقياً لرؤية بقية الأعمدة والإجراءات. تظهر مصروفات كل سطر في عمودها، ويُعرض مجموعها في نهاية الجدول حسب العملة.",
            color = MutedText,
            fontSize = 11.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth().testTag("daily-sales-entry-workspace"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("دفتر إدخال المبيعات", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    "اضغط على الخلايا لتحديد المادة أو تعديل الكمية والسعر والعميل والملاحظات. اسحب الجدول أفقياً لرؤية الأعمدة.",
                    color = MutedText,
                    fontSize = 11.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("daily-sales-reference-input-panels"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Card(
                        modifier = Modifier.weight(1.25f).heightIn(min = 174.dp).testTag("daily-sales-reference-item-panel"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.Inventory, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(17.dp))
                                Text("اختيار المادة", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Material3OutlinedTextField(
                                value = productSearchQuery,
                                onValueChange = { productSearchQuery = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).testTag("daily-sales-panel-product-search"),
                                label = { Text("بحث باسم المادة أو الكود", fontSize = 9.sp) },
                                singleLine = true
                            )
                            OutlinedButton(
                                onClick = { showDailySalesBarcodeScanner = true },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 34.dp).testTag("daily-sales-panel-barcode"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text("مسح الباركود", fontSize = 9.sp)
                            }
                            if (filteredProducts.isEmpty()) {
                                Text("لا توجد مواد مطابقة", color = MutedText, fontSize = 9.sp)
                            } else {
                                filteredProducts.take(3).forEach { product ->
                                    TextButton(
                                        onClick = { selectDailySalesProduct(product) },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 25.dp).testTag("daily-sales-panel-product-result-${product.id}"),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                product.name,
                                                color = if (product.id == selectedProductId) BrandBlue else Ink,
                                                fontSize = 9.sp,
                                                fontWeight = if (product.id == selectedProductId) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                            Text(product.sku.ifBlank { "—" }, color = MutedText, fontSize = 8.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            TextButton(
                                onClick = { showMaterialPicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) { Text("عرض جميع المواد", fontSize = 9.sp) }
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f).heightIn(min = 174.dp).testTag("daily-sales-reference-quantity-panel"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.Straighten, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(17.dp))
                                Text("الكمية / الوحدة", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val current = quantity.toBigDecimalOrNull() ?: BigDecimal.ONE
                                        val reduced = current.subtract(BigDecimal.ONE)
                                        quantity = (if (reduced > BigDecimal.ZERO) reduced else BigDecimal("0.1"))
                                            .stripTrailingZeros().toPlainString()
                                    },
                                    enabled = selectedProduct != null,
                                    modifier = Modifier.weight(0.22f).height(46.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) { Text("−", fontSize = 20.sp) }
                                Material3OutlinedTextField(
                                    value = quantity,
                                    onValueChange = { quantity = it },
                                    enabled = selectedProduct != null,
                                    modifier = Modifier.weight(0.56f).height(52.dp).testTag("daily-sales-quantity"),
                                    label = { Text("الكمية", fontSize = 9.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val current = quantity.toBigDecimalOrNull() ?: BigDecimal.ZERO
                                        quantity = current.add(BigDecimal.ONE).stripTrailingZeros().toPlainString()
                                    },
                                    enabled = selectedProduct != null,
                                    modifier = Modifier.weight(0.22f).height(46.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) { Text("+", fontSize = 19.sp) }
                            }
                            Text("الوحدات المتاحة", color = MutedText, fontSize = 9.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (selectedProduct == null) {
                                    Text("اختر مادة لعرض وحداتها", color = MutedText, fontSize = 9.sp)
                                } else if (productUnits.isEmpty()) {
                                    Text(selectedProduct.baseUnit, color = BrandBlue, fontSize = 9.sp)
                                } else {
                                    productUnits.take(4).forEach { unit ->
                                        val activeUnit = unit.unitName == (selectedUnit?.unitName ?: selectedProduct.baseUnit)
                                        OutlinedButton(
                                            onClick = {
                                                selectedUnitName = unit.unitName
                                                val factor = unit.baseFactor.toBigDecimalOrNull() ?: BigDecimal.ONE
                                                salePrice = (selectedProduct.salePrice.toBigDecimalOrNull() ?: BigDecimal.ZERO)
                                                    .multiply(factor).stripTrailingZeros().toPlainString()
                                            },
                                            modifier = Modifier.height(34.dp),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp, vertical = 0.dp)
                                        ) {
                                            Text(if (activeUnit) "✓ " + unit.unitName else unit.unitName, fontSize = 8.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f).heightIn(min = 174.dp).testTag("daily-sales-reference-price-panel"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(17.dp))
                                Text("سعر البيع", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Material3OutlinedTextField(
                                value = salePrice,
                                onValueChange = { salePrice = it },
                                enabled = selectedProduct != null,
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("daily-sales-sale-price"),
                                label = { Text("سعر الوحدة", fontSize = 9.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            Text(
                                if (selectedProduct == null) "اختر مادة أولاً"
                                else "العملة: " + if (currentCurrencyCode == "USD") "دولار أمريكي (USD)" else "ليرة سورية (SYP)",
                                color = BrandBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp
                            )
                            Text(
                                "تُحفظ عملة البيع وفق تسعير المادة لحماية التكلفة والسجل التاريخي.",
                                color = MutedText,
                                fontSize = 8.sp
                            )
                            OutlinedButton(
                                onClick = { showSaleEditor = true },
                                enabled = selectedProduct != null,
                                modifier = Modifier.fillMaxWidth().testTag("daily-sales-discount-received-editor"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 3.dp)
                            ) { Text("الخصم / المقبوض", fontSize = 9.sp) }
                        }
                    }
                }

                Column(Modifier.fillMaxWidth().testTag("daily-sales-entry-table-scroll").horizontalScroll(rememberScrollState())) {
                    Column(Modifier.width(900.dp)) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تسلسل", Modifier.width(44.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("المادة", Modifier.width(170.dp).padding(horizontal = 6.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("الكمية أو الوحدة", Modifier.width(85.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("المبيع", Modifier.width(115.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("الأرباح", Modifier.width(85.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("العميل (دائن لأجل)", Modifier.width(135.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("مصروفات", Modifier.width(85.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                            Text("ملاحظات", Modifier.width(156.dp).padding(horizontal = 6.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) {
                                Text((pendingDailySales.size + 1).toString(), color = MutedText, fontSize = 11.sp)
                            }
                            Box(Modifier.width(170.dp).testTag("daily-sales-material-cell").clickable { showMaterialPicker = true }.padding(horizontal = 6.dp, vertical = 10.dp)) {
                                Text(selectedProduct?.name ?: "اختيار المادة", color = if (selectedProduct == null) BrandBlue else Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 2)
                            }
                            Box(Modifier.width(85.dp).padding(horizontal = 3.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    if (selectedProduct == null) "—" else quantity + " " + (selectedUnit?.unitName ?: selectedProduct.baseUnit),
                                    modifier = Modifier.testTag("daily-sales-entry-quantity-cell"),
                                    color = if (selectedProduct == null) MutedText else Ink,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                            Box(Modifier.width(115.dp).padding(horizontal = 2.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        if (selectedProduct == null) "—" else salePrice,
                                        modifier = Modifier.testTag("daily-sales-entry-price-cell"),
                                        color = if (selectedProduct == null) MutedText else Ink,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                    if (selectedProduct != null) Text(currentCurrencyCode, color = MutedText, fontSize = 8.sp)
                                }
                            }
                            Box(Modifier.width(85.dp).padding(horizontal = 3.dp), contentAlignment = Alignment.Center) {
                                Text(if (selectedProduct == null) "—" else previewProfit.stripTrailingZeros().toPlainString() + " " + currentCurrencyCode, color = if (selectedProduct == null) MutedText else if (previewProfit >= BigDecimal.ZERO) SoftGreen else SoftRed, fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 2)
                            }
                            Box(Modifier.width(135.dp).padding(horizontal = 4.dp, vertical = 8.dp)) {
                                TextButton(
                                    onClick = { inlinePartyMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth().testTag("daily-sales-customer-picker"),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        customers.firstOrNull { it.id == selectedPartyId }?.name ?: "نقدي / اختيار عميل",
                                        color = BrandBlue,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 3
                                    )
                                }
                                DropdownMenu(
                                    expanded = inlinePartyMenuExpanded,
                                    onDismissRequest = { inlinePartyMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("بيع نقدي دون حساب عميل") },
                                        onClick = {
                                            selectedPartyId = null
                                            paidAmount = ""
                                            paidAmountTouched = false
                                            inlinePartyMenuExpanded = false
                                        }
                                    )
                                    customers.forEach { customer ->
                                        DropdownMenuItem(
                                            text = { Text(customer.name) },
                                            onClick = {
                                                selectedPartyId = customer.id
                                                if (!paidAmountTouched) {
                                                    paidAmount = "0"
                                                    paidAmountTouched = true
                                                }
                                                inlinePartyMenuExpanded = false
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("إضافة عميل جديد") },
                                        onClick = {
                                            inlinePartyMenuExpanded = false
                                            showCreateCustomer = true
                                        }
                                    )
                                }
                            }
                            Box(Modifier.width(85.dp).padding(horizontal = 4.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    if (selectedProduct == null) "احفظ السطر أولاً" else "أضف المصروف بعد حفظ السطر",
                                    color = MutedText,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Box(Modifier.width(156.dp).padding(horizontal = 4.dp, vertical = 4.dp)) {
                                Material3OutlinedTextField(
                                    value = note,
                                    onValueChange = { note = it },
                                    modifier = Modifier.fillMaxWidth().height(68.dp).testTag("daily-sales-note"),
                                    label = { Text("ملاحظات") },
                                    minLines = 2,
                                    maxLines = 2,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                                )
                            }
                        }
                        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        pendingDailySales.forEachIndexed { index, pending ->
                            val pendingProduct = products.firstOrNull { it.id == pending.productId }
                            val amount = pending.quantity.toBigDecimal().multiply(pending.unitPrice.toBigDecimal()).subtract(pending.discount.toBigDecimal())
                            val unitCost = (pending.purchaseCostSnapshot ?: pendingProduct?.purchaseCost)
                ?.toBigDecimalOrNull() ?: BigDecimal.ZERO
                            val factor = pending.unitFactor.toBigDecimalOrNull() ?: BigDecimal.ONE
                            val pendingProfit = amount.subtract(pending.quantity.toBigDecimal().multiply(factor).multiply(unitCost))
                            Row(
                                Modifier.fillMaxWidth().background(if (index % 2 == 0) MaterialTheme.colorScheme.surface else CardSurface).padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) { Text((index + 1).toString(), color = MutedText, fontSize = 10.sp) }
                                Column(Modifier.width(170.dp).padding(horizontal = 6.dp)) {
                                    Text(pending.productName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 2)
                                    Text("مسودة غير مرحلة", color = MutedText, fontSize = 9.sp)
                                }
                                Text("${pending.quantity} ${pending.unitName}", Modifier.width(85.dp), color = Ink, fontSize = 10.sp, textAlign = TextAlign.Center)
                                Column(Modifier.width(115.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(amount.stripTrailingZeros().toPlainString(), color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    Text(pending.currencyCode, color = MutedText, fontSize = 9.sp)
                                }
                                Text(pendingProfit.stripTrailingZeros().toPlainString() + " " + pending.currencyCode, Modifier.width(85.dp), color = if (pendingProfit >= BigDecimal.ZERO) SoftGreen else SoftRed, fontSize = 10.sp, textAlign = TextAlign.Center)
                                Text(customers.firstOrNull { it.id == pending.customerId }?.name ?: "نقدي", Modifier.width(135.dp).padding(horizontal = 3.dp), color = Ink, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 2)
                                Box(
                                    Modifier.width(85.dp)
                                        .clickable(enabled = !isSaving) { beginEditingDailySalesExpenses(pending) }
                                        .padding(horizontal = 3.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val totals = pending.expenses.groupBy { it.currencyCode }
                                        .mapValues { (_, expenses) ->
                                            expenses.fold(BigDecimal.ZERO) { total, expense ->
                                                total.add(expense.amount.toBigDecimal())
                                            }
                                        }
                                    Text(
                                        if (totals.isEmpty()) "إضافة مصروف" else formatCurrencyTotals(totals),
                                        color = BrandBlue,
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 3
                                    )
                                }
                                Column(Modifier.width(156.dp).padding(horizontal = 4.dp)) {
                                    Text(pending.note.ifBlank { "—" }, color = MutedText, fontSize = 9.sp, maxLines = 2)
                                    TextButton(
                                        enabled = !isSaving && isDraftPersisted,
                                        onClick = { beginEditingDailySalesDraftLine(pending, index, pendingProduct?.purchaseCost) },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                    ) { Text("تعديل", fontSize = 10.sp, color = BrandBlue) }
                                    TextButton(
                                        enabled = !isSaving && editingDraftLineId != pending.id,
                                        onClick = {
                                            scope.launch {
                                                try {
                                                    dailySalesDraftRepository.removePendingLine(pending.id)
                                                    pendingDailySales.remove(pending)
                                                } catch (error: Exception) {
                                                    message = error.message ?: "تعذر حذف السطر من المسودة"
                                                }
                                            }
                                        },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                    ) { Text("حذف السطر", fontSize = 10.sp, color = MaterialTheme.colorScheme.error) }
                                }
                            }
                            if (index < pendingDailySales.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }

        Card(
            modifier = Modifier.fillMaxWidth().testTag("daily-sales-summary-strip"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("المبيعات", color = Ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Text(formatCurrencyTotals(salesTotals), color = Ink, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                }
                Box(Modifier.width(1.dp).height(40.dp).background(BrandBlue.copy(alpha = 0.35f)))
                Column(Modifier.weight(1f).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الأرباح", color = Ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Text(formatCurrencyTotals(profitTotals), color = SoftGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                }
                Box(Modifier.width(1.dp).height(40.dp).background(BrandBlue.copy(alpha = 0.35f)))
                Column(Modifier.weight(1f).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("المصروفات", color = Ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Text(formatCurrencyTotals(expenseTotals), color = SoftRed, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                }
                Box(Modifier.width(1.dp).height(40.dp).background(BrandBlue.copy(alpha = 0.35f)))
                Column(Modifier.weight(1f).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("عدد العمليات", color = Ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Text(operationCount.toString(), color = BrandBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }


                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { addDailySalesDraftLine() },
                        enabled = isDraftLoaded && canPersistDraft && !isSaving && selectedProduct?.isActive == true && selectedUnit != null,
                        modifier = Modifier.weight(1f).testTag("daily-sales-add-line")
                    ) { Text(if (editingDraftLineId == null) "إضافة السطر" else "حفظ التعديل") }
                    TextButton(onClick = { showMaterialPicker = true }, modifier = Modifier.weight(1f)) { Text("اختيار مادة") }
                }
                if (editingDraftLineId != null) {
                    TextButton(
                        onClick = { cancelEditingDailySalesDraftLine() },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إلغاء التعديل") }
                }
                if (selectedProduct != null) {
                    Text("عملة البيع: $currentCurrencyCode — مرتبطة بعملة تسعير المادة لحماية سجل التكلفة.", color = MutedText, fontSize = 10.sp)
                }
                if (pendingDailySales.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("إجماليات المسودة غير المرحلة", color = Ink, fontWeight = FontWeight.Bold)
                            Text("المبيعات حسب العملة: " + formatCurrencyTotals(draftSalesTotals), color = Ink, fontSize = 12.sp)
                            Text("الأرباح التقديرية قبل المصروفات: " + formatCurrencyTotals(draftProfitTotals), color = SoftGreen, fontSize = 12.sp)
                            Text("المصروفات حسب عملتها: " + formatCurrencyTotals(draftExpenseTotals), color = SoftRed, fontSize = 12.sp)
                            Text("عدد السطور: " + pendingDailySales.size, color = MutedText, fontSize = 11.sp)
                            Text("لا تُخصم مصروفات بعملة مختلفة من ربح البيع؛ تبقى العملات معروضة كلٌ على حدة.", color = MutedText, fontSize = 10.sp)
                        }
                    }
                }
                message?.let { Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 12.sp) }

                if (pendingDailySales.isNotEmpty()) {

                    Button(
                        onClick = {
                            Log.i(
                                "GoodGirlDailySalesReview",
                                "Review tapped; pending=${pendingDailySales.size}, persisted=$isDraftPersisted, saving=$isSaving"
                            )
                            showDailySalesReview = true
                        },
                        enabled = !isSaving && pendingDailySales.isNotEmpty() &&
                            editingDraftLineId == null && !hasIncompleteCurrentDailySale && isDraftPersisted,
                        modifier = Modifier.fillMaxWidth().testTag("daily-sales-review-lines")
                    ) {
                        Text(
                            when {
                                isSaving -> "جارٍ ترحيل السطور..."
                                editingDraftLineId != null -> "احفظ التعديل أو ألغِه قبل الترحيل"
                                hasIncompleteCurrentDailySale -> "أكمل أو ألغِ السطر الحالي قبل المراجعة"
                                !isDraftPersisted -> "جارٍ حفظ المسودة..."
                                else -> "مراجعة السطور قبل الترحيل"
                            }
                        )
                    }
                    TextButton(
                        enabled = !isSaving,
                        onClick = {
                            scope.launch {
                                try {
                                    dailySalesDraftRepository.clearPendingLines()
                                    pendingDailySales.clear()
                                    cancelEditingDailySalesDraftLine()
                                    message = "تم إلغاء جميع سطور المسودة."
                                } catch (error: Exception) {
                                    message = error.message ?: "تعذر إلغاء سطور المسودة"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("إلغاء جميع السطور غير المرحلة") }
                }
            }
        }


        Text(
            "كل مبيعة تُحفظ كفاتورة بيع عادية من سطر واحد؛ لذلك تُحدّث المخزون وكشف الحساب والصندوق والتقارير من مصدر واحد دون تكرار.",
            color = MutedText,
            fontSize = 12.sp
        )
    }

    selectedDailySaleDetails?.let { sale ->
        AlertDialog(
            onDismissRequest = { selectedDailySaleDetails = null },
            title = { Text("تفاصيل عملية البيع") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("الفاتورة: ${sale.invoiceNumber}")
                    Text("المادة: ${sale.productName}")
                    Text("كود المادة: ${sale.productCode.ifBlank { "—" }}")
                    Text("الكمية: ${sale.quantity} ${sale.unitName}")
                    Text("المبيع: ${sale.netSales} ${sale.currencyCode}")
                    Text("الربح: ${sale.profit} ${sale.currencyCode}")
                    Text("العميل: ${sale.customerName}")
                    Text("المصروفات: ${sale.expenses}")
                    Text("الملاحظات: ${sale.note.ifBlank { "—" }}")
                    Text("الوقت: ${SimpleDateFormat("HH:mm", Locale.US).format(Date(sale.issuedAt))}")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDailySaleDetails = null }) { Text("إغلاق") }
            }
        )
    }

    if (showDailyReport) {
        AlertDialog(
            onDismissRequest = { showDailyReport = false },
            title = { Text("تقرير المبيعات اليومية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("التاريخ: $dayLabel · $weekdayLabel")
                    Text("عدد العمليات: ${operationCount}")
                    Text("إجمالي المبيعات: ${formatCurrencyTotals(salesTotals)}")
                    Text("إجمالي الأرباح: ${formatCurrencyTotals(profitTotals)}")
                    Text("إجمالي المصروفات: ${formatCurrencyTotals(expenseTotals)}")
                    Text("تظل كل عملة منفصلة في العرض.")
                    dailyReportPdfMessage?.let {
                        Text(
                            it,
                            color = if (it.startsWith("تم")) SoftGreen else SoftRed,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        modifier = Modifier.testTag("daily-sales-report-pdf"),
                        enabled = !isExportingDailyReportPdf,
                        onClick = {
                            val dateSuffix = dayLabel.replace("/", "")
                            dailyReportPdfLauncher.launch("GoodGirl_DailySales_" + dateSuffix + ".pdf")
                        }
                    ) {
                        Text(if (isExportingDailyReportPdf) "جارٍ تجهيز PDF..." else "حفظ ومشاركة PDF")
                    }
                    TextButton(onClick = { showDailyReport = false }) { Text("إغلاق") }
                }
            }
        )
    }

    if (showDailySalesReview) {
        val reviewSalesTotals = pendingDailySales.groupBy { it.currencyCode }.mapValues { (_, lines) ->
            lines.fold(BigDecimal.ZERO) { total, line ->
                val gross = BigDecimal(line.quantity).multiply(BigDecimal(line.unitPrice))
                total.add(gross.subtract(BigDecimal(line.discount)))
            }
        }
        val reviewProfitTotals = pendingDailySales.groupBy { it.currencyCode }.mapValues { (_, lines) ->
            lines.fold(BigDecimal.ZERO) { total, line ->
                val sales = BigDecimal(line.quantity).multiply(BigDecimal(line.unitPrice))
                    .subtract(BigDecimal(line.discount))
                val cost = BigDecimal(line.quantity).multiply(BigDecimal(line.unitFactor))
                    .multiply(BigDecimal(line.purchaseCostSnapshot ?: "0"))
                total.add(sales.subtract(cost))
            }
        }
        val reviewExpenseTotals = pendingDailySales.flatMap { it.expenses }
            .groupBy { it.currencyCode }.mapValues { (_, expenses) ->
                expenses.fold(BigDecimal.ZERO) { total, expense -> total.add(BigDecimal(expense.amount)) }
            }
        Dialog(
            onDismissRequest = { if (!isSaving) showDailySalesReview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.94f).padding(16.dp)
                    .testTag("daily-sales-review-dialog"),
                shape = RoundedCornerShape(20.dp),
                color = CardSurface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    Text(
                        "مراجعة المبيعات قبل الترحيل",
                        modifier = Modifier.testTag("daily-sales-review-title"),
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        "راجع السطور والمبالغ والعملاء والمصروفات. لن يتغير المخزون أو الحسابات حتى تضغط «تأكيد الترحيل».",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    Text("عدد السطور: " + pendingDailySales.size, color = Ink, fontWeight = FontWeight.SemiBold)
                    pendingDailySales.forEachIndexed { index, line ->
                        val sales = BigDecimal(line.quantity).multiply(BigDecimal(line.unitPrice))
                            .subtract(BigDecimal(line.discount))
                        val cost = BigDecimal(line.quantity).multiply(BigDecimal(line.unitFactor))
                            .multiply(BigDecimal(line.purchaseCostSnapshot ?: "0"))
                        val expenses = line.expenses.groupBy { it.currencyCode }.mapValues { (_, values) ->
                            values.fold(BigDecimal.ZERO) { total, expense -> total.add(BigDecimal(expense.amount)) }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                (index + 1).toString() + ". " + line.productName,
                                color = Ink,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                line.quantity + " " + line.unitName + " × " + line.unitPrice +
                                    " = " + sales.stripTrailingZeros().toPlainString() + " " + line.currencyCode,
                                color = MutedText,
                                fontSize = 11.sp
                            )
                            Text(
                                "الربح التقديري قبل المصروفات: " +
                                    sales.subtract(cost).stripTrailingZeros().toPlainString() + " " + line.currencyCode,
                                color = Ink,
                                fontSize = 11.sp
                            )
                            Text(
                                "العميل: " + (customers.firstOrNull { it.id == line.customerId }?.name ?: "نقدي"),
                                color = Ink,
                                fontSize = 11.sp
                            )
                            Text(
                                "المصروفات: " + if (expenses.isEmpty()) "لا يوجد" else formatCurrencyTotals(expenses),
                                color = MutedText,
                                fontSize = 11.sp
                            )
                            if (line.note.isNotBlank()) Text("ملاحظة: " + line.note, color = MutedText, fontSize = 11.sp)
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("إجمالي المبيعات حسب العملة: " + formatCurrencyTotals(reviewSalesTotals), color = Ink, fontWeight = FontWeight.SemiBold)
                    Text("إجمالي الأرباح التقديرية: " + formatCurrencyTotals(reviewProfitTotals), color = SoftGreen, fontWeight = FontWeight.SemiBold)
                    Text("إجمالي المصروفات: " + formatCurrencyTotals(reviewExpenseTotals), color = SoftRed, fontWeight = FontWeight.SemiBold)
                    Text(
                        "تبقى العملات منفصلة؛ لا يتم جمع الدولار والليرة في إجمالي واحد.",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = { showDailySalesReview = false },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f)
                        ) { Text("عودة للتعديل") }
                        Button(
                            onClick = {
                                showDailySalesReview = false
                                postPendingDailySales()
                            },
                            enabled = !isSaving && pendingDailySales.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isSaving) "جارٍ الترحيل..." else "تأكيد الترحيل") }
                    }
                }
            }
        }
    }

    if (showMaterialPicker) {
        Dialog(onDismissRequest = { showMaterialPicker = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(18.dp), color = CardSurface) {
                Column(Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اختيار المادة", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Material3OutlinedTextField(
                        value = productSearchQuery,
                        onValueChange = { productSearchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("daily-sales-product-search"),
                        label = { Text("ابحث باسم المادة أو رمزها الرقمي") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { showDailySalesBarcodeScanner = true }, modifier = Modifier.weight(1f)) { Text("مسح الباركود") }
                        Box(Modifier.weight(1f)) {
                            Button(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(categories.firstOrNull { it.id == selectedProductCategoryId }?.name ?: "كل التصنيفات")
                            }
                            DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                                DropdownMenuItem(text = { Text("كل التصنيفات") }, onClick = { selectedProductCategoryId = null; categoryMenuExpanded = false })
                                categories.forEach { category ->
                                    DropdownMenuItem(text = { Text(category.name) }, onClick = { selectedProductCategoryId = category.id; categoryMenuExpanded = false })
                                }
                            }
                        }
                    }
                    filteredProducts.forEach { product ->
                        TextButton(onClick = { selectDailySalesProduct(product) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(product.name, color = Ink, fontWeight = FontWeight.SemiBold)
                                Text("الرمز: ${product.sku.ifBlank { "—" }} · المتوفر: ${product.stockQuantity} ${product.baseUnit} · ${product.priceCurrencyCode}", color = MutedText, fontSize = 10.sp)
                            }
                        }
                        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (filteredProducts.isEmpty()) Text("لا توجد مادة مطابقة للبحث.", color = MutedText, fontSize = 12.sp)
                    TextButton(onClick = { showMaterialPicker = false }, modifier = Modifier.fillMaxWidth()) { Text("إغلاق") }
                }
            }
        }
    }

    if (showSaleEditor) {
        Dialog(onDismissRequest = { showSaleEditor = false }) {
            Surface(shape = RoundedCornerShape(18.dp), color = CardSurface) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("سعر المبيع والعملة", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("العملة: ${selectedProduct?.priceCurrencyCode ?: currentCurrencyCode}. العملة مرتبطة بتسعير المادة حالياً، لذلك لا نبدّلها هنا حتى لا تختلط كلفة المادة بعملة الفاتورة.", color = MutedText, fontSize = 11.sp)
                    Material3OutlinedTextField(value = salePrice, onValueChange = { salePrice = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سعر المبيع للوحدة المحددة") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    Material3OutlinedTextField(value = lineDiscount, onValueChange = { lineDiscount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الخصم (اختياري)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    Material3OutlinedTextField(value = effectivePaidAmount, onValueChange = { paidAmount = it; paidAmountTouched = true }, modifier = Modifier.fillMaxWidth().testTag("daily-sales-paid-amount"), label = { Text("المبلغ المقبوض") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    if (selectedProduct?.priceCurrencyCode == "USD") {
                        Material3OutlinedTextField(value = exchangeRate, onValueChange = { exchangeRate = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سعر صرف الدولار مقابل الليرة") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showSaleEditor = false }, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                        Button(onClick = { showSaleEditor = false }, modifier = Modifier.weight(1f)) { Text("حفظ") }
                    }
                }
            }
        }
    }

    if (showCreateCustomer) {
        Dialog(onDismissRequest = { showCreateCustomer = false }) {
            Surface(shape = RoundedCornerShape(18.dp), color = CardSurface) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("إضافة عميل", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Material3OutlinedTextField(value = newCustomerName, onValueChange = { newCustomerName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم العميل") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showCreateCustomer = false }, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val cleanName = newCustomerName.trim()
                                        require(cleanName.isNotEmpty()) { "اسم العميل مطلوب" }
                                        dailySalesPartyRepository.saveParty(
                                            id = null, kind = "CUSTOMER", name = cleanName,
                                            phone = "", address = "", note = "", openingBalance = "0",
                                            currencyCode = currentCurrencyCode,
                                            openingExchangeRate = if (currentCurrencyCode == "SYP") "1" else exchangeRate
                                        )
                                        newCustomerName = ""
                                        showCreateCustomer = false
                                        message = "تم إنشاء حساب العميل. يمكنك اختياره من خلية العميل."
                                    } catch (error: Exception) {
                                        message = error.message ?: "تعذر إضافة العميل"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("حفظ العميل") }
                    }
                }
            }
        }
    }

    if (showExpenseEditor) {
        Dialog(onDismissRequest = { cancelDailySalesExpenseEditor() }) {
            Surface(shape = RoundedCornerShape(18.dp), color = CardSurface) {
                Column(
                    Modifier.fillMaxWidth().padding(18.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("مصروفات سطر المبيعة", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "أضف مصروفاً أو أكثر لهذا السطر. تُحفظ عملة وسعر صرف كل مصروف، وتُرحّل المصروفات مع فاتورة البيع.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    if (editingExpenses.isEmpty()) {
                        Text("لا توجد مصروفات لهذا السطر حتى الآن.", color = MutedText, fontSize = 12.sp)
                    } else {
                        editingExpenses.forEach { expense ->
                            Row(
                                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp)).padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(expense.description, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(
                                        "${expense.amount} ${expense.currencyCode}" +
                                            if (expense.currencyCode == "USD") " — صرف ${expense.exchangeRateSnapshot}" else "",
                                        color = MutedText,
                                        fontSize = 10.sp
                                    )
                                }
                                TextButton(onClick = {
                                    editingExpenses = editingExpenses.filterNot { it.id == expense.id }
                                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("مصروف جديد", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Material3OutlinedTextField(
                        value = expenseDescription,
                        onValueChange = { expenseDescription = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("بيان المصروف") },
                        singleLine = true
                    )
                    Material3OutlinedTextField(
                        value = expenseAmount,
                        onValueChange = { expenseAmount = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("المبلغ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { expenseCurrencyCode = "SYP"; expenseExchangeRate = "1" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (expenseCurrencyCode == "SYP") BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (expenseCurrencyCode == "SYP") Color.White else Ink
                            )
                        ) { Text(if (expenseCurrencyCode == "SYP") "✓ ليرة" else "ليرة", fontSize = 12.sp) }
                        Button(
                            onClick = {
                                expenseCurrencyCode = "USD"
                                expenseExchangeRate = context.getSharedPreferences(
                                    "good_girl_settings",
                                    android.content.Context.MODE_PRIVATE
                                ).getString("usd_syp_rate", "1") ?: "1"
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (expenseCurrencyCode == "USD") BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (expenseCurrencyCode == "USD") Color.White else Ink
                            )
                        ) { Text(if (expenseCurrencyCode == "USD") "✓ دولار" else "دولار", fontSize = 12.sp) }
                    }
                    if (expenseCurrencyCode == "USD") {
                        Material3OutlinedTextField(
                            value = expenseExchangeRate,
                            onValueChange = { expenseExchangeRate = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("سعر صرف الدولار وقت المصروف") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }
                    expenseMessage?.let { Text(it, color = if (it.startsWith("تم")) SoftGreen else SoftRed, fontSize = 11.sp) }
                    Button(onClick = { addDailySalesExpense() }, modifier = Modifier.fillMaxWidth()) {
                        Text("إضافة المصروف إلى السطر")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { cancelDailySalesExpenseEditor() }, modifier = Modifier.weight(1f)) {
                            Text("إلغاء")
                        }
                        Button(onClick = { saveDailySalesExpenseEditor() }, modifier = Modifier.weight(1f)) {
                            Text("حفظ المصروفات")
                        }
                    }
                }
            }
        }
    }

    if (showDailySalesBarcodeScanner) {
        Dialog(onDismissRequest = { showDailySalesBarcodeScanner = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { value, _ ->
                        showDailySalesBarcodeScanner = false
                        scope.launch {
                            try {
                                val product = dailySalesBarcodeRepository.findProductByBarcode(value)
                                if (product == null) message = "لم نعثر على مادة مرتبطة بهذا الباركود."
                                else selectDailySalesProduct(product)
                            } catch (error: Exception) {
                                message = error.message ?: "تعذر قراءة الباركود"
                            }
                        }
                    },
                    onClose = { showDailySalesBarcodeScanner = false }
                )
            }
        }
    }

}


private fun formatCurrencyTotals(values: Map<String, BigDecimal>): String {
    if (values.isEmpty()) return "0"
    return values.toSortedMap().entries.joinToString("\n") { (currency, amount) ->
        amount.stripTrailingZeros().toPlainString() + " " + currency
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(title, color = MutedText, fontSize = 12.sp)
            Text(value, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 3)
            Text(unit, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SectionRow(number: Int, title: String, icon: String? = null, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (icon != null) {
                Text(icon, fontSize = 22.sp)
            } else {
                Text(number.toString(), color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (onClick != null) {
                Spacer(Modifier.weight(1f))
                Text("فتح", color = BrandBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
