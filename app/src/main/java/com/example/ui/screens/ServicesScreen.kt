package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceTemplate
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.components.EmptyInvoiceArtwork
import com.example.ui.components.OledCard
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoRaisedSurface
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.RimHighlight
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.YellowBevelBottom
import com.example.ui.theme.YellowBevelTop
import com.example.ui.theme.YellowEdgeLip
import com.example.ui.theme.YellowRimSpecular
import com.example.util.Formatters

@Composable
fun ServicesScreen(
    services: List<ServiceEntity>,
    rateState: RateState,
    template: InvoiceTemplate,
    onSaveService: (ServiceEntity) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit,
    onAddServiceToCart: (ServiceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val useFa = template.usePersianDigits
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ServiceEntity?>(null) }

    val categories = remember(services) {
        listOf("همه") + services.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(services, query, selectedCategory) {
        services.filter { s ->
            val matchCat = selectedCategory == "همه" || s.category == selectedCategory
            val q = query.trim()
            val matchQ = q.isEmpty() || s.name.contains(q, true) ||
                s.description.contains(q, true) || s.category.contains(q, true)
            matchCat && matchQ
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = OledBlack,
        floatingActionButton = {
            // 3D Physical Matte Yellow Floating Key
            val fabInteraction = remember { MutableInteractionSource() }
            val fabPressed by fabInteraction.collectIsPressedAsState()
            val fabOffset by animateDpAsState(
                targetValue = if (fabPressed) 2.5.dp else 0.dp,
                animationSpec = spring(stiffness = 900f),
                label = "fab_press"
            )
            Box(
                modifier = Modifier
                    .offset(y = fabOffset)
                    .skeuoRaisedSurface(
                        cornerRadius = 16.dp,
                        topColor = if (fabPressed) YellowBevelBottom else YellowBevelTop,
                        bottomColor = YellowBevelBottom,
                        rimColor = YellowRimSpecular.copy(alpha = 0.72f),
                        sideBorderColor = YellowEdgeLip,
                        elevationDp = if (fabPressed) 2.dp else 6.dp,
                        bottomLipDp = if (fabPressed) 1.dp else 3.dp
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = fabInteraction,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        editingService = null
                        showEditor = true
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("add_service_fab")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "افزودن خدمت جدید",
                        tint = OnYellowText
                    )
                    Text(
                        text = "خدمت جدید",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnYellowText,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مدیریت خدمات دلاری",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(0f, 2f), 4f)
                        ),
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "دلار: ${Formatters.formatToman(rateState.activeRateToman, useFa)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalYellow,
                        modifier = Modifier
                            .skeuoRecessedWell(cornerRadius = 8.dp)
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("جستجوی خدمت یا دسته‌بندی...", color = TextTertiary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = SignalYellow
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "پاک کردن جستجو",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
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
                            Box(
                                modifier = Modifier
                                    .let {
                                        if (isSelected) {
                                            it.skeuoRaisedSurface(
                                                cornerRadius = 11.dp,
                                                topColor = YellowBevelTop,
                                                bottomColor = YellowBevelBottom,
                                                rimColor = YellowRimSpecular.copy(alpha = 0.7f),
                                                elevationDp = 2.dp,
                                                bottomLipDp = 1.5.dp
                                            )
                                        } else {
                                            it.skeuoRecessedWell(cornerRadius = 11.dp)
                                        }
                                    }
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCategory = cat
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) OnYellowText else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyInvoiceArtwork(
                    title = if (services.isEmpty()) "لیست خدمات خالی است" else "موردی پیدا نشد",
                    subtitle = if (services.isEmpty()) {
                        "خدمات خود را با قیمت دلاری تعریف کنید تا با نرخ روز دلار به تومان تبدیل شوند."
                    } else {
                        "عبارت جستجو یا فیلتر دسته‌بندی را تغییر دهید."
                    },
                    actionButton = if (services.isEmpty()) {
                        {
                            YellowPrimaryButton(
                                text = "افزودن اولین خدمت",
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { service ->
                        val toman = Formatters.convertUsdToToman(
                            usd = service.usdPrice,
                            usdRateToman = rateState.activeRateToman,
                            rounding = template.roundingMode
                        )
                        OledCard(
                            cornerRadius = 14.dp,
                            elevationDp = 3.dp,
                            bottomLipDp = 1.5.dp,
                            contentPadding = PaddingValues(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = service.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (service.category.isNotBlank()) {
                                            Text(
                                                text = service.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextTertiary,
                                                maxLines = 1,
                                                modifier = Modifier
                                                    .skeuoRecessedWell(cornerRadius = 5.dp)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = Formatters.formatUsd(service.usdPrice, useFa),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnYellowText,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .skeuoRaisedSurface(
                                                    cornerRadius = 5.dp,
                                                    topColor = YellowBevelTop,
                                                    bottomColor = YellowBevelBottom,
                                                    rimColor = YellowRimSpecular.copy(alpha = 0.6f),
                                                    elevationDp = 1.dp,
                                                    bottomLipDp = 1.dp
                                                )
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                        Text(
                                            text = "${Formatters.formatToman(toman, useFa)} ت / ${service.unit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SignalYellow,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                SkeuoSquareActionKey(
                                    onClick = { onAddServiceToCart(service) },
                                    contentDescription = "افزودن به فاکتور",
                                    isPrimaryYellow = true,
                                    sizeDp = 28.dp,
                                    testTag = "add_service_to_cart_${service.id}"
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "افزودن به فاکتور",
                                        tint = OnYellowText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                SkeuoSquareActionKey(
                                    onClick = {
                                        editingService = service
                                        showEditor = true
                                    },
                                    contentDescription = "ویرایش خدمت",
                                    isPrimaryYellow = false,
                                    sizeDp = 28.dp,
                                    testTag = "edit_service_${service.id}"
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "ویرایش خدمت",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                SkeuoSquareActionKey(
                                    onClick = { pendingDelete = service },
                                    contentDescription = "حذف خدمت",
                                    isPrimaryYellow = false,
                                    sizeDp = 28.dp,
                                    testTag = "delete_service_${service.id}"
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف خدمت",
                                        tint = DangerRed,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ServiceEditorBottomSheet(
            initial = editingService,
            activeRateToman = rateState.activeRateToman,
            template = template,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveService(saved)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = GraphiteSurface,
            title = { Text("حذف خدمت", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "آیا مطمئن هستید که می‌خواهید «${target.name}» را حذف کنید؟",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDeleteService(target)
                    pendingDelete = null
                }) {
                    Text("حذف", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("انصراف", color = TextPrimary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditorBottomSheet(
    initial: ServiceEntity?,
    activeRateToman: Long,
    template: InvoiceTemplate,
    onDismiss: () -> Unit,
    onSave: (ServiceEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var usdText by remember {
        mutableStateOf(
            if (initial != null) {
                if (initial.usdPrice % 1.0 == 0.0) initial.usdPrice.toLong().toString() else initial.usdPrice.toString()
            } else ""
        )
    }
    var unit by remember { mutableStateOf(initial?.unit ?: "پروژه") }
    var category by remember { mutableStateOf(initial?.category ?: "طراحی") }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }

    val usdVal = Formatters.parseDouble(usdText) ?: 0.0
    val previewToman = Formatters.convertUsdToToman(usdVal, activeRateToman, template.roundingMode)
    val unitPresets = listOf("پروژه", "ساعت", "صفحه", "عدد", "ماه")
    val categoryPresets = listOf("طراحی", "فنی", "مشاوره", "پشتیبانی", "عمومی")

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
            Text(
                text = if (initial == null) "افزودن خدمت جدید" else "ویرایش خدمت",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("نام خدمت") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = usdText,
                    onValueChange = { usdText = Formatters.sanitizeNumberInput(it, allowDecimal = true) },
                    label = { Text("قیمت دلاری") },
                    prefix = { Text("$", color = SignalYellow, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = oledTextFieldColors(),
                    modifier = Modifier
                        .weight(0.55f)
                        .testTag("service_usd_input")
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("واحد") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.weight(0.45f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoRecessedWell(
                        cornerRadius = 12.dp,
                        topColor = Color(0xFF0A0901),
                        bottomColor = Color(0xFF171403),
                        focusedRingColor = SignalYellow.copy(alpha = 0.4f)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "قیمت فعلی به تومان:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = Formatters.formatToman(previewToman, template.usePersianDigits, withUnit = true),
                        style = MaterialTheme.typography.titleMedium,
                        color = SignalYellow,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(unitPresets) { preset ->
                    val selected = unit == preset
                    Box(
                        modifier = Modifier
                            .let {
                                if (selected) {
                                    it.skeuoRaisedSurface(
                                        cornerRadius = 8.dp,
                                        topColor = YellowBevelTop,
                                        bottomColor = YellowBevelBottom,
                                        rimColor = YellowRimSpecular.copy(alpha = 0.6f),
                                        elevationDp = 1.dp,
                                        bottomLipDp = 1.dp
                                    )
                                } else {
                                    it.skeuoRecessedWell(cornerRadius = 8.dp)
                                }
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                unit = preset
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OnYellowText else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("دسته‌بندی") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categoryPresets) { preset ->
                    val selected = category == preset
                    Box(
                        modifier = Modifier
                            .let {
                                if (selected) {
                                    it.skeuoRaisedSurface(
                                        cornerRadius = 8.dp,
                                        topColor = Color(0xFF2D2605),
                                        bottomColor = Color(0xFF1A1602),
                                        rimColor = SignalYellow.copy(alpha = 0.55f),
                                        elevationDp = 1.dp,
                                        bottomLipDp = 1.dp
                                    )
                                } else {
                                    it.skeuoRecessedWell(cornerRadius = 8.dp)
                                }
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                category = preset
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) SignalYellow else TextSecondary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("توضیحات کوتاه (اختیاری)") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            YellowPrimaryButton(
                text = if (initial == null) "ذخیره خدمت" else "ثبت تغییرات",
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
                            sortOrder = initial?.sortOrder ?: 0,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_service_button"
            )
        }
    }
}
