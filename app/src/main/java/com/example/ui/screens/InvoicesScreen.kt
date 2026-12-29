package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import com.example.ui.components.FactorOutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode
import com.example.data.model.DraftInvoiceItem
import com.example.data.model.InvoiceTemplate
import com.example.data.model.InvoiceWithItems
import com.example.data.model.PaperSize
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.ComputedDraftTotals
import com.example.ui.InvoiceDraftState
import com.example.ui.components.AnimatedPriceText
import com.example.ui.components.EmptyInvoiceArtwork
import com.example.ui.components.OledCard
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.SkeuoSwitch
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import com.example.util.PersianDateUtils

@Composable
fun InvoicesScreen(
    draft: InvoiceDraftState,
    totals: ComputedDraftTotals,
    services: List<ServiceEntity>,
    invoices: List<InvoiceWithItems>,
    rateState: RateState,
    template: InvoiceTemplate,
    onUpdateDraftMeta: ((InvoiceDraftState) -> InvoiceDraftState) -> Unit,
    onAddServiceToDraft: (ServiceEntity) -> Unit,
    onAddCustomItem: (String, String, String, Double, Long?, Int) -> Unit,
    onUpdateItemQty: (Long, Int) -> Unit,
    onUpdateItemPricing: (Long, Double, Long?) -> Unit = { _, _, _ -> },
    onRemoveItem: (Long) -> Unit,
    onClearDraft: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenHistoryInvoice: (InvoiceWithItems) -> Unit,
    onDuplicateHistoryInvoice: (InvoiceWithItems) -> Unit,
    onDeleteHistoryInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val useFa = template.usePersianDigits
    val haptic = LocalHapticFeedback.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = builder, 1 = history
    var showServicePicker by remember { mutableStateOf(false) }
    var showCustomItemSheet by remember { mutableStateOf(false) }
    var editingPriceItem by remember { mutableStateOf<Pair<DraftInvoiceItem, Long>?>(null) }
    var customerExpanded by remember { mutableStateOf(true) }
    var deleteTarget by remember { mutableStateOf<InvoiceWithItems?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Header + segmented switch
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فاکتور ساز",
                    style = MaterialTheme.typography.headlineMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (subTab == 0 && draft.items.isNotEmpty()) {
                    TextButton(onClick = onClearDraft) {
                        Text("پاک کردن", color = p.danger, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SegmentedPillSelector(
                options = listOf(0, 1),
                selected = subTab,
                onSelect = { subTab = it },
                labelProvider = {
                    if (it == 0) "صدور فاکتور جدید" else "تاریخچه (${Formatters.formatNumber(invoices.size, useFa)})"
                },
                testTagPrefix = "invoice_subtab"
            )
        }

        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val floatClearance = com.example.ui.LocalFloatingBottomClearance.current
        val extraBottom = if (floatClearance > 0.dp) floatClearance + navBarBottom else 0.dp

        if (subTab == 0) {
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp + extraBottom, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Paper size visual selector (A4 / A5)
                    item {
                        OledCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اندازه قالب خروجی",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = p.textPrimary
                                )
                                Text(
                                    text = "نرخ: ${Formatters.formatToman(rateState.activeRateToman, useFa)} تومان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaperSize.entries.forEach { size ->
                                    val isSelected = draft.paperSize == size
                                    val boxShape = remember(p.wellRadius) { RoundedCornerShape(p.wellRadius) }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(boxShape)
                                            .background(if (isSelected) p.accentContainer else p.well)
                                            .border(
                                                1.dp,
                                                if (isSelected) p.primary.copy(alpha = 0.72f) else p.border,
                                                boxShape
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onUpdateDraftMeta { it.copy(paperSize = size) }
                                            }
                                            .padding(12.dp)
                                            .testTag("paper_size_${size.name}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(if (size == PaperSize.A4) 22.dp else 16.dp)
                                                    .height(if (size == PaperSize.A4) 30.dp else 22.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .let {
                                                        if (isSelected) {
                                                            if (p.mode == AppThemeMode.BINANCE) it.background(p.primary)
                                                            else it.background(p.primaryBrush)
                                                        } else it.background(p.surfaceElevated)
                                                    }
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) Color.White.copy(alpha = 0.35f) else p.textTertiary,
                                                        RoundedCornerShape(4.dp)
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "برگه ${size.label}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (isSelected) p.primary else p.textPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${size.widthMm}×${size.heightMm}mm",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = p.textSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Invoice Date selector (Today / Custom Jalali)
                    item {
                        OledCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = p.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "تاریخ فاکتور",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = p.textPrimary
                                    )
                                }
                                Text(
                                    text = Formatters.formatDigits(
                                        if (draft.useCustomDate && draft.customJalaliDate.isNotBlank())
                                            draft.customJalaliDate
                                        else
                                            PersianDateUtils.todayJalali(false),
                                        useFa
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SegmentedPillSelector(
                                options = listOf(false, true),
                                selected = draft.useCustomDate,
                                onSelect = { custom ->
                                    onUpdateDraftMeta {
                                        it.copy(
                                            useCustomDate = custom,
                                            customJalaliDate = if (it.customJalaliDate.isBlank()) {
                                                PersianDateUtils.todayJalali(false)
                                            } else it.customJalaliDate
                                        )
                                    }
                                },
                                labelProvider = { if (it) "دلخواه" else "امروز" },
                                testTagPrefix = "invoice_date_mode"
                            )
                            AnimatedVisibility(visible = draft.useCustomDate) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FactorOutlinedTextField(
                                        value = draft.customJalaliDate,
                                        onValueChange = { v ->
                                            val clean = Formatters.toLatinDigits(v)
                                                .filter { it.isDigit() || it == '/' || it == '-' }
                                                .take(10)
                                            onUpdateDraftMeta { it.copy(customJalaliDate = clean) }
                                        },
                                        label = { Text("تاریخ شمسی") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(p.wellRadius),
                                        colors = oledTextFieldColors(),
                                        forceLtr = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("custom_invoice_date_input")
                                    )
                                    TextButton(
                                        onClick = {
                                            onUpdateDraftMeta {
                                                it.copy(customJalaliDate = PersianDateUtils.todayJalali(false))
                                            }
                                        }
                                    ) {
                                        Text("امروز", color = p.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Customer details (collapsible)
                    item {
                        OledCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { customerExpanded = !customerExpanded }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = p.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "مشخصات مشتری (اختیاری)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = p.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (customerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = p.textSecondary
                                )
                            }
                            AnimatedVisibility(visible = customerExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FactorOutlinedTextField(
                                        value = draft.customerName,
                                        onValueChange = { v -> onUpdateDraftMeta { it.copy(customerName = v) } },
                                        label = { Text("نام مشتری یا شرکت") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(p.wellRadius),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .testTag("customer_name_input")
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FactorOutlinedTextField(
                                            value = draft.customerPhone,
                                            onValueChange = { v -> onUpdateDraftMeta { it.copy(customerPhone = v) } },
                                            label = { Text("شماره تماس") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            shape = RoundedCornerShape(p.wellRadius),
                                            colors = oledTextFieldColors(),
                                            forceLtr = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FactorOutlinedTextField(
                                            value = draft.customerAddress,
                                            onValueChange = { v -> onUpdateDraftMeta { it.copy(customerAddress = v) } },
                                            label = { Text("آدرس") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(p.wellRadius),
                                            colors = oledTextFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action row for adding line items
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            YellowPrimaryButton(
                                text = "افزودن از آیتم‌ها",
                                onClick = { showServicePicker = true },
                                icon = {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.weight(1.1f),
                                testTag = "pick_service_button"
                            )
                            OledOutlinedButton(
                                text = "آیتم دلخواه",
                                onClick = { showCustomItemSheet = true },
                                icon = {
                                    Icon(
                                        Icons.Rounded.PostAdd,
                                        contentDescription = null,
                                        tint = p.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                borderColor = p.border,
                                contentColor = p.textPrimary,
                                modifier = Modifier.weight(0.9f),
                                testTag = "add_custom_item_button"
                            )
                        }
                    }

                    // Draft Line Items
                    if (draft.items.isEmpty()) {
                        item {
                            EmptyInvoiceArtwork(
                                title = "هنوز آیتمی به فاکتور اضافه نشده",
                                subtitle = "از لیست آیتم‌های خود انتخاب کنید یا یک آیتم دلخواه بیفزایید."
                            )
                        }
                    } else {
                        items(draft.items.zip(totals.items), key = { it.first.localId }) { (draftItem, computedItem) ->
                            DraftItemRow(
                                draftItem = draftItem,
                                unitToman = computedItem.tomanUnitPrice,
                                lineTotalToman = computedItem.lineTotalToman,
                                useFa = useFa,
                                modifier = Modifier.animateItem(),
                                onDecrement = { onUpdateItemQty(draftItem.localId, draftItem.quantity - 1) },
                                onIncrement = { onUpdateItemQty(draftItem.localId, draftItem.quantity + 1) },
                                onEditPrice = { editingPriceItem = draftItem to computedItem.tomanUnitPrice },
                                onRemove = { onRemoveItem(draftItem.localId) }
                            )
                        }

                        // Discount & Tax & Notes card (extra breathing room below last draft item)
                        item {
                            var discPctText by remember(draft.editingInvoiceId) {
                                mutableStateOf(if (draft.discountPercent > 0) draft.discountPercent.toString().removeSuffix(".0") else "")
                            }
                            var taxText by remember(draft.editingInvoiceId) {
                                mutableStateOf(if (totals.effectiveTaxPercent > 0) totals.effectiveTaxPercent.toString().removeSuffix(".0") else "")
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OledCard(contentPadding = PaddingValues(14.dp)) {
                                Text(
                                    text = "تخفیف، مالیات و یادداشت",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = p.textPrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // No-Loss Discount Toggle ("تخفیف بدون ضرر")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .skeuoRecessedWell(
                                            cornerRadius = p.wellRadius,
                                            bottomRimColor = if (draft.noLossDiscount) p.primary.copy(alpha = 0.45f) else p.border
                                        )
                                        .clip(RoundedCornerShape(p.wellRadius))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onUpdateDraftMeta { it.copy(noLossDiscount = !it.noLossDiscount) }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("no_loss_discount_toggle"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = if (draft.noLossDiscount) p.primary else p.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "تخفیف بدون ضرر (رند به ۵۰,۰۰۰ تومان)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (draft.noLossDiscount) p.primary else p.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "رند کردن آیتم‌ها به بالا تا ۵۰ هزار و کسر همان مابه‌التفاوت به‌عنوان تخفیف • مبلغ نهایی رند به ۱۰ هزار بالا",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.textSecondary
                                        )
                                    }
                                    SkeuoSwitch(
                                        checked = draft.noLossDiscount,
                                        onCheckedChange = { v -> onUpdateDraftMeta { it.copy(noLossDiscount = v) } }
                                    )
                                }

                                if (draft.noLossDiscount && totals.noLossMarkupToman > 0L) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(p.accentContainer)
                                            .border(1.dp, p.primary.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "مبلغ رند شده (تخفیف): ${Formatters.formatToman(totals.noLossMarkupToman, useFa, withUnit = true)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = Formatters.formatOffBadge(totals.effectiveDiscountPercent),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(p.danger)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FactorOutlinedTextField(
                                        value = discPctText,
                                        onValueChange = { v ->
                                            val clean = Formatters.sanitizeNumberInput(v, allowDecimal = true)
                                            discPctText = clean
                                            onUpdateDraftMeta { it.copy(discountPercent = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)) }
                                        },
                                        label = { Text(if (draft.noLossDiscount) "تخفیف اضافه ٪" else "تخفیف ٪") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(p.wellRadius),
                                        colors = oledTextFieldColors(),
                                        forceLtr = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FactorOutlinedTextField(
                                        value = taxText,
                                        onValueChange = { v ->
                                            val clean = Formatters.sanitizeNumberInput(v, allowDecimal = true)
                                            taxText = clean
                                            onUpdateDraftMeta {
                                                it.copy(
                                                    useCustomTax = true,
                                                    taxPercent = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
                                                )
                                            }
                                        },
                                        label = { Text("مالیات ٪") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(p.wellRadius),
                                        colors = oledTextFieldColors(),
                                        forceLtr = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FactorOutlinedTextField(
                                    value = draft.notes,
                                    onValueChange = { v -> onUpdateDraftMeta { it.copy(notes = v) } },
                                    label = { Text("توضیحات فاکتور") },
                                    maxLines = 2,
                                    shape = RoundedCornerShape(p.wellRadius),
                                    colors = oledTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth(0.7f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = p.border)
                                Spacer(modifier = Modifier.height(10.dp))

                                SummaryMiniRow("جمع اقلام", Formatters.formatToman(totals.subtotalToman, useFa, withUnit = true))
                                if (totals.taxAmountToman > 0) {
                                    SummaryMiniRow("مالیات", Formatters.formatToman(totals.taxAmountToman, useFa, withUnit = true))
                                }
                                if (totals.discountAmountToman > 0) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (draft.noLossDiscount && totals.noLossMarkupToman > 0) "تخفیف کل (با بدون ضرر)" else "تخفیف",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = p.textSecondary
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = Formatters.formatOffBadge(totals.effectiveDiscountPercent),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(p.danger)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                            Text(
                                                text = "-${Formatters.formatToman(totals.discountAmountToman, useFa, withUnit = true)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = p.positive,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                if (draft.showProfitInInvoice && totals.hasAnyCostPrice) {
                                    val profitColor = if (totals.profitToman < 0L) p.danger else p.positive
                                    val sign = if (totals.profitToman > 0L) "+" else ""
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "میزان سود فاکتور",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = p.textSecondary
                                        )
                                        Text(
                                            text = "$sign${Formatters.formatToman(totals.profitToman, useFa, withUnit = true)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = profitColor,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }

                        // Profit visibility toggle card (placed last after Discount/Tax/Notes)
                        item {
                            OledCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(p.wellRadius))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onUpdateDraftMeta { it.copy(showProfitInInvoice = !it.showProfitInInvoice) }
                                        }
                                        .padding(vertical = 2.dp)
                                        .testTag("show_profit_in_invoice_toggle"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = if (draft.showProfitInInvoice) p.positive else p.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "نمایش میزان سود فاکتور",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (draft.showProfitInInvoice) p.positive else p.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (totals.hasAnyCostPrice) {
                                                "نمایش سود محاسبه‌شده در فاکتور ساز و خروجی PDF"
                                            } else {
                                                "برای محاسبه سود، بهای تمام شده آیتم‌ها را وارد کنید"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.textSecondary
                                        )
                                    }
                                    SkeuoSwitch(
                                        checked = draft.showProfitInInvoice,
                                        onCheckedChange = { v -> onUpdateDraftMeta { it.copy(showProfitInInvoice = v) } }
                                    )
                                }
                            }
                        }
                    }
                }

                // Docked summary bar (floats cleanly above floating bottom dock)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = extraBottom)
                        .fillMaxWidth()
                        .let {
                            if (extraBottom > 0.dp) {
                                it
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(p.cardRadius))
                                    .background(p.surfaceSolid.copy(alpha = 0.94f))
                                    .border(1.dp, p.border, RoundedCornerShape(p.cardRadius))
                            } else {
                                it.background(p.dockBackground).skeuoHorizontalGroove()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .skeuoRecessedWell(cornerRadius = p.wellRadius)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            if (totals.discountAmountToman > 0L) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = Formatters.formatToman(totals.subtotalToman + totals.taxAmountToman, useFa),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary,
                                        textDecoration = TextDecoration.LineThrough,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = Formatters.formatOffBadge(totals.effectiveDiscountPercent),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(p.danger)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "قابل پرداخت (${draft.paperSize.label})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.textSecondary
                                )
                            }
                            AnimatedPriceText(
                                text = Formatters.formatToman(totals.totalToman, useFa, withUnit = true),
                                style = MaterialTheme.typography.titleMedium,
                                color = p.primary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                        YellowPrimaryButton(
                            text = "خروجی فاکتور",
                            enabled = draft.items.isNotEmpty(),
                            onClick = onOpenPreview,
                            icon = {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            testTag = "open_pdf_preview_button"
                        )
                    }
                }
            }
        } else {
            // Saved Invoice History
            if (invoices.isEmpty()) {
                EmptyInvoiceArtwork(
                    title = "هنوز فاکتوری ذخیره نشده",
                    subtitle = "پس از ساخت فاکتور و ذخیره در پیش‌نمایش، همه فاکتورها اینجا نگهداری می‌شوند.",
                    actionButton = {
                        YellowPrimaryButton(
                            text = "صدور اولین فاکتور",
                            onClick = { subTab = 0 }
                        )
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + extraBottom),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(invoices, key = { it.invoice.id }) { record ->
                        val inv = record.invoice
                        OledCard(
                            modifier = Modifier.animateItem(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenHistoryInvoice(record) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(p.wellRadius))
                                        .background(p.accentContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = p.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = inv.customerName.ifBlank { "مشتری گرامی" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = p.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Text(
                                            text = inv.paperSize,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(p.primary)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${Formatters.formatDigits(inv.invoiceNumber, useFa)}  •  ${Formatters.formatDigits(inv.jalaliDate, useFa)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary
                                    )
                                    Text(
                                        text = "نرخ دلار: ${Formatters.formatToman(inv.usdRateToman, useFa)} (${inv.rateSource})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textTertiary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.formatToman(inv.totalToman, useFa),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = p.primary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "تومان",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onOpenHistoryInvoice(record) }) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = p.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("مشاهده PDF", color = p.primary, style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDuplicateHistoryInvoice(record) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی به فاکتور جدید", tint = p.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = record }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف فاکتور", tint = p.danger, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showServicePicker) {
        ServicePickerBottomSheet(
            services = services,
            activeRateToman = rateState.activeRateToman,
            template = template,
            onDismiss = { showServicePicker = false },
            onPick = { service -> onAddServiceToDraft(service) }
        )
    }

    if (showCustomItemSheet) {
        CustomItemBottomSheet(
            activeRateToman = rateState.activeRateToman,
            template = template,
            onDismiss = { showCustomItemSheet = false },
            onAdd = { title, desc, unit, usd, customToman, qty ->
                onAddCustomItem(title, desc, unit, usd, customToman, qty)
                showCustomItemSheet = false
            }
        )
    }

    editingPriceItem?.let { (item, currentUnitToman) ->
        TempPriceOverrideDialog(
            item = item,
            currentUnitToman = currentUnitToman,
            activeRateToman = rateState.activeRateToman,
            template = template,
            onDismiss = { editingPriceItem = null },
            onSave = { newUsd, newCustomToman ->
                onUpdateItemPricing(item.localId, newUsd, newCustomToman)
                editingPriceItem = null
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = p.surfaceSolid,
            title = { Text("حذف فاکتور", color = p.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("فاکتور شماره ${target.invoice.invoiceNumber} حذف شود؟", color = p.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteHistoryInvoice(target.invoice.id)
                    deleteTarget = null
                }) {
                    Text("حذف", color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("انصراف", color = p.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun TempPriceOverrideDialog(
    item: DraftInvoiceItem,
    currentUnitToman: Long,
    activeRateToman: Long,
    template: InvoiceTemplate,
    onDismiss: () -> Unit,
    onSave: (Double, Long?) -> Unit
) {
    val p = AppTheme.palette
    val useFa = template.usePersianDigits
    val safeRate = activeRateToman.coerceAtLeast(1L)
    var useUsdMode by remember(item.localId) {
        mutableStateOf(item.customTomanUnitPrice == null && item.usdUnitPrice > 0.0)
    }
    var priceText by remember(item.localId, useUsdMode) {
        val initial = if (useUsdMode) {
            val usd = if (item.usdUnitPrice > 0.0) item.usdUnitPrice else (currentUnitToman.toDouble() / safeRate.toDouble())
            Formatters.formatUsdForInput(usd)
        } else {
            currentUnitToman.toString()
        }
        mutableStateOf(initial)
    }

    val numericValue = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val previewUsd = if (useUsdMode) numericValue else (numericValue / safeRate.toDouble())
    val previewToman = if (useUsdMode) {
        Formatters.convertUsdToToman(numericValue, safeRate, template.roundingMode)
    } else {
        numericValue.toLong().coerceAtLeast(0L)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surfaceSolid,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ویرایش موقت قیمت", color = p.textPrimary, fontWeight = FontWeight.Bold)
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "این تغییر فقط در فاکتور جاری اعمال می‌شود و قیمت اصلی آیتم در کاتالوگ تغییر نمی‌کند.",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textTertiary
                )
                SegmentedPillSelector(
                    options = listOf(false, true),
                    selected = useUsdMode,
                    onSelect = { wantUsd ->
                        if (wantUsd != useUsdMode) {
                            useUsdMode = wantUsd
                        }
                    },
                    labelProvider = { if (it) "دلار ($)" else "تومان" },
                    testTagPrefix = "temp_price_currency"
                )
                FactorOutlinedTextField(
                    value = priceText,
                    onValueChange = { v ->
                        priceText = Formatters.sanitizeNumberInput(v, allowDecimal = useUsdMode)
                    },
                    label = { Text(if (useUsdMode) "قیمت واحد (دلار)" else "قیمت واحد (تومان)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (useUsdMode) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("temp_price_input")
                )
                if (numericValue > 0.0) {
                    Text(
                        text = if (useUsdMode) {
                            "معادل تومانی: ${Formatters.formatToman(previewToman, useFa, withUnit = true)}"
                        } else {
                            "معادل دلاری: ${Formatters.formatUsd(previewUsd, useFa)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = p.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (numericValue > 0.0) {
                        if (useUsdMode) {
                            onSave(previewUsd, null)
                        } else {
                            onSave(previewUsd, previewToman)
                        }
                    }
                },
                enabled = numericValue > 0.0,
                modifier = Modifier.testTag("temp_price_save_button")
            ) {
                Text("اعمال", color = p.primary, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = p.textSecondary)
            }
        }
    )
}

@Composable
private fun DraftItemRow(
    draftItem: DraftInvoiceItem,
    unitToman: Long,
    lineTotalToman: Long,
    useFa: Boolean,
    modifier: Modifier = Modifier,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEditPrice: () -> Unit,
    onRemove: () -> Unit
) {
    val p = AppTheme.palette
    OledCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draftItem.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (draftItem.usdUnitPrice > 0.0) {
                        Text(
                            text = Formatters.formatUsd(draftItem.usdUnitPrice, useFa),
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "فی: ${Formatters.formatToman(unitToman, useFa)} تومان",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEditPrice,
                    modifier = Modifier.testTag("edit_draft_item_price_${draftItem.localId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "ویرایش موقت قیمت",
                        tint = p.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف آیتم",
                        tint = p.danger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantityStepper(
                quantity = draftItem.quantity,
                usePersianDigits = useFa,
                onDecrement = onDecrement,
                onIncrement = onIncrement
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatToman(lineTotalToman, useFa, withUnit = true),
                    style = MaterialTheme.typography.titleSmall,
                    color = p.primary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "واحد: ${draftItem.unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textTertiary
                )
            }
        }
    }
}

@Composable
private fun SummaryMiniRow(
    label: String,
    value: String,
    valueColor: Color = AppTheme.palette.textPrimary
) {
    val p = AppTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServicePickerBottomSheet(
    services: List<ServiceEntity>,
    activeRateToman: Long,
    template: InvoiceTemplate,
    onDismiss: () -> Unit,
    onPick: (ServiceEntity) -> Unit
) {
    val p = AppTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.surfaceSolid,
        contentColor = p.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "انتخاب از لیست آیتم‌ها",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )
            if (services.isEmpty()) {
                Text(
                    text = "آیتمی ثبت نشده است. از تب آیتم‌ها اضافه کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(320.dp)
                ) {
                    items(services, key = { it.id }) { service ->
                        val toman = Formatters.convertUsdToToman(service.usdPrice, activeRateToman, template.roundingMode)
                        Surface(
                            onClick = { onPick(service) },
                            shape = RoundedCornerShape(p.cardRadius),
                            color = p.well,
                            border = BorderStroke(1.dp, p.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(service.name, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                    Text(
                                        "${Formatters.formatUsd(service.usdPrice, template.usePersianDigits)}  •  ${Formatters.formatToman(toman, template.usePersianDigits, true)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.primary
                                    )
                                }
                                Icon(Icons.Rounded.Add, contentDescription = "افزودن", tint = p.primary)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            YellowPrimaryButton(text = "تایید و بستن", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomItemBottomSheet(
    activeRateToman: Long,
    template: InvoiceTemplate,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Double, Long?, Int) -> Unit
) {
    val p = AppTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("عدد") }
    var mode by remember { mutableIntStateOf(0) } // 0 = USD-linked, 1 = Fixed Toman
    var usdText by remember { mutableStateOf("") }
    var tomanText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }

    val numericUsd = Formatters.parseDouble(usdText) ?: 0.0
    val numericToman = Formatters.parseLong(tomanText) ?: 0L
    val qty = (Formatters.parseLong(qtyText) ?: 1L).toInt().coerceAtLeast(1)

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("افزودن آیتم دلخواه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            FactorOutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان آیتم") },
                singleLine = true,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            SegmentedPillSelector(
                options = listOf(0, 1),
                selected = mode,
                onSelect = { mode = it },
                labelProvider = { if (it == 0) "مبنای دلاری ($)" else "مبنای تومانی ثابت" }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FactorOutlinedTextField(
                    value = usdText,
                    onValueChange = { raw ->
                        val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = true)
                        usdText = clean
                        mode = 0
                        val parsedUsd = clean.toDoubleOrNull() ?: 0.0
                        tomanText = if (parsedUsd > 0.0 && activeRateToman > 0L) {
                            Formatters.convertUsdToToman(parsedUsd, activeRateToman, template.roundingMode).toString()
                        } else ""
                    },
                    label = { Text("فی دلاری") },
                    prefix = { Text("$", color = p.primary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.weight(1.4f)
                )
                FactorOutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = Formatters.sanitizeNumberInput(it) },
                    label = { Text("تعداد") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.weight(0.6f)
                )
            }
            FactorOutlinedTextField(
                value = tomanText,
                onValueChange = { raw ->
                    val clean = Formatters.sanitizeNumberInput(raw, allowDecimal = false)
                    tomanText = clean
                    mode = 1
                    val parsedToman = clean.toLongOrNull() ?: 0L
                    usdText = if (parsedToman > 0L && activeRateToman > 0L) {
                        Formatters.formatUsdForInput(parsedToman.toDouble() / activeRateToman.toDouble())
                    } else ""
                },
                label = { Text("فی تومانی") },
                suffix = { Text("تومان", color = p.textSecondary, style = MaterialTheme.typography.labelSmall) },
                supportingText = {
                    val hint = if (numericToman > 0L) {
                        Formatters.formatToman(numericToman, template.usePersianDigits, true)
                    } else {
                        "دلاری یا تومانی وارد کنید؛ فیلد مقابل خودکار پر می‌شود"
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
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            FactorOutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("واحد") },
                singleLine = true,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            FactorOutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("توضیحات") },
                maxLines = 2,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            YellowPrimaryButton(
                text = "افزودن به فاکتور",
                enabled = title.isNotBlank() && (numericUsd > 0.0 || numericToman > 0L),
                onClick = {
                    if (mode == 0 && numericUsd > 0.0) {
                        onAdd(title, desc, unit, numericUsd, null, qty)
                    } else {
                        onAdd(title, desc, unit, 0.0, numericToman, qty)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
