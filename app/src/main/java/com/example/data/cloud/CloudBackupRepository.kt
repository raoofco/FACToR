package com.example.data.cloud

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.data.backup.ParsedBackup
import com.example.data.model.AppThemeMode
import com.example.data.model.FontScalePreset
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.RoundingMode
import com.example.data.model.ServiceEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Cloud backup & supporter subscription repository backed by the provisioned named Firestore database.
 * Uses native Firestore Maps/Lists and enforces strict per-user authentication on every operation.
 */
class CloudBackupRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "ابتدا با حساب گوگل وارد شوید" }
        return uid
    }

    fun observeProfile(uid: String): Flow<UserCloudProfile?> = flow {
        require(uid.isNotBlank()) { "UID نباید خالی باشد" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserCloudProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Ensures the authenticated user's profile document exists with default plan='free'.
     */
    suspend fun ensureUserProfile(): Result<UserCloudProfile> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("ابتدا با حساب گوگل وارد شوید"))
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName ?: "کاربر FACToR").take(120)
                val payload = buildMap<String, Any?> {
                    put("userId", user.uid)
                    put("displayName", safeName)
                    put("email", user.email?.take(254))
                    put("plan", "free")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }.filterValues { it != null }
                docRef.set(payload).await()
                val created = docRef.get().await()
                    .toObject(UserCloudProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserCloudProfile(userId = user.uid, displayName = safeName, email = user.email, plan = "free")
                Result.success(created)
            } else {
                val existing = snap.toObject(UserCloudProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserCloudProfile(userId = user.uid, displayName = user.displayName ?: "کاربر FACToR", email = user.email)
                Result.success(existing)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically redeems a single-use supporter license code inside a Firestore WriteBatch.
     * Both /license_codes/{code} and /users/{uid} must satisfy Zero-Trust security rules together.
     */
    suspend fun redeemLicenseCode(rawCode: String): Result<Unit> {
        val cleanCode = rawCode.trim()
        if (!LICENSE_ID_REGEX.matches(cleanCode)) {
            return Result.failure(IllegalArgumentException("فرمت کد لایسنس معتبر نیست (فقط حروف انگلیسی، عدد، - و _)"))
        }
        val codePath = "license_codes/$cleanCode"
        return try {
            val uid = requireUserId()
            // Ensure profile doc exists first
            val profileResult = ensureUserProfile()
            if (profileResult.isFailure) return Result.failure(profileResult.exceptionOrNull()!!)
            if (profileResult.getOrNull()?.isSupporter == true) {
                return Result.success(Unit)
            }

            val codeRef = db.collection("license_codes").document(cleanCode)
            val codeSnap = codeRef.get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalStateException("کد لایسنس واردشده یافت نشد"))
            }
            val isActive = codeSnap.getBoolean("active") == true
            val redeemedBy = codeSnap.getString("redeemedBy")
            if (!isActive || !redeemedBy.isNullOrBlank()) {
                return Result.failure(IllegalStateException("این کد قبلاً استفاده یا غیرفعال شده است"))
            }

            val userRef = db.collection("users").document(uid)
            val batch = db.batch()
            batch.update(
                codeRef,
                mapOf(
                    "active" to false,
                    "redeemedBy" to uid,
                    "redeemedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "plan" to "supporter",
                    "licenseCodeId" to cleanCode,
                    "supporterSince" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codePath)
            Result.failure(e)
        }
    }

    /**
     * Uploads a structured native-map backup under /users/{uid}/backups/latest.
     */
    suspend fun uploadLatestBackup(
        services: List<ServiceEntity>,
        template: InvoiceTemplate,
        themeMode: AppThemeMode,
        rateState: RateState,
        githubRepoUrl: String
    ): Result<Int> {
        val backupPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/backups/$LATEST_BACKUP_ID"
        return try {
            val uid = requireUserId()
            val boundedServices = services.take(MAX_BACKUP_SERVICES).mapIndexed { idx, s ->
                mapOf(
                    "name" to s.name,
                    "usdPrice" to s.usdPrice,
                    "costUsdPrice" to s.costUsdPrice,
                    "unit" to s.unit,
                    "category" to s.category,
                    "description" to s.description,
                    "barcode" to s.barcode,
                    "isStarred" to s.isStarred,
                    "invoiceAddCount" to s.invoiceAddCount,
                    "sortOrder" to idx
                )
            }
            val rateMap = mapOf(
                "activeRateToman" to rateState.activeRateToman.coerceAtLeast(1L),
                "source" to rateState.source.name,
                "autoFetchOnStart" to rateState.autoFetchOnStart
            )
            val templateMap = mapOf(
                "businessName" to template.businessName,
                "showBusinessName" to template.showBusinessName,
                "businessSubtitle" to template.businessSubtitle,
                "businessPhone" to template.businessPhone,
                "showBusinessPhone" to template.showBusinessPhone,
                "showPhoneIcon" to template.showPhoneIcon,
                "showSmsIcon" to template.showSmsIcon,
                "showWhatsappIcon" to template.showWhatsappIcon,
                "showTelegramIcon" to template.showTelegramIcon,
                "showInstagram" to template.showInstagram,
                "instagramHandle" to template.instagramHandle,
                "businessAddress" to template.businessAddress,
                "economicCode" to template.economicCode,
                "invoicePrefix" to template.invoicePrefix,
                "nextInvoiceNumber" to template.nextInvoiceNumber.coerceAtLeast(1),
                "footerNote" to template.footerNote,
                "defaultPaperSize" to template.defaultPaperSize.name,
                "accentColorHex" to template.accentColorHex,
                "headerStyle" to template.headerStyle.name,
                "fontScalePreset" to template.fontScalePreset.name,
                "pdfTheme" to template.pdfTheme.name,
                "showUsdPrices" to template.showUsdPrices,
                "showUsdRate" to template.showUsdRate,
                "showDiscountAndTax" to template.showDiscountAndTax,
                "showItemDescriptions" to template.showItemDescriptions,
                "showSignatureBox" to template.showSignatureBox,
                "showTableBorders" to template.showTableBorders,
                "usePersianDigits" to template.usePersianDigits,
                "defaultTaxPercent" to template.defaultTaxPercent.coerceIn(0.0, 100.0),
                "roundingMode" to template.roundingMode.name
            )

            val docRef = db.collection("users").document(uid)
                .collection("backups").document(LATEST_BACKUP_ID)
            val existingSnap = docRef.get().await()

            if (!existingSnap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "appVersion" to BuildConfig.VERSION_NAME.take(40),
                    "schemaVersion" to 1L,
                    "themeMode" to themeMode.name.take(32),
                    "githubRepoUrl" to githubRepoUrl.take(300),
                    "rateSettings" to rateMap,
                    "template" to templateMap,
                    "services" to boundedServices,
                    "serviceCount" to boundedServices.size.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "appVersion" to BuildConfig.VERSION_NAME.take(40),
                    "schemaVersion" to 1L,
                    "themeMode" to themeMode.name.take(32),
                    "githubRepoUrl" to githubRepoUrl.take(300),
                    "rateSettings" to rateMap,
                    "template" to templateMap,
                    "services" to boundedServices,
                    "serviceCount" to boundedServices.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }

            // Record lastBackupAt on user profile
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                userRef.update(
                    mapOf(
                        "lastBackupAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(boundedServices.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, backupPath)
            Result.failure(e)
        }
    }

    /**
     * Downloads and safely deserializes /users/{uid}/backups/latest into a ParsedBackup.
     */
    suspend fun downloadLatestBackup(): Result<ParsedBackup> {
        val backupPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/backups/$LATEST_BACKUP_ID"
        return try {
            val uid = requireUserId()
            val snap = db.collection("users").document(uid)
                .collection("backups").document(LATEST_BACKUP_ID)
                .get()
                .await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("هنوز بکاپ ابری برای این حساب ذخیره نشده است"))
            }

            val data = snap.data ?: return Result.failure(IllegalStateException("داده بکاپ خالی است"))
            val themeMode = AppThemeMode.fromName(data["themeMode"] as? String ?: AppThemeMode.REACT.name)
            val githubRepoUrl = (data["githubRepoUrl"] as? String)?.ifBlank {
                com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO
            } ?: com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO

            @Suppress("UNCHECKED_CAST")
            val rateMap = data["rateSettings"] as? Map<String, Any?> ?: emptyMap()
            val activeRate = (rateMap["activeRateToman"] as? Number)?.toLong()?.coerceAtLeast(1L) ?: 82_000L
            val rateSource = RateSource.fromName(rateMap["source"] as? String ?: RateSource.MANUAL.name)
            val autoFetch = rateMap["autoFetchOnStart"] as? Boolean ?: true

            val d = InvoiceTemplate()
            @Suppress("UNCHECKED_CAST")
            val tMap = data["template"] as? Map<String, Any?> ?: emptyMap()
            val template = InvoiceTemplate(
                businessName = tMap["businessName"] as? String ?: d.businessName,
                showBusinessName = tMap["showBusinessName"] as? Boolean ?: d.showBusinessName,
                businessSubtitle = tMap["businessSubtitle"] as? String ?: d.businessSubtitle,
                businessPhone = tMap["businessPhone"] as? String ?: d.businessPhone,
                showBusinessPhone = tMap["showBusinessPhone"] as? Boolean ?: d.showBusinessPhone,
                showPhoneIcon = tMap["showPhoneIcon"] as? Boolean ?: d.showPhoneIcon,
                showSmsIcon = tMap["showSmsIcon"] as? Boolean ?: d.showSmsIcon,
                showWhatsappIcon = tMap["showWhatsappIcon"] as? Boolean ?: d.showWhatsappIcon,
                showTelegramIcon = tMap["showTelegramIcon"] as? Boolean ?: d.showTelegramIcon,
                showInstagram = tMap["showInstagram"] as? Boolean ?: d.showInstagram,
                instagramHandle = tMap["instagramHandle"] as? String ?: d.instagramHandle,
                businessAddress = tMap["businessAddress"] as? String ?: d.businessAddress,
                economicCode = tMap["economicCode"] as? String ?: d.economicCode,
                invoicePrefix = tMap["invoicePrefix"] as? String ?: d.invoicePrefix,
                nextInvoiceNumber = (tMap["nextInvoiceNumber"] as? Number)?.toInt()?.coerceAtLeast(1) ?: d.nextInvoiceNumber,
                footerNote = tMap["footerNote"] as? String ?: d.footerNote,
                defaultPaperSize = PaperSize.fromName(tMap["defaultPaperSize"] as? String ?: d.defaultPaperSize.name),
                accentColorHex = (tMap["accentColorHex"] as? Number)?.toLong() ?: d.accentColorHex,
                headerStyle = HeaderStyle.fromName(tMap["headerStyle"] as? String ?: d.headerStyle.name),
                fontScalePreset = FontScalePreset.fromName(tMap["fontScalePreset"] as? String ?: d.fontScalePreset.name),
                pdfTheme = PdfTheme.fromName(tMap["pdfTheme"] as? String ?: d.pdfTheme.name),
                showUsdPrices = tMap["showUsdPrices"] as? Boolean ?: d.showUsdPrices,
                showUsdRate = tMap["showUsdRate"] as? Boolean ?: d.showUsdRate,
                showDiscountAndTax = tMap["showDiscountAndTax"] as? Boolean ?: d.showDiscountAndTax,
                showItemDescriptions = tMap["showItemDescriptions"] as? Boolean ?: d.showItemDescriptions,
                showSignatureBox = tMap["showSignatureBox"] as? Boolean ?: d.showSignatureBox,
                showTableBorders = tMap["showTableBorders"] as? Boolean ?: d.showTableBorders,
                usePersianDigits = tMap["usePersianDigits"] as? Boolean ?: d.usePersianDigits,
                defaultTaxPercent = (tMap["defaultTaxPercent"] as? Number)?.toDouble()?.coerceIn(0.0, 100.0) ?: d.defaultTaxPercent,
                roundingMode = RoundingMode.fromName(tMap["roundingMode"] as? String ?: d.roundingMode.name)
            )

            @Suppress("UNCHECKED_CAST")
            val rawServices = data["services"] as? List<Map<String, Any?>> ?: emptyList()
            val services = rawServices.mapIndexedNotNull { idx, item ->
                val name = (item["name"] as? String)?.trim().orEmpty()
                val usd = (item["usdPrice"] as? Number)?.toDouble() ?: 0.0
                if (name.isBlank() || usd <= 0.0 || usd.isNaN()) null
                else ServiceEntity(
                    id = 0L,
                    name = name,
                    usdPrice = usd,
                    unit = (item["unit"] as? String)?.ifBlank { "عدد" } ?: "عدد",
                    category = (item["category"] as? String)?.ifBlank { "عمومی" } ?: "عمومی",
                    description = item["description"] as? String ?: "",
                    barcode = item["barcode"] as? String ?: "",
                    isStarred = item["isStarred"] as? Boolean ?: false,
                    invoiceAddCount = (item["invoiceAddCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                    sortOrder = (item["sortOrder"] as? Number)?.toInt() ?: idx,
                    costUsdPrice = (item["costUsdPrice"] as? Number)?.toDouble()?.takeIf { !it.isNaN() && it >= 0.0 } ?: 0.0
                )
            }

            Result.success(
                ParsedBackup(
                    themeMode = themeMode,
                    githubRepoUrl = githubRepoUrl,
                    activeRateToman = activeRate,
                    rateSource = rateSource,
                    autoFetchOnStart = autoFetch,
                    template = template,
                    services = services
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, backupPath)
            Result.failure(e)
        }
    }

    companion object {
        const val LATEST_BACKUP_ID = "latest"
        private const val MAX_BACKUP_SERVICES = 500
        private val LICENSE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{4,128}$")
    }
}
