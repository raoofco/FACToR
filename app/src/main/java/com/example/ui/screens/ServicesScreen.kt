package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode
import com.example.data.model.InvoiceTemplate
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.ui.components.EmptyInvoiceArtwork
import com.example.ui.components.OledCard
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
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
    val p = AppTheme.palette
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
        containerColor = Color.Transparent,
        floatingActionButton = {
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
                    .graphicsLayer {
                        scaleX = fabScale
                        scaleY = fabScale
                    }
                    .clip(fabShape)
                    .let {
                        if (p.mode == AppThemeMode.BINANCE) it.background(p.primary, fabShape)
                        else it.background(p.primaryBrush, fabShape)
                    }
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
                        tint = p.onPrimary
                    )
                    Text(
                        text = "خدمت جدید",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.onPrimary,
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
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "دلار: ${Formatters.formatToman(rateState.activeRateToman, useFa)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .skeuoRecessedWell(cornerRadius = 8.dp)
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("جستجوی خدمت یا دسته‌بندی...", color = p.textTertiary) },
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
                            contentPadding = PaddingValues(start = 12.dp, end = 2.dp, top = 5.dp, bottom = 5.dp)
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
                                    Text(
                                        text = service.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = p.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (service.description.isNotBlank()) {
                                        Text(
                                            text = service.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = p.textTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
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
                                        tint = p.onPrimary,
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
                                        tint = p.textSecondary,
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
                                        tint = p.danger,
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
            containerColor = p.surfaceSolid,
            title = { Text("حذف خدمت", color = p.textPrimary, fontWeight = FontWeight.Bold) },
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
    activeRateToman: Long,
    template: InvoiceTemplate,
    onDismiss: () -> Unit,
    onSave: (ServiceEntity) -> Unit
) {
    val p = AppTheme.palette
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
    var category by remember { mutableStateOf(initial?.category ?: "کامپیوتر و نرم‌افزار") }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }

    val usdVal = Formatters.parseDouble(usdText) ?: 0.0
    val previewToman = Formatters.convertUsdToToman(usdVal, activeRateToman, template.roundingMode)
    val unitPresets = listOf("پروژه", "ساعت", "دستگاه", "عدد", "متر", "ترک", "تابلو", "مورد")
    val categoryPresets = listOf("کامپیوتر و نرم‌افزار", "برقکاری ساختمان", "طراحی و نصب نئون", "خدمات استودیویی", "عمومی")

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
                shape = RoundedCornerShape(p.wellRadius),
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
                    prefix = { Text("$", color = p.primary, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(p.wellRadius),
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
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    modifier = Modifier.weight(0.45f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoRecessedWell(
                        cornerRadius = p.wellRadius,
                        focusedRingColor = p.primary.copy(alpha = 0.45f)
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
                        color = p.textSecondary
                    )
                    Text(
                        text = Formatters.formatToman(previewToman, template.usePersianDigits, withUnit = true),
                        style = MaterialTheme.typography.titleMedium,
                        color = p.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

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

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("دسته‌بندی") },
                singleLine = true,
                shape = RoundedCornerShape(p.wellRadius),
                colors = oledTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("توضیحات کوتاه (اختیاری)") },
                maxLines = 2,
                shape = RoundedCornerShape(p.wellRadius),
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
