package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ServiceEntity
import com.example.ui.screens.oledTextFieldColors
import com.example.ui.theme.AppTheme
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerBottomSheet(
    services: List<ServiceEntity>,
    customCategories: List<String>,
    usePersianDigits: Boolean,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (oldName: String, newName: String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var newCategoryName by remember { mutableStateOf("") }
    var editingOldName by remember { mutableStateOf<String?>(null) }
    var editingNewName by remember { mutableStateOf("") }
    var pendingDeleteName by remember { mutableStateOf<String?>(null) }

    val categoryCounts = remember(services, customCategories) {
        val counts = linkedMapOf<String, Int>()
        customCategories.forEach { cat ->
            val clean = cat.trim()
            if (clean.isNotBlank() && clean != "همه") counts[clean] = 0
        }
        services.forEach { s ->
            val clean = s.category.trim().ifBlank { "سایر" }
            if (clean != "همه") {
                counts[clean] = (counts[clean] ?: 0) + 1
            }
        }
        counts.entries.map { it.key to it.value }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.surfaceSolid,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(p.border)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = p.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مدیریت دسته‌بندی‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${Formatters.formatNumber(categoryCounts.size, usePersianDigits)} دسته‌بندی فعال",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }
            }

            // Add new category row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FactorOutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    placeholder = { Text("نام دسته جدید...", color = p.textTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_category_name_input")
                )
                YellowPrimaryButton(
                    text = "افزودن",
                    enabled = newCategoryName.trim().isNotBlank() && newCategoryName.trim() != "همه",
                    onClick = {
                        val clean = newCategoryName.trim()
                        if (clean.isNotBlank() && clean != "همه") {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddCategory(clean)
                            newCategoryName = ""
                        }
                    },
                    icon = {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    testTag = "add_category_confirm_button"
                )
            }

            if (categoryCounts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "هنوز دسته‌بندی‌ای ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categoryCounts, key = { it.first }) { (catName, count) ->
                        val isEditing = editingOldName == catName
                        Surface(
                            shape = RoundedCornerShape(p.wellRadius),
                            color = p.surfaceElevated.copy(alpha = if (p.isGlass) 0.45f else 0.7f),
                            border = BorderStroke(
                                1.dp,
                                if (isEditing) p.primary.copy(alpha = 0.65f) else p.border
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isEditing) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FactorOutlinedTextField(
                                        value = editingNewName,
                                        onValueChange = { editingNewName = it },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = oledTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            val clean = editingNewName.trim()
                                            if (clean.isNotBlank() && clean != "همه") {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onRenameCategory(catName, clean)
                                            }
                                            editingOldName = null
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "تایید تغییر نام",
                                            tint = p.positive
                                        )
                                    }
                                    IconButton(onClick = { editingOldName = null }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "انصراف",
                                            tint = p.textSecondary
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = catName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = p.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (count > 0) {
                                                "${Formatters.formatNumber(count, usePersianDigits)} آیتم"
                                            } else {
                                                "خالی"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (count > 0) p.primary else p.textTertiary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingOldName = catName
                                            editingNewName = catName
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "تغییر نام دسته $catName",
                                            tint = p.textSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    if (catName != "سایر") {
                                        IconButton(
                                            onClick = { pendingDeleteName = catName }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف دسته $catName",
                                                tint = p.danger,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }

    pendingDeleteName?.let { catToDelete ->
        val affectedCount = categoryCounts.firstOrNull { it.first == catToDelete }?.second ?: 0
        AlertDialog(
            onDismissRequest = { pendingDeleteName = null },
            containerColor = p.surfaceSolid,
            title = {
                Text(
                    text = "حذف دسته‌بندی «$catToDelete»؟",
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (affectedCount > 0) {
                        "این دسته‌بندی شامل ${Formatters.formatNumber(affectedCount, usePersianDigits)} آیتم است. با حذف آن، همه آیتم‌هایش به دسته «سایر» منتقل می‌شوند."
                    } else {
                        "این دسته‌بندی خالی است و از لیست حذف می‌شود."
                    },
                    color = p.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDeleteCategory(catToDelete)
                        pendingDeleteName = null
                    }
                ) {
                    Text("حذف", color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteName = null }) {
                    Text("انصراف", color = p.textSecondary)
                }
            }
        )
    }
}
