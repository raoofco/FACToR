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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ExportFormat
import com.example.ui.theme.AppTheme
import com.example.ui.theme.UbuntuFamily
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportFormatPickerSheet(
    invoiceNumber: String,
    usePersianDigits: Boolean,
    onSelectFormat: (ExportFormat) -> Unit,
    onDismiss: () -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "نوع خروجی فاکتور را انتخاب کنید",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "فاکتور شماره ${Formatters.formatDigits(invoiceNumber, usePersianDigits)} • امکان تغییر فرمت در پیش‌نمایش هم هست",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            FormatOptionCard(
                icon = Icons.Rounded.Image,
                title = "تصویر JPG",
                badge = "سریع و سبک",
                subtitle = "پیش‌نمایش زنده همراه با اسلایدر نرم تنظیم حجم و کیفیت برای ارسال در پیام‌رسان‌ها",
                accent = p.primary,
                accentContainer = p.accentContainer,
                testTag = "export_format_image_option",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectFormat(ExportFormat.IMAGE)
                }
            )

            FormatOptionCard(
                icon = Icons.Rounded.PictureAsPdf,
                title = "فایل PDF",
                badge = "برداری",
                subtitle = "کیفیت چاپ عالی A4 و A5، مناسب آرشیو رسمی، پرینت و ایمیل",
                accent = p.positive,
                accentContainer = p.positiveContainer,
                testTag = "export_format_pdf_option",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectFormat(ExportFormat.PDF)
                }
            )
        }
    }
}

@Composable
private fun FormatOptionCard(
    icon: ImageVector,
    title: String,
    badge: String,
    subtitle: String,
    accent: Color,
    accentContainer: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val p = AppTheme.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(p.cardRadius.coerceAtLeast(16.dp)),
        color = p.surfaceElevated.copy(alpha = if (p.isGlass) 0.5f else 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = UbuntuFamily),
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentContainer
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = p.textTertiary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
