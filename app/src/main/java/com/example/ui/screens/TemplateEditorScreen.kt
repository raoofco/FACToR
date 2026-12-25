package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FontScalePreset
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceAccentPalette
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.data.model.RateState
import com.example.data.model.RoundingMode
import com.example.ui.components.OledCard
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.util.Formatters

@Composable
fun TemplateEditorScreen(
    template: InvoiceTemplate,
    rateState: RateState,
    onUpdateTemplate: ((InvoiceTemplate) -> InvoiceTemplate) -> Unit,
    onSetAutoFetch: (Boolean) -> Unit,
    onOpenSamplePreview: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useFa = template.usePersianDigits
    var defaultTaxText by remember(template.defaultTaxPercent) {
        mutableStateOf(if (template.defaultTaxPercent > 0.0) template.defaultTaxPercent.toString().removeSuffix(".0") else "")
    }
    var nextNumText by remember(template.nextInvoiceNumber) {
        mutableStateOf(template.nextInvoiceNumber.toString())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Title Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ویرایش قالب فاکتور",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "تمام تغییرات بلافاصله ذخیره می‌شوند",
                        style = MaterialTheme.typography.bodySmall,
                        color = SignalYellow
                    )
                }
                TextButton(onClick = onResetDefaults) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("پیش‌فرض", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Live Mini A4/A5 Template Preview
        item {
            OledCard(contentPadding = PaddingValues(14.dp), backgroundColor = CarbonSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "پیش‌نمایش زنده (${template.defaultPaperSize.label})",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Surface(
                        onClick = onOpenSamplePreview,
                        shape = RoundedCornerShape(10.dp),
                        color = SignalYellow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = OnYellowText, modifier = Modifier.size(15.dp))
                            Text(
                                "پیش‌نمایش واقعی",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnYellowText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LiveMiniInvoicePreview(
                        template = template,
                        rateToman = rateState.activeRateToman,
                        modifier = Modifier
                            .fillMaxWidth(if (template.defaultPaperSize == PaperSize.A4) 0.88f else 0.72f)
                            .aspectRatio(
                                if (template.defaultPaperSize == PaperSize.A4) 595f / 842f else 420f / 595f
                            )
                    )
                }
            }
        }

        // Visual & Paper Settings
        item {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("ظاهر و صفحه‌بندی", style = MaterialTheme.typography.titleSmall, color = SignalYellow)
                Spacer(modifier = Modifier.height(12.dp))

                Text("اندازه پیش‌فرض کاغذ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = PaperSize.entries,
                    selected = template.defaultPaperSize,
                    onSelect = { size -> onUpdateTemplate { it.copy(defaultPaperSize = size) } },
                    labelProvider = { "برگه ${it.label}" },
                    testTagPrefix = "tpl_paper"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("تم خروجی PDF", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = PdfTheme.entries,
                    selected = template.pdfTheme,
                    onSelect = { theme -> onUpdateTemplate { it.copy(pdfTheme = theme) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_theme"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("سبک سربرگ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = HeaderStyle.entries,
                    selected = template.headerStyle,
                    onSelect = { hs -> onUpdateTemplate { it.copy(headerStyle = hs) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_header"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("اندازه فونت فاکتور", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = FontScalePreset.entries,
                    selected = template.fontScalePreset,
                    onSelect = { fp -> onUpdateTemplate { it.copy(fontScalePreset = fp) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_font"
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("رنگ تاکیدی فاکتور", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InvoiceAccentPalette.forEach { option ->
                        val isSelected = template.accentColorHex == option.hex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(option.hex))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else HairlineBorder,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateTemplate { it.copy(accentColorHex = option.hex) } }
                                .testTag("accent_${option.hex}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = option.name,
                                    tint = if (option.hex == 0xFFD99B00L) Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Seller & Business Info
        item {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("اطلاعات فروشنده و سربرگ", style = MaterialTheme.typography.titleSmall, color = SignalYellow)
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = template.businessName,
                        onValueChange = { v -> onUpdateTemplate { it.copy(businessName = v) } },
                        label = { Text("نام فروشگاه / مجموعه") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = oledTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tpl_business_name_input")
                    )
                    OutlinedTextField(
                        value = template.businessSubtitle,
                        onValueChange = { v -> onUpdateTemplate { it.copy(businessSubtitle = v) } },
                        label = { Text("شعار یا توضیح کوتاه") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = template.businessPhone,
                            onValueChange = { v -> onUpdateTemplate { it.copy(businessPhone = v) } },
                            label = { Text("شماره تماس") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = oledTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = template.economicCode,
                            onValueChange = { v -> onUpdateTemplate { it.copy(economicCode = v) } },
                            label = { Text("شناسه / کد اقتصادی") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = oledTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = template.businessAddress,
                        onValueChange = { v -> onUpdateTemplate { it.copy(businessAddress = v) } },
                        label = { Text("آدرس") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = template.invoicePrefix,
                            onValueChange = { v -> onUpdateTemplate { it.copy(invoicePrefix = v) } },
                            label = { Text("پیشوند شماره") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = oledTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nextNumText,
                            onValueChange = { v ->
                                val clean = Formatters.sanitizeNumberInput(v)
                                nextNumText = clean
                                clean.toIntOrNull()?.takeIf { it > 0 }?.let { n ->
                                    onUpdateTemplate { it.copy(nextInvoiceNumber = n) }
                                }
                            },
                            label = { Text("شماره بعدی") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = oledTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = template.footerNote,
                        onValueChange = { v -> onUpdateTemplate { it.copy(footerNote = v) } },
                        label = { Text("متن پاورقی / شرایط پرداخت") },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Field Visibility & Calculation Toggles
        item {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("اجزای فاکتور و محاسبات", style = MaterialTheme.typography.titleSmall, color = SignalYellow)
                Spacer(modifier = Modifier.height(6.dp))

                TemplateSwitchRow("نمایش قیمت دلاری در جدول", template.showUsdPrices) { v ->
                    onUpdateTemplate { it.copy(showUsdPrices = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش نرخ دلارِ مبنا روی فاکتور", template.showUsdRate) { v ->
                    onUpdateTemplate { it.copy(showUsdRate = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش ردیف تخفیف و مالیات", template.showDiscountAndTax) { v ->
                    onUpdateTemplate { it.copy(showDiscountAndTax = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش توضیحات زیر نام خدمت", template.showItemDescriptions) { v ->
                    onUpdateTemplate { it.copy(showItemDescriptions = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش کادر مهر و امضا", template.showSignatureBox) { v ->
                    onUpdateTemplate { it.copy(showSignatureBox = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش خطوط عمودی جدول", template.showTableBorders) { v ->
                    onUpdateTemplate { it.copy(showTableBorders = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("نمایش اعداد فارسی", template.usePersianDigits) { v ->
                    onUpdateTemplate { it.copy(usePersianDigits = v) }
                }
                HorizontalDivider(color = HairlineBorder)
                TemplateSwitchRow("بروزرسانی خودکار از TGJU هنگام بازشدن", rateState.autoFetchOnStart) { v ->
                    onSetAutoFetch(v)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("رند کردن مبالغ تومانی", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = RoundingMode.entries,
                    selected = template.roundingMode,
                    onSelect = { rm -> onUpdateTemplate { it.copy(roundingMode = rm) } },
                    labelProvider = { it.label }
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = defaultTaxText,
                    onValueChange = { v ->
                        val clean = Formatters.sanitizeNumberInput(v, allowDecimal = true)
                        defaultTaxText = clean
                        onUpdateTemplate {
                            it.copy(defaultTaxPercent = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0))
                        }
                    },
                    label = { Text("درصد مالیات پیش‌فرض (٪)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            YellowPrimaryButton(
                text = "مشاهده خروجی واقعی PDF (${template.defaultPaperSize.label})",
                onClick = onOpenSamplePreview,
                icon = {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TemplateSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnYellowText,
                checkedTrackColor = SignalYellow,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ElevatedSurface,
                uncheckedBorderColor = HairlineBorder
            )
        )
    }
}

@Composable
private fun LiveMiniInvoicePreview(
    template: InvoiceTemplate,
    rateToman: Long,
    modifier: Modifier = Modifier
) {
    val isDark = template.pdfTheme == com.example.data.model.PdfTheme.OLED_DARK
    val bg = if (isDark) Color(0xFF000000) else Color.White
    val cardBg = if (isDark) Color(0xFF131317) else Color(0xFFF6F6F9)
    val ink = if (isDark) Color.White else Color(0xFF111114)
    val muted = if (isDark) Color(0xFFA0A0AA) else Color(0xFF666672)
    val border = if (isDark) Color(0xFF2B2B32) else Color(0xFFDCDCE2)
    val rawAccent = Color(template.accentColorHex)
    val accent = if (isDark && template.accentColorHex == 0xFF18181BL) SignalYellow else rawAccent
    val onAccent = if (template.accentColorHex == 0xFFD99B00L || (isDark && template.accentColorHex == 0xFF18181BL)) Color.Black else Color.White
    val useFa = template.usePersianDigits
    val sampleToman = Formatters.convertUsdToToman(35.0, rateToman, template.roundingMode)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
    ) {
        if (template.headerStyle == HeaderStyle.MODERN) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(accent)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Header preview
            when (template.headerStyle) {
                HeaderStyle.MODERN -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.businessName.ifBlank { "نام فروشگاه" },
                                color = ink,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (template.businessSubtitle.isNotBlank()) {
                                Text(
                                    text = template.businessSubtitle,
                                    color = muted,
                                    fontSize = 6.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(accent)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${Formatters.formatDigits("${template.invoicePrefix}${template.nextInvoiceNumber}", useFa)}",
                                color = onAccent,
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                HeaderStyle.CLASSIC -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.7.dp, border, RoundedCornerShape(4.dp))
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(template.businessName, color = ink, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Box(modifier = Modifier.fillMaxWidth(0.7f).height(1.dp).background(accent))
                        Text("فاکتور فروش • ${Formatters.formatDigits("${template.invoicePrefix}${template.nextInvoiceNumber}", useFa)}", color = muted, fontSize = 6.sp)
                    }
                }
                HeaderStyle.MINIMAL -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(template.businessName, color = ink, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(Formatters.formatDigits("${template.invoicePrefix}${template.nextInvoiceNumber}", useFa), color = muted, fontSize = 6.5.sp)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(accent))
                    }
                }
            }

            // Customer & Rate mini box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(cardBg)
                    .border(0.6.dp, border, RoundedCornerShape(5.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("مشتری: شرکت نمونه", color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                if (template.showUsdRate) {
                    Text(
                        "دلار: ${Formatters.formatToman(rateToman, useFa)}",
                        color = accent,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Table header mini
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isDark) Color(0xFF1F1A00) else Color(0xFF141416))
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("شرح خدمت", color = SignalYellow, fontSize = 6.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                if (template.showUsdPrices) {
                    Text("دلاری", color = SignalYellow, fontSize = 6.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                }
                Text("جمع کل", color = SignalYellow, fontSize = 6.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }

            // Sample rows
            listOf("طراحی UI/UX" to 35.0, "راه‌اندازی سرور" to 65.0).forEach { (title, usd) ->
                val t = Formatters.convertUsdToToman(usd, rateToman, template.roundingMode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (template.showTableBorders) it.border(0.5.dp, border) else it }
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(title, color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        if (template.showItemDescriptions) {
                            Text("توضیحات نمونه", color = muted, fontSize = 5.sp, maxLines = 1)
                        }
                    }
                    if (template.showUsdPrices) {
                        Text(Formatters.formatUsd(usd, useFa), color = muted, fontSize = 6.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                    }
                    Text(Formatters.formatToman(t, useFa), color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Total mini pill
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(accent)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .align(Alignment.End),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("جمع کل:", color = onAccent, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                Text(Formatters.formatToman(sampleToman * 2, useFa, true), color = onAccent, fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
            }

            if (template.footerNote.isNotBlank()) {
                Text(
                    text = template.footerNote,
                    color = muted,
                    fontSize = 5.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (template.showSignatureBox) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(2) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .border(0.6.dp, border, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = if (idx == 0) "مهر فروشنده" else "امضای خریدار",
                                color = muted,
                                fontSize = 5.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
