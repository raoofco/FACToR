package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsStore
import com.example.data.model.AddServiceDraft
import com.example.data.model.AppThemeMode
import com.example.data.model.DraftInvoiceItem
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceTemplate
import com.example.data.model.InvoiceWithItems
import com.example.data.model.PaperSize
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.data.backup.AppBackupManager
import com.example.data.backup.WebDavBackupClient
import com.example.data.backup.WebDavConfig
import com.example.data.cloud.CloudAccountUiState
import com.example.data.cloud.CloudBackupRepository
import com.example.data.cloud.CloudUserSummary
import com.example.data.network.GithubUpdateChecker
import com.example.data.network.SmartServiceEstimator
import com.example.data.network.TgjuRateFetcher
import com.example.data.network.TgjuResult
import com.example.data.network.UpdateCheckResult
import com.example.data.repository.AppRepository
import com.example.util.Formatters
import com.example.util.PersianDateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

enum class AppTab(val label: String) {
    HOME("نرخ و آیتم‌ها"),
    SERVICES("آیتم‌ها"),
    INVOICES("فاکتور"),
    TEMPLATE("قالب")
}

data class SnackbarEvent(
    val message: String,
    val actionLabel: String? = null,
    val isUndo: Boolean = false,
    val onAction: (() -> Unit)? = null
)

data class InvoiceDraftState(
    val editingInvoiceId: Long? = null,
    val invoiceNumberOverride: String? = null,
    val useCustomDate: Boolean = false,
    val customJalaliDate: String = PersianDateUtils.todayJalali(usePersianDigits = false),
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val paperSize: PaperSize = PaperSize.A4,
    val discountPercent: Double = 0.0,
    val discountFixedToman: Long = 0L,
    val noLossDiscount: Boolean = false,
    val taxPercent: Double = 0.0,
    val useCustomTax: Boolean = false,
    val notes: String = "",
    val showProfitInInvoice: Boolean = false,
    val items: List<DraftInvoiceItem> = emptyList()
)

data class ComputedDraftTotals(
    val items: List<InvoiceItemEntity>,
    val originalSubtotalToman: Long,
    val subtotalToman: Long,
    val noLossMarkupToman: Long,
    val discountAmountToman: Long,
    val effectiveDiscountPercent: Double,
    val taxAmountToman: Long,
    val totalToman: Long,
    val effectiveTaxPercent: Double,
    val profitToman: Long = 0L,
    val hasAnyCostPrice: Boolean = false
)

enum class ExportFormat(val label: String) {
    PDF("PDF"),
    IMAGE("تصویر JPG")
}

data class PreviewTarget(
    val invoice: InvoiceEntity,
    val items: List<InvoiceItemEntity>,
    val paperSize: PaperSize,
    val isDraft: Boolean,
    val isSample: Boolean = false,
    val showUsdOverride: Boolean? = null,
    val exportFormat: ExportFormat = ExportFormat.PDF
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val repository = AppRepository(
        serviceDao = database.serviceDao(),
        invoiceDao = database.invoiceDao(),
        settingsStore = settingsStore,
        tgjuFetcher = TgjuRateFetcher()
    )

    private val _isRefreshing = MutableStateFlow(false)
    private val _lastError = MutableStateFlow<String?>(null)

    val rateState: StateFlow<RateState> = combine(
        repository.rateState,
        _isRefreshing,
        _lastError
    ) { persisted, refreshing, err ->
        persisted.copy(isRefreshing = refreshing, lastError = err)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RateState()
    )

    val services: StateFlow<List<ServiceEntity>> = repository.services.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val updateChecker = GithubUpdateChecker()
    private val webDavClient = WebDavBackupClient()
    private val cloudRepo by lazy { CloudBackupRepository(application) }
    val serviceEstimator = SmartServiceEstimator()

    private val _appThemeMode = MutableStateFlow(AppThemeMode.REACT)
    val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

    private val _appAccentPreset = MutableStateFlow<com.example.data.model.AppAccentPreset?>(
        com.example.data.model.AppAccentPreset.YOUTUBE_RED
    )
    val appAccentPreset: StateFlow<com.example.data.model.AppAccentPreset?> = _appAccentPreset.asStateFlow()

    private val _livePreviewAccent = MutableStateFlow<com.example.data.model.AppAccentPreset?>(null)
    val livePreviewAccent: StateFlow<com.example.data.model.AppAccentPreset?> = _livePreviewAccent.asStateFlow()

    private val _githubRepoUrl = MutableStateFlow(AppBackupManager.DEFAULT_GITHUB_REPO)
    val githubRepoUrl: StateFlow<String> = _githubRepoUrl.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val _cloudState = MutableStateFlow(CloudAccountUiState())
    val cloudState: StateFlow<CloudAccountUiState> = _cloudState.asStateFlow()

    private var profileJob: Job? = null
    private var authListener: FirebaseAuth.AuthStateListener? = null

    private val _template = MutableStateFlow(InvoiceTemplate())
    val template: StateFlow<InvoiceTemplate> = _template.asStateFlow()

    private val _templateResetVersion = MutableStateFlow(0)
    val templateResetVersion: StateFlow<Int> = _templateResetVersion.asStateFlow()

    private var saveTemplateJob: Job? = null

    val invoices: StateFlow<List<InvoiceWithItems>> = repository.invoices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _draft = MutableStateFlow(InvoiceDraftState())
    val draft: StateFlow<InvoiceDraftState> = _draft.asStateFlow()

    private val _previewTarget = MutableStateFlow<PreviewTarget?>(null)
    val previewTarget: StateFlow<PreviewTarget?> = _previewTarget.asStateFlow()

    private val _pendingExportTarget = MutableStateFlow<PreviewTarget?>(null)
    val pendingExportTarget: StateFlow<PreviewTarget?> = _pendingExportTarget.asStateFlow()

    val plusSpinAnimationEnabled: StateFlow<Boolean> = settingsStore.plusSpinAnimationFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val swipeDismissToastEnabled: StateFlow<Boolean> = settingsStore.swipeDismissToastFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val bottomBarStyle: StateFlow<com.example.data.local.BottomBarStyle> = settingsStore.bottomBarStyleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.example.data.local.BottomBarStyle.SMILE)

    val bottomBarFloating: StateFlow<Boolean> = settingsStore.bottomBarFloatingFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val triangularBottomBar: StateFlow<Boolean> = settingsStore.triangularBottomBarFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val liquidGlassMagnifier: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    val splashScreenEnabled: StateFlow<Boolean> = settingsStore.splashScreenEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val appFontFamily: StateFlow<com.example.data.model.AppFontFamily> = settingsStore.appFontFamilyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.example.data.model.AppFontFamily.VAZIRMATN)

    private val _livePreviewFont = MutableStateFlow<com.example.data.model.AppFontFamily?>(null)
    val livePreviewFont: StateFlow<com.example.data.model.AppFontFamily?> = _livePreviewFont.asStateFlow()

    val appFontSizePreset: StateFlow<com.example.data.model.AppFontSizePreset> = settingsStore.appFontSizePresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.example.data.model.AppFontSizePreset.NORMAL)

    val appFontBold: StateFlow<Boolean> = settingsStore.appFontBoldFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _startupSplashAllowed = MutableStateFlow(true)
    val startupSplashAllowed: StateFlow<Boolean> = _startupSplashAllowed.asStateFlow()

    private val _addServiceDraft = MutableStateFlow(AddServiceDraft())
    val addServiceDraft: StateFlow<AddServiceDraft> = _addServiceDraft.asStateFlow()

    val customCategories: StateFlow<List<String>> = settingsStore.customCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _snackbar = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<SnackbarEvent> = _snackbar.asSharedFlow()

    private var nextDraftLocalId = 1L

    private fun emitMessage(message: String) {
        _snackbar.tryEmit(SnackbarEvent(message = message))
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            // Single DataStore read cuts cold-start IO contention dramatically
            val snap = settingsStore.readStartupSnapshot()
            _startupSplashAllowed.value = snap.splashScreenEnabled
            _appThemeMode.value = snap.themeMode
            _appAccentPreset.value = snap.accentPreset
            _githubRepoUrl.value = snap.githubRepoUrl
            _template.value = snap.template
            _templateResetVersion.update { it + 1 }
            _draft.update {
                it.copy(
                    paperSize = snap.template.defaultPaperSize,
                    taxPercent = snap.template.defaultTaxPercent
                )
            }
            _cloudState.update {
                it.copy(
                    webDavUrl = snap.webDavUrl,
                    webDavUsername = snap.webDavUsername,
                    saveWebDavPassword = snap.saveWebDavPassword,
                    webDavPassword = snap.webDavPassword,
                    donateUrl = snap.donateUrl
                )
            }

            // Defer Room seeding check, Firebase Auth listener, and live rate fetch past first frames
            delay(360L)
            repository.upgradeDefaultServicesIfNeeded(snap.rateState.activeRateToman)
            setupAuthObserver()
            if (snap.rateState.autoFetchOnStart) {
                refreshRateFromTgju(silentOnError = true)
            }
        }
    }

    private fun setupAuthObserver() {
        runCatching {
            val auth = Firebase.auth
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                if (user != null) {
                    val summary = CloudUserSummary(
                        uid = user.uid,
                        displayName = user.displayName ?: "کاربر FACToR",
                        email = user.email,
                        photoUrl = user.photoUrl?.toString()
                    )
                    _cloudState.update { it.copy(user = summary, errorMessage = null) }
                    startProfileObservation(user.uid)
                } else {
                    profileJob?.cancel()
                    profileJob = null
                    _cloudState.update { it.copy(user = null, profile = null, isCloudBusy = false) }
                }
            }
            authListener = listener
            auth.addAuthStateListener(listener)
        }
    }

    private fun startProfileObservation(uid: String) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            cloudRepo.ensureUserProfile()
            try {
                cloudRepo.observeProfile(uid).collect { profile ->
                    _cloudState.update { it.copy(profile = profile) }
                }
            } catch (e: CancellationException) {
                val fsErr = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null) throw e
                _cloudState.update { it.copy(errorMessage = "خطا در دریافت وضعیت حساب آنلاین") }
            } catch (e: Exception) {
                _cloudState.update { it.copy(errorMessage = "خطا در ارتباط با حساب ابری") }
            }
        }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        _appThemeMode.value = mode
        viewModelScope.launch {
            repository.saveAppThemeMode(mode)
        }
    }

    fun setLivePreviewAccent(preset: com.example.data.model.AppAccentPreset?) {
        _livePreviewAccent.value = preset
    }

    fun commitAppAccentPreset(preset: com.example.data.model.AppAccentPreset) {
        _livePreviewAccent.value = null
        _appAccentPreset.value = preset
        viewModelScope.launch {
            settingsStore.saveAppAccentPreset(preset)
        }
    }

    fun setSplashScreenEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setSplashScreenEnabled(enabled)
        }
    }

    fun setLivePreviewFont(font: com.example.data.model.AppFontFamily?) {
        _livePreviewFont.value = font
    }

    fun commitAppFontFamily(font: com.example.data.model.AppFontFamily) {
        _livePreviewFont.value = null
        viewModelScope.launch {
            settingsStore.saveAppFontFamily(font)
        }
    }

    fun setAppFontSizePreset(preset: com.example.data.model.AppFontSizePreset) {
        viewModelScope.launch {
            settingsStore.saveAppFontSizePreset(preset)
        }
    }

    fun setAppFontBold(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.saveAppFontBold(enabled)
        }
    }

    fun cycleAppThemeMode() {
        val entries = AppThemeMode.entries
        val next = entries[(entries.indexOf(_appThemeMode.value) + 1) % entries.size]
        setAppThemeMode(next)
    }

    override fun onCleared() {
        saveTemplateJob?.cancel()
        profileJob?.cancel()
        authListener?.let { listener ->
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
        }
        super.onCleared()
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun refreshRateFromTgju(silentOnError: Boolean = false) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastError.value = null
            when (val res = repository.refreshFromTgju()) {
                is TgjuResult.Success -> {
                    if (!silentOnError) {
                        val useFa = template.value.usePersianDigits
                        emitMessage(
                            "نرخ دلار بروزرسانی شد: ${Formatters.formatToman(res.quote.rateToman, useFa, withUnit = true)}"
                        )
                    }
                }
                is TgjuResult.Error -> {
                    _lastError.value = res.message
                    if (!silentOnError) {
                        emitMessage(res.message)
                    }
                }
            }
            _isRefreshing.value = false
        }
    }

    fun setManualRate(rateToman: Long) {
        if (rateToman <= 0L) return
        viewModelScope.launch {
            repository.setManualRate(rateToman)
            _lastError.value = null
            val useFa = template.value.usePersianDigits
            emitMessage("نرخ دستی ثبت شد: ${Formatters.formatToman(rateToman, useFa, withUnit = true)}")
        }
    }

    fun switchToTgjuSource() {
        val current = rateState.value
        if (current.tgjuLastRateToman != null && current.tgjuLastRateToman > 0L) {
            viewModelScope.launch {
                repository.useLastTgjuRate()
            }
        } else {
            refreshRateFromTgju()
        }
    }

    fun setAutoFetchOnStart(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoFetchOnStart(enabled)
        }
    }

    fun clearRateError() {
        _lastError.value = null
    }

    // ===== Services CRUD =====
    fun saveService(service: ServiceEntity) {
        viewModelScope.launch {
            repository.saveService(service)
            emitMessage(if (service.id == 0L) "آیتم جدید اضافه شد" else "آیتم ویرایش شد")
        }
    }

    fun deleteService(service: ServiceEntity) {
        viewModelScope.launch {
            repository.deleteService(service)
            emitMessage("«${service.name}» حذف شد")
        }
    }

    fun duplicateService(service: ServiceEntity) {
        viewModelScope.launch {
            val copy = service.copy(
                id = 0L,
                name = "${service.name} (کپی)",
                barcode = "",
                isStarred = false,
                invoiceAddCount = 0,
                createdAt = System.currentTimeMillis()
            )
            repository.saveService(copy)
            emitMessage("کپی از «${service.name}» ساخته شد")
        }
    }

    fun toggleServiceStar(service: ServiceEntity) {
        viewModelScope.launch {
            val next = !service.isStarred
            repository.setServiceStarred(service.id, next)
            emitMessage(if (next) "«${service.name}» ستاره‌دار شد" else "ستاره «${service.name}» برداشته شد")
        }
    }

    fun updateAddServiceDraft(draft: AddServiceDraft) {
        _addServiceDraft.value = draft
    }

    fun clearAddServiceDraft() {
        _addServiceDraft.value = AddServiceDraft()
    }

    fun setPlusSpinAnimationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setPlusSpinAnimationEnabled(enabled)
        }
    }

    fun setSwipeDismissToastEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setSwipeDismissToastEnabled(enabled)
        }
    }

    fun setBottomBarStyle(style: com.example.data.local.BottomBarStyle) {
        viewModelScope.launch {
            settingsStore.setBottomBarStyle(style)
        }
    }

    fun setBottomBarFloating(floating: Boolean) {
        viewModelScope.launch {
            settingsStore.setBottomBarFloating(floating)
        }
    }

    fun setTriangularBottomBar(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setTriangularBottomBar(enabled)
        }
    }

    fun setLiquidGlassMagnifier(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLiquidGlassMagnifier(enabled)
        }
    }

    fun addCategory(name: String) {
        val clean = name.trim()
        if (clean.isBlank() || clean == "همه") return
        viewModelScope.launch {
            val current = settingsStore.customCategoriesFlow.first()
            if (clean !in current) {
                settingsStore.saveCustomCategories(current + clean)
            }
            emitMessage("دسته‌بندی «$clean» اضافه شد")
        }
    }

    fun renameCategory(oldName: String, newName: String) {
        val cleanOld = oldName.trim()
        val cleanNew = newName.trim()
        if (cleanOld.isBlank() || cleanNew.isBlank() || cleanOld == cleanNew || cleanNew == "همه") return
        viewModelScope.launch {
            repository.renameCategory(cleanOld, cleanNew)
            val current = settingsStore.customCategoriesFlow.first()
            val updated = current.map { if (it == cleanOld) cleanNew else it }
            settingsStore.saveCustomCategories(if (cleanNew in updated) updated else updated + cleanNew)
            emitMessage("دسته‌بندی «$cleanOld» به «$cleanNew» تغییر کرد")
        }
    }

    fun deleteCategory(name: String) {
        val clean = name.trim()
        if (clean.isBlank() || clean == "همه" || clean == "سایر") return
        viewModelScope.launch {
            repository.renameCategory(clean, "سایر")
            val current = settingsStore.customCategoriesFlow.first()
            settingsStore.saveCustomCategories(current.filterNot { it == clean })
            emitMessage("دسته‌بندی «$clean» حذف شد")
        }
    }

    // ===== Template (optimistic in-memory + debounced DataStore flush) =====
    fun updateTemplate(transform: (InvoiceTemplate) -> InvoiceTemplate) {
        val updated = transform(_template.value)
        _template.value = updated
        saveTemplateJob?.cancel()
        saveTemplateJob = viewModelScope.launch {
            delay(280L)
            repository.saveTemplate(updated)
        }
    }

    fun resetTemplateToDefaults() {
        saveTemplateJob?.cancel()
        val defaults = InvoiceTemplate()
        _template.value = defaults
        _appThemeMode.value = AppThemeMode.REACT
        _appAccentPreset.value = com.example.data.model.AppAccentPreset.YOUTUBE_RED
        _githubRepoUrl.value = AppBackupManager.DEFAULT_GITHUB_REPO
        _templateResetVersion.update { it + 1 }
        viewModelScope.launch {
            repository.resetAllDefaultsToInitialState()
            emitMessage("حواست باشه من خطری ام")
        }
    }

    // ===== GitHub Repo & Update Check =====
    fun saveGithubRepoUrl(url: String) {
        val clean = url.trim().ifBlank { AppBackupManager.DEFAULT_GITHUB_REPO }
        _githubRepoUrl.value = clean
        viewModelScope.launch {
            repository.saveGithubRepoUrl(clean)
        }
    }

    fun checkForGithubUpdate(currentVersionName: String) {
        if (_updateState.value is UpdateCheckResult.Checking) return
        viewModelScope.launch {
            _updateState.value = UpdateCheckResult.Checking
            _updateState.value = updateChecker.checkLatestRelease(
                repoUrlOrSlug = _githubRepoUrl.value,
                currentVersionName = currentVersionName
            )
        }
    }

    // ===== Backup Export / Import =====
    fun buildBackupJson(): String {
        return AppBackupManager.exportJson(
            services = services.value,
            template = _template.value,
            themeMode = _appThemeMode.value,
            rateState = rateState.value,
            githubRepoUrl = _githubRepoUrl.value
        )
    }

    fun importBackupJson(rawJson: String) {
        val parsed = AppBackupManager.importJson(rawJson)
        if (parsed == null) {
            emitMessage("فایل پشتیبان معتبر نیست")
            return
        }
        saveTemplateJob?.cancel()
        _appThemeMode.value = parsed.themeMode
        _githubRepoUrl.value = parsed.githubRepoUrl
        _template.value = parsed.template
        _templateResetVersion.update { it + 1 }
        viewModelScope.launch {
            repository.applyImportedBackup(parsed)
            emitMessage(
                "پشتیبان بازیابی شد (${Formatters.formatNumber(parsed.services.size, parsed.template.usePersianDigits)} آیتم و تمام تنظیمات)"
            )
        }
    }

    // ===== Online Account, Supporter License, Cloud Backup & WebDAV =====
    fun setAuthBusy(busy: Boolean) {
        _cloudState.update { it.copy(isAuthBusy = busy, errorMessage = if (busy) null else it.errorMessage) }
    }

    fun setCloudError(message: String) {
        _cloudState.update { it.copy(errorMessage = message, statusMessage = null) }
    }

    fun onAuthSignedIn() {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return
        _cloudState.update {
            it.copy(
                user = CloudUserSummary(
                    uid = user.uid,
                    displayName = user.displayName ?: "کاربر FACToR",
                    email = user.email,
                    photoUrl = user.photoUrl?.toString()
                ),
                statusMessage = "با موفقیت وارد حساب Google شدید",
                errorMessage = null
            )
        }
        startProfileObservation(user.uid)
    }

    fun prepareForSignOut() {
        profileJob?.cancel()
        profileJob = null
    }

    fun onAuthSignedOut() {
        _cloudState.update {
            it.copy(
                user = null,
                profile = null,
                isCloudBusy = false,
                statusMessage = "از حساب خارج شدید",
                errorMessage = null
            )
        }
    }

    fun saveDonateUrl(url: String) {
        val clean = url.trim().ifBlank { CloudAccountUiState.DEFAULT_DONATE_URL }
        _cloudState.update { it.copy(donateUrl = clean) }
        viewModelScope.launch {
            settingsStore.saveDonateUrl(clean)
        }
    }

    fun redeemSupporterLicense(code: String) {
        if (_cloudState.value.user == null) {
            setCloudError("ابتدا با حساب Google وارد شوید تا کد به حساب شما متصل شود")
            return
        }
        if (_cloudState.value.isCloudBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isCloudBusy = true, errorMessage = null, statusMessage = null) }
            val result = cloudRepo.redeemLicenseCode(code)
            result.onSuccess {
                _cloudState.update {
                    it.copy(
                        isCloudBusy = false,
                        statusMessage = "کد حامی با موفقیت فعال شد! سپاس از حمایت شما",
                        errorMessage = null
                    )
                }
                emitMessage("اشتراک حامی با موفقیت فعال شد")
            }.onFailure { err ->
                _cloudState.update {
                    it.copy(
                        isCloudBusy = false,
                        errorMessage = err.message ?: "اعتبارسنجی کد لایسنس ناموفق بود"
                    )
                }
            }
        }
    }

    fun uploadCloudBackup() {
        if (_cloudState.value.user == null) {
            setCloudError("ابتدا با حساب Google وارد شوید")
            return
        }
        if (_cloudState.value.isCloudBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isCloudBusy = true, errorMessage = null, statusMessage = null) }
            val res = cloudRepo.uploadLatestBackup(
                services = services.value,
                template = _template.value,
                themeMode = _appThemeMode.value,
                rateState = rateState.value,
                githubRepoUrl = _githubRepoUrl.value
            )
            res.onSuccess { count ->
                val msg = "بکاپ ابری ذخیره شد (${Formatters.formatNumber(count, template.value.usePersianDigits)} آیتم)"
                _cloudState.update { it.copy(isCloudBusy = false, statusMessage = msg, errorMessage = null) }
                emitMessage(msg)
            }.onFailure { err ->
                _cloudState.update {
                    it.copy(isCloudBusy = false, errorMessage = err.message ?: "ارسال بکاپ ابری ناموفق بود")
                }
            }
        }
    }

    fun restoreCloudBackup() {
        if (_cloudState.value.user == null) {
            setCloudError("ابتدا با حساب Google وارد شوید")
            return
        }
        if (_cloudState.value.isCloudBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isCloudBusy = true, errorMessage = null, statusMessage = null) }
            val res = cloudRepo.downloadLatestBackup()
            res.onSuccess { parsed ->
                saveTemplateJob?.cancel()
                _appThemeMode.value = parsed.themeMode
                _githubRepoUrl.value = parsed.githubRepoUrl
                _template.value = parsed.template
                _templateResetVersion.update { it + 1 }
                repository.applyImportedBackup(parsed)
                val msg = "بکاپ ابری بازیابی شد (${Formatters.formatNumber(parsed.services.size, parsed.template.usePersianDigits)} آیتم)"
                _cloudState.update { it.copy(isCloudBusy = false, statusMessage = msg, errorMessage = null) }
                emitMessage(msg)
            }.onFailure { err ->
                _cloudState.update {
                    it.copy(isCloudBusy = false, errorMessage = err.message ?: "بازیابی بکاپ ابری ناموفق بود")
                }
            }
        }
    }

    fun saveWebDavConfig(url: String, username: String, password: String, savePassword: Boolean) {
        _cloudState.update {
            it.copy(
                webDavUrl = url.trim(),
                webDavUsername = username.trim(),
                webDavPassword = password,
                saveWebDavPassword = savePassword
            )
        }
        viewModelScope.launch {
            settingsStore.saveWebDavConfig(url, username, password, savePassword)
        }
    }

    fun testWebDavConnection(url: String, username: String, password: String) {
        if (_cloudState.value.isWebDavBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isWebDavBusy = true, errorMessage = null, statusMessage = null) }
            val res = webDavClient.testConnection(WebDavConfig(url, username, password))
            res.onSuccess { msg ->
                _cloudState.update { it.copy(isWebDavBusy = false, statusMessage = msg) }
            }.onFailure { err ->
                _cloudState.update { it.copy(isWebDavBusy = false, errorMessage = err.message ?: "خطا در اتصال WebDAV") }
            }
        }
    }

    fun uploadWebDavBackup(url: String, username: String, password: String) {
        if (_cloudState.value.isWebDavBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isWebDavBusy = true, errorMessage = null, statusMessage = null) }
            val json = buildBackupJson()
            val res = webDavClient.uploadBackup(WebDavConfig(url, username, password), json)
            res.onSuccess { msg ->
                _cloudState.update { it.copy(isWebDavBusy = false, statusMessage = msg) }
                emitMessage(msg)
            }.onFailure { err ->
                _cloudState.update { it.copy(isWebDavBusy = false, errorMessage = err.message ?: "خطا در آپلود WebDAV") }
            }
        }
    }

    fun restoreWebDavBackup(url: String, username: String, password: String) {
        if (_cloudState.value.isWebDavBusy) return
        viewModelScope.launch {
            _cloudState.update { it.copy(isWebDavBusy = true, errorMessage = null, statusMessage = null) }
            val res = webDavClient.downloadBackup(WebDavConfig(url, username, password))
            res.onSuccess { rawJson ->
                importBackupJson(rawJson)
                _cloudState.update {
                    it.copy(isWebDavBusy = false, statusMessage = "بکاپ WebDAV دریافت و بازیابی شد")
                }
            }.onFailure { err ->
                _cloudState.update { it.copy(isWebDavBusy = false, errorMessage = err.message ?: "خطا در دانلود از WebDAV") }
            }
        }
    }

    // ===== Draft Invoice Builder =====
    fun addServiceToDraft(service: ServiceEntity, navigateToast: Boolean = true) {
        var addedLocalId = -1L
        var prevQty = 0
        _draft.update { d ->
            val existing = d.items.firstOrNull { it.serviceId == service.id }
            val updatedItems = if (existing != null) {
                addedLocalId = existing.localId
                prevQty = existing.quantity
                d.items.map {
                    if (it.localId == existing.localId) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                val newId = nextDraftLocalId++
                addedLocalId = newId
                prevQty = 0
                d.items + DraftInvoiceItem(
                    localId = newId,
                    serviceId = service.id,
                    title = service.name,
                    description = service.description,
                    unit = service.unit,
                    usdUnitPrice = service.usdPrice,
                    quantity = 1,
                    costUsdUnitPrice = service.costUsdPrice
                )
            }
            d.copy(items = updatedItems)
        }
        if (service.id > 0L) {
            viewModelScope.launch {
                repository.incrementServiceInvoiceCount(service.id)
            }
        }
        if (navigateToast && addedLocalId != -1L) {
            val capturedLocalId = addedLocalId
            val capturedPrevQty = prevQty
            val capturedServiceId = service.id
            _snackbar.tryEmit(
                SnackbarEvent(
                    message = "«${service.name}» به فاکتور اضافه شد",
                    actionLabel = "برگردون",
                    isUndo = true,
                    onAction = {
                        undoAddService(capturedLocalId, capturedPrevQty, capturedServiceId)
                    }
                )
            )
        }
    }

    fun addServiceByBarcode(rawCode: String, onResult: (found: Boolean, message: String) -> Unit) {
        val clean = rawCode.trim()
        if (clean.isEmpty()) {
            onResult(false, "کد بارکد نامعتبر است")
            return
        }
        viewModelScope.launch {
            val latin = Formatters.toLatinDigits(clean)
            val found = repository.findServiceByBarcode(clean)
                ?: if (latin != clean) repository.findServiceByBarcode(latin) else null
            if (found != null) {
                addServiceToDraft(found, navigateToast = false)
                onResult(true, "«${found.name}» به فاکتور اضافه شد")
            } else {
                onResult(false, "آیتم موجود نیست")
            }
        }
    }

    private fun undoAddService(localId: Long, previousQuantity: Int, serviceId: Long = 0L) {
        _draft.update { d ->
            if (previousQuantity <= 0) {
                d.copy(items = d.items.filterNot { it.localId == localId })
            } else {
                d.copy(items = d.items.map {
                    if (it.localId == localId) it.copy(quantity = previousQuantity) else it
                })
            }
        }
        if (serviceId > 0L) {
            viewModelScope.launch {
                repository.decrementServiceInvoiceCount(serviceId)
            }
        }
    }

    fun addCustomItemToDraft(
        title: String,
        description: String,
        unit: String,
        usdUnitPrice: Double,
        customTomanUnitPrice: Long?,
        quantity: Int,
        costUsdUnitPrice: Double = 0.0
    ) {
        _draft.update { d ->
            d.copy(
                items = d.items + DraftInvoiceItem(
                    localId = nextDraftLocalId++,
                    title = title.trim(),
                    description = description.trim(),
                    unit = unit.trim().ifBlank { "عدد" },
                    usdUnitPrice = usdUnitPrice,
                    customTomanUnitPrice = customTomanUnitPrice,
                    quantity = quantity.coerceAtLeast(1),
                    costUsdUnitPrice = costUsdUnitPrice
                )
            )
        }
    }

    fun updateDraftItemQuantity(localId: Long, quantity: Int) {
        _draft.update { d ->
            if (quantity <= 0) {
                d.copy(items = d.items.filterNot { it.localId == localId })
            } else {
                d.copy(items = d.items.map { if (it.localId == localId) it.copy(quantity = quantity) else it })
            }
        }
    }

    fun updateDraftItemPricing(localId: Long, usdPrice: Double, customToman: Long?) {
        _draft.update { d ->
            d.copy(
                items = d.items.map {
                    if (it.localId == localId) it.copy(usdUnitPrice = usdPrice, customTomanUnitPrice = customToman)
                    else it
                }
            )
        }
    }

    fun removeDraftItem(localId: Long) {
        _draft.update { d -> d.copy(items = d.items.filterNot { it.localId == localId }) }
    }

    fun updateDraftMeta(transform: (InvoiceDraftState) -> InvoiceDraftState) {
        _draft.update(transform)
    }

    fun clearDraft() {
        val tpl = template.value
        _draft.value = InvoiceDraftState(
            paperSize = tpl.defaultPaperSize,
            taxPercent = tpl.defaultTaxPercent
        )
    }

    fun computeDraftTotals(
        draftState: InvoiceDraftState = _draft.value,
        rateToman: Long = rateState.value.activeRateToman,
        tpl: InvoiceTemplate = template.value
    ): ComputedDraftTotals {
        var originalSubtotal = 0L
        var costedOriginalSubtotal = 0L
        var grossProfitToman = 0L
        var hasAnyCostPrice = false
        val convertedItems = draftState.items.map { item ->
            val rawUnitToman = item.customTomanUnitPrice ?: Formatters.convertUsdToToman(
                usd = item.usdUnitPrice,
                usdRateToman = rateToman,
                rounding = tpl.roundingMode
            )
            val qty = item.quantity.toLong()
            originalSubtotal += rawUnitToman * qty
            if (item.costUsdUnitPrice > 0.0) {
                val unitCostToman = Formatters.convertUsdToToman(
                    usd = item.costUsdUnitPrice,
                    usdRateToman = rateToman,
                    rounding = tpl.roundingMode
                )
                grossProfitToman += (rawUnitToman - unitCostToman) * qty
                costedOriginalSubtotal += rawUnitToman * qty
                hasAnyCostPrice = true
            }
            val displayedUnitToman = if (draftState.noLossDiscount) {
                Formatters.ceilToNoLoss50(rawUnitToman)
            } else {
                rawUnitToman
            }
            val lineTotal = displayedUnitToman * qty
            InvoiceItemEntity(
                invoiceId = 0L,
                title = item.title,
                description = item.description,
                unit = item.unit,
                usdUnitPrice = item.usdUnitPrice,
                tomanUnitPrice = displayedUnitToman,
                quantity = item.quantity,
                lineTotalToman = lineTotal,
                costUsdUnitPrice = item.costUsdUnitPrice
            )
        }
        val subtotal = convertedItems.sumOf { it.lineTotalToman }
        val noLossMarkup = (subtotal - originalSubtotal).coerceAtLeast(0L)
        val extraPercentDisc = ((originalSubtotal * draftState.discountPercent) / 100.0).roundToLong()
        val effTax = if (draftState.useCustomTax) draftState.taxPercent else tpl.defaultTaxPercent
        val taxAmount = ((subtotal * effTax) / 100.0).roundToLong().coerceAtLeast(0L)
        val totalBeforeDiscount = subtotal + taxAmount
        // Both no-loss markup discount and extra percentage discount are subtracted AFTER tax.
        val discountAmount = (noLossMarkup + extraPercentDisc).coerceIn(0L, totalBeforeDiscount)
        val effDiscountPercent = if (totalBeforeDiscount > 0L && discountAmount > 0L) {
            (discountAmount.toDouble() * 100.0) / totalBeforeDiscount.toDouble()
        } else 0.0
        // Final payable total always rounds UP to the nearest 10,000 Toman
        val total = Formatters.ceilTo10k((totalBeforeDiscount - discountAmount).coerceAtLeast(0L))
        // Profit tracks only items with a cost price set, minus their proportional extra discount
        val costedExtraDisc = if (hasAnyCostPrice && draftState.discountPercent > 0.0) {
            ((costedOriginalSubtotal * draftState.discountPercent) / 100.0).roundToLong()
        } else 0L
        val netProfitToman = grossProfitToman - costedExtraDisc
        return ComputedDraftTotals(
            items = convertedItems,
            originalSubtotalToman = originalSubtotal,
            subtotalToman = subtotal,
            noLossMarkupToman = noLossMarkup,
            discountAmountToman = discountAmount,
            effectiveDiscountPercent = effDiscountPercent,
            taxAmountToman = taxAmount,
            totalToman = total,
            effectiveTaxPercent = effTax,
            profitToman = netProfitToman,
            hasAnyCostPrice = hasAnyCostPrice
        )
    }

    fun saveBusinessLogoFromUri(uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val ctx = getApplication<Application>()
                val rawBytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("امکان خواندن تصویر لوگو وجود ندارد")
                val boundsOpts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
                var sample = 1
                while (boundsOpts.outWidth / sample > 512 || boundsOpts.outHeight / sample > 512) {
                    sample *= 2
                }
                val decodeOpts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: error("فرمت تصویر لوگو پشتیبانی نمی‌شود")
                val maxDim = maxOf(decoded.width, decoded.height)
                val finalBmp = if (maxDim > 384) {
                    val ratio = 384f / maxDim.toFloat()
                    android.graphics.Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * ratio).toInt().coerceAtLeast(1),
                        (decoded.height * ratio).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    decoded
                }
                val logoFile = java.io.File(ctx.filesDir, "business_logo.png")
                java.io.FileOutputStream(logoFile).use { out ->
                    finalBmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 92, out)
                }
                if (finalBmp !== decoded && !finalBmp.isRecycled) finalBmp.recycle()
                if (!decoded.isRecycled) decoded.recycle()
                logoFile.absolutePath
            }.onSuccess { path ->
                updateTemplate { it.copy(businessLogoPath = path, showBusinessLogo = true) }
                emitMessage("لوگوی فروشگاه ذخیره شد")
            }.onFailure { err ->
                emitMessage(err.message ?: "خطا در ذخیره لوگو")
            }
        }
    }

    fun clearBusinessLogo() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            runCatching {
                java.io.File(ctx.filesDir, "business_logo.png").delete()
            }
            updateTemplate { it.copy(businessLogoPath = "", showBusinessLogo = false) }
            emitMessage("لوگوی فروشگاه حذف شد")
        }
    }

    fun openDraftPreview() {
        val d = _draft.value
        if (d.items.isEmpty()) {
            emitMessage("ابتدا حداقل یک آیتم به فاکتور اضافه کنید")
            return
        }
        val tpl = template.value
        val rate = rateState.value
        val computed = computeDraftTotals(d, rate.activeRateToman, tpl)
        val invNum = d.invoiceNumberOverride ?: "${tpl.invoicePrefix}${tpl.nextInvoiceNumber}"
        val chosenDate = if (d.useCustomDate && d.customJalaliDate.isNotBlank()) {
            Formatters.toLatinDigits(d.customJalaliDate.trim())
        } else {
            PersianDateUtils.todayJalali(usePersianDigits = false)
        }
        val entity = InvoiceEntity(
            id = d.editingInvoiceId ?: 0L,
            invoiceNumber = invNum,
            customerName = d.customerName.trim(),
            customerPhone = d.customerPhone.trim(),
            customerAddress = d.customerAddress.trim(),
            jalaliDate = chosenDate,
            usdRateToman = rate.activeRateToman,
            rateSource = if (rate.source == RateSource.TGJU) "TGJU" else "دستی",
            paperSize = d.paperSize.name,
            discountPercent = computed.effectiveDiscountPercent,
            discountFixedToman = 0L,
            taxPercent = computed.effectiveTaxPercent,
            subtotalToman = computed.subtotalToman,
            discountAmountToman = computed.discountAmountToman,
            taxAmountToman = computed.taxAmountToman,
            totalToman = computed.totalToman,
            notes = d.notes.trim(),
            showProfitInInvoice = d.showProfitInInvoice,
            profitToman = computed.profitToman
        )
        _pendingExportTarget.value = PreviewTarget(
            invoice = entity,
            items = computed.items,
            paperSize = d.paperSize,
            isDraft = true
        )
    }

    fun savePreviewTargetToHistory() {
        val target = _previewTarget.value ?: return
        if (!target.isDraft || target.isSample) return
        viewModelScope.launch {
            val isNew = target.invoice.id == 0L
            saveTemplateJob?.cancel()
            repository.saveTemplate(_template.value)
            val savedId = repository.saveInvoice(
                invoice = target.invoice.copy(paperSize = target.paperSize.name),
                items = target.items,
                incrementCounter = isNew
            )
            if (isNew) {
                _template.update { it.copy(nextInvoiceNumber = it.nextInvoiceNumber + 1) }
                _templateResetVersion.update { it + 1 }
            }
            _previewTarget.value = target.copy(
                invoice = target.invoice.copy(id = savedId, paperSize = target.paperSize.name),
                isDraft = false
            )
            clearDraft()
            emitMessage("فاکتور با موفقیت در تاریخچه ذخیره شد")
        }
    }

    fun openHistoryInvoicePreview(record: InvoiceWithItems) {
        _pendingExportTarget.value = PreviewTarget(
            invoice = record.invoice,
            items = record.items,
            paperSize = PaperSize.fromName(record.invoice.paperSize),
            isDraft = false
        )
    }

    fun openSampleTemplatePreview() {
        val tpl = template.value
        val rate = rateState.value.activeRateToman
        val sampleItems = listOf(
            InvoiceItemEntity(
                invoiceId = 0L,
                title = "طراحی رابط کاربری اپلیکیشن",
                description = "طراحی مدرن و واکنش‌گرا",
                unit = "صفحه",
                usdUnitPrice = 35.0,
                tomanUnitPrice = Formatters.convertUsdToToman(35.0, rate, tpl.roundingMode),
                quantity = 2,
                lineTotalToman = Formatters.convertUsdToToman(35.0, rate, tpl.roundingMode) * 2
            ),
            InvoiceItemEntity(
                invoiceId = 0L,
                title = "راه‌اندازی سرور و دیپلوی",
                description = "نصب گواهی SSL و بکاپ خودکار",
                unit = "پروژه",
                usdUnitPrice = 65.0,
                tomanUnitPrice = Formatters.convertUsdToToman(65.0, rate, tpl.roundingMode),
                quantity = 1,
                lineTotalToman = Formatters.convertUsdToToman(65.0, rate, tpl.roundingMode)
            )
        )
        val sub = sampleItems.sumOf { it.lineTotalToman }
        val tax = ((sub * tpl.defaultTaxPercent) / 100.0).roundToLong()
        val sampleInvoice = InvoiceEntity(
            invoiceNumber = "${tpl.invoicePrefix}${tpl.nextInvoiceNumber}",
            customerName = "شرکت نمونه پارس",
            customerPhone = "021-88001234",
            customerAddress = "تهران، بلوار میرداماد",
            jalaliDate = PersianDateUtils.todayJalali(usePersianDigits = false),
            usdRateToman = rate,
            rateSource = if (rateState.value.source == RateSource.TGJU) "TGJU" else "دستی",
            paperSize = tpl.defaultPaperSize.name,
            discountPercent = 0.0,
            discountFixedToman = 0L,
            taxPercent = tpl.defaultTaxPercent,
            subtotalToman = sub,
            discountAmountToman = 0L,
            taxAmountToman = tax,
            totalToman = sub + tax,
            notes = "این یک پیش‌نمایش نمونه برای بررسی قالب فاکتور است."
        )
        _pendingExportTarget.value = PreviewTarget(
            invoice = sampleInvoice,
            items = sampleItems,
            paperSize = tpl.defaultPaperSize,
            isDraft = false,
            isSample = true
        )
    }

    fun confirmExportFormat(format: ExportFormat) {
        val pending = _pendingExportTarget.value ?: return
        _pendingExportTarget.value = null
        _previewTarget.value = pending.copy(exportFormat = format)
    }

    fun dismissExportFormatPicker() {
        _pendingExportTarget.value = null
    }

    fun updatePreviewExportFormat(format: ExportFormat) {
        _previewTarget.update { target ->
            target?.copy(exportFormat = format)
        }
    }

    fun updatePreviewPaperSize(paperSize: PaperSize) {
        _previewTarget.update { target ->
            target?.copy(paperSize = paperSize)
        }
    }

    fun togglePreviewUsdDetails(show: Boolean) {
        _previewTarget.update { target ->
            target?.copy(showUsdOverride = show)
        }
    }

    fun closePreview() {
        _previewTarget.value = null
    }

    fun duplicateInvoiceToDraft(record: InvoiceWithItems) {
        val draftItems = record.items.map {
            DraftInvoiceItem(
                localId = nextDraftLocalId++,
                title = it.title,
                description = it.description,
                unit = it.unit,
                usdUnitPrice = it.usdUnitPrice,
                customTomanUnitPrice = if (it.usdUnitPrice <= 0.0) it.tomanUnitPrice else null,
                quantity = it.quantity,
                costUsdUnitPrice = it.costUsdUnitPrice
            )
        }
        _draft.value = InvoiceDraftState(
            customerName = record.invoice.customerName,
            customerPhone = record.invoice.customerPhone,
            customerAddress = record.invoice.customerAddress,
            paperSize = PaperSize.fromName(record.invoice.paperSize),
            discountPercent = record.invoice.discountPercent,
            discountFixedToman = record.invoice.discountFixedToman,
            taxPercent = record.invoice.taxPercent,
            useCustomTax = true,
            notes = record.invoice.notes,
            showProfitInInvoice = record.invoice.showProfitInInvoice,
            items = draftItems
        )
        _activeTab.value = AppTab.INVOICES
        emitMessage("فاکتور در پیش‌نویس جدید کپی شد")
    }

    fun deleteInvoice(id: Long) {
        viewModelScope.launch {
            repository.deleteInvoice(id)
            emitMessage("فاکتور از تاریخچه حذف شد")
        }
    }
}
