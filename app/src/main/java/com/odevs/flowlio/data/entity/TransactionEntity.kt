package com.odevs.flowlio.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.NO_ACTION,   // a Found szerint NO ACTION
            onUpdate = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["categoryId"], name = "idx_transactions_categoryId"),
        Index(value = ["date"], name = "idx_transactions_date")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Long,
    val date: String,          // ISO yyyy-MM-dd
    val categoryId: Int,
    val type: CategoryType,    // enum -> van hozzá TypeConvertered
    val note: String? = null
)
