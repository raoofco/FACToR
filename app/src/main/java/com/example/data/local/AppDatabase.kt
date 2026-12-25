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

    @Query("SELECT * FROM services ORDER BY sortOrder ASC, createdAt DESC")
    suspend fun getAllOnce(): List<ServiceEntity>

    @Query("DELETE FROM services WHERE name IN (:names)")
    suspend fun deleteByNames(names: List<String>)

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

        val legacyStarterNames = listOf(
            "طراحی رابط کاربری (UI/UX)",
            "ساعت توسعه و برنامه‌نویسی",
            "راه‌اندازی سرور و دیپلوی",
            "پشتیبانی و نگهداری ماهانه",
            "جلسه مشاوره فنی"
        )

        fun starterServices(): List<ServiceEntity> = listOf(
            // === کامپیوتر و نرم‌افزار ===
            ServiceEntity(
                name = "نصب ویندوز، درایور و بهینه‌سازی",
                usdPrice = 12.0,
                unit = "دستگاه",
                category = "کامپیوتر و نرم‌افزار",
                description = "نصب سیستم‌عامل، آپدیت درایورها و تنظیمات سرعت",
                sortOrder = 0
            ),
            ServiceEntity(
                name = "نصب پکیج نرم‌افزارهای تخصصی و اداری",
                usdPrice = 10.0,
                unit = "پکیج",
                category = "کامپیوتر و نرم‌افزار",
                description = "آفیس، ادوبی، آنتی‌ویروس و ابزارهای کاربردی",
                sortOrder = 1
            ),
            ServiceEntity(
                name = "عیب‌یابی، ویروس‌یابی و رفع کندی",
                usdPrice = 15.0,
                unit = "سیستم",
                category = "کامپیوتر و نرم‌افزار",
                description = "پاکسازی بدافزار، بهینه‌سازی رم و بوت سیستم",
                sortOrder = 2
            ),
            ServiceEntity(
                name = "بازیابی اطلاعات هارد و فلش",
                usdPrice = 28.0,
                unit = "مورد",
                category = "کامپیوتر و نرم‌افزار",
                description = "ریکاور فایل‌های حذف‌شده و پارتیشن آسیب‌دیده",
                sortOrder = 3
            ),
            ServiceEntity(
                name = "پیکربندی شبکه، مودم و اشتراک‌گذاری",
                usdPrice = 18.0,
                unit = "پروژه",
                category = "کامپیوتر و نرم‌افزار",
                description = "راه‌اندازی LAN/Wi-Fi، چاپگر شبکه و امنیت مودم",
                sortOrder = 4
            ),
            ServiceEntity(
                name = "پشتیبانی و ریموت نرم‌افزاری",
                usdPrice = 8.0,
                unit = "ساعت",
                category = "کامپیوتر و نرم‌افزار",
                description = "رفع خطا و مشاوره نرم‌افزاری از راه دور",
                sortOrder = 5
            ),

            // === برقکاری ساختمان ===
            ServiceEntity(
                name = "سیم‌کشی و لوله‌گذاری استاندارد",
                usdPrice = 16.0,
                unit = "شاخه",
                category = "برقکاری ساختمان",
                description = "اجرای مسیرهای روشنایی و پریز با استاندارد ایمنی",
                sortOrder = 10
            ),
            ServiceEntity(
                name = "نصب کلید، پریز، فیوز و مینیاتوری",
                usdPrice = 5.0,
                unit = "عدد",
                category = "برقکاری ساختمان",
                description = "نصب و تعویض کلید و پریز و محافظ جان",
                sortOrder = 11
            ),
            ServiceEntity(
                name = "نورپردازی، نصب لوستر و چراغ سقفی",
                usdPrice = 14.0,
                unit = "نقطه",
                category = "برقکاری ساختمان",
                description = "نصب هالوژن، لاین نوری، ریسه و لوستر",
                sortOrder = 12
            ),
            ServiceEntity(
                name = "طراحی و مونتاژ تابلو برق",
                usdPrice = 45.0,
                unit = "تابلو",
                category = "برقکاری ساختمان",
                description = "چیدمان، سیم‌بندی و تست مدارهای تابلو برق",
                sortOrder = 13
            ),
            ServiceEntity(
                name = "رفع اتصالی، نوسان و عیب‌یابی برق",
                usdPrice = 12.0,
                unit = "مورد",
                category = "برقکاری ساختمان",
                description = "تشخیص قطعی مدار، اتصال زمین و نشتی جریان",
                sortOrder = 14
            ),
            ServiceEntity(
                name = "نصب آیفون تصویری، سنسور و تایمر",
                usdPrice = 20.0,
                unit = "عدد",
                category = "برقکاری ساختمان",
                description = "نصب و تنظیم تجهیزات هوشمند و راهرو",
                sortOrder = 15
            ),

            // === طراحی و نصب نئون ===
            ServiceEntity(
                name = "طراحی فایل و الگوی تابلو نئون فلکس",
                usdPrice = 15.0,
                unit = "طرح",
                category = "طراحی و نصب نئون",
                description = "طراحی وکتور آماده برش لیزری و پیش‌نمایش نور",
                sortOrder = 20
            ),
            ServiceEntity(
                name = "ساخت تابلو نئون فلکس سفارشی",
                usdPrice = 48.0,
                unit = "متر",
                category = "طراحی و نصب نئون",
                description = "مونتاژ، لحیم‌کاری و آب‌بندی نئون روی پلکسی",
                sortOrder = 21
            ),
            ServiceEntity(
                name = "برش لیزری پلکسی و آماده‌سازی پایه",
                usdPrice = 18.0,
                unit = "متر",
                category = "طراحی و نصب نئون",
                description = "شیارزنی دقیق، سوراخ‌کاری و اسپیسر دیواری",
                sortOrder = 22
            ),
            ServiceEntity(
                name = "نصب، سیم‌کشی و آداپتور تابلو نئون",
                usdPrice = 22.0,
                unit = "تابلو",
                category = "طراحی و نصب نئون",
                description = "نصب دیواری یا آویز، دیمر و تست روشن‌شدن",
                sortOrder = 23
            ),
            ServiceEntity(
                name = "تعمیر و تعویض ریسه/آداپتور نئون",
                usdPrice = 14.0,
                unit = "مورد",
                category = "طراحی و نصب نئون",
                description = "رفع قطعی، تعویض ترانس و لحیم‌کاری مجدد",
                sortOrder = 24
            ),

            // === خدمات استودیویی ===
            ServiceEntity(
                name = "ضبط صدا و وکال در استودیو",
                usdPrice = 20.0,
                unit = "ساعت",
                category = "خدمات استودیویی",
                description = "ضبط با میکروفون کاندنسر، پری‌امپ و مانیتورینگ",
                sortOrder = 30
            ),
            ServiceEntity(
                name = "وکال ادیت (تایمینگ، نویزگیری و تیون)",
                usdPrice = 25.0,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "پاکسازی نفس، کوک دقیق، هم‌زمانی و دی‌اسینگ",
                sortOrder = 31
            ),
            ServiceEntity(
                name = "میکس تخصصی ترک و وکال",
                usdPrice = 55.0,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "بالانس، اکولایزر، کمپرس، فضا‌سازی و اتومیشن",
                sortOrder = 32
            ),
            ServiceEntity(
                name = "مسترینگ نهایی (استاندارد پلتفرم‌ها)",
                usdPrice = 30.0,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "تنظیم لودنس استاندارد اسپاتیفای و یوتیوب",
                sortOrder = 33
            ),
            ServiceEntity(
                name = "تنظیم، آهنگسازی و بیت‌سازی اختصاصی",
                usdPrice = 95.0,
                unit = "پروژه",
                category = "خدمات استودیویی",
                description = "ساخت ملودی، درام‌پروگرمینگ و آرنجمنت کامل",
                sortOrder = 34
            ),
            ServiceEntity(
                name = "ضبط و ادیت پادکست و نریشن",
                usdPrice = 24.0,
                unit = "قسمت",
                category = "خدمات استودیویی",
                description = "برش مکث‌ها، یکدست‌سازی صدا و موزیک زیرصدا",
                sortOrder = 35
            ),
            ServiceEntity(
                name = "صداگذاری، افکت و سنک صوتی ویدیو",
                usdPrice = 28.0,
                unit = "پروژه",
                category = "خدمات استودیویی",
                description = "ساند دیزاین، فولی و همگام‌سازی صوت با تصویر",
                sortOrder = 36
            ),
            ServiceEntity(
                name = "پاکسازی نویز و ترمیم فایل صوتی",
                usdPrice = 12.0,
                unit = "فایل",
                category = "خدمات استودیویی",
                description = "حذف هوم، خش‌خش، اکو و بازیابی شفافیت صدا",
                sortOrder = 37
            )
        )
    }
}
