package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.components.FactorOutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppThemeMode
import com.example.data.model.InvoiceTemplate
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.components.AnimatedPriceText
import com.example.ui.components.BarcodeScanFeedback
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.EaseOutSnappy
import com.example.ui.components.LuxuryAddServiceKey
import com.example.ui.components.MorphingIcon
import com.example.ui.components.OledCard
import com.example.ui.components.RateSourcePill
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
import com.example.ui.theme.UbuntuFamily
import com.example.util.Formatters
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    rateState: RateState,
    services: List<ServiceEntity>,
    template: InvoiceTemplate,
    cartCount: Int,
    onRefreshTgju: () -> Unit,
    onSwitchToTgju: () -> Unit,
    onSetManualRate: (Long) -> Unit,
    onAddServiceToCart: (ServiceEntity) -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenServices: () -> Unit,
    onScanBarcodeToCart: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    plusSpinAnimationEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val useFa = template.usePersianDigits
    val haptic = LocalHapticFeedback.current
    var showManualDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var scanFeedback by remember { mutableStateOf<BarcodeScanFeedback?>(null) }
    var converterUsdText by remember { mutableStateOf("100") }

    LaunchedEffect(scanFeedback) {
        if (scanFeedback != null) {
            delay(3000L)
            scanFeedback = null
        }
    }

    val convertedQuickToman = remember(converterUsdText, rateState.activeRateToman, template.roundingMode) {
        val usd = Formatters.parseDouble(converterUsdText) ?: 0.0
        Formatters.convertUsdToToman(usd, rateState.activeRateToman, template.roundingMode)
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatClearance = com.example.ui.LocalFloatingBottomClearance.current
    val bottomContentPad = 12.dp + floatClearance + if (floatClearance > 0.dp) navBarBottom else 0.dp

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPad),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(if (p.mode == AppThemeMode.BINANCE) RoundedCornerShape(3.dp) else CircleShape)
                                .background(p.primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FACToR",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = UbuntuFamily),
                            color = p.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (template.showBusinessName && template.businessName.isNotBlank()) {
                        Text(
                            text = template.businessName,
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Barcode / QR Scanner button (adds matching item straight to current invoice)
                    val scanInteraction = remember { MutableInteractionSource() }
                    val scanPressed by scanInteraction.collectIsPressedAsState()
                    val scanOffset by animateDpAsState(
                        targetValue = if (scanPressed) 1.5.dp else 0.dp,
                        animationSpec = spring(stiffness = 900f),
                        label = "scan_key_press"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .offset(y = scanOffset)
                            .clip(RoundedCornerShape(p.buttonRadius))
                            .background(p.accentContainer)
                            .border(
                                1.dp,
                                p.primary.copy(alpha = 0.65f),
                                RoundedCornerShape(p.buttonRadius)
                            )
                            .clickable(
                                interactionSource = scanInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scanFeedback = null
                                showBarcodeScanner = true
                            }
                            .testTag("home_barcode_scanner_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "اسکن بارکد و افزودن به فاکتور",
                            tint = p.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    // Cart Shortcut
                    val cartInteraction = remember { MutableInteractionSource() }
                    val cartPressed by cartInteraction.collectIsPressedAsState()
                    val cartOffset by animateDpAsState(
                        targetValue = if (cartPressed) 1.5.dp else 0.dp,
                        animationSpec = spring(stiffness = 900f),
                        label = "cart_key_press"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .offset(y = cartOffset)
                            .clip(RoundedCornerShape(p.buttonRadius))
                            .background(if (cartCount > 0) p.accentContainer else p.surface)
                            .border(
                                1.dp,
                                if (cartCount > 0) p.primary.copy(alpha = 0.65f) else p.border,
                                RoundedCornerShape(p.buttonRadius)
                            )
                            .clickable(
                                interactionSource = cartInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenInvoices()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("home_cart_shortcut")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = "فاکتور جاری",
                                tint = if (cartCount > 0) p.primary else p.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (cartCount > 0) {
                                    "فاکتور (${Formatters.formatNumber(cartCount, useFa)})"
                                } else {
                                    "فاکتور جدید"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (cartCount > 0) p.primary else p.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Hero USD Rate Card
        item {
            HeroRateCard(
                rateState = rateState,
                useFa = useFa,
                onRefreshTgju = onRefreshTgju,
                onOpenManual = { showManualDialog = true },
                onSwitchSource = { source ->
                    if (source == RateSource.TGJU) onSwitchToTgju() else showManualDialog = true
                }
            )
        }

        // Error inline notice
        item {
            AnimatedVisibility(visible = rateState.lastError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoRecessedWell(
                            cornerRadius = p.wellRadius,
                            topColor = p.dangerContainer,
                            bottomColor = p.dangerContainer,
                            focusedRingColor = p.danger.copy(alpha = 0.55f)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = rateState.lastError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = p.danger,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نرخ دستی",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showManualDialog = true
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Instant Quick Converter Card
        item {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyExchange,
                        contentDescription = null,
                        tint = p.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مبدل سریع دلار به تومان",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FactorOutlinedTextField(
                        value = converterUsdText,
                        onValueChange = { converterUsdText = Formatters.sanitizeNumberInput(it, allowDecimal = true) },
                        label = { Text("مبلغ (دلار)") },
                        prefix = { Text("$", color = p.primary, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        forceLtr = true,
                        modifier = Modifier
                            .weight(0.45f)
                            .testTag("quick_converter_usd_input")
                    )

                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .clip(RoundedCornerShape(p.wellRadius))
                            .background(p.well)
                            .border(1.dp, p.primary.copy(alpha = 0.42f), RoundedCornerShape(p.wellRadius))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = "معادل تومانی",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary
                            )
                            AnimatedPriceText(
                                text = Formatters.formatToman(convertedQuickToman, useFa, withUnit = true),
                                style = MaterialTheme.typography.titleMedium,
                                color = p.primary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Converted Services Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "لیست قیمت روز آیتم‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenServices()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مدیریت (${Formatters.formatNumber(services.size, useFa)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "مدیریت آیتم‌ها",
                        tint = p.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (services.isEmpty()) {
            item {
                OledCard(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "هنوز آیتمی ثبت نشده است",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "آیتم‌های خود را با قیمت دلاری اضافه کنید تا همیشه به نرخ روز تبدیل شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    YellowPrimaryButton(
                        text = "افزودن اولین آیتم",
                        onClick = onOpenServices,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            items(services, key = { it.id }) { service ->
                val tomanPrice = remember(service.usdPrice, rateState.activeRateToman, template.roundingMode) {
                    Formatters.convertUsdToToman(
                        usd = service.usdPrice,
                        usdRateToman = rateState.activeRateToman,
                        rounding = template.roundingMode
                    )
                }
                OledCard(
                    modifier = Modifier.animateItem(),
                    cornerRadius = p.cardRadius,
                    contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = p.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = Formatters.formatUsd(service.usdPrice, useFa),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.gold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(p.gold.copy(alpha = 0.14f))
                                        .border(0.8.dp, p.gold.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                                Text(
                                    text = if (service.category.isNotBlank()) "${service.category} • ${service.unit}" else "هر ${service.unit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = Formatters.formatToman(tomanPrice, useFa),
                                style = MaterialTheme.typography.titleSmall,
                                color = p.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = "ت",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary,
                                maxLines = 1
                            )
                        }

                        LuxuryAddServiceKey(
                            onClick = { onAddServiceToCart(service) },
                            animateEnabled = plusSpinAnimationEnabled,
                            contentDescription = "افزودن به فاکتور",
                            sizeDp = 28.dp,
                            iconSizeDp = 18.dp,
                            testTag = "home_add_service_${service.id}"
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showManualDialog) {
        ManualRateBottomSheet(
            currentRate = rateState.activeRateToman,
            useFa = useFa,
            onDismiss = { showManualDialog = false },
            onConfirm = { newRate ->
                onSetManualRate(newRate)
                showManualDialog = false
            }
        )
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "اسکن سریع برای فاکتور",
            subtitle = "بارکد یا QR کد آیتم را روبه‌روی دوربین بگیرید",
            continuous = true,
            cartCount = cartCount,
            usePersianDigits = useFa,
            scanFeedback = scanFeedback,
            onOpenInvoices = {
                showBarcodeScanner = false
                scanFeedback = null
                onOpenInvoices()
            },
            onBarcodeScanned = { code ->
                onScanBarcodeToCart(code) { found, message ->
                    scanFeedback = BarcodeScanFeedback(
                        message = message,
                        isSuccess = found,
                        scannedCode = code
                    )
                }
            },
            onDismiss = {
                showBarcodeScanner = false
                scanFeedback = null
            }
        )
    }
}

@Composable
private fun HeroRateCard(
    rateState: RateState,
    useFa: Boolean,
    onRefreshTgju: () -> Unit,
    onOpenManual: () -> Unit,
    onSwitchSource: (RateSource) -> Unit
) {
    val p = AppTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rate_card_bg)
    } else null

    // Only animate the refresh spinner while actively refreshing
    val spinAngle = if (rateState.isRefreshing) {
        val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spin_angle"
        )
        angle
    } else 0f

    val heroRadius = if (p.mode == AppThemeMode.BINANCE) 14.dp else p.cardRadius + 2.dp
    val heroShape = remember(heroRadius) { RoundedCornerShape(heroRadius) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .background(p.heroBackgroundBrush, heroShape)
            .border(1.dp, if (p.isGlass) p.cardBorderBrush else androidx.compose.ui.graphics.SolidColor(p.border), heroShape)
    ) {
        if (p.isGlass) {
            AsyncImage(
                model = R.drawable.img_rate_card_bg,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.14f)
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "نرخ مبنای دلار آمریکا (USD)",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                RateSourcePill(source = rateState.source)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary numeric readout well
            val wellShape = remember(p.wellRadius) { RoundedCornerShape(p.wellRadius + 2.dp) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(wellShape)
                    .background(p.well, wellShape)
                    .border(
                        1.dp,
                        if (p.mode == AppThemeMode.BINANCE) p.border else p.primary.copy(alpha = 0.35f),
                        wellShape
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedPriceText(
                            text = Formatters.formatToman(rateState.activeRateToman, useFa),
                            style = MaterialTheme.typography.displayLarge,
                            color = if (p.mode == AppThemeMode.BINANCE) p.textPrimary else p.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "تومان",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val change = rateState.tgjuChangeToman
                        val changePct = rateState.tgjuChangePercent
                        if (rateState.source == RateSource.TGJU && change != null) {
                            val isDown = change < 0
                            // Binance trading palette: green for up/positive change, red for down
                            val tint = if (isDown) p.danger else p.positive
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isDown) p.dangerContainer else p.positiveContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDown) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = changePct ?: Formatters.formatToman(kotlin.math.abs(change), useFa),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tint,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = if (rateState.source == RateSource.TGJU) {
                                "بروزرسانی: ${rateState.tgjuUpdatedTime ?: Formatters.relativeTimeFa(rateState.tgjuFetchedAtMillis)}"
                            } else {
                                "تنظیم شده به‌صورت دستی"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary
                        )
                    }

                    if (rateState.source == RateSource.TGJU && rateState.tgjuLowToman != null && rateState.tgjuHighToman != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "کف: ${Formatters.formatToman(rateState.tgjuLowToman, useFa)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.positive
                            )
                            Text(
                                text = "سقف: ${Formatters.formatToman(rateState.tgjuHighToman, useFa)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.danger
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Merged top rate-source selector with compact inverted-accent icon buttons (no tgju text here)
            MergedRateSourceBar(
                activeSource = rateState.source,
                isRefreshing = rateState.isRefreshing,
                spinAngle = spinAngle,
                onSelectAuto = {
                    if (rateState.source != RateSource.TGJU) onSwitchSource(RateSource.TGJU)
                },
                onRefreshAuto = {
                    if (rateState.source != RateSource.TGJU) onSwitchSource(RateSource.TGJU)
                    onRefreshTgju()
                },
                onOpenManual = onOpenManual
            )
        }
    }
}

@Composable
private fun MergedRateSourceBar(
    activeSource: RateSource,
    isRefreshing: Boolean,
    spinAngle: Float,
    onSelectAuto: () -> Unit,
    onRefreshAuto: () -> Unit,
    onOpenManual: () -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val selectedIndex = if (activeSource == RateSource.TGJU) 0 else 1
    val trackRadius = p.wellRadius + 3.dp
    val thumbRadius = p.wellRadius
    val trackShape = remember(trackRadius) { RoundedCornerShape(trackRadius) }
    val thumbShape = remember(thumbRadius) { RoundedCornerShape(thumbRadius) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(trackShape)
            .background(p.well, trackShape)
            .border(1.dp, p.border, trackShape)
            .padding(4.dp)
    ) {
        val segWidth = maxWidth / 2
        val animatedIndex by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = tween(durationMillis = 95, easing = EaseOutSnappy),
            label = "merged_rate_seg_slide"
        )

        // Sliding active indicator
        Box(
            modifier = Modifier
                .width(segWidth)
                .fillMaxHeight()
                .offset {
                    val px = with(density) { segWidth.toPx() }
                    IntOffset((animatedIndex * px).roundToInt(), 0)
                }
                .clip(thumbShape)
                .background(
                    if (p.mode == AppThemeMode.FLUTTER || p.mode == AppThemeMode.REACT) p.accentContainer
                    else p.surfaceElevated,
                    thumbShape
                )
                .border(
                    1.dp,
                    if (p.isGlass) Color.White.copy(alpha = 0.55f) else p.primary.copy(alpha = 0.48f),
                    thumbShape
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            // Auto segment + compact inverted accent Refresh icon chip
            val isAuto = selectedIndex == 0
            val autoFg by animateColorAsState(
                targetValue = if (isAuto) p.primary else p.textSecondary,
                animationSpec = tween(80, easing = EaseOutSnappy),
                label = "auto_seg_fg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onSelectAuto()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    .padding(horizontal = 6.dp)
                    .testTag("rate_source_toggle_0"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isRefreshing) "در حال دریافت" else "خودکار",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isAuto) FontWeight.ExtraBold else FontWeight.Medium,
                    color = autoFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 6.dp)
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAuto) p.primary else p.surfaceHigher)
                        .border(
                            0.8.dp,
                            if (isAuto) p.primary else p.border,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = !isRefreshing) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRefreshAuto()
                        }
                        .testTag("refresh_tgju_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "بروزرسانی نرخ",
                        tint = if (isAuto) p.onPrimary else p.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(if (isRefreshing) spinAngle else 0f)
                    )
                }
            }

            // Manual segment + compact inverted accent Edit icon chip
            val isManual = selectedIndex == 1
            val manualFg by animateColorAsState(
                targetValue = if (isManual) p.primary else p.textSecondary,
                animationSpec = tween(80, easing = EaseOutSnappy),
                label = "manual_seg_fg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onOpenManual()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    .padding(horizontal = 6.dp)
                    .testTag("rate_source_toggle_1"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "نرخ دستی",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isManual) FontWeight.ExtraBold else FontWeight.Medium,
                    color = manualFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 6.dp)
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isManual) p.primary else p.surfaceHigher)
                        .border(
                            0.8.dp,
                            if (isManual) p.primary else p.border,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenManual()
                        }
                        .testTag("manual_rate_button"),
                    contentAlignment = Alignment.Center
                ) {
                    MorphingIcon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "ویرایش دستی نرخ",
                        tint = if (isManual) p.onPrimary else p.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualRateBottomSheet(
    currentRate: Long,
    useFa: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val p = AppTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    var rateText by remember { mutableStateOf(currentRate.toString()) }
    val parsed = Formatters.parseLong(rateText) ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.surfaceSolid,
        contentColor = p.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "تنظیم دستی نرخ دلار (تومان)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            FactorOutlinedTextField(
                value = rateText,
                onValueChange = { rateText = Formatters.sanitizeNumberInput(it) },
                label = { Text("نرخ هر دلار (تومان)") },
                suffix = { Text("تومان", color = p.primary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                forceLtr = true,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .testTag("manual_rate_input")
            )
            if (parsed > 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoRecessedWell(cornerRadius = p.wellRadius)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "معادل: ${Formatters.formatToman(parsed, useFa, withUnit = true)}  (${Formatters.formatToman(parsed * 10, useFa)} ریال)",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.primary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-1000L to "-۱,۰۰۰", -500L to "-۵۰۰", 500L to "+۵۰۰", 1000L to "+۱,۰۰۰").forEach { (delta, lbl) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(p.wellRadius))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.border, RoundedCornerShape(p.wellRadius))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val next = (parsed + delta).coerceAtLeast(1000L)
                                rateText = next.toString()
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (delta > 0) p.positive else p.danger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            YellowPrimaryButton(
                text = "ثبت نرخ دستی",
                enabled = parsed >= 1000L,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConfirm(parsed)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "confirm_manual_rate_button"
            )
        }
    }
}

@Composable
fun oledTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AppTheme.palette.primary,
    unfocusedBorderColor = AppTheme.palette.border,
    focusedLabelColor = AppTheme.palette.primary,
    unfocusedLabelColor = AppTheme.palette.textSecondary,
    cursorColor = AppTheme.palette.primary,
    focusedTextColor = AppTheme.palette.textPrimary,
    unfocusedTextColor = AppTheme.palette.textPrimary,
    focusedContainerColor = AppTheme.palette.well,
    unfocusedContainerColor = AppTheme.palette.well
)
