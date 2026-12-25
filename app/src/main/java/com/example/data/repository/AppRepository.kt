package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.InvoiceDao
import com.example.data.local.ServiceDao
import com.example.data.local.SettingsStore
import com.example.data.model.AppThemeMode
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceTemplate
import com.example.data.model.InvoiceWithItems
import com.example.data.model.RateState
import com.example.data.model.ServiceEntity
import com.example.data.backup.ParsedBackup
import com.example.data.model.RateSource
import com.example.data.network.TgjuRateFetcher
import com.example.data.network.TgjuResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(
    private val serviceDao: ServiceDao,
    private val invoiceDao: InvoiceDao,
    private val settingsStore: SettingsStore,
    private val tgjuFetcher: TgjuRateFetcher
) {
    val services: Flow<List<ServiceEntity>> = serviceDao.observeAll()
    val invoices: Flow<List<InvoiceWithItems>> = invoiceDao.observeAllWithItems()
    val rateState: Flow<RateState> = settingsStore.rateStateFlow
    val template: Flow<InvoiceTemplate> = settingsStore.templateFlow
    val appThemeMode: Flow<AppThemeMode> = settingsStore.appThemeModeFlow
    val githubRepoUrl: Flow<String> = settingsStore.githubRepoUrlFlow

    suspend fun saveAppThemeMode(mode: AppThemeMode) {
        settingsStore.saveAppThemeMode(mode)
    }

    suspend fun saveGithubRepoUrl(url: String) {
        settingsStore.saveGithubRepoUrl(url)
    }

    suspend fun upgradeDefaultServicesIfNeeded(activeRateToman: Long = 82_000L) {
        val v4Synced = settingsStore.catalogV4SyncedFlow.first()
        if (v4Synced) return

        // Clean out obsolete legacy v1/v2 starter items so we don't leave stale duplicates
        val toRemove = AppDatabase.legacyStarterNames + AppDatabase.legacyV2StarterNames
        serviceDao.deleteByNames(toRemove)

        val existing = serviceDao.getAllOnce()
        val starterList = AppDatabase.starterServices()
        val starterByName = starterList.associateBy { it.name }
        val estimator = com.example.data.network.SmartServiceEstimator()
        val rate = activeRateToman.coerceAtLeast(1L)

        // One-time update: apply real market-calibrated prices to matching existing services
        existing.forEach { current ->
            val updatedStarter = starterByName[current.name]
            if (updatedStarter != null) {
                serviceDao.update(
                    current.copy(
                        usdPrice = updatedStarter.usdPrice,
                        unit = updatedStarter.unit,
                        description = updatedStarter.description,
                        category = updatedStarter.category,
                        sortOrder = updatedStarter.sortOrder
                    )
                )
            } else {
                val benchmark = estimator.lookupLocalBenchmark(current.name, rate)
                if (benchmark != null) {
                    serviceDao.update(
                        current.copy(
                            usdPrice = benchmark.usdPrice
                        )
                    )
                }
            }
        }

        // Add any missing real-market starter services
        val existingNames = existing.map { it.name }.toSet()
        val missing = starterList.filterNot { it.name in existingNames }
        if (missing.isNotEmpty()) {
            serviceDao.insertAll(missing)
        }

        settingsStore.markCatalogV2Seeded()
        settingsStore.markCatalogV3Seeded()
        settingsStore.markCatalogV4Synced()
    }

    suspend fun renameCategory(oldName: String, newName: String) {
        val cleanOld = oldName.trim()
        val cleanNew = newName.trim()
        if (cleanOld.isBlank() || cleanNew.isBlank() || cleanOld == cleanNew) return
        serviceDao.renameCategory(cleanOld, cleanNew)
    }

    suspend fun replaceAllServices(services: List<ServiceEntity>) {
        serviceDao.replaceAll(services)
    }

    suspend fun applyImportedBackup(backup: ParsedBackup) {
        settingsStore.saveAppThemeMode(backup.themeMode)
        settingsStore.saveGithubRepoUrl(backup.githubRepoUrl)
        settingsStore.saveTemplate(backup.template)
        settingsStore.setAutoFetchOnStart(backup.autoFetchOnStart)
        if (backup.rateSource == RateSource.MANUAL) {
            settingsStore.saveManualRate(backup.activeRateToman)
        }
        if (backup.services.isNotEmpty()) {
            serviceDao.replaceAll(backup.services)
        }
    }

    suspend fun resetAllDefaultsToInitialState() {
        settingsStore.saveAppThemeMode(AppThemeMode.BINANCE)
        settingsStore.saveTemplate(InvoiceTemplate())
        settingsStore.saveGithubRepoUrl(com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO)
        settingsStore.setAutoFetchOnStart(true)
        serviceDao.replaceAll(AppDatabase.starterServices())
    }

    suspend fun saveService(service: ServiceEntity): Long {
        return if (service.id == 0L) {
            serviceDao.insert(service)
        } else {
            serviceDao.update(service)
            service.id
        }
    }

    suspend fun deleteService(service: ServiceEntity) = serviceDao.delete(service)

    suspend fun saveInvoice(invoice: InvoiceEntity, items: List<InvoiceItemEntity>, incrementCounter: Boolean): Long {
        val savedId = invoiceDao.saveInvoiceWithItems(invoice, items)
        if (incrementCounter) {
            settingsStore.incrementInvoiceNumber()
        }
        return savedId
    }

    suspend fun deleteInvoice(id: Long) = invoiceDao.deleteById(id)

    suspend fun setManualRate(rateToman: Long) {
        settingsStore.saveManualRate(rateToman)
    }

    suspend fun useLastTgjuRate() {
        settingsStore.switchToTgjuRateIfAvailable()
    }

    suspend fun refreshFromTgju(): TgjuResult {
        return when (val result = tgjuFetcher.fetchUsdRate()) {
            is TgjuResult.Success -> {
                val q = result.quote
                settingsStore.saveTgjuRate(
                    rateToman = q.rateToman,
                    highToman = q.highToman,
                    lowToman = q.lowToman,
                    changeToman = q.changeToman,
                    changePercent = q.changePercent,
                    updatedTime = q.updatedTime
                )
                result
            }
            is TgjuResult.Error -> result
        }
    }

    suspend fun setAutoFetchOnStart(enabled: Boolean) {
        settingsStore.setAutoFetchOnStart(enabled)
    }

    suspend fun saveTemplate(template: InvoiceTemplate) {
        settingsStore.saveTemplate(template)
    }
}
