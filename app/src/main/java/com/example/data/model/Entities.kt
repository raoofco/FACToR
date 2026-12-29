package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val usdPrice: Double,
    val unit: String = "پروژه",
    val category: String = "عمومی",
    val description: String = "",
    val barcode: String = "",
    val isStarred: Boolean = false,
    val invoiceAddCount: Int = 0,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val costUsdPrice: Double = 0.0
)

data class AddServiceDraft(
    val name: String = "",
    val usdText: String = "",
    val tomanText: String = "",
    val costUsdText: String = "",
    val costTomanText: String = "",
    val unit: String = "",
    val category: String = "",
    val description: String = "",
    val barcode: String = "",
    val isStarred: Boolean = false,
    val hasUserTyped: Boolean = false
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val jalaliDate: String,
    val createdAt: Long = System.currentTimeMillis(),
    val usdRateToman: Long,
    val rateSource: String,
    val paperSize: String,
    val discountPercent: Double,
    val discountFixedToman: Long,
    val taxPercent: Double,
    val subtotalToman: Long,
    val discountAmountToman: Long,
    val taxAmountToman: Long,
    val totalToman: Long,
    val notes: String,
    val showProfitInInvoice: Boolean = false,
    val profitToman: Long = 0L
)

@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("invoiceId")]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val title: String,
    val description: String,
    val unit: String,
    val usdUnitPrice: Double,
    val tomanUnitPrice: Long,
    val quantity: Int,
    val lineTotalToman: Long,
    val costUsdUnitPrice: Double = 0.0
)

data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val items: List<InvoiceItemEntity>
)

data class DraftInvoiceItem(
    val localId: Long,
    val serviceId: Long? = null,
    val title: String,
    val description: String = "",
    val unit: String = "عدد",
    val usdUnitPrice: Double,
    val customTomanUnitPrice: Long? = null,
    val quantity: Int = 1,
    val costUsdUnitPrice: Double = 0.0
)
