package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.InvoiceTemplate
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.components.OledCard
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.RateSourcePill
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.YellowTintContainer
import com.example.util.Formatters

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
    modifier: Modifier = Modifier
) {
    val useFa = template.usePersianDigits
    var showManualDialog by remember { mutableStateOf(false) }
    var converterUsdText by remember { mutableStateOf("100") }

    val convertedQuickToman = remember(converterUsdText, rateState.activeRateToman, template.roundingMode) {
        val usd = Formatters.parseDouble(converterUsdText) ?: 0.0
        Formatters.convertUsdToToman(usd, rateState.activeRateToman, template.roundingMode)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SignalYellow)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "دلارفاکتور",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = template.businessName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Active Cart Shortcut Button
                Surface(
                    onClick = onOpenInvoices,
                    shape = RoundedCornerShape(14.dp),
                    color = if (cartCount > 0) YellowTintContainer else GraphiteSurface,
                    border = BorderStroke(
                        1.dp,
                        if (cartCount > 0) SignalYellow.copy(alpha = 0.6f) else HairlineBorder
                    ),
                    modifier = Modifier.testTag("home_cart_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = "فاکتور جاری",
                            tint = if (cartCount > 0) SignalYellow else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (cartCount > 0) {
                                "فاکتور (${Formatters.formatNumber(cartCount, useFa)})"
                            } else {
                                "فاکتور جدید"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (cartCount > 0) SignalYellow else TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Hero USD Rate Card with OLED Abstract Backdrop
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

        // Error inline notice (if TGJU failed)
        item {
            AnimatedVisibility(visible = rateState.lastError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF231113),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rateState.lastError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCA5A5),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نرخ دستی",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalYellow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showManualDialog = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Instant Quick Converter Strip
        item {
            OledCard(
                contentPadding = PaddingValues(14.dp),
                backgroundColor = CarbonSurface
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyExchange,
                        contentDescription = null,
                        tint = SignalYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مبدل سریع دلار به تومان",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = converterUsdText,
                        onValueChange = { converterUsdText = Formatters.sanitizeNumberInput(it, allowDecimal = true) },
                        label = { Text("مبلغ (دلار)") },
                        prefix = { Text("$", color = SignalYellow, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = oledTextFieldColors(),
                        modifier = Modifier
                            .weight(0.45f)
                            .testTag("quick_converter_usd_input")
                    )

                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(YellowTintContainer)
                            .border(1.dp, SignalYellow.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Column {
                            Text(
                                text = "معادل تومانی",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = Formatters.formatToman(convertedQuickToman, useFa, withUnit = true),
                                style = MaterialTheme.typography.titleMedium,
                                color = SignalYellow,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "لیست قیمت روز خدمات",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenServices() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مدیریت",
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalYellow
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "مدیریت خدمات",
                        tint = SignalYellow,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (services.isEmpty()) {
            item {
                OledCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "هنوز خدمتی ثبت نشده است",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "خدمات خود را با قیمت دلاری اضافه کنید تا همیشه به نرخ روز تبدیل شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    YellowPrimaryButton(
                        text = "افزودن اولین خدمت",
                        onClick = onOpenServices,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            items(services, key = { it.id }) { service ->
                val tomanPrice = Formatters.convertUsdToToman(
                    usd = service.usdPrice,
                    usdRateToman = rateState.activeRateToman,
                    rounding = template.roundingMode
                )
                OledCard(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    backgroundColor = CarbonSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = service.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = Formatters.formatUsd(service.usdPrice, useFa),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalYellow,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(YellowTintContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                                Text(
                                    text = "هر ${service.unit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatToman(tomanPrice, useFa),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "تومان",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = { onAddServiceToCart(service) },
                            modifier = Modifier.testTag("home_add_service_${service.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SignalYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "افزودن به فاکتور",
                                    tint = OnYellowText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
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
}

@Composable
private fun HeroRateCard(
    rateState: RateState,
    useFa: Boolean,
    onRefreshTgju: () -> Unit,
    onOpenManual: () -> Unit,
    onSwitchSource: (RateSource) -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rate_card_bg)
    } else null

    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(OledBlack)
            .border(1.dp, SignalYellow.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_rate_card_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.75f)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "نرخ مبنای دلار آمریکا",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary
                )
                RateSourcePill(source = rateState.source)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = Formatters.formatToman(rateState.activeRateToman, useFa),
                    style = MaterialTheme.typography.displayLarge,
                    color = SignalYellow,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "تومان",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Secondary meta row (Rial + high/low/change if available from TGJU)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val change = rateState.tgjuChangeToman
                val changePct = rateState.tgjuChangePercent
                if (rateState.source == RateSource.TGJU && change != null) {
                    val isDown = change < 0
                    val tint = if (isDown) LiveGreen else DangerRed
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isDown) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(16.dp)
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
                    color = TextSecondary
                )
            }

            if (rateState.source == RateSource.TGJU && rateState.tgjuLowToman != null && rateState.tgjuHighToman != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "کف: ${Formatters.formatToman(rateState.tgjuLowToman, useFa)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                    Text(
                        text = "سقف: ${Formatters.formatToman(rateState.tgjuHighToman, useFa)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SegmentedPillSelector(
                options = listOf(RateSource.TGJU, RateSource.MANUAL),
                selected = rateState.source,
                onSelect = onSwitchSource,
                labelProvider = { if (it == RateSource.TGJU) "خودکار (TGJU)" else "نرخ دستی" },
                testTagPrefix = "rate_source_toggle"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YellowPrimaryButton(
                    text = if (rateState.isRefreshing) "در حال دریافت..." else "بروزرسانی از TGJU",
                    onClick = onRefreshTgju,
                    enabled = !rateState.isRefreshing,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier
                                .size(19.dp)
                                .rotate(if (rateState.isRefreshing) spinAngle else 0f)
                        )
                    },
                    modifier = Modifier.weight(1.2f),
                    testTag = "refresh_tgju_button"
                )
                OledOutlinedButton(
                    text = "ویرایش دستی",
                    onClick = onOpenManual,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = SignalYellow,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    borderColor = SignalYellow.copy(alpha = 0.4f),
                    contentColor = SignalYellow,
                    modifier = Modifier.weight(1f),
                    testTag = "manual_rate_button"
                )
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rateText by remember { mutableStateOf(currentRate.toString()) }
    val parsed = Formatters.parseLong(rateText) ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GraphiteSurface,
        contentColor = TextPrimary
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
            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = Formatters.sanitizeNumberInput(it) },
                label = { Text("قیمت هر ۱ دلار به تومان") },
                suffix = { Text("تومان", color = SignalYellow) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_rate_input")
            )
            if (parsed > 0L) {
                Text(
                    text = "معادل: ${Formatters.formatToman(parsed, useFa, withUnit = true)}  (${Formatters.formatToman(parsed * 10, useFa)} ریال)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SignalYellow
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-1000L to "-۱,۰۰۰", -500L to "-۵۰۰", 500L to "+۵۰۰", 1000L to "+۱,۰۰۰").forEach { (delta, lbl) ->
                    Surface(
                        onClick = {
                            val next = (parsed + delta).coerceAtLeast(1000L)
                            rateText = next.toString()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (delta > 0) SignalYellow else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            YellowPrimaryButton(
                text = "ثبت نرخ دستی",
                enabled = parsed >= 1000L,
                onClick = { onConfirm(parsed) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "confirm_manual_rate_button"
            )
        }
    }
}

@Composable
fun oledTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SignalYellow,
    unfocusedBorderColor = HairlineBorder,
    focusedLabelColor = SignalYellow,
    unfocusedLabelColor = TextSecondary,
    cursorColor = SignalYellow,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = OledBlack,
    unfocusedContainerColor = OledBlack
)
