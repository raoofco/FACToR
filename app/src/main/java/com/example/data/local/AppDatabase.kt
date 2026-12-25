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

    @Query("DELETE FROM services")
    suspend fun deleteAll()

    @Query("UPDATE services SET category = :newName WHERE category = :oldName")
    suspend fun renameCategory(oldName: String, newName: String)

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

        /** Old V2 starter names replaced cleanly by calibrated V4 real-market catalog entries. */
        val legacyV2StarterNames = listOf(
            "پشتیبانی و ریموت نرم‌افزاری",
            "سیم‌کشی و لوله‌گذاری استاندارد",
            "نصب کلید، پریز، فیوز و مینیاتوری",
            "نورپردازی، نصب لوستر و چراغ سقفی",
            "رفع اتصالی، نوسان و عیب‌یابی برق",
            "نصب آیفون تصویری، سنسور و تایمر",
            "طراحی فایل و الگوی تابلو نئون فلکس",
            "ساخت تابلو نئون فلکس سفارشی",
            "برش لیزری پلکسی و آماده‌سازی پایه",
            "نصب، سیم‌کشی و آداپتور تابلو نئون",
            "تعمیر و تعویض ریسه/آداپتور نئون",
            "میکس تخصصی ترک و وکال",
            "مسترینگ نهایی (استاندارد پلتفرم‌ها)",
            "تنظیم، آهنگسازی و بیت‌سازی اختصاصی",
            "ضبط و ادیت پادکست و نریشن",
            "صداگذاری، افکت و سنک صوتی ویدیو",
            "پاکسازی نویز و ترمیم فایل صوتی"
        )

        /**
         * Starter catalog calibrated with real Iranian 1404/1405 market midpoints
         * (converted to USD at the 82,000 Toman/USD base rate so live USD rates keep
         * every service aligned with the market).
         */
        fun starterServices(): List<ServiceEntity> = listOf(
            // === کامپیوتر و نرم‌افزار ===
            ServiceEntity(
                name = "نصب ویندوز، درایور و بهینه‌سازی",
                usdPrice = 10.5,
                unit = "دستگاه",
                category = "کامپیوتر و نرم‌افزار",
                description = "نصب سیستم‌عامل، آپدیت درایورها و تنظیمات سرعت (~۸۵۰ هزار ت)",
                sortOrder = 0
            ),
            ServiceEntity(
                name = "نصب پکیج نرم‌افزارهای تخصصی و اداری",
                usdPrice = 10.0,
                unit = "پکیج",
                category = "کامپیوتر و نرم‌افزار",
                description = "آفیس، ادوبی، آنتی‌ویروس و ابزارهای کاربردی (~۸۰۰ هزار ت)",
                sortOrder = 1
            ),
            ServiceEntity(
                name = "پارتیشن‌بندی هارد دیسک و SSD",
                usdPrice = 6.0,
                unit = "دستگاه",
                category = "کامپیوتر و نرم‌افزار",
                description = "تنظیم درایوها و مدیریت فضای ذخیره‌سازی (~۵۰۰ هزار ت)",
                sortOrder = 2
            ),
            ServiceEntity(
                name = "عیب‌یابی، ویروس‌یابی و رفع کندی",
                usdPrice = 9.0,
                unit = "سیستم",
                category = "کامپیوتر و نرم‌افزار",
                description = "پاکسازی بدافزار، بهینه‌سازی رم و بوت سیستم (~۷۵۰ هزار ت)",
                sortOrder = 3
            ),
            ServiceEntity(
                name = "اسمبل حرفه‌ای کیس کامپیوتر",
                usdPrice = 15.0,
                unit = "دستگاه",
                category = "کامپیوتر و نرم‌افزار",
                description = "مونتاژ قطعات، مدیریت کابل و تست پایداری (~۱.۲۵ میلیون ت)",
                sortOrder = 4
            ),
            ServiceEntity(
                name = "بازیابی اطلاعات هارد و فلش",
                usdPrice = 25.0,
                unit = "مورد",
                category = "کامپیوتر و نرم‌افزار",
                description = "ریکاور فایل‌های حذف‌شده و پارتیشن آسیب‌دیده (~۲ میلیون ت)",
                sortOrder = 5
            ),
            ServiceEntity(
                name = "پیکربندی شبکه، مودم و اشتراک‌گذاری",
                usdPrice = 13.5,
                unit = "پروژه",
                category = "کامپیوتر و نرم‌افزار",
                description = "راه‌اندازی LAN/Wi-Fi، چاپگر شبکه و امنیت مودم (~۱.۱ میلیون ت)",
                sortOrder = 6
            ),

            // === برقکاری ساختمان ===
            ServiceEntity(
                name = "نصب کلید و پریز معمولی",
                usdPrice = 1.5,
                unit = "عدد",
                category = "برقکاری ساختمان",
                description = "اجرت نصب و تعویض کلید و پریز استاندارد (~۱۲۵ هزار ت)",
                sortOrder = 10
            ),
            ServiceEntity(
                name = "نصب کلید و پریز هوشمند/لمسی",
                usdPrice = 4.5,
                unit = "عدد",
                category = "برقکاری ساختمان",
                description = "نصب و راه‌اندازی کلید لمسی و هوشمند (~۳۷۰ هزار ت)",
                sortOrder = 11
            ),
            ServiceEntity(
                name = "برش و نصب هالوژن یا پنل سقفی",
                usdPrice = 2.0,
                unit = "نقطه",
                category = "برقکاری ساختمان",
                description = "برش، سیم‌کشی و جاگذاری هالوژن و پنل (~۱۶۰ هزار ت)",
                sortOrder = 12
            ),
            ServiceEntity(
                name = "نصب ریسه شلنگی نور مخفی",
                usdPrice = 0.8,
                unit = "متر",
                category = "برقکاری ساختمان",
                description = "اجرای نورمخفی سقفی و کابینتی (~۶۵ هزار ت/متر)",
                sortOrder = 13
            ),
            ServiceEntity(
                name = "نصب لوستر شاخه‌ای یا سقفی LED",
                usdPrice = 9.0,
                unit = "عدد",
                category = "برقکاری ساختمان",
                description = "مونتاژ، نصب ایمن و تست روشنایی لوستر (~۷۲۰ هزار ت)",
                sortOrder = 14
            ),
            ServiceEntity(
                name = "سیم‌کشی کامل ساختمان (لوله‌گذاری و قوطی)",
                usdPrice = 10.5,
                unit = "مترمربع",
                category = "برقکاری ساختمان",
                description = "اجرای استاندارد مسیرهای روشنایی و پریز (~۸۵۰ هزار ت/مترمربع)",
                sortOrder = 15
            ),
            ServiceEntity(
                name = "طراحی و مونتاژ تابلو برق",
                usdPrice = 40.0,
                unit = "تابلو",
                category = "برقکاری ساختمان",
                description = "چیدمان مینیاتوری، محافظ جان و سیم‌بندی (~۳.۳ میلیون ت)",
                sortOrder = 16
            ),

            // === طراحی و نصب نئون ===
            ServiceEntity(
                name = "طراحی فایل وکتور تابلو نئون فلکس",
                usdPrice = 6.0,
                unit = "طرح",
                category = "طراحی و نصب نئون",
                description = "طراحی وکتور آماده برش لیزری و پیش‌نمایش نور (~۵۰۰ هزار ت)",
                sortOrder = 20
            ),
            ServiceEntity(
                name = "ساخت تابلو نئون فلکسی اقتصادی (PVC)",
                usdPrice = 12.5,
                unit = "متر",
                category = "طراحی و نصب نئون",
                description = "ساخت روی زیرکار PVC اقتصادی (~۱ میلیون ت/متر)",
                sortOrder = 21
            ),
            ServiceEntity(
                name = "ساخت تابلو نئون فلکسی درجه‌یک (پلکسی)",
                usdPrice = 24.5,
                unit = "متر",
                category = "طراحی و نصب نئون",
                description = "مونتاژ و آب‌بندی روی پلکسی شفاف (~۲ میلیون ت/متر)",
                sortOrder = 22
            ),
            ServiceEntity(
                name = "ترانس / آداپتور ۱۲ ولت نئون",
                usdPrice = 8.0,
                unit = "عدد",
                category = "طراحی و نصب نئون",
                description = "آداپتور استاندارد مناسب تابلوهای زیر ۱۰ متر (~۶۵۰ هزار ت)",
                sortOrder = 23
            ),
            ServiceEntity(
                name = "نصب و سیم‌کشی تابلو نئون",
                usdPrice = 14.5,
                unit = "تابلو",
                category = "طراحی و نصب نئون",
                description = "نصب دیواری یا آویز با اسپیسر و تست نور (~۱.۲ میلیون ت)",
                sortOrder = 24
            ),

            // === خدمات استودیویی ===
            ServiceEntity(
                name = "ضبط صدا و وکال در استودیو",
                usdPrice = 21.5,
                unit = "ساعت",
                category = "خدمات استودیویی",
                description = "ضبط با میکروفون کاندنسر و پری‌امپ (~۱.۷۵ میلیون ت/ساعت)",
                sortOrder = 30
            ),
            ServiceEntity(
                name = "وکال ادیت (تایمینگ، نویزگیری و تیون)",
                usdPrice = 24.5,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "پاکسازی نفس، کوک دقیق، هم‌زمانی و دی‌اسینگ (~۲ میلیون ت)",
                sortOrder = 31
            ),
            ServiceEntity(
                name = "میکس و مسترینگ اقتصادی",
                usdPrice = 39.5,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "بالانس، اکولایزر، کمپرس و لودنس استاندارد (~۳.۲۵ میلیون ت)",
                sortOrder = 32
            ),
            ServiceEntity(
                name = "میکس و مسترینگ حرفه‌ای / VIP",
                usdPrice = 79.0,
                unit = "ترک",
                category = "خدمات استودیویی",
                description = "میکس چندلایه، فضا‌سازی، اتومیشن و مسترینگ (~۶.۵ میلیون ت)",
                sortOrder = 33
            ),
            ServiceEntity(
                name = "تنظیم آهنگ / بیت‌سازی پیش‌ساخته",
                usdPrice = 122.0,
                unit = "پروژه",
                category = "خدمات استودیویی",
                description = "تنظیم و آماده‌سازی بیت اختصاصی (~۱۰ میلیون ت)",
                sortOrder = 34
            ),
            ServiceEntity(
                name = "تنظیم اختصاصی و حرفه‌ای",
                usdPrice = 195.0,
                unit = "پروژه",
                category = "خدمات استودیویی",
                description = "آهنگسازی، آرنجمنت و سازبندی کامل (~۱۶ میلیون ت)",
                sortOrder = 35
            ),
            ServiceEntity(
                name = "ادیت و میکس پادکست سولو (هر ۵ دقیقه)",
                usdPrice = 5.0,
                unit = "۵ دقیقه",
                category = "خدمات استودیویی",
                description = "حذف مکث و نویز و یکدست‌سازی صدا (~۴۰۰ هزار ت)",
                sortOrder = 36
            ),
            ServiceEntity(
                name = "ادیت و میکس پادکست چندمیکروفون (هر ۵ دقیقه)",
                usdPrice = 6.5,
                unit = "۵ دقیقه",
                category = "خدمات استودیویی",
                description = "میکس چندین گوینده، موزیک زیرصدا و سانددیزاین (~۵۵۰ هزار ت)",
                sortOrder = 37
            )
        )
    }
}
