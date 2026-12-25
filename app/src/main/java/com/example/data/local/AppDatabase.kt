package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceWithItems
import com.example.data.model.ServiceEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY sortOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(services: List<ServiceEntity>)

    @Update
    suspend fun update(service: ServiceEntity)

    @Delete
    suspend fun delete(service: ServiceEntity)

    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface InvoiceDao {
    @Transaction
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun observeAllWithItems(): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id LIMIT 1")
    suspend fun getWithItemsById(id: Long): InvoiceWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<InvoiceItemEntity>)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteItemsByInvoiceId(invoiceId: Long)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun saveInvoiceWithItems(invoice: InvoiceEntity, items: List<InvoiceItemEntity>): Long {
        val invoiceId = insertInvoice(invoice)
        deleteItemsByInvoiceId(invoiceId)
        insertItems(items.map { it.copy(invoiceId = invoiceId) })
        return invoiceId
    }
}

@Database(
    entities = [ServiceEntity::class, InvoiceEntity::class, InvoiceItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val prepopulateScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dollarfactor.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            prepopulateScope.launch {
                                INSTANCE?.serviceDao()?.insertAll(starterServices())
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private fun starterServices(): List<ServiceEntity> = listOf(
            ServiceEntity(
                name = "طراحی رابط کاربری (UI/UX)",
                usdPrice = 35.0,
                unit = "صفحه",
                category = "طراحی",
                description = "طراحی مدرن و واکنش‌گرا در فیگما",
                sortOrder = 0
            ),
            ServiceEntity(
                name = "ساعت توسعه و برنامه‌نویسی",
                usdPrice = 22.0,
                unit = "ساعت",
                category = "فنی",
                description = "پیاده‌سازی فرانت‌اند یا بک‌اند تخصصی",
                sortOrder = 1
            ),
            ServiceEntity(
                name = "راه‌اندازی سرور و دیپلوی",
                usdPrice = 65.0,
                unit = "پروژه",
                category = "فنی",
                description = "پیکربندی لینوکس، SSL و بکاپ خودکار",
                sortOrder = 2
            ),
            ServiceEntity(
                name = "پشتیبانی و نگهداری ماهانه",
                usdPrice = 90.0,
                unit = "ماه",
                category = "پشتیبانی",
                description = "مانیتورینگ، آپدیت امنیتی و رفع باگ",
                sortOrder = 3
            ),
            ServiceEntity(
                name = "جلسه مشاوره فنی",
                usdPrice = 18.0,
                unit = "ساعت",
                category = "مشاوره",
                description = "بررسی معماری، بهینه‌سازی و نقشه راه",
                sortOrder = 4
            )
        )
    }
}
