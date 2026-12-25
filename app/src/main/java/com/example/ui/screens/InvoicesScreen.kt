package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DraftInvoiceItem
import com.example.data.model.InvoiceTemplate
import com.example.data.model.InvoiceWithItems
import com.example.data.model.PaperSize
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.ComputedDraftTotals
import com.example.ui.InvoiceDraftState
import com.example.ui.components.EmptyInvoiceArtwork
import com.example.ui.components.OledCard
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.YellowTintContainer
import com.example.util.Formatters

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
    onRemoveItem: (Long) -> Unit,
    onClearDraft: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenHistoryInvoice: (InvoiceWithItems) -> Unit,
    onDuplicateHistoryInvoice: (InvoiceWithItems) -> Unit,
    onDeleteHistoryInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val useFa = template.usePersianDigits
    var subTab by remember { mutableIntStateOf(0) } // 0 = builder, 1 = history
    var showServicePicker by remember { mutableStateOf(false) }
    var showCustomItemSheet by remember { mutableStateOf(false) }
    var customerExpanded by remember { mutableStateOf(true) }
    var deleteTarget by remember { mutableStateOf<InvoiceWithItems?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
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
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (subTab == 0 && draft.items.isNotEmpty()) {
                    TextButton(onClick = onClearDraft) {
                        Text("پاک کردن", color = DangerRed, style = MaterialTheme.typography.labelMedium)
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

        if (subTab == 0) {
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp, top = 4.dp),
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
                                    color = TextPrimary
                                )
                                Text(
                                    text = "نرخ: ${Formatters.formatToman(rateState.activeRateToman, useFa)} تومان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalYellow
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaperSize.entries.forEach { size ->
                                    val isSelected = draft.paperSize == size
                                    Surface(
                                        onClick = { onUpdateDraftMeta { it.copy(paperSize = size) } },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) YellowTintContainer else GraphiteSurface,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) SignalYellow else HairlineBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("paper_size_${size.name}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(if (size == PaperSize.A4) 22.dp else 16.dp)
                                                    .height(if (size == PaperSize.A4) 30.dp else 22.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(if (isSelected) SignalYellow else ElevatedSurface)
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) SignalYellow else TextTertiary,
                                                        RoundedCornerShape(3.dp)
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "برگه ${size.label}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (isSelected) SignalYellow else TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${size.widthMm}×${size.heightMm}mm",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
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
                                    tint = SignalYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "مشخصات مشتری (اختیاری)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (customerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            AnimatedVisibility(visible = customerExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = draft.customerName,
                                        onValueChange = { v -> onUpdateDraftMeta { it.copy(customerName = v) } },
                                        label = { Text("نام مشتری یا شرکت") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("customer_name_input")
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = draft.customerPhone,
                                            onValueChange = { v -> onUpdateDraftMeta { it.copy(customerPhone = v) } },
                                            label = { Text("شماره تماس") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = oledTextFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = draft.customerAddress,
                                            onValueChange = { v -> onUpdateDraftMeta { it.copy(customerAddress = v) } },
                                            label = { Text("آدرس") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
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
                                text = "افزودن از خدمات",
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
                                        tint = SignalYellow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                borderColor = SignalYellow.copy(alpha = 0.4f),
                                contentColor = SignalYellow,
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
                                subtitle = "از لیست خدمات خود انتخاب کنید یا یک آیتم دلخواه بیفزایید."
                            )
                        }
                    } else {
                        items(draft.items.zip(totals.items), key = { it.first.localId }) { (draftItem, computedItem) ->
                            DraftItemRow(
                                draftItem = draftItem,
                                unitToman = computedItem.tomanUnitPrice,
                                lineTotalToman = computedItem.lineTotalToman,
                                useFa = useFa,
                                onDecrement = { onUpdateItemQty(draftItem.localId, draftItem.quantity - 1) },
                                onIncrement = { onUpdateItemQty(draftItem.localId, draftItem.quantity + 1) },
                                onRemove = { onRemoveItem(draftItem.localId) }
                            )
                        }

                        // Discount & Tax & Notes card
                        item {
                            var discPctText by remember(draft.discountPercent) {
                                mutableStateOf(if (draft.discountPercent > 0) draft.discountPercent.toString().removeSuffix(".0") else "")
                            }
                            var discFixedText by remember(draft.discountFixedToman) {
                                mutableStateOf(if (draft.discountFixedToman > 0) draft.discountFixedToman.toString() else "")
                            }
                            var taxText by remember(totals.effectiveTaxPercent) {
                                mutableStateOf(if (totals.effectiveTaxPercent > 0) totals.effectiveTaxPercent.toString().removeSuffix(".0") else "")
                            }

                            OledCard(contentPadding = PaddingValues(14.dp)) {
                                Text(
                                    text = "تخفیف، مالیات و یادداشت",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = discPctText,
                                        onValueChange = { v ->
                                            val clean = Formatters.sanitizeNumberInput(v, allowDecimal = true)
                                            discPctText = clean
                                            onUpdateDraftMeta { it.copy(discountPercent = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)) }
                                        },
                                        label = { Text("تخفیف ٪") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = discFixedText,
                                        onValueChange = { v ->
                                            val clean = Formatters.sanitizeNumberInput(v)
                                            discFixedText = clean
                                            onUpdateDraftMeta { it.copy(discountFixedToman = clean.toLongOrNull() ?: 0L) }
                                        },
                                        label = { Text("تخفیف ثابت") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier.weight(1.3f)
                                    )
                                    OutlinedTextField(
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
                                        shape = RoundedCornerShape(12.dp),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = draft.notes,
                                    onValueChange = { v -> onUpdateDraftMeta { it.copy(notes = v) } },
                                    label = { Text("توضیحات اختصاصی این فاکتور (اختیاری)") },
                                    maxLines = 2,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = oledTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = HairlineBorder)
                                Spacer(modifier = Modifier.height(10.dp))

                                SummaryMiniRow("جمع اقلام", Formatters.formatToman(totals.subtotalToman, useFa, withUnit = true))
                                if (totals.discountAmountToman > 0) {
                                    SummaryMiniRow("تخفیف", "-${Formatters.formatToman(totals.discountAmountToman, useFa, withUnit = true)}", SignalYellow)
                                }
                                if (totals.taxAmountToman > 0) {
                                    SummaryMiniRow("مالیات", Formatters.formatToman(totals.taxAmountToman, useFa, withUnit = true))
                                }
                            }
                        }
                    }
                }

                // Sticky bottom summary CTA
                Surface(
                    color = CarbonSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "قابل پرداخت (${draft.paperSize.label})",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = Formatters.formatToman(totals.totalToman, useFa, withUnit = true),
                                style = MaterialTheme.typography.titleMedium,
                                color = SignalYellow,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        YellowPrimaryButton(
                            text = "پیش‌نمایش PDF",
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
                    subtitle = "پس از ساخت فاکتور و ذخیره در پیش‌نمایش PDF، همه فاکتورها اینجا نگهداری می‌شوند.",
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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(invoices, key = { it.invoice.id }) { record ->
                        val inv = record.invoice
                        OledCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenHistoryInvoice(record) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(YellowTintContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = SignalYellow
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
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Text(
                                            text = inv.paperSize,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnYellowText,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SignalYellow)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${Formatters.formatDigits(inv.invoiceNumber, useFa)}  •  ${Formatters.formatDigits(inv.jalaliDate, useFa)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "نرخ دلار: ${Formatters.formatToman(inv.usdRateToman, useFa)} (${inv.rateSource})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextTertiary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.formatToman(inv.totalToman, useFa),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SignalYellow,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "تومان",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onOpenHistoryInvoice(record) }) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = SignalYellow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("مشاهده PDF", color = SignalYellow, style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDuplicateHistoryInvoice(record) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی به فاکتور جدید", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = record }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف فاکتور", tint = DangerRed, modifier = Modifier.size(18.dp))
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
            onPick = { service ->
                onAddServiceToDraft(service)
            }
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

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = GraphiteSurface,
            title = { Text("حذف فاکتور", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("فاکتور شماره ${target.invoice.invoiceNumber} حذف شود؟", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteHistoryInvoice(target.invoice.id)
                    deleteTarget = null
                }) {
                    Text("حذف", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("انصراف", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun DraftItemRow(
    draftItem: DraftInvoiceItem,
    unitToman: Long,
    lineTotalToman: Long,
    useFa: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRemove: () -> Unit
) {
    OledCard(contentPadding = PaddingValues(12.dp), backgroundColor = CarbonSurface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draftItem.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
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
                            color = SignalYellow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "فی: ${Formatters.formatToman(unitToman, useFa)} تومان",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف آیتم",
                    tint = DangerRed,
                    modifier = Modifier.size(18.dp)
                )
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
                    color = SignalYellow,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "واحد: ${draftItem.unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }
    }
}

@Composable
private fun SummaryMiniRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GraphiteSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "انتخاب از لیست خدمات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )
            if (services.isEmpty()) {
                Text(
                    text = "خدمتی ثبت نشده است. از تب خدمات اضافه کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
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
                            shape = RoundedCornerShape(14.dp),
                            color = CarbonSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(service.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        "${Formatters.formatUsd(service.usdPrice, template.usePersianDigits)}  •  ${Formatters.formatToman(toman, template.usePersianDigits, true)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SignalYellow
                                    )
                                }
                                Icon(Icons.Rounded.Add, contentDescription = "افزودن", tint = SignalYellow)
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("عدد") }
    var mode by remember { mutableIntStateOf(0) } // 0 = USD, 1 = Toman
    var priceText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }

    val numericPrice = Formatters.parseDouble(priceText) ?: 0.0
    val qty = (Formatters.parseLong(qtyText) ?: 1L).toInt().coerceAtLeast(1)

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("افزودن آیتم دلخواه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان خدمت / کالا") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            SegmentedPillSelector(
                options = listOf(0, 1),
                selected = mode,
                onSelect = { mode = it; priceText = "" },
                labelProvider = { if (it == 0) "قیمت دلاری ($)" else "قیمت تومانی مستقیم" }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = Formatters.sanitizeNumberInput(it, allowDecimal = mode == 0) },
                    label = { Text(if (mode == 0) "فی دلاری" else "فی تومانی") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = if (mode == 0) KeyboardType.Decimal else KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = Formatters.sanitizeNumberInput(it) },
                    label = { Text("تعداد") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.weight(0.6f)
                )
            }
            if (mode == 0 && numericPrice > 0.0) {
                val t = Formatters.convertUsdToToman(numericPrice, activeRateToman, template.roundingMode)
                Text(
                    "معادل تومانی هر واحد: ${Formatters.formatToman(t, template.usePersianDigits, true)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SignalYellow
                )
            }
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("واحد (عدد، ساعت، پروژه...)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("توضیحات (اختیاری)") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            YellowPrimaryButton(
                text = "افزودن به فاکتور",
                enabled = title.isNotBlank() && numericPrice > 0.0,
                onClick = {
                    if (mode == 0) {
                        onAdd(title, desc, unit, numericPrice, null, qty)
                    } else {
                        onAdd(title, desc, unit, 0.0, numericPrice.toLong(), qty)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
