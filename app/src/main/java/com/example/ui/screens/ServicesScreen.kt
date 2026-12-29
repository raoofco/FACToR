package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddServiceDraft
import com.example.data.model.AppThemeMode
import com.example.data.model.InvoiceTemplate
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CategoryManagerBottomSheet
import com.example.ui.components.FactorOutlinedTextField
import com.example.ui.components.EmptyInvoiceArtwork
import com.example.ui.components.LuxuryAddServiceKey
import com.example.ui.components.OledCard
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoRecessedWell
import com.example.data.network.OnlineSuggestionOutcome
import com.example.data.network.PriceSuggestion
import com.example.data.network.SmartServiceEstimator
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@Composable
fun ServicesScreen(
    services: List<ServiceEntity>,
    customCategories: List<String>,
    rateState: RateState,
    template: InvoiceTemplate,
    serviceEstimator: SmartServiceEstimator,
    addServiceDraft: AddServiceDraft = AddServiceDraft(),
    triangularBottomBar: Boolean = false,
    bottomBarFloating: Boolean = true,
    onUpdateAddServiceDraft: (AddServiceDraft) -> Unit = {},
    onClearAddServiceDraft: () -> Unit = {},
    onSaveService: (ServiceEntity) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit,
    onDuplicateService: (ServiceEntity) -> Unit = {},
    onToggleServiceStar: (ServiceEntity) -> Unit = {},
    onAddCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddServiceToCart: (ServiceEntity) -> Unit,
    plusSpinAnimationEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val useFa = template.usePersianDigits
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ServiceEntity?>(null) }

    val categories = remember(services, customCategories) {
        listOf("همه") + (services.map { it.category } + customCategories)
            .map { it.trim() }
            .filter { it.isNotBlank() && it != "همه" }
            .distinct()
    }

    val filtered = remember(services, query, selectedCategory) {
        services.filter { s ->
            val matchCat = selectedCategory == "همه" || s.category == selectedCategory
            val q = query.trim()
            val matchQ = q.isEmpty() || s.name.contains(q, true) ||
                s.description.contains(q, true) || s.category.contains(q, true) ||
                s.barcode.contains(q, true)
            matchCat && matchQ
        }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val parentTopSafeGap = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding() + 18.dp
    val floatClearance = com.example.ui.LocalFloatingBottomClearance.current
    val listBottomLift = if (floatClearance > 0.dp) floatClearance + navBarBottom else 0.dp
    // Exact button height from the bottom edge (eliminating Scaffold's extra 16dp FAB gap)
    // so the button sits snug against both the triangular shoulder and linear dock!
    val fabBottomLift = when {
        triangularBottomBar && bottomBarFloating -> 94.dp + navBarBottom
        triangularBottomBar -> 84.dp + navBarBottom
        floatClearance >= 98.dp -> 90.dp + navBarBottom
        bottomBarFloating -> 84.dp + navBarBottom
        else -> 10.dp
    }
    val fabEndMargin = if (triangularBottomBar) 12.dp else 16.dp

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Top bar aligned with other tabs: title on right (RTL Start) + compact Categories & rate on left
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مدیریت آیتم‌ها",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showCategoryManager = true
                            },
                            shape = RoundedCornerShape(p.wellRadius),
                            color = p.accentContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, p.primary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("manage_categories_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Category,
                                    contentDescription = "مدیریت دسته‌ها",
                                    tint = p.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "دسته‌ها",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.primary,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Text(
                            text = "دلار: ${Formatters.formatToman(rateState.activeRateToman, useFa)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .skeuoRecessedWell(cornerRadius = 8.dp)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FactorOutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "جستجوی آیتم یا دسته‌بندی...",
                            color = p.textTertiary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = p.primary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "پاک کردن جستجو",
                                    tint = p.textSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    compact = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("services_search_input")
                )

                if (categories.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            val chipShape = remember(p.wellRadius) { RoundedCornerShape(p.wellRadius) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(chipShape)
                                    .let {
                                        if (isSelected) {
                                            if (p.mode == AppThemeMode.BINANCE) it.background(p.primary, chipShape)
                                            else it.background(p.primaryBrush, chipShape)
                                        } else {
                                            it
                                                .background(p.surface, chipShape)
                                                .border(1.dp, p.border, chipShape)
                                        }
                                    }
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCategory = cat
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) p.onPrimary else p.textSecondary,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyInvoiceArtwork(
                    title = if (services.isEmpty()) "لیست آیتم‌ها خالی است" else "موردی پیدا نشد",
                    subtitle = if (services.isEmpty()) {
                        "آیتم‌های خود را با قیمت دلاری تعریف کنید تا با نرخ روز دلار به تومان تبدیل شوند."
                    } else {
                        "عبارت جستجو یا فیلتر دسته‌بندی را تغییر دهید."
                    },
                    actionButton = if (services.isEmpty()) {
                        {
                            YellowPrimaryButton(
                                text = "افزودن اولین آیتم",
                                onClick = {
                                    editingService = null
                                    showEditor = true
                                }
                            )
                        }
                    } else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp + listBottomLift),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { service ->
                        val toman = remember(service.usdPrice, rateState.activeRateToman, template.roundingMode) {
                            Formatters.convertUsdToToman(
                                usd = service.usdPrice,
                                usdRateToman = rateState.activeRateToman,
                                rounding = template.roundingMode
                            )
                        }
                        OledCard(
                            modifier = Modifier.animateItem(),
                            cornerRadius = p.cardRadius,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Row 1: Full-width item name, description, price badges & barcode
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (service.isStarred) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "آیتم ستاره‌دار",
                                                tint = p.primary,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = service.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                                            color = p.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (service.isStarred && service.invoiceAddCount > 0) {
                                            Text(
                                                text = "×${Formatters.formatNumber(service.invoiceAddCount, useFa)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = p.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (service.description.isNotBlank()) {
                                        Text(
                                            text = service.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.textTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = Formatters.formatUsd(service.usdPrice, useFa),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.onPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(p.primary)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                        Text(
                                            text = "${Formatters.formatToman(toman, useFa)} ت / ${service.unit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.positive,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (service.barcode.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.QrCodeScanner,
                                                    contentDescription = "بارکد آیتم",
                                                    tint = p.textTertiary,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    text = service.barcode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = p.textTertiary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (service.costUsdPrice > 0.0) {
                                        val costToman = remember(service.costUsdPrice, rateState.activeRateToman, template.roundingMode) {
                                            Formatters.convertUsdToToman(
                                                usd = service.costUsdPrice,
                                                usdRateToman = rateState.activeRateToman,
                                                rounding = template.roundingMode
                                            )
                                        }
                                        val profitToman = toman - costToman
                                        val profitPct = if (costToman > 0L) {
                                            (profitToman.toDouble() * 100.0) / costToman.toDouble()
                                        } else 0.0
                                        val profitColor = if (profitToman < 0L) p.danger else p.positive
                                        val sign = if (profitToman > 0L) "+" else ""
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(profitColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.TrendingUp,
                                                contentDescription = "میزان سود",
                                                tint = profitColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "سود: $sign${Formatters.formatToman(profitToman, useFa, withUnit = true)} (${Formatters.formatPercent(profitPct, useFa)})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = profitColor,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = p.border.copy(alpha = 0.45f))

                                // Row 2 (RTL order from right to left): [Star, Edit] -> [Prominent Add] -> [Copy, Delete]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Right side (RTL Start): Star, then Edit
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SkeuoSquareActionKey(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleServiceStar(service)
                                            },
                                            contentDescription = if (service.isStarred) "برداشتن ستاره" else "ستاره‌دار کردن",
                                            isPrimaryYellow = false,
                                            sizeDp = 30.dp,
                                            testTag = "star_service_${service.id}"
                                        ) {
                                            Icon(
                                                imageVector = if (service.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = if (service.isStarred) "ستاره‌دار" else "بدون ستاره",
                                                tint = if (service.isStarred) p.primary else p.textSecondary,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        SkeuoSquareActionKey(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                editingService = service
                                                showEditor = true
                                            },
                                            contentDescription = "ویرایش آیتم",
                                            isPrimaryYellow = false,
                                            sizeDp = 30.dp,
                                            testTag = "edit_service_${service.id}"
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "ویرایش آیتم",
                                                tint = p.textSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Center: larger, more prominent Add to Invoice key
                                    LuxuryAddServiceKey(
                                        onClick = { onAddServiceToCart(service) },
                                        animateEnabled = plusSpinAnimationEnabled,
                                        contentDescription = "افزودن به فاکتور",
                                        sizeDp = 38.dp,
                                        iconSizeDp = 22.dp,
                                        testTag = "add_service_to_cart_${service.id}"
                                    )

                                    // Left side (RTL End): Copy, then Delete
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SkeuoSquareActionKey(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDuplicateService(service)
                                            },
                                            contentDescription = "کپی آیتم",
                                            isPrimaryYellow = false,
                                            sizeDp = 30.dp,
                                            testTag = "duplicate_service_${service.id}"
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "کپی آیتم",
                                                tint = p.textSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        SkeuoSquareActionKey(
                                            onClick = { pendingDelete = service },
                                            contentDescription = "حذف آیتم",
                                            isPrimaryYellow = false,
                                            sizeDp = 30.dp,
                                            testTag = "delete_service_${service.id}"
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف آیتم",
                                                tint = p.danger,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (fabPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.62f),
        label = "fab_scale"
    )
    val fabShape = remember(p.buttonRadius) { RoundedCornerShape(p.buttonRadius + 4.dp) }
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = fabEndMargin, bottom = fabBottomLift)
            .graphicsLayer {
                scaleX = fabScale
                scaleY = fabScale
            }
            .clip(fabShape)
            .background(p.primary, fabShape)
            .clickable(
                interactionSource = fabInteraction,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                editingService = null
                showEditor = true
            }
            .padding(
                horizontal = if (triangularBottomBar) 11.dp else 16.dp,
                vertical = if (triangularBottomBar) 9.dp else 12.dp
            )
            .testTag("add_service_fab")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (triangularBottomBar) 4.dp else 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "افزودن آیتم جدید",
                tint = p.onPrimary,
                modifier = Modifier.size(if (triangularBottomBar) 19.dp else 22.dp)
            )
            Text(
                text = if (triangularBottomBar) "جدید" else "آیتم جدید",
                style = if (triangularBottomBar) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                color = p.onPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
    }

    if (showCategoryManager) {
        CategoryManagerBottomSheet(
            services = services,
            customCategories = customCategories,
            usePersianDigits = useFa,
            onAddCategory = onAddCategory,
            onRenameCategory = { oldName, newName ->
                onRenameCategory(oldName, newName)
                if (selectedCategory == oldName) selectedCategory = newName
            },
            onDeleteCategory = { catName ->
                onDeleteCategory(catName)
                if (selectedCategory == catName) selectedCategory = "همه"
            },
            onDismiss = { showCategoryManager = false }
        )
    }

    if (showEditor) {
        val allCategories = remember(services, customCategories) {
            (customCategories +
                services.map { it.category }.filter { it.isNotBlank() }).distinct()
        }
        ServiceEditorBottomSheet(
            initial = editingService,
            activeCategoryTab = selectedCategory,
            addServiceDraft = addServiceDraft,
            activeRateToman = rateState.activeRateToman,
            template = template,
            existingCategories = allCategories,
            serviceEstimator = serviceEstimator,
            topSafeGap = parentTopSafeGap,
            onUpdateDraft = onUpdateAddServiceDraft,
            onClearDraft = onClearAddServiceDraft,
            onRenameCategory = { oldName, newName ->
                onRenameCategory(oldName, newName)
                if (selectedCategory == oldName) selectedCategory = newName
            },
            onDismiss = { showEditor = false },
            onSave = { saved ->
                if (editingService == null) {
                    onClearAddServiceDraft()
                }
                onSaveService(saved)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = p.surfaceSolid,
            title = { Text("حذف آیتم", color = p.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "آیا مطمئن هستید که می‌خواهید «${target.name}» را حذف کنید؟",
                    color = p.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDeleteService(target)
                    pendingDelete = null
                }) {
                    Text("حذف", color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("انصراف", color = p.textPrimary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditorBottomSheet(
    initial: ServiceEntity?,
    activeCategoryTab: String,
    addServiceDraft: AddServiceDraft,
    activeRateToman: Long,
    template: InvoiceTemplate,
    existingCategories: List<String>,
    serviceEstimator: SmartServiceEstimator,
    topSafeGap: androidx.compose.ui.unit.Dp,
    onUpdateDraft: (AddServiceDraft) -> Unit,
    onClearDraft: () -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (ServiceEntity) -> Unit
) {
    val p = AppTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val useFa = template.usePersianDigits
    val isFromAllTab = activeCategoryTab == "همه"

    val isNew = initial == null
    var name by remember { mutableStateOf(initial?.name ?: addServiceDraft.name) }
    var usdText by remember {
        mutableStateOf(
            if (initial != null) Formatters.formatUsdForInput(initial.usdPrice) else addServiceDraft.usdText
        )
    }
    var tomanText by remember {
        mutableStateOf(
            if (initial != null && initial.usdPrice > 0.0 && activeRateToman > 0L) {
                Formatters.convertUsdToToman(initial.usdPrice, activeRateToman, template.roundingMode).toString()
            } else addServiceDraft.tomanText
        )
    }
    var costUsdText by remember {
        mutableStateOf(
            if (initial != null) {
                if (initial.costUsdPrice > 0.0) Formatters.formatUsdForInput(initial.costUsdPrice) else ""
            } else addServiceDraft.costUsdText
        )
    }
    var costTomanText by remember {
        mutableStateOf(
            if (initial != null) {
                if (initial.costUsdPrice > 0.0 && activeRateToman > 0L) {
                    Formatters.convertUsdToToman(initial.costUsdPrice, activeRateToman, template.roundingMode).toString()
                } else ""
            } else addServiceDraft.costTomanText
        )
    }
    var unit by remember { mutableStateOf(initial?.unit ?: addServiceDraft.unit.ifBlank { "پروژه" }) }
    var category by remember {
        mutableStateOf(
            when {
                initial != null -> initial.category
                !isFromAllTab -> activeCategoryTab
                addServiceDraft.category.isNotBlank() -> addServiceDraft.category
                else -> ""
            }
        )
    }
    var localCustomCategories by remember { mutableStateOf<List<String>>(emptyList()) }
    var description by remember { mutableStateOf(initial?.description ?: addServiceDraft.description) }
    var barcode by remember { mutableStateOf(initial?.barcode ?: addServiceDraft.barcode) }
    var isStarred by remember { mutableStateOf(initial?.isStarred ?: addServiceDraft.isStarred) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    var categoryManuallyEdited by remember { mutableStateOf(initial != null || !isFromAllTab || addServiceDraft.category.isNotBlank()) }
    var unitManuallyEdited by remember { mutableStateOf(initial != null || addServiceDraft.unit.isNotBlank()) }
    var isSearchingPrice by remember { mutableStateOf(false) }
    var priceSuggestion by remember { mutableStateOf<PriceSuggestion?>(null) }
    var searchHintError by remember { mutableStateOf<String?>(null) }
    var autoPredictedCategory by remember { mutableStateOf(false) }

    var showNewCategoryInput by remember { mutableStateOf(false) }
    var newCategoryDraft by remember { mutableStateOf("") }
    var renameTargetCategory by remember { mutableStateOf<String?>(null) }
    var renameDraftText by remember { mutableStateOf("") }

    fun syncDraftIfNew() {
        if (isNew) {
            val hasAny = name.isNotBlank() || usdText.isNotBlank() || tomanText.isNotBlank() ||
                costUsdText.isNotBlank() || costTomanText.isNotBlank() ||
                description.isNotBlank() || barcode.isNotBlank() || isStarred
            onUpdateDraft(
                AddServiceDraft(
                    name = name,
                    usdText = usdText,
                    tomanText = tomanText,
                    costUsdText = costUsdText,
                    costTomanText = costTomanText,
                    unit = unit,
                    category = if (isFromAllTab) category else addServiceDraft.category,
                    description = description,
                    barcode = barcode,
                    isStarred = isStarred,
                    hasUserTyped = hasAny
                )
            )
        }
    }

    val usdVal = Formatters.parseDouble(usdText) ?: 0.0
    val tomanVal = Formatters.parseLong(tomanText) ?: 0L
    val costUsdVal = Formatters.parseDouble(costUsdText) ?: 0.0
    val costTomanVal = Formatters.parseLong(costTomanText) ?: 0L
    val unitPresets = listOf("پروژه", "ساعت", "دستگاه", "عدد", "متر", "ترک", "تابلو", "مورد")
    val categoryPresets = remember(existingCategories, localCustomCategories, category) {
        (existingCategories + localCustomCategories + listOfNotNull(category.takeIf { it.isNotBlank() })).distinct()
    }

    val dollarLitUp = name.trim().length >= 2
    val dollarBgColor by animateColorAsState(
        targetValue = if (dollarLitUp) p.primary else p.well,
        animationSpec = tween(85),
        label = "dollar_btn_bg"
    )
    val dollarTintColor by animateColorAsState(
        targetValue = if (dollarLitUp) p.onPrimary else p.textTertiary,
        animationSpec = tween(85),
        label = "dollar_btn_tint"
    )
    val pulseTransition = rememberInfiniteTransition(label = "dollar_glow")
    val glowScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (dollarLitUp && !isSearchingPrice) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dollar_glow_scale"
    )

    fun formatUsdInput(v: Double): String {
        return if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    }

    fun triggerSmartDollarLookup() {
        if (!dollarLitUp || isSearchingPrice) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        isSearchingPrice = true
        searchHintError = null
        scope.launch {
            val catDeferred = async {
                serviceEstimator.suggestCategoryAndUnitOnline(
                    serviceName = name,
                    existingCategories = existingCategories
                )
            }
            val priceDeferred = async {
                serviceEstimator.searchIranianWebAveragePrice(
                    serviceName = name,
                    activeRateToman = activeRateToman
                )
            }
            val catOutcome = catDeferred.await()
            val priceResult = priceDeferred.await()
            isSearchingPrice = false

            when (catOutcome) {
                is OnlineSuggestionOutcome.Success -> {
                    // Auto-fill category ONLY when adding from the "همه" (All) tab!
                    if (isFromAllTab && isNew) {
                        category = catOutcome.result.category
                        autoPredictedCategory = true
                    }
                    if (!unitManuallyEdited && catOutcome.result.unit.isNotBlank()) {
                        unit = catOutcome.result.unit
                    }
                }
                is OnlineSuggestionOutcome.OfflineOrError -> {
                    if (isFromAllTab && isNew) {
                        searchHintError = catOutcome.message
                    }
                }
            }

            if (priceResult != null) {
                priceSuggestion = priceResult
                usdText = Formatters.formatUsdForInput(priceResult.usdPrice)
                tomanText = if (priceResult.usdPrice > 0.0 && activeRateToman > 0L) {
                    Formatters.convertUsdToToman(priceResult.usdPrice, activeRateToman, template.roundingMode).toString()
                } else ""
            } else if (searchHintError == null) {
                priceSuggestion = null
                searchHintError = "قیمتی در نتایج وب برای این عنوان یافت نشد؛ می‌توانید دستی وارد کنید."
            }
            syncDraftIfNew()
        }
    }

    val bottomNavGap = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    val sheetScrollState = rememberScrollState()
    // Consume leftover upward drag & fling so overscrolling the inner Column never tugs/jitters the sheet
    val absorbUpwardOverscroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                return if (available.y < 0f) {
                    androidx.compose.ui.geometry.Offset(0f, available.y)
                } else {
                    androidx.compose.ui.geometry.Offset.Zero
                }
            }

            override suspend fun onPostFling(
                consumed: androidx.compose.ui.unit.Velocity,
                available: androidx.compose.ui.unit.Velocity
            ): androidx.compose.ui.unit.Velocity {
                return if (available.y < 0f) {
                    androidx.compose.ui.unit.Velocity(0f, available.y)
                } else {
                    androidx.compose.ui.unit.Velocity.Zero
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.surfaceSolid,
        contentColor = p.textPrimary,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = Modifier.padding(top = topSafeGap)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nestedScroll(absorbUpwardOverscroll)
                .verticalScroll(sheetScrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp + bottomNavGap)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row + glowing '$' smart price/category trigger directly above the service name field
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (initial == null) "افزودن آیتم جدید" else "ویرایش آیتم",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (isNew && (name.isNotBlank() || usdText.isNotBlank() || costUsdText.isNotBlank() || description.isNotBlank() || barcode.isNotBlank())) {
                        TextButton(
                            onClick = {
                                name = ""
                                usdText = ""
                                tomanText = ""
                                costUsdText = ""
                                costTomanText = ""
                                unit = "پروژه"
                                category = if (isFromAllTab) "" else activeCategoryTab
                                description = ""
                                barcode = ""
                                isStarred = false
                                priceSuggestion = null
                                searchHintError = null
                                autoPredictedCategory = false
                                categoryManuallyEdited = !isFromAllTab
                                unitManuallyEdited = false
                                onClearDraft()
                            }
                        ) {
                            Text("پاک کردن", style = MaterialTheme.typography.labelSmall, color = p.danger)
                        }
                    }
                }

                // Lit-up Dollar ($) badge button that fills today's market price & predicts category online
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = glowScale
                            scaleY = glowScale
                        }
                        .clip(CircleShape)
                        .background(dollarBgColor)
                        .border(
                            width = if (dollarLitUp) 1.5.dp else 1.dp,
                            color = if (dollarLitUp) Color.White.copy(alpha = 0.55f) else p.border,
                            shape = CircleShape
                        )
                        .clickable(enabled = dollarLitUp && !isSearchingPrice) {
                            triggerSmartDollarLookup()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("estimate_web_price_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSearchingPrice) {
                        CircularProgressIndicator(
                            color = p.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AttachMoney,
                            contentDescription = "پر کردن اجرت و تشخیص آنلاین دسته",
                            tint = dollarTintColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = when {
                            isSearchingPrice -> "در حال جستجو..."
                            dollarLitUp -> "نرخ روز"
                            else -> "نرخ"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = dollarTintColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (dollarLitUp && priceSuggestion == null && !isSearchingPrice) {
                Text(
                    text = if (isFromAllTab && isNew) {
                        "علامت $ روشن شد — لمس کنید تا قیمت روز و دسته‌بندی آنلاین پر شوند."
                    } else {
                        "علامت $ روشن شد — لمس کنید تا میانگین قیمت وب بررسی شود."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = p.primary
                )
            }

            FactorOutlinedTextField(
                value = name,
                onValueChange = { next ->
                    name = next
                    syncDraftIfNew()
                },
                label = { Text("نام آیتم") },
                singleLine = true,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .testTag("service_name_input")
            )

            priceSuggestion?.let { s ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.well)
                        .border(1.dp, p.positive.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${if (s.fromWeb) "🌐" else "📊"} ${s.sourceLabel} (قابل ویرایش دستی)",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.positive,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "میانگین: ${Formatters.formatToman(s.avgToman, useFa, true)} (بازه ${Formatters.formatToman(s.minToman, useFa)} تا ${Formatters.formatToman(s.maxToman, useFa)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }
            }

            searchHintError?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = p.gold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FactorOutlinedTextField(
                    value = usdText,
                    onValueChange = { raw ->
                        val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = true)
                        usdText = clean
                        val parsedUsd = clean.toDoubleOrNull() ?: 0.0
                        tomanText = if (parsedUsd > 0.0 && activeRateToman > 0L) {
                            Formatters.convertUsdToToman(parsedUsd, activeRateToman, template.roundingMode).toString()
                        } else ""
                        syncDraftIfNew()
                    },
                    label = { Text("قیمت دلاری") },
                    prefix = { Text("$", color = p.primary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .weight(0.58f)
                        .testTag("service_usd_input")
                )
                FactorOutlinedTextField(
                    value = unit,
                    onValueChange = {
                        unit = it
                        unitManuallyEdited = true
                        syncDraftIfNew()
                    },
                    label = { Text("واحد") },
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.weight(0.42f)
                )
            }

            FactorOutlinedTextField(
                value = tomanText,
                onValueChange = { raw ->
                    val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = false)
                    tomanText = clean
                    val parsedToman = clean.toLongOrNull() ?: 0L
                    usdText = if (parsedToman > 0L && activeRateToman > 0L) {
                        Formatters.formatUsdForInput(parsedToman.toDouble() / activeRateToman.toDouble())
                    } else ""
                    syncDraftIfNew()
                },
                label = { Text("قیمت تومانی") },
                suffix = { Text("تومان", color = p.textSecondary, style = MaterialTheme.typography.labelSmall) },
                supportingText = {
                    val hint = if (tomanVal > 0L) {
                        "${Formatters.formatToman(tomanVal, useFa, withUnit = true)}  •  نرخ مبنا: ${Formatters.formatToman(activeRateToman, useFa)}"
                    } else {
                        "با نوشتن قیمت تومانی، معادل دلاری خودکار پر می‌شود (نرخ: ${Formatters.formatToman(activeRateToman, useFa)})"
                    }
                    Text(
                        text = hint,
                        color = p.gold.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                forceLtr = true,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .testTag("service_toman_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(unitPresets) { preset ->
                    val selected = unit == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .let {
                                if (selected) it.background(p.primary, RoundedCornerShape(10.dp))
                                else it.skeuoRecessedWell(cornerRadius = 10.dp)
                            }
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                unit = preset
                                unitManuallyEdited = true
                                syncDraftIfNew()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) p.onPrimary else p.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Category field + Rename existing category button + Inline Create new category
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FactorOutlinedTextField(
                    value = category,
                    onValueChange = {
                        category = it
                        categoryManuallyEdited = true
                        autoPredictedCategory = false
                        syncDraftIfNew()
                    },
                    label = {
                        Text(if (autoPredictedCategory) "دسته‌بندی هوشمند ✨" else "دسته‌بندی")
                    },
                    trailingIcon = if (autoPredictedCategory) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "تشخیص هوشمند دسته‌بندی",
                                tint = p.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("service_category_input")
                )
                if (category.isNotBlank() && category in existingCategories) {
                    IconButton(
                        onClick = {
                            renameTargetCategory = category
                            renameDraftText = category
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.well)
                            .border(1.dp, p.border, RoundedCornerShape(10.dp))
                            .testTag("rename_category_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "ویرایش نام این دسته‌بندی",
                            tint = p.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.accentContainer)
                            .border(1.dp, p.primary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showNewCategoryInput = !showNewCategoryInput
                                newCategoryDraft = ""
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("new_category_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "ساخت دسته‌بندی جدید",
                                tint = p.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "دسته جدید",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                items(categoryPresets) { preset ->
                    val selected = category == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .let {
                                if (selected) it.background(p.primary, RoundedCornerShape(10.dp))
                                else it.skeuoRecessedWell(cornerRadius = 10.dp)
                            }
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                category = preset
                                categoryManuallyEdited = true
                                autoPredictedCategory = false
                                syncDraftIfNew()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) p.onPrimary else p.textSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showNewCategoryInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FactorOutlinedTextField(
                        value = newCategoryDraft,
                        onValueChange = { newCategoryDraft = it },
                        label = { Text("نام دسته‌بندی جدید") },
                        singleLine = true,
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_category_input")
                    )
                    TextButton(
                        enabled = newCategoryDraft.isNotBlank(),
                        onClick = {
                            val clean = newCategoryDraft.trim()
                            if (clean.isNotBlank()) {
                                localCustomCategories = (localCustomCategories + clean).distinct()
                                category = clean
                                categoryManuallyEdited = true
                                autoPredictedCategory = false
                                showNewCategoryInput = false
                                newCategoryDraft = ""
                                syncDraftIfNew()
                            }
                        },
                        modifier = Modifier.testTag("confirm_new_category_button")
                    ) {
                        Text("ایجاد", color = p.primary, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FactorOutlinedTextField(
                    value = barcode,
                    onValueChange = {
                        barcode = it
                        syncDraftIfNew()
                    },
                    label = { Text("بارکد آیتم") },
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("service_barcode_input")
                )
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showBarcodeScanner = true
                    },
                    shape = RoundedCornerShape(p.wellRadius),
                    color = p.accentContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, p.primary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("scan_item_barcode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "اسکن بارکد آیتم",
                            tint = p.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "اسکن",
                            style = MaterialTheme.typography.labelLarge,
                            color = p.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            FactorOutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    syncDraftIfNew()
                },
                label = { Text("توضیحات کوتاه") },
                maxLines = 2,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth(0.7f)
            )

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = p.border.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = p.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "بهای تمام شده (اختیاری - برای محاسبه سود)",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FactorOutlinedTextField(
                    value = costUsdText,
                    onValueChange = { raw ->
                        val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = true)
                        costUsdText = clean
                        val parsedUsd = clean.toDoubleOrNull() ?: 0.0
                        costTomanText = if (parsedUsd > 0.0 && activeRateToman > 0L) {
                            Formatters.convertUsdToToman(parsedUsd, activeRateToman, template.roundingMode).toString()
                        } else ""
                        syncDraftIfNew()
                    },
                    label = { Text("بهای دلاری") },
                    prefix = { Text("$", color = p.primary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .weight(0.46f)
                        .testTag("service_cost_usd_input")
                )
                FactorOutlinedTextField(
                    value = costTomanText,
                    onValueChange = { raw ->
                        val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = false)
                        costTomanText = clean
                        val parsedToman = clean.toLongOrNull() ?: 0L
                        costUsdText = if (parsedToman > 0L && activeRateToman > 0L) {
                            Formatters.formatUsdForInput(parsedToman.toDouble() / activeRateToman.toDouble())
                        } else ""
                        syncDraftIfNew()
                    },
                    label = { Text("بهای تومانی") },
                    suffix = { Text("تومان", color = p.textSecondary, style = MaterialTheme.typography.labelSmall) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .weight(0.54f)
                        .testTag("service_cost_toman_input")
                )
            }

            if (costUsdVal > 0.0 && tomanVal > 0L) {
                val effectiveCostToman = if (costTomanVal > 0L) costTomanVal else {
                    Formatters.convertUsdToToman(costUsdVal, activeRateToman, template.roundingMode)
                }
                val previewProfit = tomanVal - effectiveCostToman
                val previewPct = if (effectiveCostToman > 0L) {
                    (previewProfit.toDouble() * 100.0) / effectiveCostToman.toDouble()
                } else 0.0
                val profitColor = if (previewProfit < 0L) p.danger else p.positive
                val sign = if (previewProfit > 0L) "+" else ""
                Text(
                    text = "سود هر واحد: $sign${Formatters.formatToman(previewProfit, useFa, withUnit = true)} (${Formatters.formatPercent(previewPct, useFa)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = profitColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(profitColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            } else {
                Text(
                    text = "در صورت خالی گذاشتن بهای تمام شده، سود برای این آیتم نمایش داده نمی‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textTertiary
                )
            }

            YellowPrimaryButton(
                text = if (initial == null) "ذخیره آیتم" else "ثبت تغییرات",
                enabled = name.isNotBlank() && usdVal > 0.0,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(
                        ServiceEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            usdPrice = usdVal,
                            unit = unit.trim().ifBlank { "عدد" },
                            category = category.trim().ifBlank { "عمومی" },
                            description = description.trim(),
                            barcode = barcode.trim(),
                            isStarred = isStarred,
                            invoiceAddCount = initial?.invoiceAddCount ?: 0,
                            sortOrder = initial?.sortOrder ?: 0,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                            costUsdPrice = costUsdVal.coerceAtLeast(0.0)
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_service_button"
            )
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "اسکن بارکد آیتم",
            subtitle = "بارکد یا QR کد محصول را روبه‌روی دوربین بگیرید",
            continuous = false,
            usePersianDigits = useFa,
            onBarcodeScanned = { code ->
                barcode = code.trim()
                syncDraftIfNew()
                showBarcodeScanner = false
            },
            onDismiss = { showBarcodeScanner = false }
        )
    }

    renameTargetCategory?.let { oldCat ->
        AlertDialog(
            onDismissRequest = { renameTargetCategory = null },
            containerColor = p.surfaceSolid,
            title = { Text("ویرایش دسته‌بندی", color = p.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "نام جدید برای دسته‌بندی «$oldCat» را وارد کنید (روی همه آیتم‌های این دسته اعمال می‌شود):",
                        color = p.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                    FactorOutlinedTextField(
                        value = renameDraftText,
                        onValueChange = { renameDraftText = it },
                        label = { Text("نام جدید دسته") },
                        singleLine = true,
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = renameDraftText.trim().isNotBlank() && renameDraftText.trim() != oldCat,
                    onClick = {
                        val cleanNew = renameDraftText.trim()
                        onRenameCategory(oldCat, cleanNew)
                        localCustomCategories = (localCustomCategories - oldCat + cleanNew).distinct()
                        category = cleanNew
                        categoryManuallyEdited = true
                        renameTargetCategory = null
                    }
                ) {
                    Text("ذخیره تغییر", color = p.primary, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetCategory = null }) {
                    Text("انصراف", color = p.textPrimary)
                }
            }
        )
    }
}
