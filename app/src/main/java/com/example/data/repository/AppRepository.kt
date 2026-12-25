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

    suspend fun saveAppThemeMode(mode: AppThemeMode) {
        settingsStore.saveAppThemeMode(mode)
    }

    suspend fun upgradeDefaultServicesIfNeeded() {
        val seeded = settingsStore.catalogV2SeededFlow.first()
        if (seeded) return
        val existing = serviceDao.getAllOnce()
        val legacyNamesSet = AppDatabase.legacyStarterNames.toSet()
        serviceDao.deleteByNames(AppDatabase.legacyStarterNames)
        val remainingNames = existing.map { it.name }.filterNot { it in legacyNamesSet }.toSet()
        val toInsert = AppDatabase.starterServices().filterNot { it.name in remainingNames }
        if (toInsert.isNotEmpty()) {
            serviceDao.insertAll(toInsert)
        }
        settingsStore.markCatalogV2Seeded()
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
