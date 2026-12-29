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
import androidx.room.migration.Migration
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
    @Query("SELECT * FROM services ORDER BY isStarred DESC, CASE WHEN isStarred = 1 THEN invoiceAddCount ELSE 0 END DESC, sortOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(services: List<ServiceEntity>)

    @Update
    suspend fun update(service: ServiceEntity)

    @Delete
    suspend fun delete(service: ServiceEntity)

    @Query("SELECT * FROM services ORDER BY sortOrder ASC, createdAt DESC")
    suspend fun getAllOnce(): List<ServiceEntity>

    @Query("DELETE FROM services WHERE name IN (:names)")
    suspend fun deleteByNames(names: List<String>)

    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM services")
    suspend fun deleteAll()

    @Query("UPDATE services SET category = :newName WHERE category = :oldName")
    suspend fun renameCategory(oldName: String, newName: String)

    @Query("SELECT * FROM services WHERE TRIM(barcode) = :code COLLATE NOCASE LIMIT 1")
    suspend fun findByBarcode(code: String): ServiceEntity?

    @Query("UPDATE services SET isStarred = :starred WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean)

    @Query("UPDATE services SET invoiceAddCount = invoiceAddCount + 1 WHERE id = :id")
    suspend fun incrementInvoiceAddCount(id: Long)

    @Query("UPDATE services SET invoiceAddCount = CASE WHEN invoiceAddCount > 0 THEN invoiceAddCount - 1 ELSE 0 END WHERE id = :id")
    suspend fun decrementInvoiceAddCount(id: Long)

    @Transaction
    suspend fun replaceAll(services: List<ServiceEntity>) {
        deleteAll()
        if (services.isNotEmpty()) insertAll(services)
    }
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
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val prepopulateScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE services ADD COLUMN barcode TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE services ADD COLUMN isStarred INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE services ADD COLUMN invoiceAddCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE services ADD COLUMN costUsdPrice REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN costUsdUnitPrice REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN showProfitInInvoice INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN profitToman INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dollarfactor.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        val legacyStarterNames: List<String> = emptyList()
        val legacyV2StarterNames: List<String> = emptyList()

        /** Public release starts with zero pre-seeded services or categories. */
        fun starterServices(): List<ServiceEntity> = emptyList()
    }
}
