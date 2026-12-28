package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.cloud.CloudAccountUiState
import com.example.ui.screens.oledTextFieldColors
import com.example.ui.theme.AppTheme
import com.example.ui.theme.UbuntuFamily
import com.example.util.Formatters

@Composable
fun CloudBackupSection(
    cloudState: CloudAccountUiState,
    usePersianDigits: Boolean,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onRedeemLicense: (String) -> Unit,
    onSaveDonateUrl: (String) -> Unit,
    onUploadCloudBackup: () -> Unit,
    onRestoreCloudBackup: () -> Unit,
    onSaveWebDavConfig: (url: String, user: String, pass: String, savePass: Boolean) -> Unit,
    onTestWebDav: (url: String, user: String, pass: String) -> Unit,
    onUploadWebDav: (url: String, user: String, pass: String) -> Unit,
    onRestoreWebDav: (url: String, user: String, pass: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val context = LocalContext.current
    val user = cloudState.user
    val profile = cloudState.profile
    val isSupporter = profile?.isSupporter == true

    var licenseInput by remember { mutableStateOf("") }
    var donateDraft by remember(cloudState.donateUrl) { mutableStateOf(cloudState.donateUrl) }
    var showWebDavForm by remember { mutableStateOf(false) }
    var davUrl by remember(cloudState.webDavUrl) { mutableStateOf(cloudState.webDavUrl) }
    var davUser by remember(cloudState.webDavUsername) { mutableStateOf(cloudState.webDavUsername) }
    var davPass by remember(cloudState.webDavPassword) { mutableStateOf(cloudState.webDavPassword) }
    var saveDavPass by remember(cloudState.saveWebDavPassword) { mutableStateOf(cloudState.saveWebDavPassword) }
    var showDavPass by remember { mutableStateOf(false) }

    OledCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MorphingIcon(
                    imageVector = if (user != null) Icons.Rounded.CloudDone else Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = p.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "حساب آنلاین، بکاپ ابری و حمایت",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isSupporter) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(p.positiveContainer)
                        .border(1.dp, p.positive.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = p.positive,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "حامی فعال",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.positive,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 1. Google Account Card
        if (user == null) {
            Text(
                text = "برای همگام‌سازی ابری داده‌ها و فعال‌سازی اشتراک حامی با کد لایسنس، وارد حساب گوگل شوید. استفاده آفلاین برنامه بدون ورود هم فعال است.",
                style = MaterialTheme.typography.labelSmall,
                color = p.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            YellowPrimaryButton(
                text = if (cloudState.isAuthBusy) "در حال اتصال..." else "ورود با حساب Google",
                enabled = !cloudState.isAuthBusy,
                onClick = onSignInGoogle,
                icon = {
                    if (cloudState.isAuthBusy) {
                        CircularProgressIndicator(
                            color = p.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Login,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "google_sign_in_button"
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoRecessedWell(cornerRadius = p.wellRadius)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(p.accentContainer)
                        .border(1.dp, p.primary.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!user.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = user.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp).clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = user.displayName.firstOrNull()?.uppercase() ?: "F",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = UbuntuFamily),
                            color = p.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = p.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!user.email.isNullOrBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = UbuntuFamily),
                            color = p.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onSignOutGoogle,
                    modifier = Modifier.testTag("google_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "خروج از حساب",
                        tint = p.danger,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Firebase Cloud Backup Controls
            Spacer(modifier = Modifier.height(10.dp))
            val lastBackupText = profile?.lastBackupAt?.toDate()?.time?.let { millis ->
                Formatters.relativeTimeFa(millis)
            } ?: "هنوز ثبت نشده"
            Text(
                text = "بکاپ ابری FACToR (Firebase) • آخرین بکاپ: ${Formatters.formatDigits(lastBackupText, usePersianDigits)}",
                style = MaterialTheme.typography.labelSmall,
                color = p.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YellowPrimaryButton(
                    text = if (cloudState.isCloudBusy) "در حال انجام..." else "بکاپ به ابر",
                    enabled = !cloudState.isCloudBusy,
                    onClick = onUploadCloudBackup,
                    icon = {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "cloud_backup_upload_button"
                )
                OledOutlinedButton(
                    text = "بازیابی ابری",
                    onClick = onRestoreCloudBackup,
                    icon = {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = p.textPrimary, modifier = Modifier.size(17.dp))
                    },
                    borderColor = p.border,
                    contentColor = p.textPrimary,
                    modifier = Modifier.weight(1f),
                    testTag = "cloud_backup_restore_button"
                )
            }
        }

        // Status / Error Feedback
        cloudState.statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelSmall,
                color = p.positive,
                fontWeight = FontWeight.Bold
            )
        }
        cloudState.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.labelSmall,
                color = p.danger,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = p.border)
        Spacer(modifier = Modifier.height(12.dp))

        // 2. Supporter / Donation / License Redemption Card
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VolunteerActivism,
                contentDescription = null,
                tint = p.gold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "حمایت مالی و اشتراک حامی (بدون تبلیغات)",
                style = MaterialTheme.typography.labelLarge,
                color = p.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "با حمایت مالی از توسعه FACToR، یک کد لایسنس اختصاصی دریافت کنید تا نشان حامی و سرویس‌های ابری آینده برای حساب شما فعال شوند.",
            style = MaterialTheme.typography.labelSmall,
            color = p.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(p.wellRadius))
                .background(p.well)
                .border(1.dp, p.gold.copy(alpha = 0.45f), RoundedCornerShape(p.wellRadius))
                .clickable {
                    val url = donateDraft.trim().ifBlank { CloudAccountUiState.DEFAULT_DONATE_URL }
                    val safeUrl = if (url.startsWith("http")) url else "https://$url"
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                    }
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("open_donate_link_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VolunteerActivism,
                contentDescription = null,
                tint = p.gold,
                modifier = Modifier.size(19.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "صفحه دونیت و دریافت کد حامی",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = donateDraft.ifBlank { CloudAccountUiState.DEFAULT_DONATE_URL },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = UbuntuFamily),
                    color = p.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "باز کردن لینک دونیت",
                tint = p.textSecondary,
                modifier = Modifier.size(17.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        FactorOutlinedTextField(
            value = donateDraft,
            onValueChange = {
                donateDraft = it
                onSaveDonateUrl(it)
            },
            label = { Text("لینک دونیت") },
            singleLine = true,
            shape = RoundedCornerShape(p.wellRadius),
            colors = oledTextFieldColors(),
            forceLtr = true,
            modifier = Modifier.fillMaxWidth(0.7f)
        )

        if (!isSupporter) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FactorOutlinedTextField(
                    value = licenseInput,
                    onValueChange = { licenseInput = it.trim() },
                    label = { Text("کد لایسنس حامی") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = p.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("license_code_input")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OledOutlinedButton(
                text = "فعال‌سازی کد حامی",
                onClick = {
                    if (licenseInput.isNotBlank()) {
                        onRedeemLicense(licenseInput)
                    }
                },
                borderColor = p.primary.copy(alpha = 0.65f),
                contentColor = p.primary,
                modifier = Modifier.fillMaxWidth(),
                testTag = "redeem_license_button"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = p.border)
        Spacer(modifier = Modifier.height(12.dp))

        // 3. Personal WebDAV Cloud Backup (Real HTTPS OkHttp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(p.wellRadius))
                .clickable { showWebDavForm = !showWebDavForm }
                .padding(vertical = 4.dp)
                .testTag("toggle_webdav_section"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dns,
                    contentDescription = null,
                    tint = p.primary,
                    modifier = Modifier.size(19.dp)
                )
                Column {
                    Text(
                        text = "بکاپ شخصی WebDAV (Nextcloud / OwnCloud)",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ارسال و بازیابی واقعی از طریق HTTPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }
            }
            MorphingIcon(
                imageVector = if (showWebDavForm) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (showWebDavForm) "بستن" else "باز کردن",
                tint = p.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = showWebDavForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FactorOutlinedTextField(
                    value = davUrl,
                    onValueChange = { davUrl = it },
                    label = { Text("آدرس WebDAV") },
                    placeholder = { Text("https://cloud.example.com/dav/FACToR") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.fillMaxWidth(0.7f)
                )
                FactorOutlinedTextField(
                    value = davUser,
                    onValueChange = { davUser = it },
                    label = { Text("نام کاربری") },
                    singleLine = true,
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.fillMaxWidth(0.7f)
                )
                FactorOutlinedTextField(
                    value = davPass,
                    onValueChange = { davPass = it },
                    label = { Text("رمز عبور") },
                    singleLine = true,
                    visualTransformation = if (showDavPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showDavPass = !showDavPass }) {
                            MorphingIcon(
                                imageVector = if (showDavPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "نمایش/مخفی کردن رمز",
                                tint = p.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.fillMaxWidth(0.7f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ذخیره رمز روی دستگاه",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                    SkeuoSwitch(
                        checked = saveDavPass,
                        onCheckedChange = {
                            saveDavPass = it
                            onSaveWebDavConfig(davUrl, davUser, davPass, it)
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OledOutlinedButton(
                        text = "ذخیره",
                        onClick = { onSaveWebDavConfig(davUrl, davUser, davPass, saveDavPass) },
                        borderColor = p.border,
                        contentColor = p.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    OledOutlinedButton(
                        text = if (cloudState.isWebDavBusy) "..." else "تست اتصال",
                        onClick = {
                            onSaveWebDavConfig(davUrl, davUser, davPass, saveDavPass)
                            onTestWebDav(davUrl, davUser, davPass)
                        },
                        borderColor = p.primary.copy(alpha = 0.6f),
                        contentColor = p.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YellowPrimaryButton(
                        text = "ارسال بکاپ",
                        enabled = !cloudState.isWebDavBusy,
                        onClick = {
                            onSaveWebDavConfig(davUrl, davUser, davPass, saveDavPass)
                            onUploadWebDav(davUrl, davUser, davPass)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OledOutlinedButton(
                        text = "بازیابی",
                        onClick = {
                            onSaveWebDavConfig(davUrl, davUser, davPass, saveDavPass)
                            onRestoreWebDav(davUrl, davUser, davPass)
                        },
                        borderColor = p.border,
                        contentColor = p.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4. Google Drive & Dropbox (honest OAuth-ready roadmap cards — zero fake uploads)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OAuthProviderInfoChip(
                name = "Google Drive",
                subtitle = "نیازمند OAuth • حامیان",
                modifier = Modifier.weight(1f)
            )
            OAuthProviderInfoChip(
                name = "Dropbox",
                subtitle = "نیازمند OAuth • حامیان",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OAuthProviderInfoChip(
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(p.wellRadius))
            .background(p.well)
            .border(1.dp, p.border, RoundedCornerShape(p.wellRadius))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = p.textTertiary,
            modifier = Modifier.size(15.dp)
        )
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = UbuntuFamily),
                color = p.textPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = p.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
